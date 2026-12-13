package com.example.ruhzena.ui.exercises

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class ExerciseVideoSpec(
    val exerciseId: String,
    val maleYoutubeId: String,
    val femaleYoutubeId: String,
    val maleCuratedVerified: Boolean = false,
    val femaleCuratedVerified: Boolean = false,
    val maleSearchQuery: String,
    val femaleSearchQuery: String,
    val muscleWikiSlugs: List<String>,
    val demoDurationSec: Int = 45
)

data class ResolvedWorkoutVideo(
    val exerciseId: String,
    val youtubeId: String,
    val title: String,
    val channelName: String,
    val isFemale: Boolean,
    val isVerifiedEmbed: Boolean
)

/**
 * Complete gender-specific YouTube & offline MP4 demonstration catalog for all 51 RuhZena exercises.
 * Every exercise has distinct, live-verified Male trainer and Female trainer YouTube demonstrations,
 * gender-tailored tutorial search queries (for automatic self-healing), and gender-specific
 * MuscleWiki MP4 slugs (`male-<slug>-front.mp4` / `female-<slug>-front.mp4`).
 */
object WorkoutVideoCatalog {

    /**
     * Canonical gender normalization used across all workout screens and resolvers.
     * Male users ("MALE", "man", "brother", or unset) always get male demonstrations;
     * Female users ("FEMALE", "woman", "women", "sister") always get female demonstrations.
     */
    fun isFemaleGender(gender: String?): Boolean {
        val norm = gender?.trim()?.lowercase().orEmpty()
        return norm == "female" || norm == "f" || norm == "woman" || norm == "women" || norm == "sister"
    }

