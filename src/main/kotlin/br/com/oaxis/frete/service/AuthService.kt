package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.AuthResponse
import br.com.oaxis.frete.dto.CompanyLoginRequest
import br.com.oaxis.frete.dto.DriverLoginRequest
import br.com.oaxis.frete.dto.ForgotPasswordRequest
import br.com.oaxis.frete.dto.ResetPasswordRequest
import br.com.oaxis.frete.dto.UserSessionDto
import br.com.oaxis.frete.dto.ValidateRecoveryCodeRequest
import br.com.oaxis.frete.dto.VerifyEmailRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.CodePurpose
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.entity.VerificationCode
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.DriverRepository
import br.com.oaxis.frete.repository.VerificationCodeRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

@Service
class AuthService(
    private val carrierRepository: CarrierRepository,
    private val driverRepository: DriverRepository,
    private val emailService: EmailService,
    private val passwordEncoder: PasswordEncoder,
    private val verificationCodeRepository: VerificationCodeRepository,
    private val verificationCodeService: VerificationCodeService
) {

    fun loginCompany(request: CompanyLoginRequest): AuthResponse {
        val carrier = carrierRepository.findByEmailAndDeletedAtIsNull(request.email)
            .orElseThrow { invalidCredentials() }

        if (!passwordEncoder.matches(request.password, carrier.passwordHash)) {
            throw invalidCredentials()
        }

        if (carrier.status != CarrierStatus.ACTIVE) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, carrierLoginStatusMessage(carrier.status))
        }

        return AuthResponse(buildCompanySession(carrier))
    }

    fun loginDriver(request: DriverLoginRequest): AuthResponse {
        val driver = driverRepository.findByCpfDigitsAndDeletedAtIsNull(normalizeDocument(request.cpf))
            .orElseThrow { invalidCredentials() }

        if (!passwordEncoder.matches(request.password, driver.passwordHash)) {
            throw invalidCredentials()
        }

        if (driver.status !in listOf(DriverStatus.APPROVED, DriverStatus.VERIFIED)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, driverLoginStatusMessage(driver.status))
        }

        return AuthResponse(buildDriverSession(driver.id, driver.fullName, driver.cpf))
    }

    fun getSession(subject: String, accountType: String): AuthResponse {
        return when (accountType) {
            "DRIVER" -> {
                val driver = driverRepository.findById(UUID.fromString(subject))
                    .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED) }
                AuthResponse(buildDriverSession(driver.id, driver.fullName, driver.cpf))
            }
            else -> {
                val carrier = carrierRepository.findById(UUID.fromString(subject))
                    .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED) }
                AuthResponse(buildCompanySession(carrier))
            }
        }
    }

    private fun buildCompanySession(carrier: Carrier): UserSessionDto = UserSessionDto(
        id = carrier.id.toString(),
        name = carrier.tradeName ?: carrier.legalName,
        email = carrier.email,
        role = if (carrier.isAdmin) "ADMIN" else "CARRIER",
        accountType = "COMPANY",
        companyId = carrier.id.toString(),
        companyName = carrier.tradeName ?: carrier.legalName
    )

    private fun buildDriverSession(
        id: UUID,
        name: String,
        cpf: String
    ): UserSessionDto = UserSessionDto(
        id = id.toString(),
        name = name,
        cpf = cpf,
        role = "DRIVER",
        accountType = "DRIVER"
    )

    @Transactional
    fun verifyEmail(request: VerifyEmailRequest) {
        val entityId = UUID.fromString(request.entityId)
        val code = verificationCodeRepository
            .findTopByEntityIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(entityId, CodePurpose.EMAIL_CONFIRMATION)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code") }

        ensureUsableCode(code, request.code)

        code.used = true
        verificationCodeRepository.save(code)

        carrierRepository.findByIdAndDeletedAtIsNull(entityId).ifPresent { carrier ->
            carrier.status = CarrierStatus.ACTIVE
            carrierRepository.save(carrier)
        }
        driverRepository.findByIdAndDeletedAtIsNull(entityId).ifPresent { driver ->
            driver.status = DriverStatus.APPROVED
            driverRepository.save(driver)
        }
    }

    @Transactional
    fun forgotPassword(request: ForgotPasswordRequest) {
        val document = normalizeDocument(request.document)

        carrierRepository.findByEmailAndDeletedAtIsNull(request.email)
            .filter { normalizeDocument(it.cnpj) == document }
            .ifPresent { carrier ->
                val code = verificationCodeService.createPasswordRecoveryForCarrier(carrier)
                emailService.sendPasswordRecovery(
                    to = carrier.email,
                    displayName = carrier.tradeName ?: carrier.legalName,
                    entityId = carrier.id,
                    code = code.code,
                    idempotencyKey = code.id
                )
            }

        driverRepository.findByEmailAndDeletedAtIsNull(request.email)
            .filter { normalizeDocument(it.cpf) == document }
            .ifPresent { driver ->
                val code = verificationCodeService.createPasswordRecoveryForDriver(driver)
                emailService.sendPasswordRecovery(
                    to = driver.email,
                    displayName = driver.fullName,
                    entityId = driver.id,
                    code = code.code,
                    idempotencyKey = code.id
                )
            }
    }

    @Transactional(readOnly = true)
    fun validateRecoveryCode(request: ValidateRecoveryCodeRequest) {
        val entityId = findEntityIdForRecovery(request.email)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code")
        findValidRecoveryCode(entityId, request.code)
    }

    @Transactional
    fun resetPassword(request: ResetPasswordRequest) {
        if (request.newPassword != request.confirmPassword)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match")

        val entityId = findEntityIdForRecovery(request.email)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code")

        val code = findValidRecoveryCode(entityId, request.code)
        code.used = true
        verificationCodeRepository.save(code)

        val newHash = passwordEncoder.encode(request.newPassword)
        carrierRepository.findByIdAndDeletedAtIsNull(entityId).ifPresent { carrier ->
            carrier.passwordHash = newHash
            carrierRepository.save(carrier)
        }
        driverRepository.findByIdAndDeletedAtIsNull(entityId).ifPresent { driver ->
            driver.passwordHash = newHash
            driverRepository.save(driver)
        }
    }

    private fun findEntityIdForRecovery(email: String): UUID? {
        val carrier = carrierRepository.findByEmailAndDeletedAtIsNull(email).orElse(null)
        if (carrier != null) return carrier.id
        val driver = driverRepository.findByEmailAndDeletedAtIsNull(email).orElse(null)
        if (driver != null) return driver.id
        return null
    }

    private fun findValidRecoveryCode(entityId: UUID, submittedCode: String): VerificationCode {
        val code = verificationCodeRepository
            .findTopByEntityIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(entityId, CodePurpose.PASSWORD_RECOVERY)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code") }
        ensureUsableCode(code, submittedCode)
        return code
    }

    private fun ensureUsableCode(code: VerificationCode, submittedCode: String) {
        if (code.code != submittedCode || code.expiresAt.isBefore(LocalDateTime.now())) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code")
        }
    }

    private fun invalidCredentials(): ResponseStatusException =
        ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas. Verifique os dados e tente novamente.")

    private fun carrierLoginStatusMessage(status: CarrierStatus): String =
        when (status) {
            CarrierStatus.AWAITING_CONFIRMATION -> "Confirme seu e-mail antes de acessar a plataforma."
            CarrierStatus.INACTIVE -> "Conta de transportadora inativa. Entre em contato com o suporte."
            CarrierStatus.SUSPENDED -> "Conta de transportadora suspensa. Entre em contato com o suporte."
            CarrierStatus.ACTIVE -> "Acesso liberado."
        }

    private fun driverLoginStatusMessage(status: DriverStatus): String =
        when (status) {
            DriverStatus.PENDING -> "Cadastro de motorista aguardando aprovação."
            DriverStatus.BLOCKED -> "Conta de motorista bloqueada. Entre em contato com o suporte."
            DriverStatus.REJECTED -> "Cadastro de motorista rejeitado. Entre em contato com o suporte."
            DriverStatus.SUSPENDED -> "Conta de motorista suspensa. Entre em contato com o suporte."
            DriverStatus.CANCELLED -> "Cadastro de motorista cancelado."
            DriverStatus.APPROVED, DriverStatus.VERIFIED -> "Acesso liberado."
        }

    private fun normalizeDocument(document: String): String =
        document.filter { it.isDigit() }
}
