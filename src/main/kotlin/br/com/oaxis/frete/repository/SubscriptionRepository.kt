package br.com.oaxis.frete.repository

import br.com.oaxis.frete.entity.Subscription
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface SubscriptionRepository : JpaRepository<Subscription, UUID> {
    fun findByCarrier_Id(carrierId: UUID): Optional<Subscription>
}
