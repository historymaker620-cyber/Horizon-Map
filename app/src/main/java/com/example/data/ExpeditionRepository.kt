package com.example.data

import com.example.data.db.ExpeditionDao
import com.example.data.db.ExpeditionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class ExpeditionRepository(private val dao: ExpeditionDao) {

    val allExpeditions: Flow<List<AnalysisResult>> = dao.getAllExpeditions().map { entities ->
        entities.map { entity ->
            mapEntityToResult(entity)
        }
    }

    suspend fun saveExpedition(result: AnalysisResult): Long {
        val entity = ExpeditionEntity(
            currentRole = result.currentRole,
            targetRole = result.targetRole,
            experienceLevel = result.experienceLevel,
            matchPercentage = result.matchPercentage,
            matchedSkillsCsv = result.matchedSkills.joinToString(","),
            missingSkillsCsv = result.missingSkills.joinToString(","),
            bonusSkillsCsv = result.bonusSkills.joinToString(","),
            fieldNotes = result.fieldNotes,
            roadmapJson = serializeRoadmap(result.roadmap)
        )
        return dao.insertExpedition(entity)
    }

    suspend fun getExpedition(id: Int): AnalysisResult? {
        val entity = dao.getExpeditionById(id) ?: return null
        return mapEntityToResult(entity)
    }

    suspend fun deleteExpedition(id: Int) {
        dao.deleteExpeditionById(id)
    }

    suspend fun clearAll() {
        dao.deleteAllExpeditions()
    }

    private fun mapEntityToResult(entity: ExpeditionEntity): AnalysisResult {
        val matched = if (entity.matchedSkillsCsv.isEmpty()) emptyList() else entity.matchedSkillsCsv.split(",")
        val missing = if (entity.missingSkillsCsv.isEmpty()) emptyList() else entity.missingSkillsCsv.split(",")
        val bonus = if (entity.bonusSkillsCsv.isEmpty()) emptyList() else entity.bonusSkillsCsv.split(",")
        
        val roadmap = deserializeRoadmap(entity.roadmapJson)
        val courseMapping = missing.associateWith { PresetRoles.getCoursesForSkill(it) }

        return AnalysisResult(
            currentRole = entity.currentRole,
            targetRole = entity.targetRole,
            experienceLevel = entity.experienceLevel,
            matchPercentage = entity.matchPercentage,
            matchedSkills = matched,
            missingSkills = missing,
            bonusSkills = bonus,
            fieldNotes = entity.fieldNotes,
            roadmap = roadmap,
            courses = courseMapping
        )
    }

    private fun serializeRoadmap(items: List<RoadmapItem>): String {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("week", item.week)
                put("skill", item.skill)
                put("priority", item.priority)
                put("description", item.description)
                put("milestones", JSONArray(item.milestones))
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun deserializeRoadmap(json: String): List<RoadmapItem> {
        val list = mutableListOf<RoadmapItem>()
        if (json.isEmpty()) return list
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val msArray = obj.optJSONArray("milestones")
                val msList = mutableListOf<String>()
                if (msArray != null) {
                    for (j in 0 until msArray.length()) {
                        msList.add(msArray.optString(j))
                    }
                }
                list.add(
                    RoadmapItem(
                        week = obj.optString("week"),
                        skill = obj.optString("skill"),
                        priority = obj.optString("priority", "High"),
                        description = obj.optString("description"),
                        milestones = msList
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
