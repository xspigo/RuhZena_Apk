package com.example.ruhzena.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruhzena.RuhZenaApplication
import com.example.ruhzena.ai.AiEvidenceResponse
import com.example.ruhzena.ai.MealPhotoAnalysis
import com.example.ruhzena.ai.agent.AgentStreamEvent
import com.example.ruhzena.ai.agent.AiPersonality
import com.example.ruhzena.ai.agent.AiProviderId
import com.example.ruhzena.ai.agent.CandidateMemoryProposal
import com.example.ruhzena.ai.agent.ProviderCredentialsSnapshot
import com.example.ruhzena.ai.agent.ProviderPingResult
import com.example.ruhzena.ai.agent.WellnessTelemetryContext
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.sensors.LocationFetchResult
import com.example.ruhzena.core.sensors.LocationHelper
import com.example.ruhzena.data.cloud.CloudSyncStatus
import com.example.ruhzena.data.cloud.RuhZenaCloudRepository
import com.example.ruhzena.data.islamic.AyahExplanation
import com.example.ruhzena.data.islamic.CityPreset
import com.example.ruhzena.data.islamic.CountryCatalog
import com.example.ruhzena.data.islamic.CountryPreset
import com.example.ruhzena.data.islamic.DailyPrayerSchedule
import com.example.ruhzena.data.islamic.NextPrayerInfo
import com.example.ruhzena.data.islamic.PrayerCalcMethod
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.example.ruhzena.data.islamic.QuranAudioRef
import com.example.ruhzena.data.islamic.QuranAyah
import com.example.ruhzena.data.islamic.QuranReciter
import com.example.ruhzena.data.islamic.SurahCatalog
import com.example.ruhzena.data.islamic.SurahLoadResult
import com.example.ruhzena.data.islamic.IslamicContentData
import com.example.ruhzena.data.local.AiChatSessionEntity
import com.example.ruhzena.data.local.AiMemoryEntity
import com.example.ruhzena.data.local.AiMessageEntity
import com.example.ruhzena.data.local.AiProviderHealthEntity
import com.example.ruhzena.data.local.AiTaskStateEntity
import com.example.ruhzena.data.local.BookmarkEntity
import com.example.ruhzena.data.local.HabitCheckEntity
import com.example.ruhzena.data.local.HabitEntity
import com.example.ruhzena.data.local.JournalEntryEntity
import com.example.ruhzena.data.local.MealLogEntity
import com.example.ruhzena.data.local.SleepLogEntity
import com.example.ruhzena.data.local.SyncStateEntity
import com.example.ruhzena.data.local.ArabicWordProgressEntity
import com.example.ruhzena.data.local.ArabicWritingProgressEntity
import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationSearchHistoryEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.data.local.TasbihRecordEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.data.local.WaterLogEntity
import com.example.ruhzena.data.local.WorkoutLogEntity
import com.example.ruhzena.data.sync.RuhZenaSyncScheduler
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.ExamSubmissionResult
import com.example.ruhzena.education.ui.ActiveExamRequest
import com.example.ruhzena.media.AudioPlaybackState
import com.example.ruhzena.notifications.ReminderScheduler
import com.example.ruhzena.notifications.RuhZenaNotificationHelper
import com.example.ruhzena.notifications.RuhZenaReminderWorker
import com.example.ruhzena.widgets.RuhZenaWidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private const val VM_TAG = "RuhZenaViewModel"

data class QuranReaderUiState(
    val selectedSurahNumber: Int = 1,
    val ayahs: List<QuranAyah> = emptyList(),
    val isLoading: Boolean = false,
    val isFromOfflineCache: Boolean = true,
    val errorMessage: String? = null,
    val isDownloadingAll: Boolean = false,
    val downloadProgressCount: Int = 0
)

data class AyahExplanationState(
    val selectedAyah: QuranAyah? = null,
    val isLoading: Boolean = false,
    val explanation: AyahExplanation? = null,
    val isAiGenerated: Boolean = false,
    val networkError: String? = null
)

data class AiChatUiState(
    val personality: AiPersonality = AiPersonality.PEACE_COMPANION,
    val researchOnlineEnabled: Boolean = true,
    val deepResearchEnabled: Boolean = true,
    val isThinking: Boolean = false,
    val statusHint: String = "",
    val streamingText: String = "",
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val prefillPrompt: String? = null,
    val pendingMemoryProposal: CandidateMemoryProposal? = null
)

sealed interface MealScanUiState {
    data object Idle : MealScanUiState
    data object Analyzing : MealScanUiState
    data class Success(val analysis: MealPhotoAnalysis, val previewBitmap: Bitmap) : MealScanUiState
    data class Error(val message: String) : MealScanUiState
}

/**
 * Compact root-level snapshot consumed by MainActivity so frequent preference writes
 * (e.g. Quran scroll last-read ayah, Tasbih count, dismissals) NEVER recompose RuhZenaTheme
 * or the entire root composition tree.
 */
data class ThemeLocaleUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: String = "DARK_GLASS",
    val uiFontScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val userName: String = ""
)

class RuhZenaViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RuhZenaApplication
    private val prefsRepo = app.preferencesRepository
    private val dataRepo = app.dataRepository
    private val cloudRepo = app.cloudRepository
    private val quranRepo = app.quranRepository
    private val aiCoordinator = app.aiCoordinator
    private val agentEngine = app.agentEngine
    private val credentialStore = app.aiCredentialStore
    val audioController = app.audioController
    val speechPlayer = app.speechPlayer
    val soundEngine = app.soundEngine

    private val json = Json { ignoreUnknownKeys = true }

    private val _preferencesReady = MutableStateFlow(false)
    val preferencesReady: StateFlow<Boolean> = _preferencesReady.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .onEach { _preferencesReady.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, prefsRepo.initialFastBootPreferences())

    val themeLocaleState: StateFlow<ThemeLocaleUiState> = preferences
        .map {
            ThemeLocaleUiState(
                language = it.language,
                themeMode = it.themeMode,
                uiFontScale = it.uiFontScale,
                reducedMotion = it.reducedMotion,
                userName = it.userName
            )
        }
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            prefsRepo.initialFastBootPreferences().let {
                ThemeLocaleUiState(
                    language = it.language,
                    themeMode = it.themeMode,
                    uiFontScale = it.uiFontScale,
                    reducedMotion = it.reducedMotion,
                    userName = it.userName
                )
            }
        )

    val isOnline: StateFlow<Boolean> = app.connectivityMonitor.isOnline

    val audioState: StateFlow<AudioPlaybackState> = audioController.state
    val offlineAudioState: StateFlow<com.example.ruhzena.media.OfflineAudioDownloadState> =
        audioController.offlineDownloadState

    val speakingItemId: StateFlow<String?> = combine(
        speechPlayer.speakingItemId,
        audioController.state
    ) { speechId, audio ->
        speechId ?: if (audio.isDhikrMode && (audio.isPlaying || audio.isBuffering)) {
            audio.activeTrackId
        } else {
            null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val speechIsPaused: StateFlow<Boolean> = speechPlayer.isPaused
    val kokoroInstallState: StateFlow<com.example.ruhzena.media.kokoro.KokoroInstallState> =
        speechPlayer.kokoroModelManager.installState
    val kokoroInstalledVoices: StateFlow<Set<String>> =
        speechPlayer.kokoroModelManager.installedVoices
    val kokoroDownloadingVoiceId: StateFlow<String?> =
        speechPlayer.kokoroModelManager.downloadingVoiceId

    val cachedSurahNumbers: StateFlow<List<Int>> = quranRepo.observeCachedSurahNumbers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterMlToday: StateFlow<Int> = dataRepo.observeWaterMlToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val waterLogsToday: StateFlow<List<WaterLogEntity>> = dataRepo.observeWaterLogsToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogsLast7Days: StateFlow<List<WaterLogEntity>> = dataRepo.observeWaterLogsLast7Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogsLast30Days: StateFlow<List<WaterLogEntity>> = dataRepo.observeWaterLogsLast30Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mealsToday: StateFlow<List<MealLogEntity>> = dataRepo.observeMealsToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mealsLast7Days: StateFlow<List<MealLogEntity>> = dataRepo.observeMealsLast7Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mealsLast30Days: StateFlow<List<MealLogEntity>> = dataRepo.observeMealsLast30Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sleepLogs: StateFlow<List<SleepLogEntity>> = dataRepo.observeSleepLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentWorkouts: StateFlow<List<WorkoutLogEntity>> = dataRepo.observeRecentWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutsLast7Days: StateFlow<List<WorkoutLogEntity>> = dataRepo.observeWorkoutsLast7Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutsLast30Days: StateFlow<List<WorkoutLogEntity>> = dataRepo.observeWorkoutsLast30Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutsTodayCount: StateFlow<Int> = dataRepo.observeWorkoutsTodayCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val habits: StateFlow<List<HabitEntity>> = dataRepo.observeHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitChecksToday: StateFlow<List<HabitCheckEntity>> = dataRepo.observeHabitChecksToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitChecksLast30Days: StateFlow<List<HabitCheckEntity>> = dataRepo.observeHabitChecksLast30Days()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntryEntity>> = dataRepo.observeJournalEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = dataRepo.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val educationLessonProgress: StateFlow<List<EducationLessonProgressEntity>> =
        dataRepo.observeEducationLessonProgress()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val educationExamAttempts: StateFlow<List<EducationExamAttemptEntity>> =
        dataRepo.observeEducationExamAttempts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val educationStudyActivity: StateFlow<List<EducationStudyActivityEntity>> =
        dataRepo.observeEducationStudyActivity()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val arabicWordProgress: StateFlow<List<ArabicWordProgressEntity>> =
        dataRepo.observeArabicWordProgress()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val arabicWritingProgress: StateFlow<List<ArabicWritingProgressEntity>> =
        dataRepo.observeArabicWritingProgress()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val educationSearchHistory: StateFlow<List<EducationSearchHistoryEntity>> =
        dataRepo.observeEducationSearchHistory()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeAiSessionId = MutableStateFlow(
        prefsRepo.initialFastBootPreferences().lastActiveAiSessionId.ifBlank { "unified" }
    )
    val activeAiSessionId: StateFlow<String> = _activeAiSessionId.asStateFlow()

    val aiChatSessions: StateFlow<List<AiChatSessionEntity>> = dataRepo.observeAiChatSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val unifiedAiMessages: StateFlow<List<AiMessageEntity>> = _activeAiSessionId
        .flatMapLatest { sid -> dataRepo.observeAiMessagesForSession(sid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiMemories: StateFlow<List<AiMemoryEntity>> = dataRepo.observeAiMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiTasks: StateFlow<List<AiTaskStateEntity>> = dataRepo.observeAiTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAiTask: StateFlow<AiTaskStateEntity?> = dataRepo.observeActiveAiTask()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val providerHealth: StateFlow<List<AiProviderHealthEntity>> = dataRepo.observeProviderHealth()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _providerCredentials = MutableStateFlow(credentialStore.getSnapshot())
    val providerCredentials: StateFlow<ProviderCredentialsSnapshot> = _providerCredentials.asStateFlow()

    private val _providerPingResults = MutableStateFlow<Map<AiProviderId, ProviderPingResult>>(emptyMap())
    val providerPingResults: StateFlow<Map<AiProviderId, ProviderPingResult>> = _providerPingResults.asStateFlow()

    private val _testingProviderId = MutableStateFlow<AiProviderId?>(null)
    val testingProviderId: StateFlow<AiProviderId?> = _testingProviderId.asStateFlow()

    private val _quranState = MutableStateFlow(QuranReaderUiState())
    val quranState: StateFlow<QuranReaderUiState> = _quranState.asStateFlow()

    private val _ayahExplanationState = MutableStateFlow(AyahExplanationState())
    val ayahExplanationState: StateFlow<AyahExplanationState> = _ayahExplanationState.asStateFlow()

    private val _aiUiState = MutableStateFlow(AiChatUiState())
    val aiUiState: StateFlow<AiChatUiState> = _aiUiState.asStateFlow()

    private var activeAiJob: Job? = null

    private val _mealScanState = MutableStateFlow<MealScanUiState>(MealScanUiState.Idle)
    val mealScanState: StateFlow<MealScanUiState> = _mealScanState.asStateFlow()

    private val _previousMealScan = MutableStateFlow<Pair<MealPhotoAnalysis, Bitmap>?>(null)
    val hasPreviousMealScan: StateFlow<Boolean> = _previousMealScan
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _citySearchResults = MutableStateFlow<List<CityPreset>>(emptyList())
    val citySearchResults: StateFlow<List<CityPreset>> = _citySearchResults.asStateFlow()

    private val _isSearchingCity = MutableStateFlow(false)
    val isSearchingCity: StateFlow<Boolean> = _isSearchingCity.asStateFlow()

    private val _backupStatusMessage = MutableStateFlow<String?>(null)
    val backupStatusMessage: StateFlow<String?> = _backupStatusMessage.asStateFlow()

    private val _cloudSyncStatus = MutableStateFlow(CloudSyncStatus())
    val cloudSyncStatus: StateFlow<CloudSyncStatus> = _cloudSyncStatus.asStateFlow()

    private val _initialCloudRestorePending = MutableStateFlow(
        runCatching {
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            val boot = prefsRepo.initialFastBootPreferences()
            uid != null && !(boot.onboardingCompleted && prefsRepo.getLastRestoredCloudUid() == uid)
        }.getOrDefault(false)
    )
    val initialCloudRestorePending: StateFlow<Boolean> = _initialCloudRestorePending.asStateFlow()

    private var activeCloudUid: String? = null
    private var activeCloudDisplayName: String? = null
    private var activeCloudEmail: String? = null
    private var profileMirrorJob: Job? = null
    private var lastGpsElevationMeters: Double = 0.0

    private val _prayerSchedule = MutableStateFlow(
        PrayerCalculator.calculateForDate(
            latitude = 23.8103,
            longitude = 90.4125,
            method = PrayerCalcMethod.KARACHI,
            timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        )
    )
    val prayerSchedule: StateFlow<DailyPrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _nextPrayer = MutableStateFlow(
        PrayerCalculator.getNextPrayer(
            _prayerSchedule.value,
            Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        )
    )
    val nextPrayer: StateFlow<NextPrayerInfo> = _nextPrayer.asStateFlow()

    private val _tasbihCurrentCount = MutableStateFlow(0)
    val tasbihCurrentCount: StateFlow<Int> = _tasbihCurrentCount.asStateFlow()

    init {
        // Defer Surah 1 hydration slightly so cold-start first frames & sign-in restore get full CPU priority
        viewModelScope.launch {
            delay(450L)
            loadSurah(1)
        }

        // Keep audioController's active reciter & offline inventory synced with saved preferences
        viewModelScope.launch {
            preferences
                .map { it.selectedReciterId }
                .distinctUntilChanged()
                .collect { reciterId ->
                    val reciter = SurahCatalog.reciters.firstOrNull { it.id == reciterId }
                        ?: SurahCatalog.reciters.first()
                    audioController.syncActiveReciter(reciter)
                }
        }

        // Clean up any stale/broken legacy Kokoro ONNX cache silently so app stays fast and lightweight
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { speechPlayer.purgeStaleKokoroCacheOnce() }
        }

        // Always start RuhZena AI on a fresh New Chat page on app launch & after Google restore
        // so previous conversations stay organized inside the left-swipe Chat History drawer.
        startNewAiChatSession()

        viewModelScope.launch {
            habits.collect { list ->
                if (list.isEmpty()) {
                    dataRepo.seedStarterHabitsIfEmpty(list)
                }
            }
        }

        // 1. Lightweight Prayer Schedule collector (recalculates ONLY when location/method changes)
        viewModelScope.launch {
            preferences
                .map {
                    listOf(
                        it.latitude,
                        it.longitude,
                        it.locationTimeZoneId,
                        it.prayerCalcMethod,
                        it.asrJuristicMethod
                    )
                }
                .distinctUntilChanged()
                .collect {
                    val prefs = preferences.value
                    val method = PrayerCalcMethod.fromId(prefs.prayerCalcMethod)
                    val asrShadow = if (prefs.asrJuristicMethod == "HANAFI") 2.0 else 1.0
                    val tz = TimeZone.getTimeZone(prefs.locationTimeZoneId)
                    val cal = Calendar.getInstance(tz)
                    val sched = PrayerCalculator.calculateForDate(
                        latitude = prefs.latitude,
                        longitude = prefs.longitude,
                        method = method,
                        calendar = cal,
                        timeZone = tz,
                        asrShadowFactorOverride = asrShadow,
                        elevationMeters = lastGpsElevationMeters
                    )
                    _prayerSchedule.value = sched
                    _nextPrayer.value = PrayerCalculator.getNextPrayer(sched, cal)
                }
        }

        // 2. Lightweight AI personality & TTS voice configuration collector
        viewModelScope.launch {
            preferences
                .map {
                    listOf(
                        it.aiPersonalityMode,
                        it.speechVoiceStyle,
                        it.kokoroVoiceId,
                        it.characterGender,
                        it.ttsSpeechSpeed,
                        it.ttsEngineMode,
                        it.onlineTtsVoiceId
                    )
                }
                .distinctUntilChanged()
                .collect {
                    val prefs = preferences.value
                    _aiUiState.update { cur ->
                        val savedPersonality = AiPersonality.fromId(prefs.aiPersonalityMode)
                        if (cur.personality != savedPersonality) cur.copy(personality = savedPersonality) else cur
                    }
                    speechPlayer.preferredVoiceStyle = prefs.speechVoiceStyle
                    speechPlayer.selectedKokoroVoiceId = prefs.kokoroVoiceId
                    speechPlayer.selectedOnlineVoiceId = prefs.onlineTtsVoiceId
                    speechPlayer.userProfileGender = prefs.characterGender
                    speechPlayer.speechSpeedMultiplier = prefs.ttsSpeechSpeed
                    speechPlayer.ttsEngineMode = prefs.ttsEngineMode
                }
        }

        // 3. Background Adhan prefetch ONLY when selected Muezzin changes (staggered off cold start)
        viewModelScope.launch(Dispatchers.IO) {
            delay(3_500L)
            preferences
                .map { it.adhanMuezzinId }
                .distinctUntilChanged()
                .collect { muezzinId ->
                    com.example.ruhzena.media.FullAdhanAudioManager.prefetchFullAdhan(app, muezzinId)
                }
        }

        // 4. Background AlarmManager & WorkManager sync ONLY when reminder/prayer settings change
        viewModelScope.launch(Dispatchers.IO) {
            delay(1_200L)
            preferences
                .map {
                    listOf(
                        it.latitude,
                        it.longitude,
                        it.locationTimeZoneId,
                        it.prayerCalcMethod,
                        it.asrJuristicMethod,
                        it.quietHoursEnabled,
                        it.quietStartHour,
                        it.quietEndHour,
                        it.prayerRemindersEnabled,
                        it.waterRemindersEnabled,
                        it.adhkarRemindersEnabled,
                        it.workoutRemindersEnabled,
                        it.bedtimeRemindersEnabled,
                        it.lessonRemindersEnabled,
                        it.hourlyMotivationEnabled,
                        it.notificationToneUri,
                        it.notificationVibrationEnabled,
                        it.mutedUntilEpochMs,
                        it.educationReminderHour,
                        it.educationReminderMinute,
                        it.language.name
                    )
                }
                .distinctUntilChanged()
                .collect {
                    ReminderScheduler.syncSchedules(app, preferences.value)
                }
        }

        // Hydrate persisted last cloud sync timestamp immediately, then defer heavy Quran search-index warm-up
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val savedSync = dataRepo.getGlobalSyncState()
                if (savedSync != null && savedSync.lastStableSyncEpochMs > 0L && _cloudSyncStatus.value.lastSyncedEpochMs == 0L) {
                    _cloudSyncStatus.update { cur ->
                        if (cur.lastSyncedEpochMs == 0L) {
                            cur.copy(lastSyncedEpochMs = savedSync.lastStableSyncEpochMs)
                        } else cur
                    }
                }
            }
            delay(5_500L)
            runCatching { quranRepo.warmSearchIndex() }
        }

        // Automatically resume cloud backup whenever internet reconnects while signed in
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online && activeCloudUid != null && !_cloudSyncStatus.value.synced && !_cloudSyncStatus.value.syncing) {
                    syncWithFirebaseCloud()
                }
            }
        }

        // Minute ticker for live prayer countdown
        viewModelScope.launch {
            while (isActive) {
                val tz = TimeZone.getTimeZone(preferences.value.locationTimeZoneId)
                _nextPrayer.value = PrayerCalculator.getNextPrayer(_prayerSchedule.value, Calendar.getInstance(tz))
                delay(30_000L)
            }
        }
    }

    fun prepareCloudRestoreIfNeeded(uid: String?) {
        if (uid == null) return
        val alreadyRestoredThisUid = preferences.value.onboardingCompleted &&
            prefsRepo.getLastRestoredCloudUid() == uid
        if (activeCloudUid != uid && !alreadyRestoredThisUid) {
            _initialCloudRestorePending.value = true
        }
    }

    fun bindAuthenticatedUser(uid: String, displayName: String?, email: String?) {
        if (activeCloudUid == uid) return
        activeCloudUid = uid
        activeCloudDisplayName = displayName
        activeCloudEmail = email
        val alreadyRestoredThisUid = preferences.value.onboardingCompleted &&
            prefsRepo.getLastRestoredCloudUid() == uid
        if (!alreadyRestoredThisUid) {
            _initialCloudRestorePending.value = true
        }
        syncWithFirebaseCloud()
    }

    fun clearAuthenticatedUser() {
        profileMirrorJob?.cancel()
        profileMirrorJob = null
        activeCloudUid = null
        activeCloudDisplayName = null
        activeCloudEmail = null
        prefsRepo.clearLastRestoredCloudUid()
        _initialCloudRestorePending.value = false
        _cloudSyncStatus.value = CloudSyncStatus()
    }

    fun prepareForSignOut() {
        clearAuthenticatedUser()
        viewModelScope.launch {
            prefsRepo.resetOnboardingForSignOut()
        }
    }

    fun syncWithFirebaseCloud() {
        val uid = activeCloudUid ?: run {
            _initialCloudRestorePending.value = false
            return
        }
        if (_cloudSyncStatus.value.syncing) return
        viewModelScope.launch {
            val isBn = preferences.value.language == AppLanguage.BANGLA
            _cloudSyncStatus.update { it.copy(syncing = true, errorMessage = null) }
            try {
                // =========================================================================
                // PHASE 1 (ULTRA-FAST GATE — ~120–250ms, 1 single Firestore document read):
                // Fetch ONLY users/{uid} so onboarding & per-section tutorial state restore
                // BEFORE navigating — zero Onboarding flash, zero Tutorial flash!
                // =========================================================================
                var profileRes = withTimeoutOrNull(7_000L) {
                    cloudRepo.pullUserProfileOnly(preferServer = true)
                }
                if (profileRes == null || profileRes.isFailure) {
                    // Instant cache fallback if server is temporarily unreachable
                    val cacheRes = withTimeoutOrNull(1_500L) {
                        cloudRepo.pullUserProfileOnly(preferServer = false)
                    }
                    if (cacheRes != null && cacheRes.isSuccess) {
                        profileRes = cacheRes
                    }
                }

                // CRITICAL DATA-SAFETY GUARD:
                // Never push local state over cloud when the profile pull failed!
                if (profileRes == null || profileRes.isFailure) {
                    _initialCloudRestorePending.value = false
                    val errMsg = if (profileRes == null) {
                        if (isBn) "ক্লাউড সার্ভারে সংযোগ করতে সময় বেশি লাগছে — ইন্টারনেট চেক করে আবার চেষ্টা করুন।"
                        else "Cloud backup timed out — check your internet connection and tap Sync Now."
                    } else {
                        RuhZenaCloudRepository.friendlyErrorMessage(profileRes.exceptionOrNull(), isBn)
                    }
                    _cloudSyncStatus.update {
                        it.copy(
                            synced = false,
                            syncing = false,
                            errorMessage = errMsg
                        )
                    }
                    return@launch
                }

                val remoteProfile = profileRes.getOrNull()
                if (remoteProfile != null) {
                    val inferOnboardingDone = remoteProfile.onboardingCompleted ||
                        remoteProfile.characterGender.isNotBlank() ||
                        (remoteProfile.displayName.isNotBlank() && (
                            remoteProfile.tasbihTotalCount > 0 ||
                                remoteProfile.lastReadSurah > 1 ||
                                remoteProfile.lastReadAyah > 1 ||
                                remoteProfile.completedTutorialPagesCsv.isNotBlank() ||
                                remoteProfile.tutorialCompleted
                            ))
                    val outcome = prefsRepo.applyCloudProfileRestore(
                        remote = remoteProfile,
                        shouldMarkOnboardingDone = inferOnboardingDone
                    )
                    // Wait for DataStore -> `preferences` StateFlow to reflect the restored values
                    // BEFORE dropping the restore gate so Onboarding/Tutorial NEVER flash for even 1 frame!
                    withTimeoutOrNull(700L) {
                        preferences.first { cur ->
                            (!outcome.onboardingCompleted || cur.onboardingCompleted) &&
                                (!outcome.tutorialCompleted || cur.tutorialCompleted) &&
                                (outcome.completedTutorialPagesCsv.isEmpty() ||
                                    cur.completedTutorialPagesCsv == outcome.completedTutorialPagesCsv)
                        }
                    }
                    prefsRepo.markCloudProfileRestoredForUid(uid)
                }

                // Profile & tutorial flags are now live in `preferences` — enter app IMMEDIATELY!
                _initialCloudRestorePending.value = false

                // =========================================================================
                // PHASE 2 (FAST NON-BLOCKING BACKGROUND SYNC — ~200–400ms):
                // Fetch the 9 subcollections in parallel, merge into Room in 1 atomic
                // transaction, and push ONLY dirty/missing docs in 1 Firestore WriteBatch!
                // =========================================================================
                val collectionsRes = withTimeoutOrNull(8_000L) {
                    cloudRepo.pullCollectionsOnly(
                        preloadedProfile = remoteProfile,
                        preferServer = true
                    )
                }
                if (collectionsRes == null || collectionsRes.isFailure) {
                    val errMsg = if (collectionsRes == null) {
                        if (isBn) "ক্লাউড ডেটা সিঙ্ক সময় শেষ হয়েছে — ব্যাকগ্রাউন্ডে আবার চেষ্টা হবে।"
                        else "Cloud data sync timed out — will retry automatically."
                    } else {
                        RuhZenaCloudRepository.friendlyErrorMessage(collectionsRes.exceptionOrNull(), isBn)
                    }
                    _cloudSyncStatus.update {
                        it.copy(
                            synced = false,
                            syncing = false,
                            errorMessage = errMsg
                        )
                    }
                    return@launch
                }

                val bundle = collectionsRes.getOrThrow()

                // Legacy fallback: if user had subcollection data before `onboardingCompleted` existed
                if (remoteProfile != null && !preferences.value.onboardingCompleted) {
                    val hasRemoteActivity = bundle.habits.isNotEmpty() ||
                        bundle.journal.isNotEmpty() ||
                        bundle.aiSessions.isNotEmpty() ||
                        bundle.workouts.isNotEmpty() ||
                        bundle.waterLogs.isNotEmpty() ||
                        bundle.bookmarks.isNotEmpty() ||
                        bundle.tasbihRecords.any { it.totalCount > 0 }
                    if (hasRemoteActivity) {
                        prefsRepo.applyCloudProfileRestore(remoteProfile, shouldMarkOnboardingDone = true)
                        prefsRepo.markCloudProfileRestoredForUid(uid)
                    }
                }

                // Merge ALL 9 pulled collections inside ONE atomic Room transaction
                // (prevents 50+ separate Room Flow emissions / UI frame stutters!)
                withContext(Dispatchers.IO) {
                    dataRepo.runInTransaction {
                        // Habits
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

                        // Journal
                        val existingJournalKeys = dataRepo.getAllJournalEntriesSnapshot()
                            .map { "${it.dateKey}|${it.title.trim().lowercase()}" }
                            .toMutableSet()
                        bundle.journal.forEach { remote ->
                            val key = "${remote.dateKey}|${remote.title.trim().lowercase()}"
                            if (key !in existingJournalKeys) {
                                existingJournalKeys.add(key)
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

                        // Workouts
                        val existingWorkoutKeys = dataRepo.getAllWorkoutsSnapshot()
                            .map { "${it.dateKey}|${it.routineTitle.trim().lowercase()}|${it.durationMinutes}|${it.exercisesCompleted}" }
                            .toMutableSet()
                        bundle.workouts.forEach { remote ->
                            val key = "${remote.dateKey}|${remote.routineTitle.trim().lowercase()}|${remote.durationMinutes}|${remote.exercisesCompleted}"
                            if (key !in existingWorkoutKeys) {
                                existingWorkoutKeys.add(key)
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

                        // Water Logs
                        val existingWaterKeys = dataRepo.getAllWaterLogsSnapshot()
                            .map { "${it.dateKey}|${it.amountMl}|${it.timestamp}" }
                            .toMutableSet()
                        bundle.waterLogs.forEach { remote ->
                            val restoredTs = RuhZenaCloudRepository.extractDocTimestampMs(
                                docId = remote.id,
                                fallbackServerMs = remote.createdAt?.toDate()?.time
                            )
                            val key = "${remote.dateKey}|${remote.amountMl}|$restoredTs"
                            if (key !in existingWaterKeys) {
                                existingWaterKeys.add(key)
                                dataRepo.insertRestoredWaterLog(
                                    amountMl = remote.amountMl,
                                    dateKey = remote.dateKey,
                                    timestamp = restoredTs
                                )
                            }
                        }

                        // Bookmarks
                        val localBookmarks = dataRepo.getAllBookmarksSnapshot()
                        val existingBookmarkKeys = localBookmarks.map { it.key }.toMutableSet()
                        val existingBookmarkSigs = localBookmarks
                            .map { "${it.itemType}|${it.surahNumber}|${it.ayahNumber}|${it.title.trim().lowercase()}" }
                            .toMutableSet()
                        bundle.bookmarks.forEach { remote ->
                            val candidateKey = remote.id.removePrefix("bm_")
                                .ifBlank { "${remote.itemType}_${remote.surahNumber}_${remote.ayahNumber}" }
                            val sig = "${remote.itemType}|${remote.surahNumber}|${remote.ayahNumber}|${remote.title.trim().lowercase()}"
                            if (candidateKey !in existingBookmarkKeys && sig !in existingBookmarkSigs) {
                                existingBookmarkKeys.add(candidateKey)
                                existingBookmarkSigs.add(sig)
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

                        // AI Chat Sessions
                        val localSessionsMap = dataRepo.getAiChatSessionsSnapshot().associateBy { it.id }
                        val recoveredSessions = bundle.aiSessions.mapNotNull { remote ->
                            val sid = remote.sessionId.ifBlank { return@mapNotNull null }
                            val local = localSessionsMap[sid]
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
                        if (recoveredSessions.isNotEmpty()) {
                            dataRepo.insertAiChatSessions(recoveredSessions)
                        }

                        // AI Messages
                        val localMsgs = dataRepo.getAllAiMessagesSnapshot()
                        val existingMsgSigs = localMsgs.map { "${it.sessionId}|${it.role.uppercase()}|${it.timestamp}|${it.content.take(60)}" }.toHashSet()
                        val recoveredMessages = bundle.aiMessages.mapNotNull { remote ->
                            val role = if (remote.role.equals("assistant", ignoreCase = true)) "ASSISTANT" else "USER"
                            val sig = "${remote.sessionId}|$role|${remote.timestampMs}|${remote.text.take(60)}"
                            if (sig in existingMsgSigs) return@mapNotNull null
                            existingMsgSigs.add(sig)
                            AiMessageEntity(
                                sessionId = remote.sessionId.ifBlank { "unified" },
                                mode = if (remote.mode.equals("SCHOLAR", ignoreCase = true)) "EXPERT" else "COMPANION",
                                role = role,
                                content = remote.text,
                                timestamp = remote.timestampMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                            )
                        }
                        if (recoveredMessages.isNotEmpty()) {
                            dataRepo.insertAiMessages(recoveredMessages)
                        }

                        // AI Memories
                        val existingMems = dataRepo.getAllAiMemoriesSnapshot()
                            .map { "${it.category.uppercase()}|${it.content.trim().lowercase()}" }.toSet()
                        bundle.aiMemories.forEach { remote ->
                            val key = "${remote.category.uppercase()}|${remote.factValue.trim().lowercase()}"
                            if (key !in existingMems && remote.factValue.isNotBlank()) {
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

                        // Tasbih Records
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
                }

                // After restoring historical AI chats from Google Cloud, ensure the user lands on
                // a fresh New Chat (never auto-opening an old restored chat); old chats stay in the drawer.
                val restoredSessionIds = bundle.aiSessions.map { it.sessionId }.toSet()
                if (_activeAiSessionId.value in restoredSessionIds || _activeAiSessionId.value == "unified") {
                    startNewAiChatSession()
                }

                // =========================================================================
                // PHASE 3 (DIFF-ONLY WRITEBATCH BACKUP — 0 writes if already in sync!):
                // Only write profile if changed, and commit dirty/new records via WriteBatch.
                // =========================================================================
                val freshPrefs = prefsRepo.preferencesFlow.first()
                if (cloudRepo.profileNeedsCloudUpdate(
                        remote = remoteProfile,
                        prefs = freshPrefs,
                        displayNameOverride = activeCloudDisplayName,
                        emailOverride = activeCloudEmail
                    )
                ) {
                    val profilePush = cloudRepo.upsertUserProfile(
                        prefs = freshPrefs,
                        displayNameOverride = activeCloudDisplayName,
                        emailOverride = activeCloudEmail
                    )
                    if (profilePush.isFailure) {
                        _cloudSyncStatus.update {
                            it.copy(
                                synced = false,
                                syncing = false,
                                errorMessage = RuhZenaCloudRepository.friendlyErrorMessage(profilePush.exceptionOrNull(), isBn)
                            )
                        }
                        return@launch
                    }
                }

                val localHabits = withContext(Dispatchers.IO) { dataRepo.getAllHabitsSnapshot() }
                val localJournal = withContext(Dispatchers.IO) { dataRepo.getAllJournalEntriesSnapshot() }
                val localWorkouts = withContext(Dispatchers.IO) { dataRepo.getAllWorkoutsSnapshot() }
                val localWaterLogs = withContext(Dispatchers.IO) { dataRepo.getAllWaterLogsSnapshot() }
                val localBookmarks = withContext(Dispatchers.IO) { dataRepo.getAllBookmarksSnapshot() }
                val allAiSessions = withContext(Dispatchers.IO) { dataRepo.getAiChatSessionsSnapshot() }
                val allAiMessages = withContext(Dispatchers.IO) { dataRepo.getAllAiMessagesSnapshot() }
                val allAiMemories = withContext(Dispatchers.IO) { dataRepo.getAllAiMemoriesSnapshot() }
                val allTasbih = withContext(Dispatchers.IO) { dataRepo.getTasbihRecordsSnapshot() }

                val batchRes = cloudRepo.pushDirtyRecordsBatch(
                    remoteBundle = bundle,
                    localHabits = localHabits,
                    localJournal = localJournal,
                    localWorkouts = localWorkouts,
                    localWaterLogs = localWaterLogs,
                    localBookmarks = localBookmarks,
                    localAiSessions = allAiSessions,
                    localAiMessages = allAiMessages,
                    localAiMemories = allAiMemories,
                    localTasbih = allTasbih
                )

                val syncedNowMs = System.currentTimeMillis()
                val syncedTasbihIds = batchRes.getOrNull()?.second.orEmpty()

                withContext(Dispatchers.IO) {
                    dataRepo.runInTransaction {
                        syncedTasbihIds.forEach { pid -> dataRepo.markTasbihSynced(pid) }
                        val existingState = dataRepo.getGlobalSyncState()
                        dataRepo.saveGlobalSyncState(
                            SyncStateEntity(
                                key = "GLOBAL_OFFLINE_SYNC",
                                lastStableSyncEpochMs = syncedNowMs,
                                quranSurahsSyncedCount = existingState?.quranSurahsSyncedCount ?: 114,
                                duaRecordsCount = existingState?.duaRecordsCount ?: IslamicContentData.duaList.size,
                                tasbihRecordsCount = allTasbih.size,
                                aiSessionsSyncedCount = allAiSessions.size,
                                lastStatusNote = if (batchRes.isSuccess) "CLOUD_SYNCED" else "CLOUD_PARTIAL"
                            )
                        )
                    }
                }

                val summaryParts = buildList {
                    add(if (isBn) "প্রোফাইল ও টিউটোরিয়াল" else "Profile & tutorials")
                    if (localHabits.isNotEmpty()) add(if (isBn) "${localHabits.size} অভ্যাস" else "${localHabits.size} habits")
                    if (localJournal.isNotEmpty()) add(if (isBn) "${localJournal.size} জার্নাল" else "${localJournal.size} journals")
                    if (localWorkouts.isNotEmpty()) add(if (isBn) "${localWorkouts.size} ওয়ার্কআউট" else "${localWorkouts.size} workouts")
                    if (localWaterLogs.isNotEmpty()) add(if (isBn) "${localWaterLogs.size} পানি লগ" else "${localWaterLogs.size} water logs")
                    if (localBookmarks.isNotEmpty()) add(if (isBn) "${localBookmarks.size} বুকমার্ক" else "${localBookmarks.size} bookmarks")
                    if (allAiSessions.isNotEmpty()) add(if (isBn) "${allAiSessions.size} এআই চ্যাট" else "${allAiSessions.size} AI chats")
                    val activeTasbih = allTasbih.count { it.totalCount > 0 }
                    if (activeTasbih > 0) add(if (isBn) "$activeTasbih তাসবিহ" else "$activeTasbih Tasbih")
                }

                if (batchRes.isSuccess) {
                    _cloudSyncStatus.value = CloudSyncStatus(
                        synced = true,
                        syncing = false,
                        lastSyncedEpochMs = syncedNowMs,
                        syncedCountsSummary = summaryParts.joinToString(" • "),
                        errorMessage = null
                    )
                } else {
                    _cloudSyncStatus.value = CloudSyncStatus(
                        synced = false,
                        syncing = false,
                        lastSyncedEpochMs = syncedNowMs,
                        syncedCountsSummary = summaryParts.joinToString(" • "),
                        errorMessage = RuhZenaCloudRepository.friendlyErrorMessage(batchRes.exceptionOrNull(), isBn)
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Cloud sync failed for uid=$uid", e)
                _cloudSyncStatus.update {
                    it.copy(
                        synced = false,
                        syncing = false,
                        errorMessage = RuhZenaCloudRepository.friendlyErrorMessage(e, isBn)
                    )
                }
            } finally {
                _initialCloudRestorePending.value = false
            }
        }
    }

    private fun mirrorProfileToCloud(immediate: Boolean = false) {
        if (activeCloudUid == null) return
        profileMirrorJob?.cancel()
        profileMirrorJob = viewModelScope.launch {
            if (!immediate) delay(1_200L)
            val latestPrefs = prefsRepo.preferencesFlow.first()
            val res = cloudRepo.upsertUserProfile(
                prefs = latestPrefs,
                displayNameOverride = activeCloudDisplayName,
                emailOverride = activeCloudEmail
            )
            if (res.isSuccess) {
                _cloudSyncStatus.update { cur ->
                    cur.copy(
                        synced = true,
                        lastSyncedEpochMs = System.currentTimeMillis(),
                        errorMessage = null
                    )
                }
            }
        }
    }

    // Language, Theme, Country & Onboarding
    fun setLanguage(language: AppLanguage) = viewModelScope.launch {
        prefsRepo.setLanguage(language)
        val isBn = language == AppLanguage.BANGLA
        RuhZenaNotificationHelper.createChannels(app, isBn = isBn)
        ReminderScheduler.syncSchedules(app, preferences.value.copy(language = language))
        RuhZenaWidgetUpdater.updateAll(app)
        mirrorProfileToCloud()
    }

    fun setAiResponseLanguage(languageCode: String) = viewModelScope.launch {
        prefsRepo.setAiResponseLanguage(languageCode)
        mirrorProfileToCloud()
    }

    fun setThemeMode(themeMode: String) = viewModelScope.launch {
        prefsRepo.setThemeMode(themeMode)
        mirrorProfileToCloud()
    }

    fun setCountry(country: CountryPreset, updateLocationDefaults: Boolean = true) = viewModelScope.launch {
        prefsRepo.setCountry(country, updateLocationDefaults)
        mirrorProfileToCloud()
    }

    fun setUiFontScale(scale: Float) = viewModelScope.launch {
        prefsRepo.setUiFontScale(scale)
    }

    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setReducedMotion(enabled)
    }

    fun setAsrJuristicMethod(method: String) = viewModelScope.launch {
        prefsRepo.setAsrJuristicMethod(method)
        mirrorProfileToCloud()
    }

    fun setHijriOffsetDays(offset: Int) = viewModelScope.launch {
        prefsRepo.setHijriOffsetDays(offset)
    }

    fun setRamadanModeEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setRamadanModeEnabled(enabled)
        ReminderScheduler.syncSchedules(app, preferences.value.copy(ramadanModeEnabled = enabled))
        RuhZenaWidgetUpdater.updateAll(app)
    }

    fun recordHifzSession(surahNumber: Int) = viewModelScope.launch {
        prefsRepo.recordHifzSession(surahNumber)
    }

    fun toggleRamadanFastDay(dayNumber: Int) = viewModelScope.launch {
        prefsRepo.toggleRamadanFastDay(dayNumber)
    }

    fun toggleRamadanJuz(juzNumber: Int) = viewModelScope.launch {
        prefsRepo.toggleRamadanJuz(juzNumber)
    }

    fun incrementRamadanTarawih() = viewModelScope.launch {
        prefsRepo.incrementRamadanTarawih()
    }

    fun incrementRamadanSadaqah() = viewModelScope.launch {
        prefsRepo.incrementRamadanSadaqah()
    }

    fun setLearningMode(mode: String) = viewModelScope.launch {
        prefsRepo.setLearningMode(mode)
    }

    fun selectLearningTrack(mode: String) = viewModelScope.launch {
        prefsRepo.selectLearningTrack(mode)
    }

    fun toggleArabicLetterMastered(letterKey: String) = viewModelScope.launch {
        prefsRepo.toggleArabicLetterMastered(letterKey)
    }

    fun completeLearningStep(stepNumber: Int) = viewModelScope.launch {
        prefsRepo.completeLearningStep(stepNumber)
    }

    fun setLearningAllAccess(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setLearningAllAccess(enabled)
    }

    fun selectLearningExperience(isExperienced: Boolean) = viewModelScope.launch {
        prefsRepo.selectLearningTrack(if (isExperienced) "EXPERIENCED" else "BEGINNER")
        prefsRepo.setLearningAllAccess(isExperienced)
    }

    fun setEducationMode(mode: EducationMode) = viewModelScope.launch {
        val isExp = mode == EducationMode.EXPERIENCED
        prefsRepo.selectLearningTrack(if (isExp) "EXPERIENCED" else "BEGINNER")
        prefsRepo.setLearningAllAccess(isExp)
    }

    fun recordEducationLessonOpened(lessonId: String) = viewModelScope.launch {
        dataRepo.recordEducationLessonOpened(lessonId)
        prefsRepo.setEducationLastLessonId(lessonId)
    }

    fun updateEducationLessonCompletion(lessonId: String, completed: Boolean, estimatedMinutes: Int) = viewModelScope.launch {
        dataRepo.updateEducationLessonCompletion(lessonId, completed, estimatedMinutes)
    }

    fun toggleEducationLessonBookmark(lessonId: String) = viewModelScope.launch {
        dataRepo.toggleEducationLessonBookmark(lessonId)
    }

    fun toggleEducationLessonOfflineSaved(lessonId: String) = viewModelScope.launch {
        dataRepo.toggleEducationLessonOfflineSaved(lessonId)
    }

    fun saveEducationLessonNote(lessonId: String, note: String) = viewModelScope.launch {
        dataRepo.saveEducationLessonNote(lessonId, note)
    }

    fun recordEducationExamAttempt(request: ActiveExamRequest, result: ExamSubmissionResult) = viewModelScope.launch {
        dataRepo.recordEducationExamAttempt(
            examId = request.examId,
            examType = request.examType,
            levelNumber = request.levelNumber,
            moduleId = request.moduleId,
            scorePercent = result.scorePercent,
            passed = result.passed,
            totalQuestions = result.totalQuestions,
            correctCount = result.correctCount,
            weakTopicIds = result.weakTopicTags,
            linkedLessonId = request.linkedLessonId
        )
    }

    fun recordEducationDailyChallenge(correct: Boolean, topicTag: String) = viewModelScope.launch {
        dataRepo.recordEducationExamAttempt(
            examId = "daily_challenge_${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}",
            examType = "DAILY_CHALLENGE",
            levelNumber = 0,
            moduleId = "",
            scorePercent = if (correct) 100 else 0,
            passed = correct,
            totalQuestions = 1,
            correctCount = if (correct) 1 else 0,
            weakTopicIds = if (correct) emptyList() else listOf(topicTag),
            linkedLessonId = null
        )
    }

    fun toggleArabicWordBookmark(wordId: String) = viewModelScope.launch {
        dataRepo.toggleArabicWordBookmark(wordId)
    }

    fun markArabicWordReviewed(wordId: String, mastered: Boolean? = null) = viewModelScope.launch {
        dataRepo.markArabicWordReviewed(wordId, mastered)
    }

    fun recordArabicWritingPractice(itemKey: String, coverageScore: Int, mastered: Boolean) = viewModelScope.launch {
        dataRepo.recordArabicWritingPractice(itemKey, coverageScore, mastered)
    }

    fun saveEducationSearchQuery(query: String) = viewModelScope.launch {
        dataRepo.saveEducationSearchQuery(query)
    }

    fun deleteEducationSearchQuery(query: String) = viewModelScope.launch {
        dataRepo.deleteEducationSearchQuery(query)
    }

    fun clearEducationSearchHistory() = viewModelScope.launch {
        dataRepo.clearEducationSearchHistory()
    }

    fun setEducationDailyGoalMinutes(minutes: Int) = viewModelScope.launch {
        prefsRepo.setEducationDailyGoalMinutes(minutes)
    }

    fun setEducationPassingThreshold(percent: Int) = viewModelScope.launch {
        prefsRepo.setEducationPassingThreshold(percent)
    }

    fun setEducationTextScale(scale: Float) = viewModelScope.launch {
        prefsRepo.setEducationTextScale(scale)
    }

    fun setEducationLessonRemindersEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.updateReminderSettings(lesson = enabled)
        ReminderScheduler.syncSchedules(app, preferences.value.copy(lessonRemindersEnabled = enabled))
    }

    fun setEducationReminderSchedule(hour: Int, minute: Int) = viewModelScope.launch {
        prefsRepo.setEducationReminderSchedule(hour, minute)
        if (preferences.value.lessonRemindersEnabled) {
            ReminderScheduler.syncSchedules(
                app,
                preferences.value.copy(educationReminderHour = hour, educationReminderMinute = minute)
            )
        }
    }

    fun speakArabic(itemId: String, arabicText: String, fallbackPronunciation: String = "", slow: Boolean = false) {
        val reciter = SurahCatalog.reciters.firstOrNull { it.id == preferences.value.selectedReciterId }
            ?: SurahCatalog.reciters.first()
        audioController.playRealHumanArabic(
            trackId = itemId,
            title = fallbackPronunciation.take(40),
            arabicText = arabicText,
            fallbackPronunciation = fallbackPronunciation,
            reciter = reciter,
            slow = slow
        )
    }

    fun speakLocalized(itemId: String, text: String) {
        val lang = preferences.value.language
        speechPlayer.toggleSpeakLocalized(
            itemId = itemId,
            text = text,
            isBangla = lang == AppLanguage.BANGLA,
            languageCode = lang.code
        )
    }

    fun speakAiReply(itemId: String, markdownText: String) {
        speechPlayer.toggleSpeakAiReply(
            itemId = itemId,
            markdownText = markdownText,
            isBangla = preferences.value.language == AppLanguage.BANGLA,
            preferredLanguageCode = preferences.value.aiResponseLanguage
        )
    }

    fun speakAiSmartSummary(itemId: String, markdownText: String) {
        speechPlayer.toggleSpeakAiSmartSummary(
            itemId = itemId,
            markdownText = markdownText,
            isBangla = preferences.value.language == AppLanguage.BANGLA,
            preferredLanguageCode = preferences.value.aiResponseLanguage
        )
    }

    fun setAiAutoReadReplies(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAiAutoReadReplies(enabled)
    }

    fun setTtsSpeechSpeed(speed: Float) = viewModelScope.launch {
        val clamped = speed.coerceIn(0.75f, 1.35f)
        speechPlayer.speechSpeedMultiplier = clamped
        prefsRepo.setTtsSpeechSpeed(clamped)
    }

    fun stopSpeech() {
        speechPlayer.stop()
    }

    /**
     * Enforces foreground-only playback for all non-Quran audio (TTS, voice previews,
     * Adhan previews). Only Quran recitation playback stays active in the background.
     */
    fun stopNonQuranAudioOnBackground() {
        speechPlayer.stop()
        com.example.ruhzena.media.FullAdhanAudioManager.stopPreviewIfActive(app)
    }

    fun toggleSpeechPauseResume() {
        speechPlayer.togglePauseResume()
    }

    fun setKidsModeEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setKidsModeEnabled(enabled)
    }

    fun detectCountryViaGps(onResult: (CountryPreset?, LocationFetchResult) -> Unit) = viewModelScope.launch {
        val locRes = LocationHelper.fetchCurrentOrLastLocation(app)
        if (locRes is LocationFetchResult.Success) {
            lastGpsElevationMeters = locRes.location.altitudeMeters
            val matched = CountryCatalog.findByCode(locRes.location.countryCode)
                ?: CountryCatalog.findByLocationLabel(locRes.location.name)
                ?: CountryCatalog.findByCoordinates(locRes.location.latitude, locRes.location.longitude)
            prefsRepo.setCountry(matched, updateLocationDefaults = false)
            prefsRepo.setPrayerCalcMethod(PrayerCalcMethod.fromId(matched.defaultMethodId).id)
            prefsRepo.setAsrJuristicMethod(matched.defaultAsrSchool)
            prefsRepo.setLocation(
                locRes.location.name,
                locRes.location.latitude,
                locRes.location.longitude,
                locRes.location.timeZoneId
            )
            mirrorProfileToCloud()
            onResult(matched, locRes)
        } else {
            onResult(null, locRes)
        }
    }

    fun setNotificationTone(uriString: String) = viewModelScope.launch {
        prefsRepo.setNotificationTone(uriString)
    }

    fun setNotificationVibration(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setNotificationVibration(enabled)
    }

    fun setMotivationBannerDismissed(dismissed: Boolean) = viewModelScope.launch {
        prefsRepo.setMotivationBannerDismissed(dismissed)
    }

    fun setQuickJumpSlots(shortcuts: List<com.example.ruhzena.ui.components.PortalQuickLaunch>) = viewModelScope.launch {
        prefsRepo.setQuickJumpSlotsCsv(com.example.ruhzena.ui.components.PortalQuickLaunch.toCsv(shortcuts))
    }

    private fun pushTutorialProgressImmediately() {
        if (activeCloudUid == null) return
        viewModelScope.launch {
            val latestPrefs = prefsRepo.preferencesFlow.first()
            val firstTry = cloudRepo.updateTutorialProgress(
                prefs = latestPrefs,
                displayNameOverride = activeCloudDisplayName,
                emailOverride = activeCloudEmail
            )
            if (firstTry.isFailure) {
                delay(1_500L)
                if (activeCloudUid != null) {
                    val refreshed = prefsRepo.preferencesFlow.first()
                    cloudRepo.updateTutorialProgress(
                        prefs = refreshed,
                        displayNameOverride = activeCloudDisplayName,
                        emailOverride = activeCloudEmail
                    )
                }
            }
        }
    }

    fun setTutorialCompleted(completed: Boolean) = viewModelScope.launch {
        prefsRepo.setTutorialCompleted(completed)
        pushTutorialProgressImmediately()
    }

    fun markTutorialPageCompleted(pageId: String) = viewModelScope.launch {
        prefsRepo.markTutorialPageCompleted(pageId)
        pushTutorialProgressImmediately()
    }

    fun resetAllTutorials() = viewModelScope.launch {
        prefsRepo.resetAllTutorials()
        pushTutorialProgressImmediately()
    }

    fun setAdhanMuezzinId(muezzinId: String) = viewModelScope.launch {
        prefsRepo.setAdhanMuezzinId(muezzinId)
        com.example.ruhzena.media.FullAdhanAudioManager.prefetchFullAdhan(app, muezzinId)
    }

    val activeTtsEngine: StateFlow<com.example.ruhzena.media.ActiveTtsEngine> get() = speechPlayer.activeTtsEngine
    val ttsEngineNotice: StateFlow<String?> get() = speechPlayer.ttsEngineNotice
    val loadingSpeechItemId: StateFlow<String?> get() = speechPlayer.loadingItemId

    fun setSpeechVoiceStyle(style: String) = viewModelScope.launch {
        speechPlayer.preferredVoiceStyle = style
        prefsRepo.setSpeechVoiceStyle(style)
    }

    fun setTtsEngineMode(mode: String) = viewModelScope.launch {
        speechPlayer.stop()
        speechPlayer.ttsEngineMode = mode
        prefsRepo.setTtsEngineMode(mode)
    }

    fun selectOnlineNeuralVoice(voiceId: String) = viewModelScope.launch {
        val clean = voiceId.trim().ifBlank { com.example.ruhzena.media.neural.OnlineNeuralVoiceCatalog.AUTO_VOICE_ID }
        speechPlayer.selectedOnlineVoiceId = clean
        prefsRepo.setOnlineTtsVoiceId(clean)
    }

    fun previewOnlineNeuralVoice(voiceId: String) {
        speechPlayer.previewOnlineNeuralVoice(voiceId)
    }

    fun selectKokoroVoice(voiceId: String) = viewModelScope.launch {
        val clean = voiceId.trim().ifBlank { com.example.ruhzena.media.kokoro.KokoroVoiceCatalog.AUTO_VOICE_ID }
        speechPlayer.selectedKokoroVoiceId = clean
        prefsRepo.setKokoroVoiceId(clean)
        // If Kokoro is already installed and the chosen voice isn't on disk yet, fetch its 510KB style file immediately
        val effective = com.example.ruhzena.media.kokoro.KokoroVoiceCatalog.resolveEffectiveVoiceId(
            selectedVoiceId = clean,
            characterGender = preferences.value.characterGender,
            legacySpeechVoiceStyle = preferences.value.speechVoiceStyle
        )
        if (speechPlayer.kokoroModelManager.isReady() && !speechPlayer.kokoroModelManager.isVoiceInstalled(effective)) {
            speechPlayer.kokoroModelManager.ensureVoiceInstalled(effective)
        }
    }

    fun previewKokoroVoice(voiceId: String) {
        speechPlayer.previewKokoroVoice(voiceId)
    }

    fun downloadKokoroModel() {
        val effective = com.example.ruhzena.media.kokoro.KokoroVoiceCatalog.resolveEffectiveVoiceId(
            selectedVoiceId = preferences.value.kokoroVoiceId,
            characterGender = preferences.value.characterGender,
            legacySpeechVoiceStyle = preferences.value.speechVoiceStyle
        )
        speechPlayer.kokoroModelManager.startDownload(extraVoiceIds = setOf(effective))
    }

    fun cancelKokoroDownload() {
        speechPlayer.kokoroModelManager.cancelDownload()
    }

    fun uninstallKokoroModel() = viewModelScope.launch {
        speechPlayer.stop()
        speechPlayer.kokoroModelManager.uninstallModel()
    }

    fun completeOnboarding() = viewModelScope.launch {
        prefsRepo.completeOnboarding()
        mirrorProfileToCloud(immediate = true)
    }

    fun saveOnboardingProfile(
        name: String,
        ageYears: Int,
        weightKg: Int,
        heightCm: Int,
        characterGender: String,
        level: String,
        goal: String,
        equipment: String,
        limitation: String
    ) = viewModelScope.launch {
        prefsRepo.saveOnboardingProfile(
            name = name,
            ageYears = ageYears,
            weightKg = weightKg,
            heightCm = heightCm,
            characterGender = characterGender,
            level = level,
            goal = goal,
            equipment = equipment,
            limitation = limitation
        )
        mirrorProfileToCloud(immediate = true)
    }

    // Quran Reader, Explanations & Audio
    fun loadSurah(surahNumber: Int) = viewModelScope.launch {
        _quranState.update { it.copy(selectedSurahNumber = surahNumber, isLoading = true, errorMessage = null) }
        when (val res = quranRepo.loadSurah(surahNumber, isOnline.value)) {
            is SurahLoadResult.Success -> {
                _quranState.update {
                    it.copy(
                        ayahs = res.ayahs,
                        isLoading = false,
                        isFromOfflineCache = res.fromOfflineCache,
                        errorMessage = null
                    )
                }
                if (preferences.value.lastReadSurah != surahNumber) {
                    prefsRepo.setLastRead(surahNumber, 1)
                }
            }
            is SurahLoadResult.Error -> {
                _quranState.update {
                    it.copy(
                        ayahs = emptyList(),
                        isLoading = false,
                        isFromOfflineCache = false,
                        errorMessage = res.message
                    )
                }
            }
        }
    }

    fun loadAyahExplanation(ayah: QuranAyah, forceRefresh: Boolean = false) = viewModelScope.launch {
        _ayahExplanationState.value = AyahExplanationState(selectedAyah = ayah, isLoading = true, explanation = null)
        val res = quranRepo.loadAyahExplanation(ayah, isOnline.value, preferences.value.language, forceRefresh)
        _ayahExplanationState.value = AyahExplanationState(
            selectedAyah = ayah,
            isLoading = false,
            explanation = res.explanation,
            isAiGenerated = res.isAiGenerated,
            networkError = res.networkError
        )
    }

    fun clearAyahExplanation() {
        _ayahExplanationState.value = AyahExplanationState()
    }

    fun updateLastReadAyah(surah: Int, ayah: Int) = viewModelScope.launch {
        prefsRepo.setLastRead(surah, ayah)
        mirrorProfileToCloud()
    }

    private fun activeReciter(): QuranReciter =
        SurahCatalog.reciters.firstOrNull { it.id == preferences.value.selectedReciterId }
            ?: SurahCatalog.reciters.first()

    fun downloadAllSurahsOffline() {
        viewModelScope.launch {
            if (!_quranState.value.isDownloadingAll) {
                _quranState.update { it.copy(isDownloadingAll = true, downloadProgressCount = 0) }
                quranRepo.downloadAllMissingSurahs(isOnline.value) { done, _ ->
                    _quranState.update { it.copy(downloadProgressCount = done) }
                }
                _quranState.update { it.copy(isDownloadingAll = false) }
                loadSurah(_quranState.value.selectedSurahNumber)
            }
        }
        downloadAllSurahsAudioOffline()
    }

    fun downloadSurahAudioOffline(surahNumber: Int) {
        audioController.downloadSurahAudioOffline(surahNumber, activeReciter())
    }

    fun downloadAllSurahsAudioOffline() {
        audioController.downloadAllSurahsAudioOffline(activeReciter(), SurahCatalog.reciters)
    }

    fun downloadAllDuasAndAdhkarAudioOffline() {
        audioController.downloadAllDuasAndAdhkarAudioOffline(activeReciter())
    }

    fun cancelOfflineAudioDownload() {
        audioController.cancelOfflineAudioDownload()
    }

    fun selectReciter(reciter: QuranReciter) = viewModelScope.launch {
        prefsRepo.setSelectedReciter(reciter.id)
        audioController.switchReciter(reciter)
        audioController.refreshOfflineAudioInventory(reciter)
    }

    fun playSurahAudio(surahNumber: Int, startAyah: Int = 1) {
        val reciter = SurahCatalog.reciters.firstOrNull { it.id == preferences.value.selectedReciterId }
            ?: SurahCatalog.reciters.first()
        audioController.playOrToggleSurahAyah(surahNumber, startAyah, reciter)
    }

    fun playHifzRangeAudio(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        repeatCountPerAyah: Int,
        pauseGapSeconds: Int
    ) {
        val reciter = SurahCatalog.reciters.firstOrNull { it.id == preferences.value.selectedReciterId }
            ?: SurahCatalog.reciters.first()
        audioController.playHifzRange(
            surahNumber = surahNumber,
            startAyah = startAyah,
            endAyah = endAyah,
            repeatCountPerAyah = repeatCountPerAyah,
            pauseGapSeconds = pauseGapSeconds,
            reciter = reciter
        )
    }

    fun playDhikrOrDuaAudio(
        trackId: String,
        title: String,
        subtitle: String,
        quranRef: QuranAudioRef?,
        hisnChapterId: Int?,
        arabicText: String
    ) {
        val reciter = SurahCatalog.reciters.firstOrNull { it.id == preferences.value.selectedReciterId }
            ?: SurahCatalog.reciters.first()
        audioController.playHumanDhikrOrDua(
            trackId = trackId,
            title = title,
            subtitle = subtitle,
            quranRef = quranRef,
            hisnChapterId = hisnChapterId,
            arabicText = arabicText,
            reciter = reciter
        )
    }

    fun setQuranFontSize(sizeSp: Int) = viewModelScope.launch { prefsRepo.setQuranFontSize(sizeSp) }
    fun setShowPronunciation(show: Boolean) = viewModelScope.launch { prefsRepo.setShowPronunciation(show) }

    fun toggleBookmark(bookmark: BookmarkEntity, isSaved: Boolean) = viewModelScope.launch {
        dataRepo.toggleBookmark(bookmark, isSaved)
        if (activeCloudUid != null) {
            if (isSaved) {
                cloudRepo.deleteBookmark(bookmark.key)
            } else {
                cloudRepo.saveBookmark(bookmark)
            }
        }
    }

    // Prayer, City Search & Location
    fun selectCityPreset(name: String, lat: Double, lon: Double, timeZoneId: String) = viewModelScope.launch {
        lastGpsElevationMeters = 0.0
        val matchedCountry = CountryCatalog.findByLocationLabel(name)
            ?: CountryCatalog.findByCoordinates(lat, lon)
        prefsRepo.setPrayerCalcMethod(PrayerCalcMethod.fromId(matchedCountry.defaultMethodId).id)
        prefsRepo.setAsrJuristicMethod(matchedCountry.defaultAsrSchool)
        prefsRepo.setLocation(name, lat, lon, timeZoneId)
        mirrorProfileToCloud()
    }

    fun selectCalcMethod(method: PrayerCalcMethod) = viewModelScope.launch {
        prefsRepo.setPrayerCalcMethod(method.id)
        mirrorProfileToCloud()
    }

    fun searchCities(query: String) = viewModelScope.launch {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _citySearchResults.value = emptyList()
            return@launch
        }
        _isSearchingCity.value = true
        _citySearchResults.value = LocationHelper.searchCityOnline(trimmed)
        _isSearchingCity.value = false
    }

    fun refreshGpsLocation(onResult: (LocationFetchResult) -> Unit) = viewModelScope.launch {
        val result = LocationHelper.fetchCurrentOrLastLocation(app)
        if (result is LocationFetchResult.Success) {
            lastGpsElevationMeters = result.location.altitudeMeters
            val matchedCountry = CountryCatalog.findByCode(result.location.countryCode)
                ?: CountryCatalog.findByLocationLabel(result.location.name)
                ?: CountryCatalog.findByCoordinates(result.location.latitude, result.location.longitude)
            prefsRepo.setCountry(matchedCountry, updateLocationDefaults = false)
            prefsRepo.setPrayerCalcMethod(PrayerCalcMethod.fromId(matchedCountry.defaultMethodId).id)
            prefsRepo.setAsrJuristicMethod(matchedCountry.defaultAsrSchool)
            prefsRepo.setLocation(
                result.location.name,
                result.location.latitude,
                result.location.longitude,
                result.location.timeZoneId
            )
            mirrorProfileToCloud()
        }
        onResult(result)
    }

    // Tasbih (persisted in DataStore + Room tasbih_records + Firestore cloud sync)
    fun incrementTasbih(target: Int, presetId: String = "subhanallah") = viewModelScope.launch {
        val next = _tasbihCurrentCount.value + 1
        val completed = next >= target
        _tasbihCurrentCount.value = if (completed) 0 else next
        prefsRepo.recordTasbihTap(completedSession = completed)
        val preset = IslamicContentData.tasbihPresets.firstOrNull { it.id == presetId }
            ?: IslamicContentData.tasbihPresets.first()
        val updatedRecord = dataRepo.recordTasbihTapInRoom(
            presetId = preset.id,
            titleEn = preset.titleEn,
            titleBn = preset.titleBn,
            arabicText = preset.arabicText,
            targetCount = target.coerceAtLeast(1),
            completedCycle = completed
        )
        RuhZenaWidgetUpdater.updateAll(app)
        if (completed || next % 10 == 0) {
            mirrorProfileToCloud()
            if (activeCloudUid != null) {
                if (cloudRepo.upsertTasbihRecord(updatedRecord).isSuccess) {
                    dataRepo.markTasbihSynced(updatedRecord.presetId)
                }
            }
        }
    }

    fun resetTasbih() {
        _tasbihCurrentCount.value = 0
    }

    fun undoTasbih() = viewModelScope.launch {
        if (_tasbihCurrentCount.value > 0) {
            _tasbihCurrentCount.value = (_tasbihCurrentCount.value - 1).coerceAtLeast(0)
            prefsRepo.undoTasbihTap()
        }
    }

    // Unified Persistent RuhZena AI Assistant
    fun setAiPersonality(personality: AiPersonality) {
        _aiUiState.update { it.copy(personality = personality, errorMessage = null) }
        viewModelScope.launch {
            prefsRepo.setAiPersonalityMode(personality.id)
        }
    }

    fun setResearchOnline(enabled: Boolean) {
        _aiUiState.update { it.copy(researchOnlineEnabled = enabled) }
    }

    fun toggleDeepResearchMode() {
        _aiUiState.update { it.copy(deepResearchEnabled = !it.deepResearchEnabled) }
    }

    fun stopAiGeneration() {
        val job = activeAiJob ?: return
        val partial = _aiUiState.value.streamingText.trim()
        val sessionId = _activeAiSessionId.value
        val personality = _aiUiState.value.personality
        job.cancel()
        activeAiJob = null
        _aiUiState.update {
            it.copy(
                isThinking = false,
                statusHint = "",
                streamingText = ""
            )
        }
        if (partial.length >= 24) {
            viewModelScope.launch {
                val msg = AiMessageEntity(
                    sessionId = sessionId,
                    mode = personality.id,
                    role = "ASSISTANT",
                    content = partial,
                    usedOnlineResearch = true,
                    engineLabel = "RuhZena AI"
                )
                dataRepo.saveAiMessage(msg)
                upsertSessionMetadata(
                    sessionId = sessionId,
                    personalityId = personality.id,
                    latestPreview = partial
                )
                if (activeCloudUid != null) {
                    cloudRepo.saveAiMessage(msg)
                }
            }
        }
    }

    fun dismissAiError() {
        _aiUiState.update { it.copy(errorMessage = null) }
    }

    fun setAiPrefillPrompt(prompt: String?, targetPersonality: AiPersonality? = null) {
        _aiUiState.update { cur ->
            cur.copy(
                personality = targetPersonality ?: cur.personality,
                prefillPrompt = prompt?.trim()?.takeIf { it.isNotEmpty() },
                errorMessage = null
            )
        }
    }

    fun consumeAiPrefillPrompt() {
        _aiUiState.update { it.copy(prefillPrompt = null) }
    }

    fun retryLastAiPrompt() {
        val failed = _aiUiState.value.lastFailedPrompt ?: return
        askAi(prompt = failed, skipSaveUserMessage = true)
    }

    fun approveMemoryProposal(proposal: CandidateMemoryProposal) = viewModelScope.launch {
        dataRepo.saveAiMemory(
            AiMemoryEntity(
                category = proposal.category,
                content = proposal.content,
                sourcePrompt = proposal.sourcePrompt,
                isApproved = true,
                isActive = true
            )
        )
        _aiUiState.update { it.copy(pendingMemoryProposal = null) }
    }

    fun dismissMemoryProposal() {
        _aiUiState.update { it.copy(pendingMemoryProposal = null) }
    }

    fun addManualAiMemory(category: String, content: String) = viewModelScope.launch {
        val clean = content.trim()
        if (clean.isNotBlank()) {
            dataRepo.saveAiMemory(
                AiMemoryEntity(category = category.uppercase(), content = clean, isApproved = true, isActive = true)
            )
        }
    }

    fun toggleAiMemoryActive(memory: AiMemoryEntity) = viewModelScope.launch {
        dataRepo.updateAiMemory(memory.copy(isActive = !memory.isActive, updatedAt = System.currentTimeMillis()))
    }

    fun deleteAiMemory(id: Long) = viewModelScope.launch {
        dataRepo.deleteAiMemory(id)
    }

    fun completeAiTask(id: Long) = viewModelScope.launch {
        dataRepo.updateAiTaskStatus(id, "COMPLETED")
    }

    fun deleteAiTask(id: Long) = viewModelScope.launch {
        dataRepo.deleteAiTask(id)
    }

    fun saveAiProviderCredentials(
        groqKey: String?,
        openRouterKey: String?,
        cloudflareAccountId: String?,
        cloudflareApiToken: String?,
        customProxyUrl: String?
    ) {
        credentialStore.saveUserOverrides(
            groqKey = groqKey,
            openRouterKey = openRouterKey,
            cloudflareAccountId = cloudflareAccountId,
            cloudflareApiToken = cloudflareApiToken,
            customProxyBaseUrl = customProxyUrl
        )
        _providerCredentials.value = credentialStore.getSnapshot()
        viewModelScope.launch {
            agentEngine.healthTracker.resetAll()
            dataRepo.clearProviderHealth()
        }
    }

    fun clearAiProviderCredentials() {
        credentialStore.clearUserOverrides()
        _providerCredentials.value = credentialStore.getSnapshot()
        _providerPingResults.value = emptyMap()
        viewModelScope.launch {
            agentEngine.healthTracker.resetAll()
            dataRepo.clearProviderHealth()
        }
    }

    fun testAiProvider(providerId: AiProviderId) {
        if (_testingProviderId.value != null) return
        viewModelScope.launch {
            _testingProviderId.value = providerId
            try {
                val res = agentEngine.testSingleProvider(providerId)
                _providerPingResults.update { it + (providerId to res) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _providerPingResults.update {
                    it + (providerId to ProviderPingResult(
                        providerId = providerId,
                        modelId = "",
                        success = false,
                        latencyMs = 0L,
                        detail = e.message?.take(140) ?: "Connection test failed"
                    ))
                }
            } finally {
                _testingProviderId.value = null
            }
        }
    }

    fun onExitAiSession() {
        // Intentional no-op: Salam state is now strictly derived from each saved chat page's
        // assistant history so returning to an existing chat page NEVER repeats Salam, while
        // starting a New Chat page cleanly gives Salam once on the first reply.
    }

    fun startNewAiChatSession() {
        val newId = "chat_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        _activeAiSessionId.value = newId
        viewModelScope.launch { prefsRepo.setLastActiveAiSessionId(newId) }
        _aiUiState.update {
            it.copy(
                errorMessage = null,
                streamingText = "",
                statusHint = "",
                lastFailedPrompt = null,
                pendingMemoryProposal = null
            )
        }
    }

    fun selectAiChatSession(sessionId: String) {
        if (sessionId.isBlank() || sessionId == _activeAiSessionId.value) return
        _activeAiSessionId.value = sessionId
        viewModelScope.launch { prefsRepo.setLastActiveAiSessionId(sessionId) }
        _aiUiState.update {
            it.copy(
                errorMessage = null,
                streamingText = "",
                statusHint = "",
                lastFailedPrompt = null,
                pendingMemoryProposal = null
            )
        }
    }

    fun renameAiChatSession(sessionId: String, newTitle: String) = viewModelScope.launch {
        val cleanTitle = newTitle.trim().take(60)
        if (cleanTitle.isNotBlank()) {
            dataRepo.renameAiChatSession(sessionId, cleanTitle, isAiGenerated = false)
            if (activeCloudUid != null) {
                dataRepo.getAiChatSession(sessionId)?.let { cloudRepo.upsertAiChatSession(it) }
            }
        }
    }

    fun togglePinAiChatSession(sessionId: String, currentlyPinned: Boolean) = viewModelScope.launch {
        dataRepo.setAiChatSessionPinned(sessionId, !currentlyPinned)
        if (activeCloudUid != null) {
            dataRepo.getAiChatSession(sessionId)?.let { cloudRepo.upsertAiChatSession(it) }
        }
    }

    fun deleteAiChatSession(sessionId: String) = viewModelScope.launch {
        dataRepo.deleteAiChatSession(sessionId)
        if (activeCloudUid != null) {
            cloudRepo.deleteAiChatSession(sessionId)
        }
        if (_activeAiSessionId.value == sessionId) {
            val remaining = dataRepo.getAiChatSessionsSnapshot()
            if (remaining.isNotEmpty()) {
                val nextId = remaining.maxByOrNull { it.updatedAt }?.id ?: remaining.first().id
                _activeAiSessionId.value = nextId
                prefsRepo.setLastActiveAiSessionId(nextId)
            } else {
                startNewAiChatSession()
            }
        }
    }

    fun regenerateLastAiReply() {
        if (_aiUiState.value.isThinking) return
        val sid = _activeAiSessionId.value
        viewModelScope.launch {
            val msgs = dataRepo.getAiMessagesForSessionSnapshot(sid)
            val lastUser = msgs.lastOrNull { it.role == "USER" } ?: return@launch
            val lastMsg = msgs.lastOrNull()
            if (lastMsg != null && lastMsg.role == "ASSISTANT") {
                dataRepo.deleteAiMessageById(lastMsg.id)
            }
            askAi(prompt = lastUser.content, skipSaveUserMessage = true)
        }
    }

    fun editAndResendUserMessage(messageId: Long, editedPrompt: String) {
        val clean = editedPrompt.trim()
        if (clean.isEmpty() || _aiUiState.value.isThinking) return
        val sid = _activeAiSessionId.value
        viewModelScope.launch {
            dataRepo.deleteAiSessionMessagesFrom(sid, messageId)
            askAi(prompt = clean, skipSaveUserMessage = false)
        }
    }

    fun clearCurrentAiSession() = viewModelScope.launch {
        val sid = _activeAiSessionId.value
        dataRepo.deleteAiChatSession(sid)
        if (activeCloudUid != null) {
            cloudRepo.deleteAiChatSession(sid)
        }
        _aiUiState.update {
            it.copy(
                errorMessage = null,
                streamingText = "",
                statusHint = "",
                lastFailedPrompt = null,
                pendingMemoryProposal = null
            )
        }
    }

    private fun buildSmartFallbackTitle(prompt: String): String {
        val cleaned = prompt
            .replace(Regex("^(assalamu\\s*alaikum|salam|salaam|hi|hello|hey|please|can you|could you|tell me|what is|is it|how to|how do i)\\b[\\s,!.?]*", RegexOption.IGNORE_CASE), "")
            .replace(Regex("[?؟!.\"'`]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val words = cleaned.split(" ").filter { it.isNotBlank() }.take(6)
        return words.joinToString(" ")
            .replaceFirstChar { it.uppercase() }
            .take(46)
            .ifBlank { prompt.trim().take(42).ifBlank { "New Chat" } }
    }

    private suspend fun upsertSessionMetadata(
        sessionId: String,
        personalityId: String,
        latestPreview: String,
        firstUserPromptIfNew: String? = null,
        aiSuggestedTitle: String? = null
    ) {
        val existing = dataRepo.getAiChatSession(sessionId)
        val count = dataRepo.getAiMessagesForSessionSnapshot(sessionId).size
        val now = System.currentTimeMillis()
        val cleanPreview = latestPreview
            .replace(Regex("[*_`~#>]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(96)
        val defaultTitle = buildSmartFallbackTitle(firstUserPromptIfNew ?: latestPreview)

        val cleanAiTitle = aiSuggestedTitle?.trim()?.take(60)?.takeIf { it.length >= 3 }
        val shouldApplyAiTitle = cleanAiTitle != null &&
            (existing == null || existing.isTitleAiGenerated || existing.title == "New Chat" || existing.messageCount <= 2)

        val updated = if (existing != null) {
            existing.copy(
                title = if (shouldApplyAiTitle) cleanAiTitle!! else existing.title,
                isTitleAiGenerated = if (shouldApplyAiTitle) true else existing.isTitleAiGenerated,
                previewText = cleanPreview.ifBlank { existing.previewText },
                personalityId = personalityId,
                messageCount = count,
                updatedAt = now
            )
        } else {
            AiChatSessionEntity(
                id = sessionId,
                title = cleanAiTitle ?: defaultTitle,
                previewText = cleanPreview,
                personalityId = personalityId,
                messageCount = count,
                isPinned = false,
                isTitleAiGenerated = true,
                createdAt = now,
                updatedAt = now
            )
        }
        dataRepo.upsertAiChatSession(updated)
        if (activeCloudUid != null) {
            cloudRepo.upsertAiChatSession(updated)
        }
    }

    fun askAi(
        prompt: String,
        skipSaveUserMessage: Boolean = false,
        attachments: List<com.example.ruhzena.ai.agent.AiAttachmentPayload> = emptyList()
    ) {
        val rawClean = prompt.trim()
        val isBn = preferences.value.language == AppLanguage.BANGLA
        val clean = rawClean.ifBlank {
            if (attachments.isNotEmpty()) {
                if (isBn) "সংযুক্ত ছবি/ফাইলটি দেখে আমাকে সাহায্য করুন।"
                else "Please inspect the attached image/file and help me with it."
            } else {
                ""
            }
        }
        if (clean.isEmpty() || _aiUiState.value.isThinking) return
        val displayUserMessage = if (attachments.isNotEmpty()) {
            val badgeLine = attachments.joinToString(" • ") { att ->
                val icon = if (att.isImage) "🖼️" else "📎"
                "$icon ${att.displayName}"
            }
            "$badgeLine\n$clean"
        } else {
            clean
        }
        val personality = _aiUiState.value.personality
        val deepResearch = _aiUiState.value.deepResearchEnabled
        val currentlyOnline = isOnline.value
        val sessionId = _activeAiSessionId.value

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            prefsRepo.setLastActiveAiSessionId(sessionId)
            _aiUiState.update {
                it.copy(
                    isThinking = true,
                    statusHint = "",
                    streamingText = "",
                    errorMessage = null,
                    lastFailedPrompt = null
                )
            }

            // Strictly determine if Salam was already given in THIS chat page
            val priorSessionMessages = dataRepo.getAiMessagesForSessionSnapshot(sessionId)
            val alreadyGreeted = priorSessionMessages.any { it.role == "ASSISTANT" }

            if (!skipSaveUserMessage) {
                val userMsg = AiMessageEntity(
                    sessionId = sessionId,
                    mode = personality.id,
                    role = "USER",
                    content = displayUserMessage
                )
                dataRepo.saveAiMessage(userMsg)
                if (activeCloudUid != null) {
                    cloudRepo.saveAiMessage(userMsg)
                }
                upsertSessionMetadata(
                    sessionId = sessionId,
                    personalityId = personality.id,
                    latestPreview = displayUserMessage,
                    firstUserPromptIfNew = displayUserMessage
                )
            }

            if (currentlyOnline) {
                try {
                    val doneHabitIds = habitChecksToday.value.map { it.habitId }.toSet()
                    val habitsDone = habits.value.count { doneHabitIds.contains(it.id) }
                    val telemetry = WellnessTelemetryContext(
                        waterTodayMl = waterMlToday.value,
                        mealsToday = mealsToday.value,
                        workoutsThisWeek = recentWorkouts.value.size,
                        habitsDoneCount = habitsDone,
                        totalHabitsCount = habits.value.size
                    )

                    agentEngine.streamAgentResponse(
                        userPrompt = clean,
                        personality = personality,
                        language = preferences.value.language,
                        prefs = preferences.value,
                        telemetry = telemetry,
                        includeTelemetry = false,
                        alreadyGreetedInSession = alreadyGreeted,
                        sessionId = sessionId,
                        deepResearchMode = true,
                        attachments = attachments
                    ).collect { event ->
                        when (event) {
                            is AgentStreamEvent.Status -> {
                                _aiUiState.update { it.copy(statusHint = event.friendlyMessage) }
                            }
                            is AgentStreamEvent.TextProgress -> {
                                _aiUiState.update { it.copy(streamingText = event.accumulatedText) }
                            }
                            is AgentStreamEvent.Completed -> {
                                val evidence = AiEvidenceResponse(
                                    topic = event.topic,
                                    quranicEvidence = "",
                                    hadithEvidence = "",
                                    scholarlyExplanations = event.explanation,
                                    scholarlyDifferences = "",
                                    aiSynthesis = event.mainReply,
                                    sourceLinks = event.citedSources,
                                    retrievalModeLabel = "RuhZena AI",
                                    actionTags = event.actionTags,
                                    videoLinks = event.videoLinks
                                )
                                val assistantMsg = AiMessageEntity(
                                    sessionId = sessionId,
                                    mode = personality.id,
                                    role = "ASSISTANT",
                                    content = event.mainReply,
                                    evidenceJson = json.encodeToString(evidence),
                                    usedOnlineResearch = true,
                                    engineLabel = "RuhZena AI"
                                )
                                dataRepo.saveAiMessage(assistantMsg)
                                if (activeCloudUid != null) {
                                    cloudRepo.saveAiMessage(assistantMsg)
                                }
                                upsertSessionMetadata(
                                    sessionId = sessionId,
                                    personalityId = personality.id,
                                    latestPreview = event.mainReply,
                                    aiSuggestedTitle = event.suggestedTitle ?: buildSmartFallbackTitle(clean)
                                )
                                _aiUiState.update {
                                    it.copy(
                                        isThinking = false,
                                        statusHint = "",
                                        streamingText = "",
                                        lastFailedPrompt = null,
                                        pendingMemoryProposal = event.memoryProposal ?: it.pendingMemoryProposal
                                    )
                                }
                                if (preferences.value.aiAutoReadReplies && event.mainReply.isNotBlank()) {
                                    speechPlayer.toggleSpeakAiReply(
                                        itemId = "ai_autoread_${System.currentTimeMillis()}",
                                        markdownText = event.mainReply,
                                        isBangla = preferences.value.language == AppLanguage.BANGLA,
                                        preferredLanguageCode = preferences.value.aiResponseLanguage
                                    )
                                }
                            }
                            is AgentStreamEvent.Failed -> {
                                _aiUiState.update {
                                    it.copy(
                                        isThinking = false,
                                        statusHint = "",
                                        streamingText = "",
                                        errorMessage = event.friendlyMessage,
                                        lastFailedPrompt = event.preservedUserPrompt
                                    )
                                }
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(VM_TAG, "RuhZena AI unexpected failure", e)
                    _aiUiState.update {
                        it.copy(
                            isThinking = false,
                            statusHint = "",
                            streamingText = "",
                            errorMessage = "RuhZena AI hit a temporary connection issue. Your message is saved — tap Retry.",
                            lastFailedPrompt = clean
                        )
                    }
                }
            } else {
                // Offline / local grounded fallback (strictly verified corpus, never fabricates citations)
                try {
                    val recentHistory = priorSessionMessages.takeLast(8).map { (it.role == "USER") to it.content }
                    val qLower = clean.lowercase()
                    val isWellnessQuery = listOf("workout", "water", "hydrat", "meal", "calorie", "protein", "sleep", "weight", "fat", "muscle", "ব্যায়াম", "পানি", "খাবার")
                        .any { qLower.contains(it) }
                    if (!isWellnessQuery) {
                        val res = aiCoordinator.answerIslamicQuestion(
                            query = clean,
                            language = preferences.value.language,
                            researchOnlineEnabled = false,
                            isOnline = false,
                            history = recentHistory,
                            alreadyGreetedInSession = alreadyGreeted
                        )
                        val evidenceStr = json.encodeToString(res)
                        dataRepo.saveAiMessage(
                            AiMessageEntity(
                                sessionId = sessionId,
                                mode = personality.id,
                                role = "ASSISTANT",
                                content = res.aiSynthesis,
                                evidenceJson = evidenceStr,
                                usedOnlineResearch = false,
                                engineLabel = "RuhZena AI • Offline Corpus"
                            )
                        )
                        upsertSessionMetadata(
                            sessionId = sessionId,
                            personalityId = personality.id,
                            latestPreview = res.aiSynthesis
                        )
                    } else {
                        val recentSleep = sleepLogs.value
                        val avgSleep = if (recentSleep.isEmpty()) 420 else recentSleep.map { it.durationMinutes }.average().toInt()
                        val doneHabitIds = habitChecksToday.value.map { it.habitId }.toSet()
                        val habitsDone = habits.value.count { doneHabitIds.contains(it.id) }
                        val reply = aiCoordinator.answerWellnessQuestion(
                            query = clean,
                            prefs = preferences.value,
                            waterTodayMl = waterMlToday.value,
                            avgSleepMinutes = avgSleep,
                            workoutsThisWeek = recentWorkouts.value.size,
                            mealsToday = mealsToday.value,
                            habitsDoneCount = habitsDone,
                            totalHabitsCount = habits.value.size,
                            researchOnlineEnabled = false,
                            isOnline = false,
                            history = recentHistory
                        )
                        dataRepo.saveAiMessage(
                            AiMessageEntity(
                                sessionId = sessionId,
                                mode = personality.id,
                                role = "ASSISTANT",
                                content = reply,
                                engineLabel = "RuhZena AI • Offline Engine"
                            )
                        )
                        upsertSessionMetadata(
                            sessionId = sessionId,
                            personalityId = personality.id,
                            latestPreview = reply
                        )
                    }
                    _aiUiState.update { it.copy(isThinking = false, statusHint = "", streamingText = "", lastFailedPrompt = null) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(VM_TAG, "Offline AI evaluation failed", e)
                    _aiUiState.update {
                        it.copy(
                            isThinking = false,
                            statusHint = "",
                            streamingText = "",
                            errorMessage = "Offline assistant could not process this message. Tap Retry.",
                            lastFailedPrompt = clean
                        )
                    }
                }
            }
        }
    }

    fun clearAllAiChatHistory() = viewModelScope.launch {
        dataRepo.clearAllAiHistory()
        startNewAiChatSession()
    }

    // Wellness
    fun addWater(amountMl: Int) = viewModelScope.launch {
        val safeLimit = com.example.ruhzena.ui.screens.computeHydrationDailySafeLimitMl(preferences.value.hydrationGoalMl)
        val current = waterMlToday.value
        if (amountMl <= 0 || current >= safeLimit || current + amountMl > safeLimit) {
            return@launch
        }
        val saved = dataRepo.addWaterAndReturn(amountMl)
        RuhZenaWidgetUpdater.updateAll(app)
        if (activeCloudUid != null) {
            if (cloudRepo.saveWaterLog(saved).isFailure) {
                RuhZenaSyncScheduler.enqueueImmediateSync(app)
            }
        }
    }
    fun deleteWaterLog(id: Long) = viewModelScope.launch {
        dataRepo.deleteWaterLog(id)
        RuhZenaWidgetUpdater.updateAll(app)
    }
    fun setHydrationGoal(goalMl: Int) = viewModelScope.launch {
        prefsRepo.setHydrationGoal(goalMl)
        RuhZenaWidgetUpdater.updateAll(app)
        mirrorProfileToCloud()
    }

    fun addMeal(name: String, mealType: String, calories: Int, protein: Int, carbs: Int, fat: Int, verified: Boolean, source: String) =
        viewModelScope.launch {
            dataRepo.addMeal(
                MealLogEntity(
                    name = name,
                    mealType = mealType,
                    calories = calories,
                    proteinGrams = protein,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    isVerifiedReference = verified,
                    sourceAttribution = source,
                    dateKey = dataRepo.todayDateKey()
                )
            )
        }
    fun deleteMeal(id: Long) = viewModelScope.launch { dataRepo.deleteMeal(id) }

    private var lastAttemptedMealBitmap: Bitmap? = null

    fun analyzeMealPhoto(bitmap: Bitmap, mealType: String) {
        val safeBitmap = com.example.ruhzena.ai.FirebaseGeminiService.ensureSoftwareBitmap(bitmap)
        lastAttemptedMealBitmap = safeBitmap
        if (!isOnline.value) {
            val isBn = preferences.value.language == AppLanguage.BANGLA
            _mealScanState.value = MealScanUiState.Error(
                if (isBn) "খাবারের ছবি বিশ্লেষণ করতে ইন্টারনেট সংযোগ প্রয়োজন।"
                else "Internet connection is required to analyze meal photos with RuhZena AI."
            )
            return
        }
        viewModelScope.launch {
            _mealScanState.value = MealScanUiState.Analyzing
            try {
                val (analysis, _) = withContext(Dispatchers.IO) {
                    agentEngine.analyzeMealPhotoWithFailover(safeBitmap, preferences.value, mealType)
                }
                _previousMealScan.value = analysis to safeBitmap
                _mealScanState.value = MealScanUiState.Success(analysis, safeBitmap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Meal photo analysis failed across providers", e)
                val isBn = preferences.value.language == AppLanguage.BANGLA
                _mealScanState.value = MealScanUiState.Error(
                    if (isBn) "এই মুহূর্তে ছবির বিশ্লেষণ সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                    else "Could not analyze this meal photo right now. Please tap Retry or try a clearer photo."
                )
            }
        }
    }

    fun restorePreviousMealScan() {
        val prev = _previousMealScan.value ?: return
        _mealScanState.value = MealScanUiState.Success(prev.first, prev.second)
    }

    fun reanalyzeLastMealPhoto(mealType: String) {
        val bmp = lastAttemptedMealBitmap ?: _previousMealScan.value?.second ?: return
        analyzeMealPhoto(bmp, mealType)
    }

    fun clearMealScan() {
        _mealScanState.value = MealScanUiState.Idle
    }

    fun addSleepLog(durationMin: Int, bedtime: String, wake: String, quality: Int, note: String) =
        viewModelScope.launch {
            dataRepo.addSleepLog(
                SleepLogEntity(
                    durationMinutes = durationMin,
                    bedtimeLabel = bedtime,
                    wakeTimeLabel = wake,
                    qualityRating = quality,
                    note = note,
                    dateKey = dataRepo.todayDateKey()
                )
            )
        }
    fun deleteSleepLog(id: Long) = viewModelScope.launch { dataRepo.deleteSleepLog(id) }

    fun logWorkout(title: String, exercises: Int, durationMin: Int, calories: Int) =
        viewModelScope.launch {
            val saved = dataRepo.logWorkoutAndReturn(title, exercises, durationMin, calories)
            if (activeCloudUid != null) {
                if (cloudRepo.saveWorkoutLog(saved).isFailure) {
                    RuhZenaSyncScheduler.enqueueImmediateSync(app)
                }
            }
        }

    fun updateFitnessProfile(
        name: String? = null,
        ageYears: Int? = null,
        weightKg: Int? = null,
        heightCm: Int? = null,
        characterGender: String? = null,
        level: String,
        goal: String,
        equipment: String,
        limitation: String
    ) = viewModelScope.launch {
        prefsRepo.updateFitnessProfile(
            name = name,
            ageYears = ageYears,
            weightKg = weightKg,
            heightCm = heightCm,
            characterGender = characterGender,
            level = level,
            goal = goal,
            equipment = equipment,
            limitation = limitation
        )
        mirrorProfileToCloud()
    }

    // Habits & Journal
    fun addHabit(title: String, category: String, reminder: Boolean, time: String) =
        viewModelScope.launch {
            val saved = dataRepo.addHabitAndReturn(title, category, reminder, time)
            if (activeCloudUid != null) {
                if (cloudRepo.upsertHabit(saved).isFailure) {
                    RuhZenaSyncScheduler.enqueueImmediateSync(app)
                }
            }
        }

    fun toggleHabit(habit: HabitEntity, completedToday: Boolean) =
        viewModelScope.launch {
            dataRepo.toggleHabitToday(habit, completedToday)
            if (activeCloudUid != null) {
                val today = dataRepo.todayDateKey()
                val updated = if (completedToday) {
                    habit.copy(currentStreak = (habit.currentStreak - 1).coerceAtLeast(0))
                } else {
                    val nextStreak = if (habit.lastCompletedDate == today) habit.currentStreak else habit.currentStreak + 1
                    habit.copy(
                        currentStreak = nextStreak,
                        bestStreak = maxOf(habit.bestStreak, nextStreak),
                        lastCompletedDate = today
                    )
                }
                if (cloudRepo.upsertHabit(updated).isFailure) {
                    RuhZenaSyncScheduler.enqueueImmediateSync(app)
                }
            }
        }

    fun saveHabitRecovery(habit: HabitEntity, note: String) =
        viewModelScope.launch {
            dataRepo.saveHabitRecovery(habit, note)
            if (activeCloudUid != null) {
                if (cloudRepo.upsertHabit(habit.copy(recoveryNote = note)).isFailure) {
                    RuhZenaSyncScheduler.enqueueImmediateSync(app)
                }
            }
        }

    fun deleteHabit(id: Long) = viewModelScope.launch {
        val target = withContext(Dispatchers.IO) { dataRepo.getAllHabitsSnapshot().firstOrNull { it.id == id } }
        dataRepo.deleteHabit(id)
        if (activeCloudUid != null && target != null) {
            cloudRepo.deleteHabitByTitle(target.title)
        }
    }

    fun addJournalEntry(title: String, content: String, mood: String, achievement: String) =
        viewModelScope.launch {
            val saved = dataRepo.addJournalEntryAndReturn(title, content, mood, achievement)
            if (activeCloudUid != null) {
                if (cloudRepo.saveJournalEntry(saved).isFailure) {
                    RuhZenaSyncScheduler.enqueueImmediateSync(app)
                }
            }
        }

    fun deleteJournalEntry(id: Long) = viewModelScope.launch {
        val target = withContext(Dispatchers.IO) { dataRepo.getAllJournalEntriesSnapshot().firstOrNull { it.id == id } }
        dataRepo.deleteJournalEntry(id)
        if (activeCloudUid != null && target != null) {
            cloudRepo.deleteJournalEntry(target)
        }
    }

    suspend fun exportJournalJson(): String = dataRepo.exportJournalAsJson()

    // Backup & Restore (SAF zero-permission JSON)
    fun clearBackupStatus() {
        _backupStatusMessage.value = null
    }

    fun exportBackupToUri(uri: Uri) = viewModelScope.launch {
        val isBn = preferences.value.language == AppLanguage.BANGLA
        val ok = withContext(Dispatchers.IO) {
            runCatching {
                val payload = dataRepo.exportFullBackupJson(preferences.value)
                app.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                } ?: error("Cannot open output stream")
            }.isSuccess
        }
        _backupStatusMessage.value = if (ok) {
            if (isBn) "ব্যাকআপ JSON ফাইল সফলভাবে সংরক্ষিত হয়েছে।" else "Full backup JSON exported successfully."
        } else {
            if (isBn) "ব্যাকআপ সংরক্ষণ করা যায়নি। পুনরায় চেষ্টা করুন।" else "Unable to save backup file."
        }
    }

    fun importBackupFromUri(uri: Uri) = viewModelScope.launch {
        val isBn = preferences.value.language == AppLanguage.BANGLA
        val raw = withContext(Dispatchers.IO) {
            runCatching {
                app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
        }
        if (raw.isNullOrBlank()) {
            _backupStatusMessage.value = if (isBn) "ফাইল পড়া যায়নি।" else "Could not read selected backup file."
            return@launch
        }
        val res = dataRepo.importFullBackupJson(raw, prefsRepo)
        res.fold(
            onSuccess = { summary ->
                _backupStatusMessage.value = if (isBn) {
                    "পুনরুদ্ধার সম্পন্ন: ${summary.aiChatsRestored} AI চ্যাট, ${summary.habitsRestored} অভ্যাস, ${summary.journalRestored} জার্নাল, ${summary.tasbihRestored} তাসবিহ ও ${summary.wellnessLogsRestored} স্বাস্থ্য লগ।"
                } else {
                    "Restored ${summary.aiChatsRestored} AI chats, ${summary.habitsRestored} habits, ${summary.journalRestored} journal entries, ${summary.tasbihRestored} tasbih records & ${summary.wellnessLogsRestored} wellness logs."
                }
            },
            onFailure = {
                _backupStatusMessage.value = if (isBn) {
                    "অবৈধ ব্যাকআপ ফাইল। সঠিক RuhZena JSON নির্বাচন করুন।"
                } else {
                    "Invalid backup JSON format. Select a RuhZena backup file."
                }
            }
        )
    }

    // Reminders & Settings
    fun updateReminderSettings(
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
    ) = viewModelScope.launch {
        prefsRepo.updateReminderSettings(
            prayer = prayer,
            water = water,
            adhkar = adhkar,
            workout = workout,
            bedtime = bedtime,
            lesson = lesson,
            hourlyMotivation = hourlyMotivation,
            quietEnabled = quietEnabled,
            quietStart = quietStart,
            quietEnd = quietEnd
        )
    }

    fun sendPreviewNotification(type: String): Boolean {
        if (!RuhZenaNotificationHelper.hasNotificationPermission(app)) return false
        RuhZenaReminderWorker.dispatchNotification(
            context = app,
            type = type,
            prefs = preferences.value,
            waterTodayMl = waterMlToday.value,
            forcePreview = true
        )
        return true
    }

    fun muteNotificationsForHours(hours: Int) = viewModelScope.launch {
        val clamped = hours.coerceIn(1, 24)
        val untilMs = System.currentTimeMillis() + clamped * 3_600_000L
        prefsRepo.setMutedUntil(untilMs)
        RuhZenaNotificationHelper.stopActiveAlertSound()
    }

    fun unmuteNotifications() = viewModelScope.launch {
        prefsRepo.setMutedUntil(0L)
    }

    fun snoozeReminder(type: String, minutes: Long = 5L) {
        RuhZenaNotificationHelper.stopActiveAlertSound()
        ReminderScheduler.scheduleSnooze(app, type, minutes)
    }

    // Selective Clear & Factory Reset (Safety & Privacy)
    fun clearJournalData() = viewModelScope.launch {
        dataRepo.clearJournalEntries()
        _backupStatusMessage.value = "Journal entries cleared."
    }

    fun clearHabitsData() = viewModelScope.launch {
        dataRepo.clearHabitsAndChecks()
        _backupStatusMessage.value = "Habits and streaks cleared."
    }

    fun clearWellnessData() = viewModelScope.launch {
        dataRepo.clearWellnessLogs()
        _backupStatusMessage.value = "Hydration, meal & workout logs cleared."
    }

    fun resetAllAppData() = viewModelScope.launch {
        dataRepo.clearAllUserData()
        prefsRepo.clearAllPreferences()
        _backupStatusMessage.value = null
    }

    fun formatTimestamp(ts: Long): String =
        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date(ts))

    override fun onCleared() {
        audioController.release()
        super.onCleared()
    }
}
