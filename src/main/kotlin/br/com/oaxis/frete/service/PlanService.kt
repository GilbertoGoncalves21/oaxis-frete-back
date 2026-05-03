package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.PlanResponse
import br.com.oaxis.frete.entity.Plan
import br.com.oaxis.frete.repository.PlanRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PlanService(private val planRepository: PlanRepository) {

    @Transactional(readOnly = true)
    fun listActive(): List<PlanResponse> =
        planRepository.findByActiveTrue().map { it.toResponse() }

    private fun Plan.toResponse() = PlanResponse(
        id = id.toString(),
        name = name,
        description = description,
        monthlyPrice = monthlyPrice,
        active = active
    )
}
