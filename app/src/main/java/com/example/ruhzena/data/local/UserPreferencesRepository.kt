package com.example.ruhzena.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.compose.runtime.Immutable
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.data.islamic.CountryPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.ruhZenaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ruhzena_prefs"
)

data class CloudProfileRestoreOutcome(
    val onboardingCompleted: Boolean,
    val tutorialCompleted: Boolean,
    val completedTutorialPagesCsv: String
)

@Immutable
@Serializable
data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: String = "DARK_GLASS",
    val countryCode: String = "",
    val countryName: String = "",
    val onboardingCompleted: Boolean = false,
    val userName: String = "",
    val ageYears: Int = 25,
    val weightKg: Int = 68,
    val heightCm: Int = 170,
    val characterGender: String = "", // "MALE" or "FEMALE"
    val uiFontScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val selectedReciterId: String = "ar.alafasy",
    val quranFontSizeSp: Int = 26,
    val showPronunciation: Boolean = true,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val locationName: String = "Dhaka, Bangladesh",
    val latitude: Double = 23.8103,
    val longitude: Double = 90.4125,
    val locationTimeZoneId: String = "Asia/Dhaka",
    val prayerCalcMethod: String = "KARACHI",
    val asrJuristicMethod: String = "HANAFI",
    val hijriOffsetDays: Int = 0,
    val ramadanModeEnabled: Boolean = false,
    val learningMode: String = "AUTO", // AUTO, NEW_MUSLIM, REFERENCE
    val kidsModeEnabled: Boolean = false,
    val hydrationGoalMl: Int = 2500,
    val fitnessLevel: String = "Beginner",
    val fitnessGoal: String = "Consistency & Mobility",
    val availableEquipment: String = "Bodyweight Only",
    val fitnessLimitation: String = "None",
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 5,
    val prayerRemindersEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val adhkarRemindersEnabled: Boolean = true,
    val workoutRemindersEnabled: Boolean = false,
    val bedtimeRemindersEnabled: Boolean = false,
    val lessonRemindersEnabled: Boolean = true,
    val hourlyMotivationEnabled: Boolean = true,
    val notificationToneUri: String = "",
    val notificationVibrationEnabled: Boolean = true,
    val motivationBannerDismissed: Boolean = false,
    val aiTierOverride: String = "AUTO",
    val activeAiModelFile: String = "",
    val tasbihTotalCount: Int = 0,
    val tasbihSessionsCompleted: Int = 0,
    val hifzRevisionStreak: Int = 0,
    val hifzTargetSurah: Int = 1,
    val ramadanFastedDaysCsv: String = "",
    val ramadanCompletedJuzCsv: String = "",
    val ramadanTarawihDays: Int = 0,
    val ramadanSadaqahCount: Int = 0,
    val aiPersonalityMode: String = "COMPANION", // COMPANION (Peace & Life) or EXPERT (Practical & Knowledge)
    val learningTrackChosen: Boolean = false,
    val arabicMasteredLettersCsv: String = "",
    val quranSleepTimerMinutes: Int = 0,
    val completedLearningStepsCsv: String = "",
    val learningAllAccess: Boolean = false,
    val mutedUntilEpochMs: Long = 0L,
    val quickJumpSlotsCsv: String = "CONTINUE_QURAN,PRAYER_QIBLA,DAILY_DUAS,TASBIH_3D,URGE_RESET,QUICK_WATER",
    val tutorialCompleted: Boolean = false,
    val completedTutorialPagesCsv: String = "",
    val adhanMuezzinId: String = "MAKKAH",
    val speechVoiceStyle: String = "WARM_HUMAN",
    val aiResponseLanguage: String = "AUTO",
    val educationDailyGoalMinutes: Int = 15,
    val educationPassingThreshold: Int = 80,
    val educationTextScale: Float = 1.0f,
    val educationReminderHour: Int = 20,
    val educationReminderMinute: Int = 0,
    val educationLastLessonId: String = "",
    val lastActiveAiSessionId: String = "",
    val kokoroVoiceId: String = "AUTO",
    val aiAutoReadReplies: Boolean = false,
    val ttsSpeechSpeed: Float = 1.0f,
    val ttsEngineMode: String = "ONLINE_NEURAL", // "ONLINE_NEURAL" or "OFFLINE_NATIVE"
    val onlineTtsVoiceId: String = "AUTO"
)

class UserPreferencesRepository(private val context: Context) {
    private val fastBootPrefs by lazy {
        context.applicationContext.getSharedPreferences("ruhzena_fast_boot", Context.MODE_PRIVATE)
    }

    fun initialFastBootPreferences(): UserPreferences = UserPreferences(
        language = AppLanguage.fromCode(fastBootPrefs.getString("language", null)),
        themeMode = fastBootPrefs.getString("theme_mode", "DARK_GLASS") ?: "DARK_GLASS",
        onboardingCompleted = fastBootPrefs.getBoolean("onboarding_done", false),
        tutorialCompleted = fastBootPrefs.getBoolean("tutorial_completed", false),
        completedTutorialPagesCsv = fastBootPrefs.getString("completed_tutorial_pages_csv", "") ?: "",
        userName = fastBootPrefs.getString("user_name", "") ?: "",
        lastActiveAiSessionId = fastBootPrefs.getString("last_active_ai_session_id", "") ?: "",
        kokoroVoiceId = fastBootPrefs.getString("kokoro_voice_id", "AUTO") ?: "AUTO",
        ttsEngineMode = normalizeTtsEngineMode(fastBootPrefs.getString("tts_engine_mode", "ONLINE_NEURAL")),
        onlineTtsVoiceId = fastBootPrefs.getString("online_tts_voice_id", "AUTO") ?: "AUTO"
    )

    fun getLastRestoredCloudUid(): String =
        fastBootPrefs.getString("last_restored_cloud_uid", "") ?: ""

    fun markCloudProfileRestoredForUid(uid: String) {
        if (uid.isBlank()) return
        fastBootPrefs.edit().putString("last_restored_cloud_uid", uid).apply()
    }

