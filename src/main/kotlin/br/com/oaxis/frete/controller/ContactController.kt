package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.ContactRequest
import br.com.oaxis.frete.dto.ContactResponse
import br.com.oaxis.frete.service.ContactService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Contacts", description = "Gerenciamento de contatos da transportadora")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/contacts")
@PreAuthorize("hasRole('CARRIER')")
class ContactController(private val contactService: ContactService) {

    @Operation(summary = "Listar contatos", description = "Retorna todos os contatos cadastrados pela transportadora autenticada.")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Lista de contatos retornada com sucesso",
            content = [Content(
                mediaType = "application/json",
                array = ArraySchema(schema = Schema(implementation = ContactResponse::class)),
                examples = [ExampleObject(
                    name = "Contatos",
                    value = """[
  {
    "id": "d3333333-0000-0000-0000-000000000001",
    "name": "Carlos Oliveira",
    "whatsapp": "+5511977770001",
    "email": "carlos@transbrasil.com.br",
    "jobTitle": "Gerente de Operações",
    "mainContact": true,
    "createdAt": "2025-01-20T09:00:00"
  },
  {
    "id": "d3333333-0000-0000-0000-000000000002",
    "name": "Ana Costa",
    "whatsapp": "+5511977770002",
    "email": null,
    "jobTitle": "Assistente",
    "mainContact": false,
    "createdAt": "2025-01-21T14:00:00"
  }
]"""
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
    @GetMapping
    fun list(authentication: Authentication): ResponseEntity<List<ContactResponse>> =
        ResponseEntity.ok(contactService.listByCarrier(UUID.fromString(authentication.name)))

    @Operation(summary = "Criar contato", description = "Cadastra um novo contato para a transportadora autenticada.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ContactRequest::class),
            examples = [ExampleObject(
                name = "Novo contato",
                value = """{
  "name": "Carlos Oliveira",
  "whatsapp": "+5511977770001",
  "email": "carlos@transbrasil.com.br",
  "jobTitle": "Gerente de Operações",
  "mainContact": true
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "201",
            description = "Contato criado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ContactResponse::class),
                examples = [ExampleObject(
                    name = "Contato criado",
                    value = """{
  "id": "d3333333-0000-0000-0000-000000000001",
  "name": "Carlos Oliveira",
  "whatsapp": "+5511977770001",
  "email": "carlos@transbrasil.com.br",
  "jobTitle": "Gerente de Operações",
  "mainContact": true,
  "createdAt": "2025-01-20T09:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "name: must not be blank" }"""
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
    @PostMapping
    fun create(authentication: Authentication, @Valid @org.springframework.web.bind.annotation.RequestBody request: ContactRequest): ResponseEntity<ContactResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(contactService.create(UUID.fromString(authentication.name), request))

    @Operation(summary = "Atualizar contato", description = "Atualiza os dados de um contato da transportadora autenticada.")
    @Parameter(name = "id", description = "UUID do contato a ser atualizado", required = true, example = "d3333333-0000-0000-0000-000000000001")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ContactRequest::class),
            examples = [ExampleObject(
                name = "Atualização",
                value = """{
  "name": "Carlos Oliveira Atualizado",
  "whatsapp": "+5511977770003",
  "email": "carlos.novo@transbrasil.com.br",
  "jobTitle": "Diretor de Operações",
  "mainContact": true
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Contato atualizado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ContactResponse::class),
                examples = [ExampleObject(
                    name = "Contato atualizado",
                    value = """{
  "id": "d3333333-0000-0000-0000-000000000001",
  "name": "Carlos Oliveira Atualizado",
  "whatsapp": "+5511977770003",
  "email": "carlos.novo@transbrasil.com.br",
  "jobTitle": "Diretor de Operações",
  "mainContact": true,
  "createdAt": "2025-01-20T09:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "name: must not be blank" }"""
            )])]),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou contato de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Contato não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Contact not found" }"""
            )])])
    ])
    @PutMapping("/{id}")
    fun update(authentication: Authentication, @PathVariable id: UUID, @Valid @org.springframework.web.bind.annotation.RequestBody request: ContactRequest): ResponseEntity<ContactResponse> =
        ResponseEntity.ok(contactService.update(UUID.fromString(authentication.name), id, request))

    @Operation(summary = "Remover contato", description = "Remove um contato da transportadora autenticada.")
    @Parameter(name = "id", description = "UUID do contato a ser removido", required = true, example = "d3333333-0000-0000-0000-000000000002")
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Contato removido com sucesso"),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou contato de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Contato não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Contact not found" }"""
            )])])
    ])
    @DeleteMapping("/{id}")
    fun delete(authentication: Authentication, @PathVariable id: UUID): ResponseEntity<Void> {
        contactService.delete(UUID.fromString(authentication.name), id)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Definir contato principal", description = "Define um contato como principal, removendo essa marcação dos demais.")
    @Parameter(name = "id", description = "UUID do contato a ser definido como principal", required = true, example = "d3333333-0000-0000-0000-000000000001")
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Contato principal definido com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = ContactResponse::class),
                examples = [ExampleObject(
                    name = "Contato principal",
                    value = """{
  "id": "d3333333-0000-0000-0000-000000000001",
  "name": "Carlos Oliveira",
  "whatsapp": "+5511977770001",
  "email": "carlos@transbrasil.com.br",
  "jobTitle": "Gerente de Operações",
  "mainContact": true,
  "createdAt": "2025-01-20T09:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "401", description = "Não autenticado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido" }"""
            )])]),
        ApiResponse(responseCode = "403", description = "Sem permissão ou contato de outra transportadora",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 403, "error": "Forbidden", "message": "Access denied" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Contato não encontrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Contact not found" }"""
            )])])
    ])
    @PatchMapping(value = ["/{id}/set-main", "/{id}/main"])
    fun setMain(authentication: Authentication, @PathVariable id: UUID): ResponseEntity<ContactResponse> =
        ResponseEntity.ok(contactService.setMain(UUID.fromString(authentication.name), id))
}
