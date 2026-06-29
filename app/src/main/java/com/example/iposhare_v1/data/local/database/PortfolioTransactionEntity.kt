package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "portfolio_transactions",
    primaryKeys = ["account_id", "transaction_key"],
    foreignKeys = [
        ForeignKey(
            entity = SavedApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["account_id", "occurred_at_epoch_millis"])],
)
internal data class PortfolioTransactionEntity(
    @ColumnInfo(name = "account_id")
    val accountId: String,
    @ColumnInfo(name = "transaction_key")
    val transactionKey: String,
    val symbol: String,
    @ColumnInfo(name = "company_name")
    val companyName: String,
    @ColumnInfo(name = "occurred_at_epoch_millis")
    val occurredAtEpochMillis: Long,
    val code: String,
    val description: String,
    @ColumnInfo(name = "transaction_units")
    val transactionUnits: Long,
    @ColumnInfo(name = "credit_units")
    val creditUnits: Long,
    @ColumnInfo(name = "debit_units")
    val debitUnits: Long,
    @ColumnInfo(name = "balance_after_units")
    val balanceAfterUnits: Long,
)
