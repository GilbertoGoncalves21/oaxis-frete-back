---
name: oaxis-fretes-backend-kotlin-guardrails
description: 'Use when implementing, refactoring, reviewing, or debugging Kotlin Spring Boot 3 backend changes for the Oaxis Fretes/TMS platform. Applies clean architecture, REST APIs, JWT security, PostgreSQL, Flyway, validation, multitenancy-ready design, explicit English error messages, unit tests, no Any usage, and public-before-private alphabetical function ordering.'
argument-hint: 'Describe the backend change, module, endpoint, entity, service, repository, security rule, or integration to work on.'
---

# Oaxis Fretes Backend Kotlin Guardrails

Use this skill for backend work in the Oaxis Fretes/TMS platform when the task touches Kotlin, Spring Boot, controllers, services, repositories, entities, DTOs, security, authentication, authorization, multitenancy, file upload, WebSocket, notifications, payments, tracking, freight operations, or regression validation.

## What This Skill Produces

- Backend code aligned with Kotlin, Spring Boot 3, Java 17 and clean architecture principles.
- REST APIs with clear contracts, typed DTOs, validation and predictable responses.
- Secure authentication and authorization using JWT, refresh token rotation and HttpOnly cookies when applicable.
- PostgreSQL persistence with Spring Data JPA.
- Database versioning using Flyway.
- Explicit English-facing errors in new or touched code.
- Strong typing, no `Any` usage in application code, and predictable function organization.
- Unit and integration tests for new or changed behavior.

## Project Facts

- Stack: Kotlin, Spring Boot 3, Java 17, PostgreSQL, Spring Data JPA, Spring Security.
- Build: Gradle Kotlin DSL.
- Database migration: Flyway.
- Validation: Jakarta Validation.
- Authentication: JWT access token and refresh token.
- API style: REST.
- Realtime: WebSocket/STOMP when required.
- File storage: S3-compatible storage when required.
- Frontend: Angular standalone application.
- Main domain: freight marketplace, TMS, drivers, vehicles, trips, tracking, financial controls, documents, notifications and backoffice.

## Core Backend Dependencies

Use these dependencies as the standard foundation:

- Spring Web
- Spring Security
- Spring Data JPA
- PostgreSQL Driver
- Flyway Migration
- Validation
- Spring Boot DevTools
- Spring Configuration Processor
- WebSocket when realtime features are required

Optional dependencies:

- Java Mail Sender for password recovery and transactional e-mails
- OAuth2 Resource Server when using Spring Security JWT resource server configuration
- Spring Data Redis for cache, sessions, token blocklist or realtime support
- Docker Compose Support only when the project will manage local infrastructure through Docker

## Kotlin Rules

- Use Kotlin idiomatically, but keep Spring compatibility.
- Use explicit return types for all public and private functions.
- Do not use `Any` or `Any?` in application code.
- Do not use platform types without null-safety review.
- Do not use `!!`.
- Do not use `lateinit` unless required by framework constraints.
- Prefer constructor injection.
- Prefer immutable values with `val`.
- Use `var` only when mutation is required.
- Use nullable types only when the domain really allows null.
- Prefer data classes for DTOs.
- Avoid data classes for JPA entities.
- Avoid default constructor values in entities when they hide invalid state.
- Do not place business rules inside extension functions unless they are pure and reusable.
- Extension functions must stay in `utils` or mapper files when reusable.
- Do not use companion objects as dumping grounds for constants.
- Constants must be centralized when reused.

## Architecture Rules

- Use layered architecture with clear responsibility boundaries.
- Controllers must only handle HTTP contract, authentication context, validation and delegation.
- Services must contain business rules.
- Repositories must only handle persistence queries.
- Entities must represent persistence state and relationships.
- DTOs must represent API input and output contracts.
- Mappers must convert between entities and DTOs when conversion becomes repetitive.
- Validators must hold reusable validation rules.
- Utils must hold pure reusable logic.
- Configuration classes must only configure infrastructure.
- Security classes must only handle authentication, authorization and token behavior.
- Do not place business rules inside controllers.
- Do not expose entities directly in API responses.
- Do not receive entities directly in API requests.
- Do not return raw maps unless there is a strong technical reason.
- Do not use `Any` in application code as a replacement for proper DTOs.
- Do not use generic collections without type parameters.
- Do not use magic strings for statuses, roles, permissions or errors.
- Prefer enums or constants for repeated domain values.

## Package Structure

Use this package organization as the preferred standard:

```txt
src/main/kotlin/br/com/oaxis/frete/
├── OaxisFretesApplication.kt
│
├── config/
│   ├── CorsConfig.kt
│   ├── JacksonConfig.kt
│   ├── OpenApiConfig.kt
│   └── WebSocketConfig.kt
│
├── core/
│   ├── exception/
│   │   ├── BusinessException.kt
│   │   ├── EntityNotFoundException.kt
│   │   ├── ForbiddenException.kt
│   │   ├── InvalidCredentialsException.kt
│   │   └── UnauthorizedException.kt
│   │
│   ├── handler/
│   │   └── GlobalExceptionHandler.kt
│   │
│   ├── response/
│   │   ├── ApiErrorResponse.kt
│   │   ├── ApiResponse.kt
│   │   └── PageResponse.kt
│   │
│   ├── security/
│   │   ├── CurrentUser.kt
│   │   ├── JwtAuthenticationFilter.kt
│   │   ├── JwtService.kt
│   │   ├── SecurityConfig.kt
│   │   └── UserPrincipal.kt
│   │
│   └── utils/
│       ├── DateUtils.kt
│       ├── DocumentUtils.kt
│       ├── StringUtils.kt
│       └── TokenUtils.kt
│
├── modules/
│   ├── auth/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── service/
│   │   └── validator/
│   │
│   ├── company/
│   ├── driver/
│   ├── vehicle/
│   ├── freight/
│   ├── proposal/
│   ├── trip/
│   ├── tracking/
│   ├── finance/
│   ├── document/
│   ├── notification/
│   ├── rating/
│   ├── complaint/
│   └── backoffice/
│
└── shared/
    ├── constants/
    ├── dto/
    ├── enums/
    ├── mapper/
    └── validator/