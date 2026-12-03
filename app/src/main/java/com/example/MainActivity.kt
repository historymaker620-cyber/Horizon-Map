package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.billing.HorizonBillingManager
import com.example.data.CareerReadinessCalculator
import com.example.data.MonetizationConfig
import com.example.data.SkillGapLocalRepository
import com.example.data.db.AppDatabase
import com.example.data.firebase.HorizonFirestoreRepository
import com.example.firebase.configureAppCheck
import com.example.notifications.DailyCareerNotifications
import com.example.notifications.DailyNotificationScheduler
import com.example.ui.components.ApplicationReadinessDialog
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.GoalSimulatorDialog
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.SaharaBackground
import com.example.ui.components.SkillVerificationDialog
import com.example.ui.components.UpgradePaywallDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorizonMapViewModel
import com.example.ui.viewmodel.Screen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkScreen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        pendingDeepLinkScreen = intent?.getStringExtra(DailyCareerNotifications.EXTRA_OPEN_SCREEN)
        applyEdgeToEdgeTheme()
        setContent {
            MyApplicationTheme {
                AppContent(
                    pendingDeepLinkScreen = pendingDeepLinkScreen,
                    onConsumeDeepLink = { pendingDeepLinkScreen = null },
                    onExitApp = { finish() }
                )
            }
        }
    }

    private fun applyEdgeToEdgeTheme() {
        val barStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLinkScreen = intent.getStringExtra(DailyCareerNotifications.EXTRA_OPEN_SCREEN)
    }
}

@Composable
fun AppContent(
    pendingDeepLinkScreen: String? = null,
    onConsumeDeepLink: () -> Unit = {},
    onExitApp: () -> Unit
) {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { /* authStateFlow updates currentUser automatically */ }
        )
    } else {
        key(user.uid) {
            val viewModel: HorizonMapViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        val repository = HorizonFirestoreRepository(db, Firebase.auth)
                        val skillGapLocalRepository = SkillGapLocalRepository(
                            AppDatabase.getDatabase(app).skillGapDao()
                        )
                        HorizonMapViewModel(
                            firestoreRepository = repository,
                            currentUserId = user.uid,
                            userDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Explorer",
                            userEmailValue = user.email ?: "",
                            skillGapLocalRepository = skillGapLocalRepository
                        )
                    }
                }
            )

            val context = LocalContext.current
            val activity = context as? Activity
            val lifecycleOwner = LocalLifecycleOwner.current
            val billingManager = remember(user.uid) {
                HorizonBillingManager(context = context, userId = user.uid)
            }
            val billingSnapshot by billingManager.snapshot.collectAsStateWithLifecycle()

            LaunchedEffect(billingSnapshot) {
                viewModel.applyBillingSnapshot(billingSnapshot)
            }

            DisposableEffect(lifecycleOwner, billingManager) {
                billingManager.startConnectionAndSync()
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        billingManager.refreshPurchasesAndCatalog(explicitUserRestore = false)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    billingManager.endConnection()
                }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.syncDailyNotifications(context)
            }

            val activeTargetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()

            LaunchedEffect(user.uid) {
                viewModel.loadSavedProfilePhoto(context)
                viewModel.syncDailyNotifications(context)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    DailyNotificationScheduler.isDailyAlertsEnabled(context) &&
                    !DailyCareerNotifications.hasNotificationPermission(context) &&
                    !DailyNotificationScheduler.wasPermissionPrompted(context)
                ) {
                    DailyNotificationScheduler.markPermissionPrompted(context)
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            LaunchedEffect(activeTargetCareer) {
                DailyNotificationScheduler.updateTargetCareer(context.applicationContext, activeTargetCareer)
            }

            AuthenticatedAppScaffold(
                viewModel = viewModel,
                pendingDeepLinkScreen = pendingDeepLinkScreen,
                onConsumeDeepLink = onConsumeDeepLink,
                onPurchaseProduct = { productId -> billingManager.launchPurchase(activity, productId) },
                onRestorePurchases = { billingManager.refreshPurchasesAndCatalog(explicitUserRestore = true) },
                onClearBillingBanner = { billingManager.clearBanner() },
                onExitApp = onExitApp
            )
        }
    }
}

