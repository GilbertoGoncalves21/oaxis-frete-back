package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Plan
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PlanRepository : JpaRepository<Plan, UUID> {
    fun findByActiveTrue(): List<Plan>
}
