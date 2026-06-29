package com.example.iposhare_v1.data.remote.meroshare

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

@Serializable
internal class MeroSharePortfolioRequest(
    val sortBy: String,
    val demat: List<String>,
    val clientCode: String,
    val page: Int,
    val size: Int,
    val sortAsc: Boolean,
)

@Serializable
internal data class MeroSharePortfolioResponseDto(
    val meroShareMyPortfolio: List<MeroSharePortfolioRowDto>? = null,
    val totalItems: Int? = null,
    val totalValueAsOfLastTransactionPrice: String? = null,
    val totalValueAsOfPreviousClosingPrice: String? = null,
    val totalValueOfLastTransPrice: JsonPrimitive? = null,
    val totalValueOfPrevClosingPrice: JsonPrimitive? = null,
)

@Serializable
internal data class MeroSharePortfolioRowDto(
    val script: String? = null,
    val scriptDesc: String? = null,
    val currentBalance: Long? = null,
    val lastTransactionPrice: String? = null,
    val previousClosingPrice: String? = null,
    val valueAsOfLastTransactionPrice: String? = null,
    val valueAsOfPreviousClosingPrice: String? = null,
    val valueOfLastTransPrice: JsonPrimitive? = null,
    val valueOfPrevClosingPrice: JsonPrimitive? = null,
)

@Serializable
internal class MeroShareShareRequest(
    val sortBy: String,
    val demat: List<String>,
    val clientCode: String,
    val page: Int,
    val size: Int,
    val sortAsc: Boolean,
)

@Serializable
internal data class MeroShareShareResponseDto(
    val meroShareDematShare: List<MeroShareShareRowDto>? = null,
    val totalItems: Int? = null,
)

@Serializable
internal data class MeroShareShareRowDto(
    val script: String? = null,
    val scriptDesc: String? = null,
    val isin: String? = null,
    val currentBalance: Long? = null,
    val freeBalance: Long? = null,
    val freezeBalance: Long? = null,
    val pledgeBalance: Long? = null,
    val dematPending: Long? = null,
    val lockingBalance: Long? = null,
    val remarks: String? = null,
)

@Serializable
internal class MeroShareTransactionRequest(
    val boid: String,
    val clientCode: String,
    val page: Int,
    val size: Int,
)

@Serializable
internal data class MeroShareTransactionResponseDto(
    val transactionView: List<MeroShareTransactionRowDto>? = null,
    val totalItems: Int? = null,
)

@Serializable
internal data class MeroShareTransactionRowDto(
    val script: String? = null,
    val scriptDesc: String? = null,
    val transactionDate: String? = null,
    val transCode: String? = null,
    val historyDesc: String? = null,
    val tranactionQty: Long? = null,
    val creditQty: String? = null,
    val debitQty: String? = null,
    val balAfterTrans: Long? = null,
)
