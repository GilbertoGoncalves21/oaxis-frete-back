package br.com.oaxis.frete.security

import br.com.oaxis.frete.config.AppProperties
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtTokenProvider: JwtTokenProvider,
    private val cookieProperties: AppProperties.Cookie
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val token = resolveToken(request)

        if (token != null && jwtTokenProvider.isTokenValid(token)) {
            val claims = jwtTokenProvider.getClaims(token)
            val subject = claims.subject
            val role = claims["role"]?.toString() ?: "VISUALIZADOR"
            val accountType = claims["accountType"]?.toString() ?: "USER"

            val authorities = listOf(
                SimpleGrantedAuthority("ROLE_$role"),
                SimpleGrantedAuthority("TYPE_$accountType")
            )

            val authentication = UsernamePasswordAuthenticationToken(subject, null, authorities)
            SecurityContextHolder.getContext().authentication = authentication
        }

        filterChain.doFilter(request, response)
    }

    private fun resolveToken(request: HttpServletRequest): String? {
        val cookieToken = request.cookies
            ?.firstOrNull { it.name == "access_token" }
            ?.value
        if (!cookieToken.isNullOrBlank()) return cookieToken

        val bearer = request.getHeader("Authorization")
        if (!bearer.isNullOrBlank() && bearer.startsWith("Bearer ")) {
            return bearer.removePrefix("Bearer ").trim()
        }

        return null
    }
}
