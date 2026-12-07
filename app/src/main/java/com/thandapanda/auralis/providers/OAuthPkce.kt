package com.thandapanda.auralis.providers

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/** OAuth 2.0 Authorization Code + PKCE values. Provider-specific redirects/scopes stay separate. */
data class OAuthPkceRequest(
    val state: String,
    val codeVerifier: String,
    val codeChallenge: String
)

object OAuthPkce {
    private val random = SecureRandom()

    fun create(): OAuthPkceRequest {
        val stateBytes = ByteArray(32).also(random::nextBytes)
        val verifierBytes = ByteArray(48).also(random::nextBytes)
        val state = Base64.encodeToString(stateBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val verifier = Base64.encodeToString(verifierBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return OAuthPkceRequest(state, verifier, challenge)
    }

    fun matchesState(expected: String, returned: String): Boolean =
        expected.isNotBlank() && returned.isNotBlank() && MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            returned.toByteArray(Charsets.UTF_8)
        )
}
