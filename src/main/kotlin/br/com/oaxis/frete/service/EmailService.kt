package br.com.oaxis.frete.service

import br.com.oaxis.frete.config.AppProperties
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

private const val RESEND_API_URL = "https://api.resend.com"

@Service
class EmailService(
    private val mailProperties: AppProperties.Mail,
    private val resendProperties: AppProperties.Resend,
    restClientBuilder: RestClient.Builder
) {
    private val restClient: RestClient = restClientBuilder.baseUrl(RESEND_API_URL).build()

    fun sendEmailConfirmation(
        to: String,
        displayName: String,
        entityId: UUID,
        code: String,
        idempotencyKey: UUID
    ) {
        val safeName = escapeHtml(displayName)
        send(
            to = to,
            subject = "Confirme seu e-mail na Oaxis Frete",
            html = """
                <p>Ola, $safeName.</p>
                <p>Use o codigo abaixo para confirmar seu e-mail na Oaxis Frete.</p>
                <p><strong>Codigo:</strong> ${escapeHtml(code)}</p>
                <p><strong>ID:</strong> ${escapeHtml(entityId.toString())}</p>
                <p>Este codigo expira em 24 horas.</p>
            """.trimIndent(),
            text = """
                Ola, $displayName.

                Use este codigo para confirmar seu e-mail na Oaxis Frete:
                Codigo: $code
                ID: $entityId

                Este codigo expira em 24 horas.
            """.trimIndent(),
            idempotencyKey = idempotencyKey
        )
    }

    fun sendPasswordRecovery(
        to: String,
        displayName: String,
        entityId: UUID,
        code: String,
        idempotencyKey: UUID
    ) {
        val safeName = escapeHtml(displayName)
        send(
            to = to,
            subject = "Codigo para redefinir sua senha",
            html = """
                <p>Ola, $safeName.</p>
                <p>Use o codigo abaixo para redefinir sua senha na Oaxis Frete.</p>
                <p><strong>Codigo:</strong> ${escapeHtml(code)}</p>
                <p><strong>ID:</strong> ${escapeHtml(entityId.toString())}</p>
                <p>Este codigo expira em 15 minutos.</p>
            """.trimIndent(),
            text = """
                Ola, $displayName.

                Use este codigo para redefinir sua senha na Oaxis Frete:
                Codigo: $code
                ID: $entityId

                Este codigo expira em 15 minutos.
            """.trimIndent(),
            idempotencyKey = idempotencyKey
        )
    }

    private fun configuredValue(value: String, envName: String): String {
        if (value.isBlank() || value.startsWith("\${")) {
            throw ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "$envName is not configured")
        }
        return value
    }

    private fun escapeHtml(value: String): String =
        value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")

    private fun send(
        to: String,
        subject: String,
        html: String,
        text: String,
        idempotencyKey: UUID
    ) {
        val apiKey = configuredValue(resendProperties.apiKey, "RESEND_API_KEY")
        val from = configuredValue(mailProperties.from, "MAIL_FROM")

        try {
            restClient.post()
                .uri("/emails")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $apiKey")
                .header("Idempotency-Key", idempotencyKey.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ResendEmailRequest(from = from, to = listOf(to), subject = subject, html = html, text = text))
                .retrieve()
                .toBodilessEntity()
        } catch (exception: RestClientException) {
            throw ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not send email", exception)
        }
    }
}

private data class ResendEmailRequest(
    val from: String,
    val to: List<String>,
    val subject: String,
    val html: String,
    val text: String
)
