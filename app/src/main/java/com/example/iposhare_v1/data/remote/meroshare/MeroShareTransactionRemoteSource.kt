package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val TRANSACTION_URL =
    "https://webbackend.cdsc.com.np/api/meroShareView/myTransaction/"

internal class MeroShareTransactionRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetch(
        session: MeroShareSession,
    ): MeroShareRemoteResult<MeroShareTransactionResponseDto> {
        val clientCode = session.profile.clientCode
            ?: return MeroShareRemoteResult.InvalidResponse
        val boid = session.profile.boid
            ?: return MeroShareRemoteResult.InvalidResponse
        return fetchAllMeroSharePages(
            fetchPage = { page ->
                executeMeroShareRequest {
                    httpClient.post(TRANSACTION_URL) {
                        contentType(ContentType.Application.Json)
                        session.authorize(this)
                        setBody(
                            MeroShareTransactionRequest(
                                boid = boid,
                                clientCode = clientCode,
                                page = page,
                                size = MERO_SHARE_PAGE_SIZE,
                            ),
                        )
                    }
                }
            },
            items = MeroShareTransactionResponseDto::transactionView,
            totalItems = MeroShareTransactionResponseDto::totalItems,
            merge = { firstPage, items ->
                firstPage.copy(
                    transactionView = items,
                    totalItems = items.size,
                )
            },
        )
    }
}
