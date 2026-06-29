package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class PortfolioApplicationDao {
    @Query("SELECT * FROM portfolio_applications ORDER BY account_id, source, remote_id DESC")
    abstract fun observeApplications(): Flow<List<PortfolioApplicationEntity>>

    @Query("SELECT * FROM portfolio_application_details")
    abstract fun observeApplicationDetails(): Flow<List<PortfolioApplicationDetailEntity>>

    @Query(
        """
        SELECT * FROM portfolio_application_details
        WHERE account_id = :accountId AND source = :source AND remote_id = :remoteId
        """,
    )
    abstract suspend fun getDetail(
        accountId: String,
        source: String,
        remoteId: Long,
    ): PortfolioApplicationDetailEntity?

    @Query(
        """
        SELECT * FROM portfolio_applications
        WHERE account_id = :accountId AND source = :source AND remote_id = :remoteId
        """,
    )
    abstract suspend fun getSummary(
        accountId: String,
        source: String,
        remoteId: Long,
    ): PortfolioApplicationEntity?

    @Transaction
    open suspend fun replaceSummaries(
        accountId: String,
        source: String,
        applications: List<PortfolioApplicationEntity>,
    ) {
        require(applications.all { application ->
            application.accountId == accountId && application.source == source
        })
        if (applications.isEmpty()) {
            deleteSummaries(accountId, source)
        } else {
            deleteMissingSummaries(accountId, source, applications.map { it.remoteId })
            upsertSummaries(applications)
        }
    }

    @Upsert
    abstract suspend fun upsertDetail(detail: PortfolioApplicationDetailEntity)

    @Query(
        """
        DELETE FROM portfolio_applications
        WHERE account_id = :accountId AND source = :source
        """,
    )
    protected abstract suspend fun deleteSummaries(accountId: String, source: String)

    @Query(
        """
        DELETE FROM portfolio_applications
        WHERE account_id = :accountId
            AND source = :source
            AND remote_id NOT IN (:remoteIds)
        """,
    )
    protected abstract suspend fun deleteMissingSummaries(
        accountId: String,
        source: String,
        remoteIds: List<Long>,
    )

    @Upsert
    protected abstract suspend fun upsertSummaries(
        applications: List<PortfolioApplicationEntity>,
    )
}
