package com.example.iposhare_v1.data.repository

import com.example.iposhare_v1.data.local.database.PortfolioApplicationDetailEntity
import com.example.iposhare_v1.data.local.database.PortfolioApplicationEntity
import com.example.iposhare_v1.data.local.database.PortfolioHoldingEntity
import com.example.iposhare_v1.data.local.database.PortfolioTransactionEntity
import com.example.iposhare_v1.data.local.database.PortfolioValuationSnapshotEntity
import com.example.iposhare_v1.data.remote.meroshare.MeroShareApplicationDetailDto
import com.example.iposhare_v1.data.remote.meroshare.MeroShareApplicationSearchResponseDto
import com.example.iposhare_v1.data.remote.meroshare.MeroSharePortfolioResponseDto
import com.example.iposhare_v1.data.remote.meroshare.MeroShareShareResponseDto
import com.example.iposhare_v1.data.remote.meroshare.MeroShareTransactionResponseDto
import com.example.iposhare_v1.domain.model.PortfolioApplicationOutcome
import com.example.iposhare_v1.domain.model.PortfolioApplicationSource
import java.math.RoundingMode
import java.security.MessageDigest
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonPrimitive

private val NepalTimeZone = TimeZone.of("Asia/Kathmandu")

internal data class MappedHoldings(
    val holdings: List<PortfolioHoldingEntity>,
    val valuationSnapshot: PortfolioValuationSnapshotEntity?,
)

internal object PortfolioRemoteMapper {
    fun holdings(
        accountId: String,
        portfolio: MeroSharePortfolioResponseDto,
        shares: MeroShareShareResponseDto,
        capturedAtEpochMillis: Long,
    ): MappedHoldings? {
        val portfolioRows = portfolio.meroShareMyPortfolio ?: return null
        val shareRows = shares.meroShareDematShare ?: return null
        val portfolioByScript = portfolioRows.associateUniqueByNormalizedScript { it.script }
            ?: return null
        val sharesByScript = shareRows.associateUniqueByNormalizedScript { it.script }
            ?: return null
        val scripts = (portfolioByScript.keys + sharesByScript.keys).sorted()
        val entities = scripts.map { normalizedScript ->
            val valuation = portfolioByScript[normalizedScript]
            val balance = sharesByScript[normalizedScript]
            val symbol = valuation?.script.normalizedText()
                ?: balance?.script.normalizedText()
                ?: return null
            val companyName = valuation?.scriptDesc.normalizedText()
                ?: balance?.scriptDesc.normalizedText()
                ?: return null
            val currentUnits = balance?.currentBalance ?: valuation?.currentBalance ?: return null
            if (currentUnits < 0) return null
            PortfolioHoldingEntity(
                accountId = accountId,
                normalizedScript = normalizedScript,
                symbol = symbol,
                companyName = companyName,
                isin = balance?.isin.normalizedOptional(),
                currentUnits = currentUnits,
                freeUnits = balance?.freeBalance.nonNegativeOrNull(),
                frozenUnits = balance?.freezeBalance.nonNegativeOrNull(),
                pledgedUnits = balance?.pledgeBalance.nonNegativeOrNull(),
                dematPendingUnits = balance?.dematPending.nonNegativeOrNull(),
                lockedUnits = balance?.lockingBalance.nonNegativeOrNull(),
                previousClosingPriceMinor = valuation?.previousClosingPrice.toMinorUnitsOrNull(),
                lastTransactionPriceMinor = valuation?.lastTransactionPrice.toMinorUnitsOrNull(),
                previousCloseValueMinor = money(
                    valuation?.valueOfPrevClosingPrice,
                    valuation?.valueAsOfPreviousClosingPrice,
                ),
                lastTransactionValueMinor = money(
                    valuation?.valueOfLastTransPrice,
                    valuation?.valueAsOfLastTransactionPrice,
                ),
                remarks = balance?.remarks.normalizedOptional(),
                capturedAtEpochMillis = capturedAtEpochMillis,
            )
        }
        val previousTotal = money(
            portfolio.totalValueOfPrevClosingPrice,
            portfolio.totalValueAsOfPreviousClosingPrice,
        ) ?: entities.sumOfNullable { it.previousCloseValueMinor }
        val lastTotal = money(
            portfolio.totalValueOfLastTransPrice,
            portfolio.totalValueAsOfLastTransactionPrice,
        ) ?: entities.sumOfNullable { it.lastTransactionValueMinor }
        val recordedAt = Instant.fromEpochMilliseconds(capturedAtEpochMillis)
        return MappedHoldings(
            holdings = entities,
            valuationSnapshot = if (previousTotal != null && lastTotal != null) {
                PortfolioValuationSnapshotEntity(
                    accountId = accountId,
                    nepalDate = recordedAt.toLocalDateTime(NepalTimeZone).date.toString(),
                    recordedAtEpochMillis = capturedAtEpochMillis,
                    previousCloseValueMinor = previousTotal,
                    lastTransactionValueMinor = lastTotal,
                )
            } else {
                null
            },
        )
    }

