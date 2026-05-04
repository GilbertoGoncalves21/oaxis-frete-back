package br.com.oaxis.frete.service

import br.com.oaxis.frete.config.AppProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.http.HttpStatus
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

class EmailServiceTest {

    private lateinit var service: EmailService

    @BeforeEach
    fun setUp() {
        service = EmailService(
            mailProperties = AppProperties.Mail(from = "no-reply@oaxis.com"),
            resendProperties = AppProperties.Resend(apiKey = "test-api-key"),
            restClientBuilder = RestClient.builder()
        )
    }

    @Test
    fun `sendEmailConfirmation should throw INTERNAL_SERVER_ERROR when API key is blank`() {
        val serviceWithBlankKey = EmailService(
            mailProperties = AppProperties.Mail(from = "no-reply@oaxis.com"),
            resendProperties = AppProperties.Resend(apiKey = ""),
            restClientBuilder = RestClient.builder()
        )

        val ex = assertThrows(ResponseStatusException::class.java) {
            serviceWithBlankKey.sendEmailConfirmation(
                to = "user@test.com",
                displayName = "Usuário",
                entityId = UUID.randomUUID(),
                code = "ABC123",
                idempotencyKey = UUID.randomUUID()
            )
        }
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.statusCode)
    }

    @Test
    fun `sendEmailConfirmation should throw INTERNAL_SERVER_ERROR when from address is blank`() {
        val serviceWithBlankFrom = EmailService(
            mailProperties = AppProperties.Mail(from = ""),
            resendProperties = AppProperties.Resend(apiKey = "valid-key"),
            restClientBuilder = RestClient.builder()
        )

        val ex = assertThrows(ResponseStatusException::class.java) {
            serviceWithBlankFrom.sendEmailConfirmation(
                to = "user@test.com",
                displayName = "Usuário",
                entityId = UUID.randomUUID(),
                code = "ABC123",
                idempotencyKey = UUID.randomUUID()
            )
        }
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.statusCode)
    }

    @Test
    fun `sendPasswordRecovery should throw INTERNAL_SERVER_ERROR when API key is not configured`() {
        val serviceWithPlaceholder = EmailService(
            mailProperties = AppProperties.Mail(from = "no-reply@oaxis.com"),
            resendProperties = AppProperties.Resend(apiKey = "\${RESEND_API_KEY}"),
            restClientBuilder = RestClient.builder()
        )

        val ex = assertThrows(ResponseStatusException::class.java) {
            serviceWithPlaceholder.sendPasswordRecovery(
                to = "user@test.com",
                displayName = "Usuário",
                entityId = UUID.randomUUID(),
                code = "XYZ789",
                idempotencyKey = UUID.randomUUID()
            )
        }
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.statusCode)
    }
}

