package com.example.ruhzena.data.local

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class RuhZenaBackupBundle(
    val formatVersion: Int = 2,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val preferences: UserPreferences,
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val mealLogs: List<MealLogEntity> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitChecks: List<HabitCheckEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val aiChatSessions: List<AiChatSessionEntity> = emptyList(),
    val aiMessages: List<AiMessageEntity> = emptyList(),
    val aiMemories: List<AiMemoryEntity> = emptyList(),
    val tasbihRecords: List<TasbihRecordEntity> = emptyList(),
    val offlineDuas: List<OfflineDuaEntity> = emptyList(),
    val educationLessonProgress: List<EducationLessonProgressEntity> = emptyList(),
    val educationExamAttempts: List<EducationExamAttemptEntity> = emptyList(),
    val educationStudyActivities: List<EducationStudyActivityEntity> = emptyList(),
    val arabicWordProgress: List<ArabicWordProgressEntity> = emptyList(),
    val arabicWritingProgress: List<ArabicWritingProgressEntity> = emptyList()
)

data class BackupRestoreSummary(
    val habitsRestored: Int,
    val journalRestored: Int,
    val wellnessLogsRestored: Int,
    val bookmarksRestored: Int,
    val aiChatsRestored: Int = 0,
    val tasbihRestored: Int = 0
)

class RuhZenaDataRepository(private val db: RuhZenaDatabase) {

