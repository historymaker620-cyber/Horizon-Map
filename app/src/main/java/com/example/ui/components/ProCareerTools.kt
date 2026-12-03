package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WeeklyHorizonUpdateCard(
    update: WeeklyHorizonUpdate,
    hasPro: Boolean,
    onUnlockPro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().testTag("weekly_horizon_update_card"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Timeline, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(18.dp))
                Text(
                    text = "WEEKLY HORIZON UPDATE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                    color = StatusPositive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = update.periodLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                color = TextSecondaryMutedSlate,
                maxLines = 1,
                softWrap = false
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeeklyStatChip(
                label = "Readiness",
                value = if (update.readinessDelta >= 0) "+${update.readinessDelta} pts" else "${update.readinessDelta} pts",
                accent = if (update.readinessDelta > 0) StatusPositive else AccentMutedBlue,
                modifier = Modifier.weight(1f)
            )
            WeeklyStatChip(
                label = "Skills",
                value = "+${update.skillsDelta}",
                accent = AccentMutedBlue,
                modifier = Modifier.weight(1f)
            )
            WeeklyStatChip(
                label = "Steps",
                value = "+${update.completedStepsDelta}",
                accent = StatusPositive,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = update.milestoneHighlight,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = TextPrimaryInk
        )
        Text(
            text = "Focus Priority: ${update.nextPriority}",
            style = MaterialTheme.typography.labelSmall,
            color = AccentMutedBlue
        )
    }
}

