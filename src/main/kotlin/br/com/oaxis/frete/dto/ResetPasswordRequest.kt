package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ResetPasswordRequest(
    @field:NotBlank val entityId: String,
    @field:NotBlank val code: String,
    @field:NotBlank @field:Size(min = 6) val newPassword: String,
    @field:NotBlank val confirmPassword: String
)
