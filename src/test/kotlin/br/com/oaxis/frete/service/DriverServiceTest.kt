package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.dto.DriverRegisterRequest
import br.com.oaxis.frete.dto.DriverUpdateRequest
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.entity.VerificationCode
import br.com.oaxis.frete.repository.DriverRepository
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

class DriverServiceTest {

    private lateinit var driverRepository: DriverRepository
    private lateinit var emailService: EmailService
    private lateinit var passwordEncoder: PasswordEncoder
    private lateinit var verificationCodeService: VerificationCodeService
    private lateinit var service: DriverService

    @BeforeEach
    fun setUp() {
        driverRepository = mock(DriverRepository::class.java)
        emailService = mock(EmailService::class.java)
        passwordEncoder = mock(PasswordEncoder::class.java)
        verificationCodeService = mock(VerificationCodeService::class.java)
        service = DriverService(driverRepository, emailService, passwordEncoder, verificationCodeService)
    }

    private fun driver(
        id: UUID = UUID.randomUUID(),
        email: String = "motorista@oaxis.com",
        status: DriverStatus = DriverStatus.APPROVED
    ) = Driver(
        id = id,
        cpf = "123.456.789-09",
        fullName = "Motorista Teste",
        email = email,
        passwordHash = "hash",
        status = status
    )

    @Test
    fun `getById should return driver when found`() {
        val d = driver()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))

        val result = service.getById(d.id)

        assertEquals(d.id.toString(), result.id)
        assertEquals(d.email, result.email)
    }

    @Test
    fun `getById should throw NOT_FOUND when driver does not exist`() {
        val id = UUID.randomUUID()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) { service.getById(id) }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `register should throw BAD_REQUEST when passwords do not match`() {
        val request = DriverRegisterRequest(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "m@a.com",
            password = "pass1",
            confirmPassword = "pass2"
        )
        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `register should throw CONFLICT when CPF already in use`() {
        val request = DriverRegisterRequest(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "m@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        `when`(driverRepository.existsByCpfAndDeletedAtIsNull("123.456.789-09")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `register should throw CONFLICT when email already in use`() {
        val request = DriverRegisterRequest(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "dup@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        `when`(driverRepository.existsByCpfAndDeletedAtIsNull("123.456.789-09")).thenReturn(false)
        `when`(driverRepository.existsByEmailAndDeletedAtIsNull("dup@a.com")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) { service.register(request) }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `register should save driver and send email confirmation`() {
        val request = DriverRegisterRequest(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "new@a.com",
            password = "pass",
            confirmPassword = "pass"
        )
        val savedDriver = driver(email = "new@a.com", status = DriverStatus.PENDING)
        val code = VerificationCode(
            entityType = "MOTORISTA",
            entityId = savedDriver.id,
            code = "XYZ789",
            purpose = br.com.oaxis.frete.entity.CodePurpose.EMAIL_CONFIRMATION,
            expiresAt = java.time.LocalDateTime.now().plusHours(24)
        )
        `when`(driverRepository.existsByCpfAndDeletedAtIsNull("123.456.789-09")).thenReturn(false)
        `when`(driverRepository.existsByEmailAndDeletedAtIsNull("new@a.com")).thenReturn(false)
        `when`(passwordEncoder.encode("pass")).thenReturn("hashed")
        `when`(driverRepository.save(any(Driver::class.java))).thenReturn(savedDriver)
        `when`(verificationCodeService.createEmailConfirmationForDriver(savedDriver)).thenReturn(code)

        val result = service.register(request)

        assertNotNull(result)
        verify(emailService).sendEmailConfirmation(
            to = savedDriver.email,
            displayName = savedDriver.fullName,
            entityId = savedDriver.id,
            code = code.code,
            idempotencyKey = code.id
        )
    }

    @Test
    fun `update should throw NOT_FOUND when driver does not exist`() {
        val id = UUID.randomUUID()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.update(id, DriverUpdateRequest(fullName = "X", email = "x@x.com"))
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `update should throw CONFLICT when new email is already taken`() {
        val d = driver()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))
        `when`(driverRepository.existsByEmailAndDeletedAtIsNull("taken@x.com")).thenReturn(true)

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.update(d.id, DriverUpdateRequest(email = "taken@x.com"))
        }
        assertEquals(HttpStatus.CONFLICT, ex.statusCode)
    }

    @Test
    fun `changePassword should throw BAD_REQUEST when confirm password does not match`() {
        val id = UUID.randomUUID()
        val ex = assertThrows(ResponseStatusException::class.java) {
            service.changePassword(id, ChangePasswordRequest("old", "new1", "new2"))
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `changePassword should throw UNAUTHORIZED when current password is incorrect`() {
        val d = driver()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))
        `when`(passwordEncoder.matches("wrong", d.passwordHash)).thenReturn(false)

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.changePassword(d.id, ChangePasswordRequest("wrong", "newpass", "newpass"))
        }
        assertEquals(HttpStatus.UNAUTHORIZED, ex.statusCode)
    }

    @Test
    fun `cancelAccount should soft delete driver`() {
        val d = driver()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(d.id)).thenReturn(Optional.of(d))
        `when`(driverRepository.save(any(Driver::class.java))).thenReturn(d)

        service.cancelAccount(d.id)

        assertNotNull(d.deletedAt)
        assertEquals(DriverStatus.CANCELLED, d.status)
        verify(driverRepository).save(d)
    }

    @Test
    fun `cancelAccount should throw NOT_FOUND when driver does not exist`() {
        val id = UUID.randomUUID()
        `when`(driverRepository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) { service.cancelAccount(id) }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
        verify(driverRepository, never()).save(any(Driver::class.java))
    }
}

