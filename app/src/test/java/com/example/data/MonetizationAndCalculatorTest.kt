package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MonetizationAndCalculatorTest {

    @Test
    fun monthlyUsageQuota_tracksLimitsAndResetsOnNewMonth() {
        val quota = MonthlyUsageQuota(
            periodKey = "2026-10",
            careerAnalysesUsed = 2,
            aiAdvisorUsed = 5,
            jobAnalysesUsed = 1
        )

        // With FREE_FULL_ACCESS_MODE = true, default calls unlock unlimited usage
        assertEquals(Int.MAX_VALUE, quota.remainingCareerAnalyses(hasPro = false, nowKey = "2026-10"))
        assertEquals(Int.MAX_VALUE, quota.remainingAiAdvisorRequests(hasPro = false, nowKey = "2026-10"))
        assertEquals(Int.MAX_VALUE, quota.remainingJobAnalyses(hasPro = false, nowKey = "2026-10"))

        // When monetization limits are enforced, quotas and monthly rollovers behave strictly
        assertEquals(1, quota.remainingCareerAnalyses(hasPro = false, nowKey = "2026-10", enforceLimits = true))
        assertEquals(0, quota.remainingAiAdvisorRequests(hasPro = false, nowKey = "2026-10", enforceLimits = true))
        assertEquals(0, quota.remainingJobAnalyses(hasPro = false, nowKey = "2026-10", enforceLimits = true))
        assertEquals(Int.MAX_VALUE, quota.remainingCareerAnalyses(hasPro = true, nowKey = "2026-10", enforceLimits = true))

        val nextMonth = quota.normalizedForCurrentMonth(nowKey = "2026-11")
        assertEquals("2026-11", nextMonth.periodKey)
        assertEquals(MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH, nextMonth.remainingCareerAnalyses(false, "2026-11", enforceLimits = true))
        assertEquals(MonetizationConfig.FREE_AI_ADVISOR_REQUESTS_PER_MONTH, nextMonth.remainingAiAdvisorRequests(false, "2026-11", enforceLimits = true))
        assertEquals(MonetizationConfig.FREE_JOB_ANALYSES_PER_MONTH, nextMonth.remainingJobAnalyses(false, "2026-11", enforceLimits = true))

        val incremented = nextMonth.incrementCareerAnalysis("2026-11")
        assertEquals(1, incremented.careerAnalysesUsed)
        assertEquals(MonetizationConfig.FREE_CAREER_ANALYSES_PER_MONTH - 1, incremented.remainingCareerAnalyses(false, "2026-11", enforceLimits = true))
    }

    @Test
    fun entitlementAccess_enforcesFreeReportAndProSeparation() {
        // Default FREE_FULL_ACCESS_MODE unlocks every capability for free
        val fullFreeModeAccess = SubscriptionTierManager.getAccess(EntitlementState())
        assertTrue(fullFreeModeAccess.isPro)
        assertTrue(fullFreeModeAccess.hasCareerReport)
        assertTrue(fullFreeModeAccess.canCompareCareers)
        assertTrue(fullFreeModeAccess.canRunApplicationReadiness)
        assertTrue(fullFreeModeAccess.canViewDeepSkillGaps)
        assertTrue(fullFreeModeAccess.canSimulateGoals)
        assertTrue(fullFreeModeAccess.canOptimizeDynamicRoadmap)
        assertTrue(fullFreeModeAccess.canViewWeeklyHorizonUpdate)

        // With paywall gates explicitly enforced, billing tier separation remains intact
        val freeAccess = SubscriptionTierManager.getAccess(EntitlementState(), enforcePaywallGates = true)
        assertFalse(freeAccess.isPro)
        assertFalse(freeAccess.hasCareerReport)
        assertFalse(freeAccess.canCompareCareers)
        assertFalse(freeAccess.canRunApplicationReadiness)
        assertFalse(freeAccess.canViewDeepSkillGaps)

        val pendingAccess = SubscriptionTierManager.getAccess(
            EntitlementState(
                plan = EntitlementPlan.PRO_MONTHLY,
                billingStatus = BillingStatus.PENDING,
                source = EntitlementSource.GOOGLE_PLAY
            ),
            enforcePaywallGates = true
        )
        assertFalse("Pending purchases must not unlock Pro before confirmation", pendingAccess.isPro)

        val oneTimeReportAccess = SubscriptionTierManager.getAccess(
            EntitlementState(
                plan = EntitlementPlan.CAREER_REPORT,
                hasCareerReportAccess = true,
                billingStatus = BillingStatus.ACTIVE,
                source = EntitlementSource.GOOGLE_PLAY
            ),
            enforcePaywallGates = true
        )
        assertEquals("FREE", EntitlementPlan.CAREER_REPORT.firestorePlanKey)
        assertFalse(oneTimeReportAccess.isPro)
        assertTrue(oneTimeReportAccess.hasCareerReport)
        assertTrue(oneTimeReportAccess.canRunApplicationReadiness)
        assertTrue(oneTimeReportAccess.canViewDeepSkillGaps)
        assertFalse(oneTimeReportAccess.canCompareCareers)

        val proAnnualAccess = SubscriptionTierManager.getAccess(
            EntitlementState(
                plan = EntitlementPlan.PRO_ANNUAL,
                hasCareerReportAccess = true,
                billingStatus = BillingStatus.ACTIVE,
                source = EntitlementSource.GOOGLE_PLAY
            ),
            enforcePaywallGates = true
        )
        assertTrue(proAnnualAccess.isPro)
        assertTrue(proAnnualAccess.canCompareCareers)
        assertTrue(proAnnualAccess.canSimulateGoals)
        assertTrue(proAnnualAccess.canOptimizeDynamicRoadmap)
    }

    @Test
    fun marketPulse_buildDailyDigestFromItems_summarizesCareerAndLayoffSignals() {
        val digest = MarketPulseService.buildDailyDigestFromItems(
            targetCareer = "MLOps Engineer",
            layoffsHeadline = "Cloud division announces 4% workforce reduction",
            careerHeadline = "Tech hiring stabilizes for AI Platform roles"
        )
        assertTrue(digest.title.contains("MLOps Engineer"))
        assertTrue(digest.body.contains("Cloud division"))
        assertTrue(digest.body.contains("Tech hiring"))

        val fallback = MarketPulseService.buildDailyDigestFromItems(
            targetCareer = "",
            layoffsHeadline = null,
            careerHeadline = null
        )
        assertTrue(fallback.title.isNotBlank())
        assertTrue(fallback.body.isNotBlank())
    }

    @Test
    fun careerReadinessCalculator_proIntelligenceFunctionsProduceMeaningfulOutputs() {
        val comparison = CareerReadinessCalculator.compareCareers(
            roleTitleA = "Machine Learning Engineer",
            roleTitleB = "Data Engineer",
            ownedSkills = listOf("Python", "SQL", "Git"),
            experienceLevel = "Intermediate",
            goals = "Build data pipelines and ML services"
        )
        assertEquals("Machine Learning Engineer", comparison.roleA.roleTitle)
        assertEquals("Data Engineer", comparison.roleB.roleTitle)
        assertTrue(comparison.sharedFoundationSkills.isNotEmpty())
        assertTrue(comparison.recommendationSummary.isNotBlank())

        val simulation = CareerReadinessCalculator.simulateCareerGoalImpact(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            currentSkills = listOf("Python", "Git"),
            verifiedSkills = setOf("Python"),
            simulatedNewSkills = listOf("PyTorch", "Docker", "Kubernetes"),
            neededSkills = listOf("PyTorch", "Docker"),
            goals = "Ship production ML systems",
            completedCourses = emptyList(),
            completedProjects = emptyList(),
            completedStepKeys = emptySet()
        )
        assertTrue(simulation.projectedReadinessScore >= simulation.currentReadinessScore)
        assertEquals(simulation.projectedReadinessScore - simulation.currentReadinessScore, simulation.readinessDelta)

        val baseNodes = CareerReadinessCalculator.buildPersistentRoadmap(
            targetCareer = "Backend Developer",
            ownedSkills = listOf("SQL", "Docker", "Git"),
            neededSkills = listOf("Kubernetes"),
            experienceLevel = "Intermediate",
            completedStepKeys = emptySet(),
            completedProjects = emptyList(),
            optimizeForMasteredSkills = false
        )
        val proNodes = CareerReadinessCalculator.buildPersistentRoadmap(
            targetCareer = "Backend Developer",
            ownedSkills = listOf("SQL", "Docker", "Git"),
            neededSkills = listOf("Kubernetes"),
            experienceLevel = "Intermediate",
            completedStepKeys = emptySet(),
            completedProjects = emptyList(),
            optimizeForMasteredSkills = true
        )
        assertTrue(proNodes.size <= baseNodes.size)

        val readiness = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Backend Developer",
            experienceLevel = "Intermediate",
            ownedSkills = listOf("Kotlin", "SQL", "Docker", "Git", "REST APIs"),
            neededSkills = listOf("Kubernetes"),
            goals = "Backend engineer",
            completedCourses = listOf("SQL Mastery"),
            completedProjects = listOf(
                PortfolioProject(
                    id = "p1",
                    title = "Order API",
                    summary = "Built scalable REST API",
                    difficulty = "Intermediate",
                    skillsDemonstrated = listOf("Kotlin", "SQL"),
                    technologies = listOf("Ktor", "PostgreSQL"),
                    repoOrDemoUrl = "",
                    targetCareer = "Backend Developer"
                )
            ),
            completedStepCount = 3,
            totalRoadmapSteps = 5,
            verifiedSkills = setOf("Kotlin", "SQL")
        )
        val appReadiness = CareerReadinessCalculator.evaluateApplicationReadiness(
            targetCareer = "Backend Developer",
            experienceLevel = "Intermediate",
            ownedSkills = listOf("Kotlin", "SQL", "Docker", "Git", "REST APIs"),
            verifiedSkills = setOf("Kotlin", "SQL"),
            completedProjects = listOf(
                PortfolioProject(
                    id = "p1",
                    title = "Order API",
                    summary = "Built scalable REST API",
                    difficulty = "Intermediate",
                    skillsDemonstrated = listOf("Kotlin", "SQL"),
                    technologies = listOf("Ktor", "PostgreSQL"),
                    repoOrDemoUrl = "",
                    targetCareer = "Backend Developer"
                )
            ),
            activeJobAnalysis = null,
            roadmapNodes = proNodes,
            readiness = readiness
        )
        assertTrue(appReadiness.summary.isNotBlank())
        assertTrue(appReadiness.nextRecommendedAction.isNotBlank())

        val weeklyUpdate = CareerReadinessCalculator.buildWeeklyHorizonUpdate(
            currentReadinessScore = 76,
            currentSkillsCount = 6,
            completedStepsCount = 4,
            completedProjectsCount = 1,
            nextBestStep = NextBestStep(
                title = "Learn Kubernetes",
                phase = RoadmapPhase.LEARN,
                whyPriority = "Required skill",
                estimatedEffort = "2 weeks",
                prerequisites = listOf("Docker"),
                expectedReadinessImpact = "+8 pts",
                actionTarget = "roadmap"
            ),
            history = listOf(
                ProgressSnapshot(
                    id = "snap1",
                    targetCareer = "Backend Developer",
                    readinessScore = 64,
                    technicalSkillsPct = 60,
                    portfolioPct = 0,
                    learningProgressPct = 40,
                    skillsCount = 4,
                    verifiedSkillsCount = 1,
                    completedProjectsCount = 0,
                    completedStepsCount = 2,
                    note = "Baseline",
                    recordedAtMillis = System.currentTimeMillis() - 3L * 24L * 60L * 60L * 1000L
                )
            )
        )
        assertEquals(12, weeklyUpdate.readinessDelta)
        assertEquals(2, weeklyUpdate.skillsDelta)
        assertEquals(2, weeklyUpdate.completedStepsDelta)
        assertEquals(1, weeklyUpdate.projectsDelta)
    }
}
