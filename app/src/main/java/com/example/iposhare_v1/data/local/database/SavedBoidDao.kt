package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SavedBoidDao {
    @Query("SELECT * FROM saved_boids ORDER BY created_at_epoch_millis ASC")
    fun observeSavedBoids(): Flow<List<SavedBoidEntity>>

    @Query("SELECT * FROM saved_boids ORDER BY created_at_epoch_millis ASC")
    suspend fun getSavedBoids(): List<SavedBoidEntity>

    @Insert
    suspend fun insert(savedBoid: SavedBoidEntity)
}
