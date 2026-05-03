package br.com.oaxis.frete.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "contato")
class Contact(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportadora_id", nullable = false)
    var carrier: Carrier,

    @Column(name = "nome", nullable = false)
    var name: String,

    @Column(name = "whatsapp", nullable = false, length = 20)
    var whatsapp: String,

    @Column(name = "email")
    var email: String? = null,

    @Column(name = "cargo", length = 100)
    var jobTitle: String? = null,

    @Column(name = "contato_principal", nullable = false)
    var mainContact: Boolean = false,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null
)
