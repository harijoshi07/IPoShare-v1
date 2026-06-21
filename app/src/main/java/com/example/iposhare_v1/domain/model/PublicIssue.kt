package com.example.iposhare_v1.domain.model

import kotlinx.datetime.LocalDate

data class PublicIssue(
    val providerId: String,
    val companyName: String,
    val symbol: String,
    val status: IssueStatus,
    val type: IssueType,
    val resultAvailability: ResultAvailability,
    val openingDate: LocalDate?,
    val closingDate: LocalDate?,
    val finalDate: LocalDate?,
    val issueManager: String?,
    val pricePerUnit: Double?,
    val units: Long?,
    val announcementUrl: String?,
)

enum class IssueStatus {
    ComingSoon,
    Open,
    Closed,
    Unknown,
}

enum class IssueType {
    Ipo,
    Fpo,
    RightShare,
    MutualFund,
    Debenture,
    Unknown,
}

enum class ResultAvailability {
    Published,
    ExpectedSoon,
    Pending,
    NotApplicable,
    Unknown,
}
