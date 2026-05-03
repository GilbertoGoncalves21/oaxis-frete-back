package br.com.oaxis.frete.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CarrierRegisterRequest(
    @field:NotBlank val cnpj: String,
    @field:NotBlank val legalName: String,
    val tradeName: String? = null,
    @field:NotBlank @field:Email val email: String,
    val whatsapp: String? = null,
    @field:NotBlank @field:Size(min = 6) val password: String,
    @field:NotBlank val confirmPassword: String
)
