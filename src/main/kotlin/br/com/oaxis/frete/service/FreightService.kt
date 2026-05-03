package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.*
import br.com.oaxis.frete.entity.*
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import br.com.oaxis.frete.repository.FreightDriverRepository
import br.com.oaxis.frete.repository.FreightRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
class FreightService(
    private val freightRepository: FreightRepository,
    private val carrierRepository: CarrierRepository,
    private val driverRepository: DriverRepository,
    private val freightDriverRepository: FreightDriverRepository
) {

    @Transactional(readOnly = true)
    fun listPublished(pageable: Pageable, currentDriverId: UUID? = null): Page<FreightSummaryResponse> =
        freightRepository.findByStatusValueInAndDeletedAtIsNull(
            listOf(FreightStatus.PUBLISHED.databaseValue),
            pageable
        ).map { it.toSummary(currentDriverId) }

    @Transactional(readOnly = true)
    fun listAll(pageable: Pageable): Page<FreightSummaryResponse> =
        freightRepository.findByDeletedAtIsNullOrderByCreatedAtDesc(pageable).map { it.toSummary() }

    @Transactional(readOnly = true)
    fun listVisibleToCarrier(carrierId: UUID, pageable: Pageable): Page<FreightSummaryResponse> =
        freightRepository.findVisibleToCarrierOrderByCreatedAtDesc(
            carrierId,
            listOf(FreightStatus.PUBLISHED.databaseValue, FreightStatus.ACCEPTED.databaseValue),
            pageable
        ).map { it.toSummary() }

    @Transactional(readOnly = true)
    fun listByCarrier(carrierId: UUID, pageable: Pageable): Page<FreightSummaryResponse> =
        freightRepository.findByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId, pageable).map { it.toSummary() }

    @Transactional(readOnly = true)
    fun listByDriver(driverId: UUID, pageable: Pageable): Page<FreightSummaryResponse> =
        freightDriverRepository.findByDriver_IdOrderByCreatedAtDesc(driverId, pageable)
            .map { it.freight.toSummary(driverId) }

    @Transactional(readOnly = true)
    fun getById(id: UUID, currentDriverId: UUID? = null): FreightResponse =
        freightRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Freight not found") }
            .toResponse(currentDriverId)

    @Transactional
    fun create(carrierId: UUID, request: FreightRequest): FreightResponse {
        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(carrierId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }

        val freight = Freight(
            code = generateUniqueCode(),
            carrier = carrier,
            originLocation = request.originLocation,
            pickupAddress = request.pickupAddress,
            destinationLocation = request.destinationLocation,
            deliveryAddress = request.deliveryAddress,
            pickupDate = request.pickupDate,
            pickupTime = request.pickupTime,
            deliveryDate = request.deliveryDate,
            deliveryTime = request.deliveryTime,
            cargoType = request.cargoType,
            cargoDescription = request.cargoDescription,
            weightKg = request.weightKg,
            volumeM3 = request.volumeM3,
            merchandiseValue = request.merchandiseValue,
            cargoNotes = request.cargoNotes,
            requiredVehicleType = request.requiredVehicleType,
            requiredBodyType = request.requiredBodyType,
            requiresTracker = request.requiresTracker,
            requiresVerifiedDriver = true,
            driverNotes = request.driverNotes,
            freightValue = request.freightValue,
            negotiable = request.negotiable,
            advance = request.advance,
            balance = request.balance,
            tollIncluded = request.tollIncluded,
            paymentMethod = request.paymentMethod,
            responsibleName = request.responsibleName,
            responsibleWhatsapp = request.responsibleWhatsapp,
            responsibleEmail = request.responsibleEmail,
            responsibleJobTitle = request.responsibleJobTitle
        )
        request.additionalContacts.forEach { c ->
            freight.additionalContacts.add(
                FreightAdditionalContact(freight = freight, name = c.name, whatsapp = c.whatsapp, email = c.email, jobTitle = c.jobTitle)
            )
        }
        return freightRepository.save(freight).toResponse()
    }

    @Transactional
    fun update(carrierId: UUID, freightId: UUID, request: FreightRequest): FreightResponse {
        val freight = getOwnedFreight(carrierId, freightId)
        if (freight.status !in listOf(FreightStatus.DRAFT, FreightStatus.PUBLISHED))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot edit a freight in status ${freight.status}")

        freight.apply {
            originLocation = request.originLocation
            pickupAddress = request.pickupAddress
            destinationLocation = request.destinationLocation
            deliveryAddress = request.deliveryAddress
            pickupDate = request.pickupDate
            pickupTime = request.pickupTime
            deliveryDate = request.deliveryDate
            deliveryTime = request.deliveryTime
            cargoType = request.cargoType
            cargoDescription = request.cargoDescription
            weightKg = request.weightKg
            volumeM3 = request.volumeM3
            merchandiseValue = request.merchandiseValue
            cargoNotes = request.cargoNotes
            requiredVehicleType = request.requiredVehicleType
            requiredBodyType = request.requiredBodyType
            requiresTracker = request.requiresTracker
            requiresVerifiedDriver = true
            driverNotes = request.driverNotes
            freightValue = request.freightValue
            negotiable = request.negotiable
            advance = request.advance
            balance = request.balance
            tollIncluded = request.tollIncluded
            paymentMethod = request.paymentMethod
            responsibleName = request.responsibleName
            responsibleWhatsapp = request.responsibleWhatsapp
            responsibleEmail = request.responsibleEmail
            responsibleJobTitle = request.responsibleJobTitle
        }
        freight.additionalContacts.clear()
        request.additionalContacts.forEach { c ->
            freight.additionalContacts.add(
                FreightAdditionalContact(freight = freight, name = c.name, whatsapp = c.whatsapp, email = c.email, jobTitle = c.jobTitle)
            )
        }
        return freightRepository.save(freight).toResponse()
    }

    @Transactional
    fun publish(carrierId: UUID, freightId: UUID): FreightResponse {
        val freight = getOwnedFreight(carrierId, freightId)
        if (freight.status != FreightStatus.DRAFT)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Only drafts can be published")
        freight.status = FreightStatus.PUBLISHED
        freight.publishedAt = LocalDateTime.now()
        return freightRepository.save(freight).toResponse()
    }

    @Transactional
    fun cancel(carrierId: UUID, freightId: UUID): FreightResponse {
        val freight = getOwnedFreight(carrierId, freightId)
        if (freight.status == FreightStatus.COMPLETED || freight.status == FreightStatus.CANCELLED)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot cancel a freight in status ${freight.status}")
        freight.status = FreightStatus.CANCELLED
        return freightRepository.save(freight).toResponse()
    }

    @Transactional
    fun updateStatusByCarrier(carrierId: UUID, freightId: UUID, request: FreightStatusUpdateRequest): FreightResponse {
        val freight = getOwnedFreight(carrierId, freightId)
        val status = request.status
        if (status !in MANAGEABLE_FREIGHT_STATUSES)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported freight status")
        if (freight.status == FreightStatus.CANCELLED)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot change a cancelled freight")
        if (freight.status == FreightStatus.COMPLETED && status != FreightStatus.COMPLETED)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot reopen a completed freight")

        if (status == FreightStatus.ACCEPTED) {
            return assignDriverByCarrier(carrierId, freightId, request.driverCpf)
        }

        if (status == FreightStatus.PUBLISHED) {
            freight.drivers.clear()
        }

        if (status == FreightStatus.COMPLETED) {
            freight.complete()
        } else {
            freight.status = status
        }
        if (freight.publishedAt == null) {
            freight.publishedAt = LocalDateTime.now()
        }

        return freightRepository.save(freight).toResponse()
    }

    @Transactional
    fun updateStatusByDriver(driverId: UUID, freightId: UUID, status: FreightStatus): FreightResponse {
        if (status != FreightStatus.COMPLETED)
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Drivers can only complete assigned freights")

        val freight = freightRepository.findByIdAndDeletedAtIsNull(freightId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Freight not found") }
        if (!freightDriverRepository.existsByFreight_IdAndDriver_Id(freightId, driverId))
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Driver is not assigned to this freight")
        if (freight.status == FreightStatus.CANCELLED)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot complete a cancelled freight")

        freight.complete()
        return freightRepository.save(freight).toResponse(driverId)
    }

    @Transactional
    fun assignDriverByCarrier(carrierId: UUID, freightId: UUID, driverCpf: String?): FreightResponse {
        val freight = getOwnedFreight(carrierId, freightId)
        if (freight.status == FreightStatus.CANCELLED || freight.status == FreightStatus.COMPLETED)
            throw ResponseStatusException(HttpStatus.CONFLICT, "Cannot assign driver to a freight in status ${freight.status}")

        val cpf = normalizeCpf(driverCpf)
        val driver = driverRepository.findByCpfDigitsAndDeletedAtIsNull(cpf)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }
        if (freightDriverRepository.existsByFreight_IdAndDriver_Id(freightId, driver.id)) {
            return freight.toResponse()
        }
        if (freightDriverRepository.existsUnfinishedFreightByDriverId(driver.id))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Driver already has an unfinished assigned freight")

        freight.drivers.clear()
        freight.drivers.add(FreightDriver(freight = freight, driver = driver))
        freight.status = FreightStatus.ACCEPTED
        if (freight.publishedAt == null) {
            freight.publishedAt = LocalDateTime.now()
        }

        return freightRepository.save(freight).toResponse()
    }

    private fun getOwnedFreight(carrierId: UUID, freightId: UUID): Freight {
        val freight = freightRepository.findByIdAndDeletedAtIsNull(freightId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Freight not found") }
        if (freight.carrier.id != carrierId)
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        return freight
    }

    private fun normalizeCpf(cpf: String?): String {
        val digits = cpf?.filter { it.isDigit() }.orEmpty()
        if (digits.length != CPF_DIGITS)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Driver CPF is required")
        return digits
    }

    fun toSummaryResponse(freight: Freight): FreightSummaryResponse = freight.toSummary()

    private fun generateUniqueCode(): String {
        val date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        var code: String
        do { code = "FRT-$date-${UUID.randomUUID().toString().take(8).uppercase()}" }
        while (freightRepository.existsByCode(code))
        return code
    }

    private fun Freight.toSummary(currentDriverId: UUID? = null) = FreightSummaryResponse(
        id = id.toString(),
        code = code,
        carrierId = carrier.id.toString(),
        originLocation = originLocation,
        destinationLocation = destinationLocation,
        pickupDate = pickupDate?.toString(),
        deliveryDate = deliveryDate?.toString(),
        cargoType = cargoType,
        requiredVehicleType = requiredVehicleType?.name,
        freightValue = freightValue,
        negotiable = negotiable,
        status = status.name,
        carrierName = carrier.tradeName ?: carrier.legalName,
        responsibleWhatsapp = responsibleWhatsapp,
        publishedAt = publishedAt?.toString(),
        completedAt = completedAt?.toString(),
        currentDriverAssigned = isAssignedToDriver(id, currentDriverId)
    )

    private fun Freight.toResponse(currentDriverId: UUID? = null) = FreightResponse(
        id = id.toString(),
        code = code,
        carrierId = carrier.id.toString(),
        carrierName = carrier.tradeName ?: carrier.legalName,
        originLocation = originLocation,
        pickupAddress = pickupAddress,
        destinationLocation = destinationLocation,
        deliveryAddress = deliveryAddress,
        pickupDate = pickupDate?.toString(),
        pickupTime = pickupTime?.toString(),
        deliveryDate = deliveryDate?.toString(),
        deliveryTime = deliveryTime?.toString(),
        cargoType = cargoType,
        cargoDescription = cargoDescription,
        weightKg = weightKg,
        volumeM3 = volumeM3,
        merchandiseValue = merchandiseValue,
        cargoNotes = cargoNotes,
        requiredVehicleType = requiredVehicleType?.name,
        requiredBodyType = requiredBodyType?.name,
        requiresTracker = requiresTracker,
        requiresVerifiedDriver = requiresVerifiedDriver,
        driverNotes = driverNotes,
        freightValue = freightValue,
        negotiable = negotiable,
        advance = advance,
        balance = balance,
        tollIncluded = tollIncluded,
        paymentMethod = paymentMethod,
        responsibleName = responsibleName,
        responsibleWhatsapp = responsibleWhatsapp,
        responsibleEmail = responsibleEmail,
        responsibleJobTitle = responsibleJobTitle,
        status = status.name,
        publishedAt = publishedAt?.toString(),
        completedAt = completedAt?.toString(),
        currentDriverAssigned = isAssignedToDriver(id, currentDriverId),
        additionalContacts = additionalContacts.map {
            FreightAdditionalContactResponse(id = it.id.toString(), name = it.name, whatsapp = it.whatsapp, email = it.email, jobTitle = it.jobTitle)
        },
        createdAt = createdAt?.toString(),
        updatedAt = updatedAt?.toString()
    )

    private fun isAssignedToDriver(freightId: UUID, currentDriverId: UUID?): Boolean =
        currentDriverId?.let { freightDriverRepository.existsByFreight_IdAndDriver_Id(freightId, it) } ?: false

    private fun Freight.complete() {
        status = FreightStatus.COMPLETED
        if (completedAt == null) {
            completedAt = LocalDateTime.now()
        }
    }

    companion object {
        private const val CPF_DIGITS = 11
        private val MANAGEABLE_FREIGHT_STATUSES = setOf(
            FreightStatus.PUBLISHED,
            FreightStatus.ACCEPTED,
            FreightStatus.COMPLETED
        )
    }
}
