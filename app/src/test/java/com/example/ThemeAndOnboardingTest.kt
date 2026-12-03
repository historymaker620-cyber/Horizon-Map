package com.example

import com.example.data.HighVacancyRoles
import com.example.data.PresetRoles
import com.example.ui.components.CoursePlatformPalette
import com.example.ui.theme.HorizonDisplayFont
import com.example.ui.theme.HorizonLightPalette
import com.example.ui.theme.SatoshiFontFamily
import com.example.ui.viewmodel.AnalyzeMode
import com.example.ui.viewmodel.HorizonMapViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndOnboardingTest {

    @Test
    fun `original light theme palette and Satoshi font family are restored`() {
        assertFalse(HorizonLightPalette.isDark)
        assertEquals(SatoshiFontFamily, HorizonDisplayFont)
        assertNotNull(HorizonLightPalette.bgMain)
        assertNotNull(HorizonLightPalette.accentMutedBlue)
        assertNotNull(HorizonLightPalette.statusPositive)
    }

    @Test
    fun `course platform badge palette styles consistently for light theme`() {
        val style = CoursePlatformPalette.styleFor(platform = "Coursera", isDark = false)
        assertTrue(style.containerBg.alpha > 0.5f)
        assertNotNull(style.accent)
    }

    @Test
    fun `skill gap analyst and all 30 plus IT career destinations are unlocked`() {
        val modes = HorizonMapViewModel.allowedAnalyzeModes()
        assertEquals(AnalyzeMode.entries.size, modes.size)
        assertEquals(AnalyzeMode.SKILL_GAP, modes.first())
        assertTrue(modes.contains(AnalyzeMode.CAREER_DISCOVERY))
        assertTrue(modes.contains(AnalyzeMode.COMPARE_CAREERS))
        assertTrue(modes.contains(AnalyzeMode.RESUME_ANALYSIS))
        assertTrue(modes.contains(AnalyzeMode.JOB_DESCRIPTION))

        val destinations = PresetRoles.allCareerDestinationTitles()
        assertTrue("Expected 30+ IT career destinations, got ${destinations.size}", destinations.size >= 30)
        assertFalse("Destinations must never include Student", destinations.any { it.equals("Student", ignoreCase = true) })
    }

    @Test
    fun `student is available only as a current role and excluded from destinations`() {
        val currentRoleNames = PresetRoles.CURRENT_ROLES.map { it.name }.toSet()
        val destinationNames = PresetRoles.ROLES.map { it.name }.toSet()
        val oasisTitles = HighVacancyRoles.ROLES.map { it.title }.toSet()
        val recommendedValues = PresetRoles.CAREER_RECOMMENDATIONS.values.flatten().toSet()

        assertTrue("Current roles should contain Student", "Student" in currentRoleNames)
        assertNotNull(PresetRoles.findCurrentRoleProfile("Student"))
        assertTrue("Recommendation keys should include Student as source role", "Student" in PresetRoles.CAREER_RECOMMENDATIONS.keys)

        assertFalse("Target destinations must never include Student", "Student" in destinationNames)
        assertNull(PresetRoles.ROLES.find { it.name.equals("Student", ignoreCase = true) })
        assertFalse("HighVacancyRoles must never include Student", "Student" in oasisTitles)
        assertFalse("Recommended destination values must never include Student", "Student" in recommendedValues)
    }

    @Test
    fun `role catalogs and recommendations exclude non-IT job roles`() {
        val disallowedRoles = setOf(
            "Product Manager",
            "Project Manager",
            "Scrum Master",
            "UX Designer",
            "UI Designer",
            "Graphic Designer",
            "3D Artist",
            "Technical Writer",
            "Aerospace Engineer",
            "Mechanical Engineer",
            "Electrical Engineer",
            "Civil Engineer",
            "Chemical Engineer",
            "Biomedical Engineer",
            "Industrial Engineer",
            "Financial Analyst",
            "Investment Banker",
            "Quantitative Analyst",
            "Accountant",
            "Marketing Manager",
            "SEO Specialist",
            "Sales Representative",
            "Customer Success Manager",
            "Human Resources Manager",
            "Recruiter",
            "Lawyer/Attorney",
            "Physician/Doctor",
            "Registered Nurse",
            "Educator/Teacher",
            "Architect",
            "Operations Manager",
            "Actuary & Quantitative Risk Data Scientist"
        )

        val currentRoleNames = PresetRoles.CURRENT_ROLES.map { it.name }.toSet()
        val presetNames = PresetRoles.ROLES.map { it.name }.toSet()
        val oasisTitles = HighVacancyRoles.ROLES.map { it.title }.toSet()
        val recommendedValues = PresetRoles.CAREER_RECOMMENDATIONS.values.flatten().toSet()
        val recommendedKeys = PresetRoles.CAREER_RECOMMENDATIONS.keys

        disallowedRoles.forEach { forbidden ->
            assertFalse("CurrentRoles should not contain $forbidden", forbidden in currentRoleNames)
            assertFalse("PresetRoles should not contain $forbidden", forbidden in presetNames)
            assertFalse("HighVacancyRoles should not contain $forbidden", forbidden in oasisTitles)
            assertFalse("Recommendations should not contain $forbidden", forbidden in recommendedValues)
            assertFalse("Recommendation keys should not contain $forbidden", forbidden in recommendedKeys)
        }
    }
}