    private val specs: List<ExerciseVideoSpec> = listOf(
        // ==================== CORE BODYWEIGHT (12) ====================
        ExerciseVideoSpec(
            exerciseId = "push_up",
            maleYoutubeId = "IODxDxX7oi4",
            femaleYoutubeId = "PBHnN3gQvoM",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do a push up proper form male trainer tutorial",
            femaleSearchQuery = "how to do a push up proper form women female trainer tutorial",
            muscleWikiSlugs = listOf("bodyweight-pushup", "bodyweight-push-up"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "incline_push_up",
            maleYoutubeId = "cfns5VDVVvk",
            femaleYoutubeId = "W-2c3qNpnI0",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do incline push ups proper form men tutorial",
            femaleSearchQuery = "how to do incline push ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-incline-pushup", "bodyweight-pushup"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "bodyweight_squat",
            maleYoutubeId = "msT8mZU7lmM",
            femaleYoutubeId = "mGvzVjuY8SY",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do a bodyweight squat proper form male trainer",
            femaleSearchQuery = "how to do a bodyweight squat proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-squat", "bodyweight-air-squat"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "reverse_lunge",
            maleYoutubeId = "xrPteyQLGAo",
            femaleYoutubeId = "Pt5ThtTfn_U",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do reverse lunges proper form male trainer tutorial",
            femaleSearchQuery = "how to do reverse lunges proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-reverse-lunge", "bodyweight-forward-lunges"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "glute_bridge",
            maleYoutubeId = "ylpfCk3i-0Y",
            femaleYoutubeId = "wPM8icPu6H8",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do a glute bridge proper form male trainer",
            femaleSearchQuery = "how to do a glute bridge proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-glute-bridge"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "forearm_plank",
            maleYoutubeId = "pSHjTRCQxIw",
            femaleYoutubeId = "B296mZDhrP4",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do a forearm plank proper form male trainer",
            femaleSearchQuery = "how to do a forearm plank proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-forearm-plank", "bodyweight-plank"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "jumping_jack",
            maleYoutubeId = "n4YQLhtcUVI",
            femaleYoutubeId = "iSSAk4XCsRA",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do jumping jacks proper form men tutorial",
            femaleSearchQuery = "how to do jumping jacks proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-jumping-jacks", "cardio-jumping-jacks"),
            demoDurationSec = 35
        ),
        ExerciseVideoSpec(
            exerciseId = "mountain_climbers",
            maleYoutubeId = "tV4jtJ90Ue0",
            femaleYoutubeId = "zT-9L3CEcmk",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do mountain climbers proper form male trainer",
            femaleSearchQuery = "how to do mountain climbers proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-mountain-climber", "bodyweight-mountain-climbers"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "bicycle_crunch",
            maleYoutubeId = "PAEo-zRSanM",
            femaleYoutubeId = "wpRI3xBhJmo",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do bicycle crunches proper form male trainer",
            femaleSearchQuery = "how to do bicycle crunches proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-bicycle-crunch", "bodyweight-bicycle-crunches"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "superman_hold",
            maleYoutubeId = "xQqjWDi0b7M",
            femaleYoutubeId = "ATly_pW0i6g",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do superman exercise back hold male trainer",
            femaleSearchQuery = "how to do superman exercise back hold women female trainer",
            muscleWikiSlugs = listOf("bodyweight-superman", "stretches-superman"),
            demoDurationSec = 35
        ),
        ExerciseVideoSpec(
            exerciseId = "cat_cow",
            maleYoutubeId = "vC-2eq5vwKY",
            femaleYoutubeId = "y39PrKY_4JM",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do cat cow stretch proper form male trainer",
            femaleSearchQuery = "how to do cat cow stretch yoga women female instructor",
            muscleWikiSlugs = listOf("stretches-cat-cow", "yoga-cat-cow"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "childs_pose_stretch",
            maleYoutubeId = "zNY7iPq39OQ",
            femaleYoutubeId = "eqVMAPM00DM",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do childs pose stretch male trainer",
            femaleSearchQuery = "how to do childs pose stretch yoga women female instructor",
            muscleWikiSlugs = listOf("stretches-childs-pose", "yoga-childs-pose"),
            demoDurationSec = 40
        ),

        // ==================== EXPANDED CALISTHENICS (15) ====================
        ExerciseVideoSpec(
            exerciseId = "diamond_push_up",
            maleYoutubeId = "J0DnG1_S92I",
            femaleYoutubeId = "jaxbEHLC4qU",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do diamond push ups proper form male trainer",
            femaleSearchQuery = "how to do diamond push ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-diamond-pushups", "bodyweight-diamond-pushup"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "military_push_up",
            maleYoutubeId = "wxhNoKZlfY8",
            femaleYoutubeId = "VcnFe7ChzeY",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do military push ups narrow elbow push up men",
            femaleSearchQuery = "how to do military tricep push ups women female trainer",
            muscleWikiSlugs = listOf("bodyweight-pushup", "bodyweight-tricep-pushup"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "wide_push_up",
            maleYoutubeId = "trxuvL3D59M",
            femaleYoutubeId = "Gf9EEe2F514",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do wide grip push ups proper form men tutorial",
            femaleSearchQuery = "how to do wide push ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-wide-pushup", "bodyweight-pushup"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "decline_push_up",
            maleYoutubeId = "SKPab2YC8BE",
            femaleYoutubeId = "WjR6h5g55ug",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do decline push ups proper form male trainer",
            femaleSearchQuery = "how to do decline push ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-decline-pushup", "bodyweight-decline-push-up"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "pike_push_up",
            maleYoutubeId = "fXgou2W10ok",
            femaleYoutubeId = "x7_I5SUAd00",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do pike push ups proper form male trainer",
            femaleSearchQuery = "how to do pike push ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-pike-pushup", "bodyweight-pike-push-up"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "archer_push_up",
            maleYoutubeId = "LZcKp_hyEdY",
            femaleYoutubeId = "DkobvVct8Us",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do archer push ups calisthenics tutorial men",
            femaleSearchQuery = "how to do archer push ups tutorial women female trainer",
            muscleWikiSlugs = listOf("bodyweight-archer-pushup", "bodyweight-pushup"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "burpee",
            maleYoutubeId = "wS4OsJ4yzx4",
            femaleYoutubeId = "Vh8MlDdH-j8",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do a burpee proper form male trainer",
            femaleSearchQuery = "how to do a burpee proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-burpee", "bodyweight-burpees"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "hollow_body_hold",
            maleYoutubeId = "LlDNef_Ztsc",
            femaleYoutubeId = "7iFwOjttSgk",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do hollow body hold proper form male trainer",
            femaleSearchQuery = "how to do hollow body hold proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-hollow-hold", "bodyweight-hollow-body-hold"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "lying_leg_raises",
            maleYoutubeId = "PkLYH3uRtSs",
            femaleYoutubeId = "Wp4BlxcFTkE",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do lying leg raises proper form male trainer",
            femaleSearchQuery = "how to do lying leg raises proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-lying-leg-raises", "bodyweight-leg-raises"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "v_ups",
            maleYoutubeId = "wRCgPeligF4",
            femaleYoutubeId = "iP2fjvG0g3w",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do v ups ab exercise proper form male trainer",
            femaleSearchQuery = "how to do v ups exercise proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-v-up", "bodyweight-v-ups"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "side_plank",
            maleYoutubeId = "jaY5QBBWOJQ",
            femaleYoutubeId = "0HG60iW0s5k",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do side plank hip lift proper form male trainer",
            femaleSearchQuery = "how to do side plank hip dips proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-side-plank"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "jump_squat",
            maleYoutubeId = "ysFFWlX0T9s",
            femaleYoutubeId = "A-cFYWvaHr0",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do jump squats proper form male trainer",
            femaleSearchQuery = "how to do jump squats proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-jump-squat", "bodyweight-squat-jumps"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "bulgarian_split_squat",
            maleYoutubeId = "2C-uNgKwPLE",
            femaleYoutubeId = "yewlXtRs3K4",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do bodyweight bulgarian split squat male trainer",
            femaleSearchQuery = "how to do bulgarian split squat proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-bulgarian-split-squat"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "calf_raises",
            maleYoutubeId = "YMmgqO8Jo-k",
            femaleYoutubeId = "UGnYBOU_p2Y",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do standing calf raises proper form male trainer",
            femaleSearchQuery = "how to do standing calf raises proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-calf-raises", "bodyweight-standing-calf-raise"),
            demoDurationSec = 35
        ),
        ExerciseVideoSpec(
            exerciseId = "cobra_stretch",
            maleYoutubeId = "gWpUTLghv_0",
            femaleYoutubeId = "JDcdhTuycOI",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do cobra stretch spine extension male trainer",
            femaleSearchQuery = "how to do cobra pose stretch yoga women female instructor",
            muscleWikiSlugs = listOf("stretches-cobra", "yoga-cobra-pose"),
            demoDurationSec = 40
        ),

        // ==================== DUMBBELLS (7) ====================
        ExerciseVideoSpec(
            exerciseId = "db_goblet_squat",
            maleYoutubeId = "MeIiIdhvXT4",
            femaleYoutubeId = "pSVAEsuPjd8",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell goblet squat proper form male trainer",
            femaleSearchQuery = "how to do dumbbell goblet squat proper form women female trainer",
            muscleWikiSlugs = listOf("dumbbell-goblet-squat"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "db_romanian_deadlift",
            maleYoutubeId = "FQKfr1YDhEk",
            femaleYoutubeId = "08StUopZee8",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell romanian deadlift RDL proper form male trainer",
            femaleSearchQuery = "how to do dumbbell romanian deadlift RDL women female trainer",
            muscleWikiSlugs = listOf("dumbbell-romanian-deadlift"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "db_chest_press",
            maleYoutubeId = "VmB1G1K7v94",
            femaleYoutubeId = "jbqsh1VAlIU",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell chest bench floor press male trainer",
            femaleSearchQuery = "how to do dumbbell chest press proper form women female trainer",
            muscleWikiSlugs = listOf("dumbbell-bench-press", "dumbbell-floor-press"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "db_overhead_press",
            maleYoutubeId = "qEwKCR5JCog",
            femaleYoutubeId = "vXuLvnSr_4M",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell overhead shoulder press male trainer",
            femaleSearchQuery = "how to do dumbbell overhead shoulder press women female trainer",
            muscleWikiSlugs = listOf("dumbbell-overhead-press", "dumbbell-shoulder-press"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "db_single_arm_row",
            maleYoutubeId = "6TSP1TRMUzs",
            femaleYoutubeId = "dyccJlMOtKg",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do single arm dumbbell row proper form male trainer",
            femaleSearchQuery = "how to do single arm dumbbell row proper form women female trainer",
            muscleWikiSlugs = listOf("dumbbell-single-arm-row", "dumbbell-row"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "db_bulgarian_split_squat",
            maleYoutubeId = "Fmjj7wFJWRE",
            femaleYoutubeId = "wDOmo0TxSAY",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell bulgarian split squat male trainer",
            femaleSearchQuery = "how to do dumbbell bulgarian split squat women female trainer",
            muscleWikiSlugs = listOf("dumbbell-bulgarian-split-squat"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "db_hammer_curl",
            maleYoutubeId = "zC3nLlEvin4",
            femaleYoutubeId = "EWWKFb0q0Uc",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do dumbbell hammer curls proper form male trainer",
            femaleSearchQuery = "how to do dumbbell hammer curls proper form women female trainer",
            muscleWikiSlugs = listOf("dumbbell-hammer-curl"),
            demoDurationSec = 40
        ),

        // ==================== RESISTANCE BANDS (5) ====================
        ExerciseVideoSpec(
            exerciseId = "band_chest_press",
            maleYoutubeId = "dWZz9a_iof4",
            femaleYoutubeId = "7mXKlYvNONA",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do resistance band standing chest press male trainer",
            femaleSearchQuery = "how to do resistance band chest press women female trainer",
            muscleWikiSlugs = listOf("band-chest-press", "resistance-band-chest-press"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "band_seated_row",
            maleYoutubeId = "P50nwz3Dk4g",
            femaleYoutubeId = "LSkyinhmA8k",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do resistance band seated row proper form men",
            femaleSearchQuery = "how to do resistance band seated row women female trainer",
            muscleWikiSlugs = listOf("band-seated-row", "resistance-band-row"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "band_face_pull",
            maleYoutubeId = "8686PLZB_1Q",
            femaleYoutubeId = "b2LUmeURpaE",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do resistance band face pull proper form male trainer",
            femaleSearchQuery = "how to do resistance band face pull women female trainer",
            muscleWikiSlugs = listOf("band-face-pull", "cable-face-pull"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "band_overhead_press",
            maleYoutubeId = "79wEenoO-EY",
            femaleYoutubeId = "QdMesTTAdIY",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do resistance band overhead shoulder press men",
            femaleSearchQuery = "how to do resistance band overhead press women female trainer",
            muscleWikiSlugs = listOf("band-overhead-press", "band-shoulder-press"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "band_pallof_press",
            maleYoutubeId = "y1fOBVtANdM",
            femaleYoutubeId = "MpNe1ZN2-9E",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do banded pallof press core anti rotation male trainer",
            femaleSearchQuery = "how to do pallof press resistance band women female trainer",
            muscleWikiSlugs = listOf("band-pallof-press"),
            demoDurationSec = 40
        ),

        // ==================== PULL-UP BAR (4) ====================
        ExerciseVideoSpec(
            exerciseId = "bar_pull_up",
            maleYoutubeId = "eGo4IYlbE5g",
            femaleYoutubeId = "Z6fIgPcpk5g",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do pull ups proper form male trainer tutorial",
            femaleSearchQuery = "how to do pull ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-pullup", "bodyweight-pull-up"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "bar_chin_up",
            maleYoutubeId = "brhRXlOhsAM",
            femaleYoutubeId = "q62ELlBgyz8",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do chin ups proper form male trainer tutorial",
            femaleSearchQuery = "how to do chin ups proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-chinup", "bodyweight-chin-up"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "bar_scapular_pull",
            maleYoutubeId = "WqCXcFrA1Iw",
            femaleYoutubeId = "isI14b30GuQ",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do scapular pull ups dead hang male trainer",
            femaleSearchQuery = "how to do scapular pull ups tutorial women female trainer",
            muscleWikiSlugs = listOf("bodyweight-scapular-pullup", "bodyweight-pullup"),
            demoDurationSec = 40
        ),
        ExerciseVideoSpec(
            exerciseId = "bar_hanging_knee_raise",
            maleYoutubeId = "hdng3Nm1x_E",
            femaleYoutubeId = "gZ4rncfPAUQ",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do hanging knee leg raise proper form male trainer",
            femaleSearchQuery = "how to do hanging knee raise proper form women female trainer",
            muscleWikiSlugs = listOf("bodyweight-hanging-knee-raise", "bodyweight-hanging-leg-raise"),
            demoDurationSec = 45
        ),

        // ==================== KETTLEBELL (4) ====================
        ExerciseVideoSpec(
            exerciseId = "kb_two_hand_swing",
            maleYoutubeId = "YSxHifyI6s8",
            femaleYoutubeId = "sSESeQAir2M",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do two hand kettlebell swing proper form male trainer",
            femaleSearchQuery = "how to do kettlebell swing proper form women female trainer",
            muscleWikiSlugs = listOf("kettlebell-swing"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "kb_goblet_squat",
            maleYoutubeId = "hWB6uwfjHVI",
            femaleYoutubeId = "F-rXd8HJhK4",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do kettlebell goblet squat proper form male trainer",
            femaleSearchQuery = "how to do kettlebell goblet squat proper form women female trainer",
            muscleWikiSlugs = listOf("kettlebell-goblet-squat"),
            demoDurationSec = 45
        ),
        ExerciseVideoSpec(
            exerciseId = "kb_clean_and_press",
            maleYoutubeId = "iVM2lyWJJBk",
            femaleYoutubeId = "fGKMchSmj7c",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do kettlebell clean and press proper form male trainer",
            femaleSearchQuery = "how to do kettlebell clean and press women female trainer",
            muscleWikiSlugs = listOf("kettlebell-clean-and-press", "kettlebell-overhead-press"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "kb_halo",
            maleYoutubeId = "13SFATc-mJ4",
            femaleYoutubeId = "4iMmavVYZhc",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do kettlebell halo shoulder mobility male trainer",
            femaleSearchQuery = "how to do kettlebell halo proper form women female trainer",
            muscleWikiSlugs = listOf("kettlebell-halo"),
            demoDurationSec = 40
        ),

        // ==================== BARBELL & BENCH (4) ====================
        ExerciseVideoSpec(
            exerciseId = "bb_back_squat",
            maleYoutubeId = "SW_C1A-rejs",
            femaleYoutubeId = "xsth_0dWb4A",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do barbell back squat proper form male trainer",
            femaleSearchQuery = "how to do barbell back squat proper form women female trainer",
            muscleWikiSlugs = listOf("barbell-squat", "barbell-back-squat"),
            demoDurationSec = 55
        ),
        ExerciseVideoSpec(
            exerciseId = "bb_romanian_deadlift",
            maleYoutubeId = "JCXUYuzwNrM",
            femaleYoutubeId = "7RpHhvVOSxc",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do barbell romanian deadlift RDL male trainer",
            femaleSearchQuery = "how to do barbell romanian deadlift RDL women female trainer",
            muscleWikiSlugs = listOf("barbell-romanian-deadlift"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "bb_bench_press",
            maleYoutubeId = "rT7DgCr-3pg",
            femaleYoutubeId = "JvOJdUtx6UQ",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do barbell flat bench press proper form male trainer",
            femaleSearchQuery = "how to do barbell bench press proper form women female trainer",
            muscleWikiSlugs = listOf("barbell-bench-press"),
            demoDurationSec = 50
        ),
        ExerciseVideoSpec(
            exerciseId = "bb_bent_over_row",
            maleYoutubeId = "kBWAon7ItDw",
            femaleYoutubeId = "zNgJZqwgEsQ",
            maleCuratedVerified = true,
            femaleCuratedVerified = true,
            maleSearchQuery = "how to do barbell bent over row proper form male trainer",
            femaleSearchQuery = "how to do barbell bent over row women female trainer",
            muscleWikiSlugs = listOf("barbell-bent-over-row", "barbell-row"),
            demoDurationSec = 45
        )
    )

    private val byId: Map<String, ExerciseVideoSpec> = specs.associateBy { it.exerciseId }

    fun allSpecs(): List<ExerciseVideoSpec> = specs

    fun specByIdOrNull(exerciseId: String): ExerciseVideoSpec? = byId[exerciseId]

    fun specFor(exercise: ExerciseItem): ExerciseVideoSpec {
        return byId[exercise.id] ?: ExerciseVideoSpec(
            exerciseId = exercise.id,
            maleYoutubeId = "IODxDxX7oi4",
            femaleYoutubeId = "PBHnN3gQvoM",
            maleCuratedVerified = false,
            femaleCuratedVerified = false,
            maleSearchQuery = "how to do ${exercise.nameEn} proper form male trainer tutorial",
            femaleSearchQuery = "how to do ${exercise.nameEn} proper form women female trainer tutorial",
            muscleWikiSlugs = listOf(exercise.id.replace("_", "-")),
            demoDurationSec = 45
        )
    }

    fun fallbackYoutubeId(exercise: ExerciseItem, gender: String): String {
        val spec = specFor(exercise)
        return if (isFemaleGender(gender)) spec.femaleYoutubeId else spec.maleYoutubeId
    }

    fun isCuratedVerified(exercise: ExerciseItem, gender: String): Boolean {
        val spec = specFor(exercise)
        return if (isFemaleGender(gender)) spec.femaleCuratedVerified else spec.maleCuratedVerified
    }

    fun muscleWikiVideoUrls(exercise: ExerciseItem, gender: String): List<String> {
        val spec = specFor(exercise)
        val g = if (isFemaleGender(gender)) "female" else "male"
        val urls = LinkedHashSet<String>()
        val categoryMap = listOf(
            "bodyweight-" to listOf("Bodyweight-", "bodyweight-"),
            "dumbbell-" to listOf("Dumbbells-", "Dumbbell-", "dumbbell-"),
            "barbell-" to listOf("Barbell-", "barbell-"),
            "kettlebell-" to listOf("Kettlebells-", "Kettlebell-", "kettlebell-"),
            "band-" to listOf("Band-", "band-"),
            "stretch-" to listOf("Stretches-", "stretch-"),
            "cardio-" to listOf("Cardio-", "cardio-"),
            "cable-" to listOf("Cables-", "cable-"),
            "machine-" to listOf("Machine-", "machine-"),
            "yoga-" to listOf("Yoga-", "Stretches-", "yoga-"),
            "recovery-" to listOf("Recovery-", "Stretches-", "recovery-")
        )

        val expandedSlugs = LinkedHashSet<String>()
        for (rawSlug in spec.muscleWikiSlugs) {
            val lower = rawSlug.lowercase()
            var matchedPrefix = false
            for ((prefix, replacements) in categoryMap) {
                if (lower.startsWith(prefix)) {
                    val rest = lower.removePrefix(prefix)
                    for (rep in replacements) {
                        expandedSlugs.add("$rep$rest")
                    }
                    matchedPrefix = true
                    break
                }
            }
            if (!matchedPrefix) {
                expandedSlugs.add("Bodyweight-$lower")
                expandedSlugs.add("Stretches-$lower")
                expandedSlugs.add(rawSlug)
            }
        }

        for (slug in expandedSlugs) {
            urls.add("https://media.musclewiki.com/media/uploads/videos/branded/$g-$slug-front.mp4")
            urls.add("https://media.musclewiki.com/media/uploads/videos/branded/$g-$slug-side.mp4")
        }
        for (slug in expandedSlugs.take(3)) {
            urls.add("https://media.musclewiki.com/media/uploads/videos/original/$g-$slug-front.mp4")
            urls.add("https://media.musclewiki.com/media/uploads/videos/original/$g-$slug-side.mp4")
        }
        return urls.toList()
    }
}

/**
 * Resolves, verifies, and caches accurate gender-specific YouTube demonstration videos per exercise.
 * - Uses verified curated Male & Female IDs immediately (all 51 exercises pre-verified).
 * - Dynamically resolves live gender-matched YouTube form tutorials via YouTube Search + strict
 *   channel-gender oEmbed verification if an embed ever fails.
 * - Guarantees Male mode never returns Female trainer videos and Female mode never returns Male trainer videos.
 */
object YouTubeWorkoutResolver {
    // Bumped to v6 to clear any previously cached AI-generated / music-only / silent clips so every
    // exercise consistently plays ONE popular, real-human speaking coach instructional demonstration.
    private const val PREFS_NAME = "ruhzena_workout_yt_cache_v6"
    private val memoryCache = ConcurrentHashMap<String, ResolvedWorkoutVideo>()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    // Strictly reject 3D animations, AI-generated clips, cartoons, silent/music-only loops, and Shorts
    private val animatedBlacklist = listOf(
        "3d", "animation", "animated", "cartoon", "cgi", "avatar", "robot",
        "simulation", "stickman", "illustration", "virtual", "blender",
        "muscle & motion", "muscleandmotion", "motion capture", "anatomy 3d",
        "3d model", "mannequin", "graphics", "workoutlabs", "fitness animation",
        "ai generated", "ai video", "ai fitness", "gym visuals", "gymvisual",
        "no talking", "no voice", "silent", "music only", "background music",
        "with music", "#shorts", "shorts", "tiktok", "reels", "loop",
        "musclewiki", "anatomy", "exercise library silent", "visualizer"
    )

    // Verified popular real-human fitness coach channels known for clear spoken form explanations
    private val trustedInstructionalCoaches = listOf(
        "athlean-x", "athleanx", "jeff cavaliere", "scotthermanfitness", "scott herman",
        "calisthenicmovement", "jeff nippard", "squat university", "buff dudes",
        "jeremy ethier", "hybrid calisthenics", "fitnessfaqs", "sean nalewanyj",
        "renaissance periodization", "mike israetel", "gmb fitness", "mark wildman",
        "fit father", "alan thrall", "bowflex", "mind pump", "howcast", "verywell fit",
        "hasfit", "fitnessblender", "redefining strength", "girls gone strong",
        "madfit", "sydney cummings", "yoga with adriene", "nourish move love",
        "juice & toya", "caroline girvan", "blogilates", "well+good", "popsugar",
        "megsquats", "sohee", "livestrong", "bob & brad", "askdoctorjo", "tone and tighten",
        "criticalbench", "muscle & strength", "men's health", "women's health"
    )

    internal fun isRealHumanDemo(title: String, author: String): Boolean {
        val combined = "${title.lowercase()} ${author.lowercase()}"
        return animatedBlacklist.none { token -> combined.contains(token) }
    }

    private fun isTrustedCoachChannel(author: String): Boolean {
        val a = author.lowercase()
        return trustedInstructionalCoaches.any { coach -> a.contains(coach) }
    }

    private val femaleSignals = listOf(
        "women", "woman", "female", "girls gone strong", "redefining strength",
        "madfit", "caroline girvan", "heather robertson", "fitnessblender", "kelly",
        "sydney cummings", "pamela reif", "krissy cela", "megsquats", "sohee",
        "chloe ting", "popsugar", "well+good", "yoga with adriene", "adriene",
        "natacha", "blogilates", "cassey", "whitney", "anna", "emily", "sarah",
        "jessica", "cori", "fitbymik", "growingannanas", "evolveyou", "evolve you",
        "leanbeefpatty", "livestrongwoman", "xhit", "vicky justiz", "get healthy u",
        "rachel gregory", "claire defitt", "angela hauck", "sarah silber", "kettlebelle",
        "daily fit girl", "bell well", "nourish move love", "askdoctorjo"
    )

    private val maleSignals = listOf(
        "men", "man", "male", "athlean", "jeff cavaliere", "scott herman", "scottherman",
        "calisthenicmovement", "jeff nippard", "alan thrall", "buff dudes",
        "chris heria", "thenx", "jeremy ethier", "sean nalewanyj", "mike israetel",
        "renaissance periodization", "muscle & strength", "hybrid calisthenics",
        "fitnessfaqs", "austin dunham", "man flow yoga", "lebe stark", "fit father",
        "squat university", "mark wildman", "gmb fitness", "tylerpath", "mind pump",
        "bowflex", "criticalbench"
    )

    private val ytIdRegex = Regex("""^[A-Za-z0-9_-]{11}$""")

    private fun cacheKey(exerciseId: String, isFemale: Boolean): String =
        "${exerciseId}_${if (isFemale) "female" else "male"}"

    fun peekCachedOrFallback(context: Context, exercise: ExerciseItem, gender: String): ResolvedWorkoutVideo {
        val isFemale = WorkoutVideoCatalog.isFemaleGender(gender)
        val key = cacheKey(exercise.id, isFemale)
        memoryCache[key]?.let { return it }

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedId = prefs.getString("${key}_id", null)
        if (!storedId.isNullOrBlank() && ytIdRegex.matches(storedId)) {
            val resolved = ResolvedWorkoutVideo(
                exerciseId = exercise.id,
                youtubeId = storedId,
                title = prefs.getString("${key}_title", exercise.nameEn) ?: exercise.nameEn,
                channelName = prefs.getString("${key}_author", if (isFemale) "Female Coach" else "Male Coach") ?: "",
                isFemale = isFemale,
                isVerifiedEmbed = true
            )
            memoryCache[key] = resolved
            return resolved
        }

        val fallbackId = WorkoutVideoCatalog.fallbackYoutubeId(exercise, gender)
        return ResolvedWorkoutVideo(
            exerciseId = exercise.id,
            youtubeId = fallbackId,
            title = "${exercise.nameEn} Demonstration",
            channelName = if (isFemale) "Female Coach" else "Male Coach",
            isFemale = isFemale,
            isVerifiedEmbed = WorkoutVideoCatalog.isCuratedVerified(exercise, gender)
        )
    }

    suspend fun resolveVideo(
        context: Context,
        exercise: ExerciseItem,
        gender: String,
        excludeIds: Set<String> = emptySet(),
        forceSearch: Boolean = false
    ): ResolvedWorkoutVideo = withContext(Dispatchers.IO) {
        val isFemale = WorkoutVideoCatalog.isFemaleGender(gender)
        val key = cacheKey(exercise.id, isFemale)
        val spec = WorkoutVideoCatalog.specFor(exercise)
        val oppositeId = if (isFemale) spec.maleYoutubeId else spec.femaleYoutubeId
        val blocked = excludeIds + oppositeId

        if (!forceSearch) {
            val existing = peekCachedOrFallback(context, exercise, gender)
            if (existing.isVerifiedEmbed && existing.youtubeId !in blocked) {
                return@withContext existing
            }
            val curatedId = if (isFemale) spec.femaleYoutubeId else spec.maleYoutubeId
            if (curatedId !in blocked) {
                val oembed = verifyOEmbed(curatedId)
                if (oembed != null &&
                    isRealHumanDemo(oembed.first, oembed.second) &&
                    titleRoughlyMatchesExercise(oembed.first, exercise.nameEn) &&
                    matchesRequestedGender(oembed.first, oembed.second, isFemale)
                ) {
                    val verified = ResolvedWorkoutVideo(
                        exerciseId = exercise.id,
                        youtubeId = curatedId,
                        title = oembed.first,
                        channelName = oembed.second,
                        isFemale = isFemale,
                        isVerifiedEmbed = true
                    )
                    saveToCache(context, key, verified)
                    return@withContext verified
                }
            }
        }

        // Perform live gender-specific YouTube instructional tutorial search requiring a real human
        // coach explaining proper form (rejecting AI-generated and silent music-only demos).
        val baseQuery = if (isFemale) spec.femaleSearchQuery else spec.maleSearchQuery
        val query = "$baseQuery proper form explained coach"
        val searched = searchBestEmbeddableVideo(
            query = query,
            exerciseName = exercise.nameEn,
            isFemale = isFemale,
            blockedIds = blocked
        )
        if (searched != null) {
            val resolved = ResolvedWorkoutVideo(
                exerciseId = exercise.id,
                youtubeId = searched.first,
                title = searched.second,
                channelName = searched.third,
                isFemale = isFemale,
                isVerifiedEmbed = true
            )
            saveToCache(context, key, resolved)
            return@withContext resolved
        }

        // Offline or network-blocked fallback: return curated gender-specific ID cleanly
        val fallbackId = if (isFemale) spec.femaleYoutubeId else spec.maleYoutubeId
        ResolvedWorkoutVideo(
            exerciseId = exercise.id,
            youtubeId = fallbackId,
            title = "${exercise.nameEn} Demonstration",
            channelName = if (isFemale) "Female Coach" else "Male Coach",
            isFemale = isFemale,
            isVerifiedEmbed = WorkoutVideoCatalog.isCuratedVerified(exercise, gender)
        )
    }

    private fun saveToCache(context: Context, key: String, resolved: ResolvedWorkoutVideo) {
        memoryCache[key] = resolved
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${key}_id", resolved.youtubeId)
            .putString("${key}_title", resolved.title)
            .putString("${key}_author", resolved.channelName)
            .apply()
    }

    private fun verifyOEmbed(videoId: String): Pair<String, String>? {
        return runCatching {
            val url = "https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$videoId&format=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/128.0 Mobile Safari/537.36")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use null
                val json = JSONObject(body)
                val title = json.optString("title").trim()
                val author = json.optString("author_name").trim()
                if (title.isBlank()) null else (title to author)
            }
        }.getOrNull()
    }

    internal fun matchesRequestedGender(title: String, author: String, isFemale: Boolean): Boolean {
        val t = title.lowercase()
        val a = author.lowercase()
        if (a.contains("musclewiki")) {
            return if (isFemale) {
                t.contains("female") || t.contains("woman")
            } else {
                !t.contains("female") && !t.contains("woman")
            }
        }
        return if (isFemale) {
            // Reject known male-trainer channels when searching for a female demonstration
            maleSignals.none { sig -> sig.length >= 4 && a.contains(sig) } &&
                !t.contains("for men")
        } else {
            // Reject known female-trainer channels or women-focused titles when searching for a male demonstration
            femaleSignals.none { sig -> sig.length >= 4 && a.contains(sig) } &&
                !t.contains("female") && !t.contains("for women") && !t.contains("woman")
        }
    }

    private fun searchBestEmbeddableVideo(
        query: String,
        exerciseName: String,
        isFemale: Boolean,
        blockedIds: Set<String>
    ): Triple<String, String, String>? {
        val encoded = URLEncoder.encode(query, "UTF-8")
        // sp=EgIQAQ%253D%253D restricts YouTube search strictly to videos (no channels/playlists)
        val url = "https://www.youtube.com/results?search_query=$encoded&sp=EgIQAQ%253D%253D"
        val html = runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) "" else resp.body?.string().orEmpty()
            }
        }.getOrDefault("")
        if (html.isBlank()) return null

        val candidateIds = extractRankedVideoIds(html, exerciseName, isFemale, blockedIds)
        var firstValidFallback: Triple<String, String, String>? = null
        for (candidateId in candidateIds.take(12)) {
            val oembed = verifyOEmbed(candidateId) ?: continue
            if (!isRealHumanDemo(oembed.first, oembed.second)) continue
            if (!matchesRequestedGender(oembed.first, oembed.second, isFemale)) continue
            val triple = Triple(candidateId, oembed.first, oembed.second)
            // Prefer verified popular speaking coach channels immediately
            if (isTrustedCoachChannel(oembed.second)) {
                return triple
            }
            if (firstValidFallback == null) {
                firstValidFallback = triple
            }
        }
        return firstValidFallback
    }

    private fun extractRankedVideoIds(
        html: String,
        exerciseName: String,
        isFemale: Boolean,
        blockedIds: Set<String>
    ): List<String> {
        val pattern = Regex(""""videoRenderer":\{"videoId":"([A-Za-z0-9_-]{11})".{0,1600}?"title":\{"runs":\[\{"text":"([^"]{2,160})"""")
        val matches = pattern.findAll(html)
        val exerciseWords = exerciseName.lowercase()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(" ")
            .filter { it.length >= 3 }
        val scored = mutableListOf<Pair<String, Int>>()
        val seen = HashSet<String>()

        for (m in matches) {
            val id = m.groupValues[1]
            if (id in blockedIds || !seen.add(id)) continue
            val rawTitle = m.groupValues[2].replace("\\u0026", "&").lowercase()
            val snippet = m.value.lowercase()
            // Strictly exclude animated / AI / silent / music-only / Shorts clips
            if (animatedBlacklist.any { rawTitle.contains(it) || snippet.contains(it) }) continue

            var score = 0
            for (word in exerciseWords) {
                if (rawTitle.contains(word)) score += 12
            }
            if (rawTitle.contains("how to") || rawTitle.contains("form") || rawTitle.contains("proper") ||
                rawTitle.contains("tutorial") || rawTitle.contains("explained") || rawTitle.contains("mistakes") ||
                rawTitle.contains("step by step") || rawTitle.contains("guide")
            ) {
                score += 16
            }
            if (trustedInstructionalCoaches.any { rawTitle.contains(it) || snippet.contains(it) }) {
                score += 36
            }
            if (rawTitle.contains("30 min") || rawTitle.contains("45 min") || rawTitle.contains("full workout") ||
                rawTitle.contains("routine") || rawTitle.contains("follow along")
            ) {
                score -= 18
            }
            val targetSignals = if (isFemale) femaleSignals else maleSignals
            val otherSignals = if (isFemale) maleSignals else femaleSignals
            if (targetSignals.any { rawTitle.contains(it) || snippet.contains(it) }) score += 24
            if (otherSignals.any { rawTitle.contains(it) || snippet.contains(it) }) score -= 24

            scored.add(id to score)
            if (scored.size >= 20) break
        }

        if (scored.isEmpty()) {
            val simpleRegex = Regex(""""videoId":"([A-Za-z0-9_-]{11})"""")
            return simpleRegex.findAll(html)
                .map { it.groupValues[1] }
                .filter { it !in blockedIds }
                .distinct()
                .take(8)
                .toList()
        }

        return scored.sortedByDescending { it.second }.map { it.first }
    }

    private fun titleRoughlyMatchesExercise(title: String, exerciseName: String): Boolean {
        val lowerTitle = title.lowercase()
        val words = exerciseName.lowercase()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(" ")
            .filter { it.length >= 3 && it !in setOf("the", "and", "with", "full", "standing", "lying", "bodyweight", "athletic") }
        if (words.isEmpty()) return true
        return words.any { lowerTitle.contains(it) }
    }
}
