package br.com.oaxis.frete.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "plano")
class Plan(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "nome", nullable = false, length = 100)
    var name: String,

    @Column(name = "descricao")
    var description: String? = null,

    @Column(name = "preco_mensal", nullable = false)
    var monthlyPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "ativo", nullable = false)
    var active: Boolean = true,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null
)
