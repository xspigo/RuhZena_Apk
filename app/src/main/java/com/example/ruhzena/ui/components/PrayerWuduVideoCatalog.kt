package com.example.ruhzena.ui.components

/**
 * Verified, embeddable, strictly gender-matched YouTube video demonstrations
 * for both Salah (Prayer) and Wudu (Ablution).
 *
 * - Male users automatically receive Male Salah & Wudu demonstration videos.
 * - Female users automatically receive Female Salah & Wudu demonstration videos.
 * - Each guide uses a shared offline cache key (`salah_guide` / `wudu_guide`) per gender
 *   so downloading once saves the complete step-by-step demonstration `.mp4` for 100% offline viewing.
 */
data class PrayerWuduVideoSpec(
    val mediaId: String,
    val youtubeId: String,
    val fallbackYoutubeIds: List<String>,
    val startSeconds: Int,
    val titleEn: String,
    val titleBn: String
)

object PrayerWuduVideoCatalog {

    private const val SALAH_MALE_PRIMARY = "2ZEmsdEOpbk"       // Majed Mahmoud — How to Pray Salah Step by Step
    private val SALAH_MALE_BACKUPS = listOf("4zr6tNgmKSI", "f11zj-yX9Do")

    private const val SALAH_FEMALE_PRIMARY = "K0iRm8ykvCQ"     // Sajda Media — How to Pray Salah for Women
    private val SALAH_FEMALE_BACKUPS = listOf("MWte3eVZiIs", "ME-Z2FoBvDg")

    private const val WUDU_MALE_PRIMARY = "P29LMOHhpjE"        // Majed Mahmoud — How to Make Wudu Step by Step
    private val WUDU_MALE_BACKUPS = listOf("2xS70Zn-jRk", "q3W91uCtSqk")

    private const val WUDU_FEMALE_PRIMARY = "hj9bNliOmsM"      // Islam With Nadjat — How to Perform Wudu Step by Step
    private val WUDU_FEMALE_BACKUPS = listOf("PLtrYsfelPU")

    fun specFor(stepId: String, isWudu: Boolean, gender: String): PrayerWuduVideoSpec {
        val isFemale = gender.equals("FEMALE", ignoreCase = true)
        return if (isWudu) {
            val startSec = when (stepId) {
                "wudu_step_1" -> 0
                "wudu_step_2" -> if (isFemale) 48 else 65
                "wudu_step_3" -> if (isFemale) 110 else 155
                "wudu_step_4" -> if (isFemale) 195 else 255
                else -> 0
            }
            PrayerWuduVideoSpec(
                mediaId = "wudu_guide",
                youtubeId = if (isFemale) WUDU_FEMALE_PRIMARY else WUDU_MALE_PRIMARY,
                fallbackYoutubeIds = if (isFemale) WUDU_FEMALE_BACKUPS else WUDU_MALE_BACKUPS,
                startSeconds = startSec,
                titleEn = if (isFemale) "Wudu (Ablution) — Sisters Step-by-Step Video" else "Wudu (Ablution) — Brothers Step-by-Step Video",
                titleBn = if (isFemale) "অজু (নারী) — ধাপে ধাপে ভিডিও প্রদর্শনী" else "অজু (পুরুষ) — ধাপে ধাপে ভিডিও প্রদর্শনী"
            )
        } else {
            val startSec = when (stepId) {
                "salah_step_1" -> 0
                "salah_step_2" -> if (isFemale) 32 else 45
                "salah_step_3" -> if (isFemale) 78 else 120
                "salah_step_4" -> if (isFemale) 105 else 150
                "salah_step_5" -> if (isFemale) 122 else 172
                "salah_step_6" -> if (isFemale) 152 else 210
                "salah_step_7" -> if (isFemale) 185 else 260
                "salah_step_8" -> if (isFemale) 225 else 325
                else -> 0
            }
            PrayerWuduVideoSpec(
                mediaId = "salah_guide",
                youtubeId = if (isFemale) SALAH_FEMALE_PRIMARY else SALAH_MALE_PRIMARY,
                fallbackYoutubeIds = if (isFemale) SALAH_FEMALE_BACKUPS else SALAH_MALE_BACKUPS,
                startSeconds = startSec,
                titleEn = if (isFemale) "Salah (Prayer) — Sisters Step-by-Step Video" else "Salah (Prayer) — Brothers Step-by-Step Video",
                titleBn = if (isFemale) "সালাত / নামাজ (নারী) — ধাপে ধাপে ভিডিও প্রদর্শনী" else "সালাত / নামাজ (পুরুষ) — ধাপে ধাপে ভিডিও প্রদর্শনী"
            )
        }
    }
}
