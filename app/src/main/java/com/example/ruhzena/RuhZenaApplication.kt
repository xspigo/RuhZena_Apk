package com.example.ruhzena

import android.app.Application
import com.example.ruhzena.ai.RuhZenaAiCoordinator
import com.example.ruhzena.ai.agent.AiProviderId
import com.example.ruhzena.ai.agent.FirebaseAiLogicProviderAdapter
import com.example.ruhzena.ai.agent.OpenAiCompatibleProviderAdapter
import com.example.ruhzena.ai.agent.RoomAiAgentMemoryStore
import com.example.ruhzena.ai.agent.RuhZenaAgentEngine
import com.example.ruhzena.ai.agent.SecureAiCredentialStore
import com.example.ruhzena.core.network.ConnectivityMonitor
import com.example.ruhzena.data.cloud.RuhZenaCloudRepository
import com.example.ruhzena.data.islamic.IslamicContentData
import com.example.ruhzena.data.islamic.QuranRepository
import com.example.ruhzena.data.local.RuhZenaDataRepository
import com.example.ruhzena.data.local.RuhZenaDatabase
import com.example.ruhzena.data.local.SyncStateEntity
import com.example.ruhzena.data.local.UserPreferencesRepository
import com.example.ruhzena.data.sync.RuhZenaSyncScheduler
import com.example.ruhzena.media.QuranAudioController
import com.example.ruhzena.media.RuhZenaSoundEngine
import com.example.ruhzena.media.RuhZenaSpeechPlayer
import com.example.ruhzena.notifications.RuhZenaNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RuhZenaApplication : Application() {
    private val appInitScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { RuhZenaDatabase.getInstance(this) }
    val preferencesRepository by lazy { UserPreferencesRepository(this) }
    val dataRepository by lazy { RuhZenaDataRepository(database) }
    val cloudRepository by lazy { RuhZenaCloudRepository(this) }
    val quranRepository by lazy {
        QuranRepository(
            cachedSurahDao = database.cachedSurahDao(),
            appContext = this,
            aiAyahExplainer = { ayah, lang -> agentEngine.explainAyahWithFailover(ayah, lang) }
        )
    }
    val connectivityMonitor by lazy { ConnectivityMonitor(this) }
    val aiCoordinator by lazy { RuhZenaAiCoordinator() }
    val speechPlayer by lazy { RuhZenaSpeechPlayer(this) }
    val soundEngine by lazy { RuhZenaSoundEngine(this) }
    val audioController by lazy {
        QuranAudioController(
            context = this,
            speechPlayer = speechPlayer,
            surahAyahsProvider = { surahNum -> quranRepository.getSurahAyahsOffline(surahNum) },
            isOnlineProvider = { connectivityMonitor.isOnline.value },
            quranRefLookup = { arabicText -> quranRepository.findMatchingQuranRef(arabicText) }
        )
    }

    val aiCredentialStore by lazy { SecureAiCredentialStore(this) }
    private val aiHttpClient by lazy { OpenAiCompatibleProviderAdapter.defaultHttpClient() }

    val agentEngine by lazy {
        val memoryStore = RoomAiAgentMemoryStore(dataRepository)
        val adapters = listOf(
            OpenAiCompatibleProviderAdapter(AiProviderId.GROQ, aiCredentialStore, aiHttpClient),
            OpenAiCompatibleProviderAdapter(AiProviderId.OPENROUTER, aiCredentialStore, aiHttpClient),
            OpenAiCompatibleProviderAdapter(AiProviderId.CLOUDFLARE, aiCredentialStore, aiHttpClient),
            FirebaseAiLogicProviderAdapter()
        )
        RuhZenaAgentEngine(
            adapters = adapters,
            memoryStore = memoryStore,
            discoveryHttpClient = aiHttpClient
        )
    }

    override fun onCreate() {
        super.onCreate()
        RuhZenaNotificationHelper.createChannels(this)
        RuhZenaSyncScheduler.schedulePeriodicSync(this)
        // Defer background warm-up past first frames & sign-in restore so cold start feels instantaneous.
        appInitScope.launch {
            kotlinx.coroutines.delay(2_200L)
            runCatching {
                aiCredentialStore.getSnapshot()
                agentEngine.healthTracker.ensureLoaded()
            }
            runCatching {
                val duaCount = dataRepository.seedOfflineDuasIfNeeded(IslamicContentData.duaList)
                val tasbihCount = dataRepository.seedTasbihPresetsIfNeeded(IslamicContentData.tasbihPresets)
                val surahCount = quranRepository.syncAllBundledSurahsToRoomIfNeeded()
                val prev = dataRepository.getGlobalSyncState()
                dataRepository.saveGlobalSyncState(
                    SyncStateEntity(
                        key = "GLOBAL_OFFLINE_SYNC",
                        lastStableSyncEpochMs = prev?.lastStableSyncEpochMs ?: 0L,
                        quranSurahsSyncedCount = surahCount,
                        duaRecordsCount = duaCount,
                        tasbihRecordsCount = tasbihCount,
                        aiSessionsSyncedCount = dataRepository.getAiChatSessionsSnapshot().size,
                        lastStatusNote = prev?.lastStatusNote?.ifBlank { "OFFLINE_READY" } ?: "OFFLINE_READY"
                    )
                )
            }
        }
    }
}
