package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ContactRequest
import br.com.oaxis.frete.dto.ContactResponse
import br.com.oaxis.frete.entity.Contact
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.ContactRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class ContactService(
    private val contactRepository: ContactRepository,
    private val carrierRepository: CarrierRepository
) {

    @Transactional(readOnly = true)
    fun listByCarrier(carrierId: UUID): List<ContactResponse> =
        contactRepository.findByCarrier_Id(carrierId).map { it.toResponse() }

    @Transactional
    fun create(carrierId: UUID, request: ContactRequest): ContactResponse {
        val carrier = carrierRepository.findByIdAndDeletedAtIsNull(carrierId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Carrier not found") }

        if (request.mainContact) clearMainContact(carrierId)

        val contact = Contact(
            carrier = carrier,
            name = request.name,
            whatsapp = request.whatsapp,
            email = request.email,
            jobTitle = request.jobTitle,
            mainContact = request.mainContact
        )
        return contactRepository.save(contact).toResponse()
    }

    @Transactional
    fun update(carrierId: UUID, contactId: UUID, request: ContactRequest): ContactResponse {
        val contact = contactRepository.findById(contactId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found") }

        if (contact.carrier.id != carrierId)
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")

        if (request.mainContact && !contact.mainContact) clearMainContact(carrierId)

        contact.name = request.name
        contact.whatsapp = request.whatsapp
        contact.email = request.email
        contact.jobTitle = request.jobTitle
        contact.mainContact = request.mainContact
        return contactRepository.save(contact).toResponse()
    }

    @Transactional
    fun delete(carrierId: UUID, contactId: UUID) {
        val contact = contactRepository.findById(contactId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found") }
        if (contact.carrier.id != carrierId)
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        contactRepository.delete(contact)
    }

    @Transactional
    fun setMain(carrierId: UUID, contactId: UUID): ContactResponse {
        val contact = contactRepository.findById(contactId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found") }
        if (contact.carrier.id != carrierId)
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        clearMainContact(carrierId)
        contact.mainContact = true
        return contactRepository.save(contact).toResponse()
    }

    private fun clearMainContact(carrierId: UUID) {
        contactRepository.findByCarrier_IdAndMainContactTrue(carrierId).ifPresent { main ->
            main.mainContact = false
            contactRepository.save(main)
        }
    }

    private fun Contact.toResponse() = ContactResponse(
        id = id.toString(),
        name = name,
        whatsapp = whatsapp,
        email = email,
        jobTitle = jobTitle,
        mainContact = mainContact,
        createdAt = createdAt?.toString()
    )
}
