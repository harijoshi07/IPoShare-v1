package com.example.iposhare_v1.data.remote.prabhu

import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason

internal class PrabhuCompanyResolver {
    fun resolve(
        request: ResultCheckRequest,
        companies: List<PrabhuCompany>,
    ): PrabhuCompanyResolution {
        val requestWords = request.companyName.toCompanyWords()
        if (requestWords.isEmpty()) {
            return unavailable(ResultCheckUnavailableReason.InvalidRequest)
        }

        val audience = inferAudience(request.announcementUrl.orEmpty())
        val candidates = companies
            .map { company -> ParsedCompany(company.code) }
            .filter { company ->
                audience == PrabhuAudience.Unknown || company.audience == audience
            }
        val symbol = request.symbol.toSymbolKey()
        val symbolMatches = candidates.filter { company ->
            symbol.isNotEmpty() && symbol in company.symbolKeys
        }
        if (symbolMatches.size == 1) {
            return PrabhuCompanyResolution.Resolved(symbolMatches.single().code)
        }

        val scored = candidates.mapNotNull { company ->
            val score = company.words.similarityTo(requestWords)
            company.takeIf { score >= MIN_COMPANY_SIMILARITY }?.let { it to score }
        }
        val bestScore = scored.maxOfOrNull { (_, score) -> score }
            ?: return unavailable(ResultCheckUnavailableReason.OfferingNotFound)
        val bestMatches = scored
            .filter { (_, score) -> score == bestScore }
            .map { (company) -> company }
            .distinctBy(ParsedCompany::code)
        return if (bestMatches.size == 1) {
            PrabhuCompanyResolution.Resolved(bestMatches.single().code)
        } else {
            unavailable(ResultCheckUnavailableReason.AmbiguousOffering)
        }
    }
}

internal sealed interface PrabhuCompanyResolution {
    data class Resolved(val companyCode: String) : PrabhuCompanyResolution
    data class Unavailable(
        val reason: ResultCheckUnavailableReason,
    ) : PrabhuCompanyResolution
}

private data class ParsedCompany(
    val code: String,
    val audience: PrabhuAudience = inferAudience(code),
    val words: Set<String> = code.removeAudienceWords().toCompanyWords(),
    val symbolKeys: Set<String> = code
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .map(String::toSymbolKey)
        .filter { key -> key.length in 2..12 }
        .toSet(),
)

private enum class PrabhuAudience {
    GeneralPublic,
    ForeignEmployment,
    Local,
    Unknown,
}

private const val MIN_COMPANY_SIMILARITY = 0.75
private val legalSuffixes = setOf("co", "company", "ltd", "limited", "private", "pvt")

private fun Set<String>.similarityTo(other: Set<String>): Double {
    if (isEmpty() || other.isEmpty()) return 0.0
    val sharedCount = intersect(other).size
    if (sharedCount < 2 && this != other) return 0.0
    return sharedCount.toDouble() / maxOf(size, other.size)
}

private fun String.toCompanyWords(): Set<String> =
    normalizeWords().filterNot(legalSuffixes::contains).toSet()

private fun String.toSymbolKey(): String = uppercase().filter(Char::isLetterOrDigit)

private fun String.normalizeWords(): List<String> =
    lowercase()
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter(String::isNotEmpty)

private fun String.removeAudienceWords(): String =
    replace(Regex("(?i)\\bgeneral\\s+public\\b"), " ")
        .replace(Regex("(?i)\\bforeign(?:\\s+employment)?\\b"), " ")
        .replace(Regex("(?i)\\bsever(?:e)?ly\\s+affected\\b"), " ")
        .replace(Regex("(?i)\\baffected\\s+local\\b"), " ")
        .replace(Regex("(?i)\\blocal\\b"), " ")

private fun inferAudience(value: String): PrabhuAudience {
    val words = value.normalizeWords().joinToString(" ")
    return when {
        words.contains("general public") -> PrabhuAudience.GeneralPublic
        Regex("\\bforeign\\b").containsMatchIn(words) ->
            PrabhuAudience.ForeignEmployment
        Regex("\\blocal\\b|\\baffected\\b").containsMatchIn(words) ->
            PrabhuAudience.Local
        else -> PrabhuAudience.Unknown
    }
}

private fun unavailable(reason: ResultCheckUnavailableReason) =
    PrabhuCompanyResolution.Unavailable(reason)