@Composable
fun AuthenticatedAppScaffold(
    viewModel: HorizonMapViewModel,
    pendingDeepLinkScreen: String?,
    onConsumeDeepLink: () -> Unit,
    onPurchaseProduct: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onClearBillingBanner: () -> Unit,
    onExitApp: () -> Unit
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeCelebration by viewModel.activeCelebration.collectAsStateWithLifecycle()
    val activeVerificationQuiz by viewModel.activeVerificationQuiz.collectAsStateWithLifecycle()
    val isVerificationQuizLoading by viewModel.isVerificationQuizLoading.collectAsStateWithLifecycle()
    val profileSkills by viewModel.userProfileSkills.collectAsStateWithLifecycle()
    val activeTargetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val activePaywallFeature by viewModel.activePaywallFeature.collectAsStateWithLifecycle()
    val billingSnapshot by viewModel.billingSnapshot.collectAsStateWithLifecycle()
    val showReadinessModal by viewModel.showReadinessCheckModal.collectAsStateWithLifecycle()
    val readinessCheck by viewModel.applicationReadinessCheck.collectAsStateWithLifecycle()
    val isReadinessCheckLoading by viewModel.isReadinessCheckLoading.collectAsStateWithLifecycle()
    val showGoalSimulatorModal by viewModel.showGoalSimulatorModal.collectAsStateWithLifecycle()
    val goalSelectedSkills by viewModel.goalSimulatorSelectedSkills.collectAsStateWithLifecycle()
    val goalSimulationResult by viewModel.goalSimulationResult.collectAsStateWithLifecycle()
    val neededSkills by viewModel.userProfileNeededSkills.collectAsStateWithLifecycle()

    LaunchedEffect(pendingDeepLinkScreen) {
        if (pendingDeepLinkScreen == DailyCareerNotifications.TARGET_MARKET_PULSE) {
            viewModel.openMarketSignals()
            onConsumeDeepLink()
        }
    }

    BackHandler(enabled = true) {
        if (currentScreen == Screen.Loading) {
            // Do not interrupt active calculation
        } else {
            val handled = viewModel.navigateBack()
            if (!handled) {
                onExitApp()
            }
        }
    }

    val showAskHorizonFab = currentScreen == Screen.Landing

    SaharaBackground {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            topBar = {
                TopHeaderBar(
                    viewModel = viewModel,
                    currentScreen = currentScreen,
                    onNavigate = { viewModel.setScreen(it) }
                )
            },
            bottomBar = {
                if (currentScreen != Screen.Loading) {
                    BottomNavigationBar(
                        currentScreen = currentScreen,
                        onNavigate = { viewModel.setScreen(it) }
                    )
                }
            },
            floatingActionButton = {
                if (showAskHorizonFab) {
                    LiquidGlassButton(
                        text = "Ask Horizon",
                        icon = Icons.Outlined.AutoAwesome,
                        contentDescription = "Ask Horizon AI Advisor",
                        onClick = { viewModel.setScreen(Screen.CareerChat) },
                        modifier = Modifier.testTag("ask_horizon_fab")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                when (currentScreen) {
                    Screen.Landing -> LandingScreen(viewModel = viewModel)
                    Screen.AnalysisForm -> AnalysisFormScreen(viewModel = viewModel)
                    Screen.Loading -> LoadingScreen(viewModel = viewModel)
                    Screen.Results -> ResultsScreen(viewModel = viewModel)
                    Screen.History -> HistoryScreen(viewModel = viewModel)
                    Screen.MarketPulse -> MarketPulseScreen(viewModel = viewModel)
                    Screen.LearningPath -> LearningPathScreen(viewModel = viewModel)
                    Screen.CoursePath -> CoursePathScreen(viewModel = viewModel)
                    Screen.TalentOasis -> TalentOasisScreen(viewModel = viewModel)
                    Screen.CareerChat -> CareerChatScreen(viewModel = viewModel)
                    Screen.Profile -> ProfileScreen(
                        viewModel = viewModel,
                        onRestorePurchases = onRestorePurchases
                    )
                    Screen.Pricing -> PricingScreen(
                        viewModel = viewModel,
                        onPurchaseProduct = onPurchaseProduct,
                        onRestorePurchases = onRestorePurchases,
                        onClearBillingBanner = onClearBillingBanner
                    )
                }

                activeCelebration?.let { celebration ->
                    CelebrationOverlay(
                        event = celebration,
                        onDismiss = { viewModel.dismissCelebration() }
                    )
                }

                if (activeVerificationQuiz != null || isVerificationQuizLoading) {
                    SkillVerificationDialog(
                        quiz = activeVerificationQuiz,
                        isLoading = isVerificationQuizLoading,
                        onDismiss = { viewModel.dismissSkillVerification() },
                        onComplete = { skillName, passed ->
                            viewModel.completeSkillVerification(skillName, passed)
                        }
                    )
                }

                if (!MonetizationConfig.FREE_FULL_ACCESS_MODE) {
                    activePaywallFeature?.let { feature ->
                        UpgradePaywallDialog(
                            feature = feature,
                            billingSnapshot = billingSnapshot,
                            onDismiss = { viewModel.dismissPaywall() },
                            onPurchaseProduct = onPurchaseProduct,
                            onViewFullPlans = { viewModel.openPricingScreen() },
                            onRestorePurchases = onRestorePurchases
                        )
                    }
                }

                if (showReadinessModal) {
                    ApplicationReadinessDialog(
                        check = readinessCheck,
                        isLoading = isReadinessCheckLoading,
                        onDismiss = { viewModel.dismissReadinessCheck() },
                        onOpenRoadmap = { viewModel.setScreen(Screen.LearningPath) }
                    )
                }

                if (showGoalSimulatorModal) {
                    val requiredForTarget = remember(activeTargetCareer, profileSkills, neededSkills) {
                        val req = CareerReadinessCalculator.getRequiredSkillsForCareer(activeTargetCareer)
                        val ownedLower = profileSkills.map { it.lowercase() }.toSet()
                        (neededSkills + req).distinctBy { it.lowercase() }.filter { !ownedLower.contains(it.lowercase()) }
                    }
                    GoalSimulatorDialog(
                        targetCareer = activeTargetCareer,
                        candidateSkills = requiredForTarget.ifEmpty { listOf("PyTorch", "Docker", "Kubernetes", "System Design") },
                        selectedSkills = goalSelectedSkills,
                        result = goalSimulationResult,
                        onToggleSkill = { viewModel.toggleGoalSimulatorSkill(it) },
                        onDismiss = { viewModel.dismissGoalSimulator() }
                    )
                }
                }
            }
        }
    }
}

