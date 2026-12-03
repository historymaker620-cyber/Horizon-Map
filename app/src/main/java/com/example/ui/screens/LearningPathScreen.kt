package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Course
import com.example.data.PersistentRoadmapNode
import com.example.data.PortfolioProjectSpec
import com.example.data.RoadmapPhase
import com.example.ui.components.CoursePlatformBadge
import com.example.ui.components.CoursePlatformPalette
import com.example.ui.components.ResourceTypeBadge
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.RoadmapViewMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningPathScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val roadmapNodes by viewModel.persistentRoadmap.collectAsStateWithLifecycle()
    val viewMode by viewModel.roadmapViewMode.collectAsStateWithLifecycle()
    val recommendedProjects by viewModel.recommendedProjects.collectAsStateWithLifecycle()
    val completedProjects by viewModel.portfolioProjects.collectAsStateWithLifecycle()

    var projectToLog by remember { mutableStateOf<PortfolioProjectSpec?>(null) }
    var repoUrlInput by remember { mutableStateOf("") }

    val completedCount = roadmapNodes.count { it.isCompleted }
    val progressPct = if (roadmapNodes.isNotEmpty()) completedCount.toFloat() / roadmapNodes.size else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "LEARN → BUILD → PROVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = AccentMutedBlue
                )
                Text(
                    text = "$targetCareer Roadmap",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$completedCount of ${roadmapNodes.size} milestones done",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(progressPct * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                LinearProgressIndicator(
                    progress = { progressPct },
                    color = StatusPositive,
                    trackColor = SurfaceSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }
        }

        // --- 3-VIEW SELECTOR (Step-by-Step | Overview | Map) ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite, RoundedCornerShape(14.dp))
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RoadmapViewMode.entries.forEach { mode ->
                    val selected = viewMode == mode
                    Button(
                        onClick = { viewModel.setRoadmapViewMode(mode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) AccentMutedBlue else Color.Transparent,
                            contentColor = if (selected) Color.White else TextSecondaryMutedSlate
                        ),
                        elevation = null,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("roadmap_view_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                letterSpacing = 0.sp
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // --- ROADMAP NODES ACCORDING TO VIEW MODE ---
        when (viewMode) {
            RoadmapViewMode.STEP_BY_STEP -> {
                items(roadmapNodes, key = { it.id }) { node ->
                    DetailedRoadmapNodeCard(
                        node = node,
                        onToggleComplete = { viewModel.toggleRoadmapNodeCompletion(node.id) },
                        onOpenCoursePath = { course -> viewModel.selectCourseForPath(course) },
                        onOpenCourseWeb = { course ->
                            com.example.core.SafeUrlValidator.openHttpsUrl(context, course.url)
                        }
                    )
                }
            }

            RoadmapViewMode.OVERVIEW -> {
                items(roadmapNodes, key = { it.id }) { node ->
                    OverviewRoadmapRow(
                        node = node,
                        onToggleComplete = { viewModel.toggleRoadmapNodeCompletion(node.id) }
                    )
                }
            }

            RoadmapViewMode.MAP -> {
                itemsIndexed(roadmapNodes, key = { _, node -> node.id }) { idx, node ->
                    MapJourneyNode(
                        node = node,
                        index = idx,
                        isLast = idx == roadmapNodes.lastIndex,
                        onToggleComplete = { viewModel.toggleRoadmapNodeCompletion(node.id) }
                    )
                }
            }
        }

        // --- RECOMMENDED PORTFOLIO PROJECTS (BUILD -> PROVE) ---
        item {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Architecture,
                    contentDescription = "Portfolio Projects",
                    tint = StatusPositive,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "PORTFOLIO PROOF PROJECTS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(recommendedProjects, key = { it.id }) { spec ->
            PortfolioSpecCard(
                spec = spec,
                onLogBuilt = {
                    repoUrlInput = ""
                    projectToLog = spec
                }
            )
        }

        if (completedProjects.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .saharaCardSurface(RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "COMPLETED PORTFOLIO PROOF (${completedProjects.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive
                    )
                    completedProjects.forEach { proj ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✓ ${proj.title}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = proj.difficulty,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryMutedSlate,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    projectToLog?.let { spec ->
        AlertDialog(
            onDismissRequest = { projectToLog = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "Record Completed Project",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive
                    )
                    Text(
                        text = "Logging this project adds ${spec.skillsDemonstrated.take(3).joinToString(", ")} proof to your Firestore profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate
                    )
                    OutlinedTextField(
                        value = repoUrlInput,
                        onValueChange = { repoUrlInput = it },
                        label = { Text("GitHub Repo or Demo URL (optional)") },
                        placeholder = { Text("https://github.com/...", color = TextSecondaryMutedSlate) },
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCompletedPortfolioProject(
                            spec = spec,
                            repoUrl = repoUrlInput
                        )
                        projectToLog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("confirm_log_project_button")
                ) {
                    Text("Save Project Proof", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { projectToLog = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel", color = TextSecondaryMutedSlate)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailedRoadmapNodeCard(
    node: PersistentRoadmapNode,
    onToggleComplete: () -> Unit,
    onOpenCoursePath: (Course) -> Unit,
    onOpenCourseWeb: (Course) -> Unit
) {
    val phaseColor = when (node.phase) {
        RoadmapPhase.LEARN -> AccentMutedBlue
        RoadmapPhase.BUILD -> StatusPositive
        RoadmapPhase.PROVE -> TextPrimaryInk
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP ${node.stepNumber}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextSecondaryMutedSlate,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "• ${node.phase.label}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = phaseColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = node.estimatedEffort,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate,
                maxLines = 1,
                softWrap = false
            )
        }

        Text(
            text = node.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk
        )

        Text(
            text = node.goal,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate
        )

        var showResources by remember(node.id) {
            mutableStateOf(false)
        }

        if (node.requiredSkills.isNotEmpty() || node.resources.isNotEmpty()) {
            com.example.ui.components.ExpandableDetailSection(
                title = "Skills & learning resources",
                expanded = showResources,
                onToggle = { showResources = !showResources },
                badgeText = if (node.resources.isNotEmpty()) "${node.resources.size}" else "${node.requiredSkills.size} skills"
            ) {
                if (node.requiredSkills.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        node.requiredSkills.forEach { skill ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CardWhite)
                                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = skill,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimaryInk
                                )
                            }
                        }
                    }
                }

                if (node.resources.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        node.resources.take(2).forEach { resource ->
                            val brandStyle = CoursePlatformPalette.themedStyleFor(resource.platform)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardWhite)
                                    .border(
                                        BorderStroke(1.dp, brandStyle.borderColor.copy(alpha = 0.85f)),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlowRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CoursePlatformBadge(platform = resource.platform)
                                        ResourceTypeBadge(resourceType = resource.resourceType)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Star,
                                            contentDescription = "Rating ${resource.rating}",
                                            tint = brandStyle.accent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${resource.rating}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.sp
                                            ),
                                            color = TextPrimaryInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Text(
                                    text = resource.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimaryInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenCoursePath(resource) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AccentMutedBlue,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.PlayArrow,
                                            contentDescription = "Open syllabus",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Syllabus",
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenCourseWeb(resource) },
                                        border = BorderStroke(1.dp, BorderHairline),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Outlined.OpenInNew,
                                            contentDescription = "Open web",
                                            tint = TextPrimaryInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Open",
                                            color = TextPrimaryInk,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onToggleComplete,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (node.isCompleted) SurfaceSecondary else AccentMutedBlue,
                contentColor = if (node.isCompleted) StatusPositive else Color.White
            ),
            border = if (node.isCompleted) BorderStroke(1.5.dp, StatusPositive) else null,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("roadmap_toggle_${node.stepNumber}")
        ) {
            Icon(
                imageVector = if (node.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (node.isCompleted) "Completed (Tap to Undo)" else "Mark Step Complete",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OverviewRoadmapRow(
    node: PersistentRoadmapNode,
    onToggleComplete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggleComplete() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (node.isCompleted) StatusPositive else if (node.isUnlocked) AccentMutedBlue else SurfaceSecondary)
                .border(
                    BorderStroke(1.dp, if (node.isCompleted || node.isUnlocked) Color.Transparent else BorderHairline),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (node.isCompleted) {
                Icon(Icons.Outlined.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
            } else {
                Text(
                    text = "${node.stepNumber}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (node.isUnlocked) Color.White else TextSecondaryMutedSlate
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "${node.phase.label} • ${node.estimatedEffort}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = AccentMutedBlue
            )
            Text(
                text = node.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = if (node.isCompleted) "DONE" else if (node.isUnlocked) "ACTIVE" else "NEXT",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (node.isCompleted) StatusPositive else if (node.isUnlocked) AccentMutedBlue else TextSecondaryMutedSlate
        )
    }
}

@Composable
private fun MapJourneyNode(
    node: PersistentRoadmapNode,
    index: Int,
    isLast: Boolean,
    onToggleComplete: () -> Unit
) {
    val alignment = when (index % 3) {
        0 -> Alignment.CenterHorizontally
        1 -> Alignment.Start
        else -> Alignment.End
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = alignment
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { onToggleComplete() }
        ) {
            val bg = when {
                node.isCompleted -> StatusPositive
                node.isUnlocked -> AccentMutedBlue
                else -> CardWhite
            }
            val border = when {
                node.isCompleted -> StatusPositive.copy(alpha = 0.85f)
                node.isUnlocked -> AccentMutedBlue.copy(alpha = 0.90f)
                else -> BorderHairline
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .border(BorderStroke(2.dp, border), CircleShape)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                when {
                    node.isCompleted -> Icon(Icons.Outlined.Check, contentDescription = "Done", tint = Color.White)
                    node.isUnlocked -> Text("${node.stepNumber}", fontWeight = FontWeight.SemiBold, color = Color.White)
                    else -> Icon(Icons.Outlined.Lock, contentDescription = "Upcoming", tint = DisabledControl)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${node.phase.label}: ${node.title}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (node.isCompleted) StatusPositive else TextPrimaryInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 180.dp)
            )
        }

        if (!isLast) {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .width(2.dp)
                    .height(34.dp)
                    .background(if (node.isCompleted) StatusPositive else BorderHairline)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PortfolioSpecCard(
    spec: PortfolioProjectSpec,
    onLogBuilt: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Code, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(16.dp))
                Text(
                    text = spec.difficulty.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "+${spec.readinessBoostPoints} Readiness Lift",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AccentMutedBlue,
                maxLines = 1,
                softWrap = false
            )
        }

        Text(
            text = spec.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk
        )

        Text(
            text = spec.summary,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
            color = TextSecondaryMutedSlate
        )

        var showProjectDetails by remember(spec.id) { mutableStateOf(false) }

        com.example.ui.components.ExpandableDetailSection(
            title = "Project deliverables & skills",
            expanded = showProjectDetails,
            onToggle = { showProjectDetails = !showProjectDetails },
            badgeText = "${spec.deliverables.size} items"
        ) {
            Text(
                text = "Why it matters: ${spec.whyThisProject}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = TextPrimaryInk
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                spec.skillsDemonstrated.forEach { skill ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CardWhite)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = skill, style = MaterialTheme.typography.labelMedium, color = AccentMutedBlue)
                    }
                }
            }

            Text(
                text = "Deliverables: ${spec.deliverables.joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
        }

        Button(
            onClick = onLogBuilt,
            colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("log_project_${spec.id}")
        ) {
            Text("Mark Project Completed", fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}
