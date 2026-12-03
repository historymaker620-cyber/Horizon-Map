package com.example.data.firebase

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.AnalysisResult
import com.example.data.ApplicationEntry
import com.example.data.ApplicationStage
import com.example.data.JobAnalysisReport
import com.example.data.PortfolioProject
import com.example.data.RoadmapItem
import com.example.data.SavedRole
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class HorizonFirestoreRepositoryRuleTest : FirestoreEmulatorTestBase() {

    private fun sampleResult(): AnalysisResult = AnalysisResult(
        currentRole = "Android Developer",
        targetRole = "Backend Developer",
        experienceLevel = "Intermediate",
        matchPercentage = 55.0,
        readinessScore = 64.0,
        analysisType = "skill_gap",
        matchedSkills = listOf("Git", "Kotlin"),
        missingSkills = listOf("Docker", "PostgreSQL"),
        bonusSkills = listOf("Compose"),
        fieldNotes = "Great foundation for backend architecture.",
        roadmap = listOf(
            RoadmapItem(
                week = "1-2",
                skill = "Docker",
                priority = "High",
                description = "Learn containers.",
                milestones = listOf("Build image", "Run compose")
            )
        ),
        courses = emptyMap()
    )

    @Test
    fun ensureAndSaveUserProfile_authenticatedOwner_succeedsAndEmits(): Unit = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = HorizonFirestoreRepository(firestore, auth)

        val ensureResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureUserProfile(defaultName = "Alice Explorer", email = ALICE_EMAIL)
        }
        assertTrue("ensureResult failed: ${ensureResult.exceptionOrNull()}", ensureResult.isSuccess)

        val saveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveUserProfile(
                name = "Alice Updated",
                email = ALICE_EMAIL,
                skills = listOf("Kotlin", "Firestore"),
                neededSkills = listOf("Kubernetes"),
                goals = "Principal Engineer",
                completedCourses = listOf("Kotlin Fundamentals"),
                xp = 250L,
                streak = 7L,
                unlockedBadges = listOf("profile_sync"),
                completedStepKeys = listOf("Kotlin Fundamentals::1"),
                targetCareer = "Data Engineer",
                experienceLevel = "Intermediate",
                subscriptionTier = "FREE",
                lastReadinessScore = 72L,
                verifiedSkills = listOf("Kotlin"),
                onboardingCompleted = true
            )
        }
        assertTrue("saveResult failed: ${saveResult.exceptionOrNull()}", saveResult.isSuccess)

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUserProfile(uid).first { it?.name == "Alice Updated" }
        }
        assertNotNull(observed)
        assertEquals(250L, observed?.xp)
        assertEquals("Data Engineer", observed?.targetCareer)
        assertEquals(72L, observed?.lastReadinessScore)
        assertEquals(listOf("Kotlin", "Firestore"), observed?.skills)
        assertEquals(listOf("Kotlin"), observed?.verifiedSkills)
        assertEquals(true, observed?.onboardingCompleted)
    }

    @Test
    fun saveObserveAndDeleteExpedition_authenticatedOwner_succeeds(): Unit = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = HorizonFirestoreRepository(firestore, auth)
        val uniqueRole = "Cloud Architect ${UUID.randomUUID().toString().take(6)}"

        val saveRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveExpedition(sampleResult().copy(targetRole = uniqueRole))
        }
        assertTrue("saveExpedition failed: ${saveRes.exceptionOrNull()}", saveRes.isSuccess)
        val expeditionId = saveRes.getOrThrow()
        assertTrue(expeditionId.isNotBlank())

        val expeditions = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeExpeditions(uid).first { list -> list.any { it.id == expeditionId } }
        }
        assertTrue(expeditions.any { it.targetRole == uniqueRole })

        val delRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.deleteExpedition(expeditionId)
        }
        assertTrue("deleteExpedition failed: ${delRes.exceptionOrNull()}", delRes.isSuccess)

        val afterDelete = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeExpeditions(uid).first { list -> list.none { it.id == expeditionId } }
        }
        assertFalse(afterDelete.any { it.id == expeditionId })
    }

    @Test
    fun projectsSavedRolesAndJobAnalyses_authenticatedOwner_crudSucceeds(): Unit = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = HorizonFirestoreRepository(firestore, auth)

        val projId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveProject(
                PortfolioProject(
                    title = "Sales Intelligence Dashboard ${UUID.randomUUID().toString().take(4)}",
                    summary = "Built ETL and KPI layer in Python + SQL.",
                    difficulty = "Intermediate",
                    skillsDemonstrated = listOf("Python", "SQL"),
                    technologies = listOf("PostgreSQL", "FastAPI"),
                    repoOrDemoUrl = "https://github.com/example/sales",
                    targetCareer = "Data Engineer",
                    status = "Completed"
                )
            ).getOrThrow()
        }
        val projects = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProjects(uid).first { list -> list.any { it.id == projId } }
        }
        assertTrue(projects.any { it.id == projId })
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { repository.deleteProject(projId) }.isSuccess)

        val roleDocId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveOasisRole(
                SavedRole(
                    roleId = "ai_security_redteam",
                    roleTitle = "AI Security & Red-Teaming Engineer",
                    sector = "Cybersecurity & Defense",
                    notes = "Target frontier role"
                )
            ).getOrThrow()
        }
        val savedRoles = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeSavedRoles(uid).first { list -> list.any { it.id == roleDocId } }
        }
        assertTrue(savedRoles.any { it.roleId == "ai_security_redteam" })
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { repository.removeSavedRole(roleDocId) }.isSuccess)

        val jobId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveJobAnalysis(
                JobAnalysisReport(
                    jobTitle = "ML Platform Engineer",
                    companyName = "Atlas Labs",
                    alignmentScore = 72.0,
                    matchedSkills = listOf("Python", "Docker"),
                    missingSkills = listOf("Kubernetes"),
                    preferredSkills = listOf("Terraform"),
                    experienceExpectation = "2-4 years",
                    prepPlan = listOf("Learn Kubernetes deployments"),
                    analysisKind = "job_description",
                    summary = "Strong core match."
                )
            ).getOrThrow()
        }
        val analyses = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeJobAnalyses(uid).first { list -> list.any { it.id == jobId } }
        }
        assertTrue(analyses.any { it.id == jobId })
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { repository.deleteJobAnalysis(jobId) }.isSuccess)

        val appId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveApplication(
                ApplicationEntry(
                    jobTitle = "ML Platform Engineer",
                    companyName = "Atlas Labs",
                    stage = ApplicationStage.TARGETING,
                    alignmentScore = 72.0,
                    notes = "Needs Kubernetes lab",
                    nextAction = "Complete K8s docs",
                    linkedJobAnalysisId = jobId
                )
            ).getOrThrow()
        }
        val apps = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeApplications(uid).first { list -> list.any { it.id == appId } }
        }
        assertTrue(apps.any { it.id == appId && it.stage == ApplicationStage.TARGETING })
        assertTrue(
            withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.updateApplication(appId, ApplicationStage.INTERVIEW, "Technical screen booked", "Review system design")
            }.isSuccess
        )
        val updatedApps = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeApplications(uid).first { list -> list.any { it.id == appId && it.stage == ApplicationStage.INTERVIEW } }
        }
        assertTrue(updatedApps.any { it.notes.contains("screen booked") })
        assertTrue(withTimeout(DEFAULT_TIMEOUT_MS) { repository.deleteApplication(appId) }.isSuccess)
    }

    @Test
    fun observeUserProfile_crossUserAccess_failsWithPermissionDenied(): Unit = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = HorizonFirestoreRepository(firestore, auth)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.ensureUserProfile(defaultName = "Alice", email = ALICE_EMAIL)
        }

        signInTestUser(BOB_EMAIL)
        val bobRepo = HorizonFirestoreRepository(firestore, auth)

        var caught: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeUserProfile(aliceUid).first()
            }
        } catch (t: Throwable) {
            caught = t
        }
        val firestoreException = checkNotNull(caught?.unwrapFirestoreException()) {
            "Expected nested FirebaseFirestoreException, got $caught"
        }
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException.code)
    }

    @Test
    fun observeProjects_crossUserAndUnauthenticated_failsWithPermissionDenied(): Unit = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        signInTestUser(BOB_EMAIL)
        val bobRepo = HorizonFirestoreRepository(firestore, auth)

        var crossCaught: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeProjects(aliceUid).first()
            }
        } catch (t: Throwable) {
            crossCaught = t
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            checkNotNull(crossCaught?.unwrapFirestoreException()).code
        )

        auth.signOut()
        val unauthRepo = HorizonFirestoreRepository(firestore, auth)
        var unauthCaught: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                unauthRepo.observeJobAnalyses("some_uid_123").first()
            }
        } catch (t: Throwable) {
            unauthCaught = t
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            checkNotNull(unauthCaught?.unwrapFirestoreException()).code
        )
    }

    @Test
    fun observeExpeditions_unauthenticatedUser_failsWithPermissionDenied(): Unit = runBlocking {
        auth.signOut()
        val repository = HorizonFirestoreRepository(firestore, auth)

        var caught: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeExpeditions("some_uid_123").first()
            }
        } catch (t: Throwable) {
            caught = t
        }
        val firestoreException = checkNotNull(caught?.unwrapFirestoreException()) {
            "Expected nested FirebaseFirestoreException, got $caught"
        }
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException.code)
    }

    @Test
    fun progressHistory_andMonetizationFields_authenticatedOwner_succeedsAndDeletes(): Unit = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = HorizonFirestoreRepository(firestore, auth)

        assertTrue(
            withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.ensureUserProfile(defaultName = "Alice Pro", email = ALICE_EMAIL)
            }.isSuccess
        )

        // Update monetization, quota, and weeklyCheckInOptIn fields cleanly
        val validUpdate = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateProfileFields(
                mapOf(
                    "subscriptionTier" to "PRO",
                    "entitlementPlan" to "PRO_MONTHLY",
                    "hasCareerReportAccess" to true,
                    "billingStatus" to "ACTIVE",
                    "entitlementSource" to "GOOGLE_PLAY",
                    "usagePeriodKey" to "2026-11",
                    "careerAnalysesUsed" to 2L,
                    "aiAdvisorUsed" to 4L,
                    "jobAnalysesUsed" to 1L,
                    "weeklyCheckInOptIn" to false
                )
            )
        }
        assertTrue("Monetization updateProfileFields failed: ${validUpdate.exceptionOrNull()}", validUpdate.isSuccess)

        val updatedDoc = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeUserProfile(uid).first { it?.entitlementPlan == "PRO_MONTHLY" }
        }
        assertEquals("ACTIVE", updatedDoc?.billingStatus)
        assertEquals(false, updatedDoc?.weeklyCheckInOptIn)
        assertEquals(true, updatedDoc?.hasCareerReportAccess)

        // Invalid entitlementPlan should be rejected by firestore.rules
        val invalidUpdate = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateProfileFields(mapOf("entitlementPlan" to "HACKED_LIFETIME"))
        }
        assertTrue("Invalid entitlementPlan must be rejected", invalidUpdate.isFailure)
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            invalidUpdate.exceptionOrNull()?.unwrapFirestoreException()?.code
        )

        // Progress history write & observe
        val snapRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.recordProgressSnapshot(
                com.example.data.ProgressSnapshot(
                    targetCareer = "Machine Learning Engineer",
                    readinessScore = 74,
                    technicalSkillsPct = 70,
                    portfolioPct = 80,
                    learningProgressPct = 65,
                    skillsCount = 6,
                    verifiedSkillsCount = 2,
                    completedProjectsCount = 1,
                    completedStepsCount = 3,
                    note = "Completed PyTorch Project"
                )
            )
        }
        assertTrue("recordProgressSnapshot failed: ${snapRes.exceptionOrNull()}", snapRes.isSuccess)
        val snapId = snapRes.getOrThrow()

        val history = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProgressHistory(uid).first { list -> list.any { it.id == snapId } }
        }
        assertTrue(history.any { it.id == snapId && it.readinessScore == 74 && it.note == "Completed PyTorch Project" })

        // Account deletion removes progress_history & profile cleanly
        val deleteAllRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.deleteAllUserData()
        }
        assertTrue("deleteAllUserData failed: ${deleteAllRes.exceptionOrNull()}", deleteAllRes.isSuccess)

        val afterHistory = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeProgressHistory(uid).first()
        }
        assertTrue(afterHistory.isEmpty())
    }

    private companion object {
        const val ALICE_EMAIL = "alice_horizon@test.com"
        const val BOB_EMAIL = "bob_horizon@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
