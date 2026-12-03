package com.example.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "user_skills",
    indices = [Index(value = ["userId", "normalizedName"], unique = true)]
)
data class UserSkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val skillName: String,
    val normalizedName: String,
    val proficiencyLevel: String = "Intermediate",
    val source: String = "manual",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "target_roles",
    indices = [Index(value = ["userId", "isActive"])]
)
data class TargetRoleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val currentRole: String,
    val targetRole: String,
    val experienceLevel: String,
    val requiredSkillsCsv: String,
    val isActive: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "skill_gap_analyses",
    foreignKeys = [
        ForeignKey(
            entity = TargetRoleEntity::class,
            parentColumns = ["id"],
            childColumns = ["targetRoleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["targetRoleId"]),
        Index(value = ["userId"])
    ]
)
data class SkillGapAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val targetRoleId: Long? = null,
    val currentRole: String,
    val targetRole: String,
    val experienceLevel: String,
    val matchPercentage: Double,
    val matchedSkillsCsv: String,
    val missingSkillsCsv: String,
    val bonusSkillsCsv: String,
    val fieldNotes: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "skill_gap_items",
    foreignKeys = [
        ForeignKey(
            entity = SkillGapAnalysisEntity::class,
            parentColumns = ["id"],
            childColumns = ["analysisId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["analysisId"])]
)
data class SkillGapItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val analysisId: Long,
    val skillName: String,
    val priority: String,
    val difficulty: String,
    val whyItMatters: String,
    val prerequisitesCsv: String,
    val isResolved: Boolean = false
)

data class SkillGapAnalysisWithItems(
    @Embedded val analysis: SkillGapAnalysisEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "analysisId"
    )
    val items: List<SkillGapItemEntity>
)

data class TargetRoleWithAnalyses(
    @Embedded val targetRole: TargetRoleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "targetRoleId"
    )
    val analyses: List<SkillGapAnalysisEntity>
)