    fun clearLastRestoredCloudUid() {
        fastBootPrefs.edit().remove("last_restored_cloud_uid").apply()
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
        val AGE_YEARS = intPreferencesKey("age_years")
        val WEIGHT_KG = intPreferencesKey("weight_kg")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val CHARACTER_GENDER = stringPreferencesKey("character_gender")
        val UI_FONT_SCALE = floatPreferencesKey("ui_font_scale")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val QURAN_FONT_SIZE = intPreferencesKey("quran_font_size")
        val SHOW_PRONUNCIATION = booleanPreferencesKey("show_pronunciation")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val LOCATION_TZ = stringPreferencesKey("location_tz")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val RAMADAN_MODE = booleanPreferencesKey("ramadan_mode")
        val LEARNING_MODE = stringPreferencesKey("learning_mode")
        val KIDS_MODE = booleanPreferencesKey("kids_mode")
        val HYDRATION_GOAL = intPreferencesKey("hydration_goal_ml")
        val FITNESS_LEVEL = stringPreferencesKey("fitness_level")
        val FITNESS_GOAL = stringPreferencesKey("fitness_goal")
        val EQUIPMENT = stringPreferencesKey("equipment")
        val LIMITATION = stringPreferencesKey("fitness_limitation")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_START = intPreferencesKey("quiet_start_hour")
        val QUIET_END = intPreferencesKey("quiet_end_hour")
        val REMIND_PRAYER = booleanPreferencesKey("remind_prayer")
        val REMIND_WATER = booleanPreferencesKey("remind_water")
        val REMIND_ADHKAR = booleanPreferencesKey("remind_adhkar")
        val REMIND_WORKOUT = booleanPreferencesKey("remind_workout")
        val REMIND_BEDTIME = booleanPreferencesKey("remind_bedtime")
        val REMIND_LESSON = booleanPreferencesKey("remind_lesson")
        val REMIND_HOURLY_MOTIVATION = booleanPreferencesKey("remind_hourly_motivation")
        val NOTIF_TONE_URI = stringPreferencesKey("notif_tone_uri")
        val NOTIF_VIBRATION = booleanPreferencesKey("notif_vibration")
        val MOTIVATION_BANNER_DISMISSED = booleanPreferencesKey("motivation_banner_dismissed")
        val AI_TIER = stringPreferencesKey("ai_tier_override")
        val ACTIVE_MODEL_FILE = stringPreferencesKey("active_ai_model_file")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val TASBIH_SESSIONS = intPreferencesKey("tasbih_sessions")
        val HIFZ_STREAK = intPreferencesKey("hifz_revision_streak")
        val HIFZ_TARGET_SURAH = intPreferencesKey("hifz_target_surah")
        val RAMADAN_FASTED_CSV = stringPreferencesKey("ramadan_fasted_csv")
        val RAMADAN_JUZ_CSV = stringPreferencesKey("ramadan_juz_csv")
        val RAMADAN_TARAWIH = intPreferencesKey("ramadan_tarawih_days")
        val RAMADAN_SADAQAH = intPreferencesKey("ramadan_sadaqah_count")
        val AI_PERSONALITY = stringPreferencesKey("ai_personality_mode")
        val LEARNING_TRACK_CHOSEN = booleanPreferencesKey("learning_track_chosen")
        val ARABIC_MASTERED_CSV = stringPreferencesKey("arabic_mastered_letters_csv")
        val QURAN_SLEEP_TIMER = intPreferencesKey("quran_sleep_timer_min")
        val COMPLETED_LEARNING_STEPS_CSV = stringPreferencesKey("completed_learning_steps_csv")
        val LEARNING_ALL_ACCESS = booleanPreferencesKey("learning_all_access")
        val MUTED_UNTIL_EPOCH_MS = longPreferencesKey("muted_until_epoch_ms")
        val QUICK_JUMP_SLOTS_CSV = stringPreferencesKey("quick_jump_slots_csv")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val COMPLETED_TUTORIAL_PAGES_CSV = stringPreferencesKey("completed_tutorial_pages_csv")
        val ADHAN_MUEZZIN_ID = stringPreferencesKey("adhan_muezzin_id")
        val SPEECH_VOICE_STYLE = stringPreferencesKey("speech_voice_style")
        val AI_RESPONSE_LANGUAGE = stringPreferencesKey("ai_response_language")
        val EDU_DAILY_GOAL_MIN = intPreferencesKey("edu_daily_goal_min")
        val EDU_PASS_THRESHOLD = intPreferencesKey("edu_pass_threshold")
        val EDU_TEXT_SCALE = floatPreferencesKey("edu_text_scale")
        val EDU_REMINDER_HOUR = intPreferencesKey("edu_reminder_hour")
        val EDU_REMINDER_MINUTE = intPreferencesKey("edu_reminder_minute")
        val EDU_LAST_LESSON_ID = stringPreferencesKey("edu_last_lesson_id")
        val LAST_ACTIVE_AI_SESSION_ID = stringPreferencesKey("last_active_ai_session_id")
        val KOKORO_VOICE_ID = stringPreferencesKey("kokoro_voice_id")
        val AI_AUTO_READ_REPLIES = booleanPreferencesKey("ai_auto_read_replies")
        val TTS_SPEECH_SPEED = floatPreferencesKey("tts_speech_speed")
        val TTS_ENGINE_MODE = stringPreferencesKey("tts_engine_mode")
        val ONLINE_TTS_VOICE_ID = stringPreferencesKey("online_tts_voice_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.ruhZenaDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = prefs[Keys.THEME_MODE] ?: "DARK_GLASS",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: "",
            countryName = prefs[Keys.COUNTRY_NAME] ?: "",
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "",
            ageYears = prefs[Keys.AGE_YEARS] ?: 25,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 68,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 170,
            characterGender = prefs[Keys.CHARACTER_GENDER] ?: "",
            uiFontScale = prefs[Keys.UI_FONT_SCALE] ?: 1.0f,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "ar.alafasy",
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 26,
            showPronunciation = prefs[Keys.SHOW_PRONUNCIATION] ?: true,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 1,
            locationName = prefs[Keys.LOCATION_NAME] ?: "Dhaka, Bangladesh",
            latitude = prefs[Keys.LATITUDE] ?: 23.8103,
            longitude = prefs[Keys.LONGITUDE] ?: 90.4125,
            locationTimeZoneId = prefs[Keys.LOCATION_TZ] ?: "Asia/Dhaka",
            prayerCalcMethod = prefs[Keys.CALC_METHOD] ?: "KARACHI",
            asrJuristicMethod = prefs[Keys.ASR_METHOD] ?: "HANAFI",
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            ramadanModeEnabled = prefs[Keys.RAMADAN_MODE] ?: false,
            learningMode = prefs[Keys.LEARNING_MODE] ?: "AUTO",
            kidsModeEnabled = prefs[Keys.KIDS_MODE] ?: false,
            hydrationGoalMl = prefs[Keys.HYDRATION_GOAL] ?: 2500,
            fitnessLevel = prefs[Keys.FITNESS_LEVEL] ?: "Beginner",
            fitnessGoal = prefs[Keys.FITNESS_GOAL] ?: "Consistency & Mobility",
            availableEquipment = prefs[Keys.EQUIPMENT] ?: "Bodyweight Only",
            fitnessLimitation = prefs[Keys.LIMITATION] ?: "None",
            quietHoursEnabled = prefs[Keys.QUIET_ENABLED] ?: true,
            quietStartHour = prefs[Keys.QUIET_START] ?: 22,
            quietEndHour = prefs[Keys.QUIET_END] ?: 5,
            prayerRemindersEnabled = prefs[Keys.REMIND_PRAYER] ?: true,
            waterRemindersEnabled = prefs[Keys.REMIND_WATER] ?: true,
            adhkarRemindersEnabled = prefs[Keys.REMIND_ADHKAR] ?: true,
            workoutRemindersEnabled = prefs[Keys.REMIND_WORKOUT] ?: false,
            bedtimeRemindersEnabled = prefs[Keys.REMIND_BEDTIME] ?: false,
            lessonRemindersEnabled = prefs[Keys.REMIND_LESSON] ?: true,
            hourlyMotivationEnabled = prefs[Keys.REMIND_HOURLY_MOTIVATION] ?: true,
            notificationToneUri = prefs[Keys.NOTIF_TONE_URI] ?: "",
            notificationVibrationEnabled = prefs[Keys.NOTIF_VIBRATION] ?: true,
            motivationBannerDismissed = prefs[Keys.MOTIVATION_BANNER_DISMISSED] ?: false,
            aiTierOverride = prefs[Keys.AI_TIER] ?: "AUTO",
            activeAiModelFile = prefs[Keys.ACTIVE_MODEL_FILE] ?: "",
            tasbihTotalCount = prefs[Keys.TASBIH_TOTAL] ?: 0,
            tasbihSessionsCompleted = prefs[Keys.TASBIH_SESSIONS] ?: 0,
            hifzRevisionStreak = prefs[Keys.HIFZ_STREAK] ?: 0,
            hifzTargetSurah = prefs[Keys.HIFZ_TARGET_SURAH] ?: 1,
            ramadanFastedDaysCsv = prefs[Keys.RAMADAN_FASTED_CSV] ?: "",
            ramadanCompletedJuzCsv = prefs[Keys.RAMADAN_JUZ_CSV] ?: "",
            ramadanTarawihDays = prefs[Keys.RAMADAN_TARAWIH] ?: 0,
            ramadanSadaqahCount = prefs[Keys.RAMADAN_SADAQAH] ?: 0,
            aiPersonalityMode = prefs[Keys.AI_PERSONALITY] ?: "COMPANION",
            learningTrackChosen = prefs[Keys.LEARNING_TRACK_CHOSEN] ?: false,
            arabicMasteredLettersCsv = prefs[Keys.ARABIC_MASTERED_CSV] ?: "",
            quranSleepTimerMinutes = prefs[Keys.QURAN_SLEEP_TIMER] ?: 0,
            completedLearningStepsCsv = prefs[Keys.COMPLETED_LEARNING_STEPS_CSV] ?: "",
            learningAllAccess = prefs[Keys.LEARNING_ALL_ACCESS] ?: false,
            mutedUntilEpochMs = prefs[Keys.MUTED_UNTIL_EPOCH_MS] ?: 0L,
            quickJumpSlotsCsv = prefs[Keys.QUICK_JUMP_SLOTS_CSV]
                ?: "CONTINUE_QURAN,PRAYER_QIBLA,DAILY_DUAS,TASBIH_3D,URGE_RESET,QUICK_WATER",
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            completedTutorialPagesCsv = prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV] ?: "",
            adhanMuezzinId = prefs[Keys.ADHAN_MUEZZIN_ID] ?: "MAKKAH",
            speechVoiceStyle = prefs[Keys.SPEECH_VOICE_STYLE] ?: "WARM_HUMAN",
            aiResponseLanguage = prefs[Keys.AI_RESPONSE_LANGUAGE] ?: "AUTO",
            educationDailyGoalMinutes = prefs[Keys.EDU_DAILY_GOAL_MIN] ?: 15,
            educationPassingThreshold = prefs[Keys.EDU_PASS_THRESHOLD] ?: 80,
            educationTextScale = prefs[Keys.EDU_TEXT_SCALE] ?: 1.0f,
            educationReminderHour = prefs[Keys.EDU_REMINDER_HOUR] ?: 20,
            educationReminderMinute = prefs[Keys.EDU_REMINDER_MINUTE] ?: 0,
            educationLastLessonId = prefs[Keys.EDU_LAST_LESSON_ID] ?: "",
            lastActiveAiSessionId = prefs[Keys.LAST_ACTIVE_AI_SESSION_ID] ?: "",
            kokoroVoiceId = prefs[Keys.KOKORO_VOICE_ID] ?: "AUTO",
            aiAutoReadReplies = prefs[Keys.AI_AUTO_READ_REPLIES] ?: false,
            ttsSpeechSpeed = (prefs[Keys.TTS_SPEECH_SPEED] ?: 1.0f).coerceIn(0.75f, 1.35f),
            ttsEngineMode = normalizeTtsEngineMode(prefs[Keys.TTS_ENGINE_MODE]),
            onlineTtsVoiceId = prefs[Keys.ONLINE_TTS_VOICE_ID] ?: "AUTO"
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        fastBootPrefs.edit().putString("language", language.code).apply()
        context.ruhZenaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: String) {
        fastBootPrefs.edit().putString("theme_mode", themeMode).apply()
        context.ruhZenaDataStore.edit { it[Keys.THEME_MODE] = themeMode }
    }

