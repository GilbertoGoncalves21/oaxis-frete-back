package br.com.oaxis.frete.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "frete_contato_adicional")
class FreightAdditionalContact(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "frete_id", nullable = false)
    var freight: Freight,

    @Column(name = "nome", nullable = false)
    var name: String,

    @Column(name = "whatsapp", nullable = false, length = 20)
    var whatsapp: String,

    @Column(name = "email")
    var email: String? = null,

    @Column(name = "cargo", length = 100)
    var jobTitle: String? = null,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null
)
