package com.example.ruhzena.ui.screens

import androidx.compose.runtime.Composable
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.education.ui.EducationPlatformActions
import com.example.ruhzena.education.ui.EducationPlatformDataState
import com.example.ruhzena.education.ui.EducationPlatformScreen

enum class LearningHubTab {
    GUIDED_PATH, HOW_TO_PRAY, ARABIC_STUDIO, STORIES, ENCYCLOPEDIA, HAJJ_UMRAH
}

/**
 * Entry point for RuhZena's redesigned Islamic Education Platform.
 * Preserves the [LearningHubTab] enum and existing parameters so all callers across
 * Home, Quick Menu, AI Actions, and Tutorial Spotlights continue functioning seamlessly.
 */
@Composable
fun IslamicLearningHubScreen(
    prefs: UserPreferences,
    initialTab: LearningHubTab? = null,
    speakingItemId: String? = null,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackSpeech: String) -> Unit = { _, _, _ -> },
    onSpeakArabicWithSpeed: (itemId: String, arabicText: String, fallbackSpeech: String, slow: Boolean) -> Unit = { id, ar, fb, _ ->
        onSpeakArabic(id, ar, fb)
    },
    onSpeakLocalized: (itemId: String, text: String) -> Unit = { _, _ -> },
    onStopSpeech: () -> Unit = {},
    onCompleteLearningStep: (Int) -> Unit = {},
    onSetLearningAllAccess: (Boolean) -> Unit = {},
    onSelectLearningExperience: (isExperienced: Boolean) -> Unit = { onSetLearningAllAccess(it) },
    onToggleArabicLetterMastered: (String) -> Unit = {},
    onActiveTabChanged: (LearningHubTab) -> Unit = {},
    educationDataState: EducationPlatformDataState = EducationPlatformDataState(),
    educationActions: EducationPlatformActions = EducationPlatformActions(
        onSelectMode = { mode ->
            onSelectLearningExperience(mode == com.example.ruhzena.education.model.EducationMode.EXPERIENCED)
        }
    ),
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onAskRuhZebaAi: (String, String) -> Unit
) {
    EducationPlatformScreen(
        prefs = prefs,
        dataState = educationDataState,
        actions = educationActions,
        initialTab = initialTab,
        speakingItemId = speakingItemId,
        onSpeakArabic = onSpeakArabicWithSpeed,
        onSpeakLocalized = onSpeakLocalized,
        onStopSpeech = onStopSpeech,
        onActiveTabChanged = onActiveTabChanged,
        onOpenQuranReference = onOpenQuranReference,
        onAskRuhZenaAi = onAskRuhZebaAi,
        onBack = onBack
    )
}
