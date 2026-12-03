package com.example.data

import com.example.data.db.SkillGapAnalysisEntity
import com.example.data.db.SkillGapAnalysisWithItems
import com.example.data.db.SkillGapItemEntity
import com.example.data.db.SkillGapLocalDao
import com.example.data.db.TargetRoleEntity
import com.example.data.db.TargetRoleWithAnalyses
import com.example.data.db.UserSkillEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class InMemorySkillGapLocalDao : SkillGapLocalDao {
    private val skills = MutableStateFlow<List<UserSkillEntity>>(emptyList())
    private val roles = MutableStateFlow<List<TargetRoleEntity>>(emptyList())
    private val analyses = MutableStateFlow<List<SkillGapAnalysisEntity>>(emptyList())
    private val items = MutableStateFlow<List<SkillGapItemEntity>>(emptyList())
    private var nextId = 1L

    override fun observeUserSkills(userId: String): Flow<List<UserSkillEntity>> =
        skills.map { list -> list.filter { it.userId == userId }.sortedBy { it.id } }

    override fun observeActiveTargetRole(userId: String): Flow<TargetRoleEntity?> =
        roles.map { list ->
            list.filter { it.userId == userId && it.isActive }
                .maxByOrNull { it.updatedAtMillis }
        }

    override fun observeAnalysesWithItems(userId: String): Flow<List<SkillGapAnalysisWithItems>> =
        analyses.map { list ->
            list.filter { it.userId == userId }
                .sortedByDescending { it.createdAtMillis }
                .map { analysis ->
                    SkillGapAnalysisWithItems(
                        analysis = analysis,
                        items = items.value.filter { it.analysisId == analysis.id }
                    )
                }
        }

    override fun observeTargetRolesWithAnalyses(userId: String): Flow<List<TargetRoleWithAnalyses>> =
        roles.map { list ->
            list.filter { it.userId == userId }
                .sortedByDescending { it.updatedAtMillis }
                .map { role ->
                    TargetRoleWithAnalyses(
                        targetRole = role,
                        analyses = analyses.value.filter { it.targetRoleId == role.id }
                    )
                }
        }

    override suspend fun insertUserSkill(skill: UserSkillEntity): Long {
        val id = if (skill.id == 0L) nextId++ else skill.id
        val row = skill.copy(id = id)
        skills.value = skills.value
            .filterNot { it.userId == row.userId && it.normalizedName == row.normalizedName } + row
        return id
    }

    override suspend fun insertUserSkills(skills: List<UserSkillEntity>) {
        skills.forEach { insertUserSkill(it) }
    }

    override suspend fun deleteUserSkillByNormalizedName(userId: String, normalizedName: String) {
        skills.value = skills.value.filterNot {
            it.userId == userId && it.normalizedName == normalizedName
        }
    }

    override suspend fun deleteAllUserSkills(userId: String) {
        skills.value = skills.value.filterNot { it.userId == userId }
    }

    override suspend fun deactivateTargetRolesForUser(userId: String) {
        roles.value = roles.value.map {
            if (it.userId == userId) it.copy(isActive = false) else it
        }
    }

    override suspend fun insertTargetRole(role: TargetRoleEntity): Long {
        val id = if (role.id == 0L) nextId++ else role.id
        roles.value = roles.value + role.copy(id = id)
        return id
    }

    override suspend fun insertAnalysis(analysis: SkillGapAnalysisEntity): Long {
        val id = if (analysis.id == 0L) nextId++ else analysis.id
        analyses.value = analyses.value + analysis.copy(id = id)
        return id
    }

    override suspend fun insertGapItems(items: List<SkillGapItemEntity>) {
        val assigned = items.map { item ->
            if (item.id == 0L) item.copy(id = nextId++) else item
        }
        this.items.value = this.items.value + assigned
    }

    override suspend fun updateGapItemResolved(itemId: Long, isResolved: Boolean) {
        items.value = items.value.map {
            if (it.id == itemId) it.copy(isResolved = isResolved) else it
        }
    }

    override suspend fun deleteAnalysisById(analysisId: Long) {
        analyses.value = analyses.value.filterNot { it.id == analysisId }
        items.value = items.value.filterNot { it.analysisId == analysisId }
    }

    override suspend fun deleteAllTargetRolesForUser(userId: String) {
        roles.value = roles.value.filterNot { it.userId == userId }
    }

    override suspend fun deleteAllAnalysesForUser(userId: String) {
        val removedIds = analyses.value.filter { it.userId == userId }.map { it.id }.toSet()
        analyses.value = analyses.value.filterNot { it.userId == userId }
        items.value = items.value.filterNot { it.analysisId in removedIds }
    }
}

class SkillGapLocalRepositoryTest {

