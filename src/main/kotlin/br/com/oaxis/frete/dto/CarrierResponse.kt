package br.com.oaxis.frete.dto

data class CarrierResponse(
    val id: String,
    val cnpj: String,
    val legalName: String,
    val tradeName: String?,
    val email: String,
    val whatsapp: String?,
    val isAdmin: Boolean,
    val status: String,
    val planId: String?,
    val planName: String?,
    val createdAt: String?
)
