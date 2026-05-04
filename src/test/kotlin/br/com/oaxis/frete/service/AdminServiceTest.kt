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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Optional
import java.util.UUID

class AdminServiceTest {

    private lateinit var carrierRepository: CarrierRepository
    private lateinit var carrierService: CarrierService
    private lateinit var driverRepository: DriverRepository
    private lateinit var driverService: DriverService
    private lateinit var service: AdminService

    @BeforeEach
    fun setUp() {
        carrierRepository = mock(CarrierRepository::class.java)
        carrierService = mock(CarrierService::class.java)
        driverRepository = mock(DriverRepository::class.java)
        driverService = mock(DriverService::class.java)
        service = AdminService(carrierRepository, carrierService, driverRepository, driverService)
    }

    private fun driver(
        id: UUID = UUID.randomUUID(),
        status: DriverStatus = DriverStatus.PENDING
    ) = Driver(
        id = id,
        cpf = "123.456.789-09",
        fullName = "Motorista",
        email = "m@oaxis.com",
        passwordHash = "hash",
        status = status
    )

    private fun carrier(
        id: UUID = UUID.randomUUID(),
        isAdmin: Boolean = false,
        status: CarrierStatus = CarrierStatus.ACTIVE
    ) = Carrier(
        id = id,
        cnpj = "12.345.678/0001-99",
        legalName = "Oaxis LTDA",
        email = "contato@oaxis.com",
        passwordHash = "hash",
        isAdmin = isAdmin,
        status = status
    )

    private fun driverResponse(d: Driver) = DriverResponse(
        id = d.id.toString(),
        cpf = d.cpf,
        fullName = d.fullName,
        email = d.email,
        whatsapp = d.whatsapp,
        status = d.status.name,
        createdAt = null
    )

    private fun carrierResponse(c: Carrier) = CarrierResponse(
        id = c.id.toString(),
        cnpj = c.cnpj,
        legalName = c.legalName,
        tradeName = c.tradeName,
        email = c.email,
        whatsapp = c.whatsapp,
        isAdmin = c.isAdmin,
        status = c.status.name,
        planId = null,
        planName = null,
        createdAt = null
    )

    @Test
    fun `approveDriver should update driver status to APPROVED`() {
        val d = driver(status = DriverStatus.PENDING)
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))
        `when`(driverRepository.save(d)).thenReturn(d)
        `when`(driverService.run { d.toResponse() }).thenReturn(driverResponse(d))

        service.approveDriver(d.id)

        assertEquals(DriverStatus.APPROVED, d.status)
    }

    @Test
    fun `approveDriver should throw NOT_FOUND when driver does not exist`() {
        val id = UUID.randomUUID()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) { service.approveDriver(id) }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `rejectDriver should update driver status to REJECTED`() {
        val d = driver(status = DriverStatus.PENDING)
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))
        `when`(driverRepository.save(d)).thenReturn(d)
        `when`(driverService.run { d.toResponse() }).thenReturn(driverResponse(d))

        service.rejectDriver(d.id)

        assertEquals(DriverStatus.REJECTED, d.status)
    }

    @Test
    fun `listCarriers should return page of carrier responses`() {
        val c = carrier()
        val pageable = PageRequest.of(0, 10)
        `when`(carrierRepository.findByIsAdminFalseAndDeletedAtIsNull(pageable))
            .thenReturn(PageImpl(listOf(c)))
        `when`(carrierService.run { c.toResponse() }).thenReturn(carrierResponse(c))

        val result = service.listCarriers(pageable)

        assertEquals(1, result.totalElements)
    }

    @Test
    fun `listDrivers should return page of driver responses`() {
        val d = driver()
        val pageable = PageRequest.of(0, 10)
        `when`(driverRepository.findByDeletedAtIsNull(pageable))
            .thenReturn(PageImpl(listOf(d)))
        `when`(driverService.run { d.toResponse() }).thenReturn(driverResponse(d))

        val result = service.listDrivers(pageable)

        assertEquals(1, result.totalElements)
    }

    @Test
    fun `updateCarrierStatus should throw NOT_FOUND when carrier does not exist`() {
        val id = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.updateCarrierStatus(id, CarrierStatus.SUSPENDED)
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `updateCarrierStatus should throw BAD_REQUEST when trying to change admin carrier status`() {
        val c = carrier(isAdmin = true)
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.updateCarrierStatus(c.id, CarrierStatus.SUSPENDED)
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `updateCarrierStatus should update non-admin carrier status`() {
        val c = carrier(isAdmin = false, status = CarrierStatus.ACTIVE)
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))
        `when`(carrierRepository.save(c)).thenReturn(c)
        `when`(carrierService.run { c.toResponse() }).thenReturn(carrierResponse(c))

        service.updateCarrierStatus(c.id, CarrierStatus.SUSPENDED)

        assertEquals(CarrierStatus.SUSPENDED, c.status)
    }

    @Test
    fun `updateCarrier should delegate to carrierService`() {
        val c = carrier()
        val request = CarrierUpdateRequest(legalName = "Nova Razão Social")
        val expectedResponse = carrierResponse(c)
        `when`(carrierService.update(c.id, request)).thenReturn(expectedResponse)

        val result = service.updateCarrier(c.id, request)

        assertEquals(expectedResponse, result)
    }
}


