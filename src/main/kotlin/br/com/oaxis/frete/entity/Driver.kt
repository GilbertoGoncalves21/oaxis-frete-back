package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.DriverStatusConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "motorista")
class Driver(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "cpf", nullable = false, unique = true, length = 14)
    var cpf: String,

    @Column(name = "nome_completo", nullable = false)
    var fullName: String,

    @Column(name = "email", nullable = false, unique = true)
    var email: String,

    @Column(name = "whatsapp", length = 20)
    var whatsapp: String? = null,

    @Column(name = "senha_hash", nullable = false)
    var passwordHash: String,

    @Column(name = "status", nullable = false)
    @Convert(converter = DriverStatusConverter::class)
    var status: DriverStatus = DriverStatus.PENDING,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null,

    @Column(name = "excluido_em")
    var deletedAt: LocalDateTime? = null
)

enum class DriverStatus {
    PENDING, APPROVED, VERIFIED, BLOCKED, REJECTED, SUSPENDED, CANCELLED
}
