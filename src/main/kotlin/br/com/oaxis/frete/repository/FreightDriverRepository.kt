package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.FreightDriver
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface FreightDriverRepository : JpaRepository<FreightDriver, UUID> {
    fun findByDriver_Id(driverId: UUID, pageable: Pageable): Page<FreightDriver>
    fun findByDriver_IdOrderByCreatedAtDesc(driverId: UUID, pageable: Pageable): Page<FreightDriver>
    fun findByDriver_IdOrderByCreatedAtDesc(driverId: UUID): List<FreightDriver>
    fun existsByFreight_IdAndDriver_Id(freightId: UUID, driverId: UUID): Boolean
    fun countByDriver_Id(driverId: UUID): Long
    fun findTop5ByDriver_IdOrderByCreatedAtDesc(driverId: UUID): List<FreightDriver>

    @Query(
        value = """
            SELECT COUNT(*) > 0
            FROM frete_motorista fm
            JOIN frete f ON f.id_codigo = fm.frete_id
            WHERE fm.motorista_id = :driverId
              AND f.excluido_em IS NULL
              AND CAST(f.status AS TEXT) NOT IN ('FINALIZADO', 'CANCELADO')
        """,
        nativeQuery = true
    )
    fun existsUnfinishedFreightByDriverId(@Param("driverId") driverId: UUID): Boolean
}
