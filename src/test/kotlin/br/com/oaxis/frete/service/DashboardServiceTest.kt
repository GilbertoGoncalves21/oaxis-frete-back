package br.com.oaxis.frete.service

import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.entity.Freight
import br.com.oaxis.frete.entity.FreightStatus
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import br.com.oaxis.frete.repository.FreightDriverRepository
import br.com.oaxis.frete.repository.FreightRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.util.UUID

class DashboardServiceTest {

    private lateinit var carrierRepository: CarrierRepository
    private lateinit var driverRepository: DriverRepository
    private lateinit var freightRepository: FreightRepository
    private lateinit var freightDriverRepository: FreightDriverRepository
    private lateinit var carrierService: CarrierService
    private lateinit var driverService: DriverService
    private lateinit var freightService: FreightService
    private lateinit var service: DashboardService

    private val carrierId: UUID = UUID.randomUUID()

    private fun carrier() = Carrier(
        id = UUID.randomUUID(),
        cnpj = "12.345.678/0001-99",
        legalName = "Oaxis",
        email = "contato@oaxis.com",
        passwordHash = "hash"
    )

    private fun driver() = Driver(
        id = UUID.randomUUID(),
        cpf = "123.456.789-09",
        fullName = "Motorista",
        email = "m@oaxis.com",
        passwordHash = "hash"
    )

    @BeforeEach
    fun setUp() {
        carrierRepository = mock(CarrierRepository::class.java)
        driverRepository = mock(DriverRepository::class.java)
        freightRepository = mock(FreightRepository::class.java)
        freightDriverRepository = mock(FreightDriverRepository::class.java)
        carrierService = mock(CarrierService::class.java)
        driverService = mock(DriverService::class.java)
        freightService = mock(FreightService::class.java)
        service = DashboardService(
            carrierRepository, driverRepository, freightRepository,
            freightDriverRepository, carrierService, driverService, freightService
        )
    }

    @Test
    fun `getAdminDashboard should return correct counts`() {
        `when`(carrierRepository.countByIsAdminFalseAndDeletedAtIsNull()).thenReturn(5L)
        `when`(driverRepository.countByDeletedAtIsNull()).thenReturn(10L)
        `when`(freightRepository.countByDeletedAtIsNull()).thenReturn(20L)
        `when`(freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue)).thenReturn(3L)
        `when`(freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.COMPLETED.databaseValue)).thenReturn(8L)
        `when`(carrierRepository.findTop5ByIsAdminFalseAndDeletedAtIsNullOrderByCreatedAtDesc()).thenReturn(emptyList())
        `when`(driverRepository.findTop5ByDeletedAtIsNullOrderByCreatedAtDesc()).thenReturn(emptyList())
        `when`(freightRepository.findTop5ByDeletedAtIsNullOrderByCreatedAtDesc()).thenReturn(emptyList())

        val result = service.getAdminDashboard()

        assertEquals(5L, result.totalCarriers)
        assertEquals(10L, result.totalDrivers)
        assertEquals(20L, result.totalFreights)
        assertEquals(3L, result.activeFreights)
        assertEquals(8L, result.completedFreights)
    }

    @Test
    fun `getCarrierDashboard should return carrier statistics`() {
        `when`(freightRepository.countByCarrier_IdAndDeletedAtIsNull(carrierId)).thenReturn(4L)
        `when`(freightRepository.countByCarrierIdAndStatusValueAndDeletedAtIsNull(carrierId, FreightStatus.PUBLISHED.databaseValue)).thenReturn(2L)
        `when`(freightRepository.countByCarrierIdAndStatusValueAndDeletedAtIsNull(carrierId, FreightStatus.COMPLETED.databaseValue)).thenReturn(1L)
        `when`(freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue)).thenReturn(15L)
        `when`(freightRepository.findTop5ByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId)).thenReturn(emptyList())

        val result = service.getCarrierDashboard(carrierId)

        assertEquals(4L, result.myFreights)
        assertEquals(2L, result.myActiveFreights)
        assertEquals(1L, result.myCompletedFreights)
        assertEquals(15L, result.totalPlatformFreights)
    }

    @Test
    fun `getDriverDashboard should return driver statistics`() {
        val driverId = UUID.randomUUID()
        `when`(freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue)).thenReturn(7L)
        `when`(freightDriverRepository.countByDriver_Id(driverId)).thenReturn(3L)
        `when`(freightDriverRepository.findTop5ByDriver_IdOrderByCreatedAtDesc(driverId)).thenReturn(emptyList())

        val result = service.getDriverDashboard(driverId)

        assertEquals(7L, result.availableFreights)
        assertEquals(3L, result.myAssignedFreights)
    }
}

