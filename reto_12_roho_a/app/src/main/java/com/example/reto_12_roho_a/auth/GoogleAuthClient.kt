package com.example.reto_12_roho_a.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.SecureRandom

private const val TAG = "GoogleAuth"

/** The authenticated user, as described by Google. Only kept in memory. */
data class GoogleUser(
    val id: String,
    val email: String,
    val name: String,
    val pictureUrl: String?,
    val issuer: String,
    val expiresAtSeconds: Long,
)

enum class AuthError { CANCELLED, NO_ACCOUNT, UNAVAILABLE, PROVIDER, INVALID_TOKEN, NOT_CONFIGURED }

sealed interface AuthResult {
    data class Success(val user: GoogleUser) : AuthResult

    /** [detail] is the technical message of the provider, useful to diagnose the configuration. */
    data class Failure(val error: AuthError, val detail: String? = null) : AuthResult
}

/**
 * Delegates the authentication to Google through Credential Manager: Google's own screens pick the
 * account (and ask for its password if needed), the app only gets back a signed ID token.
 *
 * @param webClientId OAuth client ID of type "Web application", the audience of the ID token
 */
class GoogleAuthClient(private val webClientId: String) {

    /** @param activityContext must be an Activity, Google's screens are shown on top of it */
    suspend fun signIn(activityContext: Context): AuthResult {
        if (webClientId.isBlank()) return AuthResult.Failure(AuthError.NOT_CONFIGURED)

        // Single-use value copied by Google into the token: a replayed old token is rejected
        val nonce = newNonce()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(webClientId).setNonce(nonce).build()
            )
            .build()

        return try {
            val response = CredentialManager.create(activityContext)
                .getCredential(activityContext, request)
            readCredential(response.credential, nonce)
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Sign in failed: ${e.type}", e)
            val error = when (e) {
                is GetCredentialCancellationException -> AuthError.CANCELLED
                is NoCredentialException -> AuthError.NO_ACCOUNT
                is GetCredentialProviderConfigurationException,
                is GetCredentialUnsupportedException -> AuthError.UNAVAILABLE
                else -> AuthError.PROVIDER
            }
            // A wrong package name / SHA-1 may also come back as a "cancellation": keep the message
            AuthResult.Failure(error, e.errorMessage?.toString())
        }
    }

    /** Forgets the signed in account, so that the next sign in asks for it again. */
    suspend fun signOut(context: Context) {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            Log.w(TAG, "Could not clear the credential state", e)
        }
    }

    private fun readCredential(credential: androidx.credentials.Credential, nonce: String): AuthResult {
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return AuthResult.Failure(AuthError.INVALID_TOKEN, credential.type)
        }
        val google = try {
            GoogleIdTokenCredential.createFrom(credential.data)
        } catch (e: GoogleIdTokenParsingException) {
            Log.w(TAG, "Unreadable Google credential", e)
            return AuthResult.Failure(AuthError.INVALID_TOKEN, e.message)
        }
        val claims = IdTokenClaims.parse(google.idToken)
        val now = System.currentTimeMillis() / 1000
        if (claims == null || !claims.isValidFor(webClientId, nonce, now)) {
            return AuthResult.Failure(AuthError.INVALID_TOKEN)
        }
        val email = claims.email ?: google.id
        return AuthResult.Success(
            GoogleUser(
                id = claims.subject,
                email = email,
                name = google.displayName ?: email,
                pictureUrl = google.profilePictureUri?.toString(),
                issuer = claims.issuer,
                expiresAtSeconds = claims.expiresAtSeconds,
            )
        )
    }

    private fun newNonce(): String {
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
