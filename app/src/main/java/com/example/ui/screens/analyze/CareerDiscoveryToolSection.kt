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
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Refresh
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
import com.example.data.CareerDiscoveryMatch
import com.example.ui.components.AiErrorBanner
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareerDiscoveryToolSection(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val matches by viewModel.discoveryMatches.collectAsStateWithLifecycle()
    val isLoading by viewModel.isDiscoveryLoading.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val ownedSkills by viewModel.userProfileSkills.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (matches.isEmpty() && !isLoading) {
            viewModel.runCareerDiscovery()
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
        // Hero Prompt Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = AccentMutedBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "CAREER DISCOVERY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = AccentMutedBlue
                )
            }
            Text(
                text = "Best-Fit Tech Careers",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = { viewModel.runCareerDiscovery() },
                enabled = !isLoading,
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
                    .testTag("discovery_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isLoading) "Matching Best-Fit Careers..." else "Refresh Career Matches (${ownedSkills.size} Skills)",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                    text = "Comparing your profile against top tech roles...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMutedSlate
                )
            }
        } else {
            matches.forEachIndexed { index, match ->
                val rankMedal = when (index) {
                    0 -> "#1 BEST FIT"
                    1 -> "#2 STRONG FIT"
                    2 -> "#3 FIT"
                    else -> "#${index + 1} OPTION"
                }
                val isCurrentDestination = targetCareer.equals(match.roleTitle, ignoreCase = true)

                CareerMatchCard(
                    rankLabel = rankMedal,
                    match = match,
                    isCurrentDestination = isCurrentDestination,
                    onSetAsTarget = {
                        viewModel.setTargetCareerDestination(match.roleTitle)
                        Toast.makeText(context, "Target set to ${match.roleTitle}", Toast.LENGTH_SHORT).show()
                    },
                    onOpenRoadmap = {
                        viewModel.setScreen(Screen.LearningPath)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CareerMatchCard(
    rankLabel: String,
    match: CareerDiscoveryMatch,
    isCurrentDestination: Boolean,
    onSetAsTarget: () -> Unit,
    onOpenRoadmap: () -> Unit
) {
    var detailsExpanded by remember { mutableStateOf(false) }

    val alignmentColor = when {
        match.alignmentScore >= 75 -> StatusPositive
        match.alignmentScore >= 55 -> AccentMutedBlue
        else -> StatusError
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(18.dp)
            .testTag("discovery_card_${match.roleTitle.lowercase().replace(" ", "_")}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = rankLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AccentMutedBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = "${match.alignmentScore}% Skill Match",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = alignmentColor,
                maxLines = 1,
                softWrap = false
            )
        }

        Text(
            text = match.roleTitle,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimaryInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DiscoveryMetaBox(
                label = "TRANSITION",
                value = match.transitionDifficulty,
                modifier = Modifier.weight(1f)
            )
            DiscoveryMetaBox(
                label = "EST. PREP",
                value = match.estimatedPrepRange,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = match.marketOpportunity,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = StatusPositive
        )

        com.example.ui.components.ExpandableDetailSection(
            title = "View skill gaps & prerequisites",
            expanded = detailsExpanded,
            onToggle = { detailsExpanded = !detailsExpanded },
            badgeText = if (match.missingSkills.isNotEmpty()) "${match.missingSkills.size} gaps" else "Ready"
        ) {
            if (match.missingSkills.isNotEmpty()) {
                Text(
                    text = "MISSING SKILLS TO LEARN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
                    color = StatusError
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    match.missingSkills.forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceSecondary)
                                .border(BorderStroke(1.dp, StatusError), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = StatusError
                            )
                        }
                    }
                }
            }

            if (match.prerequisites.isNotEmpty()) {
                Text(
                    text = "Prerequisites: ${match.prerequisites.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }

            Text(
                text = "Portfolio Expectation: ${match.portfolioExpectations}",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = TextPrimaryInk
            )
        }

        if (isCurrentDestination) {
            Button(
                onClick = onOpenRoadmap,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Open Roadmap", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            OutlinedButton(
                onClick = onSetAsTarget,
                border = BorderStroke(1.dp, AccentMutedBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "Set as Target Role",
                    color = AccentMutedBlue,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DiscoveryMetaBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceSecondary)
            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = TextSecondaryMutedSlate
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk
        )
    }
}
