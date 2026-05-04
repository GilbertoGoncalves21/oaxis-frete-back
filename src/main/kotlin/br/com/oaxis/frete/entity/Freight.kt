package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.BodyTypeConverter
import br.com.oaxis.frete.converter.FreightStatusConverter
import br.com.oaxis.frete.converter.VehicleTypeConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "frete")
class Freight(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @Column(name = "codigo", nullable = false, unique = true, length = 50)
    var code: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportadora_id", nullable = false)
    var carrier: Carrier,

    @Column(name = "localizacao_origem", nullable = false, length = 150)
    var originLocation: String,

    @Column(name = "endereco_coleta")
    var pickupAddress: String? = null,

    @Column(name = "localizacao_destino", nullable = false, length = 150)
    var destinationLocation: String,

    @Column(name = "endereco_entrega")
    var deliveryAddress: String? = null,

    // Dates
    @Column(name = "data_coleta")
    var pickupDate: LocalDate? = null,

    @Column(name = "hora_coleta")
    var pickupTime: LocalTime? = null,

    @Column(name = "data_entrega")
    var deliveryDate: LocalDate? = null,

    @Column(name = "hora_entrega")
    var deliveryTime: LocalTime? = null,

    // Cargo
    @Column(name = "tipo_carga", length = 100)
    var cargoType: String? = null,

    @Column(name = "descricao_carga")
    var cargoDescription: String? = null,

    @Column(name = "peso_kg")
    var weightKg: BigDecimal? = null,

    @Column(name = "volume_m3")
    var volumeM3: BigDecimal? = null,

    @Column(name = "valor_mercadoria")
    var merchandiseValue: BigDecimal? = null,

    @Column(name = "observacoes_carga")
    var cargoNotes: String? = null,

    // Driver requirements
    @Column(name = "tipo_veiculo_necessario")
    @Convert(converter = VehicleTypeConverter::class)
    var requiredVehicleType: VehicleType? = null,

    @Column(name = "tipo_carroceria_necessaria")
    @Convert(converter = BodyTypeConverter::class)
    var requiredBodyType: BodyType? = null,

    @Column(name = "exige_rastreador", nullable = false)
    var requiresTracker: Boolean = false,

    @Column(name = "exige_motorista_verificado", nullable = false)
    var requiresVerifiedDriver: Boolean = true,

    @Column(name = "observacoes_motorista")
    var driverNotes: String? = null,

    // Values
    @Column(name = "valor_frete")
    var freightValue: BigDecimal? = null,

    @Column(name = "negociavel", nullable = false)
    var negotiable: Boolean = false,

    @Column(name = "adiantamento")
    var advance: BigDecimal? = null,

    @Column(name = "saldo")
    var balance: BigDecimal? = null,

    @Column(name = "pedagio_incluso", nullable = false)
    var tollIncluded: Boolean = false,

    @Column(name = "forma_pagamento", length = 50)
    var paymentMethod: String? = null,

    // Responsible
    @Column(name = "nome_responsavel")
    var responsibleName: String? = null,

    @Column(name = "whatsapp_responsavel", length = 20)
    var responsibleWhatsapp: String? = null,

    @Column(name = "email_responsavel")
    var responsibleEmail: String? = null,

    @Column(name = "cargo_responsavel", length = 100)
    var responsibleJobTitle: String? = null,

    // Status
    @Column(name = "status", nullable = false)
    @Convert(converter = FreightStatusConverter::class)
    var status: FreightStatus = FreightStatus.PENDING,

    @Column(name = "publicado_em")
    var publishedAt: LocalDateTime? = null,

    @Column(name = "finalizado_em")
    var completedAt: LocalDateTime? = null,

    @OneToMany(mappedBy = "freight", cascade = [CascadeType.ALL], orphanRemoval = true)
    var additionalContacts: MutableList<FreightAdditionalContact> = mutableListOf(),

    @OneToMany(mappedBy = "freight", cascade = [CascadeType.ALL], orphanRemoval = true)
    var drivers: MutableList<FreightDriver> = mutableListOf(),

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null,

    @Column(name = "excluido_em")
    var deletedAt: LocalDateTime? = null
)

enum class FreightStatus(val databaseValue: String) {
    DRAFT("RASCUNHO"),
    PENDING("PENDENTE"),
    PUBLISHED("PUBLICADO"),
    ACCEPTED("ACEITO"),
    CANCELLED("CANCELADO"),
    COMPLETED("FINALIZADO")
}
