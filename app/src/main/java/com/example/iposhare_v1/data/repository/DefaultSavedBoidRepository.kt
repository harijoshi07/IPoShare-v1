package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.SavedBoidDao
import com.example.iposhare_v1.data.local.database.SavedBoidEntity
import com.example.iposhare_v1.data.security.BoidCipher
import com.example.iposhare_v1.data.security.EncryptedBoid
import com.example.iposhare_v1.domain.model.SavedBoid
import com.example.iposhare_v1.domain.repository.DeleteBoidResult
import com.example.iposhare_v1.domain.repository.SaveBoidResult
import com.example.iposhare_v1.domain.repository.SavedBoidRepository
import com.example.iposhare_v1.domain.repository.UpdateBoidResult
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

private val validBoidPattern = Regex("^[0-9]{16}$")
private const val MAX_LABEL_LENGTH = 40

internal class DefaultSavedBoidRepository(
    private val dao: SavedBoidDao,
    private val cipher: BoidCipher,
    private val generateId: () -> String = { UUID.randomUUID().toString() },
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : SavedBoidRepository {
    private val mutationMutex = Mutex()

    override fun observeSavedBoids(): Flow<List<SavedBoid>> =
        dao.observeSavedBoids().map { entities ->
            entities.map { entity -> entity.toDomain() }
        }

    override suspend fun save(boid: String, label: String?): SaveBoidResult {
        if (!validBoidPattern.matches(boid)) return SaveBoidResult.InvalidFormat
        val normalizedLabel = normalizeLabel(label)
            ?: if (label.isNullOrBlank()) null else return SaveBoidResult.InvalidLabel

        return mutationMutex.withLock {
            try {
                val isDuplicate = dao.getSavedBoids().any { entity ->
                    entity.decryptValue() == boid
                }
                if (isDuplicate) return@withLock SaveBoidResult.Duplicate

                val savedBoid = SavedBoid(
                    id = generateId(),
                    value = boid,
                    label = normalizedLabel,
                    createdAtEpochMillis = currentEpochMillis(),
                )
                val encrypted = cipher.encrypt(boid)
                val encryptedLabel = normalizedLabel?.let(cipher::encrypt)
                dao.insert(
                    SavedBoidEntity(
                        id = savedBoid.id,
                        ciphertext = encrypted.ciphertext,
                        iv = encrypted.iv,
                        labelCiphertext = encryptedLabel?.ciphertext,
                        labelIv = encryptedLabel?.iv,
                        createdAtEpochMillis = savedBoid.createdAtEpochMillis,
                    ),
                )
                SaveBoidResult.Saved(savedBoid)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                SaveBoidResult.Failed
            }
        }
    }

    override suspend fun update(
        id: String,
        boid: String,
        label: String?,
    ): UpdateBoidResult {
        if (!validBoidPattern.matches(boid)) return UpdateBoidResult.InvalidFormat
        val normalizedLabel = normalizeLabel(label)
            ?: if (label.isNullOrBlank()) null else return UpdateBoidResult.InvalidLabel

        return mutationMutex.withLock {
            try {
                val entities = dao.getSavedBoids()
                val existing = entities.firstOrNull { entity -> entity.id == id }
                    ?: return@withLock UpdateBoidResult.NotFound
                val isDuplicate = entities.any { entity ->
                    entity.id != id && entity.decryptValue() == boid
                }
                if (isDuplicate) return@withLock UpdateBoidResult.Duplicate

                val encryptedBoid = cipher.encrypt(boid)
                val encryptedLabel = normalizedLabel?.let(cipher::encrypt)
                val updatedRows = dao.update(
                    id = id,
                    ciphertext = encryptedBoid.ciphertext,
                    iv = encryptedBoid.iv,
                    labelCiphertext = encryptedLabel?.ciphertext,
                    labelIv = encryptedLabel?.iv,
                )
                if (updatedRows == 0) {
                    UpdateBoidResult.NotFound
                } else {
                    UpdateBoidResult.Updated(
                        SavedBoid(
                            id = existing.id,
                            value = boid,
                            label = normalizedLabel,
                            createdAtEpochMillis = existing.createdAtEpochMillis,
                        ),
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                UpdateBoidResult.Failed
            }
        }
    }

    override suspend fun delete(id: String): DeleteBoidResult = mutationMutex.withLock {
        try {
            if (dao.deleteById(id) == 0) {
                DeleteBoidResult.NotFound
            } else {
                DeleteBoidResult.Deleted
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            DeleteBoidResult.Failed
        }
    }

    private fun SavedBoidEntity.toDomain(): SavedBoid = SavedBoid(
        id = id,
        value = decryptValue(),
        label = decryptLabel(),
        createdAtEpochMillis = createdAtEpochMillis,
    )

    private fun SavedBoidEntity.decryptValue(): String = cipher.decrypt(
        EncryptedBoid(
            ciphertext = ciphertext,
            iv = iv,
        ),
    )

    private fun SavedBoidEntity.decryptLabel(): String? {
        val ciphertext = labelCiphertext ?: return null
        val iv = labelIv ?: return null
        return cipher.decrypt(
            EncryptedBoid(
                ciphertext = ciphertext,
                iv = iv,
            ),
        )
    }

    private fun normalizeLabel(label: String?): String? {
        val normalized = label?.trim().orEmpty()
        return when {
            normalized.isEmpty() -> null
            normalized.length <= MAX_LABEL_LENGTH -> normalized
            else -> null
        }
    }
}
