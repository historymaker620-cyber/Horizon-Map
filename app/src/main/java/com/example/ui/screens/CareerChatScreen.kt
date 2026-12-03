package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ChatMessage
import com.example.data.InterviewEvaluation
import com.example.data.InterviewFocus
import com.example.ui.components.AiErrorBanner
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.ChatMode
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun CareerChatScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val chatMode by viewModel.chatMode.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val interviewFocus by viewModel.interviewFocus.collectAsStateWithLifecycle()
    val interviewMessages by viewModel.interviewMessages.collectAsStateWithLifecycle()
    val isInterviewLoading by viewModel.isInterviewLoading.collectAsStateWithLifecycle()
    val interviewEvaluation by viewModel.interviewEvaluation.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
    val activeModel by viewModel.activeAiModelName.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val readiness by viewModel.careerReadiness.collectAsStateWithLifecycle()
    val aiUsage by viewModel.aiUsageSnapshot.collectAsStateWithLifecycle()
    val systemReadiness by viewModel.readinessSnapshot.collectAsStateWithLifecycle()

    val advisorScrollState = rememberLazyListState()
    val interviewScrollState = rememberLazyListState()
    var textInput by remember { mutableStateOf("") }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            advisorScrollState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(interviewMessages.size) {
        if (interviewMessages.isNotEmpty()) {
            interviewScrollState.animateScrollToItem(interviewMessages.size - 1)
        }
    }

    val presetSuggestions = listOf(
        "What should I learn next?" to "Based on my current skills, projects, and Target Destination ($targetCareer), what should I learn next and why?",
        "Which project should I build?" to "Which concrete portfolio project will raise my readiness for $targetCareer most effectively right now?",
        "What gaps block me most?" to "Which missing skills or project gaps block me most from reaching $targetCareer right now?",
        "How can I improve my resume?" to "How should I position my projects and skills on my technical resume for $targetCareer?",
        "How should I prepare for interviews?" to "Give me a focused interview preparation checklist for $targetCareer."
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = {
                        if (!viewModel.navigateBack()) viewModel.setScreen(Screen.Landing)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardWhite, CircleShape)
                        .border(1.dp, BorderHairline, CircleShape)
                        .testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimaryInk
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (chatMode == ChatMode.ADVISOR) "ASK HORIZON" else "MOCK INTERVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AccentMutedBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "• HORIZON AI",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = StatusPositive,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = "Target: $targetCareer • ${readiness.overallScore}/100",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = {
                    if (chatMode == ChatMode.ADVISOR) viewModel.clearChat() else viewModel.resetMockInterview()
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(CardWhite, CircleShape)
                    .border(1.dp, BorderHairline, CircleShape)
                    .testTag("chat_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = "Reset Session",
                    tint = TextPrimaryInk
                )
            }
        }

        // Mode Switcher: Advisor Chat | Mock Interview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceSecondary, RoundedCornerShape(14.dp))
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ChatMode.entries.forEach { mode ->
                val selected = chatMode == mode
                Button(
                    onClick = { viewModel.setChatMode(mode) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) AccentMutedBlue else Color.Transparent,
                        contentColor = if (selected) Color.White else TextSecondaryMutedSlate
                    ),
                    elevation = null,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chat_mode_${mode.name.lowercase()}")
                ) {
                    Text(mode.label, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

        // L09/L10/L11 Compact Usage Meter & Gateway Status Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceSecondary)
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("chat_usage_meter_strip"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusText = when {
                aiUsage.cooldownSecondsRemaining > 0 -> "Cooling down (${aiUsage.cooldownSecondsRemaining}s)"
                systemReadiness.aiCircuitState != com.example.core.CircuitState.CLOSED ->
                    "Reconnecting shortly"
                !systemReadiness.isOnline -> "Offline Mode"
                else -> "AI Advisor Ready"
            }
            val statusColor = when {
                aiUsage.cooldownSecondsRemaining > 0 ||
                    systemReadiness.aiCircuitState != com.example.core.CircuitState.CLOSED -> StatusError
                !systemReadiness.isOnline -> TextSecondaryMutedSlate
                else -> StatusPositive
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = statusColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val usageLabel = if (aiUsage.cacheHitsToday > 0) {
                "Daily: ${aiUsage.callsToday}/${aiUsage.dailyCallLimit} • ${aiUsage.cacheHitsToday} instant"
            } else {
                "Daily: ${aiUsage.callsToday}/${aiUsage.dailyCallLimit}"
            }
            Text(
                text = usageLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryMutedSlate,
                maxLines = 1,
                softWrap = false
            )
        }

        // Error Banner + Offline Counselor Fallback Option
        if (!aiErrorMessage.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AiErrorBanner(
                    message = aiErrorMessage,
                    onDismiss = { viewModel.clearAiError() }
                )
                if (chatMode == ChatMode.ADVISOR) {
                    OutlinedButton(
                        onClick = { viewModel.appendOfflineCounselorGuidance("") },
                        border = BorderStroke(1.dp, AccentMutedBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Show Offline Baseline Guidance", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (chatMode == ChatMode.ADVISOR) {
            if (messages.size <= 1) {
                var showStarterPrompts by remember { mutableStateOf(false) }
                com.example.ui.components.ExpandableDetailSection(
                    title = "Suggested questions to ask",
                    expanded = showStarterPrompts,
                    onToggle = { showStarterPrompts = !showStarterPrompts },
                    badgeText = "${presetSuggestions.size}"
                ) {
                    presetSuggestions.forEachIndexed { index, (label, promptText) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardWhite)
                                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                                .clickable { viewModel.sendChatMessage(promptText) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("chat_suggestion_$index"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Explore,
                                contentDescription = null,
                                tint = AccentMutedBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimaryInk
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
            ) {
                LazyColumn(
                    state = advisorScrollState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        ChatBubble(msg = msg)
                    }

                    if (isLoading && messages.lastOrNull()?.message?.isBlank() != true) {
                        item {
                            StreamingProgressRow("Generating response...")
                        }
                    }
                }
            }

            ComposerRow(
                text = textInput,
                placeholder = "Ask about skills, projects, roles, or resumes...",
                enabled = !isLoading,
                onTextChange = { textInput = it },
                onSend = {
                    viewModel.sendChatMessage(textInput)
                    textInput = ""
                }
            )
        } else {
            // MOCK INTERVIEW MODE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InterviewFocus.entries.forEach { focus ->
                    val selected = interviewFocus == focus
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.startMockInterview(focus) },
                        enabled = !isInterviewLoading,
                        label = { Text(focus.label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardWhite,
                            selectedContainerColor = StatusPositive,
                            labelColor = TextSecondaryMutedSlate,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = !isInterviewLoading,
                            selected = selected,
                            borderColor = BorderHairline,
                            selectedBorderColor = StatusPositive
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                    )
                }
            }

            val candidateAnswersCount = remember(interviewMessages) {
                interviewMessages.count { it.isUser }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
            ) {
                if (interviewMessages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Psychology,
                            contentDescription = null,
                            tint = AccentMutedBlue,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${interviewFocus.label} Drill",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = targetCareer,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = AccentMutedBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.startMockInterview(interviewFocus) },
                            enabled = !isInterviewLoading,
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
                                .testTag("start_mock_interview_button")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Start Mock Interview", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    LazyColumn(
                        state = interviewScrollState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(interviewMessages) { msg ->
                            ChatBubble(msg = msg)
                        }
                        if (isInterviewLoading && interviewMessages.lastOrNull()?.message?.isBlank() != true) {
                            item {
                                StreamingProgressRow("Evaluating answer...")
                            }
                        }
                        interviewEvaluation?.let { eval ->
                            item {
                                InterviewScorecardCard(evaluation = eval)
                            }
                        }
                    }
                }
            }

            if (interviewMessages.isNotEmpty() && interviewEvaluation == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.finishAndGradeInterview() },
                        enabled = candidateAnswersCount >= 2 && !isInterviewLoading,
                        border = BorderStroke(1.dp, if (candidateAnswersCount >= 2) StatusPositive else BorderHairline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("grade_interview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Grading,
                            contentDescription = null,
                            tint = if (candidateAnswersCount >= 2) StatusPositive else DisabledControl,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (candidateAnswersCount >= 2) "End & Grade Interview" else "Answer 2 questions ($candidateAnswersCount/2)",
                            color = if (candidateAnswersCount >= 2) StatusPositive else TextSecondaryMutedSlate,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (interviewMessages.isNotEmpty() && interviewEvaluation == null) {
                ComposerRow(
                    text = textInput,
                    placeholder = "Type your technical answer & trade-offs...",
                    enabled = !isInterviewLoading,
                    onTextChange = { textInput = it },
                    onSend = {
                        viewModel.sendMockInterviewAnswer(textInput)
                        textInput = ""
                    }
                )
            }
        }
    }
}

@Composable
private fun StreamingProgressRow(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = AccentMutedBlue,
            strokeWidth = 2.dp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate
        )
    }
}

@Composable
private fun ComposerRow(
    text: String,
    placeholder: String,
    enabled: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = {
                Text(
                    placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMutedSlate
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = {
                if (text.trim().isNotEmpty() && enabled) onSend()
            }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = TextPrimaryInk,
                unfocusedTextColor = TextPrimaryInk
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = HorizonBodyFont, color = TextPrimaryInk),
            modifier = Modifier
                .weight(1f)
                .testTag("chat_input_field")
        )

        val canSend = text.trim().isNotEmpty() && enabled
        IconButton(
            onClick = {
                if (canSend) onSend()
            },
            enabled = canSend,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (canSend) AccentMutedBlue else SurfaceSecondary)
                .testTag("chat_send_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Send,
                contentDescription = "Send",
                tint = if (canSend) Color.White else DisabledControl
            )
        }
    }
}

@Composable
private fun InterviewScorecardCard(evaluation: InterviewEvaluation) {
    val scoreColor = when {
        evaluation.overallScore >= 75 -> StatusPositive
        evaluation.overallScore >= 55 -> AccentMutedBlue
        else -> StatusError
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(BorderStroke(1.dp, scoreColor.copy(alpha = 0.85f)), RoundedCornerShape(16.dp))
            .padding(16.dp)
            .testTag("mock_interview_scorecard"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "INTERVIEW RUBRIC SCORECARD",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                color = scoreColor
            )
            Text(
                text = "${evaluation.overallScore} / 100",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = scoreColor
            )
        }

        Text(
            text = evaluation.verdictSummary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = TextPrimaryInk
        )

        if (evaluation.strengths.isNotEmpty()) {
            Text("STRENGTHS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StatusPositive)
            evaluation.strengths.forEach { s ->
                Text("✓ $s", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
            }
        }

        if (evaluation.gapsToClose.isNotEmpty()) {
            Text("GAPS TO CLOSE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StatusError)
            evaluation.gapsToClose.forEach { g ->
                Text("• $g", style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceSecondary)
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(10.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "Next Practice Focus: ${evaluation.nextPracticeFocus}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = AccentMutedBlue
            )
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.isUser
    val bubbleShape = if (isUser) {
        RoundedCornerShape(14.dp, 14.dp, 2.dp, 14.dp)
    } else {
        RoundedCornerShape(14.dp, 14.dp, 14.dp, 2.dp)
    }

    val bubbleBg = if (isUser) AccentMutedBlue else CardWhite
    val borderColor = if (isUser) AccentMutedBlue else BorderHairline
    val textColor = if (isUser) Color.White else TextPrimaryInk

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bubbleBg, bubbleShape)
                .border(1.dp, borderColor, bubbleShape)
                .padding(14.dp)
        ) {
            if (!isUser && msg.message.isBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = AccentMutedBlue,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Thinking...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = HorizonBodyFont,
                            color = TextSecondaryMutedSlate
                        )
                    )
                }
            } else {
                Text(
                    text = msg.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = HorizonBodyFont,
                        color = textColor
                    ),
                    lineHeight = 22.sp
                )
            }
        }
    }
}
