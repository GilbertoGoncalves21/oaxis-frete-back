package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank

data class ContactRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val whatsapp: String,
    val email: String? = null,
    val jobTitle: String? = null,
    val mainContact: Boolean = false
)
