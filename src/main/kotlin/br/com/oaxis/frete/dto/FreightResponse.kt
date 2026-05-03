package br.com.oaxis.frete.dto

import java.math.BigDecimal

data class FreightResponse(
    val id: String,
    val code: String,
    val carrierId: String,
    val carrierName: String,

    val originLocation: String,
    val pickupAddress: String?,
    val destinationLocation: String,
    val deliveryAddress: String?,

    val pickupDate: String?,
    val pickupTime: String?,
    val deliveryDate: String?,
    val deliveryTime: String?,

    val cargoType: String?,
    val cargoDescription: String?,
    val weightKg: BigDecimal?,
    val volumeM3: BigDecimal?,
    val merchandiseValue: BigDecimal?,
    val cargoNotes: String?,

    val requiredVehicleType: String?,
    val requiredBodyType: String?,
    val requiresTracker: Boolean,
    val requiresVerifiedDriver: Boolean,
    val driverNotes: String?,

    val freightValue: BigDecimal?,
    val negotiable: Boolean,
    val advance: BigDecimal?,
    val balance: BigDecimal?,
    val tollIncluded: Boolean,
    val paymentMethod: String?,

    val responsibleName: String?,
    val responsibleWhatsapp: String?,
    val responsibleEmail: String?,
    val responsibleJobTitle: String?,

    val status: String,
    val publishedAt: String?,
    val completedAt: String?,
    val currentDriverAssigned: Boolean,
    val additionalContacts: List<FreightAdditionalContactResponse>,
    val createdAt: String?,
    val updatedAt: String?
)
