package com.example.iposhare_v1.data.security

internal interface BoidCipher {
    fun encrypt(plaintext: String): EncryptedBoid

    fun decrypt(encryptedBoid: EncryptedBoid): String
}

internal data class EncryptedBoid(
    val ciphertext: ByteArray,
    val iv: ByteArray,
)
