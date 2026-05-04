package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.ComplaintCategoryConverter
import br.com.oaxis.frete.converter.ComplaintRequesterTypeConverter
import br.com.oaxis.frete.converter.ComplaintStatusConverter
import jakarta.persistence.Column
import jakarta.persistence.Convert
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "reclamacao")
class Complaint(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "tipo_reclamante", nullable = false, length = 20)
    @Convert(converter = ComplaintRequesterTypeConverter::class)
    var requesterType: ComplaintRequesterType,

    @Column(name = "reclamante_id", nullable = false)
    var requesterId: UUID,

    @Column(name = "categoria", nullable = false, length = 20)
    @Convert(converter = ComplaintCategoryConverter::class)
    var category: ComplaintCategory = ComplaintCategory.COMPLAINT,

    @Column(name = "assunto", nullable = false, length = 140)
    var subject: String,

    @Column(name = "mensagem", nullable = false)
    var message: String,

    @Column(name = "status", nullable = false, length = 20)
    @Convert(converter = ComplaintStatusConverter::class)
    var status: ComplaintStatus = ComplaintStatus.OPEN,

    @Column(name = "resposta_admin")
    var adminResponse: String? = null,

    @Column(name = "respondida_em")
    var answeredAt: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondida_por_id")
    var answeredBy: Carrier? = null,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null
)

enum class ComplaintRequesterType {
    CARRIER, DRIVER
}

enum class ComplaintStatus {
    OPEN, ANSWERED
}

enum class ComplaintCategory {
    COMPLAINT, SUGGESTION, QUESTION, BUG_REPORT
}
