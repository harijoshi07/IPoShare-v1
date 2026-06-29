package com.example.iposhare_v1.data.remote.meroshare

import co.touchlab.kermit.Logger
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

internal const val MERO_SHARE_PAGE_SIZE = 200
private const val MERO_SHARE_REMOTE_LOG_TAG = "MeroShareRemote"
private val meroShareDiagnosticJson = Json { ignoreUnknownKeys = true }

internal sealed interface MeroShareRemoteResult<out T> {
    data class Success<T>(val value: T) : MeroShareRemoteResult<T>
    data object AuthenticationExpired : MeroShareRemoteResult<Nothing>
    data object NotFound : MeroShareRemoteResult<Nothing>
    data object NetworkFailure : MeroShareRemoteResult<Nothing>
    data class HttpFailure(
        val statusCode: Int,
        val retryAfterMillis: Long?,
    ) : MeroShareRemoteResult<Nothing>
    data object InvalidResponse : MeroShareRemoteResult<Nothing>
}

internal suspend inline fun <reified T> executeMeroShareRequest(
    crossinline request: suspend () -> HttpResponse,
): MeroShareRemoteResult<T> {
    return try {
        val response = request()
        when {
            response.status.value in setOf(401, 403) ->
                MeroShareRemoteResult.AuthenticationExpired
            response.status.value == 404 ->
                MeroShareRemoteResult.NotFound
            response.status.value !in 200..299 ->
                response.toHttpFailure()
            else -> MeroShareRemoteResult.Success(response.body())
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        MeroShareRemoteResult.NetworkFailure
    } catch (error: IOException) {
        MeroShareRemoteResult.NetworkFailure
    } catch (error: SerializationException) {
        MeroShareRemoteResult.InvalidResponse
    } catch (error: Exception) {
        MeroShareRemoteResult.InvalidResponse
    }
}

internal suspend fun <T> executeMeroShareJsonRequest(
    operation: String,
    page: Int,
    request: suspend () -> HttpResponse,
    decode: (JsonElement) -> T,
): MeroShareRemoteResult<T> {
    return try {
        val response = request()
        val body = response.bodyAsText()
        Logger.i(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$page status=${response.status.value} " +
                "contentType=${response.headers[HttpHeaders.ContentType] ?: "missing"} " +
                "bodyBytes=${body.toByteArray().size}"
        }
        when {
            response.status.value in setOf(401, 403) ->
                MeroShareRemoteResult.AuthenticationExpired
            response.status.value == 404 ->
                MeroShareRemoteResult.NotFound
            response.status.value !in 200..299 ->
                response.toHttpFailure()
            else -> decodeMeroShareJson(operation, page, body, decode)
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpRequestTimeoutException) {
        MeroShareRemoteResult.NetworkFailure
    } catch (error: IOException) {
        MeroShareRemoteResult.NetworkFailure
    } catch (error: Exception) {
        Logger.w(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$page stage=response exception=${error.javaClass.simpleName}"
        }
        MeroShareRemoteResult.InvalidResponse
    }
}

private fun <T> decodeMeroShareJson(
    operation: String,
    page: Int,
    body: String,
    decode: (JsonElement) -> T,
): MeroShareRemoteResult<T> {
    val root = try {
        meroShareDiagnosticJson.parseToJsonElement(body)
    } catch (error: Exception) {
        Logger.w(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$page stage=json_parse " +
                "exception=${error.javaClass.simpleName}"
        }
        return MeroShareRemoteResult.InvalidResponse
    }
    Logger.i(tag = MERO_SHARE_REMOTE_LOG_TAG) {
        "operation=$operation page=$page stage=json_parse " +
            "root=${root.jsonStructureDescription()}"
    }
    return try {
        MeroShareRemoteResult.Success(decode(root))
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Logger.w(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$page stage=portfolio_decode " +
                "exception=${error.javaClass.simpleName}"
        }
        MeroShareRemoteResult.InvalidResponse
    }
}

internal suspend fun <Page : Any, Item> fetchAllMeroSharePages(
    operation: String = "paging",
    fetchPage: suspend (page: Int) -> MeroShareRemoteResult<Page>,
    items: (Page) -> List<Item>?,
    totalItems: (Page) -> Int?,
    merge: (firstPage: Page, items: List<Item>) -> Page,
): MeroShareRemoteResult<Page> {
    var pageNumber = 1
    var expectedTotal: Int? = null
    var firstPage: Page? = null
    val allItems = mutableListOf<Item>()

    while (true) {
        val page = when (val result = fetchPage(pageNumber)) {
            is MeroShareRemoteResult.Success -> result.value
            MeroShareRemoteResult.AuthenticationExpired -> return result
            MeroShareRemoteResult.NotFound -> return result
            MeroShareRemoteResult.NetworkFailure -> return result
            is MeroShareRemoteResult.HttpFailure -> return result
            MeroShareRemoteResult.InvalidResponse -> return result
        }
        val pageItems = items(page) ?: return invalidPagination(
            operation,
            pageNumber,
            "missing_items",
        )
        val pageTotal = totalItems(page)
            ?.takeIf { total -> total >= 0 }
            ?: return invalidPagination(operation, pageNumber, "invalid_total")
        Logger.i(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$pageNumber decodedRows=${pageItems.size} " +
                "totalItems=$pageTotal"
        }

        if (expectedTotal == null) {
            expectedTotal = pageTotal
            firstPage = page
        } else if (pageTotal != expectedTotal) {
            return invalidPagination(operation, pageNumber, "total_changed")
        }

        allItems += pageItems
        val total = pageTotal
        if (allItems.size > total) {
            return invalidPagination(operation, pageNumber, "row_count_exceeds_total")
        }
        if (allItems.size == total) {
            Logger.i(tag = MERO_SHARE_REMOTE_LOG_TAG) {
                "operation=$operation page=$pageNumber pagination=complete " +
                    "rows=${allItems.size} totalItems=$total"
            }
            return MeroShareRemoteResult.Success(
                merge(
                    firstPage
                        ?: return invalidPagination(operation, pageNumber, "missing_first_page"),
                    allItems,
                ),
            )
        }
        if (pageItems.isEmpty() || pageNumber == Int.MAX_VALUE) {
            return invalidPagination(operation, pageNumber, "incomplete_page")
        }
        Logger.i(tag = MERO_SHARE_REMOTE_LOG_TAG) {
            "operation=$operation page=$pageNumber pagination=continue " +
                "rows=${allItems.size} totalItems=$total"
        }
        pageNumber += 1
    }
}

@PublishedApi
internal fun HttpResponse.toHttpFailure(): MeroShareRemoteResult.HttpFailure =
    MeroShareRemoteResult.HttpFailure(
        statusCode = status.value,
        retryAfterMillis = headers[HttpHeaders.RetryAfter].toRetryAfterMillis(),
    )

private fun String?.toRetryAfterMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
    val value = this?.trim()?.takeIf(String::isNotEmpty) ?: return null
    value.toLongOrNull()?.let { seconds ->
        return seconds.coerceAtLeast(0).coerceAtMost(Long.MAX_VALUE / 1_000) * 1_000
    }
    val formatter = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("GMT")
    }
    return runCatching { formatter.parse(value)?.time }
        .getOrNull()
        ?.minus(nowMillis)
        ?.coerceAtLeast(0)
}

private fun <Page : Any> invalidPagination(
    operation: String,
    page: Int,
    reason: String,
): MeroShareRemoteResult<Page> {
    Logger.w(tag = MERO_SHARE_REMOTE_LOG_TAG) {
        "operation=$operation page=$page pagination=invalid reason=$reason"
    }
    return MeroShareRemoteResult.InvalidResponse
}

private fun JsonElement.jsonStructureDescription(): String = when (this) {
    is JsonObject -> entries
        .sortedBy { (key, _) -> key }
        .joinToString(prefix = "object{", postfix = "}") { (key, value) ->
            "$key:${value.jsonTypeName()}"
        }
    else -> jsonTypeName()
}

private fun JsonElement.jsonTypeName(): String = when (this) {
    is JsonObject -> "object"
    is JsonArray -> "array"
    JsonNull -> "null"
    is JsonPrimitive -> when {
        isString -> "string"
        booleanOrNull != null -> "boolean"
        else -> "number"
    }
}