    @Test
    fun addAndRemoveUserSkills_deduplicatesCaseInsensitively() = runTest {
        val dao = InMemorySkillGapLocalDao()
        val repo = SkillGapLocalRepository(dao)

        repo.addUserSkill("user_1", "Python", "Intermediate")
        repo.addUserSkill("user_1", "  python  ", "Advanced")
        repo.addUserSkill("user_1", "SQL", "Intermediate")

        val stored = repo.observeUserSkills("user_1").first()
        assertEquals(2, stored.size)
        assertTrue(stored.any { it.normalizedName == "python" && it.proficiencyLevel == "Advanced" })
        assertTrue(stored.any { it.normalizedName == "sql" })

        repo.removeUserSkill("user_1", "PYTHON")
        val afterDelete = repo.observeUserSkills("user_1").first()
        assertEquals(1, afterDelete.size)
        assertEquals("SQL", afterDelete.first().skillName)
    }

    @Test
    fun saveTargetRoleSelection_replacesPreviousActiveRole() = runTest {
        val dao = InMemorySkillGapLocalDao()
        val repo = SkillGapLocalRepository(dao)

        val firstId = repo.saveTargetRoleSelection(
            userId = "user_1",
            currentRole = "Software Developer",
            targetRole = "Machine Learning Engineer",
            experienceLevel = "Intermediate",
            requiredSkills = listOf("Python", "PyTorch", "Docker")
        )
        val secondId = repo.saveTargetRoleSelection(
            userId = "user_1",
            currentRole = "Software Developer",
            targetRole = "Data Engineer",
            experienceLevel = "Intermediate",
            requiredSkills = listOf("Python", "SQL", "Spark")
        )

        val active = repo.observeActiveTargetRole("user_1").first()
        assertNotNull(active)
        assertEquals(secondId, active?.id)
        assertEquals("Data Engineer", active?.targetRole)
        assertTrue(firstId != secondId)
    }

    @Test
    fun saveSkillGapResult_persistsGapItems_togglesResolution_andMapsToAnalysisResult() = runTest {
        val dao = InMemorySkillGapLocalDao()
        val repo = SkillGapLocalRepository(dao)

        val analysis = AnalysisService.calculateGap(
            currentRole = "Software Developer",
            targetRole = "Machine Learning Engineer",
            currentSkills = listOf("Python", "Git", "SQL"),
            experienceLevel = "Intermediate"
        )
        val details = CareerReadinessCalculator.getSkillPriorityDetails(
            missingSkills = analysis.missingSkills,
            targetCareer = analysis.targetRole
        )
        val roleId = repo.saveTargetRoleSelection(
            userId = "user_1",
            currentRole = analysis.currentRole,
            targetRole = analysis.targetRole,
            experienceLevel = analysis.experienceLevel,
            requiredSkills = CareerReadinessCalculator.getRequiredSkillsForCareer(analysis.targetRole)
        )

        val savedId = repo.saveSkillGapResult("user_1", roleId, analysis, details)
        val storedList = repo.observeAnalysesWithItems("user_1").first()
        assertEquals(1, storedList.size)

        val record = storedList.first()
        assertEquals(savedId, record.analysis.id)
        assertEquals(roleId, record.analysis.targetRoleId)
        assertEquals(analysis.missingSkills.size, record.items.size)
        assertFalse(record.items.first().isResolved)

        repo.toggleGapResolved(record.items.first().id, true)
        val updatedRecord = repo.observeAnalysesWithItems("user_1").first().first()
        assertTrue(updatedRecord.items.first().isResolved)

        val mapped = repo.toAnalysisResult(updatedRecord)
        assertEquals("Machine Learning Engineer", mapped.targetRole)
        assertEquals(analysis.missingSkills, mapped.missingSkills)
        assertTrue(mapped.roadmap.isNotEmpty())
        assertTrue(mapped.courses.isNotEmpty())

        repo.deleteAnalysis(savedId)
        assertTrue(repo.observeAnalysesWithItems("user_1").first().isEmpty())
    }

    @Test
    fun clearAllForUser_removesOnlyTargetUserRecords() = runTest {
        val dao = InMemorySkillGapLocalDao()
        val repo = SkillGapLocalRepository(dao)

        repo.addUserSkill("user_1", "Python")
        repo.addUserSkill("user_2", "Rust")
        repo.saveTargetRoleSelection("user_1", "Student", "Backend Developer", "Beginner", listOf("Java"))
        repo.saveTargetRoleSelection("user_2", "Student", "Security Engineer", "Intermediate", listOf("Linux"))

        repo.clearAllForUser("user_1")

        assertTrue(repo.observeUserSkills("user_1").first().isEmpty())
        assertEquals(null, repo.observeActiveTargetRole("user_1").first())
        assertEquals(1, repo.observeUserSkills("user_2").first().size)
        assertNotNull(repo.observeActiveTargetRole("user_2").first())
    }
}
