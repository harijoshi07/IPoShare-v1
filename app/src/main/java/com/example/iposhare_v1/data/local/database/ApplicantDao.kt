package com.example.iposhare_v1.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ApplicantDao {
    @Query("SELECT * FROM saved_applicants ORDER BY created_at_epoch_millis ASC")
    fun observeApplicants(): Flow<List<SavedApplicantEntity>>

    @Query("SELECT * FROM saved_applicants ORDER BY created_at_epoch_millis ASC")
    suspend fun getApplicants(): List<SavedApplicantEntity>

    @Insert
    suspend fun insert(entity: SavedApplicantEntity)

    @Query("SELECT * FROM saved_applicants WHERE id = :id")
    suspend fun getById(id: String): SavedApplicantEntity?

    @Query("DELETE FROM saved_applicants WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query(
        """
        UPDATE saved_applicants SET
            name_ciphertext = :nameCiphertext, name_iv = :nameIv,
            password_ciphertext = :passwordCiphertext, password_iv = :passwordIv,
            crn_ciphertext = :crnCiphertext, crn_iv = :crnIv,
            mpin_ciphertext = :mpinCiphertext, mpin_iv = :mpinIv,
            updated_at_epoch_millis = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun update(
        id: String,
        nameCiphertext: ByteArray,
        nameIv: ByteArray,
        passwordCiphertext: ByteArray,
        passwordIv: ByteArray,
        crnCiphertext: ByteArray,
        crnIv: ByteArray,
        mpinCiphertext: ByteArray,
        mpinIv: ByteArray,
        updatedAt: Long,
    ): Int
}

@Dao
internal interface DepositoryParticipantDao {
    @Query("SELECT * FROM depository_participants ORDER BY name COLLATE NOCASE ASC")
    fun observeParticipants(): Flow<List<DepositoryParticipantEntity>>

    @Query("SELECT COUNT(*) FROM depository_participants")
    suspend fun count(): Int

    @Query("SELECT * FROM depository_participant_metadata WHERE singletonId = 1")
    suspend fun metadata(): DepositoryParticipantMetadataEntity?

    @Insert
    suspend fun insertAll(participants: List<DepositoryParticipantEntity>)

    @Insert
    suspend fun insertMetadata(metadata: DepositoryParticipantMetadataEntity)

    @Query("DELETE FROM depository_participants")
    suspend fun deleteAll()

    @Query("DELETE FROM depository_participant_metadata")
    suspend fun deleteMetadata()

    @Transaction
    suspend fun replaceAll(
        participants: List<DepositoryParticipantEntity>,
        refreshedAtEpochMillis: Long,
    ) {
        deleteAll()
        deleteMetadata()
        insertAll(participants)
        insertMetadata(
            DepositoryParticipantMetadataEntity(
                refreshedAtEpochMillis = refreshedAtEpochMillis,
            ),
        )
    }
}
