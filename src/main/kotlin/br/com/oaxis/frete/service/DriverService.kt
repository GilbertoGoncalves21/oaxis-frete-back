package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.dto.DriverRegisterRequest
import br.com.oaxis.frete.dto.DriverResponse
import br.com.oaxis.frete.dto.DriverUpdateRequest
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.repository.DriverRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

@Service
class DriverService(
    private val driverRepository: DriverRepository,
    private val emailService: EmailService,
    private val passwordEncoder: PasswordEncoder,
    private val verificationCodeService: VerificationCodeService
) {

    @Transactional(readOnly = true)
    fun getById(id: UUID): DriverResponse =
        driverRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }
            .toResponse()

    @Transactional
    fun register(request: DriverRegisterRequest): DriverResponse {
        if (request.password != request.confirmPassword)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match")
        if (driverRepository.existsByCpfAndDeletedAtIsNull(request.cpf))
            throw ResponseStatusException(HttpStatus.CONFLICT, "CPF already in use")
        if (driverRepository.existsByEmailAndDeletedAtIsNull(request.email))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")

        val driver = Driver(
            cpf = request.cpf,
            fullName = request.fullName,
            email = request.email,
            whatsapp = request.whatsapp,
            passwordHash = passwordEncoder.encode(request.password),
            status = DriverStatus.PENDING
        )
        val savedDriver = driverRepository.save(driver)
        val code = verificationCodeService.createEmailConfirmationForDriver(savedDriver)
        emailService.sendEmailConfirmation(
            to = savedDriver.email,
            displayName = savedDriver.fullName,
            entityId = savedDriver.id,
            code = code.code,
            idempotencyKey = code.id
        )
        return savedDriver.toResponse()
    }

    @Transactional
    fun update(id: UUID, request: DriverUpdateRequest): DriverResponse {
        val driver = driverRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }
        val email = requireNotBlank(request.email, "email")
        val fullName = requireNotBlank(request.fullName, "fullName")

        if (email != null && driver.email != email && driverRepository.existsByEmailAndDeletedAtIsNull(email))
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")

        fullName?.let { driver.fullName = it }
        email?.let { driver.email = it }
        request.whatsapp?.let { driver.whatsapp = it }
        return driverRepository.save(driver).toResponse()
    }

    @Transactional
    fun changePassword(id: UUID, request: ChangePasswordRequest) {
        if (request.newPassword != request.confirmPassword)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match")

        val driver = driverRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }

        if (!passwordEncoder.matches(request.currentPassword, driver.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect")

        driver.passwordHash = passwordEncoder.encode(request.newPassword)
        driverRepository.save(driver)
    }

    @Transactional
    fun cancelAccount(id: UUID) {
        val driver = driverRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Driver not found") }
        driver.deletedAt = LocalDateTime.now()
        driver.status = DriverStatus.CANCELLED
        driverRepository.save(driver)
    }

    fun Driver.toResponse() = DriverResponse(
        id = id.toString(),
        cpf = cpf,
        fullName = fullName,
        email = email,
        whatsapp = whatsapp,
        status = status.name,
        createdAt = createdAt?.toString()
    )

    private fun requireNotBlank(value: String?, fieldName: String): String? {
        if (value == null) return null
        if (value.isBlank()) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "$fieldName must not be blank")
        return value
    }
}
