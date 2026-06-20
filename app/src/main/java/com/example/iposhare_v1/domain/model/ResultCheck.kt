package com.example.iposhare_v1.domain.model

@JvmInline
value class ResultCheckProviderId(val value: String)

data class ResultCheckRequest(
    val issueId: String,
    val companyName: String,
    val symbol: String,
    val announcementUrl: String?,
    val issueManager: String?,
    val boid: String,
)

sealed interface ResultCheckOutcome {
    data class Allotted(
        val quantity: Long?,
    ) : ResultCheckOutcome

    data object NotAllotted : ResultCheckOutcome
    data object NotFound : ResultCheckOutcome

    data class Unavailable(
        val reason: ResultCheckUnavailableReason,
    ) : ResultCheckOutcome

    data object UnsupportedProvider : ResultCheckOutcome
    data object Cancelled : ResultCheckOutcome
}

enum class ResultCheckUnavailableReason {
    InvalidRequest,
    OfferingNotFound,
    AmbiguousOffering,
    Timeout,
    MalformedResponse,
    ProviderUnavailable,
    Unknown,
}
