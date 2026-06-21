package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.DepositoryParticipantDao
import com.example.iposhare_v1.data.local.database.DepositoryParticipantEntity
import com.example.iposhare_v1.data.remote.meroshare.MeroShareCapitalRemoteSource
import com.example.iposhare_v1.data.remote.meroshare.MeroShareCapitalResult
import com.example.iposhare_v1.domain.model.DepositoryParticipant
import com.example.iposhare_v1.domain.repository.DepositoryParticipantRepository
import com.example.iposhare_v1.domain.repository.ParticipantRefreshResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

internal class DefaultDepositoryParticipantRepository(
    private val dao: DepositoryParticipantDao,
    private val remoteSource: MeroShareCapitalRemoteSource,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : DepositoryParticipantRepository {
    private val refreshMutex = Mutex()

    override fun observeParticipants(): Flow<List<DepositoryParticipant>> =
        dao.observeParticipants().map { entities ->
            entities.map { entity ->
                DepositoryParticipant(entity.id, entity.code, entity.name)
            }
        }

    override suspend fun refreshIfStale(maxAgeMillis: Long): ParticipantRefreshResult =
        refreshMutex.withLock {
            try {
                val now = currentEpochMillis()
                val metadata = dao.metadata()
                if (
                    dao.count() > 0 &&
                    metadata != null &&
                    now - metadata.refreshedAtEpochMillis in 0 until maxAgeMillis
                ) {
                    return@withLock ParticipantRefreshResult.Fresh
                }
                refresh(now)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ParticipantRefreshResult.Failed
            }
        }

    override suspend fun forceRefresh(): ParticipantRefreshResult = refreshMutex.withLock {
        try {
            refresh(currentEpochMillis())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ParticipantRefreshResult.Failed
        }
    }

    private suspend fun refresh(now: Long): ParticipantRefreshResult =
        when (val result = remoteSource.fetch()) {
            is MeroShareCapitalResult.Success -> {
                dao.replaceAll(
                    participants = result.participants.map { dto ->
                        DepositoryParticipantEntity(
                            id = dto.id,
                            code = dto.code.trim(),
                            name = dto.name.trim().replace(Regex("\\s+"), " "),
                        )
                    },
                    refreshedAtEpochMillis = now,
                )
                ParticipantRefreshResult.Refreshed
            }
            MeroShareCapitalResult.Failed -> ParticipantRefreshResult.Failed
        }
}
