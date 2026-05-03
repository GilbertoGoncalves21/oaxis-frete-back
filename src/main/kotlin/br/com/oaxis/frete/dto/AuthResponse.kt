package br.com.oaxis.frete.dto

data class UserSessionDto(
    val id: String,
    val name: String,
    val email: String? = null,
    val cpf: String? = null,
    val role: String,
    val accountType: String,
    val companyId: String? = null,
    val companyName: String? = null
)

data class AuthResponse(
    val user: UserSessionDto
)
