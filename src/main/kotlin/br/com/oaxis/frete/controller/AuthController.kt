package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.*
import br.com.oaxis.frete.security.CookieService
import br.com.oaxis.frete.security.JwtTokenProvider
import br.com.oaxis.frete.service.AuthService
import br.com.oaxis.frete.service.CarrierService
import br.com.oaxis.frete.service.DriverService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@Tag(name = "Auth", description = "Endpoints de autenticação e gerenciamento de sessão")
@RestController
@RequestMapping("/v1/auth")
class AuthController(
    private val authService: AuthService,
    private val jwtTokenProvider: JwtTokenProvider,
    private val cookieService: CookieService,
    private val carrierService: CarrierService,
    private val driverService: DriverService
) {

    @Operation(
        summary = "Login de empresa",
        description = "Autentica uma empresa (transportadora) com e-mail e senha. Retorna os dados da sessão e define cookies de acesso."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = CompanyLoginRequest::class),
            examples = [ExampleObject(
                name = "Exemplo",
                value = """{ "email": "contato@transportadora.com.br", "password": "Senha@123" }"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Login realizado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = AuthResponse::class),
                examples = [ExampleObject(
                    name = "Empresa autenticada",
                    value = """{
  "user": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "name": "Transportadora Rápida",
    "email": "contato@transportadora.com.br",
    "role": "CARRIER",
    "accountType": "COMPANY",
    "companyId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "companyName": "Transportadora Rápida"
  }
}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "400",
            description = "Requisição inválida — campos obrigatórios ausentes ou mal formatados",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Campo ausente",
                    value = """{"status": 400, "error": "Bad Request", "message": "email: must not be blank"}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Credenciais inválidas",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Credenciais inválidas",
                    value = """{"status": 401, "error": "Unauthorized", "message": "Credenciais inválidas. Verifique os dados e tente novamente."}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "403",
            description = "Conta da transportadora sem acesso liberado",
            content = [Content(
                mediaType = "application/json",
                examples = [
                    ExampleObject(
                        name = "E-mail pendente",
                        value = """{"status": 403, "error": "Forbidden", "message": "Confirme seu e-mail antes de acessar a plataforma."}"""
                    ),
                    ExampleObject(
                        name = "Conta suspensa",
                        value = """{"status": 403, "error": "Forbidden", "message": "Conta de transportadora suspensa. Entre em contato com o suporte."}"""
                    )
                ]
            )]
        )
    ])
    @PostMapping("/login/company")
    fun loginCompany(
        @RequestBody @Valid request: CompanyLoginRequest,
        response: HttpServletResponse
    ): ResponseEntity<AuthResponse> {
        val authResponse = authService.loginCompany(request)
        val claims = mapOf("role" to authResponse.user.role, "accountType" to authResponse.user.accountType)
        val accessToken = jwtTokenProvider.generateAccessToken(authResponse.user.id, claims)
        val refreshToken = jwtTokenProvider.generateRefreshToken(authResponse.user.id)
        cookieService.setAccessTokenCookie(response, accessToken)
        cookieService.setRefreshTokenCookie(response, refreshToken)
        return ResponseEntity.ok(authResponse)
    }

    @Operation(
        summary = "Login de motorista",
        description = "Autentica um motorista com CPF e senha. Retorna os dados da sessão e define cookies de acesso."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = DriverLoginRequest::class),
            examples = [ExampleObject(
                name = "Exemplo",
                value = """{ "cpf": "123.456.789-09", "password": "Senha@123" }"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Login realizado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = AuthResponse::class),
                examples = [ExampleObject(
                    name = "Motorista autenticado",
                    value = """{
  "user": {
    "id": "f9e8d7c6-b5a4-3210-fedc-ba9876543210",
    "name": "João da Silva",
    "cpf": "123.456.789-09",
    "role": "DRIVER",
    "accountType": "DRIVER"
  }
}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "400",
            description = "Requisição inválida — campos obrigatórios ausentes ou mal formatados",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Campo ausente",
                    value = """{"status": 400, "error": "Bad Request", "message": "cpf: must not be blank"}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Credenciais inválidas",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Não autorizado",
                    value = """{"status": 401, "error": "Unauthorized", "message": "Credenciais inválidas. Verifique os dados e tente novamente."}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "403",
            description = "Cadastro de motorista sem acesso liberado",
            content = [Content(
                mediaType = "application/json",
                examples = [
                    ExampleObject(
                        name = "Aguardando aprovação",
                        value = """{"status": 403, "error": "Forbidden", "message": "Cadastro de motorista aguardando aprovação."}"""
                    ),
                    ExampleObject(
                        name = "Conta bloqueada",
                        value = """{"status": 403, "error": "Forbidden", "message": "Conta de motorista bloqueada. Entre em contato com o suporte."}"""
                    )
                ]
            )]
        )
    ])
    @PostMapping("/login/driver")
    fun loginDriver(
        @RequestBody @Valid request: DriverLoginRequest,
        response: HttpServletResponse
    ): ResponseEntity<AuthResponse> {
        val authResponse = authService.loginDriver(request)
        val claims = mapOf("role" to authResponse.user.role, "accountType" to authResponse.user.accountType)
        val accessToken = jwtTokenProvider.generateAccessToken(authResponse.user.id, claims)
        val refreshToken = jwtTokenProvider.generateRefreshToken(authResponse.user.id)
        cookieService.setAccessTokenCookie(response, accessToken)
        cookieService.setRefreshTokenCookie(response, refreshToken)
        return ResponseEntity.ok(authResponse)
    }

    @Operation(
        summary = "Dados da sessão atual",
        description = "Retorna os dados do usuário autenticado com base no token JWT.",
        security = [SecurityRequirement(name = "bearerAuth"), SecurityRequirement(name = "cookieAuth")]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "200",
            description = "Sessão retornada com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = AuthResponse::class),
                examples = [
                    ExampleObject(
                        name = "Sessão de empresa",
                        value = """{
  "user": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "name": "Transportadora Rápida",
    "email": "contato@transportadora.com.br",
    "role": "CARRIER",
    "accountType": "COMPANY",
    "companyId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "companyName": "Transportadora Rápida"
  }
}"""
                    ),
                    ExampleObject(
                        name = "Sessão de motorista",
                        value = """{
  "user": {
    "id": "f9e8d7c6-b5a4-3210-fedc-ba9876543210",
    "name": "João da Silva",
    "cpf": "123.456.789-09",
    "role": "DRIVER",
    "accountType": "DRIVER"
  }
}"""
                    )
                ]
            )]
        ),
        ApiResponse(
            responseCode = "401",
            description = "Não autenticado",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Não autenticado",
                    value = """{"status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido"}"""
                )]
            )]
        )
    ])
    @GetMapping("/me")
    fun getMe(authentication: Authentication?): ResponseEntity<AuthResponse> {
        if (authentication == null || authentication is AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        }
        val accountType = authentication.authorities
            .find { it.authority.startsWith("TYPE_") }
            ?.authority
            ?.removePrefix("TYPE_")
            ?: "USER"
        return ResponseEntity.ok(authService.getSession(authentication.name, accountType))
    }

    @Operation(
        summary = "Logout",
        description = "Encerra a sessão do usuário limpando os cookies de autenticação.",
        security = [SecurityRequirement(name = "bearerAuth"), SecurityRequirement(name = "cookieAuth")]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Logout efetuado com sucesso", content = [Content()]),
        ApiResponse(
            responseCode = "401",
            description = "Não autenticado",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    name = "Não autenticado",
                    value = """{"status": 401, "error": "Unauthorized", "message": "Token ausente ou inválido"}"""
                )]
            )]
        )
    ])
    @PostMapping("/logout")
    fun logout(response: HttpServletResponse): ResponseEntity<Void> {
        cookieService.clearAuthCookies(response)
        return ResponseEntity.noContent().build()
    }

    // ─── Registration ────────────────────────────────────────────────────────

    @Operation(summary = "Cadastro de transportadora", description = "Registra uma nova transportadora na plataforma. A conta é criada com status AWAITING_CONFIRMATION até que o e-mail seja verificado.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = CarrierRegisterRequest::class),
            examples = [ExampleObject(
                name = "Nova transportadora",
                value = """{
  "cnpj": "12.345.678/0001-99",
  "legalName": "Transportes Brasil Ltda",
  "tradeName": "Trans Brasil",
  "email": "contato@transbrasil.com.br",
  "whatsapp": "+5511999990001",
  "password": "Senha@123",
  "confirmPassword": "Senha@123"
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "201",
            description = "Transportadora cadastrada com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = CarrierResponse::class),
                examples = [ExampleObject(
                    name = "Transportadora criada",
                    value = """{
  "id": "b1111111-0000-0000-0000-000000000001",
  "cnpj": "12.345.678/0001-99",
  "legalName": "Transportes Brasil Ltda",
  "tradeName": "Trans Brasil",
  "email": "contato@transbrasil.com.br",
  "whatsapp": "+5511999990001",
  "isAdmin": false,
  "status": "AWAITING_CONFIRMATION",
  "planId": null,
  "planName": null,
  "createdAt": "2025-03-18T10:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos ou senhas não conferem",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Passwords do not match" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "E-mail ou CNPJ já cadastrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "Email already in use" }"""
            )])])
    ])
    @PostMapping("/register/company")
    fun registerCompany(@Valid @RequestBody request: CarrierRegisterRequest): ResponseEntity<CarrierResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(carrierService.register(request))

    @Operation(summary = "Cadastro de motorista", description = "Registra um novo motorista na plataforma. A conta é criada com status PENDING até aprovação.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = DriverRegisterRequest::class),
            examples = [ExampleObject(
                name = "Novo motorista",
                value = """{
  "cpf": "123.456.789-09",
  "fullName": "João da Silva",
  "email": "joao.silva@email.com",
  "whatsapp": "+5511988880001",
  "password": "Senha@123",
  "confirmPassword": "Senha@123"
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(
            responseCode = "201",
            description = "Motorista cadastrado com sucesso",
            content = [Content(
                mediaType = "application/json",
                schema = Schema(implementation = DriverResponse::class),
                examples = [ExampleObject(
                    name = "Motorista criado",
                    value = """{
  "id": "c2222222-0000-0000-0000-000000000001",
  "cpf": "123.456.789-09",
  "fullName": "João da Silva",
  "email": "joao.silva@email.com",
  "whatsapp": "+5511988880001",
  "status": "PENDING",
  "createdAt": "2025-03-18T11:00:00"
}"""
                )]
            )]
        ),
        ApiResponse(responseCode = "400", description = "Dados inválidos ou senhas não conferem",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Passwords do not match" }"""
            )])]),
        ApiResponse(responseCode = "409", description = "CPF ou e-mail já cadastrado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 409, "error": "Conflict", "message": "CPF already in use" }"""
            )])])
    ])
    @PostMapping("/register/driver")
    fun registerDriver(@Valid @RequestBody request: DriverRegisterRequest): ResponseEntity<DriverResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(driverService.register(request))

    // ─── Email verification ───────────────────────────────────────────────────

    @Operation(summary = "Verificar e-mail", description = "Verifica o e-mail do usuário (transportadora ou motorista) através do código enviado por e-mail.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = VerifyEmailRequest::class),
            examples = [ExampleObject(
                name = "Verificação",
                value = """{ "entityId": "b1111111-0000-0000-0000-000000000001", "code": "A1B2C3" }"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "E-mail verificado com sucesso"),
        ApiResponse(responseCode = "400", description = "Código inválido ou expirado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Invalid or expired verification code" }"""
            )])]),
        ApiResponse(responseCode = "404", description = "Entidade não encontrada",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 404, "error": "Not Found", "message": "Entity not found" }"""
            )])])
    ])
    @PostMapping("/verify-email")
    fun verifyEmail(@Valid @RequestBody request: VerifyEmailRequest): ResponseEntity<Void> {
        authService.verifyEmail(request)
        return ResponseEntity.noContent().build()
    }

    // ─── Password recovery ────────────────────────────────────────────────────

    @Operation(summary = "Esqueci minha senha", description = "Inicia o fluxo de recuperação de senha. Envia um código para o e-mail do usuário.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ForgotPasswordRequest::class),
            examples = [ExampleObject(
                name = "Recuperação",
                value = """{ "email": "contato@transbrasil.com.br", "document": "12.345.678/0001-99" }"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Código de recuperação enviado por e-mail (se o cadastro existir)"),
        ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "email: must not be blank" }"""
            )])])
    ])
    @PostMapping("/forgot-password")
    fun forgotPassword(@Valid @RequestBody request: ForgotPasswordRequest): ResponseEntity<Void> {
        authService.forgotPassword(request)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Validar código de recuperação", description = "Valida o código de recuperação de senha recebido por e-mail. Não consome o código — usado para o usuário avançar para a tela de nova senha após confirmar que o código está correto.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ValidateRecoveryCodeRequest::class),
            examples = [ExampleObject(
                name = "Validação",
                value = """{ "email": "contato@transbrasil.com.br", "code": "A1B2C3" }"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Código válido"),
        ApiResponse(responseCode = "400", description = "Código inválido ou expirado",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Invalid or expired verification code" }"""
            )])])
    ])
    @PostMapping("/validate-recovery-code")
    fun validateRecoveryCode(@Valid @RequestBody request: ValidateRecoveryCodeRequest): ResponseEntity<Void> {
        authService.validateRecoveryCode(request)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Redefinir senha", description = "Redefine a senha do usuário usando o código de verificação recebido por e-mail.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        required = true,
        content = [Content(
            mediaType = "application/json",
            schema = Schema(implementation = ResetPasswordRequest::class),
            examples = [ExampleObject(
                name = "Redefinição",
                value = """{
  "email": "contato@transbrasil.com.br",
  "code": "A1B2C3",
  "newPassword": "NovaSenha@456",
  "confirmPassword": "NovaSenha@456"
}"""
            )]
        )]
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "204", description = "Senha redefinida com sucesso"),
        ApiResponse(responseCode = "400", description = "Código inválido, expirado ou senhas não conferem",
            content = [Content(mediaType = "application/json", examples = [ExampleObject(
                value = """{ "status": 400, "error": "Bad Request", "message": "Passwords do not match" }"""
            )])])
    ])
    @PostMapping("/reset-password")
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest): ResponseEntity<Void> {
        authService.resetPassword(request)
        return ResponseEntity.noContent().build()
    }
}
