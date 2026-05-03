package br.com.oaxis.frete.dto

import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.DriverStatus
import br.com.oaxis.frete.entity.FreightStatus

data class CarrierStatusUpdateRequest(
    val status: CarrierStatus
)

data class DriverStatusUpdateRequest(
    val status: DriverStatus
)

data class FreightStatusUpdateRequest(
    val status: FreightStatus,
    val driverCpf: String? = null
)

data class FreightDriverAssignRequest(
    val driverCpf: String
)
