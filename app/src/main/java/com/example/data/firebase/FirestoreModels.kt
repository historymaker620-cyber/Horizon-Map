package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Explorer",
    val email: String = "",
    val skills: List<String> = emptyList(),
    val neededSkills: List<String> = emptyList(),
    val goals: String = "",
    val completedCourses: List<String> = emptyList(),
    val xp: Long = 120L,
    val streak: Long = 5L,
    val unlockedBadges: List<String> = emptyList(),
    val completedStepKeys: List<String> = emptyList(),
    val targetCareer: String = "Machine Learning Engineer",
    val experienceLevel: String = "Intermediate",
    val subscriptionTier: String = "FREE",
    val lastReadinessScore: Long = 0L,
    val verifiedSkills: List<String> = emptyList(),
    val onboardingCompleted: Boolean? = null,
    val entitlementPlan: String = "FREE",
    val hasCareerReportAccess: Boolean = false,
    val billingStatus: String = "NONE",
    val entitlementSource: String = "NONE",
    val usagePeriodKey: String = "",
    val careerAnalysesUsed: Long = 0L,
    val aiAdvisorUsed: Long = 0L,
    val jobAnalysesUsed: Long = 0L,
    val weeklyCheckInOptIn: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoadmapItemDoc(
    val week: String = "",
    val skill: String = "",
    val priority: String = "High",
    val description: String = "",
    val milestones: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class ExpeditionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val currentRole: String = "",
    val targetRole: String = "",
    val experienceLevel: String = "",
    val matchPercentage: Double = 0.0,
    val readinessScore: Double = 0.0,
    val analysisType: String = "skill_gap",
    val matchedSkills: List<String> = emptyList(),
    val missingSkills: List<String> = emptyList(),
    val bonusSkills: List<String> = emptyList(),
    val fieldNotes: String = "",
    val roadmap: List<RoadmapItemDoc> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PortfolioProjectDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val summary: String = "",
    val difficulty: String = "Intermediate",
    val skillsDemonstrated: List<String> = emptyList(),
    val technologies: List<String> = emptyList(),
    val repoOrDemoUrl: String = "",
    val targetCareer: String = "",
    val status: String = "Completed",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRoleDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val roleId: String = "",
    val roleTitle: String = "",
    val sector: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JobAnalysisDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val alignmentScore: Double = 0.0,
    val matchedSkills: List<String> = emptyList(),
    val missingSkills: List<String> = emptyList(),
    val preferredSkills: List<String> = emptyList(),
    val experienceExpectation: String = "",
    val prepPlan: List<String> = emptyList(),
    val analysisKind: String = "job_description",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ApplicationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val stage: String = "Targeting",
    val alignmentScore: Double = 0.0,
    val notes: String = "",
    val nextAction: String = "",
    val linkedJobAnalysisId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressSnapshotDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val readinessScore: Long = 0L,
    val targetCareer: String = "",
    val skillsCount: Long = 0L,
    val verifiedSkillsCount: Long = 0L,
    val projectsCount: Long = 0L,
    val completedStepsCount: Long = 0L,
    val triggerEvent: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
