package br.com.oaxis.frete.security

import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Component
import br.com.oaxis.frete.config.AppProperties

@Component
class CookieService(private val cookieProperties: AppProperties.Cookie) {

    companion object {
        const val ACCESS_TOKEN_COOKIE = "access_token"
        const val REFRESH_TOKEN_COOKIE = "refresh_token"
    }

    fun setAccessTokenCookie(response: HttpServletResponse, token: String, maxAgeSeconds: Int = 86400) {
        val cookie = buildCookie(ACCESS_TOKEN_COOKIE, token, maxAgeSeconds)
        response.addHeader("Set-Cookie", cookie.toString())
    }

    fun setRefreshTokenCookie(response: HttpServletResponse, token: String, maxAgeSeconds: Int = 604800) {
        val cookie = buildCookie(REFRESH_TOKEN_COOKIE, token, maxAgeSeconds)
        response.addHeader("Set-Cookie", cookie.toString())
    }

    fun clearAuthCookies(response: HttpServletResponse) {
        response.addHeader("Set-Cookie", buildCookie(ACCESS_TOKEN_COOKIE, "", 0).toString())
        response.addHeader("Set-Cookie", buildCookie(REFRESH_TOKEN_COOKIE, "", 0).toString())
    }

    private fun buildCookie(name: String, value: String, maxAgeSeconds: Int): ResponseCookie =
        ResponseCookie.from(name, value)
            .httpOnly(true)
            .secure(cookieProperties.secure)
            .sameSite(cookieProperties.sameSite)
            .path("/")
            .maxAge(maxAgeSeconds.toLong())
            .build()
}
