package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Driver
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface DriverRepository : JpaRepository<Driver, UUID> {
    fun findByCpf(cpf: String): Optional<Driver>
    @Query(
        value = """
            SELECT *
            FROM motorista
            WHERE regexp_replace(cpf, '[^0-9]', '', 'g') = :cpf
              AND excluido_em IS NULL
            LIMIT 1
        """,
        nativeQuery = true
    )
    fun findByCpfDigitsAndDeletedAtIsNull(@Param("cpf") cpf: String): Optional<Driver>
    fun findByEmailAndDeletedAtIsNull(email: String): Optional<Driver>
    fun findByIdAndDeletedAtIsNull(id: UUID): Optional<Driver>
    fun existsByCpfAndDeletedAtIsNull(cpf: String): Boolean
    fun existsByEmailAndDeletedAtIsNull(email: String): Boolean
    fun countByDeletedAtIsNull(): Long
    fun findByDeletedAtIsNull(pageable: Pageable): Page<Driver>
    fun findTop5ByDeletedAtIsNullOrderByCreatedAtDesc(): List<Driver>
}
