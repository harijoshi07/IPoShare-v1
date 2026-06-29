package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "portfolio_holdings",
    primaryKeys = ["account_id", "normalized_script"],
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
internal data class PortfolioHoldingEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "normalized_script")
    val normalizedScript: String,
    val symbol: String,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    val isin: String?,
    @ColumnInfo(name = "current_units")
    val currentUnits: Long,
    @ColumnInfo(name = "free_units")
    val freeUnits: Long?,
    @ColumnInfo(name = "frozen_units")
    val frozenUnits: Long?,
    @ColumnInfo(name = "pledged_units")
    val pledgedUnits: Long?,
    @ColumnInfo(name = "demat_pending_units")
    val dematPendingUnits: Long?,
    @ColumnInfo(name = "locked_units")
    val lockedUnits: Long?,
    @ColumnInfo(name = "previous_closing_price_minor")
    val previousClosingPriceMinor: Long?,
    @ColumnInfo(name = "last_transaction_price_minor")
    val lastTransactionPriceMinor: Long?,
    @ColumnInfo(name = "previous_close_value_minor")
    val previousCloseValueMinor: Long?,
    @ColumnInfo(name = "last_transaction_value_minor")
    val lastTransactionValueMinor: Long?,
    val remarks: String?,
    @ColumnInfo(name = "captured_at_epoch_millis")
    val capturedAtEpochMillis: Long,
)
