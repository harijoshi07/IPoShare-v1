package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.ApplicantDao
import com.example.iposhare_v1.data.local.database.SavedApplicantEntity
import com.example.iposhare_v1.data.remote.meroshare.MeroShareVerificationRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareVerificationResult
import com.example.iposhare_v1.data.security.ApplicantCipher
import com.example.iposhare_v1.data.security.EncryptedApplicantValue
import com.example.iposhare_v1.domain.model.ApplicantCredentials
import com.example.iposhare_v1.domain.model.ApplicantUpdate
import com.example.iposhare_v1.domain.model.DepositoryParticipant
import com.example.iposhare_v1.domain.model.SavedApplicant
import com.example.iposhare_v1.domain.repository.ApplicantDeleteResult
import com.example.iposhare_v1.domain.repository.ApplicantMutationResult
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

internal class DefaultApplicantRepository(
    private val dao: ApplicantDao,
    private val cipher: ApplicantCipher,
    private val verificationSource: MeroShareVerificationRemoteSource,
    private val generateId: () -> String = { UUID.randomUUID().toString() },
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : ApplicantRepository {
    private val mutationMutex = Mutex()

    override fun observeApplicants(): Flow<List<SavedApplicant>> =
        dao.observeApplicants().map { entities ->
            entities.map { entity -> entity.toDomain() }
        }

    override suspend fun create(
        credentials: ApplicantCredentials,
    ): ApplicantMutationResult = mutationMutex.withLock {
        if (!credentials.isLocallyValid()) return@withLock ApplicantMutationResult.InvalidCredentials
        try {
            val normalizedUsername = credentials.username.trim()
            if (dao.getApplicants().any { entity ->
                    entity.dpId == credentials.depositoryParticipant.id &&
                        entity.decrypt(entity.usernameCiphertext, entity.usernameIv)
                            .equals(normalizedUsername, ignoreCase = true)
                }
            ) {
                return@withLock ApplicantMutationResult.Duplicate
            }
            when (
                val verification = verificationSource.verify(
                    clientId = credentials.depositoryParticipant.id,
                    username = normalizedUsername,
                    password = credentials.password,
                )
            ) {
                is MeroShareVerificationResult.Verified -> {
                    val now = currentEpochMillis()
                    val entity = credentials.toEntity(
                        id = generateId(),
                        name = verification.name,
                        username = normalizedUsername,
                        createdAt = now,
                        updatedAt = now,
                    )
                    dao.insert(entity)
                    ApplicantMutationResult.Saved(entity.toDomain())
                }
                else -> verification.toMutationResult()
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ApplicantMutationResult.Failed
        }
    }

    override suspend fun update(
        id: String,
        changes: ApplicantUpdate,
    ): ApplicantMutationResult = mutationMutex.withLock {
        try {
            val existing = dao.getById(id) ?: return@withLock ApplicantMutationResult.NotFound
            val username = existing.decrypt(existing.usernameCiphertext, existing.usernameIv)
            val password = changes.password?.takeIf(String::isNotBlank)
                ?: existing.decrypt(existing.passwordCiphertext, existing.passwordIv)
            val crn = changes.crn?.takeIf(String::isNotBlank)
                ?: existing.decrypt(existing.crnCiphertext, existing.crnIv)
            val mpin = changes.mpin?.takeIf(String::isNotBlank)
                ?: existing.decrypt(existing.mpinCiphertext, existing.mpinIv)
            val credentials = ApplicantCredentials(
                depositoryParticipant = DepositoryParticipant(
                    existing.dpId,
                    existing.dpCode,
                    existing.dpName,
                ),
                username = username,
                password = password,
                crn = crn,
                mpin = mpin,
            )
            if (!credentials.isLocallyValid()) {
                return@withLock ApplicantMutationResult.InvalidCredentials
            }
            when (
                val verification = verificationSource.verify(
                    clientId = existing.dpId,
                    username = username,
                    password = password,
                )
            ) {
                is MeroShareVerificationResult.Verified -> {
                    val name = cipher.encrypt(verification.name)
                    val encryptedPassword = cipher.encrypt(password)
                    val encryptedCrn = cipher.encrypt(crn)
                    val encryptedMpin = cipher.encrypt(mpin)
                    val updatedAt = currentEpochMillis()
                    val updated = dao.update(
                        id = id,
                        nameCiphertext = name.ciphertext,
                        nameIv = name.iv,
                        passwordCiphertext = encryptedPassword.ciphertext,
                        passwordIv = encryptedPassword.iv,
                        crnCiphertext = encryptedCrn.ciphertext,
                        crnIv = encryptedCrn.iv,
                        mpinCiphertext = encryptedMpin.ciphertext,
                        mpinIv = encryptedMpin.iv,
                        updatedAt = updatedAt,
                    )
                    if (updated == 0) {
                        ApplicantMutationResult.NotFound
                    } else {
                        ApplicantMutationResult.Saved(
                            existing.copy(
                                nameCiphertext = name.ciphertext,
                                nameIv = name.iv,
                                passwordCiphertext = encryptedPassword.ciphertext,
                                passwordIv = encryptedPassword.iv,
                                crnCiphertext = encryptedCrn.ciphertext,
                                crnIv = encryptedCrn.iv,
                                mpinCiphertext = encryptedMpin.ciphertext,
                                mpinIv = encryptedMpin.iv,
                                updatedAtEpochMillis = updatedAt,
                            ).toDomain(),
                        )
                    }
                }
                else -> verification.toMutationResult()
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ApplicantMutationResult.Failed
        }
    }

    override suspend fun delete(id: String): ApplicantDeleteResult = mutationMutex.withLock {
        try {
            if (dao.deleteById(id) == 0) {
                ApplicantDeleteResult.NotFound
            } else {
                ApplicantDeleteResult.Deleted
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ApplicantDeleteResult.Failed
        }
    }

    private fun ApplicantCredentials.toEntity(
        id: String,
        name: String,
        username: String,
        createdAt: Long,
        updatedAt: Long,
    ): SavedApplicantEntity {
        val encryptedName = cipher.encrypt(name)
        val encryptedUsername = cipher.encrypt(username)
        val encryptedPassword = cipher.encrypt(password)
        val encryptedCrn = cipher.encrypt(crn.trim())
        val encryptedMpin = cipher.encrypt(mpin)
        return SavedApplicantEntity(
            id = id,
            dpId = depositoryParticipant.id,
            dpCode = depositoryParticipant.code,
            dpName = depositoryParticipant.name,
            nameCiphertext = encryptedName.ciphertext,
            nameIv = encryptedName.iv,
            usernameCiphertext = encryptedUsername.ciphertext,
            usernameIv = encryptedUsername.iv,
            passwordCiphertext = encryptedPassword.ciphertext,
            passwordIv = encryptedPassword.iv,
            crnCiphertext = encryptedCrn.ciphertext,
            crnIv = encryptedCrn.iv,
            mpinCiphertext = encryptedMpin.ciphertext,
            mpinIv = encryptedMpin.iv,
            createdAtEpochMillis = createdAt,
            updatedAtEpochMillis = updatedAt,
        )
    }

    private fun SavedApplicantEntity.toDomain(): SavedApplicant = SavedApplicant(
        id = id,
        name = decrypt(nameCiphertext, nameIv),
        depositoryParticipant = DepositoryParticipant(dpId, dpCode, dpName),
        maskedMeroShareId = decrypt(usernameCiphertext, usernameIv).maskUsername(),
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

    private fun SavedApplicantEntity.decrypt(ciphertext: ByteArray, iv: ByteArray): String =
        cipher.decrypt(EncryptedApplicantValue(ciphertext, iv))
}

private fun ApplicantCredentials.isLocallyValid(): Boolean =
    depositoryParticipant.id > 0 &&
        username.isNotBlank() &&
        password.isNotBlank() &&
        crn.isNotBlank() &&
        mpin.matches(Regex("^[0-9]{4}$"))

private fun String.maskUsername(): String = when (length) {
    0 -> ""
    1, 2 -> "*".repeat(length)
    3, 4 -> take(1) + "*".repeat(length - 2) + takeLast(1)
    else -> take(2) + "*".repeat((length - 4).coerceAtLeast(2)) + takeLast(2)
}

private fun MeroShareVerificationResult.toMutationResult(): ApplicantMutationResult = when (this) {
    is MeroShareVerificationResult.Verified -> error("Verified is handled by the caller")
    MeroShareVerificationResult.InvalidCredentials -> ApplicantMutationResult.InvalidCredentials
    MeroShareVerificationResult.AccountBlocked -> ApplicantMutationResult.AccountBlocked
    MeroShareVerificationResult.MissingProfileName -> ApplicantMutationResult.MissingProfileName
    MeroShareVerificationResult.NetworkFailure -> ApplicantMutationResult.NetworkFailure
    MeroShareVerificationResult.InvalidResponse -> ApplicantMutationResult.Failed
}
