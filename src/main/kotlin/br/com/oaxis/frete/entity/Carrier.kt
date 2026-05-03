package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.CarrierStatusConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "transportadora")
class Carrier(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "cnpj", nullable = false, unique = true, length = 18)
    var cnpj: String,

    @Column(name = "razao_social", nullable = false)
    var legalName: String,

    @Column(name = "nome_fantasia")
    var tradeName: String? = null,

    @Column(name = "email", nullable = false, unique = true)
    var email: String,

    @Column(name = "whatsapp", length = 20)
    var whatsapp: String? = null,

    @Column(name = "senha_hash", nullable = false)
    var passwordHash: String,

    @Column(name = "is_admin", nullable = false)
    var isAdmin: Boolean = false,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plano_id")
    var plan: Plan? = null,

    @Column(name = "status", nullable = false)
    @Convert(converter = CarrierStatusConverter::class)
    var status: CarrierStatus = CarrierStatus.AWAITING_CONFIRMATION,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null,

    @Column(name = "excluido_em")
    var deletedAt: LocalDateTime? = null
)

enum class CarrierStatus {
    ACTIVE, INACTIVE, SUSPENDED, AWAITING_CONFIRMATION
}
