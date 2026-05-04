package br.com.oaxis.frete.security

import br.com.oaxis.frete.config.AppProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class JwtTokenProviderTest {
    private lateinit var provider: JwtTokenProvider

    @BeforeEach
    fun setUp() {
        provider = JwtTokenProvider(
            AppProperties.Jwt(
                secret = "unit-test-secret-unit-test-secret-unit-test-secret",
                expirationMs = 3_600_000,
                refreshExpirationMs = 86_400_000
            )
        )
    }

    @Test
    fun `generated access token should be parsable and contain claims`() {
        val token = provider.generateAccessToken(
            subject = "carrier-123",
            claims = mapOf("role" to "CARRIER", "accountType" to "COMPANY")
        )

        assertEquals("carrier-123", provider.getSubject(token))
        val claims = provider.getClaims(token)
        assertEquals("CARRIER", claims["role"])
        assertEquals("COMPANY", claims["accountType"])
        assertTrue(provider.isTokenValid(token))
    }

    @Test
    fun `refresh token should differ from access token for same subject`() {
        val access = provider.generateAccessToken("driver-1")
        val refresh = provider.generateRefreshToken("driver-1")

        assertNotEquals(access, refresh)
        assertEquals("driver-1", provider.getSubject(refresh))
    }

    @Test
    fun `tampered token should be rejected`() {
        val token = provider.generateAccessToken("carrier-1")
        val tampered = token.dropLast(2) + if (token.last() == 'A') "BB" else "AA"

        assertFalse(provider.isTokenValid(tampered))
    }

    @Test
    fun `token signed with different secret should be invalid`() {
        val other = JwtTokenProvider(
            AppProperties.Jwt(
                secret = "another-secret-another-secret-another-secret",
                expirationMs = 3_600_000,
                refreshExpirationMs = 86_400_000
            )
        )
        val foreignToken = other.generateAccessToken("carrier-1")

        assertFalse(provider.isTokenValid(foreignToken))
    }

    @Test
    fun `expired token should be invalid`() {
        val expired = JwtTokenProvider(
            AppProperties.Jwt(
                secret = "unit-test-secret-unit-test-secret-unit-test-secret",
                expirationMs = -1,
                refreshExpirationMs = -1
            )
        )

        val token = expired.generateAccessToken("carrier-1")

        assertFalse(provider.isTokenValid(token))
    }
}
