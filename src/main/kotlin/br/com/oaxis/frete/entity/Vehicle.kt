package br.com.oaxis.frete.entity

import br.com.oaxis.frete.converter.BodyTypeConverter
import br.com.oaxis.frete.converter.VehicleTypeConverter
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "veiculo")
class Vehicle(

    @Id
    @Column(name = "id_codigo")
    var id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motorista_id", nullable = false)
    var driver: Driver,

    @Column(name = "tipo_veiculo", nullable = false)
    @Convert(converter = VehicleTypeConverter::class)
    var vehicleType: VehicleType,

    @Column(name = "tipo_carroceria")
    @Convert(converter = BodyTypeConverter::class)
    var bodyType: BodyType? = null,

    @Column(name = "placa", nullable = false, unique = true, length = 10)
    var licensePlate: String,

    @Column(name = "tem_rastreador", nullable = false)
    var hasTracker: Boolean = false,

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    var updatedAt: LocalDateTime? = null
)

enum class VehicleType {
    MECHANICAL_HORSE, TRUCK, MEDIUM_TRUCK, LIGHT_TRUCK, TRAILER,
    DOUBLE_TRAILER, TRIPLE_TRAILER, MINIVAN, VAN
}

enum class BodyType {
    BOX, SIDE_CURTAIN, LOW_RAIL, BULK, FLATBED,
    TANK, REFRIGERATED, DRY_CARGO, CONTAINER
}
