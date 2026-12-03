package com.example.ui.screens.analyze

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ResumeIntelligenceReport
import com.example.ui.components.AiErrorBanner
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

private const val MAX_PDF_BYTES = 18 * 1024 * 1024

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeIntelligenceToolSection(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val resumeInput by viewModel.resumeInput.collectAsStateWithLifecycle()
    val resumeReport by viewModel.resumeReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isResumeLoading.collectAsStateWithLifecycle()
    val selectedPdfFileName by viewModel.selectedPdfFileName.collectAsStateWithLifecycle()
    val bulletRewrites by viewModel.bulletRewrites.collectAsStateWithLifecycle()
    val isBulletRewriting by viewModel.isBulletRewriting.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()

    var draftBulletInput by remember { mutableStateOf("") }
    var jdHintInput by remember { mutableStateOf("") }
    var showBulletRewriter by remember { mutableStateOf(false) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            var fileName = "resume.pdf"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) fileName = cursor.getString(idx) ?: fileName
                }
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            when {
                bytes == null || bytes.isEmpty() -> {
                    Toast.makeText(context, "Selected PDF is empty or unreadable.", Toast.LENGTH_SHORT).show()
                }
                bytes.size > MAX_PDF_BYTES -> {
                    Toast.makeText(context, "PDF exceeds 18 MB inline limit. Please select a smaller resume PDF.", Toast.LENGTH_LONG).show()
                }
                else -> {
                    viewModel.analyzeResumePdf(bytes, fileName)
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, e.localizedMessage ?: "Failed to read PDF file.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AiErrorBanner(
            message = aiErrorMessage,
            onDismiss = { viewModel.clearAiError() }
        )

        // Input Card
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
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "RESUME INTELLIGENCE",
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

            Text(
                text = "Resume Analysis",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            OutlinedButton(
                onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                enabled = !isLoading,
                border = BorderStroke(1.dp, StatusPositive),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pick_resume_pdf_button")
            ) {
                Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (selectedPdfFileName.isNullOrBlank()) "Upload Resume PDF (≤ 18 MB)" else "PDF: $selectedPdfFileName (Replace)",
                    color = StatusPositive,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedTextField(
                value = resumeInput,
                onValueChange = { viewModel.resumeInput.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp, max = 230.dp)
                    .testTag("resume_report_input"),
                placeholder = {
                    Text(
                        "Or paste experience, projects, tools, and education here...",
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
                onClick = { viewModel.runResumeAnalysis(resumeInput) },
                enabled = resumeInput.isNotBlank() && !isLoading,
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
                    .testTag("run_resume_report_button")
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isLoading) "Analyzing Resume..." else "Analyze Pasted Resume Text",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Collapsible Role-Tailored Resume Bullet Rewriter
        com.example.ui.components.ExpandableDetailSection(
            title = "Improve a resume bullet point",
            expanded = showBulletRewriter,
            onToggle = { showBulletRewriter = !showBulletRewriter },
            leadingIcon = Icons.Outlined.EditNote,
            badgeText = if (bulletRewrites.isNotEmpty()) "${bulletRewrites.size} ready" else "Tool"
        ) {
            OutlinedTextField(
                value = draftBulletInput,
                onValueChange = { draftBulletInput = it },
                label = { Text("Draft Resume Bullet") },
                placeholder = { Text("e.g. Built a backend API using Python and SQL for internal dashboard") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bullet_rewriter_input"),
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
                value = jdHintInput,
                onValueChange = { jdHintInput = it },
                label = { Text("Optional Job Description Focus") },
                placeholder = { Text("e.g. Low-latency FastAPI microservices, observability, CI/CD") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMutedBlue,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite
                )
            )
            Button(
                onClick = { viewModel.rewriteResumeBullets(draftBulletInput, jdHintInput) },
                enabled = draftBulletInput.isNotBlank() && !isBulletRewriting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White,
                    disabledContainerColor = DisabledControl,
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("rewrite_bullet_button")
            ) {
                Text(
                    text = if (isBulletRewriting) "Rewriting Bullets..." else "Rewrite for $targetCareer",
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (bulletRewrites.isNotEmpty()) {
                HorizontalDivider(color = BorderHairline)
                bulletRewrites.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardWhite)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.focusAngle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AccentMutedBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(item.tailoredBullet))
                                    Toast.makeText(context, "Bullet copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy tailored bullet",
                                    tint = StatusPositive,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = item.tailoredBullet,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimaryInk
                        )
                        if (item.whyStronger.isNotBlank()) {
                            Text(
                                text = item.whyStronger,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryMutedSlate
                            )
                        }
                    }
                }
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
                    text = "Extracting credentials, projects, strengths, and role gaps...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMutedSlate
                )
            }
        } else {
            resumeReport?.let { report ->
                ResumeReportResultsView(
                    report = report,
                    onApplyExtractedSkills = {
                        val added = viewModel.applyExtractedResumeSkills(report.extractedSkills)
                        Toast.makeText(
                            context,
                            if (added > 0) "Added $added skills to your Explorer Profile" else "All extracted skills are already in your Profile",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onOpenRoadmap = { viewModel.setScreen(Screen.LearningPath) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResumeReportResultsView(
    report: ResumeIntelligenceReport,
    onApplyExtractedSkills: () -> Unit,
    onOpenRoadmap: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Extracted Profile Snapshot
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
                    text = "EXTRACTED CREDENTIALS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = StatusPositive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (report.usedAi) "GEMINI INTELLIGENCE" else "STRUCTURED PARSER",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (report.extractedSkills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.extractedSkills.forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceSecondary)
                                .border(BorderStroke(1.dp, StatusPositive), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = StatusPositive
                            )
                        }
                    }
                }
            }

            Text(
                text = "Experience Signal: ${report.extractedExperience}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimaryInk
            )
            Text(
                text = "Education: ${report.extractedEducation}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
            if (report.extractedTools.isNotEmpty()) {
                Text(
                    text = "Tools & Stack: ${report.extractedTools.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }
            if (report.extractedProjects.isNotEmpty()) {
                Text(
                    text = "Detected Projects: ${report.extractedProjects.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }

            OutlinedButton(
                onClick = onApplyExtractedSkills,
                border = BorderStroke(1.dp, StatusPositive),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sync Extracted Skills to Profile", color = StatusPositive, fontWeight = FontWeight.SemiBold)
            }
        }

        // 2. Strengths & Missing Career Skills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "STRENGTHS & TARGET GAPS (${report.targetCareer.uppercase()})",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                color = AccentMutedBlue
            )
            report.currentStrengths.forEach { strength ->
                Text("✓ $strength", style = MaterialTheme.typography.bodyMedium, color = StatusPositive)
            }

            if (report.missingCareerSkills.isNotEmpty()) {
                HorizontalDivider(color = BorderHairline)
                Text(
                    text = "Missing Skills for ${report.targetCareer}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusError
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.missingCareerSkills.forEach { gap ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceSecondary)
                                .border(BorderStroke(1.dp, StatusError), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(gap, style = MaterialTheme.typography.bodySmall, color = StatusError)
                        }
                    }
                }
            }
        }

        // 3. Best Matching Careers
        if (report.bestMatchingCareers.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "BEST MATCHING CAREERS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                    color = AccentMutedBlue
                )
                report.bestMatchingCareers.take(3).forEach { match ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = match.roleTitle,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${match.alignmentScore}% alignment • ${match.transitionDifficulty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusPositive,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (match.roleTitle.equals(report.targetCareer, ignoreCase = true)) {
                            Text(
                                text = "Current Focus",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                color = AccentMutedBlue,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 4. Resume Improvements & Portfolio Gaps (Expandable details)
        var showUpgrades by remember(report) { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "NEXT RECOMMENDED ACTION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                color = AccentMutedBlue
            )
            report.resumeImprovements.firstOrNull()?.let { topTip ->
                Text("• $topTip", style = MaterialTheme.typography.bodyMedium, color = TextPrimaryInk)
            }

            com.example.ui.components.ExpandableDetailSection(
                title = "View all resume & portfolio upgrades",
                expanded = showUpgrades,
                onToggle = { showUpgrades = !showUpgrades },
                badgeText = "${report.resumeImprovements.size + report.portfolioGaps.size}"
            ) {
                report.resumeImprovements.drop(1).forEach { tip ->
                    Text("• $tip", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                }
                if (report.portfolioGaps.isNotEmpty()) {
                    HorizontalDivider(color = BorderHairline)
                    Text(
                        text = "Portfolio Gaps Detected",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondaryMutedSlate
                    )
                    report.portfolioGaps.forEach { gap ->
                        Text("• $gap", style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
                    }
                }
                if (report.suggestedNextProjects.isNotEmpty()) {
                    HorizontalDivider(color = BorderHairline)
                    report.suggestedNextProjects.take(2).forEach { proj ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardWhite)
                                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Build, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(16.dp))
                            Column {
                                Text(proj.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)
                                Text(proj.whyThisProject, style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onOpenRoadmap,
                colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Execute Fixes on Career Roadmap", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
