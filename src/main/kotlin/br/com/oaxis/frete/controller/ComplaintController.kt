package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.ComplaintCreateRequest
import br.com.oaxis.frete.dto.ComplaintResponse
import br.com.oaxis.frete.entity.ComplaintRequesterType
import br.com.oaxis.frete.service.ComplaintService
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Complaints", description = "Fluxo de reclamacoes")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/complaints")
@PreAuthorize("hasRole('CARRIER') or hasRole('DRIVER')")
class ComplaintController(private val complaintService: ComplaintService) {

    @PostMapping
    fun create(
        authentication: Authentication,
        @Valid @RequestBody request: ComplaintCreateRequest
    ): ResponseEntity<ComplaintResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            complaintService.create(
                requesterType = requesterType(authentication),
                requesterId = UUID.fromString(authentication.name),
                request = request
            )
        )

    @GetMapping("/me")
    fun listMine(
        authentication: Authentication,
        @PageableDefault(size = 20) pageable: Pageable
    ): ResponseEntity<Page<ComplaintResponse>> =
        ResponseEntity.ok(
            complaintService.listMine(
                requesterType = requesterType(authentication),
                requesterId = UUID.fromString(authentication.name),
                pageable = pageable
            )
        )

    private fun requesterType(authentication: Authentication): ComplaintRequesterType =
        if (authentication.authorities.any { it.authority == "ROLE_DRIVER" }) {
            ComplaintRequesterType.DRIVER
        } else {
            ComplaintRequesterType.CARRIER
        }
}
