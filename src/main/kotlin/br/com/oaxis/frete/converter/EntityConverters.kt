package br.com.oaxis.frete.converter

import br.com.oaxis.frete.entity.*
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter
class CarrierStatusConverter : AttributeConverter<CarrierStatus, String> {
    override fun convertToDatabaseColumn(attribute: CarrierStatus?): String? = when (attribute) {
        CarrierStatus.ACTIVE -> "ATIVO"
        CarrierStatus.INACTIVE -> "INATIVO"
        CarrierStatus.SUSPENDED -> "SUSPENSO"
        CarrierStatus.AWAITING_CONFIRMATION -> "AGUARDANDO_CONFIRMACAO"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): CarrierStatus? = when (dbData) {
        "ATIVO" -> CarrierStatus.ACTIVE
        "INATIVO" -> CarrierStatus.INACTIVE
        "SUSPENSO" -> CarrierStatus.SUSPENDED
        "AGUARDANDO_CONFIRMACAO" -> CarrierStatus.AWAITING_CONFIRMATION
        else -> null
    }
}

@Converter
class DriverStatusConverter : AttributeConverter<DriverStatus, String> {
    override fun convertToDatabaseColumn(attribute: DriverStatus?): String? = when (attribute) {
        DriverStatus.PENDING -> "AGUARDANDO"
        DriverStatus.APPROVED -> "APROVADO"
        DriverStatus.VERIFIED -> "VERIFICADO"
        DriverStatus.BLOCKED -> "BLOQUEADO"
        DriverStatus.REJECTED -> "REJEITADO"
        DriverStatus.SUSPENDED -> "SUSPENSO"
        DriverStatus.CANCELLED -> "CANCELADO"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): DriverStatus? = when (dbData) {
        "AGUARDANDO" -> DriverStatus.PENDING
        "APROVADO" -> DriverStatus.APPROVED
        "VERIFICADO" -> DriverStatus.VERIFIED
        "BLOQUEADO" -> DriverStatus.BLOCKED
        "REJEITADO" -> DriverStatus.REJECTED
        "SUSPENSO" -> DriverStatus.SUSPENDED
        "CANCELADO" -> DriverStatus.CANCELLED
        else -> null
    }
}

@Converter
class VehicleTypeConverter : AttributeConverter<VehicleType, String> {
    override fun convertToDatabaseColumn(attribute: VehicleType?): String? = when (attribute) {
        VehicleType.MECHANICAL_HORSE -> "APENAS_CAVALO"
        VehicleType.TRUCK -> "TRUCK"
        VehicleType.MEDIUM_TRUCK -> "TOCO"
        VehicleType.LIGHT_TRUCK -> "VUC"
        VehicleType.TRAILER -> "CARRETA"
        VehicleType.TRAILER_LS -> "CARRETA_LS"
        VehicleType.DOUBLE_TRAILER -> "BITREM"
        VehicleType.TRIPLE_TRAILER -> "RODOTREM"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): VehicleType? = when (dbData) {
        "APENAS_CAVALO" -> VehicleType.MECHANICAL_HORSE
        "CAVALO_MECANICO" -> VehicleType.MECHANICAL_HORSE
        "TRUCK" -> VehicleType.TRUCK
        "TOCO" -> VehicleType.MEDIUM_TRUCK
        "VUC", "FIORINO", "VAN" -> VehicleType.LIGHT_TRUCK
        "CARRETA" -> VehicleType.TRAILER
        "CARRETA_LS" -> VehicleType.TRAILER_LS
        "BITREM" -> VehicleType.DOUBLE_TRAILER
        "RODOTREM" -> VehicleType.TRIPLE_TRAILER
        else -> null
    }
}

@Converter
class BodyTypeConverter : AttributeConverter<BodyType, String> {
    override fun convertToDatabaseColumn(attribute: BodyType?): String? = when (attribute) {
        BodyType.BOX -> "BAU"
        BodyType.SIDE_CURTAIN -> "SIDER"
        BodyType.LOW_RAIL -> "GRADE_BAIXA"
        BodyType.BULK -> "GRANELEIRO"
        BodyType.FLATBED -> "PRANCHA"
        BodyType.TANK -> "TANQUE"
        BodyType.REFRIGERATED -> "REFRIGERADO"
        BodyType.DRY_CARGO -> "CARGA_SECA"
        BodyType.CONTAINER -> "PORTA_CONTAINER"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): BodyType? = when (dbData) {
        "BAU" -> BodyType.BOX
        "SIDER" -> BodyType.SIDE_CURTAIN
        "GRADE_BAIXA" -> BodyType.LOW_RAIL
        "GRANELEIRO" -> BodyType.BULK
        "PRANCHA" -> BodyType.FLATBED
        "TANQUE" -> BodyType.TANK
        "REFRIGERADO" -> BodyType.REFRIGERATED
        "CARGA_SECA" -> BodyType.DRY_CARGO
        "PORTA_CONTAINER" -> BodyType.CONTAINER
        else -> null
    }
}

