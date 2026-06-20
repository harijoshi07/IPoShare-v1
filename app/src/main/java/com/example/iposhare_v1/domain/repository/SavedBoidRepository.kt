package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.SavedBoid
import kotlinx.coroutines.flow.Flow

interface SavedBoidRepository {
    fun observeSavedBoids(): Flow<List<SavedBoid>>

    suspend fun save(boid: String): SaveBoidResult
}

sealed interface SaveBoidResult {
    data class Saved(val savedBoid: SavedBoid) : SaveBoidResult
    data object InvalidFormat : SaveBoidResult
    data object Duplicate : SaveBoidResult
    data object Failed : SaveBoidResult
}
