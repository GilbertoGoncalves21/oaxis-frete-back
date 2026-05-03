package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.AdminDashboardResponse
import br.com.oaxis.frete.dto.CarrierDashboardResponse
import br.com.oaxis.frete.dto.DriverDashboardResponse
import br.com.oaxis.frete.service.DashboardService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Dashboard", description = "Dados resumidos do dashboard por perfil")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/dashboard")
class DashboardController(private val dashboardService: DashboardService) {

    @Operation(
        summary = "Dashboard do ADMIN",
        description = "Retorna estatísticas gerais da plataforma para o administrador. Acessível apenas pelo papel ADMIN."
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dashboard retornado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = AdminDashboardResponse::class),
                examples = [ExampleObject(
                    name = "Admin dashboard",
                    value = """{
  "totalCarriers": 124,
  "totalDrivers": 853,
  "totalFreights": 2041,
  "activeFreights": 37,
  "completedFreights": 1890,
  "recentCarriers": [
    { "id": "b1111111-0000-0000-0000-000000000001", "cnpj": "12.345.678/0001-99", "legalName": "Trans Brasil Ltda", "tradeName": "Trans Brasil", "email": "contato@transbrasil.com.br", "whatsapp": "+5511999990001", "isAdmin": false, "status": "AWAITING_CONFIRMATION", "planId": null, "planName": null, "createdAt": "2025-03-18T10:00:00" }
  ],
  "recentDrivers": [
    { "id": "c2222222-0000-0000-0000-000000000001", "cpf": "123.456.789-00", "fullName": "João da Silva", "email": "joao@email.com", "whatsapp": "+5511988880001", "status": "PENDING", "createdAt": "2025-03-18T11:00:00" }
  ],
  "recentFreights": [
    { "id": "f5555555-0000-0000-0000-000000000001", "code": "FRT-20250318-X9Y8Z7W6", "originLocation": "São Paulo - SP", "destinationLocation": "Belo Horizonte - MG", "pickupDate": "2025-03-22", "deliveryDate": "2025-03-23", "cargoType": "Alimentos", "requiredVehicleType": "TRUCK", "freightValue": 2800.00, "negotiable": true, "status": "PUBLISHED", "carrierName": "Trans Brasil", "responsibleWhatsapp": "+5511999990001", "publishedAt": "2025-03-18T10:30:00" }
  ]
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão de administrador",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Acesso negado" }"""
            )])])
    ])
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    fun adminDashboard(): ResponseEntity<AdminDashboardResponse> =
        ResponseEntity.ok(dashboardService.getAdminDashboard())

    @Operation(
        summary = "Dashboard da transportadora",
        description = "Retorna estatísticas de fretes da transportadora autenticada."
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dashboard retornado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarrierDashboardResponse::class),
                examples = [ExampleObject(
                    name = "Carrier dashboard",
                    value = """{
  "myFreights": 18,
  "myActiveFreights": 4,
  "myCompletedFreights": 12,
  "totalPlatformFreights": 37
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
    @GetMapping("/carrier")
    fun carrierDashboard(authentication: Authentication): ResponseEntity<CarrierDashboardResponse> =
        ResponseEntity.ok(dashboardService.getCarrierDashboard(UUID.fromString(authentication.name)))

    @Operation(
        summary = "Dashboard do motorista",
        description = "Retorna fretes disponíveis e histórico resumido para o motorista autenticado."
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dashboard retornado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = DriverDashboardResponse::class),
                examples = [ExampleObject(
                    name = "Driver dashboard",
                    value = """{
  "availableFreights": 37,
  "myAssignedFreights": 5,
  "recentFreights": [
    { "id": "f5555555-0000-0000-0000-000000000001", "code": "FRT-20250315-A1B2C3D4", "originLocation": "São Paulo - SP", "destinationLocation": "Rio de Janeiro - RJ", "pickupDate": "2025-03-20", "deliveryDate": "2025-03-21", "cargoType": "Eletrônicos", "requiredVehicleType": "TRUCK", "freightValue": 3500.00, "negotiable": false, "status": "ACCEPTED", "carrierName": "Trans Brasil", "responsibleWhatsapp": "+5511999990001", "publishedAt": "2025-03-15T08:00:00" }
  ]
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
    @GetMapping("/driver")
    fun driverDashboard(authentication: Authentication): ResponseEntity<DriverDashboardResponse> =
        ResponseEntity.ok(dashboardService.getDriverDashboard(UUID.fromString(authentication.name)))
}
