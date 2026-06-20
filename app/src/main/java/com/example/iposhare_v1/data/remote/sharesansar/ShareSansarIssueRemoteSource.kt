package com.example.iposhare_v1.data.remote.sharesansar

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import org.jsoup.Jsoup

private const val EXISTING_ISSUES_URL = "https://www.sharesansar.com/existing-issues"
private const val ISSUE_TYPE_ALL = 1

private data class DataTableColumn(
    val data: String,
    val searchable: Boolean = false,
)

private val issueColumns = listOf(
    DataTableColumn("DT_Row_Index"),
    DataTableColumn("company.symbol", searchable = true),
    DataTableColumn("company.companyname", searchable = true),
    DataTableColumn("ratio_value"),
    DataTableColumn("total_units"),
    DataTableColumn("issue_price"),
    DataTableColumn("price_range"),
    DataTableColumn("cutoff_price"),
    DataTableColumn("opening_date", searchable = true),
    DataTableColumn("closing_date", searchable = true),
    DataTableColumn("final_date", searchable = true),
    DataTableColumn("listing_date", searchable = true),
    DataTableColumn("issue_manager"),
    DataTableColumn("status"),
    DataTableColumn("view"),
    DataTableColumn("right_eligibility_link"),
)

internal class ShareSansarIssueRemoteSource(
    private val httpClient: HttpClient,
) {
    suspend fun fetchPage(
        start: Int,
        pageSize: Int,
        draw: Int = 1,
    ): ShareSansarIssuePageResult {
        if (start < 0 || pageSize <= 0 || draw <= 0) {
            return ShareSansarIssuePageResult.Failure(ShareSansarRemoteError.InvalidPagination)
        }

        return try {
            val response = httpClient.get(EXISTING_ISSUES_URL) {
                header(
                    HttpHeaders.Accept,
                    "application/json, text/javascript, */*; q=0.01",
                )
                header("X-Requested-With", "XMLHttpRequest")
                parameter("draw", draw)
                addDataTableParameters()
                parameter("start", start)
                parameter("length", pageSize)
                parameter("search[value]", "")
                parameter("search[regex]", false)
                parameter("type", ISSUE_TYPE_ALL)
            }

            if (response.status.value !in 200..299) {
                return ShareSansarIssuePageResult.Failure(
                    ShareSansarRemoteError.Http(response.status.value),
                )
            }

            val page = response.body<ShareSansarIssueResponse>()
            if (page.draw != draw || page.recordsTotal < 0 || page.recordsFiltered < 0) {
                return ShareSansarIssuePageResult.Failure(
                    ShareSansarRemoteError.InvalidResponse,
                )
            }
            ShareSansarIssuePageResult.Success(page.withPlainCompanyText())
        } catch (error: CancellationException) {
            throw error
        } catch (error: HttpRequestTimeoutException) {
            ShareSansarIssuePageResult.Failure(ShareSansarRemoteError.Timeout)
        } catch (error: SerializationException) {
            ShareSansarIssuePageResult.Failure(ShareSansarRemoteError.InvalidResponse)
        } catch (error: IOException) {
            ShareSansarIssuePageResult.Failure(ShareSansarRemoteError.Network)
        } catch (error: Exception) {
            ShareSansarIssuePageResult.Failure(ShareSansarRemoteError.InvalidResponse)
        }
    }
}

private fun io.ktor.client.request.HttpRequestBuilder.addDataTableParameters() {
    issueColumns.forEachIndexed { index, column ->
        parameter("columns[$index][data]", column.data)
        parameter("columns[$index][name]", "")
        parameter("columns[$index][searchable]", column.searchable)
        parameter("columns[$index][orderable]", false)
        parameter("columns[$index][search][value]", "")
        parameter("columns[$index][search][regex]", false)
    }
}

private fun ShareSansarIssueResponse.withPlainCompanyText() = copy(
    data = data.map { issue ->
        issue.copy(
            company = issue.company.copy(
                companyName = issue.company.companyName.toPlainText(),
                symbol = issue.company.symbol.toPlainText(),
            ),
        )
    },
)

private fun String.toPlainText(): String = Jsoup.parseBodyFragment(this).text()

internal sealed interface ShareSansarIssuePageResult {
    data class Success(val page: ShareSansarIssueResponse) : ShareSansarIssuePageResult

    data class Failure(val error: ShareSansarRemoteError) : ShareSansarIssuePageResult
}

internal sealed interface ShareSansarRemoteError {
    data object InvalidPagination : ShareSansarRemoteError
    data object Timeout : ShareSansarRemoteError
    data object Network : ShareSansarRemoteError
    data class Http(val statusCode: Int) : ShareSansarRemoteError
    data object InvalidResponse : ShareSansarRemoteError
}
