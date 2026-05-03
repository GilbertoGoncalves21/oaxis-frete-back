package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.CodePurposeConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "codigo_verificacao")
class VerificationCode(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "tipo_entidade", nullable = false, length = 20)
    var entityType: String,

    @Column(name = "entidade_id", nullable = false)
    var entityId: UUID,

    @Column(name = "codigo", nullable = false, length = 10)
    var code: String,

    @Column(name = "finalidade", nullable = false)
    @Convert(converter = CodePurposeConverter::class)
    var purpose: CodePurpose,

    @Column(name = "utilizado", nullable = false)
    var used: Boolean = false,

    @Column(name = "expira_em", nullable = false)
    var expiresAt: LocalDateTime,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null
)

enum class CodePurpose {
    EMAIL_CONFIRMATION, PASSWORD_RECOVERY
}