    suspend fun setCountry(country: CountryPreset, updateLocationDefaults: Boolean = true) {
        context.ruhZenaDataStore.edit {
            it[Keys.COUNTRY_CODE] = country.code
            it[Keys.COUNTRY_NAME] = country.nameEn
            if (updateLocationDefaults) {
                it[Keys.LOCATION_NAME] = country.defaultCity
                it[Keys.LATITUDE] = country.latitude
                it[Keys.LONGITUDE] = country.longitude
                it[Keys.LOCATION_TZ] = country.timeZoneId
                it[Keys.CALC_METHOD] = country.defaultMethodId
                it[Keys.ASR_METHOD] = country.defaultAsrSchool
            }
        }
    }

    suspend fun setUiFontScale(scale: Float) {
        context.ruhZenaDataStore.edit { it[Keys.UI_FONT_SCALE] = scale.coerceIn(0.85f, 1.30f) }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setAsrJuristicMethod(method: String) {
        context.ruhZenaDataStore.edit { it[Keys.ASR_METHOD] = method }
    }

    suspend fun setHijriOffsetDays(offset: Int) {
        context.ruhZenaDataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setRamadanModeEnabled(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.RAMADAN_MODE] = enabled }
    }

    suspend fun setLearningMode(mode: String) {
        context.ruhZenaDataStore.edit { it[Keys.LEARNING_MODE] = mode }
    }

