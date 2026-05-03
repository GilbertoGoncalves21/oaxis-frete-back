package br.com.oaxis.frete.dto

import jakarta.validation.constraints.Email

data class CarrierUpdateRequest(
    val legalName: String? = null,
    val tradeName: String? = null,
    @field:Email val email: String? = null,
    val whatsapp: String? = null
)
