package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ApplicationStage
import com.example.data.HighVacancyRoles
import com.example.data.PresetRoles
import com.example.data.RoadmapPhase
import com.example.ui.components.ExpandableDetailSection
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.AnalyzeMode
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun LandingScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val experienceLevel by viewModel.experienceLevel.collectAsStateWithLifecycle()
    val ownedSkills by viewModel.userProfileSkills.collectAsStateWithLifecycle()
    val completedCourses by viewModel.userProfileCompletedCourses.collectAsStateWithLifecycle()
    val projects by viewModel.portfolioProjects.collectAsStateWithLifecycle()
    val readiness by viewModel.careerReadiness.collectAsStateWithLifecycle()
    val nextBestStep by viewModel.nextBestStep.collectAsStateWithLifecycle()
    val journeyStages by viewModel.journeyStages.collectAsStateWithLifecycle()
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var showReadinessDetails by remember { mutableStateOf(false) }
    var showNextStepDetails by remember { mutableStateOf(false) }
    var showAllMilestones by remember { mutableStateOf(false) }

    val displayName = userName.ifBlank { "Explorer" }
    val isFirstTimeUser = history.isEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. WELCOME + CURRENT GOAL + PRIMARY ACTION ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(18.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isFirstTimeUser) "WELCOME TO ATLAS" else "WELCOME BACK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        ),
                        color = AccentMutedBlue
                    )
                    Text(
                        text = "Hi, $displayName",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = { viewModel.setScreen(Screen.Profile) },
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceSecondary,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("atlas_profile_shortcut")
                ) {
                    Text(
                        text = experienceLevel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        ),
                        color = TextPrimaryInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            Button(
                onClick = { viewModel.openAnalyzeTool(AnalyzeMode.SKILL_GAP) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("atlas_run_skill_gap_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Analytics,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open Skill Gap Analyst",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedButton(
                onClick = { viewModel.setScreen(Screen.LearningPath) },
                border = BorderStroke(1.dp, BorderHairline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("atlas_open_roadmap_cta")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Route,
                    contentDescription = null,
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open $targetCareer Roadmap",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // --- 2. WHERE AM I CURRENTLY? — SIMPLE CAREER PROGRESS OVERVIEW ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Progress: $targetCareer",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val sweep = (readiness.overallScore / 100f).coerceIn(0f, 1f) * 360f
                    val ringColor = when {
                        readiness.overallScore >= 70 -> StatusPositive
                        readiness.overallScore >= 45 -> AccentMutedBlue
                        else -> TextSecondaryMutedSlate
                    }
                    val ringTrackColor = SurfaceSecondary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = ringTrackColor,
                            style = Stroke(width = 9.dp.toPx())
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${readiness.overallScore}%",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimaryInk
                        )
                        Text(
                            text = "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryMutedSlate
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${ownedSkills.size} skills • ${projects.size} projects • ${completedCourses.size} courses",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = StatusPositive
                    )
                    readiness.improvements.firstOrNull()?.let { topTip ->
                        Text(
                            text = "Top boost: ${topTip.title} (${topTip.potentialLift})",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = TextSecondaryMutedSlate
                        )
                    }
                }
            }

            ExpandableDetailSection(
                title = "View 6-area readiness breakdown",
                subtitle = "See skill, project, and portfolio scores",
                expanded = showReadinessDetails,
                onToggle = { showReadinessDetails = !showReadinessDetails },
                badgeText = "${readiness.dimensions.size} areas",
                testTag = "atlas_readiness_expand"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    readiness.dimensions.forEach { dim ->
                        val barColor = when {
                            dim.score >= 70 -> StatusPositive
                            dim.score >= 45 -> AccentMutedBlue
                            else -> TextSecondaryMutedSlate
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dim.label,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${dim.score}%",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = barColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (dim.score / 100f).coerceIn(0f, 1f) },
                                color = barColor,
                                trackColor = CardWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                if (readiness.improvements.isNotEmpty()) {
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        text = "WAYS TO IMPROVE YOUR SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue
                    )
                    readiness.improvements.take(3).forEach { tip ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "• ${tip.title}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimaryInk,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tip.potentialLift,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = StatusPositive
                            )
                        }
                    }
                }
            }
        }

        // --- 3. WHAT SHOULD I DO NEXT? — ONE CLEAR RECOMMENDED ACTION ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Route,
                        contentDescription = "Recommended next step",
                        tint = StatusPositive,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "RECOMMENDED NEXT ACTION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = StatusPositive
                    )
                }

                val phaseColor = when (nextBestStep.phase) {
                    RoadmapPhase.LEARN -> AccentMutedBlue
                    RoadmapPhase.BUILD -> StatusPositive
                    RoadmapPhase.PROVE -> TextPrimaryInk
                }
                Text(
                    text = "• ${nextBestStep.phase.label}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = phaseColor
                )
            }

            Text(
                text = nextBestStep.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )

            Text(
                text = nextBestStep.whyPriority,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = TextSecondaryMutedSlate
            )

            Button(
                onClick = { viewModel.navigateForNextBestStep(nextBestStep) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PositiveButtonContainer,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("atlas_next_best_step_button")
            ) {
                Text(
                    text = if (nextBestStep.actionTarget == "project") "Start Portfolio Build" else "Continue This Step",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Continue",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            ExpandableDetailSection(
                title = "Time estimate & prerequisites",
                expanded = showNextStepDetails,
                onToggle = { showNextStepDetails = !showNextStepDetails },
                badgeText = nextBestStep.estimatedEffort
            ) {
                StepMetadataRow(label = "Estimated Effort", value = nextBestStep.estimatedEffort)
                StepMetadataRow(label = "Prerequisites", value = nextBestStep.prerequisites.joinToString(", "))
                StepMetadataRow(label = "Readiness Lift", value = nextBestStep.expectedReadinessImpact, highlight = true)
            }
        }

        // --- 4. JOURNEY MILESTONES (COMPACT CURRENT STAGE + EXPANDABLE RAIL) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CAREER JOURNEY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { viewModel.setScreen(Screen.LearningPath) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("atlas_open_full_roadmap")
                ) {
                    Text(
                        text = "Full Roadmap →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue,
                        maxLines = 1
                    )
                }
            }

            val currentStage = journeyStages.firstOrNull { it.isCurrent } ?: journeyStages.firstOrNull()
            currentStage?.let { stage ->
                JourneyStageRow(
                    label = stage.label,
                    stateLabel = stage.stateLabel,
                    isDone = stage.isDone,
                    isCurrent = stage.isCurrent
                )
            }

            val completedMilestones = journeyStages.count { it.isDone }
            ExpandableDetailSection(
                title = if (showAllMilestones) "Hide all milestones" else "View all ${journeyStages.size} journey stages",
                expanded = showAllMilestones,
                onToggle = { showAllMilestones = !showAllMilestones },
                badgeText = "$completedMilestones/${journeyStages.size} done"
            ) {
                journeyStages.forEach { stage ->
                    JourneyStageRow(
                        label = stage.label,
                        stateLabel = stage.stateLabel,
                        isDone = stage.isDone,
                        isCurrent = stage.isCurrent
                    )
                }
            }
        }

        // --- 5. EXPLORE MORE TOOLS (SECONDARY SHORTCUTS) ---
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "CAREER TOOLS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                color = AccentMutedBlue
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AtlasQuickCard(
                    icon = Icons.Outlined.Description,
                    title = "Resume Audit",
                    subtitle = "PDF & bullet review",
                    accent = AccentMutedBlue,
                    onClick = { viewModel.openAnalyzeTool(AnalyzeMode.RESUME_ANALYSIS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_resume")
                )
                AtlasQuickCard(
                    icon = Icons.Outlined.WorkOutline,
                    title = "Job Match",
                    subtitle = "Posting skill match",
                    accent = StatusPositive,
                    onClick = { viewModel.openAnalyzeTool(AnalyzeMode.JOB_DESCRIPTION) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_job_match")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AtlasQuickCard(
                    icon = Icons.Outlined.FactCheck,
                    title = "Am I Ready?",
                    subtitle = "Application check",
                    accent = StatusPositive,
                    onClick = { viewModel.runApplicationReadinessCheck() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_apply_ready")
                )
                AtlasQuickCard(
                    icon = Icons.Outlined.Psychology,
                    title = "Goal Simulator",
                    subtitle = "Test skill impact",
                    accent = AccentMutedBlue,
                    onClick = { viewModel.openGoalSimulator() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_simulator")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AtlasQuickCard(
                    icon = Icons.Outlined.TrendingUp,
                    title = "Market Pulse",
                    subtitle = "Live hiring trends & news",
                    accent = AccentMutedBlue,
                    onClick = { viewModel.openMarketSignals() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_signals")
                )
                val activeAppsCount = remember(applications) {
                    applications.count { it.stage != ApplicationStage.ARCHIVED }
                }
                AtlasQuickCard(
                    icon = Icons.Outlined.History,
                    title = "Saved & Pipeline",
                    subtitle = "${history.size} reports • $activeAppsCount jobs",
                    accent = TextPrimaryInk,
                    onClick = { viewModel.setScreen(Screen.History) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("atlas_quick_history")
                )
            }
        }

        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
private fun JourneyStageRow(
    label: String,
    stateLabel: String,
    isDone: Boolean,
    isCurrent: Boolean
) {
    val icon: ImageVector
    val tint: Color
    when {
        isDone -> {
            icon = Icons.Outlined.CheckCircle
            tint = StatusPositive
        }
        isCurrent -> {
            icon = Icons.Outlined.RadioButtonChecked
            tint = AccentMutedBlue
        }
        stateLabel == "NEXT" -> {
            icon = Icons.Outlined.Circle
            tint = AccentMutedBlue
        }
        else -> {
            icon = Icons.Outlined.Lock
            tint = DisabledControl
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCurrent) SurfaceSecondary else CardWhite)
            .border(
                BorderStroke(
                    if (isCurrent) 1.5.dp else 1.dp,
                    if (isCurrent) AccentMutedBlue else BorderHairline
                ),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stateLabel,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isCurrent || isDone) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (isCurrent || isDone) TextPrimaryInk else TextSecondaryMutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = stateLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = if (icon == Icons.Outlined.Lock) TextSecondaryMutedSlate else tint,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun StepMetadataRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate,
            modifier = Modifier.width(108.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = if (highlight) StatusPositive else TextPrimaryInk,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AtlasQuickCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .saharaCardSurface(RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp)
            .defaultMinSize(minHeight = 48.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
