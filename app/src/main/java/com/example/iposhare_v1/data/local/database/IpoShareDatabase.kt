package com.example.iposhare_v1.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

internal const val IPO_SHARE_DATABASE_NAME = "ipo_share.db"

@Database(
    entities = [
        PublicIssueEntity::class,
        IssueCacheMetadataEntity::class,
        SavedBoidEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
internal abstract class IpoShareDatabase : RoomDatabase() {
    abstract fun publicIssueDao(): PublicIssueDao

    abstract fun savedBoidDao(): SavedBoidDao
}
