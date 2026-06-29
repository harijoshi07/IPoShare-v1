package com.example.iposhare_v1.data.remote.meroshare

import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

internal const val MERO_SHARE_PAGE_SIZE = 200

internal sealed interface MeroShareRemoteResult<out T> {
    data class Success<T>(val value: T) : MeroShareRemoteResult<T>
    data object AuthenticationExpired : MeroShareRemoteResult<Nothing>
    data object NotFound : MeroShareRemoteResult<Nothing>
    data object NetworkFailure : MeroShareRemoteResult<Nothing>
    data object HttpFailure : MeroShareRemoteResult<Nothing>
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
                MeroShareRemoteResult.HttpFailure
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

internal suspend fun <Page : Any, Item> fetchAllMeroSharePages(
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
            MeroShareRemoteResult.HttpFailure -> return result
            MeroShareRemoteResult.InvalidResponse -> return result
        }
        val pageItems = items(page) ?: return MeroShareRemoteResult.InvalidResponse
        val pageTotal = totalItems(page)
            ?.takeIf { total -> total >= 0 }
            ?: return MeroShareRemoteResult.InvalidResponse

        if (expectedTotal == null) {
            expectedTotal = pageTotal
            firstPage = page
        } else if (pageTotal != expectedTotal) {
            return MeroShareRemoteResult.InvalidResponse
        }

        allItems += pageItems
        val total = pageTotal
        if (allItems.size > total) return MeroShareRemoteResult.InvalidResponse
        if (allItems.size == total) {
            return MeroShareRemoteResult.Success(
                merge(firstPage ?: return MeroShareRemoteResult.InvalidResponse, allItems),
            )
        }
        if (pageItems.isEmpty() || pageNumber == Int.MAX_VALUE) {
            return MeroShareRemoteResult.InvalidResponse
        }
        pageNumber += 1
    }
}
