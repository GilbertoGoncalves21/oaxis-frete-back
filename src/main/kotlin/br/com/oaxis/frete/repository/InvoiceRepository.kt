package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Invoice
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface InvoiceRepository : JpaRepository<Invoice, UUID> {
    fun findBySubscription_Carrier_IdOrderByCreatedAtDesc(carrierId: UUID): List<Invoice>
}
