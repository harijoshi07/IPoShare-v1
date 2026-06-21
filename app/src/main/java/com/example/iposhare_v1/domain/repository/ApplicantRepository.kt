package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.ApplicantCredentials
import com.example.iposhare_v1.domain.model.ApplicantUpdate
import com.example.iposhare_v1.domain.model.DepositoryParticipant
import com.example.iposhare_v1.domain.model.SavedApplicant
import kotlinx.coroutines.flow.Flow

interface ApplicantRepository {
    fun observeApplicants(): Flow<List<SavedApplicant>>

    suspend fun create(credentials: ApplicantCredentials): ApplicantMutationResult

    suspend fun update(id: String, changes: ApplicantUpdate): ApplicantMutationResult

    suspend fun delete(id: String): ApplicantDeleteResult
}

interface DepositoryParticipantRepository {
    fun observeParticipants(): Flow<List<DepositoryParticipant>>

    suspend fun refreshIfStale(maxAgeMillis: Long): ParticipantRefreshResult

    suspend fun forceRefresh(): ParticipantRefreshResult
}

sealed interface ApplicantMutationResult {
    data class Saved(val applicant: SavedApplicant) : ApplicantMutationResult
    data object Duplicate : ApplicantMutationResult
    data object NotFound : ApplicantMutationResult
    data object InvalidCredentials : ApplicantMutationResult
    data object AccountBlocked : ApplicantMutationResult
    data object MissingProfileName : ApplicantMutationResult
    data object NetworkFailure : ApplicantMutationResult
    data object Failed : ApplicantMutationResult
}

sealed interface ApplicantDeleteResult {
    data object Deleted : ApplicantDeleteResult
    data object NotFound : ApplicantDeleteResult
    data object Failed : ApplicantDeleteResult
}

sealed interface ParticipantRefreshResult {
    data object Refreshed : ParticipantRefreshResult
    data object Fresh : ParticipantRefreshResult
    data object Failed : ParticipantRefreshResult
}
