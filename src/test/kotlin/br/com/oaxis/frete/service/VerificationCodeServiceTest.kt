package br.com.oaxis.frete.service

import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CodePurpose
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.VerificationCode
import br.com.oaxis.frete.repository.VerificationCodeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import java.time.Duration
import java.time.LocalDateTime

class VerificationCodeServiceTest {
    private lateinit var verificationCodeRepository: VerificationCodeRepository
    private lateinit var service: VerificationCodeService

    @BeforeEach
    fun setUp() {
        verificationCodeRepository = mock(VerificationCodeRepository::class.java)
        `when`(verificationCodeRepository.save(org.mockito.ArgumentMatchers.any(VerificationCode::class.java)))
            .thenAnswer { invocation -> invocation.arguments[0] }
        service = VerificationCodeService(verificationCodeRepository)
    }

    @Test
    fun `email confirmation for carrier should expire in 24 hours and target carrier`() {
        val carrier = Carrier(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "contato@oaxis.com",
            passwordHash = "hash"
        )

        val before = LocalDateTime.now()
        val verificationCode = service.createEmailConfirmationForCarrier(carrier)
        val after = LocalDateTime.now()

        val captor = ArgumentCaptor.forClass(VerificationCode::class.java)
        verify(verificationCodeRepository).save(captor.capture())

        val saved = captor.value
        assertEquals("TRANSPORTADORA", saved.entityType)
        assertEquals(carrier.id, saved.entityId)
        assertEquals(CodePurpose.EMAIL_CONFIRMATION, saved.purpose)
        assertEquals(saved.code, verificationCode.code)
        assertExpirationWithin(saved.expiresAt, before, after, Duration.ofHours(24))
    }

    @Test
    fun `email confirmation for driver should expire in 24 hours and target driver`() {
        val driver = Driver(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "motorista@oaxis.com",
            passwordHash = "hash"
        )

        val before = LocalDateTime.now()
        service.createEmailConfirmationForDriver(driver)
        val after = LocalDateTime.now()

        val captor = ArgumentCaptor.forClass(VerificationCode::class.java)
        verify(verificationCodeRepository).save(captor.capture())

        val saved = captor.value
        assertEquals("MOTORISTA", saved.entityType)
        assertEquals(driver.id, saved.entityId)
        assertEquals(CodePurpose.EMAIL_CONFIRMATION, saved.purpose)
        assertExpirationWithin(saved.expiresAt, before, after, Duration.ofHours(24))
    }

    @Test
    fun `password recovery for carrier should expire in 15 minutes`() {
        val carrier = Carrier(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "contato@oaxis.com",
            passwordHash = "hash"
        )

        val before = LocalDateTime.now()
        service.createPasswordRecoveryForCarrier(carrier)
        val after = LocalDateTime.now()

        val captor = ArgumentCaptor.forClass(VerificationCode::class.java)
        verify(verificationCodeRepository).save(captor.capture())

        val saved = captor.value
        assertEquals(CodePurpose.PASSWORD_RECOVERY, saved.purpose)
        assertExpirationWithin(saved.expiresAt, before, after, Duration.ofMinutes(15))
    }

    @Test
    fun `password recovery for driver should expire in 15 minutes`() {
        val driver = Driver(
            cpf = "123.456.789-09",
            fullName = "Motorista",
            email = "motorista@oaxis.com",
            passwordHash = "hash"
        )

        val before = LocalDateTime.now()
        service.createPasswordRecoveryForDriver(driver)
        val after = LocalDateTime.now()

        val captor = ArgumentCaptor.forClass(VerificationCode::class.java)
        verify(verificationCodeRepository).save(captor.capture())

        val saved = captor.value
        assertEquals("MOTORISTA", saved.entityType)
        assertEquals(CodePurpose.PASSWORD_RECOVERY, saved.purpose)
        assertExpirationWithin(saved.expiresAt, before, after, Duration.ofMinutes(15))
    }

    @Test
    fun `generated code should be six characters and use unambiguous alphabet`() {
        val carrier = Carrier(
            cnpj = "12.345.678/0001-99",
            legalName = "Oaxis",
            email = "contato@oaxis.com",
            passwordHash = "hash"
        )

        val regex = Regex("^[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{6}$")
        repeat(20) {
            val saved = service.createEmailConfirmationForCarrier(carrier)
            assertTrue(regex.matches(saved.code), "Code ${saved.code} does not match expected alphabet")
        }
    }

    private fun assertExpirationWithin(
        expiresAt: LocalDateTime,
        before: LocalDateTime,
        after: LocalDateTime,
        expected: Duration
    ) {
        val lower = before.plus(expected).minusSeconds(1)
        val upper = after.plus(expected).plusSeconds(1)
        assertTrue(
            !expiresAt.isBefore(lower) && !expiresAt.isAfter(upper),
            "Expected expiresAt between $lower and $upper but was $expiresAt"
        )
    }
}
