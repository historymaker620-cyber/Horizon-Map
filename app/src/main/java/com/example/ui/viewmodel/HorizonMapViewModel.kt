package com.example.ui.viewmodel

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.deleteFirebaseAccountWithReauth
import com.example.billing.BillingSnapshot
import com.example.core.AiGateway
import com.example.core.AiTraceEvent
import com.example.core.AiTraceRecorder
import com.example.core.AiUsageSnapshot
import com.example.core.ErrorSanitizer
import com.example.core.ReadinessMonitor
import com.example.core.StructuredLogger
import com.example.core.SystemReadinessSnapshot
import com.example.data.*
import com.example.data.db.SkillGapAnalysisWithItems
import com.example.data.db.TargetRoleEntity
import com.example.data.db.UserSkillEntity
import com.example.data.firebase.HorizonFirestoreRepository
import com.example.notifications.DailyNotificationScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

enum class ChatMode(val label: String) {
    ADVISOR("Advisor Chat"),
    MOCK_INTERVIEW("Mock Interview")
}

enum class Screen {
    Landing,
    AnalysisForm,
    Loading,
    Results,
    History,
    MarketPulse,
    LearningPath,
    CoursePath,
    TalentOasis,
    CareerChat,
    Profile,
    Pricing
}

enum class AnalyzeMode(val label: String) {
    SKILL_GAP("Skill Gap Analyst"),
    CAREER_DISCOVERY("Careers Suit Me"),
    COMPARE_CAREERS("Compare"),
    RESUME_ANALYSIS("Resume Report"),
    JOB_DESCRIPTION("Job Match")
}

enum class OasisSectionMode(val label: String) {
    ROLES("Opportunity Roles"),
    SIGNALS("Market Signals")
}

enum class RoadmapViewMode(val label: String) {
    STEP_BY_STEP("Step-by-Step"),
    OVERVIEW("Overview"),
    MAP("Map")
}

