package com.example.iposhare_v1.domain.repository

import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncPolicy
import com.example.iposhare_v1.domain.model.PortfolioApplicationDetailSyncResult
import com.example.iposhare_v1.domain.model.PortfolioApplicationId
import com.example.iposhare_v1.domain.model.PortfolioRefreshPolicy
import com.example.iposhare_v1.domain.model.PortfolioRefreshResult
import com.example.iposhare_v1.domain.model.PortfolioSnapshot
import kotlinx.coroutines.flow.Flow

interface PortfolioRepository {
    fun observePortfolio(): Flow<PortfolioSnapshot>

    suspend fun refresh(
        accountIds: List<PortfolioAccountId>,
        policy: PortfolioRefreshPolicy,
    ): PortfolioRefreshResult

    suspend fun syncApplicationDetails(
        ids: List<PortfolioApplicationId>,
        policy: PortfolioApplicationDetailSyncPolicy,
    ): PortfolioApplicationDetailSyncResult
}
