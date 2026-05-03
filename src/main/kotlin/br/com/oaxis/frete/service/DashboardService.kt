package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.*
import br.com.oaxis.frete.entity.FreightStatus
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import br.com.oaxis.frete.repository.FreightDriverRepository
import br.com.oaxis.frete.repository.FreightRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class DashboardService(
    private val carrierRepository: CarrierRepository,
    private val driverRepository: DriverRepository,
    private val freightRepository: FreightRepository,
    private val freightDriverRepository: FreightDriverRepository,
    private val carrierService: CarrierService,
    private val driverService: DriverService,
    private val freightService: FreightService
) {

    @Transactional(readOnly = true)
    fun getAdminDashboard(): AdminDashboardResponse {
        val recentCarriers = carrierRepository.findTop5ByIsAdminFalseAndDeletedAtIsNullOrderByCreatedAtDesc()
            .map { with(carrierService) { it.toResponse() } }
        val recentDrivers = driverRepository.findTop5ByDeletedAtIsNullOrderByCreatedAtDesc()
            .map { with(driverService) { it.toResponse() } }
        val recentFreights = freightRepository.findTop5ByDeletedAtIsNullOrderByCreatedAtDesc()
            .map { freightService.toSummaryResponse(it) }

        return AdminDashboardResponse(
            totalCarriers = carrierRepository.countByIsAdminFalseAndDeletedAtIsNull(),
            totalDrivers = driverRepository.countByDeletedAtIsNull(),
            totalFreights = freightRepository.countByDeletedAtIsNull(),
            activeFreights = freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue),
            completedFreights = freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.COMPLETED.databaseValue),
            recentCarriers = recentCarriers,
            recentDrivers = recentDrivers,
            recentFreights = recentFreights
        )
    }

    @Transactional(readOnly = true)
    fun getCarrierDashboard(carrierId: UUID): CarrierDashboardResponse {
        val recentFreights = freightRepository.findTop5ByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId)
            .map { freightService.toSummaryResponse(it) }

        return CarrierDashboardResponse(
            myFreights = freightRepository.countByCarrier_IdAndDeletedAtIsNull(carrierId),
            myActiveFreights = freightRepository.countByCarrierIdAndStatusValueAndDeletedAtIsNull(carrierId, FreightStatus.PUBLISHED.databaseValue),
            myCompletedFreights = freightRepository.countByCarrierIdAndStatusValueAndDeletedAtIsNull(carrierId, FreightStatus.COMPLETED.databaseValue),
            totalPlatformFreights = freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue),
            recentFreights = recentFreights
        )
    }

    @Transactional(readOnly = true)
    fun getDriverDashboard(driverId: UUID): DriverDashboardResponse {
        val recentFreights = freightDriverRepository.findTop5ByDriver_IdOrderByCreatedAtDesc(driverId)
            .map { freightService.toSummaryResponse(it.freight) }

        return DriverDashboardResponse(
            availableFreights = freightRepository.countByStatusValueAndDeletedAtIsNull(FreightStatus.PUBLISHED.databaseValue),
            myAssignedFreights = freightDriverRepository.countByDriver_Id(driverId),
            recentFreights = recentFreights
        )
    }
}
