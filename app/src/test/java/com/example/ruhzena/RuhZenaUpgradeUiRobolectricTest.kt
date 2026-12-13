package com.example.ruhzena

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.ruhzena.data.local.AiChatSessionEntity
import com.example.ruhzena.data.local.UserPreferencesRepository
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.ui.ActiveExamRequest
import com.example.ruhzena.education.ui.EducationQuizExamScreen
import com.example.ruhzena.media.kokoro.KokoroInstallState
import com.example.ruhzena.media.kokoro.KokoroVoiceCatalog
import com.example.ruhzena.ui.AiChatUiState
import com.example.ruhzena.ui.components.KokoroVoiceSettingsCard
import com.example.ruhzena.ui.screens.AiAssistantScreen
import com.example.ui.theme.RuhZenaTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RuhZenaUpgradeUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun matchingQuiz_displaysClearInstructions_pairsItemsVisually_checksAndResetsCleanly() {
        val matchingQuestion = EduQuestion(
            id = "q_match_ui",
            type = EduQuestionType.MATCHING,
            prompt = "Match each pillar term with its clear English meaning.",
            matchingPairs = listOf(
                "Tawhid" to "Oneness of Allah",
                "Sabr" to "Patient Perseverance"
            ),
            explanation = "Tawhid means Oneness of Allah and Sabr means patient perseverance.",
            topicTag = "foundations"
        )
        val request = ActiveExamRequest(
            examId = "test_matching_ui",
            examTitle = "Foundations Check",
            examType = "LESSON_QUIZ",
            questions = listOf(matchingQuestion)
        )

        composeTestRule.setContent {
            RuhZenaTheme {
                EducationQuizExamScreen(
                    request = request,
                    passingThreshold = 80,
                    onExamCompleted = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Beginner-friendly How to Match guide is immediately visible
        composeTestRule.onNodeWithTag("edu_matching_instructions_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("How to Match").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 / 2 paired").assertIsDisplayed()

        // 2. Tap prompt [A] (Tawhid) and tap matching answer ("Oneness of Allah")
        composeTestRule.onNodeWithTag("edu_match_left_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Oneness of Allah").performClick()
        composeTestRule.waitForIdle()

        // 3. Pair counter updates and Check Matches feedback works
        composeTestRule.onNodeWithText("1 / 2 paired").assertIsDisplayed()
        composeTestRule.onNodeWithTag("edu_matching_check_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Correct", substring = true).assertIsDisplayed()

        // 4. Reset All clears pairs cleanly
        composeTestRule.onNodeWithTag("edu_matching_reset_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("0 / 2 paired").assertIsDisplayed()
    }

    @Test
    fun aiChatHeader_displaysFullReadableTitle_andOpensUntruncatedOptionsSheet() {
        val longTitle = "Complete Guide to Five Daily Prayers, Sunnah Rakats and Wudu Rules"
        val session = AiChatSessionEntity(
            id = "session_long_title",
            title = longTitle,
            isPinned = true
        )

        composeTestRule.setContent {
            RuhZenaTheme {
                AiAssistantScreen(
                    uiState = AiChatUiState(),
                    messages = emptyList(),
                    memories = emptyList(),
                    tasks = emptyList(),
                    activeTask = null,
                    isOnline = true,
                    onSelectPersonality = {},
                    onToggleResearchOnline = {},
                    onSendPrompt = {},
                    onClearHistory = {},
                    onApproveMemory = {},
                    onDismissMemoryProposal = {},
                    onAddManualMemory = { _, _ -> },
                    onToggleMemoryActive = {},
                    onDeleteMemory = {},
                    onCompleteTask = {},
                    onDeleteTask = {},
                    onDismissError = {},
                    onRetryLastPrompt = {},
                    onConsumePrefill = {},
                    chatSessions = listOf(session),
                    activeSessionId = session.id
                )
            }
        }
        composeTestRule.waitForIdle()

        // Header shows the title clearly in the centered title area
        composeTestRule.onNodeWithTag("ai_chat_title_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_chat_title_header").performClick()
        composeTestRule.waitForIdle()

        // Tapping header opens bottom sheet with complete untruncated title
        composeTestRule.onNodeWithTag("ai_chat_title_options_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_chat_full_title_text").assertTextContains(longTitle)
    }

    @Test
    fun kokoroSettingsDropdown_listsFemaleAndMaleVoices_andTriggersSelectionCallback() {
        var pickedVoiceId: String? = null

        composeTestRule.setContent {
            RuhZenaTheme {
                KokoroVoiceSettingsCard(
                    selectedVoiceId = KokoroVoiceCatalog.AUTO_VOICE_ID,
                    characterGender = "FEMALE",
                    legacySpeechVoiceStyle = "NATURAL_MALE",
                    installState = KokoroInstallState.Installed(
                        totalSizeBytes = 86L * 1024L * 1024L,
                        modelVariant = "q8f16",
                        installedVoiceIds = setOf("af_heart", "am_michael", "am_adam")
                    ),
                    installedVoices = setOf("af_heart", "am_michael", "am_adam"),
                    downloadingVoiceId = null,
                    speakingItemId = null,
                    isBangla = false,
                    onSelectVoice = { pickedVoiceId = it },
                    onPreviewVoice = {},
                    onDownloadModel = {},
                    onCancelDownload = {},
                    onUninstallModel = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Auto mode displays profile-gender matched Female voice (Heart)
        composeTestRule.onNodeWithTag("settings_kokoro_voice_dropdown").assertIsDisplayed()
        composeTestRule.onNodeWithText("Auto (Profile Gender → Heart)", substring = true).assertIsDisplayed()

        // Open voice selection dropdown and select a built-in Male voice (am_adam)
        composeTestRule.onNodeWithTag("settings_kokoro_voice_dropdown").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("kokoro_voice_opt_af_heart").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kokoro_voice_opt_am_adam").performClick()
        composeTestRule.waitForIdle()

        assertEquals("am_adam", pickedVoiceId)
    }

    @Test
    fun splashBrandDrawable_loadsCleanly_andUserPreferencesPersistsKokoroVoiceSelection() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val splashDrawable = ContextCompat.getDrawable(context, R.drawable.ruhzena_brand_splash)
        assertNotNull("Complete brand splash drawable must load cleanly", splashDrawable)

        val repo = UserPreferencesRepository(context)
        repo.setKokoroVoiceId("bf_emma")
        val updated = repo.preferencesFlow.first()
        assertEquals("bf_emma", updated.kokoroVoiceId)

        // Reset back to AUTO and confirm persistence
        repo.setKokoroVoiceId(KokoroVoiceCatalog.AUTO_VOICE_ID)
        val restoredAuto = repo.preferencesFlow.first()
        assertEquals(KokoroVoiceCatalog.AUTO_VOICE_ID, restoredAuto.kokoroVoiceId)
    }
}
