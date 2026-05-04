package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ContactRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.Contact
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.ContactRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Optional
import java.util.UUID

class ContactServiceTest {
    private lateinit var contactRepository: ContactRepository
    private lateinit var carrierRepository: CarrierRepository
    private lateinit var service: ContactService

    private val carrierId: UUID = UUID.randomUUID()
    private val carrier: Carrier = Carrier(
        id = carrierId,
        cnpj = "12.345.678/0001-99",
        legalName = "Oaxis LTDA",
        tradeName = "Oaxis",
        email = "contato@oaxis.com",
        passwordHash = "hash"
    )

    @BeforeEach
    fun setUp() {
        contactRepository = mock(ContactRepository::class.java)
        carrierRepository = mock(CarrierRepository::class.java)
        service = ContactService(contactRepository, carrierRepository)
    }

    @Test
    fun `listByCarrier should map contacts to response`() {
        val contact = newContact("João", main = true)
        `when`(contactRepository.findByCarrier_Id(carrierId)).thenReturn(listOf(contact))

        val responses = service.listByCarrier(carrierId)

        assertEquals(1, responses.size)
        assertEquals("João", responses[0].name)
        assertTrue(responses[0].mainContact)
    }

    @Test
    fun `create should fail when carrier not found`() {
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.empty())

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.create(carrierId, requestOf("Maria", main = false))
        }

        assertEquals(HttpStatus.NOT_FOUND, exception.statusCode)
    }

    @Test
    fun `create should clear previous main contact when new contact is main`() {
        val previousMain = newContact("Antigo", main = true)
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.of(carrier))
        `when`(contactRepository.findByCarrier_IdAndMainContactTrue(carrierId)).thenReturn(Optional.of(previousMain))
        `when`(contactRepository.save(org.mockito.ArgumentMatchers.any(Contact::class.java)))
            .thenAnswer { invocation -> invocation.arguments[0] }

        val response = service.create(carrierId, requestOf("Novo", main = true))

        assertTrue(response.mainContact)
        assertFalse(previousMain.mainContact)
        verify(contactRepository).save(previousMain)
    }

    @Test
    fun `create should not touch main contact when new contact is not main`() {
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.of(carrier))
        `when`(contactRepository.save(org.mockito.ArgumentMatchers.any(Contact::class.java)))
            .thenAnswer { invocation -> invocation.arguments[0] }

        service.create(carrierId, requestOf("Comum", main = false))

        verify(contactRepository, never()).findByCarrier_IdAndMainContactTrue(carrierId)
    }

    @Test
    fun `update should reject when contact belongs to different carrier`() {
        val contact = newContact("Outro", main = false).apply {
            carrier = Carrier(
                cnpj = "00.000.000/0001-00",
                legalName = "Outra",
                email = "outra@oaxis.com",
                passwordHash = "hash"
            )
        }
        `when`(contactRepository.findById(contact.id)).thenReturn(Optional.of(contact))

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.update(carrierId, contact.id, requestOf("Hack", main = false))
        }

        assertEquals(HttpStatus.FORBIDDEN, exception.statusCode)
    }

    @Test
    fun `setMain should clear previous main and promote target contact`() {
        val target = newContact("Novo", main = false)
        val previousMain = newContact("Atual", main = true)

        `when`(contactRepository.findById(target.id)).thenReturn(Optional.of(target))
        `when`(contactRepository.findByCarrier_IdAndMainContactTrue(carrierId)).thenReturn(Optional.of(previousMain))
        `when`(contactRepository.save(org.mockito.ArgumentMatchers.any(Contact::class.java)))
            .thenAnswer { invocation -> invocation.arguments[0] }

        val response = service.setMain(carrierId, target.id)

        assertTrue(response.mainContact)
        assertFalse(previousMain.mainContact)
        val captor = ArgumentCaptor.forClass(Contact::class.java)
        verify(contactRepository, org.mockito.Mockito.times(2)).save(captor.capture())
        val savedTarget = captor.allValues.first { it === target }
        assertTrue(savedTarget.mainContact)
    }

    @Test
    fun `delete should reject when contact belongs to different carrier`() {
        val contact = newContact("Outro", main = false).apply {
            carrier = Carrier(
                cnpj = "00.000.000/0001-00",
                legalName = "Outra",
                email = "outra@oaxis.com",
                passwordHash = "hash"
            )
        }
        `when`(contactRepository.findById(contact.id)).thenReturn(Optional.of(contact))

        val exception = assertThrows(ResponseStatusException::class.java) {
            service.delete(carrierId, contact.id)
        }

        assertEquals(HttpStatus.FORBIDDEN, exception.statusCode)
        verify(contactRepository, never()).delete(contact)
    }

    private fun requestOf(name: String, main: Boolean): ContactRequest = ContactRequest(
        name = name,
        whatsapp = "(11) 90000-0000",
        email = "${name.lowercase()}@oaxis.com",
        jobTitle = "Operações",
        mainContact = main
    )

    private fun newContact(name: String, main: Boolean): Contact = Contact(
        carrier = carrier,
        name = name,
        whatsapp = "(11) 90000-0000",
        email = "$name@oaxis.com",
        jobTitle = "Operações",
        mainContact = main
    )
}
