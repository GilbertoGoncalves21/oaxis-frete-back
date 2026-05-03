package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Complaint
import br.com.oaxis.frete.entity.ComplaintRequesterType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ComplaintRepository : JpaRepository<Complaint, UUID> {
    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Complaint>
    fun findByRequesterTypeAndRequesterIdOrderByCreatedAtDesc(
        requesterType: ComplaintRequesterType,
        requesterId: UUID,
        pageable: Pageable
    ): Page<Complaint>
}
