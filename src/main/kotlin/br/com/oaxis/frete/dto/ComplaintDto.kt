package br.com.oaxis.frete.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class ComplaintCreateRequest(
    @field:NotBlank
    @field:Size(max = 140)
    val subject: String,

    @field:NotBlank
    @field:Size(max = 5000)
    val message: String
)

data class ComplaintReplyRequest(
    @field:NotBlank
    @field:Size(max = 5000)
    val response: String
)

data class ComplaintResponse(
    val id: String,
    val requesterType: String,
    val requesterId: String,
    val requesterName: String,
    val requesterDocument: String?,
    val requesterEmail: String?,
    val subject: String,
    val message: String,
    val status: String,
    val adminResponse: String?,
    val answeredAt: String?,
    val answeredByName: String?,
    val createdAt: String?,
    val updatedAt: String?
)
