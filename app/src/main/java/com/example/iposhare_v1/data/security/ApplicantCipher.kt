package com.example.iposhare_v1.data.security

internal interface ApplicantCipher {
    fun encrypt(plaintext: String): EncryptedApplicantValue

    fun decrypt(value: EncryptedApplicantValue): String
}

internal data class EncryptedApplicantValue(
    val ciphertext: ByteArray,
    val iv: ByteArray,
)
