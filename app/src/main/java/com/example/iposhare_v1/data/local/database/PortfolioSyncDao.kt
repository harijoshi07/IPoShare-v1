package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface PortfolioSyncDao {
    @Query("SELECT * FROM portfolio_account_sync ORDER BY account_id")
    fun observeAccountSync(): Flow<List<PortfolioAccountSyncEntity>>

    @Query("SELECT * FROM portfolio_dataset_sync ORDER BY account_id, dataset")
    fun observeDatasetSync(): Flow<List<PortfolioDatasetSyncEntity>>

    @Query(
        """
        SELECT * FROM portfolio_valuation_snapshots
        ORDER BY account_id, recorded_at_epoch_millis
        """,
    )
    fun observeValuationSnapshots(): Flow<List<PortfolioValuationSnapshotEntity>>

    @Query("SELECT * FROM portfolio_account_sync WHERE account_id = :accountId")
    suspend fun getAccountSync(accountId: String): PortfolioAccountSyncEntity?

    @Query("SELECT * FROM portfolio_dataset_sync WHERE account_id = :accountId")
    suspend fun getDatasetSync(accountId: String): List<PortfolioDatasetSyncEntity>

    @Upsert
    suspend fun upsertAccountSync(sync: PortfolioAccountSyncEntity)

    @Upsert
    suspend fun upsertDatasetSync(sync: PortfolioDatasetSyncEntity)

    @Upsert
    suspend fun upsertValuationSnapshot(snapshot: PortfolioValuationSnapshotEntity)

    @Query(
        """
        DELETE FROM portfolio_valuation_snapshots
        WHERE recorded_at_epoch_millis < :cutoffEpochMillis
        """,
    )
    suspend fun deleteValuationSnapshotsBefore(cutoffEpochMillis: Long)
}
