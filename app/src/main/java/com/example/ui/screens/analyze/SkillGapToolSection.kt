package com.example.ui.screens.analyze

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CareerReadinessCalculator
import com.example.data.PresetRoles
import com.example.data.db.SkillGapAnalysisWithItems
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.ExpandableDetailSection
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillGapToolSection(
    viewModel: HorizonMapViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val targetRoleInput by viewModel.targetRole.collectAsStateWithLifecycle()
    val experienceLevel by viewModel.formExperienceLevel.collectAsStateWithLifecycle()
    val skillsInput by viewModel.currentSkillsInput.collectAsStateWithLifecycle()
    val resumeInput by viewModel.resumeInput.collectAsStateWithLifecycle()
    val useAiRoadmap by viewModel.useAiRoadmap.collectAsStateWithLifecycle()
    val activeAiModelName by viewModel.activeAiModelName.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()

    val localUserSkills by viewModel.localUserSkills.collectAsStateWithLifecycle()
    val localAnalyses by viewModel.localSkillGapAnalyses.collectAsStateWithLifecycle()

    var resumePaneOpen by remember { mutableStateOf(false) }
    var batchEditorOpen by remember { mutableStateOf(false) }
    var currentRoleExpanded by remember { mutableStateOf(false) }
    var targetRoleExpanded by remember { mutableStateOf(false) }
    var targetRoleFiltering by remember { mutableStateOf(false) }
    var singleSkillDraft by remember { mutableStateOf("") }
    var expandedAnalysisId by remember { mutableStateOf<Long?>(null) }
    val allTargetCareerTitles = remember { PresetRoles.allCareerDestinationTitles() }
    val filteredTargetCareerTitles = remember(targetRoleInput, targetRoleFiltering, allTargetCareerTitles) {
        val query = targetRoleInput.trim()
        if (!targetRoleFiltering || query.isEmpty()) {
            allTargetCareerTitles
        } else {
            allTargetCareerTitles.filter { it.contains(query, ignoreCase = true) }
                .ifEmpty { allTargetCareerTitles }
        }
    }

    val skillsList = remember(skillsInput) {
        skillsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val localSkillProficiencyMap = remember(localUserSkills) {
        localUserSkills.associateBy({ it.normalizedName }, { it.proficiencyLevel })
    }
    val currentProfile = remember(currentRole) {
        PresetRoles.findCurrentRoleProfile(currentRole)
    }
    val commonSkillsForRole = currentProfile?.skills ?: emptyList()

    var suggestedSkillsExpanded by remember { mutableStateOf(false) }

    val submitSingleSkill = {
        val clean = singleSkillDraft.trim()
        if (clean.isNotEmpty()) {
            viewModel.addSkillToGapForm(clean)
            singleSkillDraft = ""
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

        // Tool Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "SKILL GAP ANALYST",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                ),
                color = AccentMutedBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$currentRole → ${targetRoleInput.ifBlank { "Select IT Role" }}",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Evaluate your current skills across ${allTargetCareerTitles.size} IT roles, uncover gaps, and build a targeted bridge plan.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryMutedSlate
            )
        }

        // Step 1: Roles & Experience
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "STEP 1 • ROLES & EXPERIENCE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.9.sp),
                color = AccentMutedBlue
            )

            // Current Role
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Current Role",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentRole,
                        onValueChange = {
                            viewModel.currentRole.value = it
                            viewModel.updateSuggestedSkills()
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analyze_current_role_input"),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentMutedBlue,
                            unfocusedBorderColor = BorderHairline,
                            focusedContainerColor = SurfaceSecondary,
                            unfocusedContainerColor = SurfaceSecondary
                        ),
                        trailingIcon = {
                            IconButton(onClick = { currentRoleExpanded = !currentRoleExpanded }) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = "Select current role",
                                    tint = TextPrimaryInk
                                )
                            }
                        }
                    )

                    DropdownMenu(
                        expanded = currentRoleExpanded,
                        onDismissRequest = { currentRoleExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .heightIn(max = 280.dp)
                            .background(CardWhite)
                    ) {
                        PresetRoles.CURRENT_ROLES.forEach { profile ->
                            DropdownMenuItem(
                                text = { Text(profile.name, color = TextPrimaryInk) },
                                onClick = {
                                    viewModel.currentRole.value = profile.name
                                    viewModel.updateSuggestedSkills()
                                    viewModel.syncDraftTargetRoleToRoom()
                                    currentRoleExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Target Role (30+ IT Careers)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Target IT Role",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                    Text(
                        text = "${allTargetCareerTitles.size} IT careers",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue
                    )
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = targetRoleInput,
                        onValueChange = {
                            viewModel.targetRole.value = it
                            targetRoleFiltering = true
                            targetRoleExpanded = true
                        },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "Choose a target IT career",
                                color = TextSecondaryMutedSlate
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analyze_target_role_input"),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimaryInk),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentMutedBlue,
                            unfocusedBorderColor = BorderHairline,
                            focusedContainerColor = SurfaceSecondary,
                            unfocusedContainerColor = SurfaceSecondary
                        ),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    targetRoleFiltering = false
                                    targetRoleExpanded = !targetRoleExpanded
                                },
                                modifier = Modifier.testTag("analyze_target_role_dropdown_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = "Select target IT role",
                                    tint = TextPrimaryInk
                                )
                            }
                        }
                    )

                    DropdownMenu(
                        expanded = targetRoleExpanded,
                        onDismissRequest = { targetRoleExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .heightIn(max = 300.dp)
                            .background(CardWhite)
                    ) {
                        filteredTargetCareerTitles.forEach { roleTitle ->
                            DropdownMenuItem(
                                text = { Text(roleTitle, color = TextPrimaryInk) },
                                onClick = {
                                    viewModel.setTargetCareerDestination(roleTitle)
                                    targetRoleFiltering = false
                                    targetRoleExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Experience Level Segmented Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "EXPERIENCE LEVEL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
                    color = TextSecondaryMutedSlate
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                ) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { level ->
                        val isSelected = experienceLevel.equals(level, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .background(if (isSelected) AccentMutedBlue else SurfaceSecondary)
                                .clickable {
                                    viewModel.formExperienceLevel.value = level
                                    viewModel.syncDraftTargetRoleToRoom()
                                }
                                .padding(vertical = 12.dp, horizontal = 6.dp)
                                .testTag("analyze_exp_${level.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else TextSecondaryMutedSlate,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Step 2: Current Skills Entry + Removable Chips + Suggestions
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
                    text = "STEP 2 • YOUR CURRENT SKILLS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.9.sp),
                    color = AccentMutedBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${skillsList.size} added",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPositive,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Single-skill interactive input + Add button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = singleSkillDraft,
                    onValueChange = { singleSkillDraft = it },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("skill_gap_add_skill_input"),
                    placeholder = {
                        Text(
                            "Add a skill (e.g., Kotlin, SQL)",
                            color = TextSecondaryMutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentMutedBlue,
                        unfocusedBorderColor = BorderHairline,
                        focusedContainerColor = SurfaceSecondary,
                        unfocusedContainerColor = SurfaceSecondary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitSingleSkill() })
                )
                Button(
                    onClick = { submitSingleSkill() },
                    enabled = singleSkillDraft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentMutedBlue,
                        contentColor = Color.White,
                        disabledContainerColor = SurfaceSecondary,
                        disabledContentColor = DisabledControl
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("skill_gap_add_skill_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add skill",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.SemiBold)
                }
            }

            // Interactive Removable Skill Chips
            if (skillsList.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skill_gap_chips_container"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skillsList.forEachIndexed { idx, skill ->
                        val norm = CareerReadinessCalculator.SkillMatcher.normalize(skill)
                        val savedInRoom = localSkillProficiencyMap.containsKey(norm)
                        Surface(
                            onClick = { viewModel.removeSkillFromGapForm(skill) },
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceSecondary,
                            border = BorderStroke(
                                1.dp,
                                if (savedInRoom) AccentMutedBlue else BorderHairline
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("skill_chip_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = skill,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $skill",
                                    tint = TextSecondaryMutedSlate,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Collapsible batch comma-separated skill editor
            ExpandableDetailSection(
                title = "Batch Edit Skill List",
                expanded = batchEditorOpen,
                onToggle = { batchEditorOpen = !batchEditorOpen },
                badgeText = "${skillsList.size}"
            ) {
                OutlinedTextField(
                    value = skillsInput,
                    onValueChange = { viewModel.currentSkillsInput.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analyze_skills_input"),
                    placeholder = {
                        Text(
                            "Python, SQL, Git, Docker...",
                            color = TextSecondaryMutedSlate
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentMutedBlue,
                        unfocusedBorderColor = BorderHairline,
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }

            if (commonSkillsForRole.isNotEmpty()) {
                ExpandableDetailSection(
                    title = "Suggested $currentRole Skills",
                    expanded = suggestedSkillsExpanded,
                    onToggle = { suggestedSkillsExpanded = !suggestedSkillsExpanded },
                    badgeText = "${commonSkillsForRole.size.coerceAtMost(12)}"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                val currentSet = skillsList.toMutableList()
                                commonSkillsForRole.forEach { s ->
                                    if (currentSet.none { it.equals(s, ignoreCase = true) }) currentSet.add(s)
                                }
                                viewModel.setSkillsListInGapForm(currentSet)
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Add All Suggested", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        commonSkillsForRole.take(12).forEach { name ->
                            val isAdded = skillsList.any { it.equals(name, ignoreCase = true) }
                            Surface(
                                onClick = {
                                    if (isAdded) viewModel.removeSkillFromGapForm(name)
                                    else viewModel.addSkillToGapForm(name)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isAdded) SurfaceSecondary else CardWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (isAdded) StatusPositive else BorderHairline
                                ),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAdded) Icons.Outlined.Check else Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = if (isAdded) StatusPositive else TextSecondaryMutedSlate,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isAdded) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (isAdded) StatusPositive else TextPrimaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible quick resume skill extractor
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { resumePaneOpen = !resumePaneOpen }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = AccentMutedBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Extract Skills from Resume Text",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (resumePaneOpen) "Hide" else "Open",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = AccentMutedBlue,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                AnimatedVisibility(
                    visible = resumePaneOpen,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = resumeInput,
                            onValueChange = { viewModel.resumeInput.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp),
                            placeholder = {
                                Text(
                                    "Built REST APIs in Python/FastAPI backed by PostgreSQL and Docker...",
                                    color = TextSecondaryMutedSlate,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentMutedBlue,
                                unfocusedBorderColor = BorderHairline,
                                focusedContainerColor = CardWhite,
                                unfocusedContainerColor = CardWhite
                            )
                        )
                        Button(
                            onClick = {
                                viewModel.extractSkillsFromResume()
                                resumePaneOpen = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CardWhite,
                                contentColor = AccentMutedBlue
                            ),
                            border = BorderStroke(1.dp, AccentMutedBlue.copy(alpha = 0.80f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Extract Skills to List", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Gemini Personalization Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.useAiRoadmap.value = !useAiRoadmap }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Checkbox(
                    checked = useAiRoadmap,
                    onCheckedChange = { viewModel.useAiRoadmap.value = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = AccentMutedBlue,
                        checkmarkColor = Color.White,
                        uncheckedColor = DisabledControl
                    )
                )
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = AccentMutedBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Personalize Notes ($activeAiModelName)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Button(
                onClick = { viewModel.runAnalysis() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMutedBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("run_skill_gap_button")
            ) {
                Text(
                    text = "Analyze Skill Gaps",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Saved Local Skill Gap Runs (Room Database)
        SavedLocalSkillGapRunsCard(
            records = localAnalyses.take(5),
            expandedAnalysisId = expandedAnalysisId,
            onToggleExpand = { id ->
                expandedAnalysisId = if (expandedAnalysisId == id) null else id
            },
            onOpenReport = { record -> viewModel.openLocalSkillGapAnalysis(record) },
            onDeleteRecord = { analysisId -> viewModel.deleteLocalSkillGapAnalysis(analysisId) },
            onToggleGapResolved = { itemId, resolved ->
                viewModel.toggleLocalGapResolved(itemId, resolved)
            }
        )
    }
}

@Composable
private fun SavedLocalSkillGapRunsCard(
    records: List<SkillGapAnalysisWithItems>,
    expandedAnalysisId: Long?,
    onToggleExpand: (Long) -> Unit,
    onOpenReport: (SkillGapAnalysisWithItems) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onToggleGapResolved: (Long, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .saharaCardSurface(RoundedCornerShape(16.dp))
            .padding(18.dp)
            .testTag("saved_room_skill_gaps_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SAVED SKILL GAP CHECKLISTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.9.sp
                ),
                color = AccentMutedBlue,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${records.size} saved",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextSecondaryMutedSlate,
                maxLines = 1,
                softWrap = false
            )
        }

        if (records.isEmpty()) {
            Text(
                text = "Run an analysis above to save target role gaps locally.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryMutedSlate
            )
        } else {
            records.forEach { record ->
                val analysis = record.analysis
                val isExpanded = expandedAnalysisId == analysis.id
                val resolvedCount = record.items.count { it.isResolved }
                val totalGaps = record.items.size

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleExpand(analysis.id) },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${analysis.currentRole} -> ${analysis.targetRole}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${analysis.matchPercentage.toInt()}% match • $resolvedCount/$totalGaps gaps closed",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryMutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = { onOpenReport(record) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = "Open",
                                color = AccentMutedBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = { onDeleteRecord(analysis.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete saved gap record",
                                tint = TextSecondaryMutedSlate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isExpanded && record.items.isNotEmpty(),
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            record.items.forEach { item ->
                                val priorityColor = when {
                                    item.priority.equals("High", ignoreCase = true) -> StatusError
                                    item.priority.equals("Low", ignoreCase = true) -> StatusPositive
                                    else -> AccentMutedBlue
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CardWhite)
                                        .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(10.dp))
                                        .clickable { onToggleGapResolved(item.id, !item.isResolved) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("room_gap_item_${item.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = item.isResolved,
                                        onCheckedChange = { checked ->
                                            onToggleGapResolved(item.id, checked)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = StatusPositive,
                                            checkmarkColor = Color.White,
                                            uncheckedColor = DisabledControl
                                        )
                                    )
                                    Text(
                                        text = item.skillName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            textDecoration = if (item.isResolved) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (item.isResolved) TextSecondaryMutedSlate else TextPrimaryInk,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.priority.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                        color = priorityColor,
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
}
