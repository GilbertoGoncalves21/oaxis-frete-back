package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.CarrierRegisterRequest
import br.com.oaxis.frete.dto.CarrierResponse
import br.com.oaxis.frete.dto.CarrierUpdateRequest
import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.repository.CarrierRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

@Service
class CarrierService(
    private val carrierRepository: CarrierRepository,
    private val emailService: EmailService,
    private val passwordEncoder: PasswordEncoder,
    private val verificationCodeService: VerificationCodeService
) {

    @Transactional(readOnly = true)
    fun getById(id: UUID): CarrierResponse =
        carrierRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }
            .toResponse()

    @Transactional
    fun register(request: CarrierRegisterRequest): CarrierResponse {
        if (request.password != request.confirmPassword)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match")
        if (carrierRepository.existsByEmailAndDeletedAtIsNull(request.email))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")
        if (carrierRepository.existsByCnpjAndDeletedAtIsNull(request.cnpj))
            throw ResponseStatusException(HttpStatus.CONFLICT, "CNPJ already in use")

        val carrier = Carrier(
            cnpj = request.cnpj,
            legalName = request.legalName,
            tradeName = request.tradeName,
            email = request.email,
            whatsapp = request.whatsapp,
            passwordHash = passwordEncoder.encode(request.password),
            status = CarrierStatus.AWAITING_CONFIRMATION
        )
        val savedCarrier = carrierRepository.save(carrier)
        val code = verificationCodeService.createEmailConfirmationForCarrier(savedCarrier)
        emailService.sendEmailConfirmation(
            to = savedCarrier.email,
            displayName = savedCarrier.tradeName ?: savedCarrier.legalName,
            entityId = savedCarrier.id,
            code = code.code,
            idempotencyKey = code.id
        )
        return savedCarrier.toResponse()
    }

    @Transactional
    fun update(id: UUID, request: CarrierUpdateRequest): CarrierResponse {
        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }
        val email = requireNotBlank(request.email, "email")
        val legalName = requireNotBlank(request.legalName, "legalName")

        if (email != null && carrier.email != email && carrierRepository.existsByEmailAndDeletedAtIsNull(email))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")

        legalName?.let { carrier.legalName = it }
        request.tradeName?.let { carrier.tradeName = it }
        email?.let { carrier.email = it }
        request.whatsapp?.let { carrier.whatsapp = it }
        return carrierRepository.save(carrier).toResponse()
    }

    @Transactional
    fun changePassword(id: UUID, request: ChangePasswordRequest) {
        if (request.newPassword != request.confirmPassword)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match")

        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }

        if (!passwordEncoder.matches(request.currentPassword, carrier.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect")

        carrier.passwordHash = passwordEncoder.encode(request.newPassword)
        carrierRepository.save(carrier)
    }

    @Transactional
    fun cancelAccount(id: UUID) {
        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }
        carrier.deletedAt = LocalDateTime.now()
        carrier.status = CarrierStatus.INACTIVE
        carrierRepository.save(carrier)
    }

    fun Carrier.toResponse() = CarrierResponse(
        id = id.toString(),
        cnpj = cnpj,
        legalName = legalName,
        tradeName = tradeName,
        email = email,
        whatsapp = whatsapp,
        isAdmin = isAdmin,
        status = status.name,
        planId = plan?.id?.toString(),
        planName = plan?.name,
        createdAt = createdAt?.toString()
    )

    private fun requireNotBlank(value: String?, fieldName: String): String? {
        if (value == null) return null
        if (value.isBlank()) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "$fieldName must not be blank")
        return value
    }
}
