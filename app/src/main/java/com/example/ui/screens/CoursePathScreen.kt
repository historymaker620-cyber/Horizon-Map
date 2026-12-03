package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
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
import com.example.data.ExpeditionStep
import com.example.ui.components.CoursePlatformBadge
import com.example.ui.components.ResourceTypeBadge
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun CoursePathScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val course by viewModel.selectedCourse.collectAsStateWithLifecycle()
    val steps by viewModel.courseSteps.collectAsStateWithLifecycle()

    var selectedStepForDetails by remember { mutableStateOf<ExpeditionStep?>(null) }

    BackHandler {
        if (!viewModel.navigateBack()) {
            viewModel.setScreen(Screen.LearningPath)
        }
    }

    val completedCount = steps.count { it.status == "Completed" }
    val progressPct = if (steps.isNotEmpty()) completedCount.toFloat() / steps.size else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (!viewModel.navigateBack()) {
                        viewModel.setScreen(Screen.LearningPath)
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(CardWhite, CircleShape)
                    .border(BorderStroke(1.dp, BorderHairline), CircleShape)
                    .testTag("course_path_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimaryInk
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            course?.let { activeCourse ->
                OutlinedButton(
                    onClick = {
                        com.example.core.SafeUrlValidator.openHttpsUrl(context, activeCourse.url)
                    },
                    border = BorderStroke(1.dp, AccentMutedBlue.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Open Course", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = "Open external link",
                        tint = AccentMutedBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        course?.let { activeCourse ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                @OptIn(ExperimentalLayoutApi::class)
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
                        CoursePlatformBadge(platform = activeCourse.platform)
                        ResourceTypeBadge(resourceType = activeCourse.resourceType)
                    }
                    Text(
                        text = "SYLLABUS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondaryMutedSlate,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = activeCourse.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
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
                        text = "$completedCount of ${steps.size} modules mastered",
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

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(steps, key = { _, step -> step.id }) { _, step ->
                val isDone = step.status == "Completed"
                val isUnlocked = step.status == "Unlocked"

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .saharaCardSurface(RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedStepForDetails = step }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MODULE 0${step.id}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AccentMutedBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        val badgeColor = when {
                            isDone -> StatusPositive
                            isUnlocked -> AccentMutedBlue
                            else -> TextSecondaryMutedSlate
                        }
                        val badgeLabel = when {
                            isDone -> "COMPLETED"
                            isUnlocked -> "ACTIVE"
                            else -> "LOCKED"
                        }

                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            color = badgeColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDone || isUnlocked) TextPrimaryInk else TextSecondaryMutedSlate
                    )

                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = TextSecondaryMutedSlate
                    )

                    if (isUnlocked) {
                        Button(
                            onClick = { viewModel.completeCourseStep(step.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("complete_course_step_${step.id}")
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Module Complete", fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    } else if (isDone) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceSecondary)
                                .border(BorderStroke(1.5.dp, StatusPositive), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = "Completed", tint = StatusPositive, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Completed", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = StatusPositive)
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceSecondary)
                                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = DisabledControl, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Complete previous module to unlock", style = MaterialTheme.typography.labelSmall, color = TextSecondaryMutedSlate)
                        }
                    }
                }
            }
        }
    }

    selectedStepForDetails?.let { step ->
        AlertDialog(
            onDismissRequest = { selectedStepForDetails = null },
            containerColor = CardWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryMutedSlate
                    )
                }
            },
            confirmButton = {
                if (step.status == "Unlocked") {
                    Button(
                        onClick = {
                            selectedStepForDetails = null
                            viewModel.completeCourseStep(step.id)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Mark Complete", fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedStepForDetails = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Close", color = TextSecondaryMutedSlate)
                }
            }
        )
    }
}
