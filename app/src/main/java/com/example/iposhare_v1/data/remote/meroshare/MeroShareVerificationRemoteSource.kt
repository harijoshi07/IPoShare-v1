package com.example.iposhare_v1.data.remote.meroshare

internal class MeroShareVerificationRemoteSource(
    private val sessionProvider: MeroShareSessionProvider,
) {
    suspend fun verify(
        clientId: Int,
        username: String,
        password: String,
    ): MeroShareVerificationResult {
        return when (
            val result = sessionProvider.withSession(
                clientId = clientId,
                username = username,
                password = password,
            ) { session -> session.profile.name }
        ) {
            is MeroShareSessionResult.Success -> {
                val name = result.value
                if (name == null) {
                    MeroShareVerificationResult.MissingProfileName
                } else {
                    MeroShareVerificationResult.Verified(name)
                }
            }
            MeroShareSessionResult.InvalidCredentials ->
                MeroShareVerificationResult.InvalidCredentials
            MeroShareSessionResult.AccountBlocked ->
                MeroShareVerificationResult.AccountBlocked
            MeroShareSessionResult.NetworkFailure ->
                MeroShareVerificationResult.NetworkFailure
            MeroShareSessionResult.InvalidResponse ->
                MeroShareVerificationResult.InvalidResponse
        }
    }
}

internal sealed interface MeroShareVerificationResult {
    data class Verified(val name: String) : MeroShareVerificationResult
    data object InvalidCredentials : MeroShareVerificationResult
    data object AccountBlocked : MeroShareVerificationResult
    data object MissingProfileName : MeroShareVerificationResult
    data object NetworkFailure : MeroShareVerificationResult
    data object InvalidResponse : MeroShareVerificationResult
}
