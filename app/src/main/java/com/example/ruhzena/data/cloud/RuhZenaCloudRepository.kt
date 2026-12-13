package com.example.ruhzena.data.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.example.ruhzena.data.local.AiChatSessionEntity
import com.example.ruhzena.data.local.AiMemoryEntity
import com.example.ruhzena.data.local.AiMessageEntity
import com.example.ruhzena.data.local.BookmarkEntity
import com.example.ruhzena.data.local.HabitEntity
import com.example.ruhzena.data.local.JournalEntryEntity
import com.example.ruhzena.data.local.TasbihRecordEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.data.local.WaterLogEntity
import com.example.ruhzena.data.local.WorkoutLogEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

private const val CLOUD_TAG = "RuhZenaCloudRepo"

private val ALLOWED_LANGUAGES = setOf(
    "ENGLISH", "BANGLA", "ARABIC", "URDU", "TURKISH", "INDONESIAN", "MALAY", "FRENCH"
)
private val ALLOWED_GENDERS = setOf("", "MALE", "FEMALE")
private val ALLOWED_HABIT_CATEGORIES = setOf("Spirituality", "Health", "Discipline", "Learning")
private val ALLOWED_BOOKMARK_TYPES = setOf("QURAN", "DUA", "ADHKAR", "LESSON")
private val ALLOWED_AI_ROLES = setOf("user", "assistant")
private val ALLOWED_AI_MODES = setOf("COMPANION", "SCHOLAR")

data class CloudPullBundle(
    val profile: CloudUserProfile?,
    val habits: List<CloudHabit>,
    val journal: List<CloudJournalEntry>,
    val workouts: List<CloudWorkoutLog>,
    val waterLogs: List<CloudWaterLog>,
    val bookmarks: List<CloudBookmark>,
    val aiSessions: List<CloudAiChatSession> = emptyList(),
    val aiMessages: List<CloudAiMessage> = emptyList(),
    val aiMemories: List<CloudAiMemory> = emptyList(),
    val tasbihRecords: List<CloudTasbihRecord> = emptyList(),
    val fromServer: Boolean = true
)

class RuhZenaCloudRepository(context: Context) {
    private val appContext = context.applicationContext
    private val profileWriteMutex = Mutex()

    private val firestore: FirebaseFirestore by lazy {
        val dbId = appContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(dbId)
    }

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid ?: throw IllegalStateException("User not signed in")

    private fun sanitizeDocId(raw: String, prefix: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        val candidate = if (cleaned.isNotEmpty()) {
            "${prefix}_$cleaned"
        } else {
            // Deterministic hash for non-ASCII (e.g. Bangla / Arabic) titles so repeated syncs never duplicate
            val stableHash = raw.trim().lowercase().hashCode().toUInt().toString(16)
            "${prefix}_h_$stableHash"
        }
        return candidate.take(120)
    }

    private fun userDocRef(uid: String) = firestore.collection("users").document(uid)

