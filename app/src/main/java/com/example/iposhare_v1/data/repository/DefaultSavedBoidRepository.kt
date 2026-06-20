package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.SavedBoidDao
import com.example.iposhare_v1.data.local.database.SavedBoidEntity
import com.example.iposhare_v1.data.security.BoidCipher
import com.example.iposhare_v1.data.security.EncryptedBoid
import com.example.iposhare_v1.domain.model.SavedBoid
import com.example.iposhare_v1.domain.repository.SaveBoidResult
import com.example.iposhare_v1.domain.repository.SavedBoidRepository
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

private val validBoidPattern = Regex("^[0-9]{16}$")

internal class DefaultSavedBoidRepository(
    private val dao: SavedBoidDao,
    private val cipher: BoidCipher,
    private val generateId: () -> String = { UUID.randomUUID().toString() },
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : SavedBoidRepository {
    private val saveMutex = Mutex()

    override fun observeSavedBoids(): Flow<List<SavedBoid>> =
        dao.observeSavedBoids().map { entities ->
            entities.map { entity -> entity.toDomain() }
        }

    override suspend fun save(boid: String): SaveBoidResult {
        if (!validBoidPattern.matches(boid)) return SaveBoidResult.InvalidFormat

        return saveMutex.withLock {
            try {
                val isDuplicate = dao.getSavedBoids().any { entity ->
                    entity.decryptValue() == boid
                }
                if (isDuplicate) return@withLock SaveBoidResult.Duplicate

                val savedBoid = SavedBoid(
                    id = generateId(),
                    value = boid,
                    createdAtEpochMillis = currentEpochMillis(),
                )
                val encrypted = cipher.encrypt(boid)
                dao.insert(
                    SavedBoidEntity(
                        id = savedBoid.id,
                        ciphertext = encrypted.ciphertext,
                        iv = encrypted.iv,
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

    private fun SavedBoidEntity.toDomain(): SavedBoid = SavedBoid(
        id = id,
        value = decryptValue(),
        createdAtEpochMillis = createdAtEpochMillis,
    )

    private fun SavedBoidEntity.decryptValue(): String = cipher.decrypt(
        EncryptedBoid(
            ciphertext = ciphertext,
            iv = iv,
        ),
    )
}
