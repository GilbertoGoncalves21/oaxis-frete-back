package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.CodePurpose
import br.com.oaxis.frete.entity.VerificationCode
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface VerificationCodeRepository : JpaRepository<VerificationCode, UUID> {
    fun findTopByEntityIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(
        entityId: UUID,
        purpose: CodePurpose
    ): Optional<VerificationCode>
}
