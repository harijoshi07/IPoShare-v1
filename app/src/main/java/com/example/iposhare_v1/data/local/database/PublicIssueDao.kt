package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class PublicIssueDao {
    @Query(
        """
        SELECT * FROM public_issues
        ORDER BY closing_date DESC, company_name ASC
        """,
    )
    abstract fun observeIssues(): Flow<List<PublicIssueEntity>>

    @Query(
        """
        SELECT last_successful_refresh_epoch_millis
        FROM issue_cache_metadata
        WHERE id = 1
        """,
    )
    abstract suspend fun getLastSuccessfulRefreshEpochMillis(): Long?

    @Transaction
    open suspend fun replaceIssues(
        issues: List<PublicIssueEntity>,
        refreshedAtEpochMillis: Long,
    ) {
        deleteIssues()
        insertIssues(issues)
        upsertMetadata(
            IssueCacheMetadataEntity(
                lastSuccessfulRefreshEpochMillis = refreshedAtEpochMillis,
            ),
        )
    }

    @Query("DELETE FROM public_issues")
    protected abstract suspend fun deleteIssues()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertIssues(issues: List<PublicIssueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun upsertMetadata(metadata: IssueCacheMetadataEntity)
}
