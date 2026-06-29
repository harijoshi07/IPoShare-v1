package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "portfolio_account_sync",
    foreignKeys = [
        ForeignKey(
            entity = SavedApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class PortfolioAccountSyncEntity(
    @PrimaryKey
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "last_attempt_at_epoch_millis")
    val lastAttemptAtEpochMillis: Long?,
    @ColumnInfo(name = "last_successful_full_sync_at_epoch_millis")
    val lastSuccessfulFullSyncAtEpochMillis: Long?,
)

@Entity(
    tableName = "portfolio_dataset_sync",
    primaryKeys = ["account_id", "dataset"],
    foreignKeys = [
        ForeignKey(
            entity = SavedApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("account_id")],
)
internal data class PortfolioDatasetSyncEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    val dataset: String,
    @ColumnInfo(name = "last_successful_sync_at_epoch_millis")
    val lastSuccessfulSyncAtEpochMillis: Long?,
    val failure: String?,
)

@Entity(
    tableName = "portfolio_valuation_snapshots",
    primaryKeys = ["account_id", "nepal_date"],
    foreignKeys = [
        ForeignKey(
            entity = SavedApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["account_id", "recorded_at_epoch_millis"])],
)
internal data class PortfolioValuationSnapshotEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "nepal_date")
    val nepalDate: String,
    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long,
    @ColumnInfo(name = "previous_close_value_minor")
    val previousCloseValueMinor: Long,
    @ColumnInfo(name = "last_transaction_value_minor")
    val lastTransactionValueMinor: Long,
)
