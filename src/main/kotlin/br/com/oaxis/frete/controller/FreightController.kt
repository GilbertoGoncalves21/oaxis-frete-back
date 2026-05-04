package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.FreightDriverAssignRequest
import br.com.oaxis.frete.dto.FreightRequest
import br.com.oaxis.frete.dto.FreightResponse
import br.com.oaxis.frete.dto.FreightStatusUpdateRequest
import br.com.oaxis.frete.dto.FreightSummaryResponse
import br.com.oaxis.frete.service.FreightService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

private const val FREIGHT_SUMMARY_EXAMPLE = """{
  "id": "f5555555-0000-0000-0000-000000000001",
  "code": "FRT-20250315-A1B2C3D4",
  "originLocation": "São Paulo - SP",
  "destinationLocation": "Rio de Janeiro - RJ",
  "pickupDate": "2025-03-20",
  "deliveryDate": "2025-03-21",
  "cargoType": "Eletrônicos",
  "requiredVehicleType": "TRUCK",
  "freightValue": 3500.00,
  "negotiable": false,
  "status": "PUBLISHED",
  "carrierName": "Trans Brasil",
  "responsibleWhatsapp": "+5511999990001",
  "publishedAt": "2025-03-15T08:00:00"
}"""

private const val FREIGHT_DETAIL_EXAMPLE = """{
  "id": "f5555555-0000-0000-0000-000000000001",
  "code": "FRT-20250315-A1B2C3D4",
  "carrierId": "b1111111-0000-0000-0000-000000000001",
  "carrierName": "Trans Brasil",
  "originLocation": "São Paulo - SP",
  "pickupAddress": "Av. Paulista, 1000 - Bela Vista",
  "destinationLocation": "Rio de Janeiro - RJ",
  "deliveryAddress": "Av. Brasil, 500 - Centro",
  "pickupDate": "2025-03-20",
  "pickupTime": "08:00",
  "deliveryDate": "2025-03-21",
  "deliveryTime": "18:00",
  "cargoType": "Eletrônicos",
  "cargoDescription": "Notebooks e tablets embalados",
  "weightKg": 1200.0,
  "volumeM3": 8.5,
  "merchandiseValue": 150000.00,
  "cargoNotes": "Carga frágil, manusear com cuidado",
  "requiredVehicleType": "TRUCK",
  "requiredBodyType": "BOX",
  "requiresTracker": true,
  "requiresVerifiedDriver": true,
  "driverNotes": "Motorista deve ter experiência com carga eletrônica",
  "freightValue": 3500.00,
  "negotiable": false,
  "advance": 1000.00,
  "balance": 2500.00,
  "tollIncluded": true,
  "paymentMethod": "PIX",
  "responsibleName": "Carlos Oliveira",
  "responsibleWhatsapp": "+5511999990001",
  "responsibleEmail": "carlos@transbrasil.com.br",
  "responsibleJobTitle": "Gerente de Operações",
  "status": "PUBLISHED",
  "publishedAt": "2025-03-15T08:00:00",
  "additionalContacts": [
    { "id": "g6666666-0000-0000-0000-000000000001", "name": "Ana Financeiro", "whatsapp": "+5511977770001", "email": "ana@transbrasil.com.br", "jobTitle": "Analista Financeiro" }
  ],
  "createdAt": "2025-03-14T16:00:00",
  "updatedAt": "2025-03-15T08:00:00"
}"""

@Tag(name = "Freights", description = "Gerenciamento de fretes")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/freights")
class FreightController(private val freightService: FreightService) {

