package com.example

import com.example.data.ApplicationStage
import com.example.data.CareerReadinessCalculator
import com.example.data.SkillVerificationCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun verifiedSkillsRaiseTechnicalReadinessScore() {
        val required = CareerReadinessCalculator.getRequiredSkillsForCareer("Machine Learning Engineer")
        val owned = required.take(4)

        val unverifiedReport = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            ownedSkills = owned,
            neededSkills = required.drop(4),
            goals = "Build and deploy machine learning services in production",
            completedCourses = listOf("Python Foundations"),
            completedProjects = emptyList(),
            completedStepCount = 1,
            totalRoadmapSteps = 7,
            verifiedSkills = emptySet()
        )

        val verifiedReport = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            ownedSkills = owned,
            neededSkills = required.drop(4),
            goals = "Build and deploy machine learning services in production",
            completedCourses = listOf("Python Foundations"),
            completedProjects = emptyList(),
            completedStepCount = 1,
            totalRoadmapSteps = 7,
            verifiedSkills = owned.toSet()
        )

        assertTrue(
            "Verified skills (${verifiedReport.technicalSkillsPct}) should exceed unverified (${unverifiedReport.technicalSkillsPct})",
            verifiedReport.technicalSkillsPct > unverifiedReport.technicalSkillsPct
        )
        assertTrue(
            "Overall readiness (${verifiedReport.overallScore}) should exceed unverified (${unverifiedReport.overallScore})",
            verifiedReport.overallScore > unverifiedReport.overallScore
        )
    }

    @Test
    fun skillVerificationCatalogProvidesValidQuizStructure() {
        val quiz = SkillVerificationCatalog.getBaselineQuiz("Python")
        assertEquals("Python", quiz.skillName)
        assertTrue(quiz.questions.size >= 3)
        quiz.questions.forEach { q ->
            assertTrue(q.options.size >= 3)
            assertTrue(q.correctIndex in q.options.indices)
        }
    }

    @Test
    fun applicationStageProgressesInExpectedOrder() {
        assertEquals(ApplicationStage.APPLIED, ApplicationStage.TARGETING.nextStage())
        assertEquals(ApplicationStage.SCREENING, ApplicationStage.APPLIED.nextStage())
        assertEquals(ApplicationStage.INTERVIEW, ApplicationStage.SCREENING.nextStage())
        assertEquals(ApplicationStage.OFFER, ApplicationStage.INTERVIEW.nextStage())
        assertEquals(null, ApplicationStage.OFFER.nextStage())
    }
}
