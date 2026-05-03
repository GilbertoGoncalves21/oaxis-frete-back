package br.com.oaxis.frete.config

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.info.Info
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.annotations.security.SecuritySchemes
import org.springframework.context.annotation.Configuration

@Configuration
@OpenAPIDefinition(
    info = Info(
        title = "Oaxis Frete API",
        version = "v1",
        description = "Documentação da API do backend Oaxis Frete"
    ),
    security = [
        SecurityRequirement(name = "bearerAuth"),
        SecurityRequirement(name = "cookieAuth")
    ]
)
@SecuritySchemes(
    value = [
        SecurityScheme(
            name = "bearerAuth",
            type = SecuritySchemeType.HTTP,
            scheme = "bearer",
            bearerFormat = "JWT",
            description = "Informe o token JWT no campo abaixo (sem o prefixo 'Bearer ')"
        ),
        SecurityScheme(
            name = "cookieAuth",
            type = SecuritySchemeType.APIKEY,
            `in` = SecuritySchemeIn.COOKIE,
            paramName = "access_token",
            description = "Autenticação via cookie HTTP-only (access_token)"
        )
    ]
)
class OpenApiConfig

