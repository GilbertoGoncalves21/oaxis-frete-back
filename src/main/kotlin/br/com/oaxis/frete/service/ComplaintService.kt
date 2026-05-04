package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ComplaintCreateRequest
import br.com.oaxis.frete.dto.ComplaintReplyRequest
import br.com.oaxis.frete.dto.ComplaintResponse
import br.com.oaxis.frete.entity.Complaint
import br.com.oaxis.frete.entity.ComplaintRequesterType
import br.com.oaxis.frete.entity.ComplaintStatus
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.ComplaintRepository
import br.com.oaxis.frete.repository.DriverRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

@Service
class ComplaintService(
    private val complaintRepository: ComplaintRepository,
    private val carrierRepository: CarrierRepository,
    private val driverRepository: DriverRepository
) {

    @Transactional
    fun create(
        requesterType: ComplaintRequesterType,
        requesterId: UUID,
        request: ComplaintCreateRequest
    ): ComplaintResponse {
        ensureRequesterExists(requesterType, requesterId)

        val complaint = Complaint(
            requesterType = requesterType,
            requesterId = requesterId,
            category = request.category,
            subject = request.subject.trim(),
            message = request.message.trim()
        )

        return complaintRepository.save(complaint).toResponse()
    }

    @Transactional(readOnly = true)
    fun listAll(pageable: Pageable): Page<ComplaintResponse> =
        complaintRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map { complaint -> complaint.toResponse() }

    @Transactional(readOnly = true)
    fun listMine(
        requesterType: ComplaintRequesterType,
        requesterId: UUID,
        pageable: Pageable
    ): Page<ComplaintResponse> =
        complaintRepository.findByRequesterTypeAndRequesterIdOrderByCreatedAtDesc(requesterType, requesterId, pageable)
            .map { complaint -> complaint.toResponse() }

    @Transactional
    fun reply(id: UUID, adminId: UUID, request: ComplaintReplyRequest): ComplaintResponse {
        val response = request.response.trim()
        if (response.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Response must not be blank")
        }

        val admin = carrierRepository.findByIdAndDeletedAtIsNull(adminId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Admin not found") }

        if (!admin.isAdmin) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins can reply to complaints")
        }

        val complaint = complaintRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint not found") }

        complaint.adminResponse = response
        complaint.status = ComplaintStatus.ANSWERED
        complaint.answeredAt = LocalDateTime.now()
        complaint.answeredBy = admin

        return complaintRepository.save(complaint).toResponse()
    }

    private fun ensureRequesterExists(requesterType: ComplaintRequesterType, requesterId: UUID) {
        when (requesterType) {
            ComplaintRequesterType.CARRIER -> carrierRepository.findByIdAndDeletedAtIsNull(requesterId)
                .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }
            ComplaintRequesterType.DRIVER -> driverRepository.findByIdAndDeletedAtIsNull(requesterId)
                .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }
        }
    }

    private fun Complaint.toResponse(): ComplaintResponse {
        val requester = requesterSnapshot(requesterType, requesterId)

        return ComplaintResponse(
            id = id.toString(),
            category = category.name,
            requesterType = requesterType.name,
            requesterId = requesterId.toString(),
            requesterName = requester.name,
            requesterDocument = requester.document,
            requesterEmail = requester.email,
            subject = subject,
            message = message,
            status = status.name,
            adminResponse = adminResponse,
            answeredAt = answeredAt?.toString(),
            answeredByName = answeredBy?.let { it.tradeName ?: it.legalName },
            createdAt = createdAt?.toString(),
            updatedAt = updatedAt?.toString()
        )
    }

    private fun requesterSnapshot(type: ComplaintRequesterType, id: UUID): RequesterSnapshot =
        when (type) {
            ComplaintRequesterType.CARRIER -> carrierRepository.findById(id)
                .map { carrier ->
                    RequesterSnapshot(
                        name = carrier.tradeName ?: carrier.legalName,
                        document = carrier.cnpj,
                        email = carrier.email
                    )
                }
                .orElse(RequesterSnapshot(name = "Transportadora removida", document = null, email = null))
            ComplaintRequesterType.DRIVER -> driverRepository.findById(id)
                .map { driver ->
                    RequesterSnapshot(
                        name = driver.fullName,
                        document = driver.cpf,
                        email = driver.email
                    )
                }
                .orElse(RequesterSnapshot(name = "Motorista removido", document = null, email = null))
        }

    private data class RequesterSnapshot(
        val name: String,
        val document: String?,
        val email: String?
    )
}
