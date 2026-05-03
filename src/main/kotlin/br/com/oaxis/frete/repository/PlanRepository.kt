package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Plan
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface PlanRepository : JpaRepository<Plan, UUID> {
    fun findByActiveTrue(): List<Plan>
}
