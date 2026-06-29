package com.example.iposhare_v1.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

internal const val IPO_SHARE_DATABASE_NAME = "ipo_share.db"

@Database(
    entities = [
        PublicIssueEntity::class,
        IssueCacheMetadataEntity::class,
        SavedBoidEntity::class,
        SavedApplicantEntity::class,
        DepositoryParticipantEntity::class,
        DepositoryParticipantMetadataEntity::class,
        PortfolioHoldingEntity::class,
        PortfolioTransactionEntity::class,
        PortfolioApplicationEntity::class,
        PortfolioApplicationDetailEntity::class,
        PortfolioAccountSyncEntity::class,
        PortfolioDatasetSyncEntity::class,
        PortfolioValuationSnapshotEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
internal abstract class IpoShareDatabase : RoomDatabase() {
    abstract fun publicIssueDao(): PublicIssueDao

    abstract fun savedBoidDao(): SavedBoidDao

    abstract fun applicantDao(): ApplicantDao

    abstract fun depositoryParticipantDao(): DepositoryParticipantDao

    abstract fun portfolioHoldingDao(): PortfolioHoldingDao

    abstract fun portfolioTransactionDao(): PortfolioTransactionDao

    abstract fun portfolioApplicationDao(): PortfolioApplicationDao

    abstract fun portfolioSyncDao(): PortfolioSyncDao
}