    private val backupJson = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun runInTransaction(block: suspend () -> Unit) {
        db.withTransaction { block() }
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    // Water
    fun observeWaterLogsToday(): Flow<List<WaterLogEntity>> =
        db.waterLogDao().getLogsForDate(todayDateKey())

    fun observeWaterLogsLast7Days(): Flow<List<WaterLogEntity>> =
        db.waterLogDao().getLogsSince(dateKeyDaysAgo(6))

    fun observeWaterLogsLast30Days(): Flow<List<WaterLogEntity>> =
        db.waterLogDao().getLogsSince(dateKeyDaysAgo(29))

    fun observeWaterMlToday(): Flow<Int> =
        db.waterLogDao().getTotalMlForDate(todayDateKey())

    suspend fun getWaterMlTodaySnapshot(): Int =
        db.waterLogDao().getTotalMlForDateSnapshot(todayDateKey())

    suspend fun addWater(amountMl: Int) {
        db.waterLogDao().insert(WaterLogEntity(amountMl = amountMl, dateKey = todayDateKey()))
    }

    suspend fun addWaterAndReturn(amountMl: Int): WaterLogEntity {
        val entity = WaterLogEntity(
            amountMl = amountMl,
            dateKey = todayDateKey(),
            timestamp = System.currentTimeMillis()
        )
        db.waterLogDao().insert(entity)
        return entity
    }

    suspend fun getAllWaterLogsSnapshot(): List<WaterLogEntity> =
        db.waterLogDao().getAllSnapshot()

    suspend fun insertRestoredWaterLog(amountMl: Int, dateKey: String, timestamp: Long) {
        db.waterLogDao().insert(
            WaterLogEntity(
                amountMl = amountMl,
                dateKey = dateKey,
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteWaterLog(id: Long) = db.waterLogDao().deleteById(id)

    // Meals
    fun observeMealsToday(): Flow<List<MealLogEntity>> =
        db.mealLogDao().getMealsForDate(todayDateKey())

    fun observeMealsLast7Days(): Flow<List<MealLogEntity>> =
        db.mealLogDao().getMealsSince(dateKeyDaysAgo(6))

    fun observeMealsLast30Days(): Flow<List<MealLogEntity>> =
        db.mealLogDao().getMealsSince(dateKeyDaysAgo(29))

    suspend fun addMeal(meal: MealLogEntity) = db.mealLogDao().insert(meal)

    suspend fun deleteMeal(id: Long) = db.mealLogDao().deleteById(id)

    // Sleep
    fun observeSleepLogs(): Flow<List<SleepLogEntity>> =
        db.sleepLogDao().getRecentSleepLogs()

    suspend fun addSleepLog(log: SleepLogEntity) = db.sleepLogDao().insert(log)

    suspend fun deleteSleepLog(id: Long) = db.sleepLogDao().deleteById(id)

    // Workouts
    fun observeRecentWorkouts(): Flow<List<WorkoutLogEntity>> =
        db.workoutLogDao().getRecentWorkouts()

    fun observeWorkoutsLast7Days(): Flow<List<WorkoutLogEntity>> =
        db.workoutLogDao().getWorkoutsSince(dateKeyDaysAgo(6))

    fun observeWorkoutsLast30Days(): Flow<List<WorkoutLogEntity>> =
        db.workoutLogDao().getWorkoutsSince(dateKeyDaysAgo(29))

    fun observeWorkoutsTodayCount(): Flow<Int> =
        db.workoutLogDao().getWorkoutCountForDate(todayDateKey())

    suspend fun getAllWorkoutsSnapshot(): List<WorkoutLogEntity> =
        db.workoutLogDao().getAllSnapshot()

    suspend fun logWorkout(routineTitle: String, exercises: Int, durationMinutes: Int, calories: Int) {
        db.workoutLogDao().insert(
            WorkoutLogEntity(
                routineTitle = routineTitle,
                exercisesCompleted = exercises,
                durationMinutes = durationMinutes,
                estimatedCalories = calories,
                dateKey = todayDateKey()
            )
        )
    }

    suspend fun logWorkoutAndReturn(
        routineTitle: String,
        exercises: Int,
        durationMinutes: Int,
        calories: Int
    ): WorkoutLogEntity {
        val entity = WorkoutLogEntity(
            routineTitle = routineTitle,
            exercisesCompleted = exercises,
            durationMinutes = durationMinutes,
            estimatedCalories = calories,
            dateKey = todayDateKey(),
            timestamp = System.currentTimeMillis()
        )
        db.workoutLogDao().insert(entity)
        return entity
    }

    suspend fun insertRestoredWorkoutLog(
        routineTitle: String,
        exercisesCompleted: Int,
        durationMinutes: Int,
        estimatedCalories: Int,
        dateKey: String,
        timestamp: Long
    ) {
        db.workoutLogDao().insert(
            WorkoutLogEntity(
                routineTitle = routineTitle,
                exercisesCompleted = exercisesCompleted,
                durationMinutes = durationMinutes,
                estimatedCalories = estimatedCalories,
                dateKey = dateKey,
                timestamp = timestamp
            )
        )
    }

    // Habits
    fun observeHabits(): Flow<List<HabitEntity>> = db.habitDao().getAllHabits()

    suspend fun getAllHabitsSnapshot(): List<HabitEntity> = db.habitDao().getAllHabitsSnapshot()

    fun observeHabitChecksToday(): Flow<List<HabitCheckEntity>> =
        db.habitDao().getChecksForDate(todayDateKey())

    fun observeHabitChecksLast30Days(): Flow<List<HabitCheckEntity>> =
        db.habitDao().getChecksSince(dateKeyDaysAgo(29))

    suspend fun seedStarterHabitsIfEmpty(current: List<HabitEntity>) {
        if (current.isNotEmpty()) return
        val starters = listOf(
            HabitEntity(title = "Pray 5 Daily Prayers on Time", category = "Spirituality", reminderEnabled = true, reminderTime = "05:15"),
            HabitEntity(title = "Read 10 Minutes of Quran", category = "Spirituality", reminderEnabled = true, reminderTime = "06:00"),
            HabitEntity(title = "Drink Daily Water Goal", category = "Health", reminderEnabled = true, reminderTime = "10:00"),
            HabitEntity(title = "20-Min Mobility or Strength", category = "Health", reminderEnabled = false, reminderTime = "17:30")
        )
        starters.forEach { db.habitDao().insertHabit(it) }
    }

    suspend fun addHabit(title: String, category: String, reminderEnabled: Boolean, reminderTime: String) {
        db.habitDao().insertHabit(
            HabitEntity(
                title = title,
                category = category,
                reminderEnabled = reminderEnabled,
                reminderTime = reminderTime
            )
        )
    }

    suspend fun addHabitAndReturn(
        title: String,
        category: String,
        reminderEnabled: Boolean,
        reminderTime: String
    ): HabitEntity {
        val entity = HabitEntity(
            title = title,
            category = category,
            reminderEnabled = reminderEnabled,
            reminderTime = reminderTime
        )
        val insertedId = db.habitDao().insertHabit(entity)
        return entity.copy(id = insertedId)
    }

    /**
     * Non-destructively merges a cloud-backed habit into Room, preserving streaks,
     * lastCompletedDate, recoveryNote, and today's check state.
     */
    suspend fun mergeRestoredHabit(
        title: String,
        category: String,
        currentStreak: Int,
        bestStreak: Int,
        lastCompletedDate: String,
        recoveryNote: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val today = todayDateKey()
        val existing = db.habitDao().getAllHabitsSnapshot()
            .firstOrNull { it.title.trim().equals(cleanTitle, ignoreCase = true) }

        val resolvedHabitId: Long
        val resolvedLastDate: String
        if (existing == null) {
            resolvedLastDate = lastCompletedDate.trim()
            resolvedHabitId = db.habitDao().insertHabit(
                HabitEntity(
                    title = cleanTitle,
                    category = category.ifBlank { "Spirituality" },
                    reminderEnabled = false,
                    reminderTime = "08:00",
                    currentStreak = currentStreak.coerceAtLeast(0),
                    bestStreak = maxOf(bestStreak, currentStreak).coerceAtLeast(0),
                    lastCompletedDate = resolvedLastDate,
                    recoveryNote = recoveryNote
                )
            )
        } else {
            val mergedCurrent = maxOf(existing.currentStreak, currentStreak)
            val mergedBest = maxOf(existing.bestStreak, bestStreak, mergedCurrent)
            resolvedLastDate = maxOf(existing.lastCompletedDate, lastCompletedDate.trim())
            val mergedRecovery = existing.recoveryNote.ifBlank { recoveryNote }
            db.habitDao().updateHabit(
                existing.copy(
                    currentStreak = mergedCurrent,
                    bestStreak = mergedBest,
                    lastCompletedDate = resolvedLastDate,
                    recoveryNote = mergedRecovery
                )
            )
            resolvedHabitId = existing.id
        }

        if (resolvedLastDate == today && resolvedHabitId > 0L) {
            val todayChecks = db.habitDao().getAllChecksSnapshot()
            val alreadyCheckedToday = todayChecks.any { it.habitId == resolvedHabitId && it.dateKey == today }
            if (!alreadyCheckedToday) {
                db.habitDao().insertCheck(HabitCheckEntity(habitId = resolvedHabitId, dateKey = today))
            }
        }
    }

    suspend fun toggleHabitToday(habit: HabitEntity, currentlyCompleted: Boolean) {
        val today = todayDateKey()
        if (currentlyCompleted) {
            db.habitDao().removeCheck(habit.id, today)
            val newStreak = (habit.currentStreak - 1).coerceAtLeast(0)
            db.habitDao().updateHabit(habit.copy(currentStreak = newStreak))
        } else {
            db.habitDao().insertCheck(HabitCheckEntity(habitId = habit.id, dateKey = today))
            val newStreak = if (habit.lastCompletedDate == today) habit.currentStreak else habit.currentStreak + 1
            val best = maxOf(habit.bestStreak, newStreak)
            db.habitDao().updateHabit(
                habit.copy(
                    currentStreak = newStreak,
                    bestStreak = best,
                    lastCompletedDate = today
                )
            )
        }
    }

    suspend fun saveHabitRecovery(habit: HabitEntity, note: String) {
        db.habitDao().updateHabit(habit.copy(recoveryNote = note))
    }

    suspend fun deleteHabit(id: Long) = db.habitDao().deleteHabit(id)

    // Journal
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>> = db.journalDao().getAllEntries()

    suspend fun getAllJournalEntriesSnapshot(): List<JournalEntryEntity> =
        db.journalDao().getAllEntriesSnapshot()

    suspend fun addJournalEntry(title: String, content: String, mood: String, achievement: String) {
        db.journalDao().insert(
            JournalEntryEntity(
                title = title,
                content = content,
                mood = mood,
                achievement = achievement,
                dateKey = todayDateKey()
            )
        )
    }

    suspend fun addJournalEntryAndReturn(
        title: String,
        content: String,
        mood: String,
        achievement: String
    ): JournalEntryEntity {
        val entity = JournalEntryEntity(
            title = title,
            content = content,
            mood = mood,
            achievement = achievement,
            dateKey = todayDateKey(),
            timestamp = System.currentTimeMillis()
        )
        db.journalDao().insert(entity)
        return entity
    }

    suspend fun insertRestoredJournalEntry(
        title: String,
        content: String,
        mood: String,
        achievement: String,
        dateKey: String,
        timestamp: Long
    ) {
        db.journalDao().insert(
            JournalEntryEntity(
                title = title,
                content = content,
                mood = mood,
                achievement = achievement,
                dateKey = dateKey.ifBlank { todayDateKey() },
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteJournalEntry(id: Long) = db.journalDao().deleteById(id)

    suspend fun exportJournalAsJson(): String {
        val entries = db.journalDao().getAllEntriesSnapshot()
        return backupJson.encodeToString(entries)
    }

    // Full App Backup & Restore (includes ALL AI chats, memories, Tasbih, Duas, habits, journal, wellness & prefs)
    suspend fun exportFullBackupJson(prefs: UserPreferences): String {
        val bundle = RuhZenaBackupBundle(
            formatVersion = 2,
            preferences = prefs,
            waterLogs = db.waterLogDao().getAllSnapshot(),
            mealLogs = db.mealLogDao().getAllSnapshot(),
            sleepLogs = db.sleepLogDao().getAllSnapshot(),
            workoutLogs = db.workoutLogDao().getAllSnapshot(),
            habits = db.habitDao().getAllHabitsSnapshot(),
            habitChecks = db.habitDao().getAllChecksSnapshot(),
            journalEntries = db.journalDao().getAllEntriesSnapshot(),
            bookmarks = db.bookmarkDao().getAllSnapshot(),
            aiChatSessions = db.aiChatSessionDao().getSessionsSnapshot(),
            aiMessages = db.aiMessageDao().getAllMessagesSnapshot(),
            aiMemories = db.aiMemoryDao().getAllMemoriesSnapshot(),
            tasbihRecords = db.tasbihRecordDao().getAllSnapshot(),
            offlineDuas = db.offlineDuaDao().getAllSnapshot().filter { it.isFavorite || it.recitedCount > 0 },
            educationLessonProgress = db.educationDao().observeAllLessonProgress().first(),
            educationExamAttempts = db.educationDao().observeAllExamAttempts().first(),
            educationStudyActivities = db.educationDao().observeAllStudyActivity().first(),
            arabicWordProgress = db.educationDao().observeAllArabicWordProgress().first(),
            arabicWritingProgress = db.educationDao().observeAllArabicWritingProgress().first()
        )
        return backupJson.encodeToString(bundle)
    }

    suspend fun importFullBackupJson(
        rawJson: String,
        prefsRepo: UserPreferencesRepository
    ): Result<BackupRestoreSummary> = runCatching {
        val bundle = backupJson.decodeFromString<RuhZenaBackupBundle>(rawJson)
        db.withTransaction {
            db.waterLogDao().deleteAll()
            db.mealLogDao().deleteAll()
            db.sleepLogDao().deleteAll()
            db.workoutLogDao().deleteAll()
            db.habitDao().deleteAllChecks()
            db.habitDao().deleteAllHabits()
            db.journalDao().deleteAll()
            db.bookmarkDao().deleteAll()

            if (bundle.waterLogs.isNotEmpty()) db.waterLogDao().insertAll(bundle.waterLogs)
            if (bundle.mealLogs.isNotEmpty()) db.mealLogDao().insertAll(bundle.mealLogs)
            if (bundle.sleepLogs.isNotEmpty()) db.sleepLogDao().insertAll(bundle.sleepLogs)
            if (bundle.workoutLogs.isNotEmpty()) db.workoutLogDao().insertAll(bundle.workoutLogs)
            if (bundle.habits.isNotEmpty()) db.habitDao().insertHabits(bundle.habits)
            if (bundle.habitChecks.isNotEmpty()) db.habitDao().insertChecks(bundle.habitChecks)
            if (bundle.journalEntries.isNotEmpty()) db.journalDao().insertAll(bundle.journalEntries)
            if (bundle.bookmarks.isNotEmpty()) db.bookmarkDao().insertAll(bundle.bookmarks)

            if (bundle.aiChatSessions.isNotEmpty() || bundle.aiMessages.isNotEmpty()) {
                db.aiMessageDao().clearAllHistory()
                db.aiChatSessionDao().deleteAll()
                if (bundle.aiChatSessions.isNotEmpty()) {
                    db.aiChatSessionDao().insertAll(bundle.aiChatSessions)
                }
                if (bundle.aiMessages.isNotEmpty()) {
                    db.aiMessageDao().insertAll(bundle.aiMessages)
                }
            }
            if (bundle.aiMemories.isNotEmpty()) {
                db.aiMemoryDao().clearAll()
                db.aiMemoryDao().insertAll(bundle.aiMemories)
            }
            if (bundle.tasbihRecords.isNotEmpty()) {
                db.tasbihRecordDao().insertAll(bundle.tasbihRecords)
            }
            if (bundle.offlineDuas.isNotEmpty()) {
                db.offlineDuaDao().insertAll(bundle.offlineDuas)
            }
            // Non-destructively merge Education progress so offline local progress is never lost
            bundle.educationLessonProgress.forEach { incoming ->
                val local = db.educationDao().getLessonProgress(incoming.lessonId)
                val merged = if (local == null) {
                    incoming
                } else {
                    local.copy(
                        completed = local.completed || incoming.completed,
                        progressPercent = maxOf(local.progressPercent, incoming.progressPercent),
                        lastOpenedAt = maxOf(local.lastOpenedAt, incoming.lastOpenedAt),
                        bookmarked = local.bookmarked || incoming.bookmarked,
                        offlineSaved = local.offlineSaved || incoming.offlineSaved,
                        personalNote = local.personalNote.ifBlank { incoming.personalNote },
                        quizBestScore = maxOf(local.quizBestScore, incoming.quizBestScore),
                        quizAttempts = maxOf(local.quizAttempts, incoming.quizAttempts)
                    )
                }
                db.educationDao().upsertLessonProgress(merged)
            }
            if (bundle.educationExamAttempts.isNotEmpty()) {
                val existingAttempts = db.educationDao().observeAllExamAttempts().first()
                val existingKeys = existingAttempts.map { "${it.examId}|${it.timestamp}|${it.scorePercent}" }.toSet()
                bundle.educationExamAttempts.forEach { attempt ->
                    val key = "${attempt.examId}|${attempt.timestamp}|${attempt.scorePercent}"
                    if (key !in existingKeys) {
                        db.educationDao().insertExamAttempt(attempt.copy(id = 0))
                    }
                }
            }
            bundle.educationStudyActivities.forEach { incoming ->
                val local = db.educationDao().getStudyActivity(incoming.dateKey)
                val merged = if (local == null) incoming else local.copy(
                    minutesStudied = maxOf(local.minutesStudied, incoming.minutesStudied),
                    lessonsCompletedCount = maxOf(local.lessonsCompletedCount, incoming.lessonsCompletedCount),
                    quizzesTakenCount = maxOf(local.quizzesTakenCount, incoming.quizzesTakenCount),
                    updatedAt = maxOf(local.updatedAt, incoming.updatedAt)
                )
                db.educationDao().upsertStudyActivity(merged)
            }
            bundle.arabicWordProgress.forEach { incoming ->
                val local = db.educationDao().getArabicWordProgress(incoming.wordId)
                val merged = if (local == null) incoming else local.copy(
                    bookmarked = local.bookmarked || incoming.bookmarked,
                    mastered = local.mastered || incoming.mastered,
                    reviewCount = maxOf(local.reviewCount, incoming.reviewCount),
                    lastSearchedAt = maxOf(local.lastSearchedAt, incoming.lastSearchedAt)
                )
                db.educationDao().upsertArabicWordProgress(merged)
            }
            bundle.arabicWritingProgress.forEach { incoming ->
                val local = db.educationDao().getArabicWritingProgress(incoming.itemKey)
                val merged = if (local == null) incoming else local.copy(
                    attempts = maxOf(local.attempts, incoming.attempts),
                    bestCoverageScore = maxOf(local.bestCoverageScore, incoming.bestCoverageScore),
                    mastered = local.mastered || incoming.mastered,
                    updatedAt = maxOf(local.updatedAt, incoming.updatedAt)
                )
                db.educationDao().upsertArabicWritingProgress(merged)
            }
        }
        prefsRepo.restoreFromBackup(bundle.preferences.copy(onboardingCompleted = true))
        BackupRestoreSummary(
            habitsRestored = bundle.habits.size,
            journalRestored = bundle.journalEntries.size,
            wellnessLogsRestored = bundle.waterLogs.size + bundle.mealLogs.size + bundle.sleepLogs.size + bundle.workoutLogs.size,
            bookmarksRestored = bundle.bookmarks.size,
            aiChatsRestored = bundle.aiChatSessions.size,
            tasbihRestored = bundle.tasbihRecords.size
        )
    }

    // Bookmarks
    fun observeBookmarks(): Flow<List<BookmarkEntity>> = db.bookmarkDao().getAllBookmarks()

    suspend fun getAllBookmarksSnapshot(): List<BookmarkEntity> = db.bookmarkDao().getAllSnapshot()

    suspend fun toggleBookmark(bookmark: BookmarkEntity, currentlySaved: Boolean) {
        if (currentlySaved) {
            db.bookmarkDao().deleteByKey(bookmark.key)
        } else {
            db.bookmarkDao().insert(bookmark)
        }
    }

    // AI Chat Pages (Multi-Session History)
    fun observeAiChatSessions(): Flow<List<AiChatSessionEntity>> =
        db.aiChatSessionDao().observeSessions()

    suspend fun getAiChatSessionsSnapshot(): List<AiChatSessionEntity> =
        db.aiChatSessionDao().getSessionsSnapshot()

    suspend fun getAiChatSession(id: String): AiChatSessionEntity? =
        db.aiChatSessionDao().getSession(id)

    suspend fun upsertAiChatSession(session: AiChatSessionEntity) =
        db.aiChatSessionDao().upsert(session)

    suspend fun renameAiChatSession(id: String, title: String, isAiGenerated: Boolean = false) =
        db.aiChatSessionDao().renameSession(id, title, System.currentTimeMillis(), isAiGenerated)

    suspend fun setAiChatSessionPinned(id: String, pinned: Boolean) =
        db.aiChatSessionDao().setPinned(id, pinned, System.currentTimeMillis())

    suspend fun insertAiChatSessions(sessions: List<AiChatSessionEntity>) =
        db.aiChatSessionDao().insertAll(sessions)

    suspend fun deleteAiChatSession(id: String) {
        db.withTransaction {
            db.aiMessageDao().clearSessionHistory(id)
            db.aiConversationSummaryDao().deleteForSession(id)
            db.aiChatSessionDao().deleteById(id)
        }
    }

    // AI Messages (Multi-Session + Legacy Support)
    fun observeAllAiMessages(): Flow<List<AiMessageEntity>> =
        db.aiMessageDao().getAllMessages()

    suspend fun getAllAiMessagesSnapshot(): List<AiMessageEntity> =
        db.aiMessageDao().getAllMessagesSnapshot()

    fun observeAiMessagesForSession(sessionId: String): Flow<List<AiMessageEntity>> =
        db.aiMessageDao().getMessagesForSession(sessionId)

    suspend fun getAiMessagesForSessionSnapshot(sessionId: String): List<AiMessageEntity> =
        db.aiMessageDao().getMessagesForSessionSnapshot(sessionId)

    fun observeAiMessages(mode: String): Flow<List<AiMessageEntity>> =
        db.aiMessageDao().getMessagesForMode(mode)

    suspend fun saveAiMessage(message: AiMessageEntity): Long = db.aiMessageDao().insert(message)

    suspend fun insertAiMessages(messages: List<AiMessageEntity>) = db.aiMessageDao().insertAll(messages)

    suspend fun deleteAiMessageById(id: Long) = db.aiMessageDao().deleteById(id)

    suspend fun deleteAiSessionMessagesFrom(sessionId: String, fromMessageId: Long) =
        db.aiMessageDao().deleteSessionMessagesFrom(sessionId, fromMessageId)

    suspend fun clearAiSessionHistory(sessionId: String) {
        db.withTransaction {
            db.aiMessageDao().clearSessionHistory(sessionId)
            db.aiConversationSummaryDao().deleteForSession(sessionId)
        }
    }

    suspend fun clearAiHistory(mode: String) = db.aiMessageDao().clearModeHistory(mode)

    suspend fun clearAllAiHistory() {
        db.withTransaction {
            db.aiMessageDao().clearAllHistory()
            db.aiChatSessionDao().deleteAll()
            db.aiConversationSummaryDao().clearAll()
        }
    }

    // Persistent AI Long-Term Memories (User-Approved)
    fun observeAiMemories(): Flow<List<AiMemoryEntity>> = db.aiMemoryDao().getAllMemories()

    suspend fun getAllAiMemoriesSnapshot(): List<AiMemoryEntity> =
        db.aiMemoryDao().getAllMemoriesSnapshot()

    suspend fun getActiveApprovedMemoriesSnapshot(): List<AiMemoryEntity> =
        db.aiMemoryDao().getActiveApprovedMemoriesSnapshot()

    suspend fun saveAiMemory(memory: AiMemoryEntity): Long = db.aiMemoryDao().insert(memory)

    suspend fun updateAiMemory(memory: AiMemoryEntity) = db.aiMemoryDao().update(memory)

    suspend fun deleteAiMemory(id: Long) = db.aiMemoryDao().deleteById(id)

    suspend fun clearAllAiMemories() = db.aiMemoryDao().clearAll()

    // Offline Islamic Room Synchronization Layer (Duas, Tasbih & Sync Metadata)
    fun observeOfflineDuas(): Flow<List<OfflineDuaEntity>> = db.offlineDuaDao().observeAllDuas()

    suspend fun getOfflineDuasSnapshot(): List<OfflineDuaEntity> = db.offlineDuaDao().getAllSnapshot()

    suspend fun getOfflineDuaCount(): Int = db.offlineDuaDao().getCount()

    suspend fun seedOfflineDuasIfNeeded(duas: List<com.example.ruhzena.data.islamic.DuaItem>): Int {
        val entities = duas.map { d ->
            OfflineDuaEntity(
                id = d.id,
                categoryEn = d.categoryEn,
                categoryBn = d.categoryBn,
                titleEn = d.titleEn,
                titleBn = d.titleBn,
                arabicText = d.arabicText,
                transliterationEn = d.transliterationEn,
                transliterationBn = d.transliterationBn,
                translationEn = d.translationEn,
                translationBn = d.translationBn,
                explanationEn = d.explanationEn,
                explanationBn = d.explanationBn,
                sourceRef = d.sourceRef,
                grading = d.grading,
                sourceUrl = d.sourceUrl
            )
        }
        db.offlineDuaDao().insertMissing(entities)
        return db.offlineDuaDao().getCount()
    }

    suspend fun recordDuaRecited(duaId: String) = db.offlineDuaDao().incrementRecited(duaId)

    fun observeTasbihRecords(): Flow<List<TasbihRecordEntity>> = db.tasbihRecordDao().observeAllRecords()

    suspend fun getTasbihRecordsSnapshot(): List<TasbihRecordEntity> = db.tasbihRecordDao().getAllSnapshot()

    suspend fun seedTasbihPresetsIfNeeded(presets: List<com.example.ruhzena.data.islamic.TasbihDhikrPreset>): Int {
        val entities = presets.map { p ->
            TasbihRecordEntity(
                presetId = p.id,
                titleEn = p.titleEn,
                titleBn = p.titleBn,
                arabicText = p.arabicText,
                targetCount = p.suggestedTarget
            )
        }
        db.tasbihRecordDao().insertMissing(entities)
        return db.tasbihRecordDao().getCount()
    }

    suspend fun recordTasbihTapInRoom(
        presetId: String,
        titleEn: String,
        titleBn: String,
        arabicText: String,
        targetCount: Int,
        completedCycle: Boolean
    ): TasbihRecordEntity {
        val existing = db.tasbihRecordDao().getByPresetId(presetId)
        val nextCurrent = if (completedCycle) 0 else ((existing?.currentCount ?: 0) + 1)
        val updated = (existing ?: TasbihRecordEntity(
            presetId = presetId,
            titleEn = titleEn,
            titleBn = titleBn,
            arabicText = arabicText,
            targetCount = targetCount
        )).copy(
            targetCount = targetCount,
            currentCount = nextCurrent,
            totalCount = (existing?.totalCount ?: 0) + 1,
            completedCycles = (existing?.completedCycles ?: 0) + if (completedCycle) 1 else 0,
            lastDateKey = todayDateKey(),
            updatedAt = System.currentTimeMillis(),
            needsSync = true
        )
        db.tasbihRecordDao().upsert(updated)
        return updated
    }

    suspend fun upsertTasbihRecord(record: TasbihRecordEntity) = db.tasbihRecordDao().upsert(record)

    suspend fun markTasbihSynced(presetId: String) = db.tasbihRecordDao().markSynced(presetId)

    fun observeGlobalSyncState(): Flow<SyncStateEntity?> = db.syncStateDao().observeGlobalSyncState()

    suspend fun getGlobalSyncState(): SyncStateEntity? = db.syncStateDao().getGlobalSyncState()

    suspend fun saveGlobalSyncState(state: SyncStateEntity) = db.syncStateDao().upsert(state)

    suspend fun getCachedSurahsCount(): Int = db.cachedSurahDao().getCachedCount()

    // Rolling Conversation Summary
    fun observeConversationSummary(sessionId: String = "unified"): Flow<AiConversationSummaryEntity?> =
        db.aiConversationSummaryDao().observeSummary(sessionId)

    suspend fun getConversationSummary(sessionId: String = "unified"): AiConversationSummaryEntity? =
        db.aiConversationSummaryDao().getSummary(sessionId)

    suspend fun upsertConversationSummary(summary: AiConversationSummaryEntity) =
        db.aiConversationSummaryDao().upsert(summary)

    // Persistent Multi-Step Agent Task State
    fun observeAiTasks(): Flow<List<AiTaskStateEntity>> = db.aiTaskStateDao().observeAllTasks()

    fun observeActiveAiTask(): Flow<AiTaskStateEntity?> = db.aiTaskStateDao().observeActiveTask()

    suspend fun getActiveAiTaskSnapshot(): AiTaskStateEntity? = db.aiTaskStateDao().getActiveTaskSnapshot()

    suspend fun upsertAiTask(task: AiTaskStateEntity): Long = db.aiTaskStateDao().upsert(task)

    suspend fun updateAiTaskStatus(id: Long, status: String) = db.aiTaskStateDao().updateStatus(id, status)

    suspend fun deleteAiTask(id: Long) = db.aiTaskStateDao().deleteById(id)

    // Persisted Provider Health & Cooldowns
    fun observeProviderHealth(): Flow<List<AiProviderHealthEntity>> =
        db.aiProviderHealthDao().observeAllHealth()

    suspend fun getProviderHealthSnapshot(): List<AiProviderHealthEntity> =
        db.aiProviderHealthDao().getAllHealthSnapshot()

    suspend fun upsertProviderHealth(entity: AiProviderHealthEntity) =
        db.aiProviderHealthDao().upsert(entity)

    suspend fun clearProviderHealth() = db.aiProviderHealthDao().clearAll()

    suspend fun clearJournalEntries() = db.journalDao().deleteAll()

    suspend fun clearHabitsAndChecks() {
        db.withTransaction {
            db.habitDao().deleteAllChecks()
            db.habitDao().deleteAllHabits()
        }
    }

    suspend fun clearWellnessLogs() {
        db.withTransaction {
            db.waterLogDao().deleteAll()
            db.mealLogDao().deleteAll()
            db.sleepLogDao().deleteAll()
            db.workoutLogDao().deleteAll()
        }
    }

    // Education System Persistence
    fun observeEducationLessonProgress(): Flow<List<EducationLessonProgressEntity>> =
        db.educationDao().observeAllLessonProgress()

    fun observeEducationExamAttempts(): Flow<List<EducationExamAttemptEntity>> =
        db.educationDao().observeAllExamAttempts()

    fun observeEducationStudyActivity(): Flow<List<EducationStudyActivityEntity>> =
        db.educationDao().observeAllStudyActivity()

    fun observeArabicWordProgress(): Flow<List<ArabicWordProgressEntity>> =
        db.educationDao().observeAllArabicWordProgress()

    fun observeArabicWritingProgress(): Flow<List<ArabicWritingProgressEntity>> =
        db.educationDao().observeAllArabicWritingProgress()

    fun observeEducationSearchHistory(): Flow<List<EducationSearchHistoryEntity>> =
        db.educationDao().observeSearchHistory()

    suspend fun recordEducationLessonOpened(lessonId: String, initialProgressPercent: Int = 25) {
        val existing = db.educationDao().getLessonProgress(lessonId)
        val updated = (existing ?: EducationLessonProgressEntity(lessonId = lessonId)).copy(
            progressPercent = maxOf(existing?.progressPercent ?: 0, initialProgressPercent.coerceIn(0, 100)),
            lastOpenedAt = System.currentTimeMillis()
        )
        db.educationDao().upsertLessonProgress(updated)
    }

    suspend fun updateEducationLessonCompletion(
        lessonId: String,
        completed: Boolean,
        estimatedMinutes: Int = 5
    ) {
        val existing = db.educationDao().getLessonProgress(lessonId)
        val wasCompleted = existing?.completed == true
        val updated = (existing ?: EducationLessonProgressEntity(lessonId = lessonId)).copy(
            completed = completed,
            progressPercent = if (completed) 100 else (existing?.progressPercent ?: 50).coerceAtMost(90),
            lastOpenedAt = System.currentTimeMillis()
        )
        db.educationDao().upsertLessonProgress(updated)
        if (completed && !wasCompleted) {
            recordStudyActivity(minutesAdded = estimatedMinutes.coerceIn(2, 45), lessonsCompletedAdded = 1, quizzesAdded = 0)
        }
    }

    suspend fun toggleEducationLessonBookmark(lessonId: String) {
        val existing = db.educationDao().getLessonProgress(lessonId)
        val updated = (existing ?: EducationLessonProgressEntity(lessonId = lessonId)).copy(
            bookmarked = !(existing?.bookmarked ?: false)
        )
        db.educationDao().upsertLessonProgress(updated)
    }

    suspend fun toggleEducationLessonOfflineSaved(lessonId: String) {
        val existing = db.educationDao().getLessonProgress(lessonId)
        val updated = (existing ?: EducationLessonProgressEntity(lessonId = lessonId)).copy(
            offlineSaved = !(existing?.offlineSaved ?: false)
        )
        db.educationDao().upsertLessonProgress(updated)
    }

    suspend fun saveEducationLessonNote(lessonId: String, note: String) {
        val existing = db.educationDao().getLessonProgress(lessonId)
        val updated = (existing ?: EducationLessonProgressEntity(lessonId = lessonId)).copy(
            personalNote = note.trim()
        )
        db.educationDao().upsertLessonProgress(updated)
    }

    suspend fun recordEducationExamAttempt(
        examId: String,
        examType: String,
        levelNumber: Int,
        moduleId: String,
        scorePercent: Int,
        passed: Boolean,
        totalQuestions: Int,
        correctCount: Int,
        weakTopicIds: List<String>,
        linkedLessonId: String? = null
    ) {
        db.educationDao().insertExamAttempt(
            EducationExamAttemptEntity(
                examId = examId,
                examType = examType,
                levelNumber = levelNumber,
                moduleId = moduleId,
                scorePercent = scorePercent,
                passed = passed,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                weakTopicIdsCsv = weakTopicIds.distinct().joinToString(","),
                timestamp = System.currentTimeMillis()
            )
        )
        if (linkedLessonId != null) {
            val existing = db.educationDao().getLessonProgress(linkedLessonId)
            val updated = (existing ?: EducationLessonProgressEntity(lessonId = linkedLessonId)).copy(
                completed = (existing?.completed == true) || passed,
                progressPercent = if (passed) 100 else maxOf(existing?.progressPercent ?: 0, 75),
                quizBestScore = maxOf(existing?.quizBestScore ?: 0, scorePercent),
                quizAttempts = (existing?.quizAttempts ?: 0) + 1,
                lastOpenedAt = System.currentTimeMillis()
            )
            db.educationDao().upsertLessonProgress(updated)
        }
        recordStudyActivity(
            minutesAdded = if (examType == "LEVEL_EXAM") 10 else 4,
            lessonsCompletedAdded = if (passed && linkedLessonId != null) 1 else 0,
            quizzesAdded = 1
        )
    }

    suspend fun recordStudyActivity(minutesAdded: Int, lessonsCompletedAdded: Int = 0, quizzesAdded: Int = 0) {
        val today = todayDateKey()
        val existing = db.educationDao().getStudyActivity(today)
        val updated = (existing ?: EducationStudyActivityEntity(dateKey = today)).copy(
            minutesStudied = (existing?.minutesStudied ?: 0) + minutesAdded.coerceAtLeast(0),
            lessonsCompletedCount = (existing?.lessonsCompletedCount ?: 0) + lessonsCompletedAdded.coerceAtLeast(0),
            quizzesTakenCount = (existing?.quizzesTakenCount ?: 0) + quizzesAdded.coerceAtLeast(0),
            updatedAt = System.currentTimeMillis()
        )
        db.educationDao().upsertStudyActivity(updated)
    }

    suspend fun toggleArabicWordBookmark(wordId: String, collectionName: String = "Saved Words") {
        val existing = db.educationDao().getArabicWordProgress(wordId)
        val updated = (existing ?: ArabicWordProgressEntity(wordId = wordId)).copy(
            bookmarked = !(existing?.bookmarked ?: false),
            collectionName = collectionName.ifBlank { "Saved Words" }
        )
        db.educationDao().upsertArabicWordProgress(updated)
    }

    suspend fun markArabicWordReviewed(wordId: String, mastered: Boolean? = null) {
        val existing = db.educationDao().getArabicWordProgress(wordId)
        val updated = (existing ?: ArabicWordProgressEntity(wordId = wordId)).copy(
            mastered = mastered ?: (existing?.mastered ?: false),
            reviewCount = (existing?.reviewCount ?: 0) + 1,
            lastSearchedAt = System.currentTimeMillis()
        )
        db.educationDao().upsertArabicWordProgress(updated)
    }

    suspend fun recordArabicWritingPractice(itemKey: String, coverageScore: Int, markMastered: Boolean = false) {
        val existing = db.educationDao().getArabicWritingProgress(itemKey)
        val nextBest = maxOf(existing?.bestCoverageScore ?: 0, coverageScore.coerceIn(0, 100))
        val updated = (existing ?: ArabicWritingProgressEntity(itemKey = itemKey)).copy(
            attempts = (existing?.attempts ?: 0) + 1,
            bestCoverageScore = nextBest,
            mastered = (existing?.mastered == true) || markMastered || nextBest >= 65,
            updatedAt = System.currentTimeMillis()
        )
        db.educationDao().upsertArabicWritingProgress(updated)
        recordStudyActivity(minutesAdded = 2)
    }

    suspend fun saveEducationSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        db.educationDao().upsertSearchHistory(
            EducationSearchHistoryEntity(query = trimmed, timestamp = System.currentTimeMillis())
        )
    }

    suspend fun deleteEducationSearchQuery(query: String) {
        db.educationDao().deleteSearchHistoryItem(query)
    }

    suspend fun clearEducationSearchHistory() {
        db.educationDao().clearSearchHistory()
    }

    suspend fun clearAllUserData() {
        db.withTransaction {
            db.waterLogDao().deleteAll()
            db.mealLogDao().deleteAll()
            db.sleepLogDao().deleteAll()
            db.workoutLogDao().deleteAll()
            db.habitDao().deleteAllChecks()
            db.habitDao().deleteAllHabits()
            db.journalDao().deleteAll()
            db.bookmarkDao().deleteAll()
            db.aiMessageDao().clearAllHistory()
            db.aiChatSessionDao().deleteAll()
            db.aiMemoryDao().clearAll()
            db.aiConversationSummaryDao().clearAll()
            db.aiTaskStateDao().clearAll()
            db.aiProviderHealthDao().clearAll()
            db.educationDao().clearLessonProgress()
            db.educationDao().clearExamAttempts()
            db.educationDao().clearStudyActivity()
            db.educationDao().clearArabicWordProgress()
            db.educationDao().clearArabicWritingProgress()
            db.educationDao().clearSearchHistory()
        }
    }
}
