package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CareerReadinessCalculator
import com.example.data.Course
import com.example.ui.components.CoursePlatformBadge
import com.example.ui.components.CoursePlatformPalette
import com.example.ui.components.ResourceTypeBadge
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ResultsScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val result by viewModel.activeResult.collectAsStateWithLifecycle()
    val recommendedProjects by viewModel.recommendedProjects.collectAsStateWithLifecycle()
    val isSkillGapAiRefining by viewModel.isSkillGapAiRefining.collectAsStateWithLifecycle()

    val res = result
    if (res == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active career analysis calculated.", color = TextPrimaryInk)
        }
        return
    }

    val priorityGaps = remember(res.missingSkills, res.targetRole) {
        CareerReadinessCalculator.getSkillPriorityDetails(res.missingSkills, res.targetRole)
    }
    var selectedCourseForOptions by remember { mutableStateOf<Course?>(null) }
    var urlToLoad by remember { mutableStateOf<String?>(null) }
    var showRadarPreview by remember { mutableStateOf(false) }
    var showAllPriorityGaps by remember { mutableStateOf(false) }
    var showAdvisorNotes by remember { mutableStateOf(false) }
    var expandedCourseSkill by remember(res.courses) { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.setScreen(Screen.AnalysisForm) },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to Analyze",
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Back to Analyze",
                    color = AccentMutedBlue,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isSkillGapAiRefining) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = AccentMutedBlue,
                        strokeWidth = 2.dp
                    )
                }
                Text(
                    text = when {
                        isSkillGapAiRefining -> "PERSONALIZING..."
                        res.analysisType.contains("ai", true) || res.fieldNotes.isNotBlank() -> "GEMINI PERSONALIZED"
                        else -> "BENCHMARK ANALYSIS"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Role Map: ${res.targetRole}",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk
            )
            Text(
                text = "FROM ${res.currentRole.uppercase()} • ${res.experienceLevel.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = TextSecondaryMutedSlate
            )
        }

        // 1. Match & Internal Readiness Summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "SKILL ALIGNMENT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                        color = TextSecondaryMutedSlate
                    )
                    Text(
                        text = "${res.matchPercentage.roundToInt()}%",
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                    Text(
                        text = "${res.matchedSkills.size} mastered • ${res.missingSkills.size} gaps • ${res.bonusSkills.size} bonus",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusPositive
                    )
                }

                Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                    val pctFloat = (res.matchPercentage / 100.0).toFloat().coerceIn(0f, 1f)
                    val ringTrackColor = SurfaceSecondary
                    val ringArcColor = StatusPositive
                    Canvas(modifier = Modifier.size(74.dp)) {
                        drawCircle(color = ringTrackColor, style = Stroke(width = 8.dp.toPx()))
                        drawArc(
                            color = ringArcColor,
                            startAngle = -90f,
                            sweepAngle = pctFloat * 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${res.matchPercentage.roundToInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sync Gaps to Target Roadmap",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${res.missingSkills.size} gaps",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondaryMutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        viewModel.exportResultToProfile(res)
                        Toast.makeText(context, "Synced target role and gaps to Profile", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("results_export_button")
                ) {
                    Text("Sync Profile", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, softWrap = false)
                }
            }

            OutlinedButton(
                onClick = { viewModel.runApplicationReadinessCheck(res.targetRole) },
                border = BorderStroke(1.dp, StatusPositive),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("results_apply_readiness_button")
            ) {
                Text(
                    text = "Am I Ready to Apply for ${res.targetRole}?",
                    color = StatusPositive,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 2. Prioritized Gaps + Collapsible Visual Map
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
                    text = "TOP SKILL PRIORITIES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { showRadarPreview = !showRadarPreview },
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Text(
                        text = if (showRadarPreview) "Hide Chart" else "Skill Chart",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (showRadarPreview) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(124.dp)) {
                        RadarCanvasChart(
                            requiredSkills = res.matchedSkills + res.missingSkills,
                            userSkills = res.matchedSkills
                        )
                    }
                }
            }

            if (priorityGaps.isEmpty()) {
                Text(
                    text = "All required baseline skills matched! Focus on shipping a deployed portfolio project.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusPositive
                )
            } else {
                val visibleGaps = if (showAllPriorityGaps) priorityGaps else priorityGaps.take(3)
                visibleGaps.forEach { gap ->
                    val badgeColor = when (gap.priority.lowercase()) {
                        "high" -> StatusError
                        "medium" -> AccentMutedBlue
                        else -> TextSecondaryMutedSlate
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = gap.skill,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimaryInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${gap.priority.uppercase()} PRIORITY",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                color = badgeColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Text(
                            text = gap.whyItMatters,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryMutedSlate
                        )
                        Text(
                            text = "Prerequisites: ${gap.prerequisites.joinToString(", ")} • Difficulty: ${gap.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryMutedSlate
                        )
                    }
                }

                if (priorityGaps.size > 3) {
                    TextButton(
                        onClick = { showAllPriorityGaps = !showAllPriorityGaps },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (showAllPriorityGaps) "Show Top 3 Priorities" else "Show All ${priorityGaps.size} Skill Gaps",
                            color = AccentMutedBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 3. AI Personalization Notes (Collapsible)
        if (res.fieldNotes.isNotBlank()) {
            com.example.ui.components.ExpandableDetailSection(
                title = "Advisor Strategy Notes",
                expanded = showAdvisorNotes,
                onToggle = { showAdvisorNotes = !showAdvisorNotes }
            ) {
                Text(
                    text = res.fieldNotes,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = TextPrimaryInk
                )
            }
        }

        // 4. Recommended Next Portfolio Project Shortcut
        recommendedProjects.firstOrNull()?.let { spec ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Build, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "RECOMMENDED PORTFOLIO PROJECT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                        color = AccentMutedBlue
                    )
                }
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk
                )
                Text(
                    text = spec.summary,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = TextSecondaryMutedSlate
                )
                Button(
                    onClick = { viewModel.setScreen(Screen.LearningPath) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Open Roadmap & Build Project", fontWeight = FontWeight.SemiBold, color = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        // 5. Course Resources (Grouped cleanly per skill)
        if (res.courses.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "RECOMMENDED COURSES BY SKILL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = TextSecondaryMutedSlate
                )
                res.courses.forEach { (skill, courseList) ->
                    val isExpanded = expandedCourseSkill == skill
                    com.example.ui.components.ExpandableDetailSection(
                        title = skill,
                        expanded = isExpanded,
                        onToggle = {
                            expandedCourseSkill = if (isExpanded) null else skill
                        },
                        badgeText = "${courseList.size}"
                    ) {
                        courseList.forEach { course ->
                            CourseCardItem(course = course) { selectedCourseForOptions = course }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))
    }

    selectedCourseForOptions?.let { optCourse ->
        AlertDialog(
            onDismissRequest = { selectedCourseForOptions = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text("Course Options", fontWeight = FontWeight.SemiBold, color = AccentMutedBlue)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(optCourse.title, fontWeight = FontWeight.SemiBold, color = TextPrimaryInk)
                    Text(
                        "Open an interactive learning checklist inside Horizon Map or visit the course provider.",
                        color = TextSecondaryMutedSlate,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCourseForOptions = null
                        viewModel.selectCourseForPath(optCourse)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Interactive Checklist", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val safeUrl = com.example.core.SafeUrlValidator.validateHttpsUrl(optCourse.url)
                        selectedCourseForOptions = null
                        if (safeUrl == null) {
                            Toast.makeText(context, "Blocked non-HTTPS course URL.", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        if (!com.example.core.SafeUrlValidator.openHttpsUrl(context, safeUrl)) {
                            urlToLoad = safeUrl
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Open Website", color = StatusPositive, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    urlToLoad?.let { com.example.core.SafeUrlValidator.validateHttpsUrl(it) }?.let { url ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { urlToLoad = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = BgMain) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardWhite)
                            .border(BorderStroke(1.dp, BorderHairline))
                            .padding(8.dp)
                    ) {
                        IconButton(onClick = { urlToLoad = null }) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Close Browser", tint = TextPrimaryInk)
                        }
                        Text(url, style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate, maxLines = 1, modifier = Modifier.weight(1f))
                    }
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { ctx ->
                            android.webkit.WebView(ctx).apply {
                                webViewClient = object : android.webkit.WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: android.webkit.WebView?,
                                        request: android.webkit.WebResourceRequest?
                                    ): Boolean {
                                        val reqUri = request?.url ?: return true
                                        return !reqUri.scheme.equals("https", ignoreCase = true)
                                    }
                                }
                                settings.apply {
                                    javaScriptEnabled = true
                                    allowFileAccess = false
                                    allowContentAccess = false
                                    @Suppress("DEPRECATION")
                                    allowFileAccessFromFileURLs = false
                                    @Suppress("DEPRECATION")
                                    allowUniversalAccessFromFileURLs = false
                                    mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                        safeBrowsingEnabled = true
                                    }
                                }
                                loadUrl(url)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseCardItem(
    course: Course,
    onClick: () -> Unit
) {
    val brandStyle = CoursePlatformPalette.themedStyleFor(course.platform)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardWhite)
            .border(BorderStroke(1.dp, brandStyle.borderColor.copy(alpha = 0.75f)), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoursePlatformBadge(platform = course.platform)
                    ResourceTypeBadge(resourceType = course.resourceType)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Outlined.Star, contentDescription = null, tint = brandStyle.accent, modifier = Modifier.size(13.dp))
                    Text(
                        text = course.rating.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Text(
                text = course.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(Icons.Outlined.ChevronRight, contentDescription = "Open course", tint = brandStyle.accent)
    }
}

@Composable
fun RadarCanvasChart(
    requiredSkills: List<String>,
    userSkills: List<String>
) {
    val gridColor = BorderHairline
    val fillColor = StatusPositive.copy(alpha = 0.36f)
    val strokeColor = StatusPositive
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.width.coerceAtMost(size.height) / 2f - 12f
        val axesCount = requiredSkills.size.coerceAtLeast(4)

        listOf(0.35f, 0.7f, 1.0f).forEach { scale ->
            val path = Path()
            for (i in 0 until axesCount) {
                val angle = i * 2 * Math.PI / axesCount - Math.PI / 2
                val rx = cx + (radius * scale * cos(angle)).toFloat()
                val ry = cy + (radius * scale * sin(angle)).toFloat()
                if (i == 0) path.moveTo(rx, ry) else path.lineTo(rx, ry)
            }
            path.close()
            drawPath(path = path, color = gridColor, style = Stroke(width = 1.dp.toPx()))
        }

        val userPath = Path()
        for (i in 0 until axesCount) {
            val skill = requiredSkills.getOrNull(i) ?: ""
            val hasSkill = CareerReadinessCalculator.SkillMatcher.matchesAny(skill, userSkills)
            val scale = if (hasSkill) 1.0f else 0.2f
            val angle = i * 2 * Math.PI / axesCount - Math.PI / 2
            val rx = cx + (radius * scale * cos(angle)).toFloat()
            val ry = cy + (radius * scale * sin(angle)).toFloat()
            if (i == 0) userPath.moveTo(rx, ry) else userPath.lineTo(rx, ry)
        }
        userPath.close()
        drawPath(path = userPath, color = fillColor)
        drawPath(path = userPath, color = strokeColor, style = Stroke(width = 2.dp.toPx()))
    }
}
