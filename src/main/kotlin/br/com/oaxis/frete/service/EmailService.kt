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
        send(
            to = to,
            subject = "Confirme seu e-mail na Oaxis Frete",
            html = buildTemplate(
                displayName = displayName,
                tag = "Confirmação de cadastro",
                title = "Confirme seu e-mail",
                intro = "Use o código abaixo para confirmar seu cadastro na Oaxis Frete.",
                code = code,
                entityId = entityId,
                expiresLabel = "30 minutos"
            ),
            text = buildPlainText(
                displayName = displayName,
                purpose = "confirmar seu e-mail na Oaxis Frete",
                code = code,
                entityId = entityId,
                expiresLabel = "30 minutos"
            ),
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
        send(
            to = to,
            subject = "Código para redefinir sua senha",
            html = buildTemplate(
                displayName = displayName,
                tag = "Recuperação de senha",
                title = "Redefina sua senha",
                intro = "Use o código abaixo para redefinir sua senha na Oaxis Frete.",
                code = code,
                entityId = entityId,
                expiresLabel = "15 minutos"
            ),
            text = buildPlainText(
                displayName = displayName,
                purpose = "redefinir sua senha na Oaxis Frete",
                code = code,
                entityId = entityId,
                expiresLabel = "15 minutos"
            ),
            idempotencyKey = idempotencyKey
        )
    }

    private fun buildTemplate(
        displayName: String,
        tag: String,
        title: String,
        intro: String,
        code: String,
        entityId: UUID,
        expiresLabel: String
    ): String {
        val safeName = escapeHtml(displayName)
        val safeTag = escapeHtml(tag)
        val safeTitle = escapeHtml(title)
        val safeIntro = escapeHtml(intro)
        val safeCode = escapeHtml(code)
        val safeId = escapeHtml(entityId.toString())
        val safeExpires = escapeHtml(expiresLabel)

        return """
            <!DOCTYPE html>
            <html lang="pt-BR">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>$safeTitle</title>
            </head>
            <body style="margin:0;padding:0;background:#f5f6fa;font-family:'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#1f2937;">
                <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="background:#f5f6fa;padding:32px 12px;">
                    <tr>
                        <td align="center">
                            <table role="presentation" width="600" cellpadding="0" cellspacing="0" border="0" style="max-width:600px;width:100%;background:#ffffff;border-radius:14px;overflow:hidden;box-shadow:0 8px 24px rgba(15,23,42,0.08);">

                                <tr>
                                    <td align="center" style="padding:48px 24px 24px;">
                                        <img src="https://tms.oaxis.com.br/assets/logo/logo.png" alt="Oaxis" width="160" height="120" style="display:block;width:160px;height:120px;max-width:160px;border:0;outline:none;text-decoration:none;transform:scale(1.3);transform-origin:center;-ms-transform:scale(1.3);-webkit-transform:scale(1.3);">
                                    </td>
                                </tr>

                                <tr>
                                    <td align="center" style="padding:0 24px 4px;">
                                        <p style="margin:0;font-size:12px;font-weight:600;color:#1565c0;text-transform:uppercase;letter-spacing:1.4px;">$safeTag</p>
                                    </td>
                                </tr>

                                <tr>
                                    <td align="center" style="padding:6px 24px 0;">
                                        <h1 style="margin:0;font-size:26px;font-weight:700;color:#0d4f9b;line-height:1.25;">$safeTitle</h1>
                                    </td>
                                </tr>

                                <tr>
                                    <td style="padding:24px 40px 8px;font-size:15px;line-height:1.6;color:#374151;">
                                        <p style="margin:0 0 12px;">Olá, <strong>$safeName</strong>.</p>
                                        <p style="margin:0;">$safeIntro</p>
                                    </td>
                                </tr>

                                <tr>
                                    <td align="center" style="padding:24px 40px 8px;">
                                        <div style="display:inline-block;background:#e8f0fe;border:1px solid #c7dcf8;border-radius:12px;padding:22px 36px;">
                                            <p style="margin:0 0 6px;font-size:11px;font-weight:600;color:#5f6368;text-transform:uppercase;letter-spacing:1.2px;">Código</p>
                                            <p style="margin:0;font-family:'Courier New',Consolas,monospace;font-size:30px;font-weight:700;color:#0d4f9b;letter-spacing:6px;">$safeCode</p>
                                        </div>
                                    </td>
                                </tr>

                                <tr>
                                    <td align="center" style="padding:4px 40px 0;">
                                        <p style="margin:0;font-size:13px;color:#5f6368;">Este código expira em <strong style="color:#1f2937;">$safeExpires</strong>.</p>
                                    </td>
                                </tr>

                                <tr>
                                    <td style="padding:24px 40px 8px;">
                                        <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="background:#f5f6fa;border-radius:10px;">
                                            <tr>
                                                <td style="padding:14px 18px;font-size:12px;color:#5f6368;line-height:1.5;">
                                                    <p style="margin:0 0 4px;font-weight:600;color:#374151;">Identificador do cadastro</p>
                                                    <p style="margin:0;font-family:'Courier New',Consolas,monospace;font-size:12px;color:#1f2937;word-break:break-all;">$safeId</p>
                                                </td>
                                            </tr>
                                        </table>
                                    </td>
                                </tr>

                                <tr>
                                    <td style="padding:16px 40px 36px;font-size:13px;line-height:1.6;color:#5f6368;">
                                        <p style="margin:0;">Se você não solicitou este e-mail, pode ignorar essa mensagem com segurança.</p>
                                    </td>
                                </tr>

                                <tr>
                                    <td style="padding:20px 40px;background:#f5f6fa;border-top:1px solid #e5e7eb;" align="center">
                                        <p style="margin:0;font-size:12px;color:#8a8f98;">© Oaxis Frete &middot; Sistema de Gerenciamento de Fretes</p>
                                    </td>
                                </tr>

                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildPlainText(
        displayName: String,
        purpose: String,
        code: String,
        entityId: UUID,
        expiresLabel: String
    ): String = """
        Olá, $displayName.

        Use este código para $purpose:
        Código: $code
        Identificador do cadastro: $entityId

        Este código expira em $expiresLabel.

        Se você não solicitou este e-mail, ignore esta mensagem.

        --
        Oaxis Frete · Sistema de Gerenciamento de Fretes
    """.trimIndent()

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
