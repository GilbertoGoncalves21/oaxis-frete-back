package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.ChangePasswordRequest
import br.com.oaxis.frete.dto.DriverResponse
import br.com.oaxis.frete.dto.DriverUpdateRequest
import br.com.oaxis.frete.service.DriverService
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

@Tag(name = "Drivers", description = "Gerenciamento de motoristas")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/drivers")
class DriverController(private val driverService: DriverService) {

    @Operation(summary = "Obter dados do motorista autenticado", description = "Retorna o perfil completo do motorista logado.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Dados retornados com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = DriverResponse::class),
                examples = [ExampleObject(
                    name = "Motorista",
                    value = """{
  "id": "c2222222-0000-0000-0000-000000000001",
  "cpf": "123.456.789-00",
  "fullName": "João da Silva",
  "email": "joao.silva@email.com",
  "whatsapp": "+5511988880001",
  "status": "APPROVED",
  "createdAt": "2025-02-10T08:30:00"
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
        ApiResponse(responseCode = "404", description = "Motorista não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Driver not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/me")
    fun getMe(authentication: Authentication): ResponseEntity<DriverResponse> =
        ResponseEntity.ok(driverService.getById(UUID.fromString(authentication.name)))

    @Operation(summary = "Atualizar dados do motorista", description = "Atualiza as informações cadastrais do motorista autenticado.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = DriverUpdateRequest::class),
            examples = [ExampleObject(
                name = "Atualização",
                value = """{
  "fullName": "João da Silva Santos",
  "email": "joao.santos@email.com",
  "whatsapp": "+5511988880002"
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
                schema = Schema(implementation = DriverResponse::class),
                examples = [ExampleObject(
                    name = "Motorista atualizado",
                    value = """{
  "id": "c2222222-0000-0000-0000-000000000001",
  "cpf": "123.456.789-00",
  "fullName": "João da Silva Santos",
  "email": "joao.santos@email.com",
  "whatsapp": "+5511988880002",
  "status": "APPROVED",
  "createdAt": "2025-02-10T08:30:00"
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
        ApiResponse(responseCode = "404", description = "Motorista não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Driver not found" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "Email já em uso",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Email already in use" }"""
            )])])
    ])
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/me")
    fun update(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: DriverUpdateRequest): ResponseEntity<DriverResponse> =
        ResponseEntity.ok(driverService.update(UUID.fromString(authentication.name), request))

    @Operation(summary = "Alterar senha", description = "Altera a senha do motorista autenticado.")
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
        ApiResponse(responseCode = "404", description = "Motorista não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Driver not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/me/password")
    fun changePassword(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: ChangePasswordRequest): ResponseEntity<Void> {
        driverService.changePassword(UUID.fromString(authentication.name), request)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Cancelar conta", description = "Realiza o cancelamento (soft delete) da conta do motorista autenticado.")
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
        ApiResponse(responseCode = "404", description = "Motorista não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Driver not found" }"""
            )])])
    ])
    @PreAuthorize("hasRole('DRIVER')")
    @DeleteMapping("/me")
    fun cancelAccount(authentication: Authentication): ResponseEntity<Void> {
        driverService.cancelAccount(UUID.fromString(authentication.name))
        return ResponseEntity.noContent().build()
    }
}