    fun transactions(
        accountId: String,
        response: MeroShareTransactionResponseDto,
    ): List<PortfolioTransactionEntity>? {
        val occurrences = mutableMapOf<String, Int>()
        return response.transactionView?.map { row ->
            val symbol = row.script.normalizedText() ?: return null
            val companyName = row.scriptDesc.normalizedText() ?: return null
            val occurredAt = row.transactionDate.toInstantOrNull() ?: return null
            val code = row.transCode.normalizedText() ?: return null
            val description = row.historyDesc.normalizedText() ?: return null
            val transactionUnits = row.tranactionQty ?: return null
            val creditUnits = row.creditQty.toOptionalWholeUnitsOrNull() ?: return null
            val debitUnits = row.debitQty.toOptionalWholeUnitsOrNull() ?: return null
            val balance = row.balAfterTrans ?: return null
            if (transactionUnits < 0 || creditUnits < 0 || debitUnits < 0 || balance < 0) {
                return null
            }
            val identity = listOf(
                symbol,
                occurredAt.toEpochMilliseconds(),
                code,
                transactionUnits,
                creditUnits,
                debitUnits,
                balance,
                description,
            ).joinToString("\u001F")
            val occurrence = occurrences.getOrDefault(identity, 0)
            occurrences[identity] = occurrence + 1
            PortfolioTransactionEntity(
                accountId = accountId,
                transactionKey = sha256("$identity\u001F$occurrence"),
                symbol = symbol,
                companyName = companyName,
                occurredAtEpochMillis = occurredAt.toEpochMilliseconds(),
                code = code,
                description = description,
                transactionUnits = transactionUnits,
                creditUnits = creditUnits,
                debitUnits = debitUnits,
                balanceAfterUnits = balance,
            )
        }
    }

    fun applications(
        accountId: String,
        source: PortfolioApplicationSource,
        response: MeroShareApplicationSearchResponseDto,
    ): List<PortfolioApplicationEntity>? = response.`object`?.map { row ->
        val remoteId = row.applicantFormId?.takeIf { it > 0 } ?: return null
        val companyName = row.companyName.normalizedText() ?: return null
        val symbol = row.scrip.normalizedText() ?: return null
        val status = row.statusName.normalizedText() ?: return null
        PortfolioApplicationEntity(
            accountId = accountId,
            source = source.name,
            remoteId = remoteId,
            companyShareId = row.companyShareId?.takeIf { it > 0 },
            companyName = companyName,
            symbol = symbol,
            shareGroupName = row.shareGroupName.normalizedOptional(),
            shareTypeName = row.shareTypeName.normalizedOptional(),
            subGroupName = row.subGroup.normalizedOptional(),
            statusName = status,
            outcome = status.toApplicationOutcome().name,
        )
    }?.takeIf { rows -> rows.distinctBy { it.remoteId }.size == rows.size }

    fun applicationDetail(
        accountId: String,
        source: PortfolioApplicationSource,
        remoteId: Long,
        summaryStatusAtFetch: String,
        response: MeroShareApplicationDetailDto,
        cachedAtEpochMillis: Long,
    ): PortfolioApplicationDetailEntity? {
        if (response.applicantFormId != remoteId) return null
        val appliedAt = response.appliedDate.toInstantOrNull() ?: return null
        val appliedUnits = response.appliedKitta?.takeIf { it >= 0 } ?: return null
        val amount = response.amount.toMinorUnitsOrNull() ?: return null
        val status = response.statusName.normalizedText() ?: return null
        val outcome = applicationOutcome(status, response.action, response.receivedKitta)
        return PortfolioApplicationDetailEntity(
            accountId = accountId,
            source = source.name,
            remoteId = remoteId,
            appliedAtEpochMillis = appliedAt.toEpochMilliseconds(),
            issueClosedAtEpochMillis = response.maxIssueCloseDate.toInstantOrNull()
                ?.toEpochMilliseconds(),
            appliedUnits = appliedUnits,
            receivedUnits = response.receivedKitta?.takeIf { it >= 0 },
            amountMinor = amount,
            accountTypeName = response.accountTypeName.normalizedOptional(),
            registeredBranchName = response.registeredBranchName.normalizedOptional(),
            action = response.action.normalizedOptional(),
            stageName = response.stageName.normalizedOptional(),
            statusName = status,
            statusDescription = response.statusDescription.normalizedOptional(),
            remarks = (response.meroshareRemark ?: response.remarks).normalizedOptional(),
            reason = (response.reasonOrRemark ?: response.reason).normalizedOptional(),
            outcome = outcome.name,
            cachedAtEpochMillis = cachedAtEpochMillis,
            summaryStatusAtFetch = summaryStatusAtFetch,
        )
    }
}

