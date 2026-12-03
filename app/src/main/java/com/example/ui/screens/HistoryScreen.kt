package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HistoryToggleOff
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AnalysisResult
import com.example.data.ApplicationEntry
import com.example.data.ApplicationStage
import com.example.data.JobAnalysisReport
import com.example.ui.components.ActionableEmptyStateCard
import com.example.ui.components.ExpandableDetailSection
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.AnalyzeMode
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryTab(val label: String) {
    CAREER_ANALYSES("Analyses"),
    JOB_AND_RESUME("Reports"),
    APPLICATION_PIPELINE("Pipeline")
}

@Composable
fun HistoryScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    val jobAnalyses by viewModel.jobAnalyses.collectAsStateWithLifecycle()
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val readiness by viewModel.careerReadiness.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(HistoryTab.CAREER_ANALYSES) }
    var stageFilter by remember { mutableStateOf<ApplicationStage?>(null) }
    var showAddAppDialog by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<ApplicationEntry?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = {
                        if (!viewModel.navigateBack()) viewModel.setScreen(Screen.Landing)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardWhite, shape = CircleShape)
                        .border(1.dp, BorderHairline, CircleShape)
                        .testTag("history_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimaryInk
                    )
                }

                Text(
                    text = "Career History",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (activeTab == HistoryTab.CAREER_ANALYSES && history.isNotEmpty()) {
                Text(
                    text = "Clear All",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusError,
                    modifier = Modifier
                        .clickable { viewModel.clearAllHistory() }
                        .padding(8.dp)
                        .testTag("history_clear_all")
                )
            } else if (activeTab == HistoryTab.APPLICATION_PIPELINE) {
                OutlinedButton(
                    onClick = { showAddAppDialog = true },
                    border = BorderStroke(1.dp, StatusPositive),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("add_pipeline_app_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Track Role", color = StatusPositive, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Readiness Progression Timeline Summary
        var showTrendDetails by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Timeline,
                    contentDescription = "Progression Timeline",
                    tint = StatusPositive,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "CAREER PROGRESS SNAPSHOT",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Readiness: ${readiness.overallScore} / 100",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Target goal: ${readiness.targetCareer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${history.size + jobAnalyses.size} saved • ${applications.size} tracked",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (history.isNotEmpty()) {
                val recentRuns = history.take(5).reversed()
                ExpandableDetailSection(
                    title = "View recent score trend",
                    subtitle = "Last ${recentRuns.size} career analyses",
                    expanded = showTrendDetails,
                    onToggle = { showTrendDetails = !showTrendDetails }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        recentRuns.forEach { item ->
                            val scoreVal = if (item.readinessScore > 0.0) item.readinessScore.toInt() else item.matchPercentage.toInt()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceSecondary)
                                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(8.dp))
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$scoreVal%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (scoreVal >= 65) StatusPositive else AccentMutedBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sub-Tab Selector (Analyses | Reports | Pipeline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardWhite, RoundedCornerShape(14.dp))
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HistoryTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val count = when (tab) {
                    HistoryTab.CAREER_ANALYSES -> history.size
                    HistoryTab.JOB_AND_RESUME -> jobAnalyses.size
                    HistoryTab.APPLICATION_PIPELINE -> applications.size
                }
                Button(
                    onClick = { activeTab = tab },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) AccentMutedBlue else Color.Transparent,
                        contentColor = if (selected) Color.White else TextSecondaryMutedSlate
                    ),
                    elevation = null,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("history_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = "${tab.label} ($count)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when (activeTab) {
            HistoryTab.CAREER_ANALYSES -> {
                if (history.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ActionableEmptyStateCard(
                            icon = Icons.Outlined.HistoryToggleOff,
                            title = "No career analyses saved yet",
                            description = "Run the Skill Gap Analyst in Analyze to keep your match scores and learning plans here.",
                            actionLabel = "Open Skill Gap Analyst",
                            onAction = {
                                viewModel.openAnalyzeTool(AnalyzeMode.SKILL_GAP)
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(history, key = { it.id.ifBlank { "${it.targetRole}_${it.createdAtMillis}_${it.matchPercentage}" } }) { run ->
                            HistoryExpeditionCard(
                                run = run,
                                onOpen = { viewModel.selectHistoryResult(run) },
                                onDelete = { viewModel.removeHistoryResult(run) }
                            )
                        }
                    }
                }
            }

            HistoryTab.JOB_AND_RESUME -> {
                if (jobAnalyses.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ActionableEmptyStateCard(
                            icon = Icons.Outlined.HistoryToggleOff,
                            title = "No job or resume reports yet",
                            description = "Paste a job posting or upload your resume PDF in Analyze to save role-specific feedback here.",
                            actionLabel = "Match a Job Posting",
                            onAction = { viewModel.openAnalyzeTool(AnalyzeMode.JOB_DESCRIPTION) }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(jobAnalyses, key = { it.id.ifBlank { "${it.jobTitle}_${it.createdAtMillis}" } }) { report ->
                            JobAnalysisHistoryCard(
                                report = report,
                                onOpen = { viewModel.selectJobAnalysisFromHistory(report) },
                                onDelete = { viewModel.removeJobAnalysis(report.id) }
                            )
                        }
                    }
                }
            }

            HistoryTab.APPLICATION_PIPELINE -> {
                val filteredApps = remember(applications, stageFilter) {
                    if (stageFilter == null) applications else applications.filter { it.stage == stageFilter }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Stage Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = stageFilter == null,
                            onClick = { stageFilter = null },
                            label = { Text("All (${applications.size})", fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardWhite,
                                selectedContainerColor = AccentMutedBlue,
                                labelColor = TextSecondaryMutedSlate,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = stageFilter == null,
                                borderColor = BorderHairline,
                                selectedBorderColor = AccentMutedBlue
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        )
                        ApplicationStage.entries.forEach { st ->
                            val cnt = applications.count { it.stage == st }
                            val selected = stageFilter == st
                            FilterChip(
                                selected = selected,
                                onClick = { stageFilter = if (selected) null else st },
                                label = { Text("${st.label} ($cnt)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CardWhite,
                                    selectedContainerColor = stageColor(st),
                                    labelColor = TextSecondaryMutedSlate,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = BorderHairline,
                                    selectedBorderColor = stageColor(st)
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            )
                        }
                    }

                    if (filteredApps.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            ActionableEmptyStateCard(
                                icon = Icons.Outlined.HistoryToggleOff,
                                title = if (applications.isEmpty()) "No applications tracked yet" else "No roles in ${stageFilter?.label ?: "this"} stage",
                                description = "Save roles from Job Match or add one manually to keep track of interviews and next steps.",
                                actionLabel = "Track New Application",
                                onAction = { showAddAppDialog = true }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 84.dp)
                        ) {
                            items(filteredApps, key = { it.id.ifBlank { "${it.jobTitle}_${it.createdAtMillis}" } }) { entry ->
                                ApplicationPipelineCard(
                                    entry = entry,
                                    onAdvanceStage = { nextStage ->
                                        viewModel.updateApplication(
                                            applicationId = entry.id,
                                            stage = nextStage,
                                            notes = entry.notes,
                                            nextAction = entry.nextAction
                                        )
                                    },
                                    onEdit = { editingApp = entry },
                                    onDelete = { viewModel.deleteApplication(entry.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddAppDialog) {
        ApplicationEditorDialog(
            initialEntry = null,
            onDismiss = { showAddAppDialog = false },
            onSave = { title, company, stage, notes, nextAction ->
                viewModel.addCustomApplication(
                    jobTitle = title,
                    companyName = company,
                    stage = stage,
                    notes = notes,
                    nextAction = nextAction
                )
                showAddAppDialog = false
            }
        )
    }

    editingApp?.let { existing ->
        ApplicationEditorDialog(
            initialEntry = existing,
            onDismiss = { editingApp = null },
            onSave = { _, _, stage, notes, nextAction ->
                viewModel.updateApplication(
                    applicationId = existing.id,
                    stage = stage,
                    notes = notes,
                    nextAction = nextAction
                )
                editingApp = null
            }
        )
    }
}

@Composable
private fun stageColor(stage: ApplicationStage): Color = when (stage) {
    ApplicationStage.TARGETING -> AccentMutedBlue
    ApplicationStage.APPLIED -> AccentMutedBlue
    ApplicationStage.SCREENING -> AccentMutedBlue
    ApplicationStage.INTERVIEW -> StatusPositive
    ApplicationStage.OFFER -> StatusPositive
    ApplicationStage.ARCHIVED -> TextSecondaryMutedSlate
}

@Composable
private fun ApplicationPipelineCard(
    entry: ApplicationEntry,
    onAdvanceStage: (ApplicationStage) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = stageColor(entry.stage)
    val nextStage = entry.stage.nextStage()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(16.dp)
            .testTag("pipeline_card_${entry.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.stage.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = accent
                )
                if (entry.alignmentScore > 0.0) {
                    Text(
                        text = "${entry.alignmentScore.toInt()}% JD Match",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit application", tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete application", tint = TextSecondaryMutedSlate, modifier = Modifier.size(18.dp))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = entry.jobTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )
            if (entry.companyName.isNotBlank()) {
                Text(
                    text = entry.companyName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }
        }

        if (entry.nextAction.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSecondary)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Next Action: ${entry.nextAction}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = AccentMutedBlue
                )
            }
        }

        if (entry.notes.isNotBlank()) {
            Text(
                text = entry.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (nextStage != null) {
            OutlinedButton(
                onClick = { onAdvanceStage(nextStage) },
                border = BorderStroke(1.dp, stageColor(nextStage)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "Move to ${nextStage.label}",
                    color = stageColor(nextStage),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = stageColor(nextStage),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ApplicationEditorDialog(
    initialEntry: ApplicationEntry?,
    onDismiss: () -> Unit,
    onSave: (title: String, company: String, stage: ApplicationStage, notes: String, nextAction: String) -> Unit
) {
    val isEditing = initialEntry != null
    var title by remember(initialEntry) { mutableStateOf(initialEntry?.jobTitle ?: "") }
    var company by remember(initialEntry) { mutableStateOf(initialEntry?.companyName ?: "") }
    var stage by remember(initialEntry) { mutableStateOf(initialEntry?.stage ?: ApplicationStage.TARGETING) }
    var nextAction by remember(initialEntry) { mutableStateOf(initialEntry?.nextAction ?: "") }
    var notes by remember(initialEntry) { mutableStateOf(initialEntry?.notes ?: "") }
    val dialogFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentMutedBlue,
        unfocusedBorderColor = BorderHairline,
        focusedContainerColor = SurfaceSecondary,
        unfocusedContainerColor = SurfaceSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = if (isEditing) "Update Pipeline Entry" else "Track Job Application",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isEditing) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Role Title *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = dialogFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = dialogFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = listOf(title, company).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive
                    )
                }

                Text("Pipeline Stage", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondaryMutedSlate)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ApplicationStage.entries.forEach { st ->
                        val active = stage == st
                        FilterChip(
                            selected = active,
                            onClick = { stage = st },
                            label = { Text(st.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceSecondary,
                                selectedContainerColor = stageColor(st),
                                labelColor = TextSecondaryMutedSlate,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = BorderHairline,
                                selectedBorderColor = stageColor(st)
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = nextAction,
                    onValueChange = { nextAction = it },
                    label = { Text("Next Action") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                    colors = dialogFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Prep Reminders") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                    colors = dialogFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, company, stage, notes, nextAction) },
                enabled = isEditing || title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White,
                    disabledContainerColor = DisabledControl,
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(if (isEditing) "Update" else "Save", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Cancel", color = TextSecondaryMutedSlate)
            }
        }
    )
}

@Composable
private fun HistoryExpeditionCard(
    run: AnalysisResult,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(run.createdAtMillis) {
        val ts = if (run.createdAtMillis > 0L) run.createdAtMillis else System.currentTimeMillis()
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(ts))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpen() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = run.experienceLevel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, letterSpacing = 0.6.sp, fontWeight = FontWeight.SemiBold),
                    color = AccentMutedBlue,
                    maxLines = 1
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "${run.currentRole} → ${run.targetRole}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${run.matchedSkills.size} matched • ${run.missingSkills.size} gaps remaining",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${run.matchPercentage.toInt()}%",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive
                )
                Text(
                    text = "match",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                    color = TextSecondaryMutedSlate
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete analysis",
                    tint = TextSecondaryMutedSlate
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Open report",
                tint = TextSecondaryMutedSlate
            )
        }
    }
}

@Composable
private fun JobAnalysisHistoryCard(
    report: JobAnalysisReport,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(report.createdAtMillis) {
        val ts = if (report.createdAtMillis > 0L) report.createdAtMillis else System.currentTimeMillis()
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(ts))
    }
    val kindLabel = if (report.analysisKind == "resume_report") "RESUME REPORT" else "JOB DESCRIPTION"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpen() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = kindLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
                    color = StatusPositive
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }

            Text(
                text = if (report.companyName.isNotBlank()) "${report.jobTitle} • ${report.companyName}" else report.jobTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${report.matchedSkills.size} matched • ${report.missingSkills.size} gaps identified",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${report.alignmentScore.toInt()}%",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = AccentMutedBlue
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete job report",
                    tint = TextSecondaryMutedSlate
                )
            }
        }
    }
}
