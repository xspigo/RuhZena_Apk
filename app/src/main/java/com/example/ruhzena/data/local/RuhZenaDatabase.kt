package com.example.ruhzena.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WaterLogEntity::class,
        MealLogEntity::class,
        SleepLogEntity::class,
        WorkoutLogEntity::class,
        HabitEntity::class,
        HabitCheckEntity::class,
        JournalEntryEntity::class,
        BookmarkEntity::class,
        AiChatSessionEntity::class,
        AiMessageEntity::class,
        CachedSurahEntity::class,
        OfflineDuaEntity::class,
        TasbihRecordEntity::class,
        SyncStateEntity::class,
        AiMemoryEntity::class,
        AiConversationSummaryEntity::class,
        AiTaskStateEntity::class,
        AiProviderHealthEntity::class,
        EducationLessonProgressEntity::class,
        EducationExamAttemptEntity::class,
        EducationStudyActivityEntity::class,
        ArabicWordProgressEntity::class,
        ArabicWritingProgressEntity::class,
        EducationSearchHistoryEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class RuhZenaDatabase : RoomDatabase() {
    abstract fun waterLogDao(): WaterLogDao
    abstract fun mealLogDao(): MealLogDao
    abstract fun sleepLogDao(): SleepLogDao
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun habitDao(): HabitDao
    abstract fun journalDao(): JournalDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun aiChatSessionDao(): AiChatSessionDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun cachedSurahDao(): CachedSurahDao
    abstract fun offlineDuaDao(): OfflineDuaDao
    abstract fun tasbihRecordDao(): TasbihRecordDao
    abstract fun syncStateDao(): SyncStateDao
    abstract fun aiMemoryDao(): AiMemoryDao
    abstract fun aiConversationSummaryDao(): AiConversationSummaryDao
    abstract fun aiTaskStateDao(): AiTaskStateDao
    abstract fun aiProviderHealthDao(): AiProviderHealthDao
    abstract fun educationDao(): EducationDao

    companion object {
        @Volatile
        private var INSTANCE: RuhZenaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `category` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `sourcePrompt` TEXT NOT NULL,
                        `isApproved` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_conversation_summaries` (
                        `sessionId` TEXT NOT NULL,
                        `summaryText` TEXT NOT NULL,
                        `coveredUpToMessageId` INTEGER NOT NULL,
                        `activeTopicsCsv` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`sessionId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_task_states` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `objective` TEXT NOT NULL,
                        `constraints` TEXT NOT NULL,
                        `completedStepsJson` TEXT NOT NULL,
                        `remainingStepsJson` TEXT NOT NULL,
                        `findingsJson` TEXT NOT NULL,
                        `workingNotes` TEXT NOT NULL,
                        `nextAction` TEXT NOT NULL,
                        `unresolvedQuestionsJson` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_provider_health` (
                        `modelKey` TEXT NOT NULL,
                        `providerId` TEXT NOT NULL,
                        `modelId` TEXT NOT NULL,
                        `consecutiveFailures` INTEGER NOT NULL,
                        `cooldownUntilMillis` INTEGER NOT NULL,
                        `lastLatencyMs` INTEGER NOT NULL,
                        `lastErrorKind` TEXT NOT NULL,
                        `lastErrorSummary` TEXT NOT NULL,
                        `totalSuccesses` INTEGER NOT NULL,
                        `totalFailures` INTEGER NOT NULL,
                        `sessionDisabled` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`modelKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_sessions` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `previewText` TEXT NOT NULL,
                        `personalityId` TEXT NOT NULL,
                        `messageCount` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `ai_chat_sessions`
                        (`id`, `title`, `previewText`, `personalityId`, `messageCount`, `createdAt`, `updatedAt`)
                    SELECT
                        `sessionId`,
                        'Previous Conversation',
                        COALESCE((SELECT substr(`content`, 1, 90) FROM `ai_messages` m2 WHERE m2.`sessionId` = m.`sessionId` ORDER BY m2.`timestamp` DESC LIMIT 1), ''),
                        'PEACE_COMPANION',
                        COUNT(*),
                        MIN(`timestamp`),
                        MAX(`timestamp`)
                    FROM `ai_messages` m
                    GROUP BY `sessionId`
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `ai_chat_sessions` ADD COLUMN `isPinned` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `ai_chat_sessions` ADD COLUMN `isTitleAiGenerated` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `offline_duas` (
                        `id` TEXT NOT NULL,
                        `categoryEn` TEXT NOT NULL,
                        `categoryBn` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `titleBn` TEXT NOT NULL,
                        `arabicText` TEXT NOT NULL,
                        `transliterationEn` TEXT NOT NULL,
                        `transliterationBn` TEXT NOT NULL,
                        `translationEn` TEXT NOT NULL,
                        `translationBn` TEXT NOT NULL,
                        `explanationEn` TEXT NOT NULL,
                        `explanationBn` TEXT NOT NULL,
                        `sourceRef` TEXT NOT NULL,
                        `grading` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `recitedCount` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasbih_records` (
                        `presetId` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `titleBn` TEXT NOT NULL,
                        `arabicText` TEXT NOT NULL,
                        `targetCount` INTEGER NOT NULL,
                        `currentCount` INTEGER NOT NULL,
                        `totalCount` INTEGER NOT NULL,
                        `completedCycles` INTEGER NOT NULL,
                        `lastDateKey` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `needsSync` INTEGER NOT NULL,
                        PRIMARY KEY(`presetId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sync_state` (
                        `key` TEXT NOT NULL,
                        `lastStableSyncEpochMs` INTEGER NOT NULL,
                        `quranSurahsSyncedCount` INTEGER NOT NULL,
                        `duaRecordsCount` INTEGER NOT NULL,
                        `tasbihRecordsCount` INTEGER NOT NULL,
                        `aiSessionsSyncedCount` INTEGER NOT NULL,
                        `lastStatusNote` TEXT NOT NULL,
                        PRIMARY KEY(`key`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `education_lesson_progress` (
                        `lessonId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `lastOpenedAt` INTEGER NOT NULL,
                        `bookmarked` INTEGER NOT NULL,
                        `offlineSaved` INTEGER NOT NULL,
                        `personalNote` TEXT NOT NULL,
                        `quizBestScore` INTEGER NOT NULL,
                        `quizAttempts` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `education_exam_attempts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `examId` TEXT NOT NULL,
                        `examType` TEXT NOT NULL,
                        `levelNumber` INTEGER NOT NULL,
                        `moduleId` TEXT NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `passed` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `weakTopicIdsCsv` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `education_study_activity` (
                        `dateKey` TEXT NOT NULL,
                        `minutesStudied` INTEGER NOT NULL,
                        `lessonsCompletedCount` INTEGER NOT NULL,
                        `quizzesTakenCount` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `arabic_word_progress` (
                        `wordId` TEXT NOT NULL,
                        `bookmarked` INTEGER NOT NULL,
                        `collectionName` TEXT NOT NULL,
                        `mastered` INTEGER NOT NULL,
                        `reviewCount` INTEGER NOT NULL,
                        `lastSearchedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`wordId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `arabic_writing_progress` (
                        `itemKey` TEXT NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `bestCoverageScore` INTEGER NOT NULL,
                        `mastered` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`itemKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `education_search_history` (
                        `query` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        PRIMARY KEY(`query`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RuhZenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RuhZenaDatabase::class.java,
                    "ruhzena_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
