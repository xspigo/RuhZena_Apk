package com.example.ruhzena.education.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.education.engine.EducationProgressionEngine
import com.example.ruhzena.education.engine.QuestionUserResponse
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.ExamSubmissionResult
import com.example.ui.theme.LocalRuhZenaPalette

data class ActiveExamRequest(
    val examId: String,
    val examTitle: String,
    val examType: String, // LESSON_QUIZ, MODULE_EXAM, LEVEL_EXAM, ARABIC_STAGE_QUIZ
    val levelNumber: Int = 0,
    val moduleId: String = "",
    val linkedLessonId: String? = null,
    val questions: List<EduQuestion>
)

@Composable
fun EducationQuizExamScreen(
    request: ActiveExamRequest,
    passingThreshold: Int,
    speakingItemId: String? = null,
    onSpeakLocalized: (itemId: String, text: String) -> Unit = { _, _ -> },
    onExamCompleted: (ExamSubmissionResult) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalRuhZenaPalette.current

    var attemptNumber by remember(request.examId) { mutableIntStateOf(1) }
    var currentIndex by remember(request.examId, attemptNumber) { mutableIntStateOf(0) }
    var submissionResult by remember(request.examId, attemptNumber) { mutableStateOf<ExamSubmissionResult?>(null) }

    val responses = remember(request.examId, attemptNumber) {
        mutableStateMapOf<String, QuestionUserResponse>().apply {
            // Initialize ordering questions with a deterministic scrambled order so the learner actively orders them
            request.questions.forEach { q ->
                if (q.type == EduQuestionType.ORDERING && q.correctOrderItems.size > 1) {
                    val scrambled = q.correctOrderItems.reversed()
                    put(q.id, QuestionUserResponse(orderedItems = scrambled))
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_quiz_exam_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("edu_exam_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                }
                Column {
                    Text(
                        text = request.examTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Pass requirement: $passingThreshold%+ • Unlimited retries",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        val result = submissionResult
        if (result != null) {
            ExamResultReviewContent(
                result = result,
                speakingItemId = speakingItemId,
                onSpeakLocalized = onSpeakLocalized,
                onRetry = { attemptNumber++ },
                onDone = onBack
            )
        } else if (request.questions.isNotEmpty()) {
            val question = request.questions[currentIndex.coerceIn(request.questions.indices)]
            val currentResp = responses[question.id] ?: QuestionUserResponse()

            LinearProgressIndicator(
                progress = { ((currentIndex + 1).toFloat() / request.questions.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = palette.emerald,
                trackColor = palette.glassBorder
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${currentIndex + 1} of ${request.questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.gold,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = palette.emerald.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = when (question.type) {
                                            EduQuestionType.MULTIPLE_CHOICE -> "Multiple Choice"
                                            EduQuestionType.TRUE_FALSE -> "True / False"
                                            EduQuestionType.MATCHING -> "Matching"
                                            EduQuestionType.ORDERING -> "Ordering"
                                            EduQuestionType.PRACTICAL_SCENARIO -> "Practical Scenario"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.emerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = question.prompt,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            val questionSpeech = remember(question.id) {
                                buildString {
                                    append("Question ${currentIndex + 1}. ").append(question.prompt).append(". ")
                                    when (question.type) {
                                        EduQuestionType.MULTIPLE_CHOICE,
                                        EduQuestionType.TRUE_FALSE,
                                        EduQuestionType.PRACTICAL_SCENARIO -> {
                                            question.options.forEachIndexed { idx, opt ->
                                                append("Option ").append(('A' + idx)).append(": ").append(opt).append(". ")
                                            }
                                        }
                                        EduQuestionType.MATCHING -> {
                                            append("Prompts to match: ")
                                            question.matchingPairs.forEachIndexed { idx, pair ->
                                                append(('A' + idx)).append(": ").append(pair.first).append(". ")
                                            }
                                        }
                                        EduQuestionType.ORDERING -> {
                                            append("Arrange these items in order: ")
                                            question.correctOrderItems.reversed().forEach { item ->
                                                append(item).append(". ")
                                            }
                                        }
                                    }
                                }
                            }
                            EducationTtsListenChip(
                                itemId = "edu_quiz_q_${question.id}",
                                textToRead = questionSpeech,
                                speakingItemId = speakingItemId,
                                onSpeakLocalized = onSpeakLocalized,
                                label = "Listen Question"
                            )
                        }
                    }
                }

                // Render Question Interaction by Type
                when (question.type) {
                    EduQuestionType.MULTIPLE_CHOICE,
                    EduQuestionType.TRUE_FALSE,
                    EduQuestionType.PRACTICAL_SCENARIO -> {
                        itemsIndexed(question.options) { idx, optionText ->
                            val selected = currentResp.selectedOptionIndex == idx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) palette.emerald.copy(alpha = 0.2f) else palette.glassBg)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) palette.emerald else palette.glassBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        responses[question.id] = currentResp.copy(selectedOptionIndex = idx)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                                    .testTag("exam_option_${question.id}_$idx"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) palette.emerald else palette.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ('A' + idx).toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else palette.textPrimary
                                    )
                                }
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    EduQuestionType.MATCHING -> {
                        item {
                            MatchingQuestionInteractiveBlock(
                                question = question,
                                selectedMatches = currentResp.selectedMatches,
                                onUpdateMatches = { updated ->
                                    responses[question.id] = currentResp.copy(selectedMatches = updated)
                                }
                            )
                        }
                    }

                    EduQuestionType.ORDERING -> {
                        item {
                            OrderingQuestionInteractiveBlock(
                                items = currentResp.orderedItems.ifEmpty { question.correctOrderItems.reversed() },
                                onUpdateOrder = { updated ->
                                    responses[question.id] = currentResp.copy(orderedItems = updated)
                                }
                            )
                        }
                    }
                }
            }

            // Bottom Prev / Next / Submit Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentIndex > 0) {
                    Surface(
                        modifier = Modifier
                            .weight(0.4f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { currentIndex-- },
                        color = palette.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                            Text("Previous", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        }
                    }
                }
                val isLast = currentIndex >= request.questions.lastIndex
                EmeraldActionButton(
                    text = if (isLast) "Submit & View Score" else "Next Question",
                    onClick = {
                        if (!isLast) {
                            currentIndex++
                        } else {
                            val evaluated = EducationProgressionEngine.evaluateExam(
                                examId = request.examId,
                                examTitle = request.examTitle,
                                questions = request.questions,
                                responses = responses.toMap(),
                                passingThreshold = passingThreshold
                            )
                            submissionResult = evaluated
                            onExamCompleted(evaluated)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(if (isLast) "edu_exam_submit_btn" else "edu_exam_next_btn")
                )
            }
        }
    }
}

@Composable
private fun MatchingQuestionInteractiveBlock(
    question: EduQuestion,
    selectedMatches: Map<String, String>,
    onUpdateMatches: (Map<String, String>) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val pairs = question.matchingPairs
    val rightChoices = remember(question.id) {
        // Deterministic non-identical shuffle so matching items are never trivially aligned 1:1
        val raw = pairs.map { it.second }
        if (raw.size <= 1) raw
        else raw.sortedWith(compareBy<String> { it.length % 3 }.thenBy { it })
    }
    var activeLeft by remember(question.id) {
        mutableStateOf(pairs.firstOrNull()?.first.orEmpty())
    }
    var showInstantCheck by remember(question.id) { mutableStateOf(false) }

    val badgeColors = remember {
        listOf(
            Color(0xFF10B981), // Emerald
            Color(0xFFF59E0B), // Gold
            Color(0xFF38BDF8), // Sky Blue
            Color(0xFFA78BFA), // Violet
            Color(0xFFFB7185), // Rose
            Color(0xFF2DD4BF)  // Teal
        )
    }

    val leftToBadgeIndex = remember(question.id) {
        pairs.mapIndexed { idx, pair -> pair.first to idx }.toMap()
    }
    val matchedCount = pairs.count { !selectedMatches[it.first].isNullOrBlank() }
    val allMatched = pairs.isNotEmpty() && matchedCount == pairs.size
    val activeIdx = leftToBadgeIndex[activeLeft] ?: 0
    val activeLetter = ('A' + activeIdx).toString()
    val activeColor = badgeColors[activeIdx % badgeColors.size]

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.testTag("matching_quiz_block_${question.id}")
    ) {
        // 1. Beginner-friendly How-To-Play Instructions Card + Live Progress
        Surface(
            color = palette.emerald.copy(alpha = 0.12f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.emerald.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .testTag("matching_instructions_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = palette.emerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "How to Match",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    Surface(
                        color = if (allMatched) palette.emerald else palette.gold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$matchedCount / ${pairs.size} paired",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (allMatched) Color.White else palette.gold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "1. Tap a prompt card below (A, B, C...)  •  2. Tap its matching answer in Step 2  •  3. Matching badges link each pair together.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                if (matchedCount > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showInstantCheck = !showInstantCheck }
                                .testTag("matching_check_feedback_btn"),
                            color = if (showInstantCheck) palette.emerald else palette.emerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TaskAlt,
                                    contentDescription = null,
                                    tint = if (showInstantCheck) Color.White else palette.emerald,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (showInstantCheck) "Hide Check" else "Check Matches",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showInstantCheck) Color.White else palette.emerald
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    showInstantCheck = false
                                    onUpdateMatches(emptyMap())
                                    activeLeft = pairs.firstOrNull()?.first.orEmpty()
                                }
                                .testTag("matching_clear_all_btn"),
                            color = palette.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Reset All",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Step 1: Prompts List (with Clear Letter Badges, Selected State, and Paired Pill)
        Text(
            text = "STEP 1 • PROMPTS TO MATCH",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.gold,
            modifier = Modifier.padding(top = 2.dp)
        )
        pairs.forEachIndexed { idx, (left, expectedRight) ->
            val badgeLetter = ('A' + idx).toString()
            val badgeColor = badgeColors[idx % badgeColors.size]
            val chosenRight = selectedMatches[left]
            val isActive = activeLeft == left
            val isCorrect = chosenRight != null && chosenRight.equals(expectedRight, ignoreCase = true)

            val cardBorderColor = when {
                showInstantCheck && chosenRight != null && isCorrect -> Color(0xFF10B981)
                showInstantCheck && chosenRight != null && !isCorrect -> Color(0xFFEF4444)
                isActive -> badgeColor
                chosenRight != null -> badgeColor.copy(alpha = 0.55f)
                else -> palette.glassBorder
            }
            val cardBgColor = when {
                showInstantCheck && chosenRight != null && isCorrect -> Color(0xFF10B981).copy(alpha = 0.14f)
                showInstantCheck && chosenRight != null && !isCorrect -> Color(0xFFEF4444).copy(alpha = 0.12f)
                isActive -> badgeColor.copy(alpha = 0.18f)
                chosenRight != null -> palette.glassBg
                else -> palette.glassBg
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardBgColor)
                    .border(
                        width = if (isActive || (showInstantCheck && chosenRight != null)) 1.75.dp else 1.dp,
                        color = cardBorderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { activeLeft = left }
                    .padding(14.dp)
                    .testTag("matching_left_${question.id}_$idx"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(badgeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeLetter,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = left,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        if (isActive && chosenRight == null) {
                            Text(
                                text = "Selected — tap an answer in Step 2 below",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (showInstantCheck && chosenRight != null) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = if (isCorrect) "Correct match" else "Incorrect match",
                            tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444),
                            modifier = Modifier.size(22.dp)
                        )
                    } else if (chosenRight != null) {
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable {
                                    showInstantCheck = false
                                    val next = selectedMatches.toMutableMap()
                                    next.remove(left)
                                    onUpdateMatches(next)
                                    activeLeft = left
                                }
                                .testTag("matching_unpair_${question.id}_$idx"),
                            color = palette.surfaceVariant.copy(alpha = 0.7f),
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove match for $left",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Clear Paired Answer Pill
                if (chosenRight != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = chosenRight,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (showInstantCheck && !isCorrect) {
                        Text(
                            text = "Correct match: $expectedRight",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }

        // 3. Step 2: Active Cue Banner + Matching Answers List
        if (activeLeft.isNotBlank()) {
            Surface(
                color = activeColor.copy(alpha = 0.18f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .border(1.dp, activeColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(activeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeLetter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "STEP 2 • Tap matching answer for \"$activeLeft\"",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }
        }

        rightChoices.forEachIndexed { rightIdx, rightOption ->
            val assignedLeft = selectedMatches.entries.firstOrNull { it.value == rightOption }?.key
            val assignedIdx = assignedLeft?.let { leftToBadgeIndex[it] }
            val assignedColor = assignedIdx?.let { badgeColors[it % badgeColors.size] }
            val assignedLetter = assignedIdx?.let { ('A' + it).toString() }
            val isPairedWithActive = assignedLeft == activeLeft

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        when {
                            isPairedWithActive -> activeColor.copy(alpha = 0.2f)
                            assignedColor != null -> assignedColor.copy(alpha = 0.11f)
                            else -> palette.surfaceVariant.copy(alpha = 0.55f)
                        }
                    )
                    .border(
                        width = if (isPairedWithActive) 1.75.dp else 1.dp,
                        color = when {
                            isPairedWithActive -> activeColor
                            assignedColor != null -> assignedColor.copy(alpha = 0.5f)
                            else -> palette.glassBorder
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable {
                        if (activeLeft.isBlank()) return@clickable
                        showInstantCheck = false
                        val next = selectedMatches.toMutableMap()
                        // Keep 1-to-1 matching clean: remove this answer from any previous left prompt first
                        val prevOwner = next.entries.firstOrNull { it.value == rightOption }?.key
                        if (prevOwner != null && prevOwner != activeLeft) {
                            next.remove(prevOwner)
                        }
                        if (next[activeLeft] == rightOption) {
                            // Tapping the same paired answer unpairs it cleanly
                            next.remove(activeLeft)
                        } else {
                            next[activeLeft] = rightOption
                            val nextUnmatched = pairs.firstOrNull { !next.containsKey(it.first) }?.first
                            if (nextUnmatched != null) activeLeft = nextUnmatched
                        }
                        onUpdateMatches(next)
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("matching_right_${question.id}_$rightIdx"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (assignedLetter != null && assignedColor != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(assignedColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = assignedLetter,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, palette.textSecondary.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${rightIdx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = rightOption,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (assignedLetter != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = palette.textPrimary
                    )
                    if (assignedLeft != null) {
                        Text(
                            text = "Paired with [$assignedLetter] $assignedLeft",
                            style = MaterialTheme.typography.labelSmall,
                            color = assignedColor ?: palette.emerald,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderingQuestionInteractiveBlock(
    items: List<String>,
    onUpdateOrder: (List<String>) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Use the arrows to arrange items from #1 (top) to last (bottom):",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        items.forEachIndexed { idx, label ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassBg)
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = palette.gold.copy(alpha = 0.2f), shape = CircleShape) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.gold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    enabled = idx > 0,
                    onClick = {
                        val copy = items.toMutableList()
                        val tmp = copy[idx - 1]
                        copy[idx - 1] = copy[idx]
                        copy[idx] = tmp
                        onUpdateOrder(copy)
                    }
                ) {
                    Icon(
                        Icons.Filled.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (idx > 0) palette.emerald else palette.textSecondary.copy(alpha = 0.35f)
                    )
                }
                IconButton(
                    enabled = idx < items.lastIndex,
                    onClick = {
                        val copy = items.toMutableList()
                        val tmp = copy[idx + 1]
                        copy[idx + 1] = copy[idx]
                        copy[idx] = tmp
                        onUpdateOrder(copy)
                    }
                ) {
                    Icon(
                        Icons.Filled.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (idx < items.lastIndex) palette.emerald else palette.textSecondary.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamResultReviewContent(
    result: ExamSubmissionResult,
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onRetry: () -> Unit,
    onDone: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (result.passed) Icons.Filled.EmojiEvents else Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = if (result.passed) palette.gold else Color(0xFFF59E0B),
                        modifier = Modifier.size(46.dp)
                    )
                    Text(
                        text = if (result.passed) "Passed! MashaAllah" else "Keep Practicing — Try Again",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${result.scorePercent}% (${result.correctCount}/${result.totalQuestions} correct)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (result.passed) palette.emerald else Color(0xFFF59E0B)
                    )
                    Text(
                        text = if (result.passed) {
                            "You met the ${result.passingThreshold}% pass score! Progress and unlocks have been saved."
                        } else {
                            "Score ${result.passingThreshold}% or higher to pass. Review every explanation below and retry anytime."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onRetry),
                            color = palette.gold.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                                Text("Retake Exam", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.gold)
                            }
                        }
                        EmeraldActionButton(
                            text = "Continue",
                            onClick = onDone,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Detailed Answer Review & Sources",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }

        itemsIndexed(result.questionResults) { idx, item ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = null,
                            tint = if (item.isCorrect) palette.emerald else Color(0xFFEF4444),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Q${idx + 1}: ${item.question.prompt}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    if (item.question.type == EduQuestionType.MATCHING && item.question.matchingPairs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Your matches: ${item.userSummary}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            Text("Correct pairs:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            item.question.matchingPairs.forEach { (left, right) ->
                                Text(
                                    text = "• $left → $right",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    } else {
                        Text("Your answer: ${item.userSummary}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        if (!item.isCorrect) {
                            Text("Correct answer: ${item.correctSummary}", style = MaterialTheme.typography.bodySmall, color = palette.emerald, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(item.question.explanation, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Source: ${item.question.sourceRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        val reviewSpeech = remember(item.question.id, item.isCorrect) {
                            buildString {
                                append("Question ${idx + 1}. ").append(item.question.prompt).append(". ")
                                append(if (item.isCorrect) "Correct. " else "Correct answer: ${item.correctSummary}. ")
                                append(item.question.explanation)
                            }
                        }
                        EducationTtsListenChip(
                            itemId = "edu_review_${item.question.id}",
                            textToRead = reviewSpeech,
                            speakingItemId = speakingItemId,
                            onSpeakLocalized = onSpeakLocalized,
                            label = "Listen"
                        )
                    }
                }
            }
        }
    }
}
