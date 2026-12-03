package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SkillVerificationQuiz
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*

@Composable
fun SkillVerificationDialog(
    quiz: SkillVerificationQuiz?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onComplete: (skillName: String, passed: Boolean) -> Unit
) {
    if (!isLoading && quiz == null) return

    val selectedAnswers = remember(quiz) { mutableStateMapOf<Int, Int>() }
    var isSubmitted by remember(quiz) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .saharaCardSurface(RoundedCornerShape(18.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isLoading || quiz == null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SKILL VERIFICATION CHECK",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AccentMutedBlue
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Cancel verification", tint = TextSecondaryMutedSlate)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = AccentMutedBlue, trackColor = SurfaceSecondary)
                        Text(
                            text = "Generating scenario questions...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryMutedSlate
                        )
                    }
                } else {
                    val totalQuestions = quiz.questions.size.coerceAtLeast(1)
                    val correctCount = quiz.questions.indices.count { idx ->
                        selectedAnswers[idx] == quiz.questions[idx].correctIndex
                    }
                    val passThreshold = ((totalQuestions + 1) / 2).coerceAtLeast(2.coerceAtMost(totalQuestions))
                    val passed = correctCount >= passThreshold

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = StatusPositive,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "VERIFY: ${quiz.skillName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = StatusPositive
                                )
                                Text(
                                    text = "Pass >= $passThreshold/$totalQuestions scenarios to verify",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondaryMutedSlate
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close quiz", tint = TextSecondaryMutedSlate)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        quiz.questions.forEachIndexed { qIdx, question ->
                            val picked = selectedAnswers[qIdx]
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SurfaceSecondary)
                                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Q${qIdx + 1}. ${question.prompt}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimaryInk
                                )

                                question.options.forEachIndexed { optIdx, optText ->
                                    val isChosen = picked == optIdx
                                    val isRight = optIdx == question.correctIndex
                                    val borderColor = when {
                                        isSubmitted && isRight -> StatusPositive
                                        isSubmitted && isChosen && !isRight -> StatusError
                                        isChosen -> AccentMutedBlue
                                        else -> BorderHairline
                                    }
                                    val bgColor = if (isSubmitted || isChosen) SurfaceSecondary else CardWhite
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bgColor)
                                            .border(
                                                BorderStroke(if (isChosen || (isSubmitted && isRight)) 1.5.dp else 1.dp, borderColor),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable(enabled = !isSubmitted) {
                                                selectedAnswers[qIdx] = optIdx
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = optText,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isChosen || (isSubmitted && isRight)) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = TextPrimaryInk,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSubmitted && isRight) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "Correct option",
                                                tint = StatusPositive,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                if (isSubmitted && question.explanation.isNotBlank()) {
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (picked == question.correctIndex) StatusPositive else StatusError
                                    )
                                }
                            }
                        }
                    }

                    if (!isSubmitted) {
                        val allAnswered = selectedAnswers.size >= totalQuestions
                        Button(
                            onClick = { isSubmitted = true },
                            enabled = allAnswered,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentMutedBlue,
                                contentColor = Color.White,
                                disabledContainerColor = DisabledControl,
                                disabledContentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("submit_skill_quiz_button")
                        ) {
                            Text(
                                text = if (allAnswered) "Grade Verification Quiz" else "Answer All Questions (${selectedAnswers.size}/$totalQuestions)",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        val statusColor = if (passed) StatusPositive else StatusError
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceSecondary)
                                .border(
                                    BorderStroke(1.5.dp, statusColor),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (passed) {
                                    "Passed ($correctCount/$totalQuestions)! ${quiz.skillName} is ready to promote to Verified Competency."
                                } else {
                                    "Scored $correctCount/$totalQuestions (need $passThreshold). Review the explanations and retry after practicing."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = statusColor
                            )
                        }

                        Button(
                            onClick = { onComplete(quiz.skillName, passed) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (passed) StatusPositive else AccentMutedBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("finish_skill_quiz_button")
                        ) {
                            Text(
                                text = if (passed) "Claim Verified Badge" else "Close & Study",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
