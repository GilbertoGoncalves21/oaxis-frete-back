package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Carrier
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface CarrierRepository : JpaRepository<Carrier, UUID> {
    fun findByEmail(email: String): Optional<Carrier>
    fun findByEmailAndDeletedAtIsNull(email: String): Optional<Carrier>
    fun existsByEmailAndDeletedAtIsNull(email: String): Boolean
    fun existsByCnpjAndDeletedAtIsNull(cnpj: String): Boolean
    fun findByIdAndDeletedAtIsNull(id: UUID): Optional<Carrier>
    fun countByIsAdminFalseAndDeletedAtIsNull(): Long
    fun findTop5ByIsAdminFalseAndDeletedAtIsNullOrderByCreatedAtDesc(): List<Carrier>
    fun findByIsAdminFalseAndDeletedAtIsNull(pageable: Pageable): org.springframework.data.domain.Page<Carrier>
}
