package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.PublicIssue
import kotlinx.coroutines.flow.Flow

interface PublicIssueRepository {
    fun observeIssues(): Flow<List<PublicIssue>>

    suspend fun refresh(): Result<Unit>
}
