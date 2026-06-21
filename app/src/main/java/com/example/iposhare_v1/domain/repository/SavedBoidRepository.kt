package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.SavedBoid
import kotlinx.coroutines.flow.Flow

interface SavedBoidRepository {
    fun observeSavedBoids(): Flow<List<SavedBoid>>

    suspend fun save(boid: String, label: String? = null): SaveBoidResult

    suspend fun update(id: String, boid: String, label: String?): UpdateBoidResult

    suspend fun delete(id: String): DeleteBoidResult
}

sealed interface SaveBoidResult {
    data class Saved(val savedBoid: SavedBoid) : SaveBoidResult
    data object InvalidFormat : SaveBoidResult
    data object InvalidLabel : SaveBoidResult
    data object Duplicate : SaveBoidResult
    data object Failed : SaveBoidResult
}

sealed interface UpdateBoidResult {
    data class Updated(val savedBoid: SavedBoid) : UpdateBoidResult
    data object InvalidFormat : UpdateBoidResult
    data object InvalidLabel : UpdateBoidResult
    data object Duplicate : UpdateBoidResult
    data object NotFound : UpdateBoidResult
    data object Failed : UpdateBoidResult
}

sealed interface DeleteBoidResult {
    data object Deleted : DeleteBoidResult
    data object NotFound : DeleteBoidResult
    data object Failed : DeleteBoidResult
}
