package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank

data class ForgotPasswordRequest(
    @field:NotBlank val email: String,
    @field:NotBlank val document: String
)
