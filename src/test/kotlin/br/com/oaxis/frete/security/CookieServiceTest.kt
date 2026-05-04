package br.com.oaxis.frete.security

import br.com.oaxis.frete.config.AppProperties
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class CookieServiceTest {

    private lateinit var service: CookieService
    private lateinit var response: HttpServletResponse

    @BeforeEach
    fun setUp() {
        service = CookieService(
            cookieProperties = AppProperties.Cookie(secure = false, sameSite = "Lax", domain = "localhost")
        )
        response = mock(HttpServletResponse::class.java)
    }

    @Test
    fun `setAccessTokenCookie should add Set-Cookie header with access token`() {
        service.setAccessTokenCookie(response, "my-access-token")

        val captor = ArgumentCaptor.forClass(String::class.java)
        verify(response, times(1)).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"), captor.capture())
        val cookieHeader = captor.value
        assertTrue(cookieHeader.contains(CookieService.ACCESS_TOKEN_COOKIE))
        assertTrue(cookieHeader.contains("my-access-token"))
        assertTrue(cookieHeader.contains("HttpOnly"))
    }

    @Test
    fun `setRefreshTokenCookie should add Set-Cookie header with refresh token`() {
        service.setRefreshTokenCookie(response, "my-refresh-token")

        val captor = ArgumentCaptor.forClass(String::class.java)
        verify(response, times(1)).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"), captor.capture())
        val cookieHeader = captor.value
        assertTrue(cookieHeader.contains(CookieService.REFRESH_TOKEN_COOKIE))
        assertTrue(cookieHeader.contains("my-refresh-token"))
    }

    @Test
    fun `clearAuthCookies should add two Set-Cookie headers with maxAge zero`() {
        service.clearAuthCookies(response)

        val captor = ArgumentCaptor.forClass(String::class.java)
        verify(response, times(2)).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"), captor.capture())
        val headers = captor.allValues
        assertTrue(headers.any { it.contains(CookieService.ACCESS_TOKEN_COOKIE) && it.contains("Max-Age=0") })
        assertTrue(headers.any { it.contains(CookieService.REFRESH_TOKEN_COOKIE) && it.contains("Max-Age=0") })
    }

    @Test
    fun `setAccessTokenCookie should use custom maxAge`() {
        service.setAccessTokenCookie(response, "token", maxAgeSeconds = 3600)

        val captor = ArgumentCaptor.forClass(String::class.java)
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"), captor.capture())
        assertTrue(captor.value.contains("Max-Age=3600"))
    }

    @Test
    fun `cookie should have SameSite attribute`() {
        service.setAccessTokenCookie(response, "token")

        val captor = ArgumentCaptor.forClass(String::class.java)
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"), captor.capture())
        assertTrue(captor.value.contains("SameSite=Lax"))
    }
}

