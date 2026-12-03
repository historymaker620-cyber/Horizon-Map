package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillGapLocalDao {
    @Query("SELECT * FROM user_skills WHERE userId = :userId ORDER BY createdAtMillis ASC, id ASC")
    fun observeUserSkills(userId: String): Flow<List<UserSkillEntity>>

    @Query("SELECT * FROM target_roles WHERE userId = :userId AND isActive = 1 ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeActiveTargetRole(userId: String): Flow<TargetRoleEntity?>

    @Transaction
    @Query("SELECT * FROM skill_gap_analyses WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeAnalysesWithItems(userId: String): Flow<List<SkillGapAnalysisWithItems>>

    @Transaction
    @Query("SELECT * FROM target_roles WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observeTargetRolesWithAnalyses(userId: String): Flow<List<TargetRoleWithAnalyses>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSkill(skill: UserSkillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSkills(skills: List<UserSkillEntity>)

    @Query("DELETE FROM user_skills WHERE userId = :userId AND normalizedName = :normalizedName")
    suspend fun deleteUserSkillByNormalizedName(userId: String, normalizedName: String)

    @Query("DELETE FROM user_skills WHERE userId = :userId")
    suspend fun deleteAllUserSkills(userId: String)

    @Query("UPDATE target_roles SET isActive = 0 WHERE userId = :userId AND isActive = 1")
    suspend fun deactivateTargetRolesForUser(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTargetRole(role: TargetRoleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(analysis: SkillGapAnalysisEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGapItems(items: List<SkillGapItemEntity>)

    @Query("UPDATE skill_gap_items SET isResolved = :isResolved WHERE id = :itemId")
    suspend fun updateGapItemResolved(itemId: Long, isResolved: Boolean)

    @Query("DELETE FROM skill_gap_analyses WHERE id = :analysisId")
    suspend fun deleteAnalysisById(analysisId: Long)

    @Query("DELETE FROM target_roles WHERE userId = :userId")
    suspend fun deleteAllTargetRolesForUser(userId: String)

    @Query("DELETE FROM skill_gap_analyses WHERE userId = :userId")
    suspend fun deleteAllAnalysesForUser(userId: String)

    @Transaction
    suspend fun clearAllForUser(userId: String) {
        deleteAllAnalysesForUser(userId)
        deleteAllTargetRolesForUser(userId)
        deleteAllUserSkills(userId)
    }

    @Transaction
    suspend fun replaceUserSkills(userId: String, skills: List<UserSkillEntity>) {
        deleteAllUserSkills(userId)
        if (skills.isNotEmpty()) {
            insertUserSkills(skills)
        }
    }

    @Transaction
    suspend fun saveActiveTargetRole(role: TargetRoleEntity): Long {
        deactivateTargetRolesForUser(role.userId)
        return insertTargetRole(role.copy(isActive = true))
    }

    @Transaction
    suspend fun saveAnalysisWithItems(
        analysis: SkillGapAnalysisEntity,
        items: List<SkillGapItemEntity>
    ): Long {
        val analysisId = insertAnalysis(analysis)
        if (items.isNotEmpty()) {
            insertGapItems(items.map { it.copy(analysisId = analysisId) })
        }
        return analysisId
    }
}
