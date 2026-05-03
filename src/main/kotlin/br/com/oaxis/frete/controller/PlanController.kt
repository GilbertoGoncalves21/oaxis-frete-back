package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.PlanResponse
import br.com.oaxis.frete.service.PlanService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Plans", description = "Planos disponíveis na plataforma")
@RestController
@RequestMapping("/api/plans")
class PlanController(private val planService: PlanService) {

    @Operation(summary = "Listar planos ativos", description = "Retorna todos os planos ativos disponíveis na plataforma.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Lista de planos retornada com sucesso",
            content = [Content(
                mediaType = "application/json",
                array = ArraySchema(schema = Schema(implementation = PlanResponse::class)),
                examples = [ExampleObject(
                    name = "Planos ativos",
                    value = """[
  { "id": "a0000000-0000-0000-0000-000000000001", "name": "Enterprise", "description": "Plano interno Oaxis", "monthlyPrice": 0.00, "active": true },
  { "id": "a0000000-0000-0000-0000-000000000002", "name": "Transportadora", "description": "Plano padrão para transportadoras", "monthlyPrice": 99.90, "active": true },
  { "id": "a0000000-0000-0000-0000-000000000003", "name": "Motorista", "description": "Plano padrão para motoristas", "monthlyPrice": 0.00, "active": true }
]"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]
        )
    ])
    @GetMapping
    fun listActive(): ResponseEntity<List<PlanResponse>> =
        ResponseEntity.ok(planService.listActive())
}
