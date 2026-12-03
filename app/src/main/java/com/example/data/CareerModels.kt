package com.example.data

enum class SubscriptionTier(val label: String) {
    FREE("Free"),
    PRO("Pro");

    companion object {
        fun fromString(raw: String?): SubscriptionTier {
            return if (raw.equals("PRO", ignoreCase = true)) PRO else FREE
        }
    }
}

enum class RoadmapPhase(val label: String) {
    LEARN("LEARN"),
    BUILD("BUILD"),
    PROVE("PROVE")
}

data class PersistentRoadmapNode(
    val id: String,
    val stepNumber: Int,
    val phase: RoadmapPhase,
    val title: String,
    val goal: String,
    val requiredSkills: List<String>,
    val resources: List<Course>,
    val estimatedEffort: String,
    val dependencies: List<String>,
    val isCompleted: Boolean,
    val isUnlocked: Boolean,
    val linkedProjectId: String? = null
)

data class PortfolioProjectSpec(
    val id: String,
    val title: String,
    val difficulty: String,
    val summary: String,
    val whyThisProject: String,
    val skillsDemonstrated: List<String>,
    val technologies: List<String>,
    val objectives: List<String>,
    val deliverables: List<String>,
    val targetCareers: List<String>,
    val readinessBoostPoints: Int = 15
)

data class PortfolioProject(
    val id: String = "",
    val title: String,
    val summary: String,
    val difficulty: String,
    val skillsDemonstrated: List<String>,
    val technologies: List<String>,
    val repoOrDemoUrl: String = "",
    val targetCareer: String = "",
    val status: String = "Completed",
    val createdAtMillis: Long = 0L
)

data class SavedRole(
    val id: String = "",
    val roleId: String,
    val roleTitle: String,
    val sector: String,
    val notes: String = "",
    val createdAtMillis: Long = 0L
)

data class SkillGapDetail(
    val skill: String,
    val priority: String, // "High", "Medium", "Low"
    val whyItMatters: String,
    val prerequisites: List<String>,
    val difficulty: String
)

data class CareerDiscoveryMatch(
    val roleTitle: String,
    val alignmentScore: Int,
    val missingSkills: List<String>,
    val matchedSkills: List<String>,
    val transitionDifficulty: String,
    val prerequisites: List<String>,
    val estimatedPrepRange: String,
    val marketOpportunity: String,
    val portfolioExpectations: String
)

data class ResumeIntelligenceReport(
    val targetCareer: String,
    val extractedSkills: List<String>,
    val extractedTechnologies: List<String>,
    val extractedExperience: String,
    val extractedProjects: List<String>,
    val extractedEducation: String,
    val extractedTools: List<String>,
    val currentStrengths: List<String>,
    val missingCareerSkills: List<String>,
    val bestMatchingCareers: List<CareerDiscoveryMatch>,
    val resumeImprovements: List<String>,
    val portfolioGaps: List<String>,
    val suggestedNextProjects: List<PortfolioProjectSpec>,
    val roadmapSummary: List<RoadmapItem>,
    val usedAi: Boolean
)

data class JobAnalysisReport(
    val id: String = "",
    val jobTitle: String,
    val companyName: String = "",
    val alignmentScore: Double,
    val matchedSkills: List<String>,
    val missingSkills: List<String>,
    val preferredSkills: List<String>,
    val experienceExpectation: String,
    val prepPlan: List<String>,
    val analysisKind: String = "job_description",
    val summary: String = "",
    val createdAtMillis: Long = 0L
)

data class ReadinessDimension(
    val label: String,
    val score: Int,
    val detail: String
)

data class ReadinessImprovementTip(
    val title: String,
    val description: String,
    val potentialLift: String
)

data class CareerReadinessReport(
    val overallScore: Int,
    val targetCareer: String,
    val technicalSkillsPct: Int,
    val portfolioPct: Int,
    val careerAlignmentPct: Int,
    val learningProgressPct: Int,
    val profileCompletenessPct: Int,
    val experiencePct: Int,
    val dimensions: List<ReadinessDimension>,
    val biggestOpportunity: ReadinessImprovementTip,
    val improvements: List<ReadinessImprovementTip>
)

data class NextBestStep(
    val title: String,
    val phase: RoadmapPhase,
    val whyPriority: String,
    val estimatedEffort: String,
    val prerequisites: List<String>,
    val expectedReadinessImpact: String,
    val actionTarget: String // "roadmap", "project", "analyze", "oasis"
)

