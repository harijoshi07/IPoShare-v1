package com.example.iposhare_v1.domain.model

data class DepositoryParticipant(
    val id: Int,
    val code: String,
    val name: String,
)

data class SavedApplicant(
    val id: String,
    val name: String,
    val depositoryParticipant: DepositoryParticipant,
    val maskedMeroShareId: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

data class ApplicantCredentials(
    val depositoryParticipant: DepositoryParticipant,
    val username: String,
    val password: String,
    val crn: String,
    val mpin: String,
)

data class ApplicantUpdate(
    val password: String?,
    val crn: String?,
    val mpin: String?,
)
