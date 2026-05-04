package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.CarrierRegisterRequest
import br.com.oaxis.frete.dto.CarrierUpdateRequest
import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.VerificationCode
import br.com.oaxis.frete.repository.CarrierRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.server.ResponseStatusException
import java.util.Optional
import java.util.UUID

class CarrierServiceTest {

    private lateinit var carrierRepository: CarrierRepository
    private lateinit var emailService: EmailService
    private lateinit var passwordEncoder: PasswordEncoder
    private lateinit var verificationCodeService: VerificationCodeService
    private lateinit var service: CarrierService

    @BeforeEach
    fun setUp() {
        carrierRepository = mock(CarrierRepository::class.java)
        emailService = mock(EmailService::class.java)
        passwordEncoder = mock(PasswordEncoder::class.java)
        verificationCodeService = mock(VerificationCodeService::class.java)
        service = CarrierService(carrierRepository, emailService, passwordEncoder, verificationCodeService)
    }

    private fun carrier(
        id: UUID = UUID.randomUUID(),
        email: String = "contato@oaxis.com",
        status: CarrierStatus = CarrierStatus.ACTIVE
    ) = Carrier(
        id = id,
        cnpj = "12.345.678/0001-99",
        legalName = "Oaxis LTDA",
        tradeName = "Oaxis",
        email = email,
        passwordHash = "hash",
        status = status
    )

    @Test
    fun `getById should return carrier response when found`() {
        val c = carrier()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))

        val result = service.getById(c.id)

        assertEquals(c.id.toString(), result.id)
        assertEquals(c.email, result.email)
    }

    @Test
    fun `getById should throw NOT_FOUND when carrier does not exist`() {
        val id = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) { service.getById(id) }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `register should throw BAD_REQUEST when passwords do not match`() {
        val request = CarrierRegisterRequest(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "a@a.com",
            password = "pass1",
            confirmPassword = "pass2"
        )

        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `register should throw CONFLICT when email already in use`() {
        val request = CarrierRegisterRequest(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "dup@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        `when`(carrierRepository.existsByEmailAndDeletedAtIsNull("dup@a.com")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `register should throw CONFLICT when cnpj already in use`() {
        val request = CarrierRegisterRequest(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "new@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        `when`(carrierRepository.existsByEmailAndDeletedAtIsNull("new@a.com")).thenReturn(false)
        `when`(carrierRepository.existsByCnpjAndDeletedAtIsNull("12.345.678/0001-99")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `register should save carrier and send email confirmation`() {
        val request = CarrierRegisterRequest(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "new@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        val savedCarrier = carrier(email = "new@a.com", status = CarrierStatus.AWAITING_CONFIRMATION)
        val code = VerificationCode(
            entityType = "TRANSPORTADORA",
            entityId = savedCarrier.id,
            code = "ABC123",
            purpose = br.com.oaxis.frete.entity.CodePurpose.EMAIL_CONFIRMATION,
            expiresAt = java.time.LocalDateTime.now().plusHours(24)
        )
        `when`(carrierRepository.existsByEmailAndDeletedAtIsNull("new@a.com")).thenReturn(false)
        `when`(carrierRepository.existsByCnpjAndDeletedAtIsNull("12.345.678/0001-99")).thenReturn(false)
        `when`(passwordEncoder.encode("pass")).thenReturn("hashed")
        `when`(carrierRepository.save(any(Carrier::class.java))).thenReturn(savedCarrier)
        `when`(verificationCodeService.createEmailConfirmationForCarrier(savedCarrier)).thenReturn(code)

        val result = service.register(request)

        assertNotNull(result)
        verify(emailService).sendEmailConfirmation(
            to = savedCarrier.email,
            displayName = savedCarrier.tradeName ?: savedCarrier.legalName,
            entityId = savedCarrier.id,
            code = code.code,
            idempotencyKey = code.id
        )
    }

    @Test
    fun `update should throw NOT_FOUND when carrier does not exist`() {
        val id = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.update(id, CarrierUpdateRequest(legalName = "X", email = "x@x.com"))
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `update should throw CONFLICT when new email already in use by another carrier`() {
        val c = carrier()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))
        `when`(carrierRepository.existsByEmailAndDeletedAtIsNull("new@x.com")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.update(c.id, CarrierUpdateRequest(email = "new@x.com"))
        }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `changePassword should throw BAD_REQUEST when passwords do not match`() {
        val id = UUID.randomUUID()
        val ex = assertThrows(ResponseStatusException::class.java) {
            service.changePassword(id, ChangePasswordRequest("old", "new1", "new2"))
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `changePassword should throw UNAUTHORIZED when current password is wrong`() {
        val c = carrier()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))
        `when`(passwordEncoder.matches("wrong", c.passwordHash)).thenReturn(false)

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.changePassword(c.id, ChangePasswordRequest("wrong", "newpass", "newpass"))
        }
        assertEquals(HttpStatus.UNAUTHORIZED, ex.statusCode)
    }

    @Test
    fun `cancelAccount should soft delete carrier`() {
        val c = carrier()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(c.id)).thenReturn(Optional.of(c))
        `when`(carrierRepository.save(any(Carrier::class.java))).thenReturn(c)

        service.cancelAccount(c.id)

        assertNotNull(c.deletedAt)
        assertEquals(CarrierStatus.INACTIVE, c.status)
        verify(carrierRepository).save(c)
    }

    @Test
    fun `cancelAccount should throw NOT_FOUND when carrier does not exist`() {
        val id = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) { service.cancelAccount(id) }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
        verify(carrierRepository, never()).save(any(Carrier::class.java))
    }
}

