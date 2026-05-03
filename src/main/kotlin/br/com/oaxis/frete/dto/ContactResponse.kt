package br.com.oaxis.frete.dto

data class ContactResponse(
    val id: String,
    val name: String,
    val whatsapp: String,
    val email: String?,
    val jobTitle: String?,
    val mainContact: Boolean,
    val createdAt: String?
)
