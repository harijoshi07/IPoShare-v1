package com.example.iposhare_v1.data.mapper

import com.example.iposhare_v1.data.remote.sharesansar.ShareSansarIssueDto
import com.example.iposhare_v1.domain.model.IssueStatus
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultAvailability
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

private const val SHARE_SANSAR_STATUS_COMING_SOON = -2
private const val SHARE_SANSAR_STATUS_OPEN = 0
private const val SHARE_SANSAR_STATUS_CLOSED = 1
private val nepalTimeZone = TimeZone.of("Asia/Kathmandu")

internal class ShareSansarIssueMapper(
    private val today: () -> LocalDate = { Clock.System.todayIn(nepalTimeZone) },
) {
    fun map(dto: ShareSansarIssueDto): ShareSansarIssueMappingResult {
        val companyName = dto.company.companyName.normalizedText()
        val symbol = dto.company.symbol.normalizedText().uppercase()
        if (
            dto.companyId <= 0L ||
            dto.company.id <= 0L ||
            dto.companyId != dto.company.id ||
            companyName.isEmpty() ||
            symbol.isEmpty()
        ) {
            return ShareSansarIssueMappingResult.Failure(
                ShareSansarIssueMappingError.InvalidIdentifier,
            )
        }

        val status = dto.status.toIssueStatus()
        val finalDate = dto.finalDate.toDateValue()
        val issue = PublicIssue(
            providerId = dto.toProviderIssueId(),
            companyName = companyName,
            symbol = symbol,
            status = status,
            type = dto.displayableShareType.toIssueType(),
            resultAvailability = status.toResultAvailability(finalDate, today()),
            openingDate = dto.openingDate.toDateValue().date,
            closingDate = dto.closingDate.toDateValue().date,
            finalDate = finalDate.date,
            issueManager = dto.issueManager.normalizedText().ifEmpty { null },
            pricePerUnit = dto.issuePrice.toDecimalOrNull(),
            units = dto.totalUnits.toWholeNumberOrNull(),
            announcementUrl = dto.announcementLink.normalizedNullableText(),
        )
        return ShareSansarIssueMappingResult.Success(issue)
    }
}

private fun ShareSansarIssueDto.toProviderIssueId(): String = listOf(
    companyId.toString(),
    openingDate.normalizedNullableText().orEmpty(),
    closingDate.normalizedNullableText().orEmpty(),
    displayableShareType.normalizedText(),
).joinToString("|")

private fun Int.toIssueStatus(): IssueStatus = when (this) {
    SHARE_SANSAR_STATUS_COMING_SOON -> IssueStatus.ComingSoon
    SHARE_SANSAR_STATUS_OPEN -> IssueStatus.Open
    SHARE_SANSAR_STATUS_CLOSED -> IssueStatus.Closed
    else -> IssueStatus.Unknown
}

private fun String.toIssueType(): IssueType = when (
    normalizedText().lowercase().replace("-", " ").replace(Regex("\\s+"), " ")
) {
    "ipo" -> IssueType.Ipo
    "fpo" -> IssueType.Fpo
    "right share", "right shares" -> IssueType.RightShare
    "mutual fund" -> IssueType.MutualFund
    "debenture" -> IssueType.Debenture
    else -> IssueType.Unknown
}

private fun IssueStatus.toResultAvailability(
    finalDate: DateValue,
    today: LocalDate,
): ResultAvailability = when (this) {
    IssueStatus.ComingSoon,
    IssueStatus.Open -> ResultAvailability.NotApplicable
    IssueStatus.Unknown -> ResultAvailability.Unknown
    IssueStatus.Closed -> when {
        finalDate.isMalformed -> ResultAvailability.Unknown
        finalDate.date == null -> ResultAvailability.Pending
        finalDate.date <= today -> ResultAvailability.Published
        else -> ResultAvailability.ExpectedSoon
    }
}

private data class DateValue(
    val date: LocalDate?,
    val isMalformed: Boolean,
)

private fun String?.toDateValue(): DateValue {
    val value = normalizedNullableText() ?: return DateValue(null, isMalformed = false)
    val date = runCatching { LocalDate.parse(value) }.getOrNull()
    return DateValue(date, isMalformed = date == null)
}

private fun String.toDecimalOrNull(): Double? = normalizedText()
    .replace(",", "")
    .toDoubleOrNull()
    ?.takeIf { it.isFinite() && it >= 0.0 }

private fun String.toWholeNumberOrNull(): Long? = normalizedText()
    .replace(",", "")
    .replace(" ", "")
    .toBigDecimalOrNull()
    ?.let { value -> runCatching { value.longValueExact() }.getOrNull() }
    ?.takeIf { it >= 0L }

private fun String.normalizedText(): String = trim().replace(Regex("\\s+"), " ")

private fun String?.normalizedNullableText(): String? =
    this?.normalizedText()?.ifEmpty { null }

internal sealed interface ShareSansarIssueMappingResult {
    data class Success(val issue: PublicIssue) : ShareSansarIssueMappingResult

    data class Failure(
        val error: ShareSansarIssueMappingError,
    ) : ShareSansarIssueMappingResult
}

internal sealed interface ShareSansarIssueMappingError {
    data object InvalidIdentifier : ShareSansarIssueMappingError
}
