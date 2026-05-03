package br.com.oaxis.frete.dto

data class CarrierDashboardResponse(
    val myFreights: Long,
    val myActiveFreights: Long,
    val myCompletedFreights: Long,
    val totalPlatformFreights: Long,
    val recentFreights: List<FreightSummaryResponse>
)
