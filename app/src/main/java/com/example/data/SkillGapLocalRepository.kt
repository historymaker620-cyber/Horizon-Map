package com.example.data

import com.example.data.db.SkillGapAnalysisEntity
import com.example.data.db.SkillGapAnalysisWithItems
import com.example.data.db.SkillGapItemEntity
import com.example.data.db.SkillGapLocalDao
import com.example.data.db.TargetRoleEntity
import com.example.data.db.TargetRoleWithAnalyses
import com.example.data.db.UserSkillEntity
import kotlinx.coroutines.flow.Flow

class SkillGapLocalRepository(
    private val dao: SkillGapLocalDao
) {
    fun observeUserSkills(userId: String): Flow<List<UserSkillEntity>> =
        dao.observeUserSkills(userId)

    fun observeActiveTargetRole(userId: String): Flow<TargetRoleEntity?> =
        dao.observeActiveTargetRole(userId)

    fun observeAnalysesWithItems(userId: String): Flow<List<SkillGapAnalysisWithItems>> =
        dao.observeAnalysesWithItems(userId)

    fun observeTargetRolesWithAnalyses(userId: String): Flow<List<TargetRoleWithAnalyses>> =
        dao.observeTargetRolesWithAnalyses(userId)

    suspend fun addUserSkill(
        userId: String,
        skillName: String,
        proficiencyLevel: String = "Intermediate",
        source: String = "manual"
    ) {
        val clean = skillName.trim()
        if (clean.isEmpty()) return
        val normalized = CareerReadinessCalculator.SkillMatcher.normalize(clean)
        dao.insertUserSkill(
            UserSkillEntity(
                userId = userId,
                skillName = clean,
                normalizedName = normalized,
                proficiencyLevel = proficiencyLevel.ifBlank { "Intermediate" },
                source = source,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeUserSkill(userId: String, skillName: String) {
        val normalized = CareerReadinessCalculator.SkillMatcher.normalize(skillName)
        if (normalized.isEmpty()) return
        dao.deleteUserSkillByNormalizedName(userId, normalized)
    }

    suspend fun replaceUserSkills(
        userId: String,
        skills: List<String>,
        proficiencyLevel: String = "Intermediate",
        source: String = "manual"
    ) {
        val now = System.currentTimeMillis()
        val entities = skills
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { CareerReadinessCalculator.SkillMatcher.normalize(it) }
            .mapIndexed { idx, name ->
                UserSkillEntity(
                    userId = userId,
                    skillName = name,
                    normalizedName = CareerReadinessCalculator.SkillMatcher.normalize(name),
                    proficiencyLevel = proficiencyLevel.ifBlank { "Intermediate" },
                    source = source,
                    createdAtMillis = now + idx
                )
            }
        dao.replaceUserSkills(userId, entities)
    }

    suspend fun saveTargetRoleSelection(
        userId: String,
        currentRole: String,
        targetRole: String,
        experienceLevel: String,
        requiredSkills: List<String>
    ): Long {
        val cleanTarget = targetRole.trim().ifBlank { "Machine Learning Engineer" }
        val cleanCurrent = currentRole.trim().ifBlank { "Software Developer" }
        val cleanExp = experienceLevel.trim().ifBlank { "Intermediate" }
        val csv = requiredSkills.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("|")
        return dao.saveActiveTargetRole(
            TargetRoleEntity(
                userId = userId,
                currentRole = cleanCurrent,
                targetRole = cleanTarget,
                experienceLevel = cleanExp,
                requiredSkillsCsv = csv,
                isActive = true,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveSkillGapResult(
        userId: String,
        targetRoleId: Long?,
        result: AnalysisResult,
        gapDetails: List<SkillGapDetail>
    ): Long {
        val analysis = SkillGapAnalysisEntity(
            userId = userId,
            targetRoleId = targetRoleId,
            currentRole = result.currentRole,
            targetRole = result.targetRole,
            experienceLevel = result.experienceLevel,
            matchPercentage = result.matchPercentage,
            matchedSkillsCsv = encodeList(result.matchedSkills),
            missingSkillsCsv = encodeList(result.missingSkills),
            bonusSkillsCsv = encodeList(result.bonusSkills),
            fieldNotes = result.fieldNotes,
            createdAtMillis = if (result.createdAtMillis > 0L) result.createdAtMillis else System.currentTimeMillis()
        )
        val detailMap = gapDetails.associateBy { CareerReadinessCalculator.SkillMatcher.normalize(it.skill) }
        val items = result.missingSkills.map { skill ->
            val detail = detailMap[CareerReadinessCalculator.SkillMatcher.normalize(skill)]
            SkillGapItemEntity(
                analysisId = 0L,
                skillName = skill,
                priority = detail?.priority ?: "Medium",
                difficulty = detail?.difficulty ?: "Intermediate",
                whyItMatters = detail?.whyItMatters
                    ?: "Core capability for ${result.targetRole} technical evaluations.",
                prerequisitesCsv = encodeList(detail?.prerequisites.orEmpty()),
                isResolved = false
            )
        }
        return dao.saveAnalysisWithItems(analysis, items)
    }

    suspend fun toggleGapResolved(itemId: Long, isResolved: Boolean) {
        dao.updateGapItemResolved(itemId, isResolved)
    }

    suspend fun deleteAnalysis(analysisId: Long) {
        dao.deleteAnalysisById(analysisId)
    }

    suspend fun clearAllForUser(userId: String) {
        dao.clearAllForUser(userId)
    }

    fun toAnalysisResult(record: SkillGapAnalysisWithItems): AnalysisResult {
        val analysis = record.analysis
        val matched = decodeList(analysis.matchedSkillsCsv)
        val missing = decodeList(analysis.missingSkillsCsv)
        val bonus = decodeList(analysis.bonusSkillsCsv)
        val roadmapItems = if (record.items.isNotEmpty()) {
            record.items.mapIndexed { idx, item ->
                val prereqs = decodeList(item.prerequisitesCsv)
                RoadmapItem(
                    week = "${idx * 2 + 1}-${idx * 2 + 2}",
                    skill = item.skillName,
                    priority = item.priority,
                    description = item.whyItMatters,
                    milestones = if (prereqs.isNotEmpty()) {
                        listOf("Review prerequisites: ${prereqs.joinToString(", ")}", "Build and verify ${item.skillName} artifact")
                    } else {
                        listOf("Complete core drills for ${item.skillName}", "Ship demonstrable ${item.skillName} project")
                    }
                )
            }
        } else {
            AnalysisService.calculateGap(
                currentRole = analysis.currentRole,
                targetRole = analysis.targetRole,
                currentSkills = matched + bonus,
                experienceLevel = analysis.experienceLevel
            ).roadmap
        }

        val readinessReport = CareerReadinessCalculator.evaluateReadiness(
            targetCareer = analysis.targetRole,
            experienceLevel = analysis.experienceLevel,
            ownedSkills = matched + bonus,
            neededSkills = missing,
            goals = analysis.targetRole,
            completedCourses = emptyList(),
            completedProjects = emptyList(),
            completedStepCount = record.items.count { it.isResolved },
            totalRoadmapSteps = record.items.size.coerceAtLeast(1)
        )

        return AnalysisResult(
            id = "local_${analysis.id}",
            currentRole = analysis.currentRole,
            targetRole = analysis.targetRole,
            experienceLevel = analysis.experienceLevel,
            matchPercentage = analysis.matchPercentage,
            matchedSkills = matched,
            missingSkills = missing,
            bonusSkills = bonus,
            fieldNotes = analysis.fieldNotes,
            roadmap = roadmapItems,
            courses = missing.associateWith { HighVacancyRoles.getCoursesForSkill(it) },
            readinessScore = readinessReport.overallScore.toDouble(),
            analysisType = "skill_gap_local",
            createdAtMillis = analysis.createdAtMillis
        )
    }

    companion object {
        private const val DELIMITER = "|"

        fun encodeList(values: List<String>): String =
            values.map { it.trim().replace(DELIMITER, "/") }
                .filter { it.isNotEmpty() }
                .joinToString(DELIMITER)

        fun decodeList(raw: String): List<String> =
            if (raw.isBlank()) emptyList()
            else raw.split(DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }
    }
}
