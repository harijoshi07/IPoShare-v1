package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "portfolio_applications",
    primaryKeys = ["account_id", "source", "remote_id"],
    foreignKeys = [
        ForeignKey(
            entity = SavedApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["account_id", "source"])],
)
internal data class PortfolioApplicationEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    val source: String,
    @ColumnInfo(name = "remote_id")
    val remoteId: Long,
    @ColumnInfo(name = "company_share_id")
    val companyShareId: Long?,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    val symbol: String,
    @ColumnInfo(name = "share_group_name")
    val shareGroupName: String?,
    @ColumnInfo(name = "share_type_name")
    val shareTypeName: String?,
    @ColumnInfo(name = "sub_group_name")
    val subGroupName: String?,
    @ColumnInfo(name = "status_name")
    val statusName: String,
    val outcome: String,
)

@Entity(
    tableName = "portfolio_application_details",
    primaryKeys = ["account_id", "source", "remote_id"],
    foreignKeys = [
        ForeignKey(
            entity = PortfolioApplicationEntity::class,
            parentColumns = ["account_id", "source", "remote_id"],
            childColumns = ["account_id", "source", "remote_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class PortfolioApplicationDetailEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    val source: String,
    @ColumnInfo(name = "remote_id")
    val remoteId: Long,
    @ColumnInfo(name = "applied_at_epoch_millis")
    val appliedAtEpochMillis: Long,
    @ColumnInfo(name = "issue_closed_at_epoch_millis")
    val issueClosedAtEpochMillis: Long?,
    @ColumnInfo(name = "applied_units")
    val appliedUnits: Long,
    @ColumnInfo(name = "received_units")
    val receivedUnits: Long?,
    @ColumnInfo(name = "amount_minor")
    val amountMinor: Long,
    @ColumnInfo(name = "account_type_name")
    val accountTypeName: String?,
    @ColumnInfo(name = "registered_branch_name")
    val registeredBranchName: String?,
    val action: String?,
    @ColumnInfo(name = "stage_name")
    val stageName: String?,
    @ColumnInfo(name = "status_name")
    val statusName: String,
    @ColumnInfo(name = "status_description")
    val statusDescription: String?,
    val remarks: String?,
    val reason: String?,
    val outcome: String,
    @ColumnInfo(name = "cached_at_epoch_millis")
    val cachedAtEpochMillis: Long,
    @ColumnInfo(name = "summary_status_at_fetch")
    val summaryStatusAtFetch: String,
)