@Composable
private fun WeeklyStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSecondary)
            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = TextSecondaryMutedSlate)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = accent)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareCareersToolSection(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val roleA by viewModel.compareRoleA.collectAsStateWithLifecycle()
    val roleB by viewModel.compareRoleB.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val report by viewModel.careerComparisonReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isComparisonLoading.collectAsStateWithLifecycle()
    val roleSuggestions = remember {
        PresetRoles.allCareerDestinationTitles().take(12)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                Text(
                    text = "COMPARE CAREERS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "Compare Two Career Roles",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            OutlinedTextField(
                value = roleA,
                onValueChange = { viewModel.compareRoleA.value = it },
                label = { Text("First Career Role") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMutedBlue,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceSecondary,
                    unfocusedContainerColor = SurfaceSecondary,
                    focusedTextColor = TextPrimaryInk,
                    unfocusedTextColor = TextPrimaryInk
                ),
                modifier = Modifier.fillMaxWidth().testTag("compare_role_a_input")
            )

            OutlinedTextField(
                value = roleB,
                onValueChange = { viewModel.compareRoleB.value = it },
                label = { Text("Second Career Role") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMutedBlue,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceSecondary,
                    unfocusedContainerColor = SurfaceSecondary,
                    focusedTextColor = TextPrimaryInk,
                    unfocusedTextColor = TextPrimaryInk
                ),
                modifier = Modifier.fillMaxWidth().testTag("compare_role_b_input")
            )

            var showRoleSuggestions by remember { mutableStateOf(false) }
            ExpandableDetailSection(
                title = "Quick-pick a second role",
                expanded = showRoleSuggestions,
                onToggle = { showRoleSuggestions = !showRoleSuggestions }
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    roleSuggestions.take(6).forEach { suggestion ->
                        SuggestionChip(
                            onClick = {
                                viewModel.compareRoleB.value = suggestion
                                showRoleSuggestions = false
                            },
                            label = { Text(suggestion, maxLines = 1, style = MaterialTheme.typography.labelMedium, color = TextPrimaryInk) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, BorderHairline)
                        )
                    }
                }
            }

            Button(
                onClick = { viewModel.runCareerComparison() },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White,
                    disabledContainerColor = DisabledControl,
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("run_compare_careers_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isLoading) "Comparing Paths..." else "Compare Side-by-Side",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        report?.let { comp ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (comp.usedAi) "GEMINI COMPARISON INSIGHT" else "BENCHMARK COMPARISON",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive
                )
                Text(
                    text = comp.recommendationSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = TextPrimaryInk
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompareRoleMiniCard(
                        summary = comp.roleA,
                        isActiveGoal = comp.roleA.roleTitle.equals(targetCareer, ignoreCase = true),
                        modifier = Modifier.weight(1f)
                    )
                    CompareRoleMiniCard(
                        summary = comp.roleB,
                        isActiveGoal = comp.roleB.roleTitle.equals(targetCareer, ignoreCase = true),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (comp.sharedFoundationSkills.isNotEmpty()) {
                    Text(
                        text = "Shared Foundation Skills: ${comp.sharedFoundationSkills.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentMutedBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareRoleMiniCard(
    summary: CareerComparisonRoleSummary,
    isActiveGoal: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSecondary)
            .border(BorderStroke(1.dp, if (isActiveGoal) AccentMutedBlue else BorderHairline), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            summary.roleTitle,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "${summary.alignmentScore}% Match",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = StatusPositive,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "Difficulty: ${summary.transitionDifficulty}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryMutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "Prep: ${summary.estimatedPrepRange}",
            style = MaterialTheme.typography.labelSmall,
            color = AccentMutedBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Missing: ${summary.missingSkills.take(3).joinToString(", ").ifBlank { "None" }}",
            style = MaterialTheme.typography.bodySmall,
            color = if (summary.missingSkills.isEmpty()) StatusPositive else StatusError,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ApplicationReadinessDialog(
    check: ApplicationReadinessCheck?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onOpenRoadmap: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(18.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("application_readiness_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(20.dp))
                Text(
                    text = "AM I READY TO APPLY?",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = AccentMutedBlue
                )
            }

            if (isLoading || check == null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = AccentMutedBlue, trackColor = SurfaceSecondary, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Evaluating skills, projects & alignment...", color = TextPrimaryInk)
                }
            } else {
                val isReady = check.verdict == ApplicationReadinessVerdict.READY_TO_APPLY
                val verdictColor = if (isReady) StatusPositive else AccentMutedBlue

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.5.dp, verdictColor), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(check.verdict.label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = verdictColor)
                        Text(
                            text = "${check.targetLabel} • Internal Indicator ${check.readinessScore}/100",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimaryInk
                        )
                    }
                }

                Text(check.summary, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), color = TextSecondaryMutedSlate)

                ReadinessSignalRow(label = "Strongest Proof Area", value = check.strongestArea, color = StatusPositive)
                ReadinessSignalRow(label = "Biggest Remaining Gap", value = check.biggestGap, color = StatusError)
                ReadinessSignalRow(label = "Next Recommended Action", value = check.nextRecommendedAction, color = AccentMutedBlue)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenRoadmap()
                        },
                        border = BorderStroke(1.dp, BorderHairline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Open Roadmap", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Done", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadinessSignalRow(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSecondary)
            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = color)
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalSimulatorDialog(
    targetCareer: String,
    candidateSkills: List<String>,
    selectedSkills: List<String>,
    result: GoalSimulationResult?,
    onToggleSkill: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(18.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("goal_simulator_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Psychology, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(20.dp))
                Text(
                    text = "CAREER GOAL SIMULATOR",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = AccentMutedBlue
                )
            }

            Text(
                text = "Target: $targetCareer",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                candidateSkills.take(10).forEach { skill ->
                    val chosen = selectedSkills.any { it.equals(skill, ignoreCase = true) }
                    FilterChip(
                        selected = chosen,
                        onClick = { onToggleSkill(skill) },
                        label = { Text(skill) },
                        leadingIcon = if (chosen) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceSecondary,
                            selectedContainerColor = AccentMutedBlue,
                            labelColor = TextPrimaryInk,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = chosen,
                            borderColor = BorderHairline,
                            selectedBorderColor = AccentMutedBlue
                        )
                    )
                }
            }

            result?.let { sim ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Projected Readiness: ${sim.currentReadinessScore} → ${sim.projectedReadinessScore} / 100 (+${sim.readinessDelta} pts)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive
                    )
                    Text(
                        text = "Technical Stack Score: ${sim.currentTechnicalSkillsPct}% → ${sim.projectedTechnicalSkillsPct}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimaryInk
                    )
                    Text(
                        text = "Matching Market Oasis Roles (45%+ overlap): ${sim.matchingOasisRolesCountBefore} → ${sim.matchingOasisRolesCountAfter}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentMutedBlue
                    )
                    Text(
                        text = "Projected Next Priority: ${sim.unlockedNextMilestone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Close Simulator", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ProgressTimelineCard(
    snapshots: List<ProgressSnapshot>,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("MMM d", Locale.US) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "CAREER PROGRESS TIMELINE",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
            color = AccentMutedBlue
        )

        if (snapshots.isEmpty()) {
            Text(
                text = "Checkpoints appear as you progress.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
        } else {
            snapshots.take(5).forEach { snap ->
                val dateLabel = if (snap.recordedAtMillis > 0L) formatter.format(Date(snap.recordedAtMillis)) else "Recent"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            snap.note.ifBlank { "Milestone Snapshot" },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "$dateLabel • ${snap.skillsCount} skills • ${snap.completedProjectsCount} projects",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryMutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        "${snap.readinessScore}/100",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
