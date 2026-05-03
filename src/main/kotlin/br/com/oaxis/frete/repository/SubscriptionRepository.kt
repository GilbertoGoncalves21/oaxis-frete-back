package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Subscription
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface SubscriptionRepository : JpaRepository<Subscription, UUID> {
    fun findByCarrier_Id(carrierId: UUID): Optional<Subscription>
}