    @Operation(summary = "Listar fretes pendentes", description = "Retorna apenas os fretes pendentes disponíveis na plataforma. Acessível por transportadoras, motoristas e administradores.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Página de fretes retornada com sucesso",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Fretes publicados",
                    value = """{
  "content": [ $FREIGHT_SUMMARY_EXAMPLE ],
  "totalElements": 42,
  "totalPages": 5,
  "size": 10,
  "number": 0
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER') or hasRole('DRIVER') or hasRole('ADMIN')")
    @GetMapping
    fun listPublished(
        authentication: Authentication,
        @RequestParam(required = false) userLatitude: Double?,
        @RequestParam(required = false) userLongitude: Double?,
        @PageableDefault(size = 10) pageable: Pageable
    ): ResponseEntity<Page<FreightSummaryResponse>> =
        ResponseEntity.ok(
            freightService.listPublished(
                pageable,
                authentication.currentDriverId(),
                userLatitude,
                userLongitude
            )
        )

    @Operation(summary = "Listar todos os fretes visíveis", description = "Retorna fretes em ordem de cadastro, do mais recente para o mais antigo. Transportadoras veem os fretes públicos da plataforma e todos os próprios fretes; administradores veem todos os fretes.")
    @PreAuthorize("hasRole('CARRIER') or hasRole('ADMIN')")
    @GetMapping("/all")
    fun listAll(authentication: Authentication, @PageableDefault(size = 10) pageable: Pageable): ResponseEntity<Page<FreightSummaryResponse>> {
        val isAdmin = authentication.authorities.any { authority -> authority.authority == "ROLE_ADMIN" }
        val freights = if (isAdmin) {
            freightService.listAll(pageable)
        } else {
            freightService.listVisibleToCarrier(UUID.fromString(authentication.name), pageable)
        }

        return ResponseEntity.ok(freights)
    }

    @Operation(summary = "Meus fretes (transportadora)", description = "Retorna os fretes criados pela transportadora autenticada, independente do status.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Fretes da transportadora retornados",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Meus fretes",
                    value = """{
  "content": [ $FREIGHT_SUMMARY_EXAMPLE ],
  "totalElements": 8,
  "totalPages": 1,
  "size": 10,
  "number": 0
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER')")
    @GetMapping("/mine")
    fun listMine(
        authentication: Authentication,
        @RequestParam(required = false) userLatitude: Double?,
        @RequestParam(required = false) userLongitude: Double?,
        @PageableDefault(size = 10) pageable: Pageable
    ): ResponseEntity<Page<FreightSummaryResponse>> =
        ResponseEntity.ok(
            freightService.listByCarrier(
                UUID.fromString(authentication.name),
                pageable,
                userLatitude,
                userLongitude
            )
        )

    @Operation(summary = "Fretes atribuídos (motorista)", description = "Retorna os fretes nos quais o motorista autenticado está vinculado.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Fretes do motorista retornados",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Fretes atribuídos",
                    value = """{
  "content": [ $FREIGHT_SUMMARY_EXAMPLE ],
  "totalElements": 3,
  "totalPages": 1,
  "size": 10,
  "number": 0
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])])
    ])
    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/assigned")
    fun listAssigned(
        authentication: Authentication,
        @RequestParam(required = false) userLatitude: Double?,
        @RequestParam(required = false) userLongitude: Double?,
        @PageableDefault(size = 10) pageable: Pageable
    ): ResponseEntity<Page<FreightSummaryResponse>> =
        ResponseEntity.ok(
            freightService.listByDriver(
                UUID.fromString(authentication.name),
                pageable,
                userLatitude,
                userLongitude
            )
        )

    @Operation(summary = "Detalhe do frete", description = "Retorna todas as informações de um frete pelo ID.")
    @Parameter(name = "id", description = "UUID do frete", required = true, example = "f5555555-0000-0000-0000-000000000001")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Frete retornado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = FreightResponse::class),
                examples = [ExampleObject(name = "Frete detalhado", value = FREIGHT_DETAIL_EXAMPLE)]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Frete não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Freight not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER') or hasRole('DRIVER') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    fun getById(authentication: Authentication, @PathVariable id: UUID): ResponseEntity<FreightResponse> =
        ResponseEntity.ok(freightService.getById(id, authentication.currentDriverId()))

    @Operation(summary = "Criar frete", description = "Cria um novo frete com status PENDENTE (PUBLISHED), visível para busca.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = FreightRequest::class),
            examples = [ExampleObject(
                name = "Novo frete",
                value = """{
  "originLocation": "São Paulo - SP",
  "pickupAddress": "Av. Paulista, 1000 - Bela Vista",
  "destinationLocation": "Rio de Janeiro - RJ",
  "deliveryAddress": "Av. Brasil, 500 - Centro",
  "pickupDate": "2025-03-20",
  "pickupTime": "08:00",
  "deliveryDate": "2025-03-21",
  "deliveryTime": "18:00",
  "cargoType": "Eletrônicos",
  "cargoDescription": "Notebooks e tablets embalados",
  "weightKg": 1200.0,
  "volumeM3": 8.5,
  "merchandiseValue": 150000.00,
  "cargoNotes": "Carga frágil",
  "requiredVehicleType": "TRUCK",
  "requiredBodyType": "BOX",
  "requiresTracker": true,
  "requiresVerifiedDriver": true,
  "driverNotes": "Motorista deve ter experiência com carga eletrônica",
  "freightValue": 3500.00,
  "negotiable": false,
  "advance": 1000.00,
  "balance": 2500.00,
  "tollIncluded": true,
  "paymentMethod": "PIX",
  "responsibleName": "Carlos Oliveira",
  "responsibleWhatsapp": "+5511999990001",
  "responsibleEmail": "carlos@transbrasil.com.br",
  "responsibleJobTitle": "Gerente de Operações",
  "additionalContacts": [
    { "name": "Ana Financeiro", "whatsapp": "+5511977770001", "email": "ana@transbrasil.com.br", "jobTitle": "Analista Financeiro" }
  ]
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "201",
            description = "Frete criado com sucesso (status: PUBLISHED)",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = FreightResponse::class),
                examples = [ExampleObject(name = "Frete criado", value = FREIGHT_DETAIL_EXAMPLE)]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "originLocation: size must be between 0 and 150" }"""
            )])]),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Transportadora não encontrada",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Carrier not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER')")
    @PostMapping
    fun create(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: FreightRequest): ResponseEntity<FreightResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(freightService.create(UUID.fromString(authentication.name), request))

    @Operation(summary = "Atualizar frete", description = "Atualiza os dados de um frete nos status DRAFT ou PUBLISHED.")
    @Parameter(name = "id", description = "UUID do frete", required = true, example = "f5555555-0000-0000-0000-000000000001")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = FreightRequest::class),
            examples = [ExampleObject(
                name = "Atualização",
                value = """{
  "originLocation": "Campinas - SP",
  "pickupAddress": "Rua das Flores, 200 - Centro",
  "destinationLocation": "Belo Horizonte - MG",
  "deliveryAddress": "Av. do Contorno, 1500 - Savassi",
  "pickupDate": "2025-03-22",
  "pickupTime": "07:00",
  "deliveryDate": "2025-03-23",
  "deliveryTime": "17:00",
  "cargoType": "Alimentos",
  "cargoDescription": "Produtos não perecíveis",
  "weightKg": 5000.0,
  "volumeM3": 20.0,
  "merchandiseValue": 30000.00,
  "cargoNotes": null,
  "requiredVehicleType": "TRUCK",
  "requiredBodyType": "DRY_CARGO",
  "requiresTracker": false,
  "requiresVerifiedDriver": false,
  "driverNotes": null,
  "freightValue": 2800.00,
  "negotiable": true,
  "advance": 800.00,
  "balance": 2000.00,
  "tollIncluded": false,
  "paymentMethod": "Transferência",
  "responsibleName": "Carlos Oliveira",
  "responsibleWhatsapp": "+5511999990001",
  "responsibleEmail": "carlos@transbrasil.com.br",
  "responsibleJobTitle": "Gerente",
  "additionalContacts": []
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Frete atualizado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = FreightResponse::class),
                examples = [ExampleObject(name = "Frete atualizado", value = FREIGHT_DETAIL_EXAMPLE)]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "originLocation: size must be between 0 and 150" }"""
            )])]),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou frete de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Frete não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Freight not found" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "Frete não pode ser editado no status atual",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Cannot edit a freight in status COMPLETED" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER')")
    @PutMapping("/{id}")
    fun update(authentication: Authentication, @PathVariable id: UUID, @Valid @org.springframework.web.bind.annotation.RequestBody request: FreightRequest): ResponseEntity<FreightResponse> =
        ResponseEntity.ok(freightService.update(UUID.fromString(authentication.name), id, request))

    @Operation(summary = "Publicar frete", description = "Publica um frete com status DRAFT, tornando-o visível para os motoristas.")
    @Parameter(name = "id", description = "UUID do frete a ser publicado", required = true, example = "f5555555-0000-0000-0000-000000000001")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Frete publicado com sucesso (status: PUBLISHED)",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = FreightResponse::class),
                examples = [ExampleObject(name = "Frete publicado", value = FREIGHT_DETAIL_EXAMPLE)]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou frete de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Frete não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Freight not found" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "Somente rascunhos podem ser publicados",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Only drafts can be published" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER')")
    @PatchMapping("/{id}/publish")
    fun publish(authentication: Authentication, @PathVariable id: UUID): ResponseEntity<FreightResponse> =
        ResponseEntity.ok(freightService.publish(UUID.fromString(authentication.name), id))

    @Operation(summary = "Cancelar frete", description = "Cancela um frete que não esteja já cancelado ou finalizado.")
    @Parameter(name = "id", description = "UUID do frete a ser cancelado", required = true, example = "f5555555-0000-0000-0000-000000000001")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Frete cancelado com sucesso (status: CANCELLED)",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = FreightResponse::class),
                examples = [ExampleObject(
                    name = "Frete cancelado",
                    value = """{
  "id": "f5555555-0000-0000-0000-000000000001",
  "code": "FRT-20250315-A1B2C3D4",
  "status": "CANCELLED"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou frete de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Frete não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Freight not found" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "Frete já cancelado ou finalizado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Cannot cancel a freight in status COMPLETED" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER')")
    @PatchMapping("/{id}/cancel")
    fun cancel(authentication: Authentication, @PathVariable id: UUID): ResponseEntity<FreightResponse> =
        ResponseEntity.ok(freightService.cancel(UUID.fromString(authentication.name), id))

    @Operation(summary = "Atualizar status do frete", description = "Permite que a transportadora responsável altere o status para Pendente, Atribuída ou Finalizada. Motoristas só podem finalizar fretes vinculados a eles.")
    @PreAuthorize("hasRole('CARRIER') or hasRole('DRIVER')")
    @PatchMapping("/{id}/status")
    fun updateStatus(
        authentication: Authentication,
        @PathVariable id: UUID,
        @Valid @org.springframework.web.bind.annotation.RequestBody request: FreightStatusUpdateRequest
    ): ResponseEntity<FreightResponse> {
        val userId = UUID.fromString(authentication.name)
        return when {
            authentication.hasRole("CARRIER") -> ResponseEntity.ok(
                freightService.updateStatusByCarrier(userId, id, request)
            )
            authentication.hasRole("DRIVER") -> ResponseEntity.ok(
                freightService.updateStatusByDriver(userId, id, request.status)
            )
            else -> throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        }
    }

    @Operation(summary = "Vincular motorista ao frete", description = "Vincula um motorista por CPF ao frete da transportadora autenticada, desde que o motorista não tenha outro frete atribuído e não finalizado.")
    @PreAuthorize("hasRole('CARRIER')")
    @PatchMapping("/{id}/drivers")
    fun assignDriver(
        authentication: Authentication,
        @PathVariable id: UUID,
        @Valid @org.springframework.web.bind.annotation.RequestBody request: FreightDriverAssignRequest
    ): ResponseEntity<FreightResponse> =
        ResponseEntity.ok(
            freightService.assignDriverByCarrier(UUID.fromString(authentication.name), id, request.driverCpf)
        )

    private fun Authentication.hasRole(role: String): Boolean =
        authorities.any { authority -> authority.authority == "ROLE_$role" }

    private fun Authentication.currentDriverId(): UUID? =
        if (hasRole("DRIVER")) UUID.fromString(name) else null
}
