package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Contact
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface ContactRepository : JpaRepository<Contact, UUID> {
    fun findByCarrier_Id(carrierId: UUID): List<Contact>
    fun findByCarrier_IdAndMainContactTrue(carrierId: UUID): Optional<Contact>
}
