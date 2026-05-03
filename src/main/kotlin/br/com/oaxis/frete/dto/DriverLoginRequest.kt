package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank

data class DriverLoginRequest(
    @field:NotBlank val cpf: String,
    @field:NotBlank val password: String
)
