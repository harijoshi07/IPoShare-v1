package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val CURRENT_APPLICATION_SEARCH_URL =
    "https://webbackend.cdsc.com.np/api/meroShare/applicantForm/active/search/"
private const val CURRENT_APPLICATION_DETAIL_URL =
    "https://webbackend.cdsc.com.np/api/meroShare/applicantForm/report/detail/"
private const val CURRENT_APPLICATION_ROLE = "VIEW_APPLICANT_FORM_COMPLETE"

internal class MeroShareCurrentApplicationRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetchSummaries(
        session: MeroShareSession,
    ): MeroShareRemoteResult<MeroShareApplicationSearchResponseDto> =
        fetchAllMeroSharePages(
            fetchPage = { page ->
                executeMeroShareRequest {
                    httpClient.post(CURRENT_APPLICATION_SEARCH_URL) {
                        contentType(ContentType.Application.Json)
                        session.authorize(this)
                        setBody(applicationSearchRequest(page, CURRENT_APPLICATION_ROLE))
                    }
                }
            },
            items = MeroShareApplicationSearchResponseDto::`object`,
            totalItems = MeroShareApplicationSearchResponseDto::totalCount,
            merge = { firstPage, items ->
                firstPage.copy(
                    `object` = items,
                    totalCount = items.size,
                )
            },
        )

    suspend fun fetchDetail(
        session: MeroShareSession,
        applicantFormId: Long,
    ): MeroShareRemoteResult<MeroShareApplicationDetailDto> {
        if (applicantFormId <= 0) return MeroShareRemoteResult.InvalidResponse
        val result = executeMeroShareRequest<MeroShareApplicationDetailDto> {
            httpClient.get(CURRENT_APPLICATION_DETAIL_URL + applicantFormId) {
                session.authorize(this)
            }
        }
        return result.requireApplicationId(applicantFormId)
    }
}