@Composable
fun TopHeaderBar(
    viewModel: HorizonMapViewModel,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val targetCareer by viewModel.targetCareer.collectAsStateWithLifecycle()
    val profilePhotoBitmap by viewModel.profilePhotoBitmap.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigate(Screen.Landing) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Horizon Map Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(32.dp)
                        .border(BorderStroke(1.dp, BorderHairline), shape = CircleShape)
                        .clip(CircleShape)
                )

                val screenSubtitle = when (currentScreen) {
                    Screen.Landing -> "Atlas • $targetCareer"
                    Screen.AnalysisForm -> "Analyze Tools"
                    Screen.Loading -> "Analyzing..."
                    Screen.Results -> "Skill Gaps • $targetCareer"
                    Screen.History -> "History & Pipeline"
                    Screen.MarketPulse -> "Market Pulse"
                    Screen.LearningPath -> "Roadmap • $targetCareer"
                    Screen.CoursePath -> "Course Syllabus"
                    Screen.TalentOasis -> "Market Oasis"
                    Screen.CareerChat -> "AI Advisor"
                    Screen.Profile -> "Explorer Profile"
                    Screen.Pricing -> "Horizon Plans"
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HORIZON MAP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp
                        ),
                        color = TextPrimaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = screenSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentMutedBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentScreen != Screen.Landing && currentScreen != Screen.Loading) {
                    IconButton(
                        onClick = { onNavigate(Screen.CareerChat) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_ask_horizon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Ask Horizon AI Advisor",
                            tint = if (currentScreen == Screen.CareerChat) AccentMutedBlue else TextSecondaryMutedSlate
                        )
                    }
                }

                IconButton(
                    onClick = { onNavigate(Screen.History) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("header_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Career History",
                        tint = if (currentScreen == Screen.History) AccentMutedBlue else TextSecondaryMutedSlate
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onNavigate(Screen.Profile) }
                        .testTag("header_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (currentScreen == Screen.Profile) AccentMutedBlue else SurfaceSecondary)
                            .border(
                                BorderStroke(
                                    width = 1.dp,
                                    color = if (currentScreen == Screen.Profile) AccentMutedBlue else BorderHairline
                                ),
                                CircleShape
                            ),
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
                            val initials = userName.trim().split(" ").filter { it.isNotBlank() }.let { parts ->
                                if (parts.size >= 2) "${parts[0].first()}${parts[1].first()}".uppercase()
                                else userName.take(2).uppercase().ifBlank { "EX" }
                            }
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                color = if (currentScreen == Screen.Profile) Color.White else TextPrimaryInk
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderHairline)
        )
    }
}

