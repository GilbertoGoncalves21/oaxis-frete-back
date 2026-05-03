package br.com.oaxis.frete.dto

import jakarta.validation.constraints.Email

data class DriverUpdateRequest(
    val fullName: String? = null,
    @field:Email val email: String? = null,
    val whatsapp: String? = null
)
