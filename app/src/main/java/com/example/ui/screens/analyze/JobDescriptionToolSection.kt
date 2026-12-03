package com.example.ui.screens.analyze

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JobAnalysisReport
import com.example.ui.components.AiErrorBanner
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobDescriptionToolSection(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val jdTitle by viewModel.jdTitleInput.collectAsStateWithLifecycle()
    val jdCompany by viewModel.jdCompanyInput.collectAsStateWithLifecycle()
    val jdText by viewModel.jdTextInput.collectAsStateWithLifecycle()
    val report by viewModel.activeJobAnalysis.collectAsStateWithLifecycle()
    val isLoading by viewModel.isJobAnalysisLoading.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AiErrorBanner(
            message = aiErrorMessage,
            onDismiss = { viewModel.clearAiError() }
        )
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
                Icon(
                    imageVector = Icons.Outlined.WorkOutline,
                    contentDescription = null,
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "JOB DESCRIPTION ANALYZER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            var showJobMetaInputs by remember { mutableStateOf(false) }

            Text(
                text = "Job Match Analyzer",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            com.example.ui.components.ExpandableDetailSection(
                title = "Add job title & company (optional)",
                expanded = showJobMetaInputs,
                onToggle = { showJobMetaInputs = !showJobMetaInputs }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = jdTitle,
                        onValueChange = { viewModel.jdTitleInput.value = it },
                        label = { Text("Job Title") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentMutedBlue,
                            unfocusedBorderColor = BorderHairline,
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite
                        )
                    )

                    OutlinedTextField(
                        value = jdCompany,
                        onValueChange = { viewModel.jdCompanyInput.value = it },
                        label = { Text("Company") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentMutedBlue,
                            unfocusedBorderColor = BorderHairline,
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite
                        )
                    )
                }
            }

            OutlinedTextField(
                value = jdText,
                onValueChange = { viewModel.jdTextInput.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 240.dp)
                    .testTag("jd_text_input"),
                placeholder = {
                    Text(
                        "Paste the full job description (requirements, stack, qualifications)...",
                        color = TextSecondaryMutedSlate
                    )
                },
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMutedBlue,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceSecondary,
                    unfocusedContainerColor = SurfaceSecondary
                )
            )

            Button(
                onClick = { viewModel.runJobDescriptionAnalysis() },
                enabled = jdText.isNotBlank() && !isLoading,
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
                    .testTag("analyze_jd_button")
            ) {
                Text(
                    text = if (isLoading) "Comparing Requirements..." else "Analyze Job Alignment",
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = AccentMutedBlue)
                Text(
                    text = "Extracting required stack & building preparation plan...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMutedSlate
                )
            }
        } else {
            report?.let { analysis ->
                JobDescriptionResultCard(
                    report = analysis,
                    onSaveMissingToProfile = {
                        val added = viewModel.mergeNeededSkillsToProfile(analysis.missingSkills)
                        Toast.makeText(
                            context,
                            if (added > 0) "Saved $added missing skills to your Profile & Roadmap" else "Missing skills already queued in Profile",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onTrackInPipeline = {
                        viewModel.trackJobAnalysisInPipeline(analysis)
                    },
                    onGoToRoadmap = { viewModel.setScreen(Screen.LearningPath) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobDescriptionResultCard(
    report: JobAnalysisReport,
    onSaveMissingToProfile: () -> Unit,
    onTrackInPipeline: () -> Unit,
    onGoToRoadmap: () -> Unit
) {
    val pct = report.alignmentScore.roundToInt()
    val alignColor = when {
        pct >= 75 -> StatusPositive
        pct >= 50 -> AccentMutedBlue
        else -> StatusError
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(18.dp)
            .testTag("jd_result_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.jobTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (report.companyName.isNotBlank()) {
                    Text(
                        text = report.companyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "JOB ALIGNMENT: $pct%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = alignColor,
                maxLines = 1,
                softWrap = false
            )
        }

        if (report.summary.isNotBlank()) {
            Text(
                text = report.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryMutedSlate
            )
        }

        // Skill Checklist Comparison (✓ vs ✕)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "REQUIRED SKILLS CHECKLIST",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                color = AccentMutedBlue
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                report.matchedSkills.forEach { skill ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, StatusPositive), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = "Matched", tint = StatusPositive, modifier = Modifier.size(14.dp))
                        Text(skill, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = StatusPositive)
                    }
                }
                report.missingSkills.forEach { skill ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, StatusError), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Missing", tint = StatusError, modifier = Modifier.size(14.dp))
                        Text(skill, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = StatusError)
                    }
                }
            }
        }

        var showPrepPlan by remember(report) { mutableStateOf(false) }

        if (report.preferredSkills.isNotEmpty() || report.experienceExpectation.isNotBlank()) {
            Text(
                text = "Experience Level: ${report.experienceExpectation}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )
            if (report.preferredSkills.isNotEmpty()) {
                Text(
                    text = "Bonus / Preferred: ${report.preferredSkills.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }
        }

        // PREPARE FOR THIS ROLE (Expandable)
        if (report.prepPlan.isNotEmpty()) {
            com.example.ui.components.ExpandableDetailSection(
                title = "Step-by-step preparation plan",
                expanded = showPrepPlan,
                onToggle = { showPrepPlan = !showPrepPlan },
                badgeText = "${report.prepPlan.size} steps"
            ) {
                report.prepPlan.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = TextPrimaryInk
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (report.missingSkills.isNotEmpty()) {
                OutlinedButton(
                    onClick = onSaveMissingToProfile,
                    border = BorderStroke(1.dp, StatusError),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, tint = StatusError, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Queue Gaps", color = StatusError, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Button(
                onClick = onGoToRoadmap,
                colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Open Roadmap", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        OutlinedButton(
            onClick = onTrackInPipeline,
            border = BorderStroke(1.dp, StatusPositive),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("jd_track_pipeline_button")
        ) {
            Icon(Icons.Outlined.TrackChanges, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Track in Application Pipeline",
                color = StatusPositive,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
