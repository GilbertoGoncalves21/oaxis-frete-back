package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank

data class CompanyLoginRequest(
    @field:NotBlank val email: String,
    @field:NotBlank val password: String
)
