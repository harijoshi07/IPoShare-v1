package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

internal const val PUBLIC_ISSUE_CACHE_METADATA_ID = 1

@Entity(tableName = "issue_cache_metadata")
internal data class IssueCacheMetadataEntity(
    @PrimaryKey
    val id: Int = PUBLIC_ISSUE_CACHE_METADATA_ID,
    @ColumnInfo(name = "last_successful_refresh_epoch_millis")
    val lastSuccessfulRefreshEpochMillis: Long,
)
