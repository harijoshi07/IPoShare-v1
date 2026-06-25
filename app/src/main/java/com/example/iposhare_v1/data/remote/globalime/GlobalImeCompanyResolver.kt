package com.example.iposhare_v1.data.remote.globalime

import com.example.iposhare_v1.domain.model.ResultCheckRequest
import com.example.iposhare_v1.domain.model.ResultCheckUnavailableReason

internal class GlobalImeCompanyResolver {
    fun resolve(
        request: ResultCheckRequest,
        companies: List<GlobalImeCompany>,
    ): GlobalImeCompanyResolution {
        val requestWords = request.companyName.toCompanyWords()
        if (requestWords.isEmpty()) {
            return unavailable(ResultCheckUnavailableReason.InvalidRequest)
        }

        val audience = inferAudience(request.announcementUrl.orEmpty())
        val candidates = companies
            .map(::ParsedCompany)
            .filter { company ->
                audience == GlobalImeAudience.Unknown || company.audience == audience
            }
        val symbol = request.symbol.toSymbolKey()
        val symbolMatches = candidates.filter { company ->
            symbol.isNotEmpty() && symbol in company.symbolKeys
        }
        if (symbolMatches.size == 1) {
            return GlobalImeCompanyResolution.Resolved(symbolMatches.single().id)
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
            .distinctBy(ParsedCompany::id)
        return if (bestMatches.size == 1) {
            GlobalImeCompanyResolution.Resolved(bestMatches.single().id)
        } else {
            unavailable(ResultCheckUnavailableReason.AmbiguousOffering)
        }
    }
}

internal sealed interface GlobalImeCompanyResolution {
    data class Resolved(val companyId: Long) : GlobalImeCompanyResolution
    data class Unavailable(
        val reason: ResultCheckUnavailableReason,
    ) : GlobalImeCompanyResolution
}

private data class ParsedCompany(
    val company: GlobalImeCompany,
    val id: Long = company.id,
    val audience: GlobalImeAudience = inferAudience("${company.name} ${company.slug}"),
    val words: Set<String> = company.name.removeAudienceWords().toCompanyWords(),
    val symbolKeys: Set<String> = "${company.name} ${company.slug}"
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .map(String::toSymbolKey)
        .filter { key -> key.length in 2..12 }
        .toSet(),
)

private enum class GlobalImeAudience {
    GeneralPublic,
    ForeignEmployment,
    Local,
    Unknown,
}

private const val MIN_COMPANY_SIMILARITY = 0.67
private val legalSuffixes = setOf("co", "company", "ltd", "limited", "private", "pvt")

private fun Set<String>.similarityTo(other: Set<String>): Double {
    if (isEmpty() || other.isEmpty()) return 0.0
    val matchedOtherWords = mutableSetOf<String>()
    val sharedCount = count { word ->
        val matchedWord = other.firstOrNull { otherWord ->
            otherWord !in matchedOtherWords && word.isCloseTo(otherWord)
        }
        if (matchedWord != null) {
            matchedOtherWords += matchedWord
            true
        } else {
            false
        }
    }
    if (sharedCount < 2 && this != other) return 0.0
    return sharedCount.toDouble() / maxOf(size, other.size)
}

private fun String.toCompanyWords(): Set<String> =
    normalizeWords().filterNot(legalSuffixes::contains).toSet()

private fun String.toSymbolKey(): String = uppercase().filter(Char::isLetterOrDigit)

private fun String.normalizeWords(): List<String> =
    lowercase()
        .replace(Regex("\\bpains\\b"), "paints")
        .replace(Regex("\\bpanits\\b"), "paints")
        .replace(Regex("\\bpain\\b"), "paint")
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter(String::isNotEmpty)
        .map(String::normalizeCompanyWord)

private fun String.removeAudienceWords(): String =
    replace(Regex("(?i)\\bgeneral\\s+public\\b"), " ")
        .replace(Regex("(?i)\\bforeign(?:\\s+employee|\\s+employment|\\s+investment)?\\b"), " ")
        .replace(Regex("(?i)\\bfei\\b"), " ")
        .replace(Regex("(?i)\\bproject\\s+affected\\b"), " ")
        .replace(Regex("(?i)\\bsever(?:e)?ly\\s+affected\\b"), " ")
        .replace(Regex("(?i)\\bslightly\\s+affected\\b"), " ")
        .replace(Regex("(?i)\\baffected\\s+local\\b"), " ")
        .replace(Regex("(?i)\\blocal\\b"), " ")

private fun inferAudience(value: String): GlobalImeAudience {
    val words = value.normalizeWords().joinToString(" ")
    return when {
        words.contains("general public") -> GlobalImeAudience.GeneralPublic
        Regex("\\bforeign\\b|\\bfei\\b").containsMatchIn(words) ->
            GlobalImeAudience.ForeignEmployment
        Regex("\\blocal\\b|\\baffected\\b").containsMatchIn(words) ->
            GlobalImeAudience.Local
        else -> GlobalImeAudience.Unknown
    }
}

private fun unavailable(reason: ResultCheckUnavailableReason) =
    GlobalImeCompanyResolution.Unavailable(reason)

private fun String.normalizeCompanyWord(): String = when {
    length > 4 && endsWith("ies") -> dropLast(3) + "y"
    length > 4 && endsWith("s") -> dropLast(1)
    else -> this
}

private fun String.isCloseTo(other: String): Boolean =
    this == other || (
        length >= 5 &&
            other.length >= 5 &&
            levenshteinDistanceTo(other) <= 1
    )

private fun String.levenshteinDistanceTo(other: String): Int {
    val previous = IntArray(other.length + 1) { index -> index }
    val current = IntArray(other.length + 1)
    for (i in indices) {
        current[0] = i + 1
        for (j in other.indices) {
            val cost = if (this[i] == other[j]) 0 else 1
            current[j + 1] = minOf(
                current[j] + 1,
                previous[j + 1] + 1,
                previous[j] + cost,
            )
        }
        for (j in previous.indices) {
            previous[j] = current[j]
        }
    }
    return previous[other.length]
}
