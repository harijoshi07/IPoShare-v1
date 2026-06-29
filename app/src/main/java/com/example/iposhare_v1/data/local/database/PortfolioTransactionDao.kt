package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class PortfolioTransactionDao {
    @Query(
        """
        SELECT * FROM portfolio_transactions
        ORDER BY occurred_at_epoch_millis DESC, transaction_key
        """,
    )
    abstract fun observeTransactions(): Flow<List<PortfolioTransactionEntity>>

    @Transaction
    open suspend fun replaceTransactions(
        accountId: String,
        transactions: List<PortfolioTransactionEntity>,
    ) {
        require(transactions.all { transaction -> transaction.accountId == accountId })
        deleteTransactions(accountId)
        insertTransactions(transactions)
    }

    @Query("DELETE FROM portfolio_transactions WHERE account_id = :accountId")
    protected abstract suspend fun deleteTransactions(accountId: String)

    @Insert
    protected abstract suspend fun insertTransactions(
        transactions: List<PortfolioTransactionEntity>,
    )
}
