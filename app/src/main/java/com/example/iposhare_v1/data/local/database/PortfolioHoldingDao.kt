package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class PortfolioHoldingDao {
    @Query("SELECT * FROM portfolio_holdings ORDER BY account_id, normalized_script")
    abstract fun observeHoldings(): Flow<List<PortfolioHoldingEntity>>

    @Query("SELECT * FROM portfolio_holdings WHERE account_id = :accountId")
    abstract suspend fun getHoldings(accountId: String): List<PortfolioHoldingEntity>

    @Transaction
    open suspend fun replaceHoldings(
        accountId: String,
        holdings: List<PortfolioHoldingEntity>,
    ) {
        require(holdings.all { holding -> holding.accountId == accountId })
        deleteHoldings(accountId)
        insertHoldings(holdings)
    }

    @Query("DELETE FROM portfolio_holdings WHERE account_id = :accountId")
    protected abstract suspend fun deleteHoldings(accountId: String)

    @Insert
    protected abstract suspend fun insertHoldings(holdings: List<PortfolioHoldingEntity>)
}