private data class BottomNavDestination(
    val label: String,
    val targetScreen: Screen,
    val isActive: Boolean,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
)

@Composable
fun BottomNavigationBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val destinations = listOf(
        BottomNavDestination(
            label = "Atlas",
            targetScreen = Screen.Landing,
            isActive = currentScreen == Screen.Landing,
            activeIcon = Icons.Filled.Explore,
            inactiveIcon = Icons.Outlined.Explore,
            testTag = "nav_atlas"
        ),
        BottomNavDestination(
            label = "Analyze",
            targetScreen = Screen.AnalysisForm,
            isActive = currentScreen == Screen.AnalysisForm || currentScreen == Screen.Results,
            activeIcon = Icons.Filled.Analytics,
            inactiveIcon = Icons.Outlined.Analytics,
            testTag = "nav_analyze"
        ),
        BottomNavDestination(
            label = "Roadmap",
            targetScreen = Screen.LearningPath,
            isActive = currentScreen == Screen.LearningPath || currentScreen == Screen.CoursePath,
            activeIcon = Icons.Filled.Route,
            inactiveIcon = Icons.Outlined.Route,
            testTag = "nav_roadmap"
        ),
        BottomNavDestination(
            label = "Oasis",
            targetScreen = Screen.TalentOasis,
            isActive = currentScreen == Screen.TalentOasis || currentScreen == Screen.MarketPulse,
            activeIcon = Icons.Filled.Diamond,
            inactiveIcon = Icons.Outlined.Diamond,
            testTag = "nav_oasis"
        ),
        BottomNavDestination(
            label = "Profile",
            targetScreen = Screen.Profile,
            isActive = currentScreen == Screen.Profile || currentScreen == Screen.History || currentScreen == Screen.Pricing,
            activeIcon = Icons.Filled.Person,
            inactiveIcon = Icons.Outlined.Person,
            testTag = "nav_profile"
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CardWhite)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(color = BorderHairline, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { item ->
                val pillColor by animateColorAsState(
                    targetValue = if (item.isActive) SurfaceSecondary else Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "navPillColor_${item.label}"
                )
                val pillBorderColor by animateColorAsState(
                    targetValue = if (item.isActive) BorderHairline else Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "navPillBorder_${item.label}"
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = if (item.isActive) 24.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "navIndicator_${item.label}"
                )
                val contentColor = if (item.isActive) AccentMutedBlue else TextSecondaryMutedSlate

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillColor)
                        .border(BorderStroke(1.dp, pillBorderColor), RoundedCornerShape(10.dp))
                        .clickable { onNavigate(item.targetScreen) }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(AccentMutedBlue)
                    )
                    Icon(
                        imageVector = if (item.isActive) item.activeIcon else item.inactiveIcon,
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (item.isActive) FontWeight.SemiBold else FontWeight.Medium,
                            letterSpacing = 0.sp
                        ),
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
