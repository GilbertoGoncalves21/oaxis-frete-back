package br.com.oaxis.frete.dto

import br.com.oaxis.frete.entity.BodyType
import br.com.oaxis.frete.entity.VehicleType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

data class FreightRequest(
    @field:NotBlank @field:Size(max = 150) val originLocation: String,
    val pickupAddress: String? = null,

    @field:NotBlank @field:Size(max = 150) val destinationLocation: String,
    val deliveryAddress: String? = null,

    val pickupDate: LocalDate? = null,
    val pickupTime: LocalTime? = null,
    val deliveryDate: LocalDate? = null,
    val deliveryTime: LocalTime? = null,

    val cargoType: String? = null,
    val cargoDescription: String? = null,
    val weightKg: BigDecimal? = null,
    val volumeM3: BigDecimal? = null,
    val merchandiseValue: BigDecimal? = null,
    val cargoNotes: String? = null,

    val requiredVehicleType: VehicleType? = null,
    val requiredBodyType: BodyType? = null,
    val requiresTracker: Boolean = false,
    val requiresVerifiedDriver: Boolean = true,
    val driverNotes: String? = null,

    val freightValue: BigDecimal? = null,
    val negotiable: Boolean = false,
    val advance: BigDecimal? = null,
    val balance: BigDecimal? = null,
    val tollIncluded: Boolean = false,
    val paymentMethod: String? = null,

    val responsibleName: String? = null,
    val responsibleWhatsapp: String? = null,
    val responsibleEmail: String? = null,
    val responsibleJobTitle: String? = null,

    val additionalContacts: List<FreightAdditionalContactRequest> = emptyList()
)
