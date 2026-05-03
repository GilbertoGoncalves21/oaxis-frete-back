package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Invoice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface InvoiceRepository : JpaRepository<Invoice, UUID> {
    fun findBySubscription_Carrier_IdOrderByCreatedAtDesc(carrierId: UUID): List<Invoice>
}
