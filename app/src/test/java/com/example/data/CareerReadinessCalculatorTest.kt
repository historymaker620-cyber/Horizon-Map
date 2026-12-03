package com.example.data

import com.example.ui.components.CoursePlatformPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CareerReadinessCalculatorTest {

    @Test
    fun `readiness increases when skills and portfolio projects are added`() {
        val baseline = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            ownedSkills = listOf("Python"),
            neededSkills = listOf("SQL", "PyTorch", "Docker"),
            goals = "",
            completedCourses = emptyList(),
            completedProjects = emptyList(),
            completedStepCount = 0,
            totalRoadmapSteps = 7
        )

        val progressed = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            ownedSkills = listOf("Python", "SQL", "PyTorch", "Docker", "TensorFlow"),
            neededSkills = emptyList(),
            goals = "Ship production machine learning systems end to end",
            completedCourses = listOf("Python Foundations", "Deep Learning"),
            completedProjects = listOf(
                PortfolioProject(
                    title = "Production ML Inference & Drift Monitor Service",
                    summary = "FastAPI + Docker service",
                    difficulty = "Intermediate",
                    skillsDemonstrated = listOf("Python", "PyTorch", "Docker"),
                    technologies = listOf("FastAPI", "Docker"),
                    targetCareer = "Machine Learning Engineer"
                )
            ),
            completedStepCount = 4,
            totalRoadmapSteps = 7
        )

        assertTrue(
            "Expected progressed score (${progressed.overallScore}) > baseline (${baseline.overallScore})",
            progressed.overallScore > baseline.overallScore
        )
        assertTrue(progressed.portfolioPct > baseline.portfolioPct)
        assertEquals(6, progressed.dimensions.size)
    }

    @Test
    fun `persistent roadmap spans Learn Build and Prove phases without duplicate steps`() {
        val roadmap = CareerReadinessCalculator.buildPersistentRoadmap(
            targetCareer = "Data Engineer",
            ownedSkills = listOf("Python"),
            neededSkills = listOf("SQL", "Spark", "Kafka"),
            experienceLevel = "Intermediate",
            completedStepKeys = emptySet(),
            completedProjects = emptyList()
        )

        assertTrue(roadmap.size >= 5)
        assertTrue(roadmap.any { it.phase == RoadmapPhase.LEARN })
        assertTrue(roadmap.any { it.phase == RoadmapPhase.BUILD })
        assertTrue(roadmap.any { it.phase == RoadmapPhase.PROVE })
        assertTrue(roadmap.first().isUnlocked)

        // Ensure no duplicate learn step titles when exact 3 missing skills exist
        val threeSkillRoadmap = CareerReadinessCalculator.buildPersistentRoadmap(
            targetCareer = "Backend Developer",
            ownedSkills = listOf(
                "Node.js", "SQL", "REST APIs", "Git", "MongoDB", "System Design",
                "Python", "Java", "Go", "AWS", "Redis", "GraphQL", "PostgreSQL"
            ),
            neededSkills = listOf("Kubernetes", "Docker", "CI/CD"),
            experienceLevel = "Intermediate",
            completedStepKeys = emptySet(),
            completedProjects = emptyList()
        )
        val stepIds = threeSkillRoadmap.map { it.id }
        assertEquals(stepIds.distinct().size, stepIds.size)
        val learnSkills = threeSkillRoadmap.filter { it.phase == RoadmapPhase.LEARN }.flatMap { it.requiredSkills }
        assertEquals(learnSkills.distinct().size, learnSkills.size)
    }

    @Test
    fun `career discovery ranks aligned technical paths from owned skills`() {
        val matches = CareerReadinessCalculator.discoverMatchingCareers(
            currentSkills = listOf("Python", "SQL", "Docker", "PyTorch"),
            experienceLevel = "Intermediate",
            goals = "Build machine learning and data engineering platforms",
            resumeText = ""
        )

        assertTrue(matches.isNotEmpty())
        assertTrue(matches.first().alignmentScore >= matches.last().alignmentScore)
        assertTrue(matches.all { it.missingSkills.isNotEmpty() || it.matchedSkills.isNotEmpty() })
    }

    @Test
    fun `job description analyzer separates multi-line nice-to-have skills from required`() {
        val report = CareerReadinessCalculator.analyzeJobDescriptionLocally(
            jobTitleInput = "Cloud ML Platform Engineer",
            companyInput = "Acme AI",
            jobDescriptionText = """
                Required:
                - Python, SQL, Docker, Kubernetes, AWS

                Nice to have:
                - Terraform
                - GraphQL
            """.trimIndent(),
            ownedSkills = listOf("Python", "SQL")
        )

        assertTrue(report.matchedSkills.contains("Python"))
        assertTrue(report.matchedSkills.contains("SQL"))
        assertTrue(report.missingSkills.contains("Docker"))
        assertTrue(report.missingSkills.contains("Kubernetes"))
        assertTrue(report.preferredSkills.contains("Terraform"))
        assertTrue(report.preferredSkills.contains("GraphQL"))
        assertFalse(report.missingSkills.contains("Terraform"))
        assertTrue(report.prepPlan.isNotEmpty())
        assertTrue(report.alignmentScore in 1.0..99.0)
    }

    @Test
    fun `skill matcher eliminates short-token false positives and resolves synonyms`() {
        val matcher = CareerReadinessCalculator.SkillMatcher

        // False-positive traps that broken substring matching used to fail
        assertFalse(matcher.matches("React", "R"))
        assertFalse(matcher.matches("Docker", "R"))
        assertFalse(matcher.matches("Rust", "R"))
        assertFalse(matcher.matches("CSS", "C"))
        assertFalse(matcher.matches("C++", "C"))
        assertFalse(matcher.matches("C#", "C"))
        assertFalse(matcher.matches("MongoDB", "Go"))
        assertFalse(matcher.matches("JavaScript", "Java"))
        assertFalse(matcher.matches("NoSQL", "SQL"))

        // True synonyms & aliases
        assertTrue(matcher.matches("Google Cloud", "GCP"))
        assertTrue(matcher.matches("Kubernetes", "K8s"))
        assertTrue(matcher.matches("PostgreSQL", "Postgres"))
        assertTrue(matcher.matches("Machine Learning", "ML"))
        assertTrue(matcher.matches("Terraform", "tf"))
    }

    @Test
    fun `prerequisite sorter places foundations before dependent technologies`() {
        val ordered = CareerReadinessCalculator.orderSkillsByPrerequisites(
            listOf("Kubernetes", "PyTorch", "Docker", "Python")
        )
        assertTrue(ordered.indexOf("Python") < ordered.indexOf("PyTorch"))
        assertTrue(ordered.indexOf("Docker") < ordered.indexOf("Kubernetes"))
    }

    @Test
    fun `role lookup matches variant titles and course platforms have distinct colors`() {
        val androidSkills = CareerReadinessCalculator.getRequiredSkillsForCareer("Android Engineer")
        assertTrue(androidSkills.contains("Kotlin"))
        assertTrue(androidSkills.contains("Jetpack Compose"))

        val yt = CoursePlatformPalette.styleFor("YouTube").accent
        val coursera = CoursePlatformPalette.styleFor("Coursera").accent
        val udemy = CoursePlatformPalette.styleFor("Udemy").accent
        val dlai = CoursePlatformPalette.styleFor("DeepLearning.AI").accent
        assertNotEquals(yt, coursera)
        assertNotEquals(coursera, udemy)
        assertNotEquals(udemy, dlai)
        assertNotEquals(yt, dlai)
    }
}

