package com.example.reto_12_roho_a.auth

import org.json.JSONException
import org.json.JSONObject
import kotlin.io.encoding.Base64

private val GOOGLE_ISSUERS = setOf("accounts.google.com", "https://accounts.google.com")

/** The claims of a Google ID token (a JWT) that the app shows or checks. */
data class IdTokenClaims(
    val subject: String,
    val issuer: String,
    val audience: String,
    val email: String?,
    val nonce: String?,
    val expiresAtSeconds: Long,
) {
    /**
     * Checks that the token was issued by Google, for this app, in answer to this request, and that
     * it has not expired. The signature is NOT verified here: an app with a backend must send the
     * token to it and verify it there before trusting it.
     */
    fun isValidFor(clientId: String, expectedNonce: String, nowSeconds: Long): Boolean =
        issuer in GOOGLE_ISSUERS &&
            audience == clientId &&
            nonce == expectedNonce &&
            expiresAtSeconds > nowSeconds

    companion object {
        /** Reads the payload of [jwt]; null if it is not a well-formed ID token. */
        fun parse(jwt: String): IdTokenClaims? {
            val parts = jwt.split('.')
            if (parts.size != 3) return null
            return try {
                val bytes = Base64.UrlSafe
                    .withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
                    .decode(parts[1])
                val json = JSONObject(bytes.decodeToString())
                IdTokenClaims(
                    subject = json.getString("sub"),
                    issuer = json.getString("iss"),
                    audience = json.getString("aud"),
                    email = json.optString("email").ifEmpty { null },
                    nonce = json.optString("nonce").ifEmpty { null },
                    expiresAtSeconds = json.getLong("exp"),
                )
            } catch (e: IllegalArgumentException) {
                null // not Base64
            } catch (e: JSONException) {
                null // not JSON, or a claim is missing
            }
        }
    }
}
