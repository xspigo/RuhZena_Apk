package com.example.ruhzena.media.kokoro

enum class KokoroVoiceGender(val label: String) {
    FEMALE("Female"),
    MALE("Male")
}

data class KokoroVoiceOption(
    val id: String,
    val displayName: String,
    val gender: KokoroVoiceGender,
    val accent: String,
    val toneDescription: String,
    val isCoreBundledOnInstall: Boolean = false
) {
    val binFileName: String get() = "$id.bin"
    val remotePath: String get() = "voices/$id.bin"
    val fullDropdownLabel: String get() = "$displayName ($accent ${gender.label})"
}

/**
 * Official built-in voice catalog from `onnx-community/Kokoro-82M-v1.0-ONNX/voices/`.
 * Prefix convention:
 * - `af_*`: American English Female
 * - `am_*`: American English Male
 * - `bf_*`: British English Female
 * - `bm_*`: British English Male
 */
object KokoroVoiceCatalog {
    const val AUTO_VOICE_ID = "AUTO"
    const val DEFAULT_FEMALE_VOICE_ID = "af_heart"
    const val DEFAULT_MALE_VOICE_ID = "am_michael"
    const val FALLBACK_UNSET_GENDER_VOICE_ID = DEFAULT_MALE_VOICE_ID

    val voices: List<KokoroVoiceOption> = listOf(
        // Female Voices — American English (af_*)
        KokoroVoiceOption("af_heart", "Heart", KokoroVoiceGender.FEMALE, "US", "Warm, expressive flagship female voice", isCoreBundledOnInstall = true),
        KokoroVoiceOption("af_bella", "Bella", KokoroVoiceGender.FEMALE, "US", "Natural, soft & clear female voice", isCoreBundledOnInstall = true),
        KokoroVoiceOption("af_sarah", "Sarah", KokoroVoiceGender.FEMALE, "US", "Calm, articulate female voice"),
        KokoroVoiceOption("af_nicole", "Nicole", KokoroVoiceGender.FEMALE, "US", "Gentle, intimate female voice"),
        KokoroVoiceOption("af_nova", "Nova", KokoroVoiceGender.FEMALE, "US", "Bright, balanced female voice"),
        KokoroVoiceOption("af_sky", "Sky", KokoroVoiceGender.FEMALE, "US", "Light, airy female voice"),
        KokoroVoiceOption("af_alloy", "Alloy", KokoroVoiceGender.FEMALE, "US", "Crisp, modern female voice"),
        KokoroVoiceOption("af_aoede", "Aoede", KokoroVoiceGender.FEMALE, "US", "Melodic storytelling female voice"),
        KokoroVoiceOption("af_jessica", "Jessica", KokoroVoiceGender.FEMALE, "US", "Friendly, conversational female voice"),
        KokoroVoiceOption("af_kore", "Kore", KokoroVoiceGender.FEMALE, "US", "Steady, clear narration female voice"),
        KokoroVoiceOption("af_river", "River", KokoroVoiceGender.FEMALE, "US", "Smooth, relaxed female voice"),

        // Female Voices — British English (bf_*)
        KokoroVoiceOption("bf_emma", "Emma", KokoroVoiceGender.FEMALE, "UK", "Refined British female narrator", isCoreBundledOnInstall = true),
        KokoroVoiceOption("bf_isabella", "Isabella", KokoroVoiceGender.FEMALE, "UK", "Warm British female voice"),
        KokoroVoiceOption("bf_alice", "Alice", KokoroVoiceGender.FEMALE, "UK", "Clear British female voice"),
        KokoroVoiceOption("bf_lily", "Lily", KokoroVoiceGender.FEMALE, "UK", "Gentle British female voice"),

        // Male Voices — American English (am_*)
        KokoroVoiceOption("am_michael", "Michael", KokoroVoiceGender.MALE, "US", "Warm, grounded flagship male voice", isCoreBundledOnInstall = true),
        KokoroVoiceOption("am_adam", "Adam", KokoroVoiceGender.MALE, "US", "Deep, calm scholarly male voice", isCoreBundledOnInstall = true),
        KokoroVoiceOption("am_echo", "Echo", KokoroVoiceGender.MALE, "US", "Smooth, clear male voice"),
        KokoroVoiceOption("am_eric", "Eric", KokoroVoiceGender.MALE, "US", "Steady, natural male voice"),
        KokoroVoiceOption("am_fenrir", "Fenrir", KokoroVoiceGender.MALE, "US", "Rich, resonant male voice"),
        KokoroVoiceOption("am_liam", "Liam", KokoroVoiceGender.MALE, "US", "Friendly, youthful male voice"),
        KokoroVoiceOption("am_onyx", "Onyx", KokoroVoiceGender.MALE, "US", "Deep, authoritative male voice"),
        KokoroVoiceOption("am_puck", "Puck", KokoroVoiceGender.MALE, "US", "Energetic, crisp male voice"),

        // Male Voices — British English (bm_*)
        KokoroVoiceOption("bm_george", "George", KokoroVoiceGender.MALE, "UK", "Distinguished British male narrator", isCoreBundledOnInstall = true),
        KokoroVoiceOption("bm_lewis", "Lewis", KokoroVoiceGender.MALE, "UK", "Calm British male voice"),
        KokoroVoiceOption("bm_daniel", "Daniel", KokoroVoiceGender.MALE, "UK", "Clear British male voice"),
        KokoroVoiceOption("bm_fable", "Fable", KokoroVoiceGender.MALE, "UK", "Storytelling British male voice")
    )

