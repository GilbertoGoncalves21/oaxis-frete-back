package br.com.oaxis.frete.dto

data class FreightAdditionalContactResponse(
    val id: String,
    val name: String,
    val whatsapp: String,
    val email: String?,
    val jobTitle: String?
)
