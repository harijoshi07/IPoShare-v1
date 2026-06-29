package com.example.iposhare_v1.data.remote.meroshare

import java.math.BigDecimal
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal object MeroSharePortfolioDecoder {
    fun decode(element: JsonElement): MeroSharePortfolioResponseDto {
        val root = element as? JsonObject ?: throw PortfolioDecodeException()
        val rows = root["meroShareMyPortfolio"] as? JsonArray
            ?: throw PortfolioDecodeException()
        val totalItems = root.requiredNonNegativeInt("totalItems")
        return MeroSharePortfolioResponseDto(
            meroShareMyPortfolio = rows.map { row -> decodeRow(row) },
            totalItems = totalItems,
            totalValueAsOfLastTransactionPrice =
                root.money("totalValueAsOfLastTransactionPrice")?.content,
            totalValueAsOfPreviousClosingPrice =
                root.money("totalValueAsOfPreviousClosingPrice")?.content,
            totalValueOfLastTransPrice = root.money("totalValueOfLastTransPrice"),
            totalValueOfPrevClosingPrice = root.money("totalValueOfPrevClosingPrice"),
        )
    }

    private fun decodeRow(element: JsonElement): MeroSharePortfolioRowDto {
        val row = element as? JsonObject ?: throw PortfolioDecodeException()
        return MeroSharePortfolioRowDto(
            script = row.text("script"),
            scriptDesc = row.text("scriptDesc"),
            currentBalance = row.requiredNonNegativeLong("currentBalance"),
            lastTransactionPrice = row.money("lastTransactionPrice")?.content,
            previousClosingPrice = row.money("previousClosingPrice")?.content,
            valueAsOfLastTransactionPrice =
                row.money("valueAsOfLastTransactionPrice")?.content,
            valueAsOfPreviousClosingPrice =
                row.money("valueAsOfPreviousClosingPrice")?.content,
            valueOfLastTransPrice = row.money("valueOfLastTransPrice"),
            valueOfPrevClosingPrice = row.money("valueOfPrevClosingPrice"),
        )
    }
}

private fun JsonObject.text(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { value -> value.isString }?.content

private fun JsonObject.money(key: String): JsonPrimitive? {
    val element = this[key] ?: return null
    if (element === JsonNull) return null
    val primitive = element as? JsonPrimitive ?: throw PortfolioDecodeException()
    val decimal = primitive.numericValue() ?: throw PortfolioDecodeException()
    if (decimal.signum() < 0) throw PortfolioDecodeException()
    return primitive
}

private fun JsonObject.requiredNonNegativeInt(key: String): Int {
    val decimal = (this[key] as? JsonPrimitive)?.numericValue()
        ?: throw PortfolioDecodeException()
    if (decimal.signum() < 0) throw PortfolioDecodeException()
    return try {
        decimal.intValueExact()
    } catch (_: ArithmeticException) {
        throw PortfolioDecodeException()
    }
}

private fun JsonObject.requiredNonNegativeLong(key: String): Long {
    val decimal = (this[key] as? JsonPrimitive)?.numericValue()
        ?: throw PortfolioDecodeException()
    if (decimal.signum() < 0) throw PortfolioDecodeException()
    return try {
        decimal.longValueExact()
    } catch (_: ArithmeticException) {
        throw PortfolioDecodeException()
    }
}

private fun JsonPrimitive.numericValue(): BigDecimal? =
    content.trim().replace(",", "").toBigDecimalOrNull()

private class PortfolioDecodeException : Exception()
