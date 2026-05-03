package br.com.oaxis.frete.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(
    AppProperties.Jwt::class,
    AppProperties.Cookie::class,
    AppProperties.Cors::class,
    AppProperties.Location::class,
    AppProperties.Mail::class,
    AppProperties.Resend::class,
    AppProperties.Swagger::class
)
class AppProperties {

    @ConfigurationProperties(prefix = "app.jwt")
    data class Jwt(
        val secret: String = "",
        val expirationMs: Long = 86400000,
        val refreshExpirationMs: Long = 604800000
    )

    @ConfigurationProperties(prefix = "app.cookie")
    data class Cookie(
        val secure: Boolean = false,
        val sameSite: String = "Lax",
        val domain: String = "localhost"
    )

    @ConfigurationProperties(prefix = "app.cors")
    data class Cors(
        val allowedOrigins: String = "http://localhost:4200",
        val allowedMethods: String = "GET,POST,PUT,DELETE,PATCH,OPTIONS",
        val allowedHeaders: String = "*",
        val allowCredentials: Boolean = true,
        val maxAge: Long = 3600
    )

    @ConfigurationProperties(prefix = "app.location")
    data class Location(
        val cityUrl: String = "https://servicodados.ibge.gov.br/api/v1/localidades/municipios"
    )

    @ConfigurationProperties(prefix = "mail")
    data class Mail(
        val from: String = ""
    )

    @ConfigurationProperties(prefix = "resend")
    data class Resend(
        val apiKey: String = ""
    )

    @ConfigurationProperties(prefix = "app.swagger")
    data class Swagger(
        val username: String = "swagger",
        val password: String = "changeme"
    )
}
