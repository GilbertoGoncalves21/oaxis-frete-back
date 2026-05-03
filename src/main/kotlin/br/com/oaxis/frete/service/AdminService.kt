package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.CarrierResponse
import br.com.oaxis.frete.dto.CarrierUpdateRequest
import br.com.oaxis.frete.dto.DriverResponse
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class AdminService(
    private val carrierRepository: CarrierRepository,
    private val carrierService: CarrierService,
    private val driverRepository: DriverRepository,
    private val driverService: DriverService
) {

    @Transactional
    fun approveDriver(id: UUID): DriverResponse =
        updateDriverStatus(id, DriverStatus.APPROVED)

    @Transactional(readOnly = true)
    fun listCarriers(pageable: Pageable): Page<CarrierResponse> =
        carrierRepository.findByIsAdminFalseAndDeletedAtIsNull(pageable)
            .map { carrier -> carrier.toCarrierResponse() }

    @Transactional(readOnly = true)
    fun listDrivers(pageable: Pageable): Page<DriverResponse> =
        driverRepository.findByDeletedAtIsNull(pageable)
            .map { driver -> driver.toDriverResponse() }

    @Transactional
    fun rejectDriver(id: UUID): DriverResponse =
        updateDriverStatus(id, DriverStatus.REJECTED)

    @Transactional
    fun updateCarrier(id: UUID, request: CarrierUpdateRequest): CarrierResponse =
        carrierService.update(id, request)

    @Transactional
    fun updateCarrierStatus(id: UUID, status: CarrierStatus): CarrierResponse {
        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }

        if (carrier.isAdmin) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin carrier status cannot be changed")
        }

        carrier.status = status
        return carrierRepository.save(carrier).toCarrierResponse()
    }

    @Transactional
    fun updateDriverStatus(id: UUID, status: DriverStatus): DriverResponse {
        val driver = driverRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }

        driver.status = status
        return driverRepository.save(driver).toDriverResponse()
    }

    private fun Carrier.toCarrierResponse(): CarrierResponse =
        with(carrierService) { this@toCarrierResponse.toResponse() }

    private fun Driver.toDriverResponse(): DriverResponse =
        with(driverService) { this@toDriverResponse.toResponse() }
}
