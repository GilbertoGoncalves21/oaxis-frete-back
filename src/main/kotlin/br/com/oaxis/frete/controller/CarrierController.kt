package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.CarrierResponse
import br.com.oaxis.frete.dto.CarrierUpdateRequest
import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.service.CarrierService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Carriers", description = "Gerenciamento de transportadoras")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/carriers")
class CarrierController(private val carrierService: CarrierService) {

    @Operation(summary = "Obter dados da transportadora autenticada", description = "Retorna o perfil completo da transportadora logada.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dados retornados com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarrierResponse::class),
                examples = [ExampleObject(
                    name = "Transportadora",
                    value = """{
  "id": "b1111111-0000-0000-0000-000000000001",
  "cnpj": "12.345.678/0001-99",
  "legalName": "Transportes Brasil Ltda",
  "tradeName": "Trans Brasil",
  "email": "contato@transbrasil.com.br",
  "whatsapp": "+5511999990001",
  "isAdmin": false,
  "status": "ACTIVE",
  "planId": "a0000000-0000-0000-0000-000000000002",
  "planName": "Transportadora",
  "createdAt": "2025-01-15T10:00:00"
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
            )])]),
        ApiResponse(responseCode = "404", description = "Transportadora não encontrada",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Carrier not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER') or hasRole('ADMIN')")
    @GetMapping("/me")
    fun getMe(authentication: Authentication): ResponseEntity<CarrierResponse> =
        ResponseEntity.ok(carrierService.getById(UUID.fromString(authentication.name)))

    @Operation(summary = "Atualizar dados da transportadora", description = "Atualiza as informações cadastrais da transportadora autenticada.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = CarrierUpdateRequest::class),
            examples = [ExampleObject(
                name = "Atualização",
                value = """{
  "legalName": "Transportes Brasil Ltda",
  "tradeName": "Trans Brasil 2025",
  "email": "novoemail@transbrasil.com.br",
  "whatsapp": "+5511999990002"
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dados atualizados com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarrierResponse::class),
                examples = [ExampleObject(
                    name = "Transportadora atualizada",
                    value = """{
  "id": "b1111111-0000-0000-0000-000000000001",
  "cnpj": "12.345.678/0001-99",
  "legalName": "Transportes Brasil Ltda",
  "tradeName": "Trans Brasil 2025",
  "email": "novoemail@transbrasil.com.br",
  "whatsapp": "+5511999990002",
  "isAdmin": false,
  "status": "ACTIVE",
  "planId": "a0000000-0000-0000-0000-000000000002",
  "planName": "Transportadora",
  "createdAt": "2025-01-15T10:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "email: must be a well-formed email address" }"""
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
            )])]),
        ApiResponse(responseCode = "409", description = "Email já em uso",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Email already in use" }"""
            )])])
    ])
    @PreAuthorize("hasRole('CARRIER') or hasRole('ADMIN')")
    @PutMapping("/me")
    fun update(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: CarrierUpdateRequest): ResponseEntity<CarrierResponse> =
        ResponseEntity.ok(carrierService.update(UUID.fromString(authentication.name), request))

    @Operation(summary = "Alterar senha", description = "Altera a senha da transportadora autenticada.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ChangePasswordRequest::class),
            examples = [ExampleObject(
                name = "Troca de senha",
                value = """{
  "currentPassword": "senhaAtual123",
  "newPassword": "novaSenha456",
  "confirmPassword": "novaSenha456"
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Senha alterada com sucesso"),
        ApiResponse(responseCode = "400", description = "Senhas não conferem",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Passwords do not match" }"""
            )])]),
        ApiResponse(responseCode = "401", description = "Senha atual incorreta ou não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Current password is incorrect" }"""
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
    @PatchMapping("/me/password")
    fun changePassword(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: ChangePasswordRequest): ResponseEntity<Void> {
        carrierService.changePassword(UUID.fromString(authentication.name), request)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Cancelar conta", description = "Realiza o cancelamento (soft delete) da conta da transportadora autenticada.")
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Conta cancelada com sucesso"),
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
    @DeleteMapping("/me")
    fun cancelAccount(authentication: Authentication): ResponseEntity<Void> {
        carrierService.cancelAccount(UUID.fromString(authentication.name))
        return ResponseEntity.noContent().build()
    }
}
