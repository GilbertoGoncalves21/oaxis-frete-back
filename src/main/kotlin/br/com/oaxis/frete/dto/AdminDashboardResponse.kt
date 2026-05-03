package br.com.oaxis.frete.dto

data class AdminDashboardResponse(
    val totalCarriers: Long,
    val totalDrivers: Long,
    val totalFreights: Long,
    val activeFreights: Long,
    val completedFreights: Long,
    val recentCarriers: List<CarrierResponse>,
    val recentDrivers: List<DriverResponse>,
    val recentFreights: List<FreightSummaryResponse>
)
