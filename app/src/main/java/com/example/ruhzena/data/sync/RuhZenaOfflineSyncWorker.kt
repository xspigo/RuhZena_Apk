package com.example.ruhzena.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ruhzena.RuhZenaApplication
import com.example.ruhzena.data.cloud.RuhZenaCloudRepository
import com.example.ruhzena.data.islamic.IslamicContentData
import com.example.ruhzena.data.local.AiChatSessionEntity
import com.example.ruhzena.data.local.AiMemoryEntity
import com.example.ruhzena.data.local.AiMessageEntity
import com.example.ruhzena.data.local.BookmarkEntity
import com.example.ruhzena.data.local.SyncStateEntity
import com.example.ruhzena.data.local.TasbihRecordEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

private const val SYNC_TAG = "RuhZenaOfflineSync"

/**
 * Background synchronization worker that:
 * 1. Guarantees 100% of Quranic text (114 Surahs), Dua catalog, and Tasbih records are
 *    persisted in the local Room database for zero-latency offline access.
 * 2. When a stable, validated internet connection exists AND the user is signed in with Google,
 *    performs lossless bidirectional Cloud Firestore synchronization (profile, onboarding &
 *    per-section tutorial states, habits & streaks, journal, workouts, water logs, bookmarks,
 *    AI chat sessions/messages/memories, and Tasbih records).
 */
class RuhZenaOfflineSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? RuhZenaApplication ?: return Result.success()
        val dataRepo = app.dataRepository
        val quranRepo = app.quranRepository
        val cloudRepo = app.cloudRepository
        val prefsRepo = app.preferencesRepository

        return try {
            // Step 1: Always guarantee local Room offline corpus integrity (Quran, Duas, Tasbih)
            val surahCount = quranRepo.syncAllBundledSurahsToRoomIfNeeded()
            val duaCount = dataRepo.seedOfflineDuasIfNeeded(IslamicContentData.duaList)
            val tasbihCount = dataRepo.seedTasbihPresetsIfNeeded(IslamicContentData.tasbihPresets)

            // Step 2: Only perform cloud synchronization on a verified, stable internet connection
            val hasStableNet = hasStableValidatedConnection(applicationContext)
            val signedInUser = Firebase.auth.currentUser
            if (signedInUser == null) {
                dataRepo.saveGlobalSyncState(
                    SyncStateEntity(
                        key = "GLOBAL_OFFLINE_SYNC",
                        lastStableSyncEpochMs = dataRepo.getGlobalSyncState()?.lastStableSyncEpochMs ?: 0L,
                        quranSurahsSyncedCount = surahCount,
                        duaRecordsCount = duaCount,
                        tasbihRecordsCount = tasbihCount,
                        aiSessionsSyncedCount = dataRepo.getAiChatSessionsSnapshot().size,
                        lastStatusNote = "OFFLINE_READY"
                    )
                )
                return Result.success()
            }

            if (!hasStableNet) {
                dataRepo.saveGlobalSyncState(
                    SyncStateEntity(
                        key = "GLOBAL_OFFLINE_SYNC",
                        lastStableSyncEpochMs = dataRepo.getGlobalSyncState()?.lastStableSyncEpochMs ?: 0L,
                        quranSurahsSyncedCount = surahCount,
                        duaRecordsCount = duaCount,
                        tasbihRecordsCount = tasbihCount,
                        aiSessionsSyncedCount = dataRepo.getAiChatSessionsSnapshot().size,
                        lastStatusNote = "WAITING_STABLE_CONNECTION"
                    )
                )
                return Result.retry()
            }

            // Skip redundant background cloud sync if foreground sign-in synced within the last 90 seconds
            val recentSyncMs = dataRepo.getGlobalSyncState()?.lastStableSyncEpochMs ?: 0L
            if (recentSyncMs > 0L && (System.currentTimeMillis() - recentSyncMs) < 90_000L) {
                return Result.success()
            }

            // Step 3: Pull authoritative cloud state first — NEVER push over cloud if pull fails!
            val pullRes = cloudRepo.pullCloudBundle(preferServer = true)
            if (pullRes.isFailure) {
                Log.w(SYNC_TAG, "Background cloud pull failed; deferring push to protect remote data", pullRes.exceptionOrNull())
                return Result.retry()
            }

            val bundle = pullRes.getOrThrow()
            bundle.profile?.let { remoteProfile ->
                val inferOnboardingDone = remoteProfile.onboardingCompleted ||
                    remoteProfile.characterGender.isNotBlank() ||
                    (remoteProfile.displayName.isNotBlank() && (
                        remoteProfile.tasbihTotalCount > 0 ||
                            remoteProfile.lastReadSurah > 1 ||
                            remoteProfile.lastReadAyah > 1 ||
                            bundle.habits.isNotEmpty() ||
                            bundle.journal.isNotEmpty() ||
                            bundle.aiSessions.isNotEmpty() ||
                            bundle.workouts.isNotEmpty() ||
                            bundle.waterLogs.isNotEmpty() ||
                            bundle.bookmarks.isNotEmpty() ||
                            bundle.tasbihRecords.any { it.totalCount > 0 }
                        ))
                prefsRepo.applyCloudProfileRestore(
                    remote = remoteProfile,
                    shouldMarkOnboardingDone = inferOnboardingDone
                )
                prefsRepo.markCloudProfileRestoredForUid(signedInUser.uid)
            }

            // Merge all 9 collections in ONE atomic Room transaction
            dataRepo.runInTransaction {
                bundle.habits.forEach { remote ->
                    dataRepo.mergeRestoredHabit(
                        title = remote.title,
                        category = remote.category,
                        currentStreak = remote.currentStreak,
                        bestStreak = remote.bestStreak,
                        lastCompletedDate = remote.lastCompletedDate,
                        recoveryNote = remote.recoveryNote
                    )
                }

                val localJournal = dataRepo.getAllJournalEntriesSnapshot()
                val localJournalKeys = localJournal.map { "${it.dateKey}|${it.title.trim().lowercase()}" }.toMutableSet()
                bundle.journal.forEach { remote ->
                    val key = "${remote.dateKey}|${remote.title.trim().lowercase()}"
                    if (key !in localJournalKeys) {
                        localJournalKeys.add(key)
                        val restoredTs = RuhZenaCloudRepository.extractDocTimestampMs(
                            docId = remote.id,
                            fallbackServerMs = remote.createdAt?.toDate()?.time
                        )
                        dataRepo.insertRestoredJournalEntry(
                            title = remote.title,
                            content = remote.content,
                            mood = remote.mood,
                            achievement = remote.achievement,
                            dateKey = remote.dateKey,
                            timestamp = restoredTs
                        )
                    }
                }

                val localWorkouts = dataRepo.getAllWorkoutsSnapshot()
                val localWorkoutKeys = localWorkouts.map {
                    "${it.dateKey}|${it.routineTitle.trim().lowercase()}|${it.durationMinutes}|${it.exercisesCompleted}"
                }.toMutableSet()
                bundle.workouts.forEach { remote ->
                    val key = "${remote.dateKey}|${remote.routineTitle.trim().lowercase()}|${remote.durationMinutes}|${remote.exercisesCompleted}"
                    if (key !in localWorkoutKeys) {
                        localWorkoutKeys.add(key)
                        val restoredTs = RuhZenaCloudRepository.extractDocTimestampMs(
                            docId = remote.id,
                            fallbackServerMs = remote.createdAt?.toDate()?.time
                        )
                        dataRepo.insertRestoredWorkoutLog(
                            routineTitle = remote.routineTitle,
                            exercisesCompleted = remote.exercisesCompleted,
                            durationMinutes = remote.durationMinutes,
                            estimatedCalories = remote.estimatedCalories,
                            dateKey = remote.dateKey,
                            timestamp = restoredTs
                        )
                    }
                }

                val localWater = dataRepo.getAllWaterLogsSnapshot()
                val localWaterKeys = localWater.map { "${it.dateKey}|${it.amountMl}|${it.timestamp}" }.toMutableSet()
                bundle.waterLogs.forEach { remote ->
                    val restoredTs = RuhZenaCloudRepository.extractDocTimestampMs(
                        docId = remote.id,
                        fallbackServerMs = remote.createdAt?.toDate()?.time
                    )
                    val key = "${remote.dateKey}|${remote.amountMl}|$restoredTs"
                    if (key !in localWaterKeys) {
                        localWaterKeys.add(key)
                        dataRepo.insertRestoredWaterLog(
                            amountMl = remote.amountMl,
                            dateKey = remote.dateKey,
                            timestamp = restoredTs
                        )
                    }
                }

                val localBookmarks = dataRepo.getAllBookmarksSnapshot()
                val localBookmarkKeys = localBookmarks.map { it.key }.toMutableSet()
                val localBookmarkSigs = localBookmarks.map {
                    "${it.itemType}|${it.surahNumber}|${it.ayahNumber}|${it.title.trim().lowercase()}"
                }.toMutableSet()
                bundle.bookmarks.forEach { remote ->
                    val candidateKey = remote.id.removePrefix("bm_")
                        .ifBlank { "${remote.itemType}_${remote.surahNumber}_${remote.ayahNumber}_${remote.title.hashCode()}" }
                    val sig = "${remote.itemType}|${remote.surahNumber}|${remote.ayahNumber}|${remote.title.trim().lowercase()}"
                    if (candidateKey !in localBookmarkKeys && sig !in localBookmarkSigs) {
                        localBookmarkKeys.add(candidateKey)
                        localBookmarkSigs.add(sig)
                        dataRepo.toggleBookmark(
                            BookmarkEntity(
                                key = candidateKey,
                                itemType = remote.itemType,
                                title = remote.title,
                                subtitle = remote.subtitle,
                                arabicText = remote.arabicText,
                                surahNumber = remote.surahNumber,
                                ayahNumber = remote.ayahNumber
                            ),
                            currentlySaved = false
                        )
                    }
                }

                val localSessions = dataRepo.getAiChatSessionsSnapshot().associateBy { it.id }
                val mergedSessions = bundle.aiSessions.mapNotNull { remote ->
                    val sid = remote.sessionId.ifBlank { return@mapNotNull null }
                    val local = localSessions[sid]
                    if (local == null || remote.updatedAtMs > local.updatedAt) {
                        AiChatSessionEntity(
                            id = sid,
                            title = remote.title.ifBlank { "New Chat" },
                            previewText = remote.preview,
                            createdAt = remote.createdAtMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                            updatedAt = remote.updatedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                            isPinned = remote.isPinned,
                            isTitleAiGenerated = remote.isTitleAiGenerated
                        )
                    } else null
                }
                if (mergedSessions.isNotEmpty()) {
                    dataRepo.insertAiChatSessions(mergedSessions)
                }

                val localMsgs = dataRepo.getAllAiMessagesSnapshot()
                val localMsgSigs = localMsgs.map { "${it.sessionId}|${it.role.uppercase()}|${it.timestamp}|${it.content.take(60)}" }.toHashSet()
                val newMsgs = bundle.aiMessages.mapNotNull { remote ->
                    val normalizedRole = if (remote.role.equals("assistant", ignoreCase = true)) "ASSISTANT" else "USER"
                    val sig = "${remote.sessionId}|$normalizedRole|${remote.timestampMs}|${remote.text.take(60)}"
                    if (sig in localMsgSigs) return@mapNotNull null
                    localMsgSigs.add(sig)
                    AiMessageEntity(
                        sessionId = remote.sessionId.ifBlank { "unified" },
                        role = normalizedRole,
                        content = remote.text,
                        mode = if (remote.mode.equals("SCHOLAR", ignoreCase = true)) "EXPERT" else "COMPANION",
                        timestamp = remote.timestampMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                    )
                }
                if (newMsgs.isNotEmpty()) {
                    dataRepo.insertAiMessages(newMsgs)
                }

                val localMemKeys = dataRepo.getAllAiMemoriesSnapshot().map { "${it.category.uppercase()}|${it.content.trim().lowercase()}" }.toSet()
                bundle.aiMemories.forEach { remote ->
                    val key = "${remote.category.uppercase()}|${remote.factValue.trim().lowercase()}"
                    if (key !in localMemKeys && remote.factValue.isNotBlank()) {
                        dataRepo.saveAiMemory(
                            AiMemoryEntity(
                                category = remote.category.uppercase(),
                                content = remote.factValue,
                                sourcePrompt = remote.factKey,
                                isApproved = true,
                                isActive = remote.importance >= 2
                            )
                        )
                    }
                }

                val localTasbihMap = dataRepo.getTasbihRecordsSnapshot().associateBy { it.presetId }
                bundle.tasbihRecords.forEach { remote ->
                    val pid = remote.presetId.ifBlank { return@forEach }
                    val local = localTasbihMap[pid]
                    if (local == null || remote.totalCount > local.totalCount || remote.completedCycles > local.completedCycles) {
                        dataRepo.upsertTasbihRecord(
                            TasbihRecordEntity(
                                presetId = pid,
                                titleEn = remote.titleEn.ifBlank { local?.titleEn ?: "Dhikr" },
                                titleBn = remote.titleBn.ifBlank { local?.titleBn ?: "" },
                                arabicText = remote.arabicText.ifBlank { local?.arabicText ?: "" },
                                targetCount = remote.targetCount.coerceAtLeast(1),
                                currentCount = maxOf(remote.currentCount, local?.currentCount ?: 0),
                                totalCount = maxOf(remote.totalCount, local?.totalCount ?: 0),
                                completedCycles = maxOf(remote.completedCycles, local?.completedCycles ?: 0),
                                lastDateKey = remote.lastDateKey.ifBlank { local?.lastDateKey ?: "" },
                                updatedAt = System.currentTimeMillis(),
                                needsSync = false
                            )
                        )
                    }
                }
            }

            // Step 4: Diff-only WriteBatch push (0 writes when already in sync!)
            val refreshedPrefs = prefsRepo.preferencesFlow.first()
            val displayNameArg = refreshedPrefs.userName.ifBlank { signedInUser.displayName.orEmpty() }
            val emailArg = signedInUser.email.orEmpty()
            if (cloudRepo.profileNeedsCloudUpdate(bundle.profile, refreshedPrefs, displayNameArg, emailArg)) {
                val profilePush = cloudRepo.upsertUserProfile(
                    prefs = refreshedPrefs,
                    displayNameOverride = displayNameArg,
                    emailOverride = emailArg
                )
                if (profilePush.isFailure) {
                    Log.w(SYNC_TAG, "Background profile push failed; retrying later", profilePush.exceptionOrNull())
                    return Result.retry()
                }
            }

            val allSessions = dataRepo.getAiChatSessionsSnapshot()
            val allTasbih = dataRepo.getTasbihRecordsSnapshot()
            val batchRes = cloudRepo.pushDirtyRecordsBatch(
                remoteBundle = bundle,
                localHabits = dataRepo.getAllHabitsSnapshot(),
                localJournal = dataRepo.getAllJournalEntriesSnapshot(),
                localWorkouts = dataRepo.getAllWorkoutsSnapshot(),
                localWaterLogs = dataRepo.getAllWaterLogsSnapshot(),
                localBookmarks = dataRepo.getAllBookmarksSnapshot(),
                localAiSessions = allSessions,
                localAiMessages = dataRepo.getAllAiMessagesSnapshot(),
                localAiMemories = dataRepo.getAllAiMemoriesSnapshot(),
                localTasbih = allTasbih
            )
            if (batchRes.isFailure) {
                Log.w(SYNC_TAG, "Background WriteBatch push failed; retrying later", batchRes.exceptionOrNull())
                return Result.retry()
            }

            val syncedTasbihIds = batchRes.getOrNull()?.second.orEmpty()
            dataRepo.runInTransaction {
                syncedTasbihIds.forEach { pid -> dataRepo.markTasbihSynced(pid) }
                dataRepo.saveGlobalSyncState(
                    SyncStateEntity(
                        key = "GLOBAL_OFFLINE_SYNC",
                        lastStableSyncEpochMs = System.currentTimeMillis(),
                        quranSurahsSyncedCount = surahCount,
                        duaRecordsCount = duaCount,
                        tasbihRecordsCount = allTasbih.size,
                        aiSessionsSyncedCount = allSessions.size,
                        lastStatusNote = "CLOUD_SYNCED"
                    )
                )
            }
            Log.d(SYNC_TAG, "Offline + Cloud sync completed: surahs=$surahCount, duas=$duaCount, tasbih=$tasbihCount, written=${batchRes.getOrNull()?.first ?: 0}")
            Result.success()
        } catch (e: Exception) {
            Log.w(SYNC_TAG, "Background sync encountered transient error, scheduling retry", e)
            Result.retry()
        }
    }

    companion object {
        fun hasStableValidatedConnection(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            return hasInternet && isValidated && hasTransport
        }
    }
}

object RuhZenaSyncScheduler {
    private const val PERIODIC_WORK_NAME = "ruhzena_periodic_offline_cloud_sync"
    private const val IMMEDIATE_WORK_NAME = "ruhzena_immediate_offline_cloud_sync"

    fun schedulePeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<RuhZenaOfflineSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun enqueueImmediateSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<RuhZenaOfflineSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
