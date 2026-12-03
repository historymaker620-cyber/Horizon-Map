package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.VerifiedUser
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
import com.example.data.Course
import com.example.data.HighVacancyRole
import com.example.data.HighVacancyRoles
import com.example.ui.components.CoursePlatformBadge
import com.example.ui.components.CoursePlatformPalette
import com.example.ui.components.ResourceTypeBadge
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.OasisSectionMode
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TalentOasisScreen(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val oasisMode by viewModel.oasisMode.collectAsStateWithLifecycle()
    val userSkills by viewModel.userProfileSkills.collectAsStateWithLifecycle()
    val userNeededSkills by viewModel.userProfileNeededSkills.collectAsStateWithLifecycle()
    val savedRoles by viewModel.savedRoles.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val selectedOasisRoleId by viewModel.selectedOasisRoleId.collectAsStateWithLifecycle()

    var selectedSector by remember { mutableStateOf("All") }
    var showSavedOnly by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    val selectedRole = remember(selectedOasisRoleId) {
        HighVacancyRoles.ROLES.firstOrNull { it.id == selectedOasisRoleId }
    }
    val savedRoleIds = remember(savedRoles) {
        savedRoles.map { it.roleId }.toSet()
    }
    val filteredRoles = remember(selectedSector, showSavedOnly, savedRoleIds) {
        HighVacancyRoles.ROLES.filter { role ->
            val sectorOk = selectedSector == "All" || role.sector == selectedSector
            val savedOk = !showSavedOnly || savedRoleIds.contains(role.id)
            sectorOk && savedOk
        }
    }
    val normalizedOwned = remember(userSkills) { userSkills.map { it.trim().lowercase() }.toSet() }
    val normalizedQueued = remember(userNeededSkills) { userNeededSkills.map { it.trim().lowercase() }.toSet() }

    val activeRole = selectedRole
    if (activeRole != null && oasisMode == OasisSectionMode.ROLES) {
        BackHandler {
            viewModel.selectOasisRole(null)
            feedbackBanner = null
        }
        OasisRoleRequiredSkillsDetail(
            role = activeRole,
            isSaved = savedRoleIds.contains(activeRole.id),
            isCurrentDestination = targetCareer.equals(activeRole.title, ignoreCase = true),
            ownedSkillsNormalized = normalizedOwned,
            queuedSkillsNormalized = normalizedQueued,
            feedbackBanner = feedbackBanner,
            onDismissFeedback = { feedbackBanner = null },
            onBack = {
                viewModel.selectOasisRole(null)
                feedbackBanner = null
            },
            onToggleBookmark = { viewModel.toggleSaveOasisRole(activeRole) },
            onSaveSkills = { skillsToSave ->
                val added = viewModel.mergeNeededSkillsToProfile(skillsToSave)
                feedbackBanner = if (added > 0) {
                    "Saved $added skill${if (added == 1) "" else "s"} to your Explorer Profile."
                } else {
                    "Selected skills are already tracked in your Explorer Profile."
                }
            },
            onStartCoursePath = { viewModel.selectCourseForPath(it) },
            onOpenProjects = { viewModel.setScreen(Screen.LearningPath) },
            onSetAsTarget = {
                viewModel.setTargetCareerDestination(activeRole.title)
                feedbackBanner = "Target role set to ${activeRole.title}."
            },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Unified Market Oasis Section Switch: Opportunity Roles | Market Signals
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CardWhite)
                .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OasisSectionMode.entries.forEach { mode ->
                val active = oasisMode == mode
                Surface(
                    onClick = { viewModel.setOasisMode(mode) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) AccentMutedBlue else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("oasis_mode_${mode.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else TextSecondaryMutedSlate
                        )
                    }
                }
            }
        }

        if (oasisMode == OasisSectionMode.SIGNALS) {
            MarketSignalsPanel(
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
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
                            Icon(Icons.Outlined.Diamond, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                            Text(
                                text = "MARKET OASIS • SCARCE-SUPPLY TECHNICAL ROLES",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                                color = AccentMutedBlue
                            )
                        }
                        Text(
                            text = "High-Vacancy Tech Frontiers",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Step into fast-growing roles where hiring demand far outpaces supply—compare pay, master the core stack, and chart your fastest way in.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondaryMutedSlate
                        )
                    }
                }

                // Sector Filter + Saved Filter
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = showSavedOnly,
                            onClick = { showSavedOnly = !showSavedOnly },
                            label = {
                                Text(
                                    text = "Saved (${savedRoles.size})",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (showSavedOnly) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardWhite,
                                selectedContainerColor = PositiveButtonContainer,
                                labelColor = TextPrimaryInk,
                                selectedLabelColor = Color.White,
                                iconColor = TextSecondaryMutedSlate,
                                selectedLeadingIconColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = showSavedOnly,
                                borderColor = BorderHairline,
                                selectedBorderColor = PositiveButtonContainer
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )

                        HighVacancyRoles.SECTORS.forEach { sector ->
                            val selected = sector == selectedSector
                            Surface(
                                onClick = { selectedSector = sector },
                                shape = CircleShape,
                                color = if (selected) AccentMutedBlue else CardWhite,
                                border = BorderStroke(1.dp, if (selected) AccentMutedBlue else BorderHairline),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = sector,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (selected) Color.White else TextSecondaryMutedSlate
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredRoles.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .saharaCardSurface(RoundedCornerShape(16.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved roles in this sector yet. Bookmark any role below to track it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryMutedSlate
                            )
                        }
                    }
                } else {
                    items(filteredRoles, key = { it.id }) { role ->
                        val matchedCount = role.requiredSkills.count { normalizedOwned.contains(it.trim().lowercase()) }
                        HighVacancyRoleSummaryCard(
                            role = role,
                            matchedCount = matchedCount,
                            isSaved = savedRoleIds.contains(role.id),
                            onToggleSave = { viewModel.toggleSaveOasisRole(role) },
                            onOpenRequiredSkills = {
                                feedbackBanner = null
                                viewModel.selectOasisRole(role.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HighVacancyRoleSummaryCard(
    role: HighVacancyRole,
    matchedCount: Int,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onOpenRequiredSkills: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onOpenRequiredSkills() }
            .padding(18.dp)
            .testTag("oasis_role_card_${role.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = role.sector.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                color = AccentMutedBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$matchedCount/${role.requiredSkills.size} Owned",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive,
                    maxLines = 1,
                    softWrap = false
                )
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.size(40.dp).testTag("oasis_bookmark_${role.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove Bookmark" else "Bookmark Role",
                        tint = if (isSaved) AccentMutedBlue else TextSecondaryMutedSlate
                    )
                }
            }
        }

        Text(
            text = role.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimaryInk
        )

        Text(
            text = role.vacancySignal,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = StatusPositive
        )

        Text(
            text = role.roleDescription.ifBlank { role.shortageDriver },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryMutedSlate,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.WorkOutline, contentDescription = null, tint = TextSecondaryMutedSlate, modifier = Modifier.size(16.dp))
            Text(role.medianPay, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)
        }

        Text(
            text = "Key skills: ${role.requiredSkills.take(4).joinToString(" • ")}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondaryMutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Button(
            onClick = onOpenRequiredSkills,
            colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Explore Skills & Courses", fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OasisRoleRequiredSkillsDetail(
    role: HighVacancyRole,
    isSaved: Boolean,
    isCurrentDestination: Boolean,
    ownedSkillsNormalized: Set<String>,
    queuedSkillsNormalized: Set<String>,
    feedbackBanner: String?,
    onDismissFeedback: () -> Unit,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveSkills: (List<String>) -> Unit,
    onStartCoursePath: (Course) -> Unit,
    onOpenProjects: () -> Unit,
    onSetAsTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val missingSkills = remember(role, ownedSkillsNormalized) {
        role.requiredSkills.filter { !ownedSkillsNormalized.contains(it.trim().lowercase()) }
    }
    val matchedCount = role.requiredSkills.size - missingSkills.size

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardWhite, CircleShape)
                        .border(BorderStroke(1.dp, BorderHairline), CircleShape)
                        .testTag("oasis_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Oasis", tint = TextPrimaryInk)
                }
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save Role",
                        tint = if (isSaved) AccentMutedBlue else TextSecondaryMutedSlate
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .saharaCardSurface(RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        role.sector.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$matchedCount/${role.requiredSkills.size} Skills Owned",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusPositive,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Text(role.title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)

                if (role.roleDescription.isNotBlank()) {
                    Text(role.roleDescription, style = MaterialTheme.typography.bodyMedium, color = TextPrimaryInk)
                }
                Text(role.shortageDriver, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), color = TextSecondaryMutedSlate)

                if (role.coreTechnologies.isNotEmpty()) {
                    Text("CORE TECHNOLOGIES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondaryMutedSlate)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        role.coreTechnologies.forEach { tech ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceSecondary)
                                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(tech, style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                            }
                        }
                    }
                }

                if (role.careerProgression.isNotEmpty()) {
                    Text(
                        text = "Progression: ${role.careerProgression.joinToString(" → ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentMutedBlue
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                    Text("${role.keyCredential} • ${role.medianPay}", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                }

                OutlinedButton(
                    onClick = onOpenProjects,
                    border = BorderStroke(1.dp, StatusPositive),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Outlined.Build, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Projects", color = StatusPositive, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }

                if (!isCurrentDestination) {
                    OutlinedButton(
                        onClick = onSetAsTarget,
                        border = BorderStroke(1.dp, AccentMutedBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = "Set as Target Career",
                            color = AccentMutedBlue,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (missingSkills.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { onSaveSkills(missingSkills) },
                        border = BorderStroke(1.dp, AccentMutedBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Queue ${missingSkills.size} Missing Skills to Roadmap",
                            color = AccentMutedBlue,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = feedbackBanner != null) {
                feedbackBanner?.let { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, StatusPositive), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StatusPositive, modifier = Modifier.size(18.dp))
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                        }
                        Text("Dismiss", color = StatusPositive, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onDismissFeedback() }.padding(6.dp))
                    }
                }
            }
        }

        items(role.requiredSkills, key = { it }) { skill ->
            val norm = skill.trim().lowercase()
            val owned = ownedSkillsNormalized.contains(norm)
            val queued = queuedSkillsNormalized.contains(norm)
            val courses = remember(skill) { HighVacancyRoles.getCoursesForSkill(skill) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            skill,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                owned -> "Owned in Profile"
                                queued -> "Queued on Roadmap"
                                else -> "Required Competency"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                owned -> StatusPositive
                                queued -> AccentMutedBlue
                                else -> TextSecondaryMutedSlate
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!owned && !queued) {
                        OutlinedButton(
                            onClick = { onSaveSkills(listOf(skill)) },
                            border = BorderStroke(1.dp, AccentMutedBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text("+ Queue", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (courses.isNotEmpty()) {
                    var showCourses by remember(skill) { mutableStateOf(false) }
                    com.example.ui.components.ExpandableDetailSection(
                        title = "Courses, docs & labs",
                        expanded = showCourses,
                        onToggle = { showCourses = !showCourses },
                        leadingIcon = Icons.AutoMirrored.Outlined.MenuBook,
                        badgeText = "${courses.size}"
                    ) {
                        courses.forEach { course ->
                            val brandStyle = CoursePlatformPalette.themedStyleFor(course.platform)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardWhite)
                                    .border(BorderStroke(1.dp, brandStyle.borderColor.copy(alpha = 0.85f)), RoundedCornerShape(12.dp))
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
                                        CoursePlatformBadge(platform = course.platform)
                                        ResourceTypeBadge(resourceType = course.resourceType)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Outlined.Star, contentDescription = null, tint = brandStyle.accent, modifier = Modifier.size(13.dp))
                                        Text("${course.rating}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = TextPrimaryInk, maxLines = 1, softWrap = false)
                                    }
                                }
                                Text(course.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onStartCoursePath(course) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Syllabus", fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            com.example.core.SafeUrlValidator.openHttpsUrl(context, course.url) { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        border = BorderStroke(1.dp, BorderHairline),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, tint = TextPrimaryInk, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open", color = TextPrimaryInk, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
