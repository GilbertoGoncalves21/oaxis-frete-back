package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank

data class VerifyEmailRequest(
    @field:NotBlank val entityId: String,
    @field:NotBlank val code: String
)