    suspend fun setKidsModeEnabled(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.KIDS_MODE] = enabled }
    }

    suspend fun setNotificationTone(uriString: String) {
        context.ruhZenaDataStore.edit { it[Keys.NOTIF_TONE_URI] = uriString }
    }

    suspend fun setNotificationVibration(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.NOTIF_VIBRATION] = enabled }
    }

    suspend fun setMotivationBannerDismissed(dismissed: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.MOTIVATION_BANNER_DISMISSED] = dismissed }
    }

    suspend fun completeOnboarding() {
        fastBootPrefs.edit().putBoolean("onboarding_done", true).apply()
        context.ruhZenaDataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun saveOnboardingProfile(
        name: String,
        ageYears: Int,
        weightKg: Int,
        heightCm: Int,
        characterGender: String,
        level: String,
        goal: String,
        equipment: String,
        limitation: String
    ) {
        val recommendedWater = (weightKg.coerceIn(25, 220) * 35).coerceIn(1400, 4500)
        fastBootPrefs.edit()
            .putBoolean("onboarding_done", true)
            .putString("user_name", name.trim())
            .apply()
        context.ruhZenaDataStore.edit {
            it[Keys.USER_NAME] = name.trim()
            it[Keys.AGE_YEARS] = ageYears.coerceIn(8, 100)
            it[Keys.WEIGHT_KG] = weightKg.coerceIn(25, 250)
            it[Keys.HEIGHT_CM] = heightCm.coerceIn(100, 230)
            it[Keys.CHARACTER_GENDER] = characterGender
            it[Keys.FITNESS_LEVEL] = level
            it[Keys.FITNESS_GOAL] = goal
            it[Keys.EQUIPMENT] = equipment
            it[Keys.LIMITATION] = limitation
            it[Keys.HYDRATION_GOAL] = recommendedWater
            it[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.ruhZenaDataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setQuranFontSize(sizeSp: Int) {
        context.ruhZenaDataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18, 42) }
    }

    suspend fun setShowPronunciation(show: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.SHOW_PRONUNCIATION] = show }
    }

    suspend fun setLastRead(surah: Int, ayah: Int) {
        context.ruhZenaDataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
        }
    }

    suspend fun setLocation(name: String, lat: Double, lon: Double, timeZoneId: String) {
        context.ruhZenaDataStore.edit {
            it[Keys.LOCATION_NAME] = name
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.LOCATION_TZ] = timeZoneId
        }
    }

    suspend fun setPrayerCalcMethod(method: String) {
        context.ruhZenaDataStore.edit { it[Keys.CALC_METHOD] = method }
    }

    suspend fun setHydrationGoal(goalMl: Int) {
        context.ruhZenaDataStore.edit { it[Keys.HYDRATION_GOAL] = goalMl.coerceIn(1000, 6000) }
    }

    suspend fun updateFitnessProfile(
        name: String? = null,
        ageYears: Int? = null,
        weightKg: Int? = null,
        heightCm: Int? = null,
        characterGender: String? = null,
        level: String,
        goal: String,
        equipment: String,
        limitation: String
    ) {
        context.ruhZenaDataStore.edit {
            name?.let { n -> it[Keys.USER_NAME] = n.trim() }
            ageYears?.let { a -> it[Keys.AGE_YEARS] = a.coerceIn(8, 100) }
            weightKg?.let { w -> it[Keys.WEIGHT_KG] = w.coerceIn(25, 250) }
            heightCm?.let { h -> it[Keys.HEIGHT_CM] = h.coerceIn(100, 230) }
            characterGender?.let { g -> it[Keys.CHARACTER_GENDER] = g }
            it[Keys.FITNESS_LEVEL] = level
            it[Keys.FITNESS_GOAL] = goal
            it[Keys.EQUIPMENT] = equipment
            it[Keys.LIMITATION] = limitation
        }
    }

    suspend fun setUserName(name: String) {
        val clean = name.trim().take(80)
        if (clean.isNotBlank()) {
            fastBootPrefs.edit().putString("user_name", clean).apply()
            context.ruhZenaDataStore.edit { it[Keys.USER_NAME] = clean }
        }
    }

    suspend fun setTasbihTotalCount(totalCount: Int) {
        context.ruhZenaDataStore.edit { it[Keys.TASBIH_TOTAL] = totalCount.coerceAtLeast(0) }
    }

    suspend fun updateReminderSettings(
        prayer: Boolean? = null,
        water: Boolean? = null,
        adhkar: Boolean? = null,
        workout: Boolean? = null,
        bedtime: Boolean? = null,
        lesson: Boolean? = null,
        hourlyMotivation: Boolean? = null,
        quietEnabled: Boolean? = null,
        quietStart: Int? = null,
        quietEnd: Int? = null
    ) {
        context.ruhZenaDataStore.edit { prefs ->
            prayer?.let { prefs[Keys.REMIND_PRAYER] = it }
            water?.let { prefs[Keys.REMIND_WATER] = it }
            adhkar?.let { prefs[Keys.REMIND_ADHKAR] = it }
            workout?.let { prefs[Keys.REMIND_WORKOUT] = it }
            bedtime?.let { prefs[Keys.REMIND_BEDTIME] = it }
            lesson?.let { prefs[Keys.REMIND_LESSON] = it }
            hourlyMotivation?.let { prefs[Keys.REMIND_HOURLY_MOTIVATION] = it }
            quietEnabled?.let { prefs[Keys.QUIET_ENABLED] = it }
            quietStart?.let { prefs[Keys.QUIET_START] = it }
            quietEnd?.let { prefs[Keys.QUIET_END] = it }
        }
    }

    suspend fun restoreFromBackup(restored: UserPreferences) {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = restored.language.code
            prefs[Keys.THEME_MODE] = restored.themeMode
            prefs[Keys.COUNTRY_CODE] = restored.countryCode
            prefs[Keys.COUNTRY_NAME] = restored.countryName
            prefs[Keys.ONBOARDING_DONE] = restored.onboardingCompleted
            prefs[Keys.USER_NAME] = restored.userName
            prefs[Keys.AGE_YEARS] = restored.ageYears
            prefs[Keys.WEIGHT_KG] = restored.weightKg
            prefs[Keys.HEIGHT_CM] = restored.heightCm
            prefs[Keys.CHARACTER_GENDER] = restored.characterGender
            prefs[Keys.UI_FONT_SCALE] = restored.uiFontScale
            prefs[Keys.REDUCED_MOTION] = restored.reducedMotion
            prefs[Keys.RECITER_ID] = restored.selectedReciterId
            prefs[Keys.QURAN_FONT_SIZE] = restored.quranFontSizeSp
            prefs[Keys.SHOW_PRONUNCIATION] = restored.showPronunciation
            prefs[Keys.LAST_SURAH] = restored.lastReadSurah
            prefs[Keys.LAST_AYAH] = restored.lastReadAyah
            prefs[Keys.LOCATION_NAME] = restored.locationName
            prefs[Keys.LATITUDE] = restored.latitude
            prefs[Keys.LONGITUDE] = restored.longitude
            prefs[Keys.LOCATION_TZ] = restored.locationTimeZoneId
            prefs[Keys.CALC_METHOD] = restored.prayerCalcMethod
            prefs[Keys.ASR_METHOD] = restored.asrJuristicMethod
            prefs[Keys.HIJRI_OFFSET] = restored.hijriOffsetDays
            prefs[Keys.RAMADAN_MODE] = restored.ramadanModeEnabled
            prefs[Keys.LEARNING_MODE] = restored.learningMode
            prefs[Keys.KIDS_MODE] = restored.kidsModeEnabled
            prefs[Keys.HYDRATION_GOAL] = restored.hydrationGoalMl
            prefs[Keys.FITNESS_LEVEL] = restored.fitnessLevel
            prefs[Keys.FITNESS_GOAL] = restored.fitnessGoal
            prefs[Keys.EQUIPMENT] = restored.availableEquipment
            prefs[Keys.LIMITATION] = restored.fitnessLimitation
            prefs[Keys.QUIET_ENABLED] = restored.quietHoursEnabled
            prefs[Keys.QUIET_START] = restored.quietStartHour
            prefs[Keys.QUIET_END] = restored.quietEndHour
            prefs[Keys.REMIND_PRAYER] = restored.prayerRemindersEnabled
            prefs[Keys.REMIND_WATER] = restored.waterRemindersEnabled
            prefs[Keys.REMIND_ADHKAR] = restored.adhkarRemindersEnabled
            prefs[Keys.REMIND_WORKOUT] = restored.workoutRemindersEnabled
            prefs[Keys.REMIND_BEDTIME] = restored.bedtimeRemindersEnabled
            prefs[Keys.REMIND_LESSON] = restored.lessonRemindersEnabled
            prefs[Keys.REMIND_HOURLY_MOTIVATION] = restored.hourlyMotivationEnabled
            prefs[Keys.NOTIF_TONE_URI] = restored.notificationToneUri
            prefs[Keys.NOTIF_VIBRATION] = restored.notificationVibrationEnabled
            prefs[Keys.MOTIVATION_BANNER_DISMISSED] = restored.motivationBannerDismissed
            prefs[Keys.TASBIH_TOTAL] = restored.tasbihTotalCount
            prefs[Keys.TASBIH_SESSIONS] = restored.tasbihSessionsCompleted
            prefs[Keys.HIFZ_STREAK] = restored.hifzRevisionStreak
            prefs[Keys.HIFZ_TARGET_SURAH] = restored.hifzTargetSurah
            prefs[Keys.RAMADAN_FASTED_CSV] = restored.ramadanFastedDaysCsv
            prefs[Keys.RAMADAN_JUZ_CSV] = restored.ramadanCompletedJuzCsv
            prefs[Keys.RAMADAN_TARAWIH] = restored.ramadanTarawihDays
            prefs[Keys.RAMADAN_SADAQAH] = restored.ramadanSadaqahCount
            prefs[Keys.AI_PERSONALITY] = restored.aiPersonalityMode
            prefs[Keys.LEARNING_TRACK_CHOSEN] = restored.learningTrackChosen
            prefs[Keys.ARABIC_MASTERED_CSV] = restored.arabicMasteredLettersCsv
            prefs[Keys.QURAN_SLEEP_TIMER] = restored.quranSleepTimerMinutes
            prefs[Keys.COMPLETED_LEARNING_STEPS_CSV] = restored.completedLearningStepsCsv
            prefs[Keys.LEARNING_ALL_ACCESS] = restored.learningAllAccess
            prefs[Keys.MUTED_UNTIL_EPOCH_MS] = restored.mutedUntilEpochMs
            prefs[Keys.AI_RESPONSE_LANGUAGE] = restored.aiResponseLanguage
            prefs[Keys.KOKORO_VOICE_ID] = restored.kokoroVoiceId.ifBlank { "AUTO" }
            prefs[Keys.TTS_ENGINE_MODE] = normalizeTtsEngineMode(restored.ttsEngineMode)
            prefs[Keys.ONLINE_TTS_VOICE_ID] = restored.onlineTtsVoiceId.ifBlank { "AUTO" }
            prefs[Keys.TUTORIAL_COMPLETED] = restored.tutorialCompleted
            prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV] = restored.completedTutorialPagesCsv
        }
        fastBootPrefs.edit()
            .putBoolean("onboarding_done", restored.onboardingCompleted)
            .putBoolean("tutorial_completed", restored.tutorialCompleted)
            .putString("completed_tutorial_pages_csv", restored.completedTutorialPagesCsv)
            .putString("theme_mode", restored.themeMode)
            .putString("language", restored.language.code)
            .putString("user_name", restored.userName)
            .apply()
    }

    /**
     * Resets local onboarding completion on explicit Sign Out so choosing "Continue without sign in"
     * enters Phase 2 to collect guest details, while signing back in with Google restores the user's
     * saved cloud profile & onboarding state automatically.
     */
    suspend fun resetOnboardingForSignOut() {
        fastBootPrefs.edit()
            .putBoolean("onboarding_done", false)
            .remove("last_restored_cloud_uid")
            .apply()
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = false
        }
    }

    /**
     * Atomically restores a returning Google-authenticated user's cloud profile, biometrics,
     * location/prayer settings, and GRANULAR per-section tutorial completion states.
     * - If the user already completed onboarding in the cloud, skips onboarding immediately.
     * - Merges per-section completedTutorialPagesCsv as a set union so completed sections stay
     *   skipped while ANY section tutorial not yet completed will still show when visited!
     */
    suspend fun applyCloudProfileRestore(
        remote: com.example.ruhzena.data.cloud.CloudUserProfile,
        shouldMarkOnboardingDone: Boolean
    ): CloudProfileRestoreOutcome {
        var mergedOnboarding = shouldMarkOnboardingDone || remote.onboardingCompleted
        var mergedTutorialDone = remote.tutorialCompleted
        var mergedTutorialCsv = ""
        var resolvedName = remote.displayName.trim().take(80)
        var resolvedTheme = remote.themeMode.trim()
        var resolvedLangCode = AppLanguage.fromCode(remote.language).code

        context.ruhZenaDataStore.edit { prefs ->
            val localOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false
            val isFreshLocalDevice = !localOnboarding
            mergedOnboarding = localOnboarding || shouldMarkOnboardingDone || remote.onboardingCompleted
            if (mergedOnboarding) {
                prefs[Keys.ONBOARDING_DONE] = true
            }

            // Restore name & gender (prefer remote on fresh install or when local is blank)
            val localName = prefs[Keys.USER_NAME].orEmpty()
            if (remote.displayName.isNotBlank() && (isFreshLocalDevice || localName.isBlank())) {
                prefs[Keys.USER_NAME] = remote.displayName.trim().take(80)
                resolvedName = remote.displayName.trim().take(80)
            } else {
                resolvedName = localName
            }

            val localGender = prefs[Keys.CHARACTER_GENDER].orEmpty()
            if (remote.characterGender.isNotBlank() && (isFreshLocalDevice || localGender.isBlank())) {
                prefs[Keys.CHARACTER_GENDER] = remote.characterGender
            }

            // Restore language & theme on fresh device
            if (isFreshLocalDevice) {
                if (remote.language.isNotBlank()) {
                    val lang = AppLanguage.entries.firstOrNull {
                        it.name.equals(remote.language, ignoreCase = true) ||
                            it.code.equals(remote.language, ignoreCase = true)
                    } ?: AppLanguage.ENGLISH
                    prefs[Keys.LANGUAGE] = lang.code
                    resolvedLangCode = lang.code
                }
                if (remote.themeMode.isNotBlank()) {
                    prefs[Keys.THEME_MODE] = remote.themeMode
                    resolvedTheme = remote.themeMode
                }
            } else {
                resolvedTheme = prefs[Keys.THEME_MODE] ?: "DARK_GLASS"
                resolvedLangCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code
            }

            // Restore biometric & fitness info
            if (remote.ageYears in 8..100 && (isFreshLocalDevice || prefs[Keys.AGE_YEARS] == null)) {
                prefs[Keys.AGE_YEARS] = remote.ageYears
            }
            if (remote.weightKg in 25..250 && (isFreshLocalDevice || prefs[Keys.WEIGHT_KG] == null)) {
                prefs[Keys.WEIGHT_KG] = remote.weightKg
            }
            if (remote.heightCm in 100..230 && (isFreshLocalDevice || prefs[Keys.HEIGHT_CM] == null)) {
                prefs[Keys.HEIGHT_CM] = remote.heightCm
            }
            if (remote.fitnessLevel.isNotBlank() && (isFreshLocalDevice || prefs[Keys.FITNESS_LEVEL].isNullOrBlank())) {
                prefs[Keys.FITNESS_LEVEL] = remote.fitnessLevel
            }
            if (remote.fitnessGoal.isNotBlank() && (isFreshLocalDevice || prefs[Keys.FITNESS_GOAL].isNullOrBlank())) {
                prefs[Keys.FITNESS_GOAL] = remote.fitnessGoal
            }
            if (remote.availableEquipment.isNotBlank() && (isFreshLocalDevice || prefs[Keys.EQUIPMENT].isNullOrBlank())) {
                prefs[Keys.EQUIPMENT] = remote.availableEquipment
            }
            if (remote.fitnessLimitation.isNotBlank() && (isFreshLocalDevice || prefs[Keys.LIMITATION].isNullOrBlank())) {
                prefs[Keys.LIMITATION] = remote.fitnessLimitation
            }

            // Restore country, location & prayer calculation settings on fresh device
            if (isFreshLocalDevice) {
                if (remote.countryCode.isNotBlank()) prefs[Keys.COUNTRY_CODE] = remote.countryCode
                if (remote.countryName.isNotBlank()) prefs[Keys.COUNTRY_NAME] = remote.countryName
                if (remote.locationName.isNotBlank()) prefs[Keys.LOCATION_NAME] = remote.locationName
                if (remote.latitude != 0.0 || remote.longitude != 0.0) {
                    prefs[Keys.LATITUDE] = remote.latitude.coerceIn(-90.0, 90.0)
                    prefs[Keys.LONGITUDE] = remote.longitude.coerceIn(-180.0, 180.0)
                }
                if (remote.locationTimeZoneId.isNotBlank()) prefs[Keys.LOCATION_TZ] = remote.locationTimeZoneId
                if (remote.prayerCalcMethod.isNotBlank()) prefs[Keys.CALC_METHOD] = remote.prayerCalcMethod
                if (remote.asrJuristicMethod.isNotBlank()) prefs[Keys.ASR_METHOD] = remote.asrJuristicMethod
            }

            // Restore hydration, Quran reading progress & Tasbih
            val localHydration = prefs[Keys.HYDRATION_GOAL] ?: 2500
            if (remote.hydrationGoalMl in 500..10000 && (isFreshLocalDevice || localHydration == 2500)) {
                prefs[Keys.HYDRATION_GOAL] = remote.hydrationGoalMl
            }
            val localTasbih = prefs[Keys.TASBIH_TOTAL] ?: 0
            if (remote.tasbihTotalCount > localTasbih) {
                prefs[Keys.TASBIH_TOTAL] = remote.tasbihTotalCount
            }
            val localSurah = prefs[Keys.LAST_SURAH] ?: 1
            val localAyah = prefs[Keys.LAST_AYAH] ?: 1
            if (localSurah == 1 && localAyah == 1 && (remote.lastReadSurah > 1 || remote.lastReadAyah > 1)) {
                prefs[Keys.LAST_SURAH] = remote.lastReadSurah.coerceIn(1, 114)
                prefs[Keys.LAST_AYAH] = remote.lastReadAyah.coerceIn(1, 286)
            }

            // Granular per-section tutorial completion merge (set union of local + cloud completed pages)
            val localPages = prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV].orEmpty()
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            val remotePages = remote.completedTutorialPagesCsv
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            localPages.addAll(remotePages)
            if (remote.tutorialCompleted || (prefs[Keys.TUTORIAL_COMPLETED] == true)) {
                localPages.add("HOME")
            }
            mergedTutorialCsv = localPages.sorted().joinToString(",")
            mergedTutorialDone = (prefs[Keys.TUTORIAL_COMPLETED] == true) ||
                remote.tutorialCompleted ||
                localPages.contains("HOME")
            prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV] = mergedTutorialCsv
            prefs[Keys.TUTORIAL_COMPLETED] = mergedTutorialDone
        }

        fastBootPrefs.edit()
            .putBoolean("onboarding_done", mergedOnboarding)
            .putBoolean("tutorial_completed", mergedTutorialDone)
            .putString("completed_tutorial_pages_csv", mergedTutorialCsv)
            .apply {
                if (resolvedName.isNotBlank()) putString("user_name", resolvedName)
                if (resolvedTheme.isNotBlank()) putString("theme_mode", resolvedTheme)
                if (resolvedLangCode.isNotBlank()) putString("language", resolvedLangCode)
            }
            .apply()

        return CloudProfileRestoreOutcome(
            onboardingCompleted = mergedOnboarding,
            tutorialCompleted = mergedTutorialDone,
            completedTutorialPagesCsv = mergedTutorialCsv
        )
    }

    suspend fun clearAllPreferences() {
        fastBootPrefs.edit().clear().apply()
        context.ruhZenaDataStore.edit { it.clear() }
    }

    suspend fun setAiTierOverride(tier: String) {
        context.ruhZenaDataStore.edit { it[Keys.AI_TIER] = tier }
    }

    suspend fun setActiveAiModelFile(fileName: String) {
        context.ruhZenaDataStore.edit { it[Keys.ACTIVE_MODEL_FILE] = fileName }
    }

    suspend fun recordTasbihTap(completedSession: Boolean) {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.TASBIH_TOTAL] = (prefs[Keys.TASBIH_TOTAL] ?: 0) + 1
            if (completedSession) {
                prefs[Keys.TASBIH_SESSIONS] = (prefs[Keys.TASBIH_SESSIONS] ?: 0) + 1
            }
        }
    }

    suspend fun undoTasbihTap() {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.TASBIH_TOTAL] = ((prefs[Keys.TASBIH_TOTAL] ?: 0) - 1).coerceAtLeast(0)
        }
    }

    suspend fun recordHifzSession(surahNumber: Int) {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.HIFZ_TARGET_SURAH] = surahNumber.coerceIn(1, 114)
            prefs[Keys.HIFZ_STREAK] = (prefs[Keys.HIFZ_STREAK] ?: 0) + 1
        }
    }

    suspend fun toggleRamadanFastDay(dayNumber: Int) {
        if (dayNumber !in 1..30) return
        context.ruhZenaDataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_FASTED_CSV].orEmpty()
                .split(',')
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            if (!current.add(dayNumber)) current.remove(dayNumber)
            prefs[Keys.RAMADAN_FASTED_CSV] = current.sorted().joinToString(",")
        }
    }

    suspend fun toggleRamadanJuz(juzNumber: Int) {
        if (juzNumber !in 1..30) return
        context.ruhZenaDataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_JUZ_CSV].orEmpty()
                .split(',')
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            if (!current.add(juzNumber)) current.remove(juzNumber)
            prefs[Keys.RAMADAN_JUZ_CSV] = current.sorted().joinToString(",")
        }
    }

    suspend fun incrementRamadanTarawih() {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.RAMADAN_TARAWIH] = ((prefs[Keys.RAMADAN_TARAWIH] ?: 0) + 1).coerceAtMost(30)
        }
    }

    suspend fun incrementRamadanSadaqah() {
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.RAMADAN_SADAQAH] = (prefs[Keys.RAMADAN_SADAQAH] ?: 0) + 1
        }
    }

    suspend fun setAiPersonalityMode(mode: String) {
        context.ruhZenaDataStore.edit { it[Keys.AI_PERSONALITY] = mode }
    }

    suspend fun selectLearningTrack(mode: String) {
        context.ruhZenaDataStore.edit {
            it[Keys.LEARNING_MODE] = mode
            it[Keys.LEARNING_TRACK_CHOSEN] = true
        }
    }

    suspend fun toggleArabicLetterMastered(letterKey: String) {
        if (letterKey.isBlank()) return
        context.ruhZenaDataStore.edit { prefs ->
            val current = prefs[Keys.ARABIC_MASTERED_CSV].orEmpty()
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (!current.add(letterKey)) current.remove(letterKey)
            prefs[Keys.ARABIC_MASTERED_CSV] = current.sorted().joinToString(",")
        }
    }

    suspend fun setQuranSleepTimerMinutes(minutes: Int) {
        context.ruhZenaDataStore.edit { it[Keys.QURAN_SLEEP_TIMER] = minutes.coerceIn(0, 180) }
    }

    suspend fun completeLearningStep(stepNumber: Int) {
        if (stepNumber !in 1..20) return
        context.ruhZenaDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LEARNING_STEPS_CSV].orEmpty()
                .split(',')
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            current.add(stepNumber)
            prefs[Keys.COMPLETED_LEARNING_STEPS_CSV] = current.sorted().joinToString(",")
        }
    }

    suspend fun setLearningAllAccess(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.LEARNING_ALL_ACCESS] = enabled }
    }

    suspend fun setMutedUntil(epochMs: Long) {
        context.ruhZenaDataStore.edit { it[Keys.MUTED_UNTIL_EPOCH_MS] = epochMs.coerceAtLeast(0L) }
    }

    suspend fun setQuickJumpSlotsCsv(csv: String) {
        context.ruhZenaDataStore.edit { it[Keys.QUICK_JUMP_SLOTS_CSV] = csv }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        fastBootPrefs.edit().putBoolean("tutorial_completed", completed).apply()
        context.ruhZenaDataStore.edit { it[Keys.TUTORIAL_COMPLETED] = completed }
    }

    suspend fun markTutorialPageCompleted(pageId: String) {
        if (pageId.isBlank()) return
        context.ruhZenaDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV].orEmpty()
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            current.add(pageId)
            val updated = current.sorted().joinToString(",")
            prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV] = updated
            if (pageId == "HOME") {
                prefs[Keys.TUTORIAL_COMPLETED] = true
                fastBootPrefs.edit()
                    .putBoolean("tutorial_completed", true)
                    .putString("completed_tutorial_pages_csv", updated)
                    .apply()
            } else {
                fastBootPrefs.edit()
                    .putString("completed_tutorial_pages_csv", updated)
                    .apply()
            }
        }
    }

    suspend fun resetAllTutorials() {
        fastBootPrefs.edit()
            .putBoolean("tutorial_completed", false)
            .putString("completed_tutorial_pages_csv", "")
            .apply()
        context.ruhZenaDataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_COMPLETED] = false
            prefs[Keys.COMPLETED_TUTORIAL_PAGES_CSV] = ""
        }
    }

    suspend fun setAdhanMuezzinId(muezzinId: String) {
        context.ruhZenaDataStore.edit { it[Keys.ADHAN_MUEZZIN_ID] = muezzinId }
    }

    suspend fun setSpeechVoiceStyle(style: String) {
        context.ruhZenaDataStore.edit { it[Keys.SPEECH_VOICE_STYLE] = style }
    }

    suspend fun setAiResponseLanguage(languageCode: String) {
        context.ruhZenaDataStore.edit {
            it[Keys.AI_RESPONSE_LANGUAGE] = languageCode.trim().ifBlank { "AUTO" }
        }
    }

    suspend fun setEducationDailyGoalMinutes(minutes: Int) {
        context.ruhZenaDataStore.edit { it[Keys.EDU_DAILY_GOAL_MIN] = minutes.coerceIn(5, 120) }
    }

    suspend fun setEducationPassingThreshold(percent: Int) {
        context.ruhZenaDataStore.edit { it[Keys.EDU_PASS_THRESHOLD] = percent.coerceIn(60, 100) }
    }

    suspend fun setEducationTextScale(scale: Float) {
        context.ruhZenaDataStore.edit { it[Keys.EDU_TEXT_SCALE] = scale.coerceIn(0.85f, 1.40f) }
    }

    suspend fun setEducationReminderSchedule(hour: Int, minute: Int) {
        context.ruhZenaDataStore.edit {
            it[Keys.EDU_REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.EDU_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setEducationLastLessonId(lessonId: String) {
        context.ruhZenaDataStore.edit { it[Keys.EDU_LAST_LESSON_ID] = lessonId }
    }

    suspend fun setLastActiveAiSessionId(sessionId: String) {
        val clean = sessionId.trim()
        if (clean.isBlank()) return
        fastBootPrefs.edit().putString("last_active_ai_session_id", clean).apply()
        context.ruhZenaDataStore.edit { it[Keys.LAST_ACTIVE_AI_SESSION_ID] = clean }
    }

    suspend fun setKokoroVoiceId(voiceId: String) {
        val clean = voiceId.trim().ifBlank { "AUTO" }
        fastBootPrefs.edit().putString("kokoro_voice_id", clean).apply()
        context.ruhZenaDataStore.edit { it[Keys.KOKORO_VOICE_ID] = clean }
    }

    suspend fun setAiAutoReadReplies(enabled: Boolean) {
        context.ruhZenaDataStore.edit { it[Keys.AI_AUTO_READ_REPLIES] = enabled }
    }

    suspend fun setTtsSpeechSpeed(speed: Float) {
        context.ruhZenaDataStore.edit { it[Keys.TTS_SPEECH_SPEED] = speed.coerceIn(0.75f, 1.35f) }
    }

    suspend fun setTtsEngineMode(mode: String) {
        val clean = normalizeTtsEngineMode(mode)
        fastBootPrefs.edit().putString("tts_engine_mode", clean).apply()
        context.ruhZenaDataStore.edit { it[Keys.TTS_ENGINE_MODE] = clean }
    }

    suspend fun setOnlineTtsVoiceId(voiceId: String) {
        val clean = voiceId.trim().ifBlank { "AUTO" }
        fastBootPrefs.edit().putString("online_tts_voice_id", clean).apply()
        context.ruhZenaDataStore.edit { it[Keys.ONLINE_TTS_VOICE_ID] = clean }
    }

    private fun normalizeTtsEngineMode(raw: String?): String = when (raw?.trim()?.uppercase()) {
        "OFFLINE_NATIVE", "NATIVE_OFFLINE" -> "OFFLINE_NATIVE"
        else -> "ONLINE_NEURAL"
    }
}
