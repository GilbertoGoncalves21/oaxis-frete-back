package br.com.oaxis.frete.dto

data class DriverResponse(
    val id: String,
    val cpf: String,
    val fullName: String,
    val email: String,
    val whatsapp: String?,
    val status: String,
    val createdAt: String?
)