data class JourneyStage(
    val label: String,
    val stateLabel: String, // "COMPLETED", "IN PROGRESS", "NEXT", "LOCKED", "FUTURE"
    val isDone: Boolean,
    val isCurrent: Boolean
)

data class CareerMilestone(
    val id: String,
    val title: String,
    val detail: String,
    val status: String // "COMPLETED", "ACTIVE", "UPCOMING"
)

enum class ApplicationStage(val label: String) {
    TARGETING("Targeting"),
    APPLIED("Applied"),
    SCREENING("Screening"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    ARCHIVED("Archived");

    fun nextStage(): ApplicationStage? = when (this) {
        TARGETING -> APPLIED
        APPLIED -> SCREENING
        SCREENING -> INTERVIEW
        INTERVIEW -> OFFER
        OFFER -> null
        ARCHIVED -> TARGETING
    }

    companion object {
        fun fromString(raw: String?): ApplicationStage {
            return entries.firstOrNull { it.label.equals(raw?.trim(), ignoreCase = true) } ?: TARGETING
        }
    }
}

data class ApplicationEntry(
    val id: String = "",
    val jobTitle: String,
    val companyName: String = "",
    val stage: ApplicationStage = ApplicationStage.TARGETING,
    val alignmentScore: Double = 0.0,
    val notes: String = "",
    val nextAction: String = "",
    val linkedJobAnalysisId: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class BulletRewriteItem(
    val focusAngle: String,
    val tailoredBullet: String,
    val whyStronger: String
)

data class SkillQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class SkillVerificationQuiz(
    val skillName: String,
    val questions: List<SkillQuizQuestion>,
    val usedAi: Boolean
)

enum class InterviewFocus(val label: String) {
    CORE_STACK("Core Stack & Coding"),
    SYSTEM_DESIGN("System Design"),
    PROJECT_DEEP_DIVE("Project Deep Dive")
}

data class InterviewEvaluation(
    val overallScore: Int,
    val strengths: List<String>,
    val gapsToClose: List<String>,
    val nextPracticeFocus: String,
    val verdictSummary: String
)

data class CareerComparisonRoleSummary(
    val roleTitle: String,
    val alignmentScore: Int,
    val matchedSkills: List<String>,
    val missingSkills: List<String>,
    val transitionDifficulty: String,
    val estimatedPrepRange: String,
    val marketOpportunity: String,
    val portfolioExpectations: String
)

data class CareerComparisonReport(
    val roleA: CareerComparisonRoleSummary,
    val roleB: CareerComparisonRoleSummary,
    val recommendationSummary: String,
    val sharedFoundationSkills: List<String>,
    val usedAi: Boolean = false
)

enum class ApplicationReadinessVerdict(val label: String) {
    READY_TO_APPLY("READY TO START APPLYING"),
    PREPARATION_RECOMMENDED("PREPARATION RECOMMENDED")
}

data class ApplicationReadinessCheck(
    val targetLabel: String,
    val verdict: ApplicationReadinessVerdict,
    val readinessScore: Int,
    val matchingSkillsCount: Int,
    val totalRequiredSkillsCount: Int,
    val verifiedSkillsCount: Int,
    val completedProjectsCount: Int,
    val strongestArea: String,
    val biggestGap: String,
    val nextRecommendedAction: String,
    val summary: String,
    val usedAi: Boolean = false
)

data class GoalSimulationResult(
    val targetCareer: String,
    val simulatedSkills: List<String>,
    val currentReadinessScore: Int,
    val projectedReadinessScore: Int,
    val readinessDelta: Int,
    val currentTechnicalSkillsPct: Int,
    val projectedTechnicalSkillsPct: Int,
    val unlockedNextMilestone: String,
    val unlockedRoadmapSteps: List<String>,
    val matchingOasisRolesCountBefore: Int,
    val matchingOasisRolesCountAfter: Int
)

data class ProgressSnapshot(
    val id: String = "",
    val targetCareer: String,
    val readinessScore: Int,
    val technicalSkillsPct: Int,
    val portfolioPct: Int,
    val learningProgressPct: Int,
    val skillsCount: Int,
    val verifiedSkillsCount: Int,
    val completedProjectsCount: Int,
    val completedStepsCount: Int,
    val note: String = "",
    val recordedAtMillis: Long = 0L
)

data class WeeklyHorizonUpdate(
    val periodLabel: String,
    val readinessScore: Int,
    val readinessDelta: Int,
    val skillsDelta: Int,
    val completedStepsDelta: Int,
    val projectsDelta: Int,
    val milestoneHighlight: String,
    val nextPriority: String
)

