package br.com.oaxis.frete.service

import br.com.oaxis.frete.entity.Plan
import br.com.oaxis.frete.repository.PlanRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.math.BigDecimal

class PlanServiceTest {

    private lateinit var planRepository: PlanRepository
    private lateinit var service: PlanService

    @BeforeEach
    fun setUp() {
        planRepository = mock(PlanRepository::class.java)
        service = PlanService(planRepository)
    }

    @Test
    fun `listActive should return empty list when no active plans exist`() {
        `when`(planRepository.findByActiveTrue()).thenReturn(emptyList())

        val result = service.listActive()

        assertEquals(0, result.size)
    }

    @Test
    fun `listActive should map plans to response correctly`() {
        val plan1 = Plan(name = "Básico", description = "Plano básico", monthlyPrice = BigDecimal("99.90"), active = true)
        val plan2 = Plan(name = "Premium", description = "Plano premium", monthlyPrice = BigDecimal("199.90"), active = true)
        `when`(planRepository.findByActiveTrue()).thenReturn(listOf(plan1, plan2))

        val result = service.listActive()

        assertEquals(2, result.size)
        assertEquals("Básico", result[0].name)
        assertEquals(BigDecimal("99.90"), result[0].monthlyPrice)
        assertEquals("Premium", result[1].name)
        assertEquals(true, result[0].active)
        assertEquals(plan1.id.toString(), result[0].id)
    }

    @Test
    fun `listActive should return only active plans`() {
        val activePlan = Plan(name = "Ativo", monthlyPrice = BigDecimal("50.00"), active = true)
        `when`(planRepository.findByActiveTrue()).thenReturn(listOf(activePlan))

        val result = service.listActive()

        assertEquals(1, result.size)
        assertEquals(true, result[0].active)
    }
}

