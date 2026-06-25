package com.example.iposhare_v1.domain.result

import com.example.iposhare_v1.domain.model.ResultCheckProviderId

class ResultCheckProviderRegistry(
    registrations: List<ResultCheckProviderRegistration>,
) {
    private val providersByAlias: Map<String, ResultCheckProviderId> =
        registrations.toProviderAliasMap()
    private val aliasEntries: List<Pair<String, ResultCheckProviderId>> =
        providersByAlias.entries.map { entry -> entry.key to entry.value }

    fun resolve(issueManager: String?): ResultCheckProviderId? =
        issueManager
            ?.normalizeIssueManagerAlias()
            ?.let { normalizedIssueManager ->
                providersByAlias[normalizedIssueManager]
                    ?: aliasEntries
                        .filter { (alias) -> normalizedIssueManager.contains(alias) }
                        .map { (_, providerId) -> providerId }
                        .distinct()
                        .singleOrNull()
            }
}

data class ResultCheckProviderRegistration(
    val providerId: ResultCheckProviderId,
    val issueManagerAliases: Set<String>,
)

private fun List<ResultCheckProviderRegistration>.toProviderAliasMap() =
    buildMap<String, ResultCheckProviderId> {
        for (registration in this@toProviderAliasMap) {
            require(registration.providerId.value.isNotBlank()) {
                "Result-check provider IDs must not be blank."
            }
            require(registration.issueManagerAliases.isNotEmpty()) {
                "Result-check providers must declare at least one issue-manager alias."
            }

            for (alias in registration.issueManagerAliases) {
                val normalizedAlias = alias.normalizeIssueManagerAlias()
                require(normalizedAlias.isNotEmpty()) {
                    "Result-check provider aliases must not be blank."
                }

                val existingProvider = get(normalizedAlias)
                require(existingProvider == null || existingProvider == registration.providerId) {
                    "Issue-manager alias '$normalizedAlias' is registered to multiple providers."
                }
                put(normalizedAlias, registration.providerId)
            }
        }
    }

private fun String.normalizeIssueManagerAlias(): String =
    lowercase()
        .replace("&", " and ")
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
