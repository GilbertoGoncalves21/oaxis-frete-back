package br.com.oaxis.frete.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ResetPasswordRequest(
    @field:NotBlank @field:Email val email: String,
    @field:NotBlank val code: String,
    @field:NotBlank @field:Size(min = 6) val newPassword: String,
    @field:NotBlank val confirmPassword: String
)

data class ValidateRecoveryCodeRequest(
    @field:NotBlank @field:Email val email: String,
    @field:NotBlank val code: String
)
