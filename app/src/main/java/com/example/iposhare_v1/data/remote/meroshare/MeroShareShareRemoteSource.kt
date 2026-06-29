package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val SHARE_URL = "https://webbackend.cdsc.com.np/api/meroShareView/myShare/"
private const val SHARE_SCRIPT_SORT = "script"

internal class MeroShareShareRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetch(
        session: MeroShareSession,
    ): MeroShareRemoteResult<MeroShareShareResponseDto> {
        val clientCode = session.profile.clientCode
            ?: return MeroShareRemoteResult.InvalidResponse
        val demat = session.profile.demat
            ?: return MeroShareRemoteResult.InvalidResponse
        return fetchAllMeroSharePages(
            fetchPage = { page ->
                executeMeroShareRequest {
                    httpClient.post(SHARE_URL) {
                        contentType(ContentType.Application.Json)
                        session.authorize(this)
                        setBody(
                            MeroShareShareRequest(
                                sortBy = SHARE_SCRIPT_SORT,
                                demat = listOf(demat),
                                clientCode = clientCode,
                                page = page,
                                size = MERO_SHARE_PAGE_SIZE,
                                sortAsc = true,
                            ),
                        )
                    }
                }
            },
            items = MeroShareShareResponseDto::meroShareDematShare,
            totalItems = MeroShareShareResponseDto::totalItems,
            merge = { firstPage, items ->
                firstPage.copy(
                    meroShareDematShare = items,
                    totalItems = items.size,
                )
            },
        )
    }
}
