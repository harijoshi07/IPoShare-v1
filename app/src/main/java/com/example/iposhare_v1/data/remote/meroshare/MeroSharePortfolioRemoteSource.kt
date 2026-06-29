package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val PORTFOLIO_URL =
    "https://webbackend.cdsc.com.np/api/meroShareView/myPortfolio/"
private const val SCRIPT_SORT = "script"

internal class MeroSharePortfolioRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetch(
        session: MeroShareSession,
    ): MeroShareRemoteResult<MeroSharePortfolioResponseDto> {
        val clientCode = session.profile.clientCode
            ?: return MeroShareRemoteResult.InvalidResponse
        return fetchAllMeroSharePages(
            fetchPage = { page ->
                executeMeroShareRequest {
                    httpClient.post(PORTFOLIO_URL) {
                        contentType(ContentType.Application.Json)
                        session.authorize(this)
                        setBody(
                            MeroSharePortfolioRequest(
                                sortBy = SCRIPT_SORT,
                                demat = emptyList(),
                                clientCode = clientCode,
                                page = page,
                                size = MERO_SHARE_PAGE_SIZE,
                                sortAsc = true,
                            ),
                        )
                    }
                }
            },
            items = MeroSharePortfolioResponseDto::meroShareMyPortfolio,
            totalItems = MeroSharePortfolioResponseDto::totalItems,
            merge = { firstPage, items ->
                firstPage.copy(
                    meroShareMyPortfolio = items,
                    totalItems = items.size,
                )
            },
        )
    }
}
