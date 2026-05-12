package br.com.oaxis.frete.service

import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CodePurpose
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.entity.VerificationCode
import br.com.oaxis.frete.repository.VerificationCodeRepository
import org.springframework.stereotype.Service
import java.security.SecureRandom
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

private const val CARRIER_ENTITY_TYPE = "TRANSPORTADORA"
private const val CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private const val CODE_LENGTH = 6
private const val DRIVER_ENTITY_TYPE = "MOTORISTA"
private val EMAIL_CONFIRMATION_EXPIRATION: Duration = Duration.ofMinutes(30)
private val PASSWORD_RECOVERY_EXPIRATION: Duration = Duration.ofMinutes(15)

@Service
class VerificationCodeService(
    private val verificationCodeRepository: VerificationCodeRepository
) {
    private val secureRandom: SecureRandom = SecureRandom()

    fun createEmailConfirmationForCarrier(carrier: Carrier): VerificationCode =
        create(CARRIER_ENTITY_TYPE, carrier.id, CodePurpose.EMAIL_CONFIRMATION, EMAIL_CONFIRMATION_EXPIRATION)

    fun createEmailConfirmationForDriver(driver: Driver): VerificationCode =
        create(DRIVER_ENTITY_TYPE, driver.id, CodePurpose.EMAIL_CONFIRMATION, EMAIL_CONFIRMATION_EXPIRATION)

    fun createPasswordRecoveryForCarrier(carrier: Carrier): VerificationCode =
        create(CARRIER_ENTITY_TYPE, carrier.id, CodePurpose.PASSWORD_RECOVERY, PASSWORD_RECOVERY_EXPIRATION)

    fun createPasswordRecoveryForDriver(driver: Driver): VerificationCode =
        create(DRIVER_ENTITY_TYPE, driver.id, CodePurpose.PASSWORD_RECOVERY, PASSWORD_RECOVERY_EXPIRATION)

    private fun create(entityType: String, entityId: UUID, purpose: CodePurpose, expiresIn: Duration): VerificationCode {
        val verificationCode = VerificationCode(
            entityType = entityType,
            entityId = entityId,
            code = generateCode(),
            purpose = purpose,
            expiresAt = LocalDateTime.now().plus(expiresIn)
        )
        return verificationCodeRepository.save(verificationCode)
    }

    private fun generateCode(): String =
        buildString(CODE_LENGTH) {
            repeat(CODE_LENGTH) {
                append(CODE_CHARACTERS[secureRandom.nextInt(CODE_CHARACTERS.length)])
            }
        }
}
