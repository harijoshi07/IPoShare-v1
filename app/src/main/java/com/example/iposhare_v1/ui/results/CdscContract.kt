package com.example.iposhare_v1.ui.results

import kotlinx.serialization.Serializable

@Serializable
internal data class CdscCaptchaEnvelope(
    val success: Boolean = false,
    val body: CdscCaptchaBody? = null,
)

@Serializable
internal data class CdscCaptchaBody(
    val captchaData: CdscCaptchaData? = null,
    val captcha: String? = null,
    val captchaIdentifier: String? = null,
    val companyShareList: List<CdscCompanyShare> = emptyList(),
) {
    fun asCaptchaData(): CdscCaptchaData? =
        if (captcha != null || captchaIdentifier != null) {
            CdscCaptchaData(captcha = captcha, captchaIdentifier = captchaIdentifier)
        } else {
            null
        }
}

@Serializable
internal data class CdscCaptchaData(
    val captcha: String? = null,
    val captchaIdentifier: String? = null,
)

@Serializable
internal data class CdscResultRequest(
    val companyShareId: Long,
    val boid: String,
    val userCaptcha: String,
    val captchaIdentifier: String,
)

@Serializable
internal data class CdscResultResponse(
    val success: Boolean = false,
    val message: String = "",
)

@Serializable
internal data class CdscCompanyShare(
    val id: Long,
    val name: String,
    val scrip: String,
    val isFileUploaded: Boolean = false,
)

internal sealed interface CdscSubmitResult {
    data class Success(val outcome: CdscResultOutcome) : CdscSubmitResult
    data object CaptchaMismatch : CdscSubmitResult
    data class Failure(val issue: CdscTransportIssue) : CdscSubmitResult
}

internal enum class CdscTransportIssue {
    CaptchaMismatch,
    CompanyMatchUnavailable,
    Timeout,
    MalformedResponse,
    Unavailable,
}

internal fun CdscResultResponse.toSubmitResult(): CdscSubmitResult {
    val normalized = message.lowercase().trim()
    return when {
        "not allot" in normalized -> CdscSubmitResult.Success(CdscResultOutcome.NotAllotted)
        success && ("allot" in normalized || "congrat" in normalized) ->
            CdscSubmitResult.Success(CdscResultOutcome.Allotted)
        "not found" in normalized ||
            "no record" in normalized ||
            "invalid boid" in normalized ->
            CdscSubmitResult.Success(CdscResultOutcome.NotFound)
        "captcha" in normalized -> CdscSubmitResult.CaptchaMismatch
        else -> CdscSubmitResult.Failure(CdscTransportIssue.Unavailable)
    }
}

internal fun List<CdscCompanyShare>.resolveCompanyId(
    request: CdscFallbackRequest,
): Long? {
    val available = filter(CdscCompanyShare::isFileUploaded)
    val symbolMatches = available.filter { company ->
        company.scrip.normalizeSymbol() == request.symbol.normalizeSymbol()
    }
    if (symbolMatches.size == 1) return symbolMatches.single().id

    val audience = inferAudience(request.announcementUrl.orEmpty())
    val audienceMatches = symbolMatches.filter { company ->
        audience != CdscAudience.Unknown && inferAudience(company.name) == audience
    }
    if (audienceMatches.size == 1) return audienceMatches.single().id

    val companyKey = request.companyName.normalizeCompany()
    return available.singleOrNull { company ->
        company.name.removeAudienceText().normalizeCompany() == companyKey
    }?.id
}

private fun String.normalizeSymbol(): String = uppercase().filter(Char::isLetterOrDigit)

private fun String.normalizeCompany(): String =
    lowercase()
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filterNot { word -> word in LEGAL_SUFFIXES }
        .joinToString(" ")

private fun String.removeAudienceText(): String =
    replace(Regex("(?i)\\([^)]*(general public|foreign|local|affected)[^)]*\\)"), " ")
        .replace(Regex("(?i)\\bfor\\s+general\\s+public\\b"), " ")

private fun inferAudience(value: String): CdscAudience {
    val normalized = value.lowercase()
    return when {
        "foreign" in normalized -> CdscAudience.ForeignEmployment
        "local" in normalized || "affected" in normalized -> CdscAudience.Local
        "general public" in normalized -> CdscAudience.GeneralPublic
        else -> CdscAudience.Unknown
    }
}

private enum class CdscAudience {
    GeneralPublic,
    ForeignEmployment,
    Local,
    Unknown,
}

private val LEGAL_SUFFIXES = setOf("co", "company", "ltd", "limited", "private", "pvt")
