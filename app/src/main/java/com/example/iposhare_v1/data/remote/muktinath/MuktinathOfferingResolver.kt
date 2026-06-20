package com.example.iposhare_v1.data.remote.muktinath

import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason

internal class MuktinathOfferingResolver {
    fun resolve(
        request: ResultCheckRequest,
        offerings: List<MuktinathOffering>,
    ): MuktinathOfferingResolution {
        val companyKey = request.companyName.toCompanyKey()
        if (companyKey.isEmpty()) {
            return MuktinathOfferingResolution.Unavailable(
                ResultCheckUnavailableReason.InvalidRequest,
            )
        }

        val requestAudience = inferAudience(request.announcementUrl.orEmpty())
        val companyMatches = offerings
            .map(::parseOffering)
            .filter { offering -> offering.companyKey == companyKey }

        if (companyMatches.isEmpty()) {
            return MuktinathOfferingResolution.Unavailable(
                ResultCheckUnavailableReason.OfferingNotFound,
            )
        }

        val audienceMatches = if (requestAudience == OfferingAudience.Unknown) {
            companyMatches
        } else {
            companyMatches.filter { offering -> offering.audience == requestAudience }
        }

        if (audienceMatches.isEmpty()) {
            return MuktinathOfferingResolution.Unavailable(
                ResultCheckUnavailableReason.OfferingNotFound,
            )
        }

        val distinctMatches = audienceMatches.distinctBy { offering -> offering.id }
        if (distinctMatches.size == 1) {
            return MuktinathOfferingResolution.Resolved(distinctMatches.single().id)
        }

        val requestSymbol = request.symbol.toSymbolKey()
        val symbolMatches = distinctMatches.filter { offering ->
            requestSymbol.isNotEmpty() && requestSymbol in offering.symbolKeys
        }
        return if (symbolMatches.distinctBy { offering -> offering.id }.size == 1) {
            MuktinathOfferingResolution.Resolved(symbolMatches.single().id)
        } else {
            MuktinathOfferingResolution.Unavailable(
                ResultCheckUnavailableReason.AmbiguousOffering,
            )
        }
    }
}

internal sealed interface MuktinathOfferingResolution {
    data class Resolved(val offeringId: Long) : MuktinathOfferingResolution

    data class Unavailable(
        val reason: ResultCheckUnavailableReason,
    ) : MuktinathOfferingResolution
}

private data class ParsedOffering(
    val id: Long,
    val companyKey: String,
    val audience: OfferingAudience,
    val symbolKeys: Set<String>,
)

private enum class OfferingAudience {
    GeneralPublic,
    ForeignEmployment,
    Local,
    Unknown,
}

private val parentheticalContent = Regex("\\(([^)]*)\\)")
private val legalSuffixes = setOf(
    "co",
    "company",
    "ltd",
    "limited",
    "private",
    "pvt",
)

private fun parseOffering(offering: MuktinathOffering): ParsedOffering {
    val parentheticalValues = parentheticalContent
        .findAll(offering.name)
        .map { match -> match.groupValues[1] }
        .toList()
    return ParsedOffering(
        id = offering.id,
        companyKey = offering.name
            .replace(parentheticalContent, " ")
            .removeAudienceWords()
            .toCompanyKey(),
        audience = inferAudience(offering.name),
        symbolKeys = parentheticalValues
            .filter { value -> inferAudience(value) == OfferingAudience.Unknown }
            .map(String::toSymbolKey)
            .filter(String::isNotEmpty)
            .toSet(),
    )
}

private fun String.toCompanyKey(): String =
    normalizeWords()
        .map { word -> if (word == "colour") "color" else word }
        .filterNot(legalSuffixes::contains)
        .joinToString(" ")

private fun String.toSymbolKey(): String =
    uppercase().filter(Char::isLetterOrDigit)

private fun String.normalizeWords(): List<String> =
    lowercase()
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter(String::isNotEmpty)

private fun String.removeAudienceWords(): String =
    replace(Regex("(?i)\\bgeneral\\s+public\\b"), " ")
        .replace(Regex("(?i)\\bforeign\\s+nepalese\\b"), " ")
        .replace(Regex("(?i)\\bforeign\\s+employment\\b"), " ")
        .replace(Regex("(?i)\\bworking\\s+abroad\\b"), " ")
        .replace(Regex("(?i)\\bmigrant\\s+workers?\\b"), " ")
        .replace(Regex("(?i)\\bforeign\\b"), " ")
        .replace(Regex("(?i)\\blocal\\b"), " ")

private fun inferAudience(value: String): OfferingAudience {
    val words = value.normalizeWords().joinToString(" ")
    return when {
        words.contains("general public") -> OfferingAudience.GeneralPublic
        words.contains("foreign nepalese") ||
            words.contains("foreign employment") ||
            words.contains("working abroad") ||
            words.contains("migrant worker") ||
            words.contains("foreign") -> OfferingAudience.ForeignEmployment
        Regex("\\blocal\\b").containsMatchIn(words) -> OfferingAudience.Local
        else -> OfferingAudience.Unknown
    }
}
