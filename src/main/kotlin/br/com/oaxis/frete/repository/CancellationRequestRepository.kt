package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.CancellationRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface CancellationRequestRepository : JpaRepository<CancellationRequest, UUID> {
    fun findByEntityTypeAndEntityId(entityType: String, entityId: UUID): Optional<CancellationRequest>
}
