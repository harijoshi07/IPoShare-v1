package com.example.iposhare_v1.data.mapper

import com.example.iposhare_v1.data.local.database.PublicIssueEntity
import com.example.iposhare_v1.domain.model.IssueStatus
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultAvailability
import kotlinx.datetime.LocalDate

internal fun PublicIssue.toEntity(): PublicIssueEntity = PublicIssueEntity(
    providerId = providerId,
    companyName = companyName,
    symbol = symbol,
    status = status.name,
    type = type.name,
    resultAvailability = resultAvailability.name,
    openingDate = openingDate?.toString(),
    closingDate = closingDate?.toString(),
    finalDate = finalDate?.toString(),
    issueManager = issueManager,
    pricePerUnit = pricePerUnit,
    units = units,
    announcementUrl = announcementUrl,
)

internal fun PublicIssueEntity.toDomainOrNull(): PublicIssue? {
    if (providerId.isBlank() || companyName.isBlank() || symbol.isBlank()) return null

    return PublicIssue(
        providerId = providerId,
        companyName = companyName,
        symbol = symbol,
        status = enumValueOrDefault(status, IssueStatus.Unknown),
        type = enumValueOrDefault(type, IssueType.Unknown),
        resultAvailability = enumValueOrDefault(
            resultAvailability,
            ResultAvailability.Unknown,
        ),
        openingDate = openingDate.toLocalDateOrNull(),
        closingDate = closingDate.toLocalDateOrNull(),
        finalDate = finalDate.toLocalDateOrNull(),
        issueManager = issueManager,
        pricePerUnit = pricePerUnit,
        units = units,
        announcementUrl = announcementUrl,
    )
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(
    value: String,
    default: T,
): T = enumValues<T>().firstOrNull { it.name == value } ?: default

private fun String?.toLocalDateOrNull(): LocalDate? =
    this?.let { value -> runCatching { LocalDate.parse(value) }.getOrNull() }
