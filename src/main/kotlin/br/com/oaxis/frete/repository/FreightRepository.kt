package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Freight
import br.com.oaxis.frete.entity.FreightStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface FreightRepository : JpaRepository<Freight, UUID> {
    fun findByCarrier_IdAndDeletedAtIsNull(carrierId: UUID, pageable: Pageable): Page<Freight>
    fun findByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId: UUID, pageable: Pageable): Page<Freight>
    fun findByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId: UUID): List<Freight>
    fun findByDeletedAtIsNullOrderByCreatedAtDesc(pageable: Pageable): Page<Freight>
    fun findByIdAndDeletedAtIsNull(id: UUID): Optional<Freight>
    fun existsByCode(code: String): Boolean
    fun countByCarrier_IdAndDeletedAtIsNull(carrierId: UUID): Long
    fun countByDeletedAtIsNull(): Long
    fun findTop5ByCarrier_IdAndDeletedAtIsNullOrderByCreatedAtDesc(carrierId: UUID): List<Freight>
    fun findTop5ByDeletedAtIsNullOrderByCreatedAtDesc(): List<Freight>

    @Query(
        value = """
            SELECT COUNT(*)
            FROM frete
            WHERE transportadora_id = :carrierId
              AND CAST(status AS TEXT) = :status
              AND excluido_em IS NULL
        """,
        nativeQuery = true
    )
    fun countByCarrierIdAndStatusValueAndDeletedAtIsNull(
        @Param("carrierId") carrierId: UUID,
        @Param("status") status: String
    ): Long

    @Query(
        value = """
            SELECT COUNT(*)
            FROM frete
            WHERE CAST(status AS TEXT) = :status
              AND excluido_em IS NULL
        """,
        nativeQuery = true
    )
    fun countByStatusValueAndDeletedAtIsNull(@Param("status") status: String): Long

    @Query(
        value = """
            SELECT *
            FROM frete
            WHERE transportadora_id = :carrierId
              AND CAST(status AS TEXT) = :status
              AND excluido_em IS NULL
            ORDER BY criado_em DESC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM frete
            WHERE transportadora_id = :carrierId
              AND CAST(status AS TEXT) = :status
              AND excluido_em IS NULL
        """,
        nativeQuery = true
    )
    fun findByCarrierIdAndStatusValueAndDeletedAtIsNull(
        @Param("carrierId") carrierId: UUID,
        @Param("status") status: String,
        pageable: Pageable
    ): Page<Freight>

    @Query(
        value = """
            SELECT *
            FROM frete
            WHERE excluido_em IS NULL
              AND (
                transportadora_id = :carrierId
                OR CAST(status AS TEXT) IN (:statuses)
              )
            ORDER BY criado_em DESC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM frete
            WHERE excluido_em IS NULL
              AND (
                transportadora_id = :carrierId
                OR CAST(status AS TEXT) IN (:statuses)
              )
        """,
        nativeQuery = true
    )
    fun findVisibleToCarrierOrderByCreatedAtDesc(
        @Param("carrierId") carrierId: UUID,
        @Param("statuses") statuses: List<String>,
        pageable: Pageable
    ): Page<Freight>

    @Query(
        value = """
            SELECT *
            FROM frete
            WHERE CAST(status AS TEXT) IN (:statuses)
              AND excluido_em IS NULL
            ORDER BY criado_em DESC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM frete
            WHERE CAST(status AS TEXT) IN (:statuses)
              AND excluido_em IS NULL
        """,
        nativeQuery = true
    )
    fun findByStatusValueInAndDeletedAtIsNull(
        @Param("statuses") statuses: List<String>,
        pageable: Pageable
    ): Page<Freight>

    @Query(
        value = """
            SELECT *
            FROM frete
            WHERE CAST(status AS TEXT) IN (:statuses)
              AND excluido_em IS NULL
            ORDER BY criado_em DESC
        """,
        nativeQuery = true
    )
    fun findListByStatusValueInAndDeletedAtIsNull(
        @Param("statuses") statuses: List<String>
    ): List<Freight>
}
