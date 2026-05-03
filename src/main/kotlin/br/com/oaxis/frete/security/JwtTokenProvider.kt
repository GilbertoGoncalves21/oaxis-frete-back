package br.com.oaxis.frete.security

import br.com.oaxis.frete.config.AppProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtTokenProvider(private val jwtProperties: AppProperties.Jwt) {

    private val secretKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(jwtProperties.secret.toByteArray(StandardCharsets.UTF_8))
    }

    fun generateAccessToken(subject: String, claims: Map<String, Any> = emptyMap()): String {
        val now = Date()
        return Jwts.builder()
            .subject(subject)
            .claims(claims)
            .issuedAt(now)
            .expiration(Date(now.time + jwtProperties.expirationMs))
            .signWith(secretKey)
            .compact()
    }

    fun generateRefreshToken(subject: String): String {
        val now = Date()
        return Jwts.builder()
            .subject(subject)
            .issuedAt(now)
            .expiration(Date(now.time + jwtProperties.refreshExpirationMs))
            .signWith(secretKey)
            .compact()
    }

    fun getSubject(token: String): String = parseClaims(token).subject

    fun getClaims(token: String): Claims = parseClaims(token)

    fun isTokenValid(token: String): Boolean = runCatching {
        parseClaims(token)
        true
    }.getOrDefault(false)

    private fun parseClaims(token: String): Claims =
        Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .payload
}
