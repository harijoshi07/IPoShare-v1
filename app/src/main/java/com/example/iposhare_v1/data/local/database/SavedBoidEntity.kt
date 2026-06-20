package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_boids")
internal data class SavedBoidEntity(
    @PrimaryKey
    val id: String,
    val ciphertext: ByteArray,
    val iv: ByteArray,
    @ColumnInfo(name = "label_ciphertext")
    val labelCiphertext: ByteArray?,
    @ColumnInfo(name = "label_iv")
    val labelIv: ByteArray?,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,
)
