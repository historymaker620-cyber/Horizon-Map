package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpeditionDao {
    @Query("SELECT * FROM expeditions ORDER BY timestamp DESC")
    fun getAllExpeditions(): Flow<List<ExpeditionEntity>>

    @Query("SELECT * FROM expeditions WHERE id = :id LIMIT 1")
    suspend fun getExpeditionById(id: Int): ExpeditionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpedition(expedition: ExpeditionEntity): Long

    @Query("DELETE FROM expeditions WHERE id = :id")
    suspend fun deleteExpeditionById(id: Int)

    @Query("DELETE FROM expeditions")
    suspend fun deleteAllExpeditions()
}