    val femaleVoices: List<KokoroVoiceOption> = voices.filter { it.gender == KokoroVoiceGender.FEMALE }
    val maleVoices: List<KokoroVoiceOption> = voices.filter { it.gender == KokoroVoiceGender.MALE }
    val coreInstallVoices: List<KokoroVoiceOption> = voices.filter { it.isCoreBundledOnInstall }

    private val byId: Map<String, KokoroVoiceOption> = voices.associateBy { it.id.lowercase() }

    fun findById(id: String?): KokoroVoiceOption? {
        val normalized = id?.trim()?.lowercase().orEmpty()
        if (normalized.isBlank() || normalized == AUTO_VOICE_ID.lowercase()) return null
        return byId[normalized]
    }

    fun isValidVoiceId(id: String?): Boolean = findById(id) != null

    /**
     * Resolves the active Kokoro voice ID:
     * 1. If the user manually selected a valid Kokoro voice (manual override), ALWAYS honor it.
     * 2. Otherwise (`AUTO` or blank), automatically select a built-in Female or Male voice matching
     *    the user's profile gender (`characterGender`), or fall back to a sensible default if unset.
     */
    fun resolveEffectiveVoiceId(
        selectedVoiceId: String?,
        characterGender: String?,
        legacySpeechVoiceStyle: String? = null
    ): String {
        val manual = findById(selectedVoiceId)
        if (manual != null) return manual.id

        // If user is on AUTO mode, honor their profile gender cleanly
        val genderNorm = characterGender?.trim()?.uppercase().orEmpty()
        return when (genderNorm) {
            "FEMALE" -> DEFAULT_FEMALE_VOICE_ID
            "MALE" -> DEFAULT_MALE_VOICE_ID
            else -> when (legacySpeechVoiceStyle?.trim()?.uppercase()) {
                "GENTLE_FEMALE" -> DEFAULT_FEMALE_VOICE_ID
                "CALM_SCHOLAR" -> "am_adam"
                else -> FALLBACK_UNSET_GENDER_VOICE_ID
            }
        }
    }

    fun resolveEffectiveVoice(
        selectedVoiceId: String?,
        characterGender: String?,
        legacySpeechVoiceStyle: String? = null
    ): KokoroVoiceOption {
        val id = resolveEffectiveVoiceId(selectedVoiceId, characterGender, legacySpeechVoiceStyle)
        return findById(id) ?: voices.first()
    }

    fun isAutoMode(selectedVoiceId: String?): Boolean {
        val clean = selectedVoiceId?.trim().orEmpty()
        return clean.isBlank() || clean.equals(AUTO_VOICE_ID, ignoreCase = true) || !isValidVoiceId(clean)
    }

    fun inferGenderForVoiceId(voiceId: String): KokoroVoiceGender {
        return findById(voiceId)?.gender
            ?: if (voiceId.startsWith("af_") || voiceId.startsWith("bf_")) {
                KokoroVoiceGender.FEMALE
            } else {
                KokoroVoiceGender.MALE
            }
    }
}
