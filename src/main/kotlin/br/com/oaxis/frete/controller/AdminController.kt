package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.CarrierResponse
import br.com.oaxis.frete.dto.CarrierStatusUpdateRequest
import br.com.oaxis.frete.dto.CarrierUpdateRequest
import br.com.oaxis.frete.dto.ComplaintReplyRequest
import br.com.oaxis.frete.dto.ComplaintResponse
import br.com.oaxis.frete.dto.DriverResponse
import br.com.oaxis.frete.dto.DriverStatusUpdateRequest
import br.com.oaxis.frete.service.AdminService
import br.com.oaxis.frete.service.ComplaintService
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Admin", description = "Backoffice administration endpoints")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
class AdminController(
    private val adminService: AdminService,
    private val complaintService: ComplaintService
) {

    @PatchMapping("/drivers/{id}/approve")
    fun approveDriver(@PathVariable id: UUID): ResponseEntity<DriverResponse> =
        ResponseEntity.ok(adminService.approveDriver(id))

    @GetMapping("/carriers")
    fun listCarriers(@PageableDefault(size = 20) pageable: Pageable): ResponseEntity<Page<CarrierResponse>> =
        ResponseEntity.ok(adminService.listCarriers(pageable))

    @GetMapping("/drivers")
    fun listDrivers(@PageableDefault(size = 20) pageable: Pageable): ResponseEntity<Page<DriverResponse>> =
        ResponseEntity.ok(adminService.listDrivers(pageable))

    @GetMapping("/complaints")
    fun listComplaints(@PageableDefault(size = 20) pageable: Pageable): ResponseEntity<Page<ComplaintResponse>> =
        ResponseEntity.ok(complaintService.listAll(pageable))

    @PatchMapping("/drivers/{id}/reject")
    fun rejectDriver(@PathVariable id: UUID): ResponseEntity<DriverResponse> =
        ResponseEntity.ok(adminService.rejectDriver(id))

    @PutMapping("/carriers/{id}")
    fun updateCarrier(
        @PathVariable id: UUID,
        @Valid @RequestBody request: CarrierUpdateRequest
    ): ResponseEntity<CarrierResponse> =
        ResponseEntity.ok(adminService.updateCarrier(id, request))

    @PatchMapping("/carriers/{id}/status")
    fun updateCarrierStatus(
        @PathVariable id: UUID,
        @RequestBody request: CarrierStatusUpdateRequest
    ): ResponseEntity<CarrierResponse> =
        ResponseEntity.ok(adminService.updateCarrierStatus(id, request.status))

    @PatchMapping("/drivers/{id}/status")
    fun updateDriverStatus(
        @PathVariable id: UUID,
        @RequestBody request: DriverStatusUpdateRequest
    ): ResponseEntity<DriverResponse> =
        ResponseEntity.ok(adminService.updateDriverStatus(id, request.status))

    @PatchMapping("/complaints/{id}/reply")
    fun replyComplaint(
        authentication: Authentication,
        @PathVariable id: UUID,
        @Valid @RequestBody request: ComplaintReplyRequest
    ): ResponseEntity<ComplaintResponse> =
        ResponseEntity.ok(complaintService.reply(id, UUID.fromString(authentication.name), request))
}
