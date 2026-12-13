package com.example.ruhzena.ui.exercises

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Video-Mandatory Exercise Demonstration Player entry point.
 * All 3D/animated figure demonstrations have been removed — workouts strictly use
 * gender-matched real video demonstrations with offline MP4 download support.
 */
@Composable
fun ExerciseDemonstrationPlayer(
    exercise: ExerciseItem,
    characterGender: String = "MALE",
    onSelectGender: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    WorkoutVideoDemonstrationCard(
        exercise = exercise,
        characterGender = characterGender,
        onSelectGender = onSelectGender,
        modifier = modifier
    )
}
