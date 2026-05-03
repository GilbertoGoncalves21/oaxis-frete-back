package br.com.oaxis.frete.service

import br.com.oaxis.frete.config.AppProperties
import br.com.oaxis.frete.dto.CompanyLoginRequest
import br.com.oaxis.frete.dto.DriverLoginRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import br.com.oaxis.frete.repository.VerificationCodeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.client.RestClient
import org.springframework.web.server.ResponseStatusException
import java.util.Optional

class AuthServiceLoginTest {
    private lateinit var carrierRepository: CarrierRepository
    private lateinit var driverRepository: DriverRepository
    private lateinit var passwordEncoder: PasswordEncoder
    private lateinit var service: AuthService

    @BeforeEach
    fun setUp() {
        carrierRepository = mock(CarrierRepository::class.java)
        driverRepository = mock(DriverRepository::class.java)
        passwordEncoder = mock(PasswordEncoder::class.java)
        val verificationCodeRepository = mock(VerificationCodeRepository::class.java)

        service = AuthService(
            carrierRepository = carrierRepository,
            driverRepository = driverRepository,
            emailService = EmailService(
                mailProperties = AppProperties.Mail(from = "no-reply@oaxis.com"),
                resendProperties = AppProperties.Resend(apiKey = "test-key"),
                restClientBuilder = RestClient.builder()
            ),
            passwordEncoder = passwordEncoder,
            verificationCodeRepository = verificationCodeRepository,
            verificationCodeService = VerificationCodeService(verificationCodeRepository)
        )
    }

    @Test
    fun `company login should return unauthorized for invalid credentials`() {
        `when`(carrierRepository.findByEmailAndDeletedAtIsNull("contato@oaxis.com"))
            .thenReturn(Optional.empty())

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.loginCompany(CompanyLoginRequest("contato@oaxis.com", "senha"))
        }

        assertEquals(HttpStatus.UNAUTHORIZED, exception.statusCode)
        assertEquals("Credenciais inválidas. Verifique os dados e tente novamente.", exception.reason)
    }

    @Test
    fun `company login should return forbidden when email confirmation is pending`() {
        val carrier = carrier(status = CarrierStatus.AWAITING_CONFIRMATION)
        `when`(carrierRepository.findByEmailAndDeletedAtIsNull(carrier.email))
            .thenReturn(Optional.of(carrier))
        `when`(passwordEncoder.matches("senha", carrier.passwordHash)).thenReturn(true)

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.loginCompany(CompanyLoginRequest(carrier.email, "senha"))
        }

        assertEquals(HttpStatus.FORBIDDEN, exception.statusCode)
        assertEquals("Confirme seu e-mail antes de acessar a plataforma.", exception.reason)
    }

    @Test
    fun `driver login should return forbidden when approval is pending`() {
        val driver = driver(status = DriverStatus.PENDING)
        `when`(driverRepository.findByCpfDigitsAndDeletedAtIsNull("12345678909"))
            .thenReturn(Optional.of(driver))
        `when`(passwordEncoder.matches("senha", driver.passwordHash)).thenReturn(true)

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.loginDriver(DriverLoginRequest("123.456.789-09", "senha"))
        }

        assertEquals(HttpStatus.FORBIDDEN, exception.statusCode)
        assertEquals("Cadastro de motorista aguardando aprovação.", exception.reason)
    }

    private fun carrier(status: CarrierStatus): Carrier =
        Carrier(
            cnpj = "12.345.678/0001-99",
            legalName = "Transportadora Oaxis",
            tradeName = "Oaxis Frete",
            email = "contato@oaxis.com",
            passwordHash = "hash",
            status = status
        )

    private fun driver(status: DriverStatus): Driver =
        Driver(
            cpf = "123.456.789-09",
            fullName = "Motorista Oaxis",
            email = "motorista@oaxis.com",
            passwordHash = "hash",
            status = status
        )
}
