package br.com.oaxis.frete.dto

data class DriverDashboardResponse(
    val availableFreights: Long,
    val myAssignedFreights: Long,
    val recentFreights: List<FreightSummaryResponse>
)
