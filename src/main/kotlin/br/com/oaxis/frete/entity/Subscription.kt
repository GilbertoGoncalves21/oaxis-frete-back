package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.SubscriptionStatusConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "assinatura")
class Subscription(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportadora_id", nullable = false)
    var carrier: Carrier,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plano_id", nullable = false)
    var plan: Plan,

    @Column(name = "status", nullable = false)
    @Convert(converter = SubscriptionStatusConverter::class)
    var status: SubscriptionStatus = SubscriptionStatus.ACTIVE,

    @Column(name = "iniciado_em", nullable = false)
    var startedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "expira_em")
    var expiresAt: LocalDateTime? = null,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null
)

enum class SubscriptionStatus {
    ACTIVE, INACTIVE, CANCELLED, DEFAULTED
}
