package com.example.reto_12_roho_a.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.io.encoding.Base64

class IdTokenTest {
    private val payload = """{"sub":"123","iss":"https://accounts.google.com","aud":"client",""" +
        """"email":"ana@example.com","nonce":"abc","exp":2000}"""

    private fun jwt(payload: String): String {
        val encoder = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
        return "header." + encoder.encode(payload.encodeToByteArray()) + ".signature"
    }

    @Test
    fun parsesTheClaims() {
        val claims = IdTokenClaims.parse(jwt(payload))!!
        assertEquals("123", claims.subject)
        assertEquals("ana@example.com", claims.email)
        assertEquals(2000L, claims.expiresAtSeconds)
    }

    @Test
    fun rejectsMalformedTokens() {
        assertNull(IdTokenClaims.parse("not a token"))
        assertNull(IdTokenClaims.parse("a.%%%.c"))
        assertNull(IdTokenClaims.parse(jwt("not json")))
        assertNull(IdTokenClaims.parse(jwt("""{"sub":"123"}""")))
    }

    @Test
    fun acceptsOnlyTheExpectedToken() {
        val claims = IdTokenClaims.parse(jwt(payload))!!
        assertTrue(claims.isValidFor("client", "abc", nowSeconds = 1000))
        assertFalse(claims.isValidFor("other", "abc", nowSeconds = 1000))
        assertFalse(claims.isValidFor("client", "other", nowSeconds = 1000))
        assertFalse(claims.isValidFor("client", "abc", nowSeconds = 2000))
        assertFalse(claims.copy(issuer = "evil.example").isValidFor("client", "abc", nowSeconds = 1000))
    }
}
