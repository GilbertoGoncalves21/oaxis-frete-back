package br.com.oaxis.frete.dto

import java.math.BigDecimal

data class PlanResponse(
    val id: String,
    val name: String,
    val description: String?,
    val monthlyPrice: BigDecimal,
    val active: Boolean
)