class HorizonMapViewModel(
    private val firestoreRepository: HorizonFirestoreRepository,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmailValue: String,
    private val skillGapLocalRepository: SkillGapLocalRepository? = null
) : ViewModel() {

    private val _isCloudSynced = MutableStateFlow(false)
    val isCloudSynced: StateFlow<Boolean> = _isCloudSynced.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private fun <T> Flow<T>.handleFirestoreErrors(label: String, fallback: T): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        StructuredLogger.warn(TAG, "firestore_observe_error", fields = mapOf("collection" to label), error = rootError)
        ReadinessMonitor.update(cloudSyncActive = false)
        _syncError.value = ErrorSanitizer.toUserMessage(rootError, fallback = "Failed to sync $label. Local data remains available.")
        emit(fallback)
    }

    val aiUsageSnapshot: StateFlow<AiUsageSnapshot> = AiGateway.shared.rateLimiter.usageFlow
    val readinessSnapshot: StateFlow<SystemReadinessSnapshot> = ReadinessMonitor.status
    val recentAiTraces: StateFlow<List<AiTraceEvent>> = AiTraceRecorder.recentTraces

    // Real-time Firestore collections
    val history: StateFlow<List<AnalysisResult>> = firestoreRepository.observeExpeditions(currentUserId)
        .handleFirestoreErrors("expeditions", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val portfolioProjects: StateFlow<List<PortfolioProject>> = firestoreRepository.observeProjects(currentUserId)
        .handleFirestoreErrors("projects", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedRoles: StateFlow<List<SavedRole>> = firestoreRepository.observeSavedRoles(currentUserId)
        .handleFirestoreErrors("saved roles", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val jobAnalyses: StateFlow<List<JobAnalysisReport>> = firestoreRepository.observeJobAnalyses(currentUserId)
        .handleFirestoreErrors("job analyses", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val applications: StateFlow<List<ApplicationEntry>> = firestoreRepository.observeApplications(currentUserId)
        .handleFirestoreErrors("applications", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val progressHistory: StateFlow<List<ProgressSnapshot>> = firestoreRepository.observeProgressHistory(currentUserId)
        .handleFirestoreErrors("progress history", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Local Room Skill Gap Persistence Flows
    val localUserSkills: StateFlow<List<UserSkillEntity>> = (
        skillGapLocalRepository?.observeUserSkills(currentUserId) ?: flowOf(emptyList())
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localActiveTargetRole: StateFlow<TargetRoleEntity?> = (
        skillGapLocalRepository?.observeActiveTargetRole(currentUserId) ?: flowOf(null)
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val localSkillGapAnalyses: StateFlow<List<SkillGapAnalysisWithItems>> = (
        skillGapLocalRepository?.observeAnalysesWithItems(currentUserId) ?: flowOf(emptyList())
        ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Navigation & section sub-modes
    private val _currentScreen = MutableStateFlow(Screen.Landing)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _analyzeMode = MutableStateFlow(AnalyzeMode.SKILL_GAP)
    val analyzeMode: StateFlow<AnalyzeMode> = _analyzeMode.asStateFlow()

    private val _oasisMode = MutableStateFlow(OasisSectionMode.ROLES)
    val oasisMode: StateFlow<OasisSectionMode> = _oasisMode.asStateFlow()

    private val _roadmapViewMode = MutableStateFlow(RoadmapViewMode.STEP_BY_STEP)
    val roadmapViewMode: StateFlow<RoadmapViewMode> = _roadmapViewMode.asStateFlow()

    // Core Explorer Profile State
    private val _userName = MutableStateFlow(userDisplayName.ifBlank { "Explorer" })
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow(userEmailValue)
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _profilePhotoBitmap = MutableStateFlow<ImageBitmap?>(null)
    val profilePhotoBitmap: StateFlow<ImageBitmap?> = _profilePhotoBitmap.asStateFlow()

    private val _targetCareer = MutableStateFlow("Machine Learning Engineer")
    val targetCareer: StateFlow<String> = _targetCareer.asStateFlow()

    private val _experienceLevel = MutableStateFlow("Intermediate")
    val experienceLevel: StateFlow<String> = _experienceLevel.asStateFlow()

    // Monetization, Entitlements, Quotas & Billing State
    private val _entitlementState = MutableStateFlow(EntitlementState())
    val entitlementState: StateFlow<EntitlementState> = _entitlementState.asStateFlow()

    val subscriptionTier: StateFlow<SubscriptionTier> = _entitlementState
        .map {
            if (MonetizationConfig.FREE_FULL_ACCESS_MODE) SubscriptionTier.PRO else it.effectiveSubscriptionTier
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            if (MonetizationConfig.FREE_FULL_ACCESS_MODE) SubscriptionTier.PRO else SubscriptionTier.FREE
        )

    val tierAccess: StateFlow<TierFeatureAccess> = _entitlementState
        .map { SubscriptionTierManager.getAccess(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SubscriptionTierManager.getAccess(EntitlementState()))

    private val _monthlyUsage = MutableStateFlow(MonthlyUsageQuota())
    val monthlyUsage: StateFlow<MonthlyUsageQuota> = _monthlyUsage.asStateFlow()

    private val _billingSnapshot = MutableStateFlow(BillingSnapshot())
    val billingSnapshot: StateFlow<BillingSnapshot> = _billingSnapshot.asStateFlow()

    private val _activePaywallFeature = MutableStateFlow<GatedFeature?>(null)
    val activePaywallFeature: StateFlow<GatedFeature?> = _activePaywallFeature.asStateFlow()

    private val _dailyAlertsEnabled = MutableStateFlow(true)
    val dailyAlertsEnabled: StateFlow<Boolean> = _dailyAlertsEnabled.asStateFlow()

    private val _isDailyWorkScheduled = MutableStateFlow(false)
    val isDailyWorkScheduled: StateFlow<Boolean> = _isDailyWorkScheduled.asStateFlow()

    private var workStatusObserverJob: Job? = null

    private val _isSkillGapAiRefining = MutableStateFlow(false)
    val isSkillGapAiRefining: StateFlow<Boolean> = _isSkillGapAiRefining.asStateFlow()

    private var skillGapRunCounter = 0L

    private val _userProfileSkills = MutableStateFlow(listOf("Python", "Git", "SQL"))
    val userProfileSkills: StateFlow<List<String>> = _userProfileSkills.asStateFlow()

    private val _verifiedSkills = MutableStateFlow<Set<String>>(emptySet())
    val verifiedSkills: StateFlow<Set<String>> = _verifiedSkills.asStateFlow()

    private val _userProfileNeededSkills = MutableStateFlow(listOf("Machine Learning", "PyTorch", "Docker"))
    val userProfileNeededSkills: StateFlow<List<String>> = _userProfileNeededSkills.asStateFlow()

    private val _userProfileGoals = MutableStateFlow("Transition into a production Machine Learning Engineer role with end-to-end portfolio proof")
    val userProfileGoals: StateFlow<String> = _userProfileGoals.asStateFlow()

    private val _userProfileCompletedCourses = MutableStateFlow(listOf("Python Foundations"))
    val userProfileCompletedCourses: StateFlow<List<String>> = _userProfileCompletedCourses.asStateFlow()

    private val _unlockedBadgeIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedBadgeIds: StateFlow<Set<String>> = _unlockedBadgeIds.asStateFlow()

    private val _completedStepKeys = MutableStateFlow<Set<String>>(emptySet())
    val completedStepKeys: StateFlow<Set<String>> = _completedStepKeys.asStateFlow()

    private val _userXP = MutableStateFlow(120)
    val userXP: StateFlow<Int> = _userXP.asStateFlow()

    private val _userStreak = MutableStateFlow(5)
    val userStreak: StateFlow<Int> = _userStreak.asStateFlow()

    private val _activeCelebration = MutableStateFlow<CelebrationEvent?>(null)
    val activeCelebration: StateFlow<CelebrationEvent?> = _activeCelebration.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    // Analyze Forms
    val currentRole = MutableStateFlow("Software Developer")
    val targetRole = MutableStateFlow("Machine Learning Engineer")
    val formExperienceLevel = MutableStateFlow("Intermediate")
    val currentSkillsInput = MutableStateFlow("")
    val resumeInput = MutableStateFlow("")
    val useAiRoadmap = MutableStateFlow(true)
    val weeklyHours = MutableStateFlow("10")

    // Job Description Form Inputs
    val jdTitleInput = MutableStateFlow("")
    val jdCompanyInput = MutableStateFlow("")
    val jdTextInput = MutableStateFlow("")

    // Analyze Intelligence Outputs
    private val _activeResult = MutableStateFlow<AnalysisResult?>(null)
    val activeResult: StateFlow<AnalysisResult?> = _activeResult.asStateFlow()

    private val _discoveryMatches = MutableStateFlow<List<CareerDiscoveryMatch>>(emptyList())
    val discoveryMatches: StateFlow<List<CareerDiscoveryMatch>> = _discoveryMatches.asStateFlow()

    private val _isDiscoveryLoading = MutableStateFlow(false)
    val isDiscoveryLoading: StateFlow<Boolean> = _isDiscoveryLoading.asStateFlow()

    private val _resumeReport = MutableStateFlow<ResumeIntelligenceReport?>(null)
    val resumeReport: StateFlow<ResumeIntelligenceReport?> = _resumeReport.asStateFlow()

    private val _selectedPdfFileName = MutableStateFlow<String?>(null)
    val selectedPdfFileName: StateFlow<String?> = _selectedPdfFileName.asStateFlow()

    private val _isResumeLoading = MutableStateFlow(false)
    val isResumeLoading: StateFlow<Boolean> = _isResumeLoading.asStateFlow()

    private val _bulletRewrites = MutableStateFlow<List<BulletRewriteItem>>(emptyList())
    val bulletRewrites: StateFlow<List<BulletRewriteItem>> = _bulletRewrites.asStateFlow()

    private val _isBulletRewriting = MutableStateFlow(false)
    val isBulletRewriting: StateFlow<Boolean> = _isBulletRewriting.asStateFlow()

    private val _activeJobAnalysis = MutableStateFlow<JobAnalysisReport?>(null)
    val activeJobAnalysis: StateFlow<JobAnalysisReport?> = _activeJobAnalysis.asStateFlow()

    private val _isJobAnalysisLoading = MutableStateFlow(false)
    val isJobAnalysisLoading: StateFlow<Boolean> = _isJobAnalysisLoading.asStateFlow()

    // Pro / Premium Career Intelligence Tools State
    val compareRoleA = MutableStateFlow("Machine Learning Engineer")
    val compareRoleB = MutableStateFlow("AI Infrastructure & MLOps Engineer")

    private val _careerComparisonReport = MutableStateFlow<CareerComparisonReport?>(null)
    val careerComparisonReport: StateFlow<CareerComparisonReport?> = _careerComparisonReport.asStateFlow()

    private val _isComparisonLoading = MutableStateFlow(false)
    val isComparisonLoading: StateFlow<Boolean> = _isComparisonLoading.asStateFlow()

    private val _applicationReadinessCheck = MutableStateFlow<ApplicationReadinessCheck?>(null)
    val applicationReadinessCheck: StateFlow<ApplicationReadinessCheck?> = _applicationReadinessCheck.asStateFlow()

    private val _isReadinessCheckLoading = MutableStateFlow(false)
    val isReadinessCheckLoading: StateFlow<Boolean> = _isReadinessCheckLoading.asStateFlow()

    private val _showReadinessCheckModal = MutableStateFlow(false)
    val showReadinessCheckModal: StateFlow<Boolean> = _showReadinessCheckModal.asStateFlow()

    private val _showGoalSimulatorModal = MutableStateFlow(false)
    val showGoalSimulatorModal: StateFlow<Boolean> = _showGoalSimulatorModal.asStateFlow()

    private val _goalSimulatorSelectedSkills = MutableStateFlow<List<String>>(emptyList())
    val goalSimulatorSelectedSkills: StateFlow<List<String>> = _goalSimulatorSelectedSkills.asStateFlow()

    private val _goalSimulationResult = MutableStateFlow<GoalSimulationResult?>(null)
    val goalSimulationResult: StateFlow<GoalSimulationResult?> = _goalSimulationResult.asStateFlow()

    // Skill Verification Quiz Modal State
    private val _activeVerificationQuiz = MutableStateFlow<SkillVerificationQuiz?>(null)
    val activeVerificationQuiz: StateFlow<SkillVerificationQuiz?> = _activeVerificationQuiz.asStateFlow()

    private val _isVerificationQuizLoading = MutableStateFlow(false)
    val isVerificationQuizLoading: StateFlow<Boolean> = _isVerificationQuizLoading.asStateFlow()

    private val _terminalMessages = MutableStateFlow<List<String>>(emptyList())
    val terminalMessages: StateFlow<List<String>> = _terminalMessages.asStateFlow()

    private val _loadingHeader = MutableStateFlow("Calibrating Career Telemetry...")
    val loadingHeader: StateFlow<String> = _loadingHeader.asStateFlow()

    // Computed Career Navigation Flows
    val recommendedProjects: StateFlow<List<PortfolioProjectSpec>> = combine(
        _targetCareer,
        _userProfileSkills,
        portfolioProjects
    ) { target, owned, completed ->
        PortfolioProjectCatalog.recommendForProfile(
            targetCareer = target,
            ownedSkills = owned,
            completedProjectTitles = completed.map { it.title.lowercase() }.toSet()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PortfolioProjectCatalog.recommendForProfile("Machine Learning Engineer", listOf("Python", "SQL", "Git"))
    )

    val persistentRoadmap: StateFlow<List<PersistentRoadmapNode>> = combine(
        _targetCareer,
        _userProfileSkills,
        _userProfileNeededSkills,
        _experienceLevel,
        _completedStepKeys,
        portfolioProjects,
        tierAccess
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val target = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val owned = values[1] as List<String>
        @Suppress("UNCHECKED_CAST")
        val needed = values[2] as List<String>
        val exp = values[3] as String
        @Suppress("UNCHECKED_CAST")
        val stepKeys = values[4] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val projects = values[5] as List<PortfolioProject>
        val access = values[6] as TierFeatureAccess

        CareerReadinessCalculator.buildPersistentRoadmap(
            targetCareer = target,
            ownedSkills = owned,
            neededSkills = needed,
            experienceLevel = exp,
            completedStepKeys = stepKeys,
            completedProjects = projects,
            optimizeForMasteredSkills = access.canOptimizeDynamicRoadmap
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val careerReadiness: StateFlow<CareerReadinessReport> = combine(
        _targetCareer,
        _experienceLevel,
        _userProfileSkills,
        _userProfileNeededSkills,
        _userProfileGoals,
        _userProfileCompletedCourses,
        portfolioProjects,
        persistentRoadmap,
        _verifiedSkills
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val target = values[0] as String
        val exp = values[1] as String
        @Suppress("UNCHECKED_CAST")
        val owned = values[2] as List<String>
        @Suppress("UNCHECKED_CAST")
        val needed = values[3] as List<String>
        val goals = values[4] as String
        @Suppress("UNCHECKED_CAST")
        val courses = values[5] as List<String>
        @Suppress("UNCHECKED_CAST")
        val projects = values[6] as List<PortfolioProject>
        @Suppress("UNCHECKED_CAST")
        val roadmap = values[7] as List<PersistentRoadmapNode>
        @Suppress("UNCHECKED_CAST")
        val verified = values[8] as Set<String>

        CareerReadinessCalculator.evaluateReadiness(
            targetCareer = target,
            experienceLevel = exp,
            ownedSkills = owned,
            neededSkills = needed,
            goals = goals,
            completedCourses = courses,
            completedProjects = projects,
            completedStepCount = roadmap.count { it.isCompleted },
            totalRoadmapSteps = roadmap.size.coerceAtLeast(1),
            verifiedSkills = verified
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            ownedSkills = listOf("Python", "Git", "SQL"),
            neededSkills = listOf("Machine Learning", "PyTorch", "Docker"),
            goals = "Transition into a production Machine Learning Engineer role",
            completedCourses = listOf("Python Foundations"),
            completedProjects = emptyList(),
            completedStepCount = 1,
            totalRoadmapSteps = 7
        )
    )

    val nextBestStep: StateFlow<NextBestStep> = combine(
        _targetCareer,
        persistentRoadmap,
        careerReadiness,
        recommendedProjects,
        portfolioProjects
    ) { target, nodes, readiness, specs, projects ->
        val primary = specs.firstOrNull() ?: PortfolioProjectCatalog.PROJECTS.first()
        CareerReadinessCalculator.pickNextBestStep(
            targetCareer = target,
            roadmapNodes = nodes,
            readiness = readiness,
            recommendedProject = primary,
            completedProjectsCount = projects.size
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        NextBestStep(
            title = "Complete Machine Learning Foundations",
            phase = RoadmapPhase.LEARN,
            whyPriority = "Closing your primary target-role gap unlocks the next build milestone.",
            estimatedEffort = "1–2 weeks",
            prerequisites = listOf("Python", "SQL"),
            expectedReadinessImpact = "Technical Skills +15%",
            actionTarget = "roadmap"
        )
    )

    val journeyStages: StateFlow<List<JourneyStage>> = persistentRoadmap
        .map { CareerReadinessCalculator.buildJourneyStages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val careerMilestones: StateFlow<List<CareerMilestone>> = combine(
        _userProfileSkills,
        _targetCareer,
        portfolioProjects,
        persistentRoadmap,
        careerReadiness
    ) { skills, target, projects, nodes, readiness ->
        CareerReadinessCalculator.buildCareerMilestones(
            ownedSkills = skills,
            targetCareer = target,
            completedProjects = projects,
            completedStepsCount = nodes.count { it.isCompleted },
            readinessScore = readiness.overallScore
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val weeklyHorizonUpdate: StateFlow<WeeklyHorizonUpdate> = combine(
        careerReadiness,
        _userProfileSkills,
        persistentRoadmap,
        portfolioProjects,
        nextBestStep,
        progressHistory
    ) { values ->
        val readiness = values[0] as CareerReadinessReport
        @Suppress("UNCHECKED_CAST")
        val skills = values[1] as List<String>
        @Suppress("UNCHECKED_CAST")
        val nodes = values[2] as List<PersistentRoadmapNode>
        @Suppress("UNCHECKED_CAST")
        val projects = values[3] as List<PortfolioProject>
        val next = values[4] as NextBestStep
        @Suppress("UNCHECKED_CAST")
        val historyList = values[5] as List<ProgressSnapshot>

        CareerReadinessCalculator.buildWeeklyHorizonUpdate(
            currentReadinessScore = readiness.overallScore,
            currentSkillsCount = skills.size,
            completedStepsCount = nodes.count { it.isCompleted },
            completedProjectsCount = projects.size,
            nextBestStep = next,
            history = historyList
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        WeeklyHorizonUpdate(
            periodLabel = "ACTIVE SNAPSHOT",
            readinessScore = 0,
            readinessDelta = 0,
            skillsDelta = 0,
            completedStepsDelta = 0,
            projectsDelta = 0,
            milestoneHighlight = "Tracking your real career progress milestones.",
            nextPriority = "Complete Core Foundation"
        )
    )

    // Ask Horizon & Mock Interview State
    private val _chatMode = MutableStateFlow(ChatMode.ADVISOR)
    val chatMode: StateFlow<ChatMode> = _chatMode.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                "Ask about next skills, portfolio projects, or switch to Mock Interview.",
                false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _interviewFocus = MutableStateFlow(InterviewFocus.CORE_STACK)
    val interviewFocus: StateFlow<InterviewFocus> = _interviewFocus.asStateFlow()

    private val _interviewMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val interviewMessages: StateFlow<List<ChatMessage>> = _interviewMessages.asStateFlow()

    private val _isInterviewLoading = MutableStateFlow(false)
    val isInterviewLoading: StateFlow<Boolean> = _isInterviewLoading.asStateFlow()

    private val _interviewEvaluation = MutableStateFlow<InterviewEvaluation?>(null)
    val interviewEvaluation: StateFlow<InterviewEvaluation?> = _interviewEvaluation.asStateFlow()

    private val _activeAiModelName = MutableStateFlow(AnalysisService.activeModelDisplayName)
    val activeAiModelName: StateFlow<String> = _activeAiModelName.asStateFlow()

    // Market Oasis & Online Signals State
    private val _selectedOasisRoleId = MutableStateFlow<String?>(null)
    val selectedOasisRoleId: StateFlow<String?> = _selectedOasisRoleId.asStateFlow()

    private val _marketPulseState = MutableStateFlow<MarketPulseState>(MarketPulseState.Checking)
    val marketPulseState: StateFlow<MarketPulseState> = _marketPulseState.asStateFlow()

    // Course Path Drilldown State
    private val _selectedCourse = MutableStateFlow<Course?>(null)
    val selectedCourse: StateFlow<Course?> = _selectedCourse.asStateFlow()

    private val _courseSteps = MutableStateFlow<List<ExpeditionStep>>(emptyList())
    val courseSteps: StateFlow<List<ExpeditionStep>> = _courseSteps.asStateFlow()

    // Account Deletion
    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _deleteAccountError = MutableStateFlow<String?>(null)
    val deleteAccountError: StateFlow<String?> = _deleteAccountError.asStateFlow()

    private var didSeedProfileInputs = false
    private val screenHistory = mutableListOf<Screen>()

    init {
        AiGateway.shared.setActiveUser(currentUserId)
        ReadinessMonitor.update(
            authSignedIn = true,
            localDbReady = skillGapLocalRepository != null
        )
        viewModelScope.launch {
            firestoreRepository.ensureUserProfile(
                defaultName = userDisplayName.ifBlank { "Explorer" },
                email = userEmailValue
            ).onSuccess {
                _isCloudSynced.value = true
                ReadinessMonitor.update(cloudSyncActive = true)
                _syncError.value = null
            }.onFailure { err ->
                ReadinessMonitor.update(cloudSyncActive = false)
                _syncError.value = ErrorSanitizer.toUserMessage(err, fallback = "Failed to initialize cloud profile")
            }
        }

        viewModelScope.launch {
            firestoreRepository.observeUserProfile(currentUserId)
                .handleFirestoreErrors("profile", null)
                .collect { doc ->
                    if (doc != null) {
                        _isCloudSynced.value = true
                        ReadinessMonitor.update(cloudSyncActive = true)
                        _syncError.value = null
                        _userName.value = doc.name.ifBlank { userDisplayName.ifBlank { "Explorer" } }
                        if (doc.email.isNotBlank()) {
                            _userEmail.value = doc.email
                        }
                        _userProfileSkills.value = doc.skills
                        _verifiedSkills.value = doc.verifiedSkills.toSet()
                        _userProfileNeededSkills.value = doc.neededSkills
                        _userProfileGoals.value = doc.goals
                        _userProfileCompletedCourses.value = doc.completedCourses
                        _userXP.value = doc.xp.toInt()
                        _userStreak.value = doc.streak.toInt()
                        _unlockedBadgeIds.value = doc.unlockedBadges.toSet()
                        _completedStepKeys.value = doc.completedStepKeys.toSet()

                        if (doc.targetCareer.isNotBlank() && !doc.targetCareer.equals("Student", ignoreCase = true)) {
                            _targetCareer.value = doc.targetCareer
                            targetRole.value = doc.targetCareer
                            compareRoleA.value = doc.targetCareer
                        }
                        if (doc.experienceLevel.isNotBlank()) {
                            _experienceLevel.value = doc.experienceLevel
                        }

                        val firestoreEntitlement = EntitlementState(
                            plan = EntitlementPlan.fromString(doc.entitlementPlan, doc.hasCareerReportAccess),
                            hasCareerReportAccess = doc.hasCareerReportAccess,
                            billingStatus = BillingStatus.fromString(doc.billingStatus),
                            source = EntitlementSource.fromString(doc.entitlementSource)
                        )
                        val liveSnapshot = _billingSnapshot.value
                        val livePlayEntitlement = liveSnapshot.verifiedEntitlement
                        _entitlementState.value = when {
                            firestoreEntitlement.source == EntitlementSource.BACKEND_VERIFIED -> firestoreEntitlement
                            livePlayEntitlement != null -> livePlayEntitlement
                            liveSnapshot.didCompletePurchaseQuery &&
                                !liveSnapshot.hasActivePlaySubscription &&
                                !liveSnapshot.hasPlayReportPurchase -> EntitlementState()
                            firestoreEntitlement.source == EntitlementSource.GOOGLE_PLAY -> firestoreEntitlement
                            else -> EntitlementState()
                        }

                        val loadedUsage = MonthlyUsageQuota(
                            periodKey = doc.usagePeriodKey.ifBlank { MonthlyUsageQuota.currentPeriodKey() },
                            careerAnalysesUsed = doc.careerAnalysesUsed.toInt().coerceAtLeast(0),
                            aiAdvisorUsed = doc.aiAdvisorUsed.toInt().coerceAtLeast(0),
                            jobAnalysesUsed = doc.jobAnalysesUsed.toInt().coerceAtLeast(0)
                        ).normalizedForCurrentMonth()
                        _monthlyUsage.value = loadedUsage

                        if (!didSeedProfileInputs) {
                            if (currentSkillsInput.value.isBlank() && doc.skills.isNotEmpty()) {
                                currentSkillsInput.value = doc.skills.joinToString(", ")
                            }
                            if (doc.targetCareer.isNotBlank()) {
                                targetRole.value = doc.targetCareer
                            }
                            if (doc.experienceLevel.isNotBlank()) {
                                formExperienceLevel.value = doc.experienceLevel
                            }
                            didSeedProfileInputs = true
                        }

                        _selectedCourse.value?.let { activeCourse ->
                            refreshCourseSteps(activeCourse)
                        }
                    }
                }
        }

        skillGapLocalRepository?.let { localRepo ->
            viewModelScope.launch {
                localRepo.observeActiveTargetRole(currentUserId).firstOrNull()?.let { savedTarget ->
                    if (!didSeedProfileInputs) {
                        currentRole.value = savedTarget.currentRole
                        targetRole.value = savedTarget.targetRole
                        formExperienceLevel.value = savedTarget.experienceLevel
                    }
                }
                val savedSkills = localRepo.observeUserSkills(currentUserId).firstOrNull().orEmpty()
                if (!didSeedProfileInputs && savedSkills.isNotEmpty() && currentSkillsInput.value.isBlank()) {
                    currentSkillsInput.value = savedSkills.joinToString(", ") { it.skillName }
                    didSeedProfileInputs = true
                }
            }
        }
    }

    // --- Navigation & Section Mode Actions ---

    fun setScreen(screen: Screen) {
        val current = _currentScreen.value
        if (current != screen) {
            if (screen == Screen.Landing) {
                screenHistory.clear()
            } else if (current != Screen.Loading) {
                if (screenHistory.lastOrNull() != current) {
                    screenHistory.add(current)
                }
            }
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (_currentScreen.value == Screen.Loading) return true
        if (screenHistory.isNotEmpty()) {
            _currentScreen.value = screenHistory.removeAt(screenHistory.size - 1)
            return true
        }
        return false
    }

    fun setAnalyzeMode(mode: AnalyzeMode) {
        _analyzeMode.value = mode
        if (mode == AnalyzeMode.CAREER_DISCOVERY && _discoveryMatches.value.isEmpty()) {
            runCareerDiscovery()
        }
    }

    fun openAnalyzeTool(mode: AnalyzeMode) {
        setAnalyzeMode(mode)
        setScreen(Screen.AnalysisForm)
    }

    fun setOasisMode(mode: OasisSectionMode) {
        _oasisMode.value = mode
    }

    fun openMarketSignals() {
        _oasisMode.value = OasisSectionMode.SIGNALS
        setScreen(Screen.TalentOasis)
    }

    fun setRoadmapViewMode(mode: RoadmapViewMode) {
        _roadmapViewMode.value = mode
    }

    fun navigateForNextBestStep(step: NextBestStep) {
        when (step.actionTarget) {
            "project", "roadmap" -> setScreen(Screen.LearningPath)
            "analyze" -> openAnalyzeTool(AnalyzeMode.JOB_DESCRIPTION)
            "oasis" -> setScreen(Screen.TalentOasis)
            else -> setScreen(Screen.LearningPath)
        }
    }

    // --- Profile, Destination & Subscription Actions ---

    fun setTargetCareerDestination(career: String) {
        val clean = career.trim().ifBlank { return }
        if (clean.equals("Student", ignoreCase = true)) return
        _targetCareer.value = clean
        targetRole.value = clean
        compareRoleA.value = clean
        val required = CareerReadinessCalculator.getRequiredSkillsForCareer(clean)
        val normOwned = _userProfileSkills.value.map { it.trim().lowercase() }.toSet()
        val computedMissing = required.filter { req ->
            normOwned.none { owned -> owned == req.lowercase() || owned.contains(req.lowercase()) || req.lowercase().contains(owned) }
        }
        if (computedMissing.isNotEmpty()) {
            _userProfileNeededSkills.value = computedMissing.take(12)
        }
        syncDraftTargetRoleToRoom()
        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "targetCareer" to clean.take(150),
                    "neededSkills" to _userProfileNeededSkills.value.take(100)
                )
            )
        }
    }

    fun saveUserProfile(
        name: String,
        skills: List<String>,
        neededSkills: List<String>,
        goals: String,
        completedCourses: List<String>,
        targetCareerInput: String = _targetCareer.value,
        experienceLevelInput: String = _experienceLevel.value
    ) {
        _userName.value = name
        _userProfileSkills.value = skills
        _userProfileNeededSkills.value = neededSkills
        _userProfileGoals.value = goals
        _userProfileCompletedCourses.value = completedCourses
        val safeTarget = targetCareerInput.trim()
            .takeIf { it.isNotEmpty() && !it.equals("Student", ignoreCase = true) }
            ?: _targetCareer.value
        _targetCareer.value = safeTarget
        _experienceLevel.value = experienceLevelInput.ifBlank { _experienceLevel.value }
        targetRole.value = _targetCareer.value
        compareRoleA.value = _targetCareer.value
        formExperienceLevel.value = _experienceLevel.value
        syncDraftTargetRoleToRoom()

        if (skills.isNotEmpty()) {
            currentSkillsInput.value = skills.joinToString(", ")
        }

        val updatedBadges = _unlockedBadgeIds.value.toMutableSet()
        if (!updatedBadges.contains("profile_sync")) {
            updatedBadges.add("profile_sync")
            _unlockedBadgeIds.value = updatedBadges
        }

        viewModelScope.launch {
            firestoreRepository.saveUserProfile(
                name = name,
                email = _userEmail.value,
                skills = skills,
                neededSkills = neededSkills,
                goals = goals,
                completedCourses = completedCourses,
                xp = _userXP.value.toLong(),
                streak = _userStreak.value.toLong(),
                unlockedBadges = updatedBadges.toList(),
                completedStepKeys = _completedStepKeys.value.toList(),
                targetCareer = _targetCareer.value,
                experienceLevel = _experienceLevel.value,
                subscriptionTier = _entitlementState.value.effectiveSubscriptionTier.name,
                lastReadinessScore = careerReadiness.value.overallScore.toLong(),
                verifiedSkills = _verifiedSkills.value.toList()
            ).onFailure { err ->
                _syncError.value = err.message ?: "Failed to save profile"
            }
        }
    }

    fun saveBasicProfile(
        name: String,
        experienceLevelInput: String
    ) {
        saveUserProfile(
            name = name,
            skills = _userProfileSkills.value,
            neededSkills = _userProfileNeededSkills.value,
            goals = _userProfileGoals.value,
            completedCourses = _userProfileCompletedCourses.value,
            targetCareerInput = _targetCareer.value,
            experienceLevelInput = experienceLevelInput
        )
    }

    fun loadSavedProfilePhoto(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _profilePhotoBitmap.value = ProfilePhotoStorage.loadProfilePhoto(context, currentUserId)
        }
    }

    fun updateProfilePhoto(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = ProfilePhotoStorage.saveProfilePhoto(context, currentUserId, uri)
            if (loaded != null) {
                _profilePhotoBitmap.value = loaded
            }
        }
    }

    fun removeProfilePhoto(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            ProfilePhotoStorage.clearProfilePhoto(context, currentUserId)
            _profilePhotoBitmap.value = null
        }
    }

    fun clearAiError() {
        _aiErrorMessage.value = null
    }

    // --- Google Play Billing, Paywalls, Quotas & Preferences ---

    fun openPaywall(feature: GatedFeature) {
        if (MonetizationConfig.FREE_FULL_ACCESS_MODE) return
        _activePaywallFeature.value = feature
    }

    fun dismissPaywall() {
        _activePaywallFeature.value = null
    }

    fun openPricingScreen() {
        if (MonetizationConfig.FREE_FULL_ACCESS_MODE) return
        _activePaywallFeature.value = null
        setScreen(Screen.Pricing)
    }

    fun syncDailyNotifications(context: Context) {
        val appContext = context.applicationContext
        _dailyAlertsEnabled.value = DailyNotificationScheduler.isDailyAlertsEnabled(appContext)
        DailyNotificationScheduler.updateTargetCareer(appContext, _targetCareer.value)
        DailyNotificationScheduler.ensureScheduled(appContext)
        observeWorkSchedule(appContext)
    }

    fun setDailyAlertsEnabled(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        _dailyAlertsEnabled.value = enabled
        DailyNotificationScheduler.updateTargetCareer(appContext, _targetCareer.value)
        DailyNotificationScheduler.setDailyAlertsEnabled(appContext, enabled)
        observeWorkSchedule(appContext)
    }

    private fun observeWorkSchedule(appContext: Context) {
        if (workStatusObserverJob?.isActive == true) return
        workStatusObserverJob = viewModelScope.launch {
            DailyNotificationScheduler.observeDailyWorkScheduled(appContext)
                .catch { emit(false) }
                .collect { scheduled ->
                    _isDailyWorkScheduled.value = scheduled
                }
        }
    }

    fun applyBillingSnapshot(snapshot: BillingSnapshot) {
        _billingSnapshot.value = snapshot
        val currentEnt = _entitlementState.value
        val playVerified = snapshot.verifiedEntitlement

        if (playVerified != null && currentEnt.source != EntitlementSource.BACKEND_VERIFIED) {
            val merged = playVerified.copy(
                hasCareerReportAccess = playVerified.hasCareerReportAccess || currentEnt.hasCareerReportAccess
            )
            if (merged != currentEnt) {
                _entitlementState.value = merged
                _activePaywallFeature.value = null
                persistEntitlementState(merged)
            }
        } else if (
            snapshot.didCompletePurchaseQuery &&
            !snapshot.hasActivePlaySubscription &&
            currentEnt.source == EntitlementSource.GOOGLE_PLAY &&
            currentEnt.plan.isProSubscription
        ) {
            val downgraded = EntitlementState(
                plan = if (snapshot.hasPlayReportPurchase || currentEnt.hasCareerReportAccess) EntitlementPlan.CAREER_REPORT else EntitlementPlan.FREE,
                hasCareerReportAccess = snapshot.hasPlayReportPurchase || currentEnt.hasCareerReportAccess,
                billingStatus = BillingStatus.EXPIRED,
                source = EntitlementSource.GOOGLE_PLAY,
                statusDetail = "Google Play subscription expired or was cancelled."
            )
            _entitlementState.value = downgraded
            persistEntitlementState(downgraded)
        }
    }

    private fun persistEntitlementState(state: EntitlementState) {
        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "subscriptionTier" to state.effectiveSubscriptionTier.name,
                    "entitlementPlan" to state.plan.firestorePlanKey,
                    "hasCareerReportAccess" to state.hasCareerReportAccess,
                    "billingStatus" to state.billingStatus.key,
                    "entitlementSource" to state.source.key
                )
            )
        }
    }

    private fun consumeCareerAnalysisQuota(): Boolean {
        if (MonetizationConfig.FREE_FULL_ACCESS_MODE || tierAccess.value.isPro) return true
        val current = _monthlyUsage.value.normalizedForCurrentMonth()
        if (current.remainingCareerAnalyses(hasPro = false) <= 0) {
            _monthlyUsage.value = current
            openPaywall(GatedFeature.CAREER_ANALYSIS_QUOTA)
            return false
        }
        val next = current.incrementCareerAnalysis()
        _monthlyUsage.value = next
        persistUsageQuota(next)
        return true
    }

    private fun consumeAiAdvisorQuota(): Boolean {
        if (MonetizationConfig.FREE_FULL_ACCESS_MODE || tierAccess.value.isPro) return true
        val current = _monthlyUsage.value.normalizedForCurrentMonth()
        if (current.remainingAiAdvisorRequests(hasPro = false) <= 0) {
            _monthlyUsage.value = current
            openPaywall(GatedFeature.AI_ADVISOR_QUOTA)
            return false
        }
        val next = current.incrementAiAdvisor()
        _monthlyUsage.value = next
        persistUsageQuota(next)
        return true
    }

    private fun consumeJobAnalysisQuota(): Boolean {
        if (MonetizationConfig.FREE_FULL_ACCESS_MODE || tierAccess.value.isPro || tierAccess.value.hasCareerReport) return true
        val current = _monthlyUsage.value.normalizedForCurrentMonth()
        if (current.remainingJobAnalyses(hasPro = false) <= 0) {
            _monthlyUsage.value = current
            openPaywall(GatedFeature.JOB_ANALYSIS_QUOTA)
            return false
        }
        val next = current.incrementJobAnalysis()
        _monthlyUsage.value = next
        persistUsageQuota(next)
        return true
    }

    private fun persistUsageQuota(quota: MonthlyUsageQuota) {
        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "usagePeriodKey" to quota.periodKey,
                    "careerAnalysesUsed" to quota.careerAnalysesUsed.toLong(),
                    "aiAdvisorUsed" to quota.aiAdvisorUsed.toLong(),
                    "jobAnalysesUsed" to quota.jobAnalysesUsed.toLong()
                )
            )
        }
    }

    private suspend fun recordMilestoneSnapshot(triggerEvent: String) {
        val current = careerReadiness.value
        val latest = progressHistory.value.firstOrNull()
        val skillsCount = _userProfileSkills.value.size
        val verifiedCount = _verifiedSkills.value.size
        val projectsCount = portfolioProjects.value.size
        val stepsCount = persistentRoadmap.value.count { it.isCompleted }

        val unchanged = latest != null &&
            latest.readinessScore == current.overallScore &&
            latest.skillsCount == skillsCount &&
            latest.verifiedSkillsCount == verifiedCount &&
            latest.completedProjectsCount == projectsCount &&
            latest.completedStepsCount == stepsCount &&
            latest.targetCareer == _targetCareer.value
        if (unchanged) return

        firestoreRepository.recordProgressSnapshot(
            ProgressSnapshot(
                targetCareer = _targetCareer.value,
                readinessScore = current.overallScore,
                technicalSkillsPct = current.technicalSkillsPct,
                portfolioPct = current.portfolioPct,
                learningProgressPct = current.learningProgressPct,
                skillsCount = skillsCount,
                verifiedSkillsCount = verifiedCount,
                completedProjectsCount = projectsCount,
                completedStepsCount = stepsCount,
                note = triggerEvent
            )
        )
    }

    fun mergeNeededSkillsToProfile(newSkills: List<String>): Int {
        val ownedNormalized = _userProfileSkills.value.map { it.trim().lowercase() }.toSet()
        val existing = _userProfileNeededSkills.value.toMutableList()
        val existingNormalized = existing.map { it.trim().lowercase() }.toMutableSet()
        var addedCount = 0

        for (skill in newSkills) {
            val clean = skill.trim()
            val lower = clean.lowercase()
            if (clean.isNotEmpty() && !ownedNormalized.contains(lower) && !existingNormalized.contains(lower)) {
                existing.add(clean)
                existingNormalized.add(lower)
                addedCount++
            }
        }

        if (addedCount > 0) {
            _userProfileNeededSkills.value = existing
            viewModelScope.launch {
                firestoreRepository.updateProfileFields(
                    mapOf("neededSkills" to existing.take(100))
                )
            }
        }
        return addedCount
    }

    fun exportResultToProfile(result: AnalysisResult) {
        val mergedOwned = (_userProfileSkills.value + result.matchedSkills)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

        _userProfileSkills.value = mergedOwned
        _userProfileNeededSkills.value = result.missingSkills
        if (result.targetRole.isNotBlank() &&
            !result.targetRole.equals("Student", ignoreCase = true)
        ) {
            _targetCareer.value = result.targetRole
            targetRole.value = result.targetRole
            compareRoleA.value = result.targetRole
        }

        if (mergedOwned.isNotEmpty()) {
            currentSkillsInput.value = mergedOwned.joinToString(", ")
        }

        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "skills" to mergedOwned.take(100),
                    "neededSkills" to result.missingSkills.take(100),
                    "targetCareer" to _targetCareer.value.take(150),
                    "lastReadinessScore" to careerReadiness.value.overallScore.toLong()
                )
            )
        }
    }

    fun dismissCelebration() {
        _activeCelebration.value = null
    }

    // --- Analyze Engine: Tool A (Skill Gap), Tool B (Career Discovery), Tool C (Resume), Tool D (JD) ---

    fun updateSuggestedSkills() {
        PresetRoles.findCurrentRoleProfile(currentRole.value)
    }

    fun addSkillToGapForm(skill: String, proficiency: String = formExperienceLevel.value) {
        val clean = skill.trim()
        if (clean.isEmpty()) return
        val currentList = currentSkillsInput.value.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableList()
        if (currentList.none { it.equals(clean, ignoreCase = true) }) {
            currentList.add(clean)
            currentSkillsInput.value = currentList.joinToString(", ")
        }
        viewModelScope.launch {
            skillGapLocalRepository?.addUserSkill(
                userId = currentUserId,
                skillName = clean,
                proficiencyLevel = proficiency.ifBlank { "Intermediate" },
                source = "manual"
            )
        }
    }

    fun removeSkillFromGapForm(skill: String) {
        val clean = skill.trim()
        if (clean.isEmpty()) return
        val updated = currentSkillsInput.value.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(clean, ignoreCase = true) }
        currentSkillsInput.value = updated.joinToString(", ")
        viewModelScope.launch {
            skillGapLocalRepository?.removeUserSkill(currentUserId, clean)
        }
    }

    fun setSkillsListInGapForm(skills: List<String>) {
        val cleaned = skills.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { CareerReadinessCalculator.SkillMatcher.normalize(it) }
        currentSkillsInput.value = cleaned.joinToString(", ")
        viewModelScope.launch {
            skillGapLocalRepository?.replaceUserSkills(
                userId = currentUserId,
                skills = cleaned,
                proficiencyLevel = formExperienceLevel.value,
                source = "manual"
            )
        }
    }

    fun syncDraftTargetRoleToRoom() {
        val current = currentRole.value.trim().ifBlank { return }
        val target = targetRole.value.trim().ifBlank { return }
        val exp = formExperienceLevel.value.trim().ifBlank { "Intermediate" }
        val required = CareerReadinessCalculator.getRequiredSkillsForCareer(target)
        viewModelScope.launch {
            skillGapLocalRepository?.saveTargetRoleSelection(
                userId = currentUserId,
                currentRole = current,
                targetRole = target,
                experienceLevel = exp,
                requiredSkills = required
            )
        }
    }

    fun toggleLocalGapResolved(itemId: Long, resolved: Boolean) {
        viewModelScope.launch {
            skillGapLocalRepository?.toggleGapResolved(itemId, resolved)
        }
    }

    fun openLocalSkillGapAnalysis(record: SkillGapAnalysisWithItems) {
        val mapped = skillGapLocalRepository?.toAnalysisResult(record) ?: return
        _activeResult.value = mapped
        setScreen(Screen.Results)
    }

    fun deleteLocalSkillGapAnalysis(analysisId: Long) {
        viewModelScope.launch {
            skillGapLocalRepository?.deleteAnalysis(analysisId)
        }
    }

    fun extractSkillsFromResume() {
        if (resumeInput.value.isBlank()) return
        val found = CareerReadinessCalculator.extractSkillsFromFreeText(resumeInput.value)
        if (found.isNotEmpty()) {
            val currentList = currentSkillsInput.value.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableList()

            for (f in found) {
                if (!currentList.any { it.equals(f, ignoreCase = true) }) {
                    currentList.add(f)
                }
            }
            currentSkillsInput.value = currentList.joinToString(", ")
            viewModelScope.launch {
                skillGapLocalRepository?.replaceUserSkills(
                    userId = currentUserId,
                    skills = currentList,
                    proficiencyLevel = formExperienceLevel.value,
                    source = "resume"
                )
            }
        }
    }

    fun runAnalysis() {
        if (!consumeCareerAnalysisQuota()) return
        _aiErrorMessage.value = null

        val currentSkillsList = currentSkillsInput.value.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { _userProfileSkills.value }
        val readinessSnapshot = careerReadiness.value.overallScore
        val resolvedTargetRole = targetRole.value.trim()
            .takeIf { it.isNotEmpty() && !it.equals("Student", ignoreCase = true) }
            ?: _targetCareer.value
        _targetCareer.value = resolvedTargetRole
        targetRole.value = resolvedTargetRole
        compareRoleA.value = resolvedTargetRole

        val baseResult = AnalysisService.calculateGap(
            currentRole = currentRole.value,
            targetRole = resolvedTargetRole,
            currentSkills = currentSkillsList,
            experienceLevel = formExperienceLevel.value
        ).copy(
            readinessScore = readinessSnapshot.toDouble(),
            analysisType = "skill_gap"
        )

        val runId = ++skillGapRunCounter
        _activeResult.value = baseResult
        _isSkillGapAiRefining.value = useAiRoadmap.value
        setScreen(Screen.Results)

        viewModelScope.launch {
            skillGapLocalRepository?.let { localRepo ->
                runCatching {
                    localRepo.replaceUserSkills(
                        userId = currentUserId,
                        skills = currentSkillsList,
                        proficiencyLevel = baseResult.experienceLevel,
                        source = "analysis"
                    )
                    val requiredSkills = CareerReadinessCalculator.getRequiredSkillsForCareer(baseResult.targetRole)
                    val targetRoleId = localRepo.saveTargetRoleSelection(
                        userId = currentUserId,
                        currentRole = baseResult.currentRole,
                        targetRole = baseResult.targetRole,
                        experienceLevel = baseResult.experienceLevel,
                        requiredSkills = requiredSkills
                    )
                    val gapDetails = CareerReadinessCalculator.getSkillPriorityDetails(
                        missingSkills = baseResult.missingSkills,
                        targetCareer = baseResult.targetRole
                    )
                    localRepo.saveSkillGapResult(
                        userId = currentUserId,
                        targetRoleId = targetRoleId,
                        result = baseResult,
                        gapDetails = gapDetails
                    )
                }.onFailure { err ->
                    StructuredLogger.warn(TAG, "room_skill_gap_persist_skipped", error = err)
                }
            }

            val savedId = firestoreRepository.saveExpedition(baseResult).getOrNull().orEmpty()
            if (skillGapRunCounter == runId && savedId.isNotEmpty()) {
                _activeResult.value = (_activeResult.value ?: baseResult).copy(id = savedId)
            }

            if (useAiRoadmap.value) {
                try {
                    val outcome = withTimeoutOrNull(18_000L) {
                        AnalysisService.analyzeWithAI(
                            currentRole = baseResult.currentRole,
                            targetRole = baseResult.targetRole,
                            currentSkills = currentSkillsList,
                            experienceLevel = baseResult.experienceLevel,
                            userProfileGoals = _userProfileGoals.value,
                            userProfileCompletedCourses = _userProfileCompletedCourses.value,
                            readinessScoreOverride = readinessSnapshot
                        )
                    }
                    if (outcome != null && outcome.usedAi && skillGapRunCounter == runId) {
                        _activeAiModelName.value = AnalysisService.activeModelDisplayName
                        val currentShown = _activeResult.value ?: baseResult
                        val updated = currentShown.copy(
                            id = savedId.ifEmpty { currentShown.id },
                            fieldNotes = outcome.data.fieldNotes,
                            roadmap = outcome.data.roadmap,
                            analysisType = "skill_gap_ai"
                        )
                        _activeResult.value = updated
                        if (savedId.isNotEmpty()) {
                            firestoreRepository.updateExpeditionResult(savedId, updated)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    StructuredLogger.warn(TAG, "background_skill_gap_refinement_skipped", error = e)
                } finally {
                    if (skillGapRunCounter == runId) {
                        _isSkillGapAiRefining.value = false
                    }
                }
            } else {
                if (skillGapRunCounter == runId) {
                    _isSkillGapAiRefining.value = false
                }
            }
        }
    }

    fun runCareerDiscovery(skillsOverride: List<String>? = null) {
        if (_isDiscoveryLoading.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isDiscoveryLoading.value = true
            val skills = skillsOverride ?: currentSkillsInput.value.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { _userProfileSkills.value }

            val outcome = AnalysisService.discoverCareersWithAI(
                currentSkills = skills,
                experienceLevel = formExperienceLevel.value,
                goals = _userProfileGoals.value,
                resumeText = resumeInput.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            if (outcome.errorMessage != null) {
                _aiErrorMessage.value = outcome.errorMessage
            }
            _discoveryMatches.value = outcome.data
            _isDiscoveryLoading.value = false
        }
    }

    fun runResumeAnalysis(customResumeText: String = resumeInput.value) {
        if (customResumeText.isBlank() || _isResumeLoading.value) return
        if (!tierAccess.value.hasCareerReport && !consumeCareerAnalysisQuota()) return
        resumeInput.value = customResumeText
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isResumeLoading.value = true
            val outcome = AnalysisService.analyzeResumeWithAI(
                resumeText = customResumeText,
                targetCareer = _targetCareer.value,
                experienceLevel = _experienceLevel.value,
                currentOwnedSkills = _userProfileSkills.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            if (outcome.errorMessage != null) {
                _aiErrorMessage.value = outcome.errorMessage
            }
            val report = outcome.data
            _resumeReport.value = report
            _isResumeLoading.value = false

            persistResumeReportSummary(report)
        }
    }

    fun analyzeResumePdf(pdfBytes: ByteArray, fileName: String) {
        if (_isResumeLoading.value) return
        if (!tierAccess.value.hasCareerReport && !consumeCareerAnalysisQuota()) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _selectedPdfFileName.value = fileName
            _isResumeLoading.value = true

            val result = AnalysisService.analyzeResumePdfWithAI(
                pdfBytes = pdfBytes,
                targetCareer = _targetCareer.value,
                experienceLevel = _experienceLevel.value,
                currentOwnedSkills = _userProfileSkills.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            _isResumeLoading.value = false

            result.onSuccess { report ->
                _resumeReport.value = report
                persistResumeReportSummary(report)
            }.onFailure { err ->
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(err, fallback = "Failed to parse resume PDF.")
            }
        }
    }

    private suspend fun persistResumeReportSummary(report: ResumeIntelligenceReport) {
        val bestCareerTitle = report.bestMatchingCareers.firstOrNull()?.roleTitle ?: report.targetCareer
        val bestAlignment = report.bestMatchingCareers.firstOrNull()?.alignmentScore?.toDouble() ?: 0.0
        firestoreRepository.saveJobAnalysis(
            JobAnalysisReport(
                jobTitle = "Resume Intelligence: $bestCareerTitle",
                companyName = _selectedPdfFileName.value ?: "Profile Benchmark",
                alignmentScore = bestAlignment,
                matchedSkills = report.extractedSkills,
                missingSkills = report.missingCareerSkills,
                preferredSkills = report.extractedTechnologies,
                experienceExpectation = report.extractedExperience,
                prepPlan = report.resumeImprovements,
                analysisKind = "resume_report",
                summary = report.currentStrengths.joinToString(" ")
            )
        )
    }

    fun rewriteResumeBullets(draftBullet: String, jdSnippet: String = jdTextInput.value) {
        if (draftBullet.isBlank() || _isBulletRewriting.value) return
        if (!consumeAiAdvisorQuota()) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isBulletRewriting.value = true
            val result = AnalysisService.rewriteResumeBulletsWithAI(
                draftBullet = draftBullet,
                ownedSkills = _userProfileSkills.value,
                targetRole = _targetCareer.value,
                jdSnippet = jdSnippet
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            _isBulletRewriting.value = false
            result.onSuccess { rewrites ->
                _bulletRewrites.value = rewrites
            }.onFailure { err ->
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(err, fallback = "Could not rewrite resume bullet.")
            }
        }
    }

    fun runJobDescriptionAnalysis() {
        val jdText = jdTextInput.value.trim()
        if (jdText.isBlank() || _isJobAnalysisLoading.value) return
        if (!consumeJobAnalysisQuota()) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isJobAnalysisLoading.value = true
            val outcome = AnalysisService.analyzeJobDescriptionWithAI(
                jobTitle = jdTitleInput.value,
                companyName = jdCompanyInput.value,
                jobDescriptionText = jdText,
                ownedSkills = _userProfileSkills.value,
                targetCareer = _targetCareer.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            if (outcome.errorMessage != null) {
                _aiErrorMessage.value = outcome.errorMessage
            }
            val report = outcome.data
            val savedId = firestoreRepository.saveJobAnalysis(report).getOrNull() ?: ""
            _activeJobAnalysis.value = report.copy(id = savedId)
            _isJobAnalysisLoading.value = false
        }
    }

    // --- Pro Tools: Compare Careers, Application Readiness & Career Goal Simulator ---

    fun runCareerComparison() {
        if (!tierAccess.value.canCompareCareers) {
            openPaywall(GatedFeature.COMPARE_CAREERS)
            return
        }
        if (_isComparisonLoading.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isComparisonLoading.value = true
            val outcome = AnalysisService.compareCareersWithAI(
                roleTitleA = compareRoleA.value.ifBlank { _targetCareer.value },
                roleTitleB = compareRoleB.value.ifBlank { "AI Infrastructure & MLOps Engineer" },
                ownedSkills = _userProfileSkills.value,
                experienceLevel = _experienceLevel.value,
                goals = _userProfileGoals.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            if (outcome.errorMessage != null) {
                _aiErrorMessage.value = outcome.errorMessage
            }
            _careerComparisonReport.value = outcome.data
            _isComparisonLoading.value = false
        }
    }

    fun runApplicationReadinessCheck(targetCareerOverride: String? = null) {
        if (!tierAccess.value.canRunApplicationReadiness) {
            openPaywall(GatedFeature.APPLICATION_READINESS)
            return
        }
        if (_isReadinessCheckLoading.value) return
        val resolvedTarget = targetCareerOverride?.trim()?.takeIf { it.isNotEmpty() } ?: _targetCareer.value
        _showReadinessCheckModal.value = true
        viewModelScope.launch {
            _isReadinessCheckLoading.value = true
            val outcome = AnalysisService.evaluateApplicationReadinessWithAI(
                targetCareer = resolvedTarget,
                experienceLevel = _experienceLevel.value,
                ownedSkills = _userProfileSkills.value,
                verifiedSkills = _verifiedSkills.value,
                completedProjects = portfolioProjects.value,
                activeJobAnalysis = _activeJobAnalysis.value,
                roadmapNodes = persistentRoadmap.value,
                readiness = careerReadiness.value
            )
            _applicationReadinessCheck.value = outcome.data
            _isReadinessCheckLoading.value = false
        }
    }

    fun dismissReadinessCheck() {
        _showReadinessCheckModal.value = false
    }

    fun openGoalSimulator() {
        if (!tierAccess.value.canSimulateGoals) {
            openPaywall(GatedFeature.GOAL_SIMULATOR)
            return
        }
        val required = CareerReadinessCalculator.getRequiredSkillsForCareer(_targetCareer.value)
        val normOwned = _userProfileSkills.value.map { it.lowercase() }.toSet()
        val candidateMissing = required.filter { req ->
            normOwned.none { it == req.lowercase() || it.contains(req.lowercase()) || req.lowercase().contains(it) }
        }
        val initialSelection = (_userProfileNeededSkills.value + candidateMissing)
            .distinctBy { it.lowercase() }
            .take(2)
        _goalSimulatorSelectedSkills.value = initialSelection
        recomputeGoalSimulation(initialSelection)
        _showGoalSimulatorModal.value = true
    }

    fun dismissGoalSimulator() {
        _showGoalSimulatorModal.value = false
    }

    fun toggleGoalSimulatorSkill(skill: String) {
        val current = _goalSimulatorSelectedSkills.value.toMutableList()
        if (current.any { it.equals(skill, ignoreCase = true) }) {
            current.removeAll { it.equals(skill, ignoreCase = true) }
        } else {
            current.add(skill)
        }
        _goalSimulatorSelectedSkills.value = current
        recomputeGoalSimulation(current)
    }

    private fun recomputeGoalSimulation(skills: List<String>) {
        _goalSimulationResult.value = CareerReadinessCalculator.simulateCareerGoalImpact(
            targetCareer = _targetCareer.value,
            experienceLevel = _experienceLevel.value,
            currentSkills = _userProfileSkills.value,
            verifiedSkills = _verifiedSkills.value,
            simulatedNewSkills = skills,
            neededSkills = _userProfileNeededSkills.value,
            goals = _userProfileGoals.value,
            completedCourses = _userProfileCompletedCourses.value,
            completedProjects = portfolioProjects.value,
            completedStepKeys = _completedStepKeys.value
        )
    }

    fun applyExtractedResumeSkills(skills: List<String>): Int {
        val current = _userProfileSkills.value.toMutableList()
        val normCurrent = current.map { it.lowercase() }.toMutableSet()
        var added = 0
        for (skill in skills) {
            val clean = skill.trim()
            if (clean.isNotEmpty() && !normCurrent.contains(clean.lowercase())) {
                current.add(clean)
                normCurrent.add(clean.lowercase())
                added++
            }
        }
        if (added > 0) {
            _userProfileSkills.value = current
            currentSkillsInput.value = current.joinToString(", ")
            viewModelScope.launch {
                firestoreRepository.updateProfileFields(mapOf("skills" to current.take(100)))
            }
        }
        return added
    }

    // --- Skill Verification Quiz Actions ---

    fun startSkillVerification(skill: String) {
        val cleanSkill = skill.trim()
        if (cleanSkill.isBlank() || _isVerificationQuizLoading.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isVerificationQuizLoading.value = true
            val outcome = AnalysisService.generateSkillVerificationQuizWithAI(
                skill = cleanSkill,
                targetCareer = _targetCareer.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
            if (outcome.errorMessage != null) {
                _aiErrorMessage.value = outcome.errorMessage
            }
            _activeVerificationQuiz.value = outcome.data
            _isVerificationQuizLoading.value = false
        }
    }

    fun dismissSkillVerification() {
        _activeVerificationQuiz.value = null
    }

    fun completeSkillVerification(skill: String, passed: Boolean) {
        _activeVerificationQuiz.value = null
        if (!passed) return

        val updatedVerified = _verifiedSkills.value.toMutableSet().apply {
            removeAll { it.equals(skill, ignoreCase = true) }
            add(skill)
        }
        _verifiedSkills.value = updatedVerified

        val updatedSkills = _userProfileSkills.value.toMutableList()
        if (updatedSkills.none { it.equals(skill, ignoreCase = true) }) {
            updatedSkills.add(skill)
            _userProfileSkills.value = updatedSkills
        }

        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "verifiedSkills" to updatedVerified.toList().take(100),
                    "skills" to updatedSkills.take(100),
                    "lastReadinessScore" to careerReadiness.value.overallScore.toLong()
                )
            )
            recordMilestoneSnapshot("Verified Skill: $skill")
        }

        _activeCelebration.value = CelebrationEvent(
            title = "Skill Verified: $skill",
            subtitle = "$skill now carries full verified technical competency weight in your Career Readiness indicator.",
            xpAwarded = 0,
            streakUpdated = _userStreak.value,
            unlockedBadge = null
        )
    }

    // --- Job Application Pipeline Tracker ---

    fun trackJobAnalysisInPipeline(report: JobAnalysisReport) {
        viewModelScope.launch {
            firestoreRepository.saveApplication(
                ApplicationEntry(
                    jobTitle = report.jobTitle,
                    companyName = report.companyName,
                    stage = ApplicationStage.TARGETING,
                    alignmentScore = report.alignmentScore,
                    notes = if (report.missingSkills.isNotEmpty()) {
                        "Gaps to address: ${report.missingSkills.take(4).joinToString(", ")}"
                    } else {
                        report.summary.take(200)
                    },
                    nextAction = report.prepPlan.firstOrNull()?.take(180) ?: "Tailor resume bullets and submit application",
                    linkedJobAnalysisId = report.id
                )
            ).onSuccess {
                _activeCelebration.value = CelebrationEvent(
                    title = "Added to Application Pipeline",
                    subtitle = "${report.jobTitle} saved in History → Pipeline Tracker under Targeting.",
                    xpAwarded = 0,
                    streakUpdated = _userStreak.value,
                    unlockedBadge = null
                )
            }.onFailure { err ->
                _syncError.value = err.message ?: "Failed to track application"
            }
        }
    }

    fun addCustomApplication(
        jobTitle: String,
        companyName: String,
        stage: ApplicationStage,
        alignmentScore: Double = 0.0,
        notes: String = "",
        nextAction: String = ""
    ) {
        if (jobTitle.isBlank()) return
        viewModelScope.launch {
            firestoreRepository.saveApplication(
                ApplicationEntry(
                    jobTitle = jobTitle.trim(),
                    companyName = companyName.trim(),
                    stage = stage,
                    alignmentScore = alignmentScore,
                    notes = notes.trim(),
                    nextAction = nextAction.trim()
                )
            ).onFailure { err ->
                _syncError.value = err.message ?: "Failed to save application"
            }
        }
    }

    fun updateApplication(
        applicationId: String,
        stage: ApplicationStage,
        notes: String,
        nextAction: String
    ) {
        if (applicationId.isBlank()) return
        viewModelScope.launch {
            firestoreRepository.updateApplication(applicationId, stage, notes, nextAction)
                .onFailure { err ->
                    _syncError.value = err.message ?: "Failed to update application"
                }
        }
    }

    fun deleteApplication(applicationId: String) {
        if (applicationId.isBlank()) return
        viewModelScope.launch {
            firestoreRepository.deleteApplication(applicationId)
        }
    }

    // --- Roadmap & Portfolio Projects Actions ---

    fun toggleRoadmapNodeCompletion(nodeId: String) {
        val updatedKeys = _completedStepKeys.value.toMutableSet()
        val isNowComplete = !updatedKeys.contains(nodeId)
        if (isNowComplete) {
            updatedKeys.add(nodeId)
        } else {
            updatedKeys.remove(nodeId)
        }
        _completedStepKeys.value = updatedKeys

        viewModelScope.launch {
            firestoreRepository.updateProfileFields(
                mapOf(
                    "completedStepKeys" to updatedKeys.toList().take(500),
                    "lastReadinessScore" to careerReadiness.value.overallScore.toLong()
                )
            )
            if (isNowComplete) {
                recordMilestoneSnapshot("Completed Roadmap Step")
            }
        }
    }

    fun saveCompletedPortfolioProject(
        spec: PortfolioProjectSpec?,
        customTitle: String = "",
        customSummary: String = "",
        repoUrl: String = ""
    ) {
        val project = if (spec != null) {
            PortfolioProject(
                title = spec.title,
                summary = spec.summary,
                difficulty = spec.difficulty,
                skillsDemonstrated = spec.skillsDemonstrated,
                technologies = spec.technologies,
                repoOrDemoUrl = repoUrl.trim(),
                targetCareer = _targetCareer.value,
                status = "Completed"
            )
        } else {
            PortfolioProject(
                title = customTitle.trim().ifBlank { "Applied Portfolio Project" },
                summary = customSummary.trim().ifBlank { "End-to-end engineering project built for ${_targetCareer.value}." },
                difficulty = "Intermediate",
                skillsDemonstrated = _userProfileSkills.value.take(4),
                technologies = _userProfileSkills.value.take(4),
                repoOrDemoUrl = repoUrl.trim(),
                targetCareer = _targetCareer.value,
                status = "Completed"
            )
        }

        // Add any project-demonstrated skills into owned profile if missing
        val owned = _userProfileSkills.value.toMutableList()
        val normOwned = owned.map { it.lowercase() }.toMutableSet()
        project.skillsDemonstrated.take(3).forEach { s ->
            if (!normOwned.contains(s.lowercase())) {
                owned.add(s)
                normOwned.add(s.lowercase())
            }
        }
        _userProfileSkills.value = owned

        viewModelScope.launch {
            firestoreRepository.saveProject(project)
            firestoreRepository.updateProfileFields(
                mapOf(
                    "skills" to owned.take(100),
                    "lastReadinessScore" to careerReadiness.value.overallScore.toLong()
                )
            )
            recordMilestoneSnapshot("Logged Project: ${project.title}")
        }

        _activeCelebration.value = CelebrationEvent(
            title = "Portfolio Proof Recorded",
            subtitle = "Logged '${project.title}' to your Firestore portfolio. Your Career Readiness breakdown now reflects applied proof.",
            xpAwarded = 0,
            streakUpdated = _userStreak.value,
            unlockedBadge = null
        )
    }

    fun deletePortfolioProject(projectId: String) {
        if (projectId.isBlank()) return
        viewModelScope.launch {
            firestoreRepository.deleteProject(projectId)
        }
    }

    // --- Market Oasis & Online Market Signals ---

    fun selectOasisRole(roleId: String?) {
        _selectedOasisRoleId.value = roleId
    }

    fun toggleSaveOasisRole(role: HighVacancyRole) {
        val existing = savedRoles.value.firstOrNull { it.roleId == role.id || it.id == role.id }
        viewModelScope.launch {
            if (existing != null) {
                firestoreRepository.removeSavedRole(existing.id.ifBlank { role.id })
            } else {
                firestoreRepository.saveOasisRole(
                    SavedRole(
                        roleId = role.id,
                        roleTitle = role.title,
                        sector = role.sector,
                        notes = role.vacancySignal
                    )
                )
            }
        }
    }

    fun refreshMarketPulse(context: Context) {
        viewModelScope.launch {
            if (!MarketPulseService.isInternetAvailable(context)) {
                _marketPulseState.value = MarketPulseState.Offline(
                    "Internet connection is turned off. Enable Wi-Fi or mobile data to load live AI, hiring, and tech trend signals."
                )
                return@launch
            }
            _marketPulseState.value = MarketPulseState.Loading
            _marketPulseState.value = MarketPulseService.fetchLiveMarketPulse(
                context = context,
                targetCareer = _targetCareer.value
            )
            _activeAiModelName.value = AnalysisService.activeModelDisplayName
        }
    }

    // --- Interactive Course Drill-Down ---

    private fun courseStepKey(courseTitle: String, stepId: Int): String = "$courseTitle::$stepId"

    private fun refreshCourseSteps(course: Course) {
        val steps = AnalysisService.generateExpeditionStepsForCourse(course.title)
        val keys = _completedStepKeys.value
        val completedIds = steps
            .filter { keys.contains(courseStepKey(course.title, it.id)) }
            .map { it.id }
            .toSet()

        _courseSteps.value = steps.map { step ->
            when {
                completedIds.contains(step.id) -> step.copy(status = "Completed")
                step.id == 1 || completedIds.contains(step.id - 1) -> step.copy(status = "Unlocked")
                else -> step.copy(status = "Locked")
            }
        }
    }

    fun selectCourseForPath(course: Course) {
        _selectedCourse.value = course
        refreshCourseSteps(course)
        setScreen(Screen.CoursePath)
    }

    fun completeCourseStep(stepId: Int) {
        val course = _selectedCourse.value ?: return
        val currentSteps = _courseSteps.value.toMutableList()
        val index = currentSteps.indexOfFirst { it.id == stepId }
        if (index != -1) {
            currentSteps[index] = currentSteps[index].copy(status = "Completed")
            val updatedKeys = _completedStepKeys.value.toMutableSet()
            updatedKeys.add(courseStepKey(course.title, stepId))
            _completedStepKeys.value = updatedKeys

            val completedIdsForCourse = currentSteps
                .filter { updatedKeys.contains(courseStepKey(course.title, it.id)) }
                .map { it.id }
                .toSet()

            val nextIndex = currentSteps.indexOfFirst { it.id == stepId + 1 }
            if (nextIndex != -1 && currentSteps[nextIndex].status == "Locked") {
                currentSteps[nextIndex] = currentSteps[nextIndex].copy(status = "Unlocked")
            }
            _courseSteps.value = currentSteps

            val updatedCompletedCourses = _userProfileCompletedCourses.value.toMutableList()
            val isCourseComplete = completedIdsForCourse.size == currentSteps.size
            if (isCourseComplete) {
                val courseTitle = "${course.title} (${course.platform})"
                if (!updatedCompletedCourses.contains(courseTitle)) {
                    updatedCompletedCourses.add(courseTitle)
                    _userProfileCompletedCourses.value = updatedCompletedCourses
                }
            }

            viewModelScope.launch {
                firestoreRepository.updateProfileFields(
                    mapOf(
                        "completedStepKeys" to updatedKeys.toList().take(500),
                        "completedCourses" to updatedCompletedCourses.take(100),
                        "lastReadinessScore" to careerReadiness.value.overallScore.toLong()
                    )
                )
            }

            if (isCourseComplete) {
                _activeCelebration.value = CelebrationEvent(
                    title = "Course Milestone Complete",
                    subtitle = "Completed all waypoints in ${course.title}. Your learning progress indicator has updated.",
                    xpAwarded = 0,
                    streakUpdated = _userStreak.value,
                    unlockedBadge = null
                )
            }
        }
    }

    // --- History Actions ---

    fun selectHistoryResult(result: AnalysisResult) {
        _activeResult.value = result
        setScreen(Screen.Results)
    }

    fun removeHistoryResult(result: AnalysisResult) {
        viewModelScope.launch {
            if (result.id.isNotBlank()) {
                firestoreRepository.deleteExpedition(result.id)
            }
        }
    }

    fun selectJobAnalysisFromHistory(report: JobAnalysisReport) {
        _activeJobAnalysis.value = report
        _analyzeMode.value = AnalyzeMode.JOB_DESCRIPTION
        setScreen(Screen.AnalysisForm)
    }

    fun removeJobAnalysis(reportId: String) {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            firestoreRepository.deleteJobAnalysis(reportId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            firestoreRepository.clearAllExpeditions()
        }
    }

    // --- Ask Horizon Contextual AI Advisor & Mock Interview ---

    fun setChatMode(mode: ChatMode) {
        _chatMode.value = mode
    }

    fun sendChatMessage(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty() || _isChatLoading.value) return
        if (!consumeAiAdvisorQuota()) return

        viewModelScope.launch {
            _aiErrorMessage.value = null
            val currentMsgs = _chatMessages.value.toMutableList()
            currentMsgs.add(ChatMessage(cleanQuery, true))
            val historyForAi = currentMsgs.map { Pair(it.message, it.isUser) }
            val streamPlaceholderIndex = currentMsgs.size
            currentMsgs.add(ChatMessage("", false))
            _chatMessages.value = currentMsgs
            _isChatLoading.value = true

            val completedNodes = persistentRoadmap.value.filter { it.isCompleted }.map { it.title }
            val savedTitles = savedRoles.value.map { it.roleTitle }
            val projectTitles = portfolioProjects.value.map { it.title }

            try {
                AnalysisService.streamChatWithAI(
                    history = historyForAi,
                    profileSkills = _userProfileSkills.value,
                    verifiedSkills = _verifiedSkills.value,
                    profileNeededSkills = _userProfileNeededSkills.value,
                    profileGoals = _userProfileGoals.value,
                    profileCompletedCourses = _userProfileCompletedCourses.value,
                    targetCareer = _targetCareer.value,
                    experienceLevel = _experienceLevel.value,
                    readinessScore = careerReadiness.value.overallScore,
                    completedProjects = projectTitles,
                    savedRoleTitles = savedTitles,
                    completedRoadmapTitles = completedNodes
                ).collect { accumulated ->
                    val listCopy = _chatMessages.value.toMutableList()
                    if (streamPlaceholderIndex in listCopy.indices) {
                        listCopy[streamPlaceholderIndex] = ChatMessage(accumulated, false)
                        _chatMessages.value = listCopy
                    }
                }
                _activeAiModelName.value = AnalysisService.activeModelDisplayName
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StructuredLogger.error(TAG, "ask_horizon_stream_failed", error = e)
                val listCopy = _chatMessages.value.toMutableList()
                if (streamPlaceholderIndex in listCopy.indices && listCopy[streamPlaceholderIndex].message.isBlank()) {
                    listCopy.removeAt(streamPlaceholderIndex)
                    _chatMessages.value = listCopy
                }
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(e, fallback = "Ask Horizon failed to stream response.")
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun appendOfflineCounselorGuidance(query: String) {
        val q = query.ifBlank { _chatMessages.value.lastOrNull { it.isUser }?.message.orEmpty() }
        val offlineMsg = AnalysisService.getLocalCounselorResponse(
            query = q,
            profileSkills = _userProfileSkills.value,
            profileNeededSkills = _userProfileNeededSkills.value,
            profileGoals = _userProfileGoals.value,
            targetCareer = _targetCareer.value,
            readinessScore = careerReadiness.value.overallScore,
            completedProjects = portfolioProjects.value.map { it.title }
        )
        _chatMessages.value = _chatMessages.value + ChatMessage("[Offline Baseline Guidance]\n$offlineMsg", false)
        _aiErrorMessage.value = null
    }

    fun clearChat() {
        _aiErrorMessage.value = null
        _chatMessages.value = listOf(
            ChatMessage(
                "Ready for ${_targetCareer.value} (${careerReadiness.value.overallScore}/100). Ask next steps or start Mock Interview.",
                false
            )
        )
    }

    fun startMockInterview(focus: InterviewFocus = _interviewFocus.value) {
        if (_isInterviewLoading.value) return
        if (!consumeAiAdvisorQuota()) return
        _interviewFocus.value = focus
        _interviewEvaluation.value = null
        _aiErrorMessage.value = null
        val kickOffMsg = "Start ${focus.label} interview for ${_targetCareer.value}."
        val initMsgs = listOf(ChatMessage(kickOffMsg, true), ChatMessage("", false))
        _interviewMessages.value = initMsgs

        viewModelScope.launch {
            _isInterviewLoading.value = true
            try {
                AnalysisService.streamMockInterviewReply(
                    focus = focus,
                    history = listOf(kickOffMsg to true),
                    targetCareer = _targetCareer.value,
                    experienceLevel = _experienceLevel.value,
                    ownedSkills = _userProfileSkills.value,
                    missingSkills = _userProfileNeededSkills.value,
                    completedProjects = portfolioProjects.value.map { it.title }
                ).collect { accumulated ->
                    val listCopy = _interviewMessages.value.toMutableList()
                    if (listCopy.isNotEmpty()) {
                        listCopy[listCopy.lastIndex] = ChatMessage(accumulated, false)
                        _interviewMessages.value = listCopy
                    }
                }
                _activeAiModelName.value = AnalysisService.activeModelDisplayName
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StructuredLogger.error(TAG, "mock_interview_start_failed", error = e)
                _interviewMessages.value = emptyList()
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(e, fallback = "Failed to start mock interview session.")
            } finally {
                _isInterviewLoading.value = false
            }
        }
    }

    fun sendMockInterviewAnswer(answer: String) {
        val clean = answer.trim()
        if (clean.isEmpty() || _isInterviewLoading.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            val current = _interviewMessages.value.toMutableList()
            current.add(ChatMessage(clean, true))
            val history = current.map { it.message to it.isUser }
            val placeholderIdx = current.size
            current.add(ChatMessage("", false))
            _interviewMessages.value = current
            _isInterviewLoading.value = true

            try {
                AnalysisService.streamMockInterviewReply(
                    focus = _interviewFocus.value,
                    history = history,
                    targetCareer = _targetCareer.value,
                    experienceLevel = _experienceLevel.value,
                    ownedSkills = _userProfileSkills.value,
                    missingSkills = _userProfileNeededSkills.value,
                    completedProjects = portfolioProjects.value.map { it.title }
                ).collect { accumulated ->
                    val copy = _interviewMessages.value.toMutableList()
                    if (placeholderIdx in copy.indices) {
                        copy[placeholderIdx] = ChatMessage(accumulated, false)
                        _interviewMessages.value = copy
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StructuredLogger.error(TAG, "mock_interview_turn_failed", error = e)
                val copy = _interviewMessages.value.toMutableList()
                if (placeholderIdx in copy.indices && copy[placeholderIdx].message.isBlank()) {
                    copy.removeAt(placeholderIdx)
                    _interviewMessages.value = copy
                }
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(e, fallback = "Failed to process interview answer.")
            } finally {
                _isInterviewLoading.value = false
            }
        }
    }

    fun finishAndGradeInterview() {
        val history = _interviewMessages.value.map { it.message to it.isUser }
        if (history.count { it.second } < 2 || _isInterviewLoading.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _isInterviewLoading.value = true
            val result = AnalysisService.evaluateMockInterview(
                focus = _interviewFocus.value,
                history = history,
                targetCareer = _targetCareer.value,
                experienceLevel = _experienceLevel.value
            )
            _isInterviewLoading.value = false
            result.onSuccess { eval ->
                _interviewEvaluation.value = eval
            }.onFailure { err ->
                _aiErrorMessage.value = ErrorSanitizer.toUserMessage(err, fallback = "Could not grade mock interview.")
            }
        }
    }

    fun resetMockInterview() {
        _interviewMessages.value = emptyList()
        _interviewEvaluation.value = null
        _aiErrorMessage.value = null
    }

    fun clearLocalUserSession(context: Context? = null) {
        AiGateway.shared.clearUserSession(currentUserId)
        ReadinessMonitor.update(authSignedIn = false, cloudSyncActive = false)
        if (context != null) {
            _profilePhotoBitmap.value = null
        }
    }

    // --- Account Deletion ---

    fun clearDeleteAccountError() {
        _deleteAccountError.value = null
    }

    fun deleteAccountAndData(
        activity: Activity?,
        credentialManager: CredentialManager
    ) {
        if (_isDeletingAccount.value) return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            _deleteAccountError.value = null

            val dataResult = firestoreRepository.deleteAllUserData()
            if (dataResult.isFailure) {
                _isDeletingAccount.value = false
                _deleteAccountError.value = ErrorSanitizer.toUserMessage(
                    dataResult.exceptionOrNull(),
                    fallback = "Failed to remove cloud data. Check internet connectivity and retry."
                )
                return@launch
            }

            runCatching {
                skillGapLocalRepository?.clearAllForUser(currentUserId)
                if (activity != null) {
                    ProfilePhotoStorage.clearProfilePhoto(activity.applicationContext, currentUserId)
                }
                AiGateway.shared.clearUserSession(currentUserId)
                _profilePhotoBitmap.value = null
            }

            val authResult = deleteFirebaseAccountWithReauth(
                activity = activity,
                credentialManager = credentialManager
            )
            _isDeletingAccount.value = false
            if (authResult.isFailure) {
                _deleteAccountError.value = ErrorSanitizer.toUserMessage(
                    authResult.exceptionOrNull(),
                    fallback = "Could not complete account deletion. Please sign in again and retry."
                )
            } else {
                ReadinessMonitor.update(authSignedIn = false, cloudSyncActive = false)
            }
        }
    }

    companion object {
        private const val TAG = "HorizonMapViewModel"

        fun allowedAnalyzeModes(): List<AnalyzeMode> = AnalyzeMode.entries.toList()
    }
}
