package br.com.oaxis.frete.dto

import java.math.BigDecimal

data class FreightSummaryResponse(
    val id: String,
    val code: String,
    val carrierId: String,
    val originLocation: String,
    val destinationLocation: String,
    val pickupDate: String?,
    val deliveryDate: String?,
    val cargoType: String?,
    val requiredVehicleType: String?,
    val requiredBodyType: String?,
    val requiresTracker: Boolean,
    val freightValue: BigDecimal?,
    val negotiable: Boolean,
    val status: String,
    val carrierName: String,
    val responsibleWhatsapp: String?,
    val publishedAt: String?,
    val completedAt: String?,
    val currentDriverAssigned: Boolean,
    val distanceKm: Double? = null
)