private fun <T> List<T>.associateUniqueByNormalizedScript(
    script: (T) -> String?,
): Map<String, T>? {
    val result = linkedMapOf<String, T>()
    for (row in this) {
        val key = script(row)?.trim()?.uppercase()?.takeIf(String::isNotEmpty) ?: return null
        if (result.put(key, row) != null) return null
    }
    return result
}

private fun money(numeric: JsonPrimitive?, display: String?): Long? =
    numeric.toMinorUnitsOrNull() ?: display.toMinorUnitsOrNull()

private fun JsonPrimitive?.toMinorUnitsOrNull(): Long? =
    this?.content?.toMinorUnitsOrNull()

private fun String?.toMinorUnitsOrNull(): Long? {
    val normalized = this?.trim()?.replace(",", "") ?: return null
    val decimal = normalized.toBigDecimalOrNull() ?: return null
    if (decimal.signum() < 0) return null
    return try {
        decimal.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
    } catch (_: ArithmeticException) {
        null
    }
}

private fun String?.toWholeUnitsOrNull(): Long? {
    val decimal = this?.trim()?.replace(",", "")?.toBigDecimalOrNull() ?: return null
    if (decimal.signum() < 0) return null
    return try {
        decimal.setScale(0, RoundingMode.UNNECESSARY).longValueExact()
    } catch (_: ArithmeticException) {
        null
    }
}

private fun String?.toOptionalWholeUnitsOrNull(): Long? {
    val normalized = this?.trim()
    if (normalized.isNullOrEmpty() || normalized == "-") return 0L
    return normalized.toWholeUnitsOrNull()
}

private fun String?.toInstantOrNull(): Instant? {
    val value = normalizedText() ?: return null
    val normalizedOffset = value.replace(
        Regex("([+-]\\d{2})(\\d{2})$"),
        "\$1:\$2",
    )
    return runCatching<Instant> { Instant.parse(normalizedOffset) }.getOrNull()
        ?: runCatching<Instant> {
            LocalDateTime.parse(value.replace(' ', 'T')).toInstant(NepalTimeZone)
        }
            .getOrNull()
        ?: runCatching<Instant> {
            LocalDate.parse(value).atStartOfDayIn(NepalTimeZone)
        }.getOrNull()
}

private fun applicationOutcome(
    status: String,
    action: String?,
    receivedUnits: Long?,
): PortfolioApplicationOutcome {
    if (receivedUnits != null && receivedUnits > 0) return PortfolioApplicationOutcome.Allotted
    return sequenceOf(status, action).filterNotNull().joinToString(" ")
        .toApplicationOutcome()
}

private fun String.toApplicationOutcome(): PortfolioApplicationOutcome {
    val normalized = lowercase()
    return when {
        listOf("reject", "cancel").any(normalized::contains) ->
            PortfolioApplicationOutcome.Rejected
        listOf("active", "process", "pending", "submitted", "verified")
            .any(normalized::contains) -> PortfolioApplicationOutcome.Pending
        else -> PortfolioApplicationOutcome.Unknown
    }
}

private fun String?.normalizedText(): String? =
    this?.trim()?.replace(Regex("\\s+"), " ")?.takeIf(String::isNotEmpty)

private fun String?.normalizedOptional(): String? = normalizedText()

private fun Long?.nonNegativeOrNull(): Long? = this?.takeIf { it >= 0 }

private fun <T> List<T>.sumOfNullable(value: (T) -> Long?): Long? {
    var total = 0L
    for (item in this) {
        val amount = value(item) ?: return null
        total = try {
            Math.addExact(total, amount)
        } catch (_: ArithmeticException) {
            return null
        }
    }
    return total
}

private fun sha256(value: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { byte -> "%02x".format(byte) }
