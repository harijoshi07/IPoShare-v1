package com.example.iposhare_v1.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_applicants")
internal data class SavedApplicantEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "dp_id")
    val dpId: Int,
    @ColumnInfo(name = "dp_code")
    val dpCode: String,
    @ColumnInfo(name = "dp_name")
    val dpName: String,
    @ColumnInfo(name = "name_ciphertext")
    val nameCiphertext: ByteArray,
    @ColumnInfo(name = "name_iv")
    val nameIv: ByteArray,
    @ColumnInfo(name = "username_ciphertext")
    val usernameCiphertext: ByteArray,
    @ColumnInfo(name = "username_iv")
    val usernameIv: ByteArray,
    @ColumnInfo(name = "password_ciphertext")
    val passwordCiphertext: ByteArray,
    @ColumnInfo(name = "password_iv")
    val passwordIv: ByteArray,
    @ColumnInfo(name = "crn_ciphertext")
    val crnCiphertext: ByteArray,
    @ColumnInfo(name = "crn_iv")
    val crnIv: ByteArray,
    @ColumnInfo(name = "mpin_ciphertext")
    val mpinCiphertext: ByteArray,
    @ColumnInfo(name = "mpin_iv")
    val mpinIv: ByteArray,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long,
)
