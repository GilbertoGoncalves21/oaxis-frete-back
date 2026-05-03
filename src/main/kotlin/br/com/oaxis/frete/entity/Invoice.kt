package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.InvoiceStatusConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "fatura")
class Invoice(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assinatura_id", nullable = false)
    var subscription: Subscription,

    @Column(name = "valor", nullable = false)
    var amount: BigDecimal,

    @Column(name = "periodo_referencia", length = 20)
    var referencePeriod: String? = null,

    @Column(name = "data_vencimento")
    var dueDate: LocalDate? = null,

    @Column(name = "pago_em")
    var paidAt: LocalDateTime? = null,

    @Column(name = "url_fatura", length = 500)
    var invoiceUrl: String? = null,

    @Column(name = "status", nullable = false)
    @Convert(converter = InvoiceStatusConverter::class)
    var status: InvoiceStatus = InvoiceStatus.PENDING,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null
)

enum class InvoiceStatus {
    PENDING, PAID, OVERDUE, CANCELLED
}