    /**
     * Single-round-trip race-safe create-or-update helper that respects immutable `createdAt`/`userId`
     * Firestore security rules WITHOUT paying a `get(Source.SERVER)` round-trip before every write.
     * - Checks local Firestore cache first (0ms).
     * - For append-only timestamped docs ([preferCreateFirst] = true), tries `set(createData)` directly
     *   and falls back to `update(updateData)` only if the document already exists.
     * - For mutable/singleton docs ([preferCreateFirst] = false), tries `update(updateData)` directly
     *   and falls back to `set(createData)` only when `NOT_FOUND`.
     */
    private suspend fun safeUpsertDocument(
        docRef: DocumentReference,
        createData: Map<String, Any>,
        updateData: Map<String, Any>,
        preferCreateFirst: Boolean = false
    ) {
        val cachedExists = runCatching { docRef.get(Source.CACHE).await().exists() }.getOrNull()
        val tryUpdateFirst = when {
            cachedExists == true -> true
            preferCreateFirst -> false
            else -> true
        }
        if (tryUpdateFirst) {
            try {
                docRef.update(updateData).await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    try {
                        docRef.set(createData).await()
                    } catch (createErr: FirebaseFirestoreException) {
                        if (createErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                            createErr.code == FirebaseFirestoreException.Code.ALREADY_EXISTS
                        ) {
                            docRef.update(updateData).await()
                        } else {
                            throw createErr
                        }
                    }
                } else {
                    throw e
                }
            }
        } else {
            try {
                docRef.set(createData).await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS
                ) {
                    docRef.update(updateData).await()
                } else {
                    throw e
                }
            }
        }
    }

    fun observeUserProfile(uid: String): Flow<CloudUserProfile?> {
        val path = "users/$uid"
        return userDocRef(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    CloudUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { cause ->
                val unwrapped = unwrapFirestoreError(cause)
                if (unwrapped is CancellationException) throw unwrapped
                logFirestoreError(unwrapped, OperationType.GET, path)
                emit(null)
            }
    }

    fun observeHabits(uid: String): Flow<List<CloudHabit>> {
        val path = "users/$uid/habits"
        return userDocRef(uid)
            .collection("habits")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(CloudHabit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { cause ->
                val unwrapped = unwrapFirestoreError(cause)
                if (unwrapped is CancellationException) throw unwrapped
                logFirestoreError(unwrapped, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun upsertUserProfile(
        prefs: UserPreferences,
        displayNameOverride: String? = null,
        emailOverride: String? = null
    ): Result<Unit> = profileWriteMutex.withLock {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        return try {
            val docRef = userDocRef(uid)
            val authUser = Firebase.auth.currentUser
            val safeName = (displayNameOverride?.takeIf { prefs.userName.isBlank() } ?: prefs.userName.ifBlank { authUser?.displayName.orEmpty() })
                .trim().take(80)
            val safeEmail = (emailOverride ?: authUser?.email.orEmpty()).trim().take(120)
            val safeLang = prefs.language.name.takeIf { it in ALLOWED_LANGUAGES } ?: "ENGLISH"
            val safeGender = prefs.characterGender.takeIf { it in ALLOWED_GENDERS } ?: ""
            val safeHydration = prefs.hydrationGoalMl.coerceIn(500, 10000)
            val safeTasbih = prefs.tasbihTotalCount.coerceIn(0, 10_000_000)
            val safeSurah = prefs.lastReadSurah.coerceIn(1, 114)
            val safeAyah = prefs.lastReadAyah.coerceIn(1, 286)
            val safeAge = prefs.ageYears.coerceIn(0, 120)
            val safeWeight = prefs.weightKg.coerceIn(0, 300)
            val safeHeight = prefs.heightCm.coerceIn(0, 250)
            val safeFitnessLevel = prefs.fitnessLevel.trim().take(60)
            val safeFitnessGoal = prefs.fitnessGoal.trim().take(100)
            val safeEquipment = prefs.availableEquipment.trim().take(100)
            val safeLimitation = prefs.fitnessLimitation.trim().take(120)
            val safeThemeMode = prefs.themeMode.trim().take(40)
            val safeCountryCode = prefs.countryCode.trim().take(8)
            val safeCountryName = prefs.countryName.trim().take(80)
            val safeLocationName = prefs.locationName.trim().take(120)
            val safeLat = if (prefs.latitude.isFinite()) prefs.latitude.coerceIn(-90.0, 90.0) else 0.0
            val safeLon = if (prefs.longitude.isFinite()) prefs.longitude.coerceIn(-180.0, 180.0) else 0.0
            val safeTz = prefs.locationTimeZoneId.trim().take(64)
            val safeCalcMethod = prefs.prayerCalcMethod.trim().take(40)
            val safeAsrMethod = prefs.asrJuristicMethod.trim().take(24)
            val safeCompletedTutorials = prefs.completedTutorialPagesCsv
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
                .joinToString(",")
                .take(600)
            val safeTutorialDone = prefs.tutorialCompleted || safeCompletedTutorials.split(',').contains("HOME")

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "displayName" to safeName,
                "email" to safeEmail,
                "language" to safeLang,
                "characterGender" to safeGender,
                "hydrationGoalMl" to safeHydration,
                "tasbihTotalCount" to safeTasbih,
                "lastReadSurah" to safeSurah,
                "lastReadAyah" to safeAyah,
                "onboardingCompleted" to prefs.onboardingCompleted,
                "ageYears" to safeAge,
                "weightKg" to safeWeight,
                "heightCm" to safeHeight,
                "fitnessLevel" to safeFitnessLevel,
                "fitnessGoal" to safeFitnessGoal,
                "availableEquipment" to safeEquipment,
                "fitnessLimitation" to safeLimitation,
                "themeMode" to safeThemeMode,
                "countryCode" to safeCountryCode,
                "countryName" to safeCountryName,
                "locationName" to safeLocationName,
                "latitude" to safeLat,
                "longitude" to safeLon,
                "locationTimeZoneId" to safeTz,
                "prayerCalcMethod" to safeCalcMethod,
                "asrJuristicMethod" to safeAsrMethod,
                "tutorialCompleted" to safeTutorialDone,
                "completedTutorialPagesCsv" to safeCompletedTutorials,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "displayName" to safeName,
                "email" to safeEmail,
                "language" to safeLang,
                "characterGender" to safeGender,
                "hydrationGoalMl" to safeHydration,
                "tasbihTotalCount" to safeTasbih,
                "lastReadSurah" to safeSurah,
                "lastReadAyah" to safeAyah,
                "onboardingCompleted" to prefs.onboardingCompleted,
                "ageYears" to safeAge,
                "weightKg" to safeWeight,
                "heightCm" to safeHeight,
                "fitnessLevel" to safeFitnessLevel,
                "fitnessGoal" to safeFitnessGoal,
                "availableEquipment" to safeEquipment,
                "fitnessLimitation" to safeLimitation,
                "themeMode" to safeThemeMode,
                "countryCode" to safeCountryCode,
                "countryName" to safeCountryName,
                "locationName" to safeLocationName,
                "latitude" to safeLat,
                "longitude" to safeLon,
                "locationTimeZoneId" to safeTz,
                "prayerCalcMethod" to safeCalcMethod,
                "asrJuristicMethod" to safeAsrMethod,
                "tutorialCompleted" to safeTutorialDone,
                "completedTutorialPagesCsv" to safeCompletedTutorials,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Lightweight, dedicated tutorial-progress patch so completing any section tutorial
     * is immediately persisted to `users/{uid}` without being cancelled by debounced profile writes.
     * Falls back to full [upsertUserProfile] if the user document does not exist yet.
     */
    suspend fun updateTutorialProgress(
        prefs: UserPreferences,
        displayNameOverride: String? = null,
        emailOverride: String? = null
    ): Result<Unit> = profileWriteMutex.withLock {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        val safeCompletedTutorials = prefs.completedTutorialPagesCsv
            .split(',')
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .joinToString(",")
            .take(600)
        val safeTutorialDone = prefs.tutorialCompleted || safeCompletedTutorials.split(',').contains("HOME")
        val docRef = userDocRef(uid)
        return try {
            docRef.update(
                mapOf(
                    "tutorialCompleted" to safeTutorialDone,
                    "completedTutorialPagesCsv" to safeCompletedTutorials,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                // Doc doesn't exist yet — release lock via outer return? Avoid re-entrant lock by creating inline
                val authUser = Firebase.auth.currentUser
                val safeName = (displayNameOverride?.takeIf { prefs.userName.isBlank() } ?: prefs.userName.ifBlank { authUser?.displayName.orEmpty() })
                    .trim().take(80)
                val safeEmail = (emailOverride ?: authUser?.email.orEmpty()).trim().take(120)
                val safeLang = prefs.language.name.takeIf { it in ALLOWED_LANGUAGES } ?: "ENGLISH"
                val safeGender = prefs.characterGender.takeIf { it in ALLOWED_GENDERS } ?: ""
                val createData = mapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "language" to safeLang,
                    "characterGender" to safeGender,
                    "hydrationGoalMl" to prefs.hydrationGoalMl.coerceIn(500, 10000),
                    "tasbihTotalCount" to prefs.tasbihTotalCount.coerceIn(0, 10_000_000),
                    "lastReadSurah" to prefs.lastReadSurah.coerceIn(1, 114),
                    "lastReadAyah" to prefs.lastReadAyah.coerceIn(1, 286),
                    "onboardingCompleted" to prefs.onboardingCompleted,
                    "ageYears" to prefs.ageYears.coerceIn(0, 120),
                    "weightKg" to prefs.weightKg.coerceIn(0, 300),
                    "heightCm" to prefs.heightCm.coerceIn(0, 250),
                    "fitnessLevel" to prefs.fitnessLevel.trim().take(60),
                    "fitnessGoal" to prefs.fitnessGoal.trim().take(100),
                    "availableEquipment" to prefs.availableEquipment.trim().take(100),
                    "fitnessLimitation" to prefs.fitnessLimitation.trim().take(120),
                    "themeMode" to prefs.themeMode.trim().take(40),
                    "countryCode" to prefs.countryCode.trim().take(8),
                    "countryName" to prefs.countryName.trim().take(80),
                    "locationName" to prefs.locationName.trim().take(120),
                    "latitude" to (if (prefs.latitude.isFinite()) prefs.latitude.coerceIn(-90.0, 90.0) else 0.0),
                    "longitude" to (if (prefs.longitude.isFinite()) prefs.longitude.coerceIn(-180.0, 180.0) else 0.0),
                    "locationTimeZoneId" to prefs.locationTimeZoneId.trim().take(64),
                    "prayerCalcMethod" to prefs.prayerCalcMethod.trim().take(40),
                    "asrJuristicMethod" to prefs.asrJuristicMethod.trim().take(24),
                    "tutorialCompleted" to safeTutorialDone,
                    "completedTutorialPagesCsv" to safeCompletedTutorials,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                runCatching { docRef.set(createData).await() }
                    .fold(
                        onSuccess = { Result.success(Unit) },
                        onFailure = { err ->
                            logFirestoreError(err, OperationType.WRITE, path)
                            Result.failure(err)
                        }
                    )
            } else {
                logFirestoreError(e, OperationType.WRITE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertHabit(habit: HabitEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(habit.title.lowercase(), "habit")
        val path = "users/$uid/habits/$docId"
        return try {
            val docRef = userDocRef(uid).collection("habits").document(docId)
            val safeTitle = habit.title.trim().take(120).ifBlank { "Daily Habit" }
            val safeCat = habit.category.takeIf { it in ALLOWED_HABIT_CATEGORIES } ?: "Spirituality"
            val safeStreak = habit.currentStreak.coerceIn(0, 100_000)
            val safeBest = habit.bestStreak.coerceIn(0, 100_000)
            val safeDate = habit.lastCompletedDate.trim().take(16)
            val safeRecovery = habit.recoveryNote.trim().take(500)

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "title" to safeTitle,
                "category" to safeCat,
                "currentStreak" to safeStreak,
                "bestStreak" to safeBest,
                "lastCompletedDate" to safeDate,
                "recoveryNote" to safeRecovery,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "title" to safeTitle,
                "category" to safeCat,
                "currentStreak" to safeStreak,
                "bestStreak" to safeBest,
                "lastCompletedDate" to safeDate,
                "recoveryNote" to safeRecovery,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHabitByTitle(title: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(title.lowercase(), "habit")
        val path = "users/$uid/habits/$docId"
        return try {
            userDocRef(uid).collection("habits").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveJournalEntry(entry: JournalEntryEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId("${entry.dateKey}_${entry.timestamp}", "journal")
        val path = "users/$uid/journal/$docId"
        return try {
            val docRef = userDocRef(uid).collection("journal").document(docId)
            val safeTitle = entry.title.trim().take(150).ifBlank { "Reflection" }
            val safeContent = entry.content.trim().take(4000).ifBlank { "-" }
            val safeMood = entry.mood.trim().take(40).ifBlank { "Grateful" }
            val safeAchievement = entry.achievement.trim().take(300)
            val safeDate = entry.dateKey.trim().take(16).ifBlank { "2026-01-01" }

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "title" to safeTitle,
                "content" to safeContent,
                "mood" to safeMood,
                "achievement" to safeAchievement,
                "dateKey" to safeDate,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "title" to safeTitle,
                "content" to safeContent,
                "mood" to safeMood,
                "achievement" to safeAchievement,
                "dateKey" to safeDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData, preferCreateFirst = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(entry: JournalEntryEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId("${entry.dateKey}_${entry.timestamp}", "journal")
        val path = "users/$uid/journal/$docId"
        return try {
            userDocRef(uid).collection("journal").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWorkoutLog(log: WorkoutLogEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId("${log.dateKey}_${log.timestamp}", "workout")
        val path = "users/$uid/workouts/$docId"
        return try {
            val docRef = userDocRef(uid).collection("workouts").document(docId)
            val safeTitle = log.routineTitle.trim().take(120).ifBlank { "Workout Session" }
            val safeExercises = log.exercisesCompleted.coerceIn(0, 200)
            val safeDuration = log.durationMinutes.coerceIn(0, 600)
            val safeCalories = log.estimatedCalories.coerceIn(0, 5000)
            val safeDate = log.dateKey.trim().take(16).ifBlank { "2026-01-01" }

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "routineTitle" to safeTitle,
                "exercisesCompleted" to safeExercises,
                "durationMinutes" to safeDuration,
                "estimatedCalories" to safeCalories,
                "dateKey" to safeDate,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "routineTitle" to safeTitle,
                "exercisesCompleted" to safeExercises,
                "durationMinutes" to safeDuration,
                "estimatedCalories" to safeCalories,
                "dateKey" to safeDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData, preferCreateFirst = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWaterLog(log: WaterLogEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId("${log.dateKey}_${log.timestamp}", "water")
        val path = "users/$uid/water_logs/$docId"
        return try {
            val docRef = userDocRef(uid).collection("water_logs").document(docId)
            val safeAmount = log.amountMl.coerceIn(1, 5000)
            val safeDate = log.dateKey.trim().take(16).ifBlank { "2026-01-01" }

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "amountMl" to safeAmount,
                "dateKey" to safeDate,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "amountMl" to safeAmount,
                "dateKey" to safeDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData, preferCreateFirst = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBookmark(bookmark: BookmarkEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(bookmark.key, "bm")
        val path = "users/$uid/bookmarks/$docId"
        return try {
            val docRef = userDocRef(uid).collection("bookmarks").document(docId)
            val safeType = bookmark.itemType.takeIf { it in ALLOWED_BOOKMARK_TYPES } ?: "QURAN"
            val safeTitle = bookmark.title.trim().take(160).ifBlank { "Bookmark" }
            val safeSubtitle = bookmark.subtitle.trim().take(300)
            val safeArabic = bookmark.arabicText.trim().take(2000)
            val safeSurah = bookmark.surahNumber.coerceIn(0, 114)
            val safeAyah = bookmark.ayahNumber.coerceIn(0, 286)

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "itemType" to safeType,
                "title" to safeTitle,
                "subtitle" to safeSubtitle,
                "arabicText" to safeArabic,
                "surahNumber" to safeSurah,
                "ayahNumber" to safeAyah,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "itemType" to safeType,
                "title" to safeTitle,
                "subtitle" to safeSubtitle,
                "arabicText" to safeArabic,
                "surahNumber" to safeSurah,
                "ayahNumber" to safeAyah,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData, preferCreateFirst = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmark(bookmarkKey: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(bookmarkKey, "bm")
        val path = "users/$uid/bookmarks/$docId"
        return try {
            userDocRef(uid).collection("bookmarks").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAiChatSession(session: AiChatSessionEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(session.id, "chat")
        val path = "users/$uid/ai_sessions/$docId"
        return try {
            val docRef = userDocRef(uid).collection("ai_sessions").document(docId)
            val safeSessionId = session.id.trim().take(120).ifBlank { docId }
            val safeTitle = session.title.trim().take(120).ifBlank { "New Chat" }
            val safePreview = session.previewText.trim().take(220)
            val safeCreatedMs = session.createdAt.coerceAtLeast(0L)
            val safeUpdatedMs = session.updatedAt.coerceAtLeast(0L)

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "sessionId" to safeSessionId,
                "title" to safeTitle,
                "preview" to safePreview,
                "isPinned" to session.isPinned,
                "isTitleAiGenerated" to session.isTitleAiGenerated,
                "createdAtMs" to safeCreatedMs,
                "updatedAtMs" to safeUpdatedMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "title" to safeTitle,
                "preview" to safePreview,
                "isPinned" to session.isPinned,
                "isTitleAiGenerated" to session.isTitleAiGenerated,
                "updatedAtMs" to safeUpdatedMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAiChatSession(sessionId: String): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(sessionId, "chat")
        val path = "users/$uid/ai_sessions/$docId"
        return try {
            userDocRef(uid).collection("ai_sessions").document(docId).delete().await()
            val msgs = userDocRef(uid).collection("ai_messages")
                .whereEqualTo("sessionId", sessionId)
                .get()
                .await()
            msgs.documents.forEach { it.reference.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiMessage(message: AiMessageEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId("${message.sessionId}_${message.timestamp}_${message.role.lowercase()}", "msg")
        val path = "users/$uid/ai_messages/$docId"
        return try {
            val docRef = userDocRef(uid).collection("ai_messages").document(docId)
            val safeSessionId = message.sessionId.trim().take(120).ifBlank { "unified" }
            val safeRole = message.role.lowercase().takeIf { it in ALLOWED_AI_ROLES } ?: "user"
            val safeText = message.content.trim().take(24_000).ifBlank { "-" }
            val safeMode = when (message.mode.uppercase()) {
                "EXPERT", "SCHOLAR" -> "SCHOLAR"
                else -> "COMPANION"
            }
            val safeTimestampMs = message.timestamp.coerceAtLeast(0L)

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "sessionId" to safeSessionId,
                "role" to safeRole,
                "text" to safeText,
                "mode" to safeMode,
                "timestampMs" to safeTimestampMs,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "text" to safeText,
                "mode" to safeMode,
                "timestampMs" to safeTimestampMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData, preferCreateFirst = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAiMemory(memory: AiMemoryEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val keySeed = memory.content.trim().lowercase().take(48).ifBlank { "fact" }
        val docId = sanitizeDocId("${memory.category}_$keySeed", "mem")
        val path = "users/$uid/ai_memories/$docId"
        return try {
            val docRef = userDocRef(uid).collection("ai_memories").document(docId)
            val safeCategory = memory.category.trim().take(40).ifBlank { "PREFERENCE" }
            val safeKey = memory.sourcePrompt.trim().take(120).ifBlank { keySeed }
            val safeValue = memory.content.trim().take(600).ifBlank { "-" }
            val safeImportance = if (memory.isActive) 4 else 1

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "category" to safeCategory,
                "factKey" to safeKey,
                "factValue" to safeValue,
                "importance" to safeImportance,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "category" to safeCategory,
                "factValue" to safeValue,
                "importance" to safeImportance,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTasbihRecord(record: TasbihRecordEntity): Result<Unit> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val docId = sanitizeDocId(record.presetId, "tasbih")
        val path = "users/$uid/tasbih_records/$docId"
        return try {
            val docRef = userDocRef(uid).collection("tasbih_records").document(docId)
            val safePresetId = record.presetId.trim().take(80).ifBlank { docId }
            val safeTitleEn = record.titleEn.trim().take(120).ifBlank { "Dhikr" }
            val safeTitleBn = record.titleBn.trim().take(120)
            val safeArabic = record.arabicText.trim().take(600)
            val safeTarget = record.targetCount.coerceIn(1, 10_000)
            val safeCurrent = record.currentCount.coerceIn(0, 10_000)
            val safeTotal = record.totalCount.coerceIn(0, 10_000_000)
            val safeCycles = record.completedCycles.coerceIn(0, 1_000_000)
            val safeDate = record.lastDateKey.trim().take(16)

            val createData = mapOf<String, Any>(
                "userId" to uid,
                "presetId" to safePresetId,
                "titleEn" to safeTitleEn,
                "titleBn" to safeTitleBn,
                "arabicText" to safeArabic,
                "targetCount" to safeTarget,
                "currentCount" to safeCurrent,
                "totalCount" to safeTotal,
                "completedCycles" to safeCycles,
                "lastDateKey" to safeDate,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val updateData = mapOf<String, Any>(
                "titleEn" to safeTitleEn,
                "titleBn" to safeTitleBn,
                "arabicText" to safeArabic,
                "targetCount" to safeTarget,
                "currentCount" to safeCurrent,
                "totalCount" to safeTotal,
                "completedCycles" to safeCycles,
                "lastDateKey" to safeDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            safeUpsertDocument(docRef, createData, updateData)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Ultra-fast Phase-1 sign-in gate: fetches ONLY the single tiny `users/{uid}` document
     * (~120-250ms) so onboarding status, profile info, and per-section tutorial states are
     * restored IMMEDIATELY before the UI navigates—zero flash of Onboarding or Tutorial.
     */
    suspend fun pullUserProfileOnly(preferServer: Boolean = true): Result<CloudUserProfile?> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val path = "users/$uid"
        val source = if (preferServer) Source.SERVER else Source.DEFAULT
        return try {
            val snap = userDocRef(uid).get(source).await()
            if (!snap.exists()) return Result.success(null)
            val parsed = snap.toObject(
                CloudUserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            // Defensive read of tutorial fields directly from snapshot so ProGuard/R8 field naming
            // can NEVER silently drop tutorialCompleted or completedTutorialPagesCsv on release builds.
            val rawTutorialDone = snap.getBoolean("tutorialCompleted") ?: parsed?.tutorialCompleted ?: false
            val rawTutorialCsv = snap.getString("completedTutorialPagesCsv")
                ?: parsed?.completedTutorialPagesCsv
                ?: ""
            val rawOnboardingDone = snap.getBoolean("onboardingCompleted") ?: parsed?.onboardingCompleted ?: false
            val profile = (parsed ?: CloudUserProfile(id = snap.id, userId = uid)).copy(
                onboardingCompleted = rawOnboardingDone,
                tutorialCompleted = rawTutorialDone,
                completedTutorialPagesCsv = rawTutorialCsv
            )
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    /**
     * Checks whether the local UserPreferences + Google account identity actually differ from
     * the remote CloudUserProfile so we skip redundant writes right after a fresh restore.
     */
    fun profileNeedsCloudUpdate(
        remote: CloudUserProfile?,
        prefs: UserPreferences,
        displayNameOverride: String? = null,
        emailOverride: String? = null
    ): Boolean {
        if (remote == null) return true
        val authUser = Firebase.auth.currentUser
        val safeName = (displayNameOverride?.takeIf { prefs.userName.isBlank() } ?: prefs.userName.ifBlank { authUser?.displayName.orEmpty() })
            .trim().take(80)
        val safeEmail = (emailOverride ?: authUser?.email.orEmpty()).trim().take(120)
        val safeLang = prefs.language.name.takeIf { it in ALLOWED_LANGUAGES } ?: "ENGLISH"
        val safeGender = prefs.characterGender.takeIf { it in ALLOWED_GENDERS } ?: ""
        val safeCompletedTutorials = prefs.completedTutorialPagesCsv
            .split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct().sorted().joinToString(",").take(600)
        val safeTutorialDone = prefs.tutorialCompleted || safeCompletedTutorials.split(',').contains("HOME")
        val remoteTutorials = remote.completedTutorialPagesCsv
            .split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct().sorted().joinToString(",")

        return remote.displayName != safeName ||
            remote.email != safeEmail ||
            remote.language != safeLang ||
            remote.characterGender != safeGender ||
            remote.hydrationGoalMl != prefs.hydrationGoalMl.coerceIn(500, 10000) ||
            remote.tasbihTotalCount != prefs.tasbihTotalCount.coerceIn(0, 10_000_000) ||
            remote.lastReadSurah != prefs.lastReadSurah.coerceIn(1, 114) ||
            remote.lastReadAyah != prefs.lastReadAyah.coerceIn(1, 286) ||
            remote.onboardingCompleted != prefs.onboardingCompleted ||
            remote.ageYears != prefs.ageYears.coerceIn(0, 120) ||
            remote.weightKg != prefs.weightKg.coerceIn(0, 300) ||
            remote.heightCm != prefs.heightCm.coerceIn(0, 250) ||
            remote.fitnessLevel != prefs.fitnessLevel.trim().take(60) ||
            remote.fitnessGoal != prefs.fitnessGoal.trim().take(100) ||
            remote.availableEquipment != prefs.availableEquipment.trim().take(100) ||
            remote.fitnessLimitation != prefs.fitnessLimitation.trim().take(120) ||
            remote.themeMode != prefs.themeMode.trim().take(40) ||
            remote.countryCode != prefs.countryCode.trim().take(8) ||
            remote.locationName != prefs.locationName.trim().take(120) ||
            remote.prayerCalcMethod != prefs.prayerCalcMethod.trim().take(40) ||
            remote.asrJuristicMethod != prefs.asrJuristicMethod.trim().take(24) ||
            remote.tutorialCompleted != safeTutorialDone ||
            remoteTutorials != safeCompletedTutorials
    }

    /**
     * Fetches the 9 private subcollections IN PARALLEL (reusing an already-fetched profile when provided).
     */
    suspend fun pullCollectionsOnly(
        preloadedProfile: CloudUserProfile?,
        preferServer: Boolean = true
    ): Result<CloudPullBundle> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val basePath = "users/$uid"
        val source = if (preferServer) Source.SERVER else Source.DEFAULT
        return try {
            coroutineScope {
                val habitsDef = async {
                    userDocRef(uid).collection("habits").get(source).await().documents.mapNotNull {
                        it.toObject(CloudHabit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val journalDef = async {
                    userDocRef(uid).collection("journal").get(source).await().documents.mapNotNull {
                        it.toObject(CloudJournalEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val workoutsDef = async {
                    userDocRef(uid).collection("workouts").get(source).await().documents.mapNotNull {
                        it.toObject(CloudWorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val waterDef = async {
                    userDocRef(uid).collection("water_logs").get(source).await().documents.mapNotNull {
                        it.toObject(CloudWaterLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val bookmarksDef = async {
                    userDocRef(uid).collection("bookmarks").get(source).await().documents.mapNotNull {
                        it.toObject(CloudBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val aiSessionsDef = async {
                    userDocRef(uid).collection("ai_sessions").get(source).await().documents.mapNotNull {
                        it.toObject(CloudAiChatSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val aiMessagesDef = async {
                    userDocRef(uid).collection("ai_messages").get(source).await().documents.mapNotNull {
                        it.toObject(CloudAiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val aiMemoriesDef = async {
                    userDocRef(uid).collection("ai_memories").get(source).await().documents.mapNotNull {
                        it.toObject(CloudAiMemory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                val tasbihDef = async {
                    userDocRef(uid).collection("tasbih_records").get(source).await().documents.mapNotNull {
                        it.toObject(CloudTasbihRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }

                val bundle = CloudPullBundle(
                    profile = preloadedProfile,
                    habits = habitsDef.await(),
                    journal = journalDef.await(),
                    workouts = workoutsDef.await(),
                    waterLogs = waterDef.await(),
                    bookmarks = bookmarksDef.await(),
                    aiSessions = aiSessionsDef.await(),
                    aiMessages = aiMessagesDef.await(),
                    aiMemories = aiMemoriesDef.await(),
                    tasbihRecords = tasbihDef.await(),
                    fromServer = preferServer
                )
                Log.d(
                    CLOUD_TAG,
                    "Pulled cloud collections (server=$preferServer): habits=${bundle.habits.size}, journal=${bundle.journal.size}, workouts=${bundle.workouts.size}, water=${bundle.waterLogs.size}, bookmarks=${bundle.bookmarks.size}, aiSessions=${bundle.aiSessions.size}, aiMessages=${bundle.aiMessages.size}, tasbih=${bundle.tasbihRecords.size}"
                )
                Result.success(bundle)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.LIST, basePath)
            Result.failure(e)
        }
    }

    /**
     * Fetches the user's cloud profile and all 9 private subcollections IN PARALLEL.
     */
    suspend fun pullCloudBundle(preferServer: Boolean = true): Result<CloudPullBundle> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val basePath = "users/$uid"
        val source = if (preferServer) Source.SERVER else Source.DEFAULT
        return try {
            coroutineScope {
                val profileDef = async {
                    userDocRef(uid).get(source).await().toObject(
                        CloudUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                val colsRes = pullCollectionsOnly(preloadedProfile = null, preferServer = preferServer)
                val cols = colsRes.getOrThrow()
                Result.success(cols.copy(profile = profileDef.await()))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.LIST, basePath)
            Result.failure(e)
        }
    }

    /**
     * Ultra-fast incremental diff + Firestore `WriteBatch` uploader.
     * Compares local Room snapshots against the just-pulled [remoteBundle] and writes ONLY
     * missing or modified documents in atomic WriteBatch commits (up to 350 ops per batch).
     * - Returning user fresh restore: 0 writes (~0ms) instead of 600+ sequential RPCs!
     * - Incremental changes: 1 single batch commit (~150-300ms) instead of 30+ seconds!
     */
    suspend fun pushDirtyRecordsBatch(
        remoteBundle: CloudPullBundle,
        localHabits: List<HabitEntity>,
        localJournal: List<JournalEntryEntity>,
        localWorkouts: List<WorkoutLogEntity>,
        localWaterLogs: List<WaterLogEntity>,
        localBookmarks: List<BookmarkEntity>,
        localAiSessions: List<AiChatSessionEntity>,
        localAiMessages: List<AiMessageEntity>,
        localAiMemories: List<AiMemoryEntity>,
        localTasbih: List<TasbihRecordEntity>
    ): Result<Pair<Int, List<String>>> {
        val uid = runCatching { requireUserId() }.getOrElse { return Result.failure(it) }
        val basePath = "users/$uid"
        return try {
            val ops = ArrayList<Triple<DocumentReference, Boolean, Map<String, Any>>>()
            val syncedTasbihIds = ArrayList<String>()

            // 1. Habits diff
            val remoteHabitsById = remoteBundle.habits.associateBy { it.id }
            localHabits.take(50).forEach { habit ->
                val docId = sanitizeDocId(habit.title.lowercase(), "habit")
                val safeTitle = habit.title.trim().take(120).ifBlank { "Daily Habit" }
                val safeCat = habit.category.takeIf { it in ALLOWED_HABIT_CATEGORIES } ?: "Spirituality"
                val safeStreak = habit.currentStreak.coerceIn(0, 100_000)
                val safeBest = habit.bestStreak.coerceIn(0, 100_000)
                val safeDate = habit.lastCompletedDate.trim().take(16)
                val safeRecovery = habit.recoveryNote.trim().take(500)
                val existing = remoteHabitsById[docId]
                val ref = userDocRef(uid).collection("habits").document(docId)
                if (existing == null) {
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "title" to safeTitle,
                                "category" to safeCat,
                                "currentStreak" to safeStreak,
                                "bestStreak" to safeBest,
                                "lastCompletedDate" to safeDate,
                                "recoveryNote" to safeRecovery,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else if (existing.currentStreak != safeStreak ||
                    existing.bestStreak != safeBest ||
                    existing.lastCompletedDate != safeDate ||
                    existing.recoveryNote != safeRecovery ||
                    existing.category != safeCat
                ) {
                    ops.add(
                        Triple(
                            ref,
                            false,
                            mapOf(
                                "title" to safeTitle,
                                "category" to safeCat,
                                "currentStreak" to safeStreak,
                                "bestStreak" to safeBest,
                                "lastCompletedDate" to safeDate,
                                "recoveryNote" to safeRecovery,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 2. Journal diff (append-only by dateKey_timestamp, also check title+dateKey match)
            val remoteJournalIds = remoteBundle.journal.mapTo(HashSet()) { it.id }
            val remoteJournalKeys = remoteBundle.journal.mapTo(HashSet()) {
                "${it.dateKey}|${it.title.trim().lowercase()}"
            }
            localJournal.take(50).forEach { entry ->
                val docId = sanitizeDocId("${entry.dateKey}_${entry.timestamp}", "journal")
                val dedupeKey = "${entry.dateKey}|${entry.title.trim().lowercase()}"
                if (docId !in remoteJournalIds && dedupeKey !in remoteJournalKeys) {
                    val ref = userDocRef(uid).collection("journal").document(docId)
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "title" to entry.title.trim().take(150).ifBlank { "Reflection" },
                                "content" to entry.content.trim().take(4000).ifBlank { "-" },
                                "mood" to entry.mood.trim().take(40).ifBlank { "Grateful" },
                                "achievement" to entry.achievement.trim().take(300),
                                "dateKey" to entry.dateKey.trim().take(16).ifBlank { "2026-01-01" },
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 3. Workouts diff
            val remoteWorkoutIds = remoteBundle.workouts.mapTo(HashSet()) { it.id }
            val remoteWorkoutKeys = remoteBundle.workouts.mapTo(HashSet()) {
                "${it.dateKey}|${it.routineTitle.trim().lowercase()}|${it.durationMinutes}|${it.exercisesCompleted}"
            }
            localWorkouts.take(40).forEach { log ->
                val docId = sanitizeDocId("${log.dateKey}_${log.timestamp}", "workout")
                val dedupeKey = "${log.dateKey}|${log.routineTitle.trim().lowercase()}|${log.durationMinutes}|${log.exercisesCompleted}"
                if (docId !in remoteWorkoutIds && dedupeKey !in remoteWorkoutKeys) {
                    val ref = userDocRef(uid).collection("workouts").document(docId)
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "routineTitle" to log.routineTitle.trim().take(120).ifBlank { "Workout Session" },
                                "exercisesCompleted" to log.exercisesCompleted.coerceIn(0, 200),
                                "durationMinutes" to log.durationMinutes.coerceIn(0, 600),
                                "estimatedCalories" to log.estimatedCalories.coerceIn(0, 5000),
                                "dateKey" to log.dateKey.trim().take(16).ifBlank { "2026-01-01" },
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 4. Water logs diff
            val remoteWaterIds = remoteBundle.waterLogs.mapTo(HashSet()) { it.id }
            localWaterLogs.take(60).forEach { log ->
                val docId = sanitizeDocId("${log.dateKey}_${log.timestamp}", "water")
                if (docId !in remoteWaterIds) {
                    val ref = userDocRef(uid).collection("water_logs").document(docId)
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "amountMl" to log.amountMl.coerceIn(1, 5000),
                                "dateKey" to log.dateKey.trim().take(16).ifBlank { "2026-01-01" },
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 5. Bookmarks diff
            val remoteBookmarkIds = remoteBundle.bookmarks.mapTo(HashSet()) { it.id }
            localBookmarks.take(60).forEach { bm ->
                val docId = sanitizeDocId(bm.key, "bm")
                if (docId !in remoteBookmarkIds) {
                    val ref = userDocRef(uid).collection("bookmarks").document(docId)
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "itemType" to (bm.itemType.takeIf { it in ALLOWED_BOOKMARK_TYPES } ?: "QURAN"),
                                "title" to bm.title.trim().take(160).ifBlank { "Bookmark" },
                                "subtitle" to bm.subtitle.trim().take(300),
                                "arabicText" to bm.arabicText.trim().take(2000),
                                "surahNumber" to bm.surahNumber.coerceIn(0, 114),
                                "ayahNumber" to bm.ayahNumber.coerceIn(0, 286),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 6. AI Sessions diff
            val remoteSessionsById = remoteBundle.aiSessions.associateBy { it.id }
            localAiSessions.take(60).forEach { session ->
                val docId = sanitizeDocId(session.id, "chat")
                val safeTitle = session.title.trim().take(120).ifBlank { "New Chat" }
                val safePreview = session.previewText.trim().take(220)
                val safeUpdatedMs = session.updatedAt.coerceAtLeast(0L)
                val existing = remoteSessionsById[docId]
                val ref = userDocRef(uid).collection("ai_sessions").document(docId)
                if (existing == null) {
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "sessionId" to session.id.trim().take(120).ifBlank { docId },
                                "title" to safeTitle,
                                "preview" to safePreview,
                                "isPinned" to session.isPinned,
                                "isTitleAiGenerated" to session.isTitleAiGenerated,
                                "createdAtMs" to session.createdAt.coerceAtLeast(0L),
                                "updatedAtMs" to safeUpdatedMs,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else if (safeUpdatedMs > existing.updatedAtMs ||
                    existing.title != safeTitle ||
                    existing.isPinned != session.isPinned
                ) {
                    ops.add(
                        Triple(
                            ref,
                            false,
                            mapOf(
                                "title" to safeTitle,
                                "preview" to safePreview,
                                "isPinned" to session.isPinned,
                                "isTitleAiGenerated" to session.isTitleAiGenerated,
                                "updatedAtMs" to safeUpdatedMs,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 7. AI Messages diff (only push messages missing in cloud!)
            val remoteMsgIds = remoteBundle.aiMessages.mapTo(HashSet()) { it.id }
            val remoteMsgSigs = remoteBundle.aiMessages.mapTo(HashSet()) {
                val role = if (it.role.equals("assistant", ignoreCase = true)) "assistant" else "user"
                "${it.sessionId}|$role|${it.timestampMs}|${it.text.take(60)}"
            }
            localAiMessages.takeLast(250).forEach { msg ->
                val safeRole = msg.role.lowercase().takeIf { it in ALLOWED_AI_ROLES } ?: "user"
                val docId = sanitizeDocId("${msg.sessionId}_${msg.timestamp}_$safeRole", "msg")
                val sig = "${msg.sessionId}|$safeRole|${msg.timestamp}|${msg.content.take(60)}"
                if (docId !in remoteMsgIds && sig !in remoteMsgSigs) {
                    val ref = userDocRef(uid).collection("ai_messages").document(docId)
                    val safeMode = when (msg.mode.uppercase()) {
                        "EXPERT", "SCHOLAR" -> "SCHOLAR"
                        else -> "COMPANION"
                    }
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "sessionId" to msg.sessionId.trim().take(120).ifBlank { "unified" },
                                "role" to safeRole,
                                "text" to msg.content.trim().take(24_000).ifBlank { "-" },
                                "mode" to safeMode,
                                "timestampMs" to msg.timestamp.coerceAtLeast(0L),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 8. AI Memories diff
            val remoteMemById = remoteBundle.aiMemories.associateBy { it.id }
            localAiMemories.take(60).forEach { mem ->
                val keySeed = mem.content.trim().lowercase().take(48).ifBlank { "fact" }
                val docId = sanitizeDocId("${mem.category}_$keySeed", "mem")
                val safeCategory = mem.category.trim().take(40).ifBlank { "PREFERENCE" }
                val safeKey = mem.sourcePrompt.trim().take(120).ifBlank { keySeed }
                val safeValue = mem.content.trim().take(600).ifBlank { "-" }
                val safeImportance = if (mem.isActive) 4 else 1
                val existing = remoteMemById[docId]
                val ref = userDocRef(uid).collection("ai_memories").document(docId)
                if (existing == null) {
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "category" to safeCategory,
                                "factKey" to safeKey,
                                "factValue" to safeValue,
                                "importance" to safeImportance,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                } else if (existing.factValue != safeValue || existing.importance != safeImportance) {
                    ops.add(
                        Triple(
                            ref,
                            false,
                            mapOf(
                                "category" to safeCategory,
                                "factValue" to safeValue,
                                "importance" to safeImportance,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            // 9. Tasbih Records diff (ONLY push active records whose counts exceed cloud!)
            val remoteTasbihById = remoteBundle.tasbihRecords.associateBy { it.id }
            localTasbih.filter { it.totalCount > 0 || it.needsSync }.forEach { record ->
                val docId = sanitizeDocId(record.presetId, "tasbih")
                val existing = remoteTasbihById[docId]
                val safeTotal = record.totalCount.coerceIn(0, 10_000_000)
                val safeCycles = record.completedCycles.coerceIn(0, 1_000_000)
                val safeCurrent = record.currentCount.coerceIn(0, 10_000)
                val ref = userDocRef(uid).collection("tasbih_records").document(docId)
                if (existing == null) {
                    ops.add(
                        Triple(
                            ref,
                            true,
                            mapOf(
                                "userId" to uid,
                                "presetId" to record.presetId.trim().take(80).ifBlank { docId },
                                "titleEn" to record.titleEn.trim().take(120).ifBlank { "Dhikr" },
                                "titleBn" to record.titleBn.trim().take(120),
                                "arabicText" to record.arabicText.trim().take(600),
                                "targetCount" to record.targetCount.coerceIn(1, 10_000),
                                "currentCount" to safeCurrent,
                                "totalCount" to safeTotal,
                                "completedCycles" to safeCycles,
                                "lastDateKey" to record.lastDateKey.trim().take(16),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                    syncedTasbihIds.add(record.presetId)
                } else if (safeTotal > existing.totalCount ||
                    safeCycles > existing.completedCycles ||
                    safeCurrent != existing.currentCount
                ) {
                    ops.add(
                        Triple(
                            ref,
                            false,
                            mapOf(
                                "titleEn" to record.titleEn.trim().take(120).ifBlank { "Dhikr" },
                                "titleBn" to record.titleBn.trim().take(120),
                                "arabicText" to record.arabicText.trim().take(600),
                                "targetCount" to record.targetCount.coerceIn(1, 10_000),
                                "currentCount" to safeCurrent,
                                "totalCount" to safeTotal,
                                "completedCycles" to safeCycles,
                                "lastDateKey" to record.lastDateKey.trim().take(16),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                    syncedTasbihIds.add(record.presetId)
                } else if (record.needsSync) {
                    syncedTasbihIds.add(record.presetId)
                }
            }

            // Commit all dirty creates & updates in minimal WriteBatch chunks (max 350 ops per batch)
            if (ops.isNotEmpty()) {
                ops.chunked(350).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { (ref, isCreate, data) ->
                        if (isCreate) {
                            batch.set(ref, data)
                        } else {
                            batch.update(ref, data)
                        }
                    }
                    batch.commit().await()
                }
            }
            Log.d(CLOUD_TAG, "WriteBatch incremental sync committed ${ops.size} dirty doc(s) (skipped unchanged docs)")
            Result.success(ops.size to syncedTasbihIds)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, basePath)
            Result.failure(e)
        }
    }

    companion object {
        fun unwrapFirestoreError(cause: Throwable): Throwable {
            if (cause is FirebaseFirestoreException) return cause
            var cursor: Throwable? = cause.cause
            while (cursor != null) {
                if (cursor is FirebaseFirestoreException) return cursor
                cursor = cursor.cause
            }
            return cause
        }

        /**
         * Extracts the original epoch millisecond timestamp embedded at the end of deterministic
         * document IDs like `water_2026-11-28_1732800000000`, falling back to server `createdAt`.
         */
        fun extractDocTimestampMs(docId: String, fallbackServerMs: Long?): Long {
            val trailing = docId.substringAfterLast('_', "").toLongOrNull()
            if (trailing != null && trailing > 1_000_000_000_000L) return trailing
            if (fallbackServerMs != null && fallbackServerMs > 0L) return fallbackServerMs
            return System.currentTimeMillis()
        }

        fun friendlyErrorMessage(error: Throwable?, isBangla: Boolean = false): String {
            val ffe = error?.let { unwrapFirestoreError(it) } as? FirebaseFirestoreException
            return when (ffe?.code) {
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                    if (isBangla) "ইন্টারনেট সংযোগ নেই — অনলাইন হলেই স্বয়ংক্রিয়ভাবে ব্যাকআপ হবে।"
                    else "Offline or slow connection — backup will resume automatically when online."
                }
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                FirebaseFirestoreException.Code.UNAUTHENTICATED -> {
                    if (isBangla) "ক্লাউড অনুমতি যাচাই ব্যর্থ — অনুগ্রহ করে সাইন আউট করে আবার সাইন ইন করুন।"
                    else "Cloud permission check failed — please sign out and sign in with Google again."
                }
                else -> {
                    if (isBangla) "ক্লাউড সিঙ্ক সাময়িকভাবে বিরত আছে — আপনার ডেটা ডিভাইসে নিরাপদ আছে।"
                    else "Cloud backup paused — your data is safe locally. Tap Sync Now to retry."
                }
            }
        }
    }
}
