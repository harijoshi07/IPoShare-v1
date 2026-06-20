package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.SavedBoid
import kotlinx.coroutines.flow.Flow

interface SavedBoidRepository {
    fun observeSavedBoids(): Flow<List<SavedBoid>>

    suspend fun save(boid: String, label: String? = null): SaveBoidResult

    suspend fun rename(id: String, label: String?): RenameBoidResult

    suspend fun delete(id: String): DeleteBoidResult
}

sealed interface SaveBoidResult {
    data class Saved(val savedBoid: SavedBoid) : SaveBoidResult
    data object InvalidFormat : SaveBoidResult
    data object InvalidLabel : SaveBoidResult
    data object Duplicate : SaveBoidResult
    data object Failed : SaveBoidResult
}

sealed interface RenameBoidResult {
    data class Renamed(val savedBoid: SavedBoid) : RenameBoidResult
    data object InvalidLabel : RenameBoidResult
    data object NotFound : RenameBoidResult
    data object Failed : RenameBoidResult
}

sealed interface DeleteBoidResult {
    data object Deleted : DeleteBoidResult
    data object NotFound : DeleteBoidResult
    data object Failed : DeleteBoidResult
}
