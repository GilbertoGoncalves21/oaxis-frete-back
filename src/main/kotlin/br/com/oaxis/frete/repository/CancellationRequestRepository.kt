package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.CancellationRequest
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface CancellationRequestRepository : JpaRepository<CancellationRequest, UUID> {
    fun findByEntityTypeAndEntityId(entityType: String, entityId: UUID): Optional<CancellationRequest>
}