@Converter
class FreightStatusConverter : AttributeConverter<FreightStatus, String> {
    override fun convertToDatabaseColumn(attribute: FreightStatus?): String? =
        attribute?.databaseValue

    override fun convertToEntityAttribute(dbData: String?): FreightStatus? =
        dbData?.let { databaseValue ->
            FreightStatus.entries.firstOrNull { it.databaseValue == databaseValue }
        }
}

@Converter
class SubscriptionStatusConverter : AttributeConverter<SubscriptionStatus, String> {
    override fun convertToDatabaseColumn(attribute: SubscriptionStatus?): String? = when (attribute) {
        SubscriptionStatus.ACTIVE -> "ATIVA"
        SubscriptionStatus.INACTIVE -> "INATIVA"
        SubscriptionStatus.CANCELLED -> "CANCELADA"
        SubscriptionStatus.DEFAULTED -> "INADIMPLENTE"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): SubscriptionStatus? = when (dbData) {
        "ATIVA" -> SubscriptionStatus.ACTIVE
        "INATIVA" -> SubscriptionStatus.INACTIVE
        "CANCELADA" -> SubscriptionStatus.CANCELLED
        "INADIMPLENTE" -> SubscriptionStatus.DEFAULTED
        else -> null
    }
}

@Converter
class InvoiceStatusConverter : AttributeConverter<InvoiceStatus, String> {
    override fun convertToDatabaseColumn(attribute: InvoiceStatus?): String? = when (attribute) {
        InvoiceStatus.PENDING -> "PENDENTE"
        InvoiceStatus.PAID -> "PAGO"
        InvoiceStatus.OVERDUE -> "VENCIDO"
        InvoiceStatus.CANCELLED -> "CANCELADO"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): InvoiceStatus? = when (dbData) {
        "PENDENTE" -> InvoiceStatus.PENDING
        "PAGO" -> InvoiceStatus.PAID
        "VENCIDO" -> InvoiceStatus.OVERDUE
        "CANCELADO" -> InvoiceStatus.CANCELLED
        else -> null
    }
}

@Converter
class CodePurposeConverter : AttributeConverter<CodePurpose, String> {
    override fun convertToDatabaseColumn(attribute: CodePurpose?): String? = when (attribute) {
        CodePurpose.EMAIL_CONFIRMATION -> "CONFIRMACAO_EMAIL"
        CodePurpose.PASSWORD_RECOVERY -> "RECUPERACAO_SENHA"
        null -> null
    }
    override fun convertToEntityAttribute(dbData: String?): CodePurpose? = when (dbData) {
        "CONFIRMACAO_EMAIL" -> CodePurpose.EMAIL_CONFIRMATION
        "RECUPERACAO_SENHA" -> CodePurpose.PASSWORD_RECOVERY
        else -> null
    }
}

@Converter
class ComplaintRequesterTypeConverter : AttributeConverter<ComplaintRequesterType, String> {
    override fun convertToDatabaseColumn(attribute: ComplaintRequesterType?): String? = when (attribute) {
        ComplaintRequesterType.CARRIER -> "TRANSPORTADORA"
        ComplaintRequesterType.DRIVER -> "MOTORISTA"
        null -> null
    }

    override fun convertToEntityAttribute(dbData: String?): ComplaintRequesterType? = when (dbData) {
        "TRANSPORTADORA" -> ComplaintRequesterType.CARRIER
        "MOTORISTA" -> ComplaintRequesterType.DRIVER
        else -> null
    }
}

@Converter
class ComplaintStatusConverter : AttributeConverter<ComplaintStatus, String> {
    override fun convertToDatabaseColumn(attribute: ComplaintStatus?): String? = when (attribute) {
        ComplaintStatus.OPEN -> "ABERTA"
        ComplaintStatus.ANSWERED -> "RESPONDIDA"
        null -> null
    }

    override fun convertToEntityAttribute(dbData: String?): ComplaintStatus? = when (dbData) {
        "ABERTA" -> ComplaintStatus.OPEN
        "RESPONDIDA" -> ComplaintStatus.ANSWERED
        else -> null
    }
}

@Converter
class ComplaintCategoryConverter : AttributeConverter<ComplaintCategory, String> {
    override fun convertToDatabaseColumn(attribute: ComplaintCategory?): String? = when (attribute) {
        ComplaintCategory.COMPLAINT -> "RECLAMACAO"
        ComplaintCategory.SUGGESTION -> "SUGESTAO"
        ComplaintCategory.QUESTION -> "DUVIDA"
        ComplaintCategory.BUG_REPORT -> "BUG"
        null -> null
    }

    override fun convertToEntityAttribute(dbData: String?): ComplaintCategory? = when (dbData) {
        "RECLAMACAO" -> ComplaintCategory.COMPLAINT
        "SUGESTAO" -> ComplaintCategory.SUGGESTION
        "DUVIDA" -> ComplaintCategory.QUESTION
        "BUG" -> ComplaintCategory.BUG_REPORT
        else -> null
    }
}
