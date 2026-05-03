package br.com.oaxis.frete.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "solicitacao_cancelamento")
class CancellationRequest(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "tipo_entidade", nullable = false, length = 20)
    var entityType: String,

    @Column(name = "entidade_id", nullable = false)
    var entityId: UUID,

    @Column(name = "motivo")
    var reason: String? = null,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null
)
