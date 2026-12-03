package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.AnalysisResult
import com.example.data.ApplicationEntry
import com.example.data.ApplicationStage
import com.example.data.JobAnalysisReport
import com.example.data.MonthlyUsageQuota
import com.example.data.PortfolioProject
import com.example.data.PresetRoles
import com.example.data.ProgressSnapshot
import com.example.data.RoadmapItem
import com.example.data.SavedRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HorizonFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        Firebase.auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        defaultName: String,
        email: String
    ): Result<UserProfileDoc> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(
                    UserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfileDoc(userId = uid, name = defaultName.ifBlank { "Explorer" }, email = email)
                Result.success(existing)
            } else {
                val safeName = defaultName.trim().ifBlank { "Explorer" }.take(100)
                val safeEmail = email.trim().take(150)
                val defaultSkills = listOf("Python", "Git", "SQL")
                val defaultNeeded = listOf("Machine Learning", "PyTorch", "Docker")
                val defaultGoals = "Transition into a production Machine Learning Engineer role with end-to-end portfolio proof"
                val defaultCompletedCourses = listOf("Python Foundations")
                val defaultTarget = "Machine Learning Engineer"
                val defaultExp = "Intermediate"

                val payload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "email" to safeEmail,
                    "skills" to defaultSkills,
                    "neededSkills" to defaultNeeded,
                    "goals" to defaultGoals,
                    "completedCourses" to defaultCompletedCourses,
                    "xp" to 120L,
                    "streak" to 5L,
                    "unlockedBadges" to emptyList<String>(),
                    "completedStepKeys" to emptyList<String>(),
                    "targetCareer" to defaultTarget,
                    "experienceLevel" to defaultExp,
                    "subscriptionTier" to "FREE",
                    "lastReadinessScore" to 0L,
                    "verifiedSkills" to emptyList<String>(),
                    "onboardingCompleted" to false,
                    "entitlementPlan" to "FREE",
                    "hasCareerReportAccess" to false,
                    "billingStatus" to "NONE",
                    "entitlementSource" to "NONE",
                    "usagePeriodKey" to MonthlyUsageQuota.currentPeriodKey(),
                    "careerAnalysesUsed" to 0L,
                    "aiAdvisorUsed" to 0L,
                    "jobAnalysesUsed" to 0L,
                    "weeklyCheckInOptIn" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(
                    UserProfileDoc(
                        id = uid,
                        userId = uid,
                        name = safeName,
                        email = safeEmail,
                        skills = defaultSkills,
                        neededSkills = defaultNeeded,
                        goals = defaultGoals,
                        completedCourses = defaultCompletedCourses,
                        xp = 120L,
                        streak = 5L,
                        targetCareer = defaultTarget,
                        experienceLevel = defaultExp,
                        subscriptionTier = "FREE",
                        lastReadinessScore = 0L,
                        verifiedSkills = emptyList(),
                        onboardingCompleted = false,
                        entitlementPlan = "FREE",
                        hasCareerReportAccess = false,
                        billingStatus = "NONE",
                        entitlementSource = "NONE",
                        usagePeriodKey = MonthlyUsageQuota.currentPeriodKey(),
                        careerAnalysesUsed = 0L,
                        aiAdvisorUsed = 0L,
                        jobAnalysesUsed = 0L,
                        weeklyCheckInOptIn = true
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        name: String,
        email: String,
        skills: List<String>,
        neededSkills: List<String>,
        goals: String,
        completedCourses: List<String>,
        xp: Long,
        streak: Long,
        unlockedBadges: List<String>,
        completedStepKeys: List<String>,
        targetCareer: String = "Machine Learning Engineer",
        experienceLevel: String = "Intermediate",
        subscriptionTier: String = "FREE",
        lastReadinessScore: Long = 0L,
        verifiedSkills: List<String> = emptyList(),
        onboardingCompleted: Boolean? = null
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val safeName = name.trim().ifBlank { "Explorer" }.take(100)
        val safeEmail = email.trim().take(150)
        val safeGoals = goals.trim().take(1000)
        val safeTarget = targetCareer.trim().ifBlank { "Machine Learning Engineer" }.take(150)
        val safeExp = experienceLevel.trim().ifBlank { "Intermediate" }.take(50)
        val safeTier = if (subscriptionTier.equals("PRO", ignoreCase = true)) "PRO" else "FREE"
        val safeReadiness = lastReadinessScore.coerceIn(0L, 100L)

        return try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "name" to safeName,
                    "email" to safeEmail,
                    "skills" to skills.take(100),
                    "neededSkills" to neededSkills.take(100),
                    "goals" to safeGoals,
                    "completedCourses" to completedCourses.take(100),
                    "xp" to xp.coerceAtLeast(0L),
                    "streak" to streak.coerceAtLeast(0L),
                    "unlockedBadges" to unlockedBadges.take(50),
                    "completedStepKeys" to completedStepKeys.take(500),
                    "targetCareer" to safeTarget,
                    "experienceLevel" to safeExp,
                    "subscriptionTier" to safeTier,
                    "lastReadinessScore" to safeReadiness,
                    "verifiedSkills" to verifiedSkills.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (onboardingCompleted != null) {
                    payload["onboardingCompleted"] = onboardingCompleted
                }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to safeName,
                    "email" to safeEmail,
                    "skills" to skills.take(100),
                    "neededSkills" to neededSkills.take(100),
                    "goals" to safeGoals,
                    "completedCourses" to completedCourses.take(100),
                    "xp" to xp.coerceAtLeast(0L),
                    "streak" to streak.coerceAtLeast(0L),
                    "unlockedBadges" to unlockedBadges.take(50),
                    "completedStepKeys" to completedStepKeys.take(500),
                    "targetCareer" to safeTarget,
                    "experienceLevel" to safeExp,
                    "subscriptionTier" to safeTier,
                    "lastReadinessScore" to safeReadiness,
                    "verifiedSkills" to verifiedSkills.take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (onboardingCompleted != null) {
                    updates["onboardingCompleted"] = onboardingCompleted
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val sanitized = fields.toMutableMap().apply {
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return try {
            docRef.update(sanitized).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeExpeditions(userId: String): Flow<List<AnalysisResult>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("expeditions")
        emitAll(
            collectionRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ExpeditionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        val courseMapping = doc.missingSkills.associateWith { PresetRoles.getCoursesForSkill(it) }
                        AnalysisResult(
                            currentRole = doc.currentRole,
                            targetRole = doc.targetRole,
                            experienceLevel = doc.experienceLevel,
                            matchPercentage = doc.matchPercentage,
                            matchedSkills = doc.matchedSkills,
                            missingSkills = doc.missingSkills,
                            bonusSkills = doc.bonusSkills,
                            fieldNotes = doc.fieldNotes,
                            roadmap = doc.roadmap.map { item ->
                                RoadmapItem(
                                    week = item.week,
                                    skill = item.skill,
                                    priority = item.priority,
                                    description = item.description,
                                    milestones = item.milestones
                                )
                            },
                            courses = courseMapping,
                            id = doc.id,
                            readinessScore = doc.readinessScore,
                            analysisType = doc.analysisType.ifBlank { "skill_gap" },
                            createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveExpedition(result: AnalysisResult): Result<String> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("expeditions").document()
        val roadmapMaps = result.roadmap.take(30).map { item ->
            mapOf(
                "week" to item.week,
                "skill" to item.skill,
                "priority" to item.priority,
                "description" to item.description,
                "milestones" to item.milestones
            )
        }
        val payload = mapOf(
            "userId" to uid,
            "currentRole" to result.currentRole.ifBlank { "Current Role" }.take(150),
            "targetRole" to result.targetRole.ifBlank { "Target Role" }.take(150),
            "experienceLevel" to result.experienceLevel.ifBlank { "Intermediate" }.take(50),
            "matchPercentage" to result.matchPercentage.coerceIn(0.0, 100.0),
            "readinessScore" to result.readinessScore.coerceIn(0.0, 100.0),
            "analysisType" to result.analysisType.ifBlank { "skill_gap" }.take(50),
            "matchedSkills" to result.matchedSkills.take(100),
            "missingSkills" to result.missingSkills.take(100),
            "bonusSkills" to result.bonusSkills.take(100),
            "fieldNotes" to result.fieldNotes.take(10000),
            "roadmap" to roadmapMaps,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateExpeditionResult(expeditionId: String, result: AnalysisResult): Result<Unit> {
        val uid = requireUserId()
        if (expeditionId.isBlank()) return Result.success(Unit)
        val docRef = db.collection("users").document(uid).collection("expeditions").document(expeditionId)
        val roadmapMaps = result.roadmap.take(30).map { item ->
            mapOf(
                "week" to item.week,
                "skill" to item.skill,
                "priority" to item.priority,
                "description" to item.description,
                "milestones" to item.milestones
            )
        }
        val updates = mapOf(
            "fieldNotes" to result.fieldNotes.take(10000),
            "roadmap" to roadmapMaps,
            "readinessScore" to result.readinessScore.coerceIn(0.0, 100.0),
            "analysisType" to result.analysisType.ifBlank { "skill_gap_ai" }.take(50),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteExpedition(expeditionId: String): Result<Unit> {
        val uid = requireUserId()
        require(expeditionId.isNotBlank()) { "Expedition ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("expeditions").document(expeditionId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun clearAllExpeditions(): Result<Unit> {
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("expeditions")
        return try {
            val snapshot = collectionRef.get().await()
            snapshot.documents.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, collectionRef.path)
            Result.failure(e)
        }
    }

    // --- PORTFOLIO PROJECTS ---

    fun observeProjects(userId: String): Flow<List<PortfolioProject>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("projects")
        emitAll(
            collectionRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PortfolioProjectDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        PortfolioProject(
                            id = doc.id,
                            title = doc.title,
                            summary = doc.summary,
                            difficulty = doc.difficulty,
                            skillsDemonstrated = doc.skillsDemonstrated,
                            technologies = doc.technologies,
                            repoOrDemoUrl = doc.repoOrDemoUrl,
                            targetCareer = doc.targetCareer,
                            status = doc.status.ifBlank { "Completed" },
                            createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProject(project: PortfolioProject): Result<String> {
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("projects")
        val docRef = if (project.id.isNotBlank()) collectionRef.document(project.id) else collectionRef.document()
        val status = if (project.status == "In Progress") "In Progress" else "Completed"
        val payload = mapOf(
            "userId" to uid,
            "title" to project.title.trim().ifBlank { "Portfolio Project" }.take(180),
            "summary" to project.summary.trim().take(2000),
            "difficulty" to project.difficulty.trim().ifBlank { "Intermediate" }.take(40),
            "skillsDemonstrated" to project.skillsDemonstrated.take(30),
            "technologies" to project.technologies.take(30),
            "repoOrDemoUrl" to project.repoOrDemoUrl.trim().take(500),
            "targetCareer" to project.targetCareer.trim().take(150),
            "status" to status,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        val uid = requireUserId()
        require(projectId.isNotBlank()) { "Project ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- SAVED MARKET OASIS ROLES ---

    fun observeSavedRoles(userId: String): Flow<List<SavedRole>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("saved_roles")
        emitAll(
            collectionRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedRoleDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        SavedRole(
                            id = doc.id,
                            roleId = doc.roleId,
                            roleTitle = doc.roleTitle,
                            sector = doc.sector,
                            notes = doc.notes,
                            createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOasisRole(role: SavedRole): Result<String> {
        val uid = requireUserId()
        val sanitizedId = role.roleId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "role_${System.currentTimeMillis()}" }.take(128)
        val docRef = db.collection("users").document(uid).collection("saved_roles").document(sanitizedId)
        val payload = mapOf(
            "userId" to uid,
            "roleId" to sanitizedId,
            "roleTitle" to role.roleTitle.trim().ifBlank { "Technical Role" }.take(150),
            "sector" to role.sector.trim().ifBlank { "Technology" }.take(100),
            "notes" to role.notes.trim().take(1000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedRole(roleDocId: String): Result<Unit> {
        val uid = requireUserId()
        require(roleDocId.isNotBlank()) { "Role ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("saved_roles").document(roleDocId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- JOB DESCRIPTION & RESUME ANALYSES ---

    fun observeJobAnalyses(userId: String): Flow<List<JobAnalysisReport>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("job_analyses")
        emitAll(
            collectionRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        JobAnalysisDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        JobAnalysisReport(
                            id = doc.id,
                            jobTitle = doc.jobTitle,
                            companyName = doc.companyName,
                            alignmentScore = doc.alignmentScore,
                            matchedSkills = doc.matchedSkills,
                            missingSkills = doc.missingSkills,
                            preferredSkills = doc.preferredSkills,
                            experienceExpectation = doc.experienceExpectation,
                            prepPlan = doc.prepPlan,
                            analysisKind = doc.analysisKind.ifBlank { "job_description" },
                            summary = doc.summary,
                            createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveJobAnalysis(report: JobAnalysisReport): Result<String> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("job_analyses").document()
        val kind = if (report.analysisKind == "resume_report") "resume_report" else "job_description"
        val payload = mapOf(
            "userId" to uid,
            "jobTitle" to report.jobTitle.trim().ifBlank { "Target Role Analysis" }.take(150),
            "companyName" to report.companyName.trim().take(150),
            "alignmentScore" to report.alignmentScore.coerceIn(0.0, 100.0),
            "matchedSkills" to report.matchedSkills.take(100),
            "missingSkills" to report.missingSkills.take(100),
            "preferredSkills" to report.preferredSkills.take(100),
            "experienceExpectation" to report.experienceExpectation.trim().take(200),
            "prepPlan" to report.prepPlan.take(30),
            "analysisKind" to kind,
            "summary" to report.summary.trim().take(6000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteJobAnalysis(analysisId: String): Result<Unit> {
        val uid = requireUserId()
        require(analysisId.isNotBlank()) { "Analysis ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("job_analyses").document(analysisId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- JOB APPLICATION PIPELINE ---

    fun observeApplications(userId: String): Flow<List<ApplicationEntry>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("applications")
        emitAll(
            collectionRef
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ApplicationDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        ApplicationEntry(
                            id = doc.id,
                            jobTitle = doc.jobTitle,
                            companyName = doc.companyName,
                            stage = ApplicationStage.fromString(doc.stage),
                            alignmentScore = doc.alignmentScore,
                            notes = doc.notes,
                            nextAction = doc.nextAction,
                            linkedJobAnalysisId = doc.linkedJobAnalysisId,
                            createdAtMillis = doc.createdAt?.toDate()?.time ?: 0L,
                            updatedAtMillis = doc.updatedAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveApplication(entry: ApplicationEntry): Result<String> {
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("applications")
        val docRef = if (entry.id.isNotBlank()) collectionRef.document(entry.id) else collectionRef.document()
        val payload = mapOf(
            "userId" to uid,
            "jobTitle" to entry.jobTitle.trim().ifBlank { "Technical Role" }.take(150),
            "companyName" to entry.companyName.trim().take(150),
            "stage" to entry.stage.label,
            "alignmentScore" to entry.alignmentScore.coerceIn(0.0, 100.0),
            "notes" to entry.notes.trim().take(2000),
            "nextAction" to entry.nextAction.trim().take(300),
            "linkedJobAnalysisId" to entry.linkedJobAnalysisId.trim().take(128),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateApplication(
        applicationId: String,
        stage: ApplicationStage,
        notes: String,
        nextAction: String
    ): Result<Unit> {
        val uid = requireUserId()
        require(applicationId.isNotBlank()) { "Application ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("applications").document(applicationId)
        val updates = mapOf(
            "stage" to stage.label,
            "notes" to notes.trim().take(2000),
            "nextAction" to nextAction.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(applicationId: String): Result<Unit> {
        val uid = requireUserId()
        require(applicationId.isNotBlank()) { "Application ID must not be blank" }
        val docRef = db.collection("users").document(uid).collection("applications").document(applicationId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- CAREER PROGRESS HISTORY ---

    fun observeProgressHistory(userId: String): Flow<List<ProgressSnapshot>> = flow {
        val collectionRef = db.collection("users").document(userId).collection("progress_history")
        emitAll(
            collectionRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProgressSnapshotDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { doc ->
                        ProgressSnapshot(
                            id = doc.id,
                            targetCareer = doc.targetCareer,
                            readinessScore = doc.readinessScore.toInt().coerceIn(0, 100),
                            technicalSkillsPct = 0,
                            portfolioPct = 0,
                            learningProgressPct = 0,
                            skillsCount = doc.skillsCount.toInt(),
                            verifiedSkillsCount = doc.verifiedSkillsCount.toInt(),
                            completedProjectsCount = doc.projectsCount.toInt(),
                            completedStepsCount = doc.completedStepsCount.toInt(),
                            note = doc.triggerEvent,
                            recordedAtMillis = doc.createdAt?.toDate()?.time ?: 0L
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordProgressSnapshot(snapshot: ProgressSnapshot): Result<String> {
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("progress_history")
        val docRef = collectionRef.document()
        val safeTrigger = snapshot.note.trim().ifBlank { "Career Progress Update" }.take(180)
        val safeCareer = snapshot.targetCareer.trim().ifBlank { "Machine Learning Engineer" }.take(150)
        val payload = mapOf(
            "userId" to uid,
            "readinessScore" to snapshot.readinessScore.coerceIn(0, 100).toLong(),
            "targetCareer" to safeCareer,
            "skillsCount" to snapshot.skillsCount.coerceIn(0, 500).toLong(),
            "verifiedSkillsCount" to snapshot.verifiedSkillsCount.coerceIn(0, 500).toLong(),
            "projectsCount" to snapshot.completedProjectsCount.coerceIn(0, 500).toLong(),
            "completedStepsCount" to snapshot.completedStepsCount.coerceIn(0, 1000).toLong(),
            "triggerEvent" to safeTrigger,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        val uid = requireUserId()
        val userDocRef = db.collection("users").document(uid)
        val subcollections = listOf(
            "expeditions",
            "projects",
            "saved_roles",
            "job_analyses",
            "applications",
            "progress_history"
        )
        return try {
            for (sub in subcollections) {
                val snapshot = userDocRef.collection(sub).get().await()
                snapshot.documents.chunked(450).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDocRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userDocRef.path)
            Result.failure(e)
        }
    }
}
