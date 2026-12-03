package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expeditions")
data class ExpeditionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val currentRole: String,
    val targetRole: String,
    val experienceLevel: String,
    val matchPercentage: Double,
    val matchedSkillsCsv: String,
    val missingSkillsCsv: String,
    val bonusSkillsCsv: String,
    val fieldNotes: String,
    val roadmapJson: String, // Weekly Cartography saved as serialized JSON strings
    val timestamp: Long = System.currentTimeMillis()
)
