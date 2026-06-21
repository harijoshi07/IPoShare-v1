package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "depository_participants")
internal data class DepositoryParticipantEntity(
    @PrimaryKey
    val id: Int,
    val code: String,
    val name: String,
)

@Entity(tableName = "depository_participant_metadata")
internal data class DepositoryParticipantMetadataEntity(
    @PrimaryKey
    val singletonId: Int = 1,
    @ColumnInfo(name = "refreshed_at_epoch_millis")
    val refreshedAtEpochMillis: Long,
)
