package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.auth.signOutFromFirebase
import com.example.data.MonetizationConfig
import com.example.data.SubscriptionTierManager
import com.example.notifications.DailyCareerNotifications
import com.example.ui.components.ExpandableDetailSection
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.ProgressTimelineCard
import com.example.ui.modifiers.saharaCardSurface
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: HorizonMapViewModel,
    onRestorePurchases: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scrollState = rememberScrollState()

    val currentUserName by viewModel.userName.collectAsStateWithLifecycle()
    val userEmail by viewModel.userEmail.collectAsStateWithLifecycle()
    val profilePhotoBitmap by viewModel.profilePhotoBitmap.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val experienceLevel by viewModel.experienceLevel.collectAsStateWithLifecycle()
    val entitlementState by viewModel.entitlementState.collectAsStateWithLifecycle()
    val monthlyUsage by viewModel.monthlyUsage.collectAsStateWithLifecycle()
    val tierAccess by viewModel.tierAccess.collectAsStateWithLifecycle()
    val dailyAlertsEnabled by viewModel.dailyAlertsEnabled.collectAsStateWithLifecycle()
    val isDailyWorkScheduled by viewModel.isDailyWorkScheduled.collectAsStateWithLifecycle()
    val progressHistory by viewModel.progressHistory.collectAsStateWithLifecycle()
    val readiness by viewModel.careerReadiness.collectAsStateWithLifecycle()
    val careerMilestones by viewModel.careerMilestones.collectAsStateWithLifecycle()
    val portfolioProjects by viewModel.portfolioProjects.collectAsStateWithLifecycle()
    val isDeletingAccount by viewModel.isDeletingAccount.collectAsStateWithLifecycle()
    val deleteAccountError by viewModel.deleteAccountError.collectAsStateWithLifecycle()
    val systemReadiness by viewModel.readinessSnapshot.collectAsStateWithLifecycle()
    val aiUsage by viewModel.aiUsageSnapshot.collectAsStateWithLifecycle()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfilePhoto(context, uri)
            Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
        }
    }

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showAddProjectDialog by remember { mutableStateOf(false) }

    var nameState by remember(currentUserName) { mutableStateOf(currentUserName) }
    var experienceState by remember(experienceLevel) { mutableStateOf(experienceLevel) }

    var projectTitleInput by remember { mutableStateOf("") }
    var projectSummaryInput by remember { mutableStateOf("") }
    var projectUrlInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Identity & Career Navigation Summary Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SurfaceSecondary)
                        .border(BorderStroke(1.5.dp, AccentMutedBlue), CircleShape)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("profile_avatar_photo"),
                    contentAlignment = Alignment.Center
                ) {
                    val photo = profilePhotoBitmap
                    if (photo != null) {
                        Image(
                            bitmap = photo,
                            contentDescription = "Explorer profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val initials = nameState.trim().split(" ").filter { it.isNotBlank() }.let { parts ->
                            if (parts.size >= 2) "${parts[0].first()}${parts[1].first()}".uppercase()
                            else nameState.take(2).uppercase().ifBlank { "EX" }
                        }
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimaryInk
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "EXPLORER PROFILE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                        color = AccentMutedBlue
                    )
                    Text(
                        text = nameState.ifBlank { "Explorer" },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Target: $targetCareer",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusPositive,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, AccentMutedBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_add_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddAPhoto,
                        contentDescription = null,
                        tint = AccentMutedBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (profilePhotoBitmap == null) "Add Photo" else "Change Photo",
                        color = AccentMutedBlue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (profilePhotoBitmap != null) {
                    TextButton(
                        onClick = {
                            viewModel.removeProfilePhoto(context)
                            Toast.makeText(context, "Profile photo removed", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("profile_remove_photo_button")
                    ) {
                        Text(
                            text = "Remove",
                            color = StatusError,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { viewModel.setScreen(Screen.Landing) },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceSecondary,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("READINESS", style = MaterialTheme.typography.labelSmall, color = TextSecondaryMutedSlate)
                        Text(
                            "${readiness.overallScore} / 100",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = StatusPositive
                        )
                    }
                }

                Surface(
                    onClick = { viewModel.setScreen(Screen.History) },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceSecondary,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("profile_history_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("RECORDS", style = MaterialTheme.typography.labelSmall, color = TextSecondaryMutedSlate)
                            Text(
                                "Career History",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AccentMutedBlue
                            )
                        }
                        Icon(Icons.Outlined.History, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 2. Profile Details (Streamlined: Name & Experience Level)
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentMutedBlue,
            unfocusedBorderColor = BorderHairline,
            focusedContainerColor = SurfaceSecondary,
            unfocusedContainerColor = SurfaceSecondary
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "PROFILE DETAILS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                color = AccentMutedBlue
            )

            OutlinedTextField(
                value = nameState,
                onValueChange = { nameState = it },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                colors = fieldColors
            )

            // Experience Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(14.dp))
            ) {
                listOf("Beginner", "Intermediate", "Advanced").forEach { level ->
                    val selected = experienceState.equals(level, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .background(if (selected) AccentMutedBlue else SurfaceSecondary)
                            .clickable { experienceState = level },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = level,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                            color = if (selected) Color.White else TextSecondaryMutedSlate
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.saveBasicProfile(
                        name = nameState.trim().ifBlank { "Explorer" },
                        experienceLevelInput = experienceState
                    )
                    Toast.makeText(context, "Profile saved", Toast.LENGTH_SHORT).show()
                    viewModel.setScreen(Screen.Landing)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("save_profile_button")
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Save Profile Changes",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 3. Portfolio Proof & Career Milestones
        var showPortfolioItems by remember { mutableStateOf(false) }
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
                    text = "PORTFOLIO PROOF (${portfolioProjects.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = StatusPositive,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { showAddProjectDialog = true },
                    border = BorderStroke(1.dp, AccentMutedBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("profile_add_project_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log Project", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                }
            }

            if (portfolioProjects.isEmpty()) {
                Text(
                    text = "No projects logged yet. Complete a project from Roadmap or log your own build here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            } else {
                ExpandableDetailSection(
                    title = "View logged projects (${portfolioProjects.size})",
                    expanded = showPortfolioItems,
                    onToggle = { showPortfolioItems = !showPortfolioItems }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        portfolioProjects.forEach { proj ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceSecondary)
                                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(proj.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)
                                    Text(proj.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (proj.repoOrDemoUrl.isNotBlank()) {
                                        Text(proj.repoOrDemoUrl, style = MaterialTheme.typography.labelSmall, color = AccentMutedBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                IconButton(onClick = { viewModel.deletePortfolioProject(proj.id) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete project", tint = TextSecondaryMutedSlate)
                                }
                            }
                        }
                    }
                }
            }
        }

        val doneCount = careerMilestones.count { it.status == "COMPLETED" }
        var showMilestones by remember { mutableStateOf(false) }
        ExpandableDetailSection(
            title = "Career milestones",
            subtitle = "$doneCount of ${careerMilestones.size} achieved",
            expanded = showMilestones,
            onToggle = { showMilestones = !showMilestones },
            badgeText = "$doneCount/${careerMilestones.size}"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                careerMilestones.forEach { milestone ->
                    val isDone = milestone.status == "COMPLETED"
                    val isActive = milestone.status == "ACTIVE"
                    val accent = when {
                        isDone -> StatusPositive
                        isActive -> AccentMutedBlue
                        else -> TextSecondaryMutedSlate
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, if (isDone || isActive) accent.copy(alpha = 0.80f) else BorderHairline), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Outlined.CheckCircle else if (isActive) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = milestone.status,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(milestone.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimaryInk)
                            Text(milestone.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
                        }
                        Text(milestone.status, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = accent)
                    }
                }
            }
        }

        // 4. Plan, Quotas & Google Play Billing (hidden while free full-access mode is active)
        if (!MonetizationConfig.FREE_FULL_ACCESS_MODE) {
            var showUsageAndPlanDetails by remember { mutableStateOf(false) }
            Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val hasPro = tierAccess.isPro
            val hasPaidUnlock = entitlementState.hasAnyPaidUnlock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SUBSCRIPTION & USAGE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                    color = AccentMutedBlue
                )
                Text(
                    text = entitlementState.displayBadge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (hasPaidUnlock) StatusPositive else TextSecondaryMutedSlate
                )
            }

            if (entitlementState.statusDetail.isNotBlank()) {
                Text(
                    text = entitlementState.statusDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }

            val normalizedQuota = remember(monthlyUsage) { monthlyUsage.normalizedForCurrentMonth() }
            val capabilities = when {
                hasPro -> SubscriptionTierManager.PRO_CAPABILITIES
                tierAccess.hasCareerReport -> SubscriptionTierManager.CAREER_REPORT_CAPABILITIES
                else -> SubscriptionTierManager.FREE_CAPABILITIES
            }

            ExpandableDetailSection(
                title = "Monthly usage & plan details",
                subtitle = if (hasPro) "Unlimited Pro access" else "${normalizedQuota.remainingCareerAnalyses(false)}/${MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH} career analyses left this month",
                expanded = showUsageAndPlanDetails,
                onToggle = { showUsageAndPlanDetails = !showUsageAndPlanDetails }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "MONTHLY USAGE (${normalizedQuota.periodKey})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextSecondaryMutedSlate
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Career Analyses", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                            Text(
                                text = if (hasPro) "Unlimited (Pro)" else "${normalizedQuota.remainingCareerAnalyses(false)} / ${MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH} left",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasPro) StatusPositive else AccentMutedBlue
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ask Horizon & Mock Interviews", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                            Text(
                                text = if (hasPro) "Unlimited (Pro)" else "${normalizedQuota.remainingAiAdvisorRequests(false)} / ${MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH} left",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (hasPro) StatusPositive else AccentMutedBlue
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Job Description Matches", style = MaterialTheme.typography.bodySmall, color = TextPrimaryInk)
                            Text(
                                text = if (tierAccess.hasCareerReport) "Unlimited" else "${normalizedQuota.remainingJobAnalyses(false)} / ${MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH} left",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (tierAccess.hasCareerReport) StatusPositive else AccentMutedBlue
                            )
                        }
                    }

                    Text(
                        text = when {
                            hasPro -> "Active Horizon Pro Capabilities:"
                            tierAccess.hasCareerReport -> "Active Career Intelligence Report Unlocks:"
                            else -> "Included Free Capabilities:"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                    capabilities.forEach { cap ->
                        Text("• $cap", style = MaterialTheme.typography.bodySmall, color = TextSecondaryMutedSlate)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceSecondary)
                            .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = SubscriptionTierManager.GOOGLE_PLAY_BILLING_NOTICE,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = TextSecondaryMutedSlate
                        )
                    }
                }
            }

            Button(
                onClick = { viewModel.openPricingScreen() },
                colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("profile_view_plans_button")
            ) {
                Text(
                    text = if (hasPro) "Manage Horizon Plans" else "View Plans & Upgrade to Pro",
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                border = BorderStroke(1.dp, BorderHairline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("profile_restore_purchases_button")
            ) {
                Text(
                    text = "Restore Google Play Purchases",
                    color = AccentMutedBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        }

        if (progressHistory.isNotEmpty()) {
            var showProgressChart by remember { mutableStateOf(false) }
            ExpandableDetailSection(
                title = "Readiness trend over time",
                subtitle = "${progressHistory.size} recorded snapshot${if (progressHistory.size == 1) "" else "s"}",
                expanded = showProgressChart,
                onToggle = { showProgressChart = !showProgressChart }
            ) {
                ProgressTimelineCard(snapshots = progressHistory)
            }
        }

        // 5. Account, Preferences & Privacy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .saharaCardSurface(RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    viewModel.setDailyAlertsEnabled(context, true)
                } else {
                    viewModel.setDailyAlertsEnabled(context, false)
                    Toast.makeText(context, "Allow notifications in system settings for daily updates.", Toast.LENGTH_SHORT).show()
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ACCOUNT & PREFERENCES", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = TextSecondaryMutedSlate)
                Text(
                    userEmail.ifBlank { "Google Account" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Automatic Career & Layoff Alerts",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (dailyAlertsEnabled) {
                            if (isDailyWorkScheduled) {
                                "Active • Automatic updates every ~6h (3–4x daily)"
                            } else {
                                "Automatic updates every ~6h (3–4x daily)"
                            }
                        } else {
                            "Paused • Enable for automatic 3–4x daily market alerts"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryMutedSlate,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = dailyAlertsEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DailyCareerNotifications.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.setDailyAlertsEnabled(context, enabled)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = StatusPositive,
                        uncheckedThumbColor = TextSecondaryMutedSlate,
                        uncheckedTrackColor = CardWhite,
                        uncheckedBorderColor = BorderHairline
                    ),
                    modifier = Modifier.testTag("profile_daily_alerts_switch")
                )
            }

            // Workspace & Sync Status Summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceSecondary)
                    .border(BorderStroke(1.dp, BorderHairline), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("profile_system_health_card"),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val healthLabel = if (systemReadiness.isFullyReady) "Synced & Ready" else "Offline Mode"
                val healthColor = if (systemReadiness.isFullyReady) StatusPositive else AccentMutedBlue
                val advisorStatus = when (systemReadiness.aiCircuitState) {
                    com.example.core.CircuitState.CLOSED -> "Online"
                    com.example.core.CircuitState.HALF_OPEN -> "Checking"
                    com.example.core.CircuitState.OPEN -> "Paused briefly"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Workspace & Sync Status",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimaryInk
                    )
                    Text(
                        text = healthLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = healthColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Cloud Backup: ${if (systemReadiness.cloudSyncActive) "Connected" else "Local"} • Offline Cache: ${if (systemReadiness.localDbReady) "Ready" else "Unavailable"} • AI Advisor: $advisorStatus",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
                Text(
                    text = "Daily AI Guidance: ${aiUsage.callsToday} of ${aiUsage.dailyCallLimit} used • ${aiUsage.cacheHitsToday} instant answers",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondaryMutedSlate
                )
            }

            OutlinedButton(
                onClick = { showPrivacyDialog = true },
                border = BorderStroke(1.dp, BorderHairline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("profile_privacy_policy_button")
            ) {
                Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.privacy_policy),
                    color = AccentMutedBlue,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = {
                    viewModel.clearLocalUserSession(context)
                    signOutFromFirebase(credentialManager = credentialManager, scope = coroutineScope)
                },
                border = BorderStroke(1.dp, AccentMutedBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = AccentMutedBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sign_out),
                    color = AccentMutedBlue,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!deleteAccountError.isNullOrBlank()) {
                Text(deleteAccountError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = StatusError)
            }

            OutlinedButton(
                onClick = {
                    viewModel.clearDeleteAccountError()
                    showDeleteConfirmDialog = true
                },
                enabled = !isDeletingAccount,
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("delete_account_button")
            ) {
                if (isDeletingAccount) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = StatusError, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Deleting Account & Data...", color = StatusError, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = StatusError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.delete_account),
                        color = StatusError,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = "Horizon Map • Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondaryMutedSlate,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp)
                .testTag("profile_version_footer")
        )

        Spacer(modifier = Modifier.height(72.dp))
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showAddProjectDialog) {
        val dialogFieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentMutedBlue,
            unfocusedBorderColor = BorderHairline,
            focusedContainerColor = SurfaceSecondary,
            unfocusedContainerColor = SurfaceSecondary
        )
        AlertDialog(
            onDismissRequest = { showAddProjectDialog = false },
            containerColor = CardWhite,
            shape = RoundedCornerShape(18.dp),
            title = { Text("Log Portfolio Project", fontWeight = FontWeight.SemiBold, color = TextPrimaryInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = projectTitleInput,
                        onValueChange = { projectTitleInput = it },
                        label = { Text("Project Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = dialogFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = projectSummaryInput,
                        onValueChange = { projectSummaryInput = it },
                        label = { Text("Summary & Impact") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = dialogFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = projectUrlInput,
                        onValueChange = { projectUrlInput = it },
                        label = { Text("GitHub / Demo URL (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimaryInk),
                        colors = dialogFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCompletedPortfolioProject(
                            spec = null,
                            customTitle = projectTitleInput,
                            customSummary = projectSummaryInput,
                            repoUrl = projectUrlInput
                        )
                        projectTitleInput = ""
                        projectSummaryInput = ""
                        projectUrlInput = ""
                        showAddProjectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentMutedBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Save Project", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProjectDialog = false }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text("Cancel", color = TextSecondaryMutedSlate)
                }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = CardWhite,
            shape = RoundedCornerShape(18.dp),
            title = { Text("Delete Account & Cloud Data?", fontWeight = FontWeight.SemiBold, color = TextPrimaryInk) },
            text = {
                Text(
                    "This permanently deletes your Explorer Profile, portfolio projects, saved roles, job analyses, career expeditions in Cloud Firestore, and your Firebase Auth account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryMutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.deleteAccountAndData(activity = context as? Activity, credentialManager = credentialManager)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("confirm_delete_account_button")
                ) {
                    Text("Permanently Delete", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text("Cancel", color = AccentMutedBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}
