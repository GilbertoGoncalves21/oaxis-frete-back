package br.com.oaxis.frete.service

import br.com.oaxis.frete.dto.ComplaintCreateRequest
import br.com.oaxis.frete.dto.ComplaintReplyRequest
import br.com.oaxis.frete.entity.Carrier
import br.com.oaxis.frete.entity.CarrierStatus
import br.com.oaxis.frete.entity.Complaint
import br.com.oaxis.frete.entity.ComplaintCategory
import br.com.oaxis.frete.entity.ComplaintRequesterType
import br.com.oaxis.frete.entity.ComplaintStatus
import br.com.oaxis.frete.entity.Driver
import br.com.oaxis.frete.repository.CarrierRepository
import br.com.oaxis.frete.repository.ComplaintRepository
import br.com.oaxis.frete.repository.DriverRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Optional
import java.util.UUID

class ComplaintServiceTest {

    private lateinit var complaintRepository: ComplaintRepository
    private lateinit var carrierRepository: CarrierRepository
    private lateinit var driverRepository: DriverRepository
    private lateinit var service: ComplaintService

    private val carrierId: UUID = UUID.randomUUID()
    private val driverId: UUID = UUID.randomUUID()

    private val carrier = Carrier(
        id = carrierId,
        cnpj = "12.345.678/0001-99",
        legalName = "Oaxis LTDA",
        email = "contato@oaxis.com",
        passwordHash = "hash",
        isAdmin = false
    )

    private val adminCarrier = Carrier(
        id = UUID.randomUUID(),
        cnpj = "00.000.000/0001-00",
        legalName = "Oaxis Admin",
        email = "admin@oaxis.com",
        passwordHash = "hash",
        isAdmin = true
    )

    private val driver = Driver(
        id = driverId,
        cpf = "123.456.789-09",
        fullName = "Motorista",
        email = "motorista@oaxis.com",
        passwordHash = "hash"
    )

    @BeforeEach
    fun setUp() {
        complaintRepository = mock(ComplaintRepository::class.java)
        carrierRepository = mock(CarrierRepository::class.java)
        driverRepository = mock(DriverRepository::class.java)
        service = ComplaintService(complaintRepository, carrierRepository, driverRepository)
    }

    @Test
    fun `create should throw NOT_FOUND when carrier requester does not exist`() {
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.create(
                ComplaintRequesterType.CARRIER,
                carrierId,
                ComplaintCreateRequest(subject = "Assunto", message = "Mensagem")
            )
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `create should throw NOT_FOUND when driver requester does not exist`() {
        `when`(driverRepository.findByIdAndDeletedAtIsNull(driverId)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.create(
                ComplaintRequesterType.DRIVER,
                driverId,
                ComplaintCreateRequest(subject = "Assunto", message = "Mensagem")
            )
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `create should save complaint when carrier exists`() {
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.of(carrier))
        val complaint = Complaint(
            requesterType = ComplaintRequesterType.CARRIER,
            requesterId = carrierId,
            category = ComplaintCategory.COMPLAINT,
            subject = "Assunto",
            message = "Mensagem"
        )
        `when`(complaintRepository.save(any(Complaint::class.java))).thenReturn(complaint)
        `when`(carrierRepository.findById(carrierId)).thenReturn(Optional.of(carrier))

        val result = service.create(
            ComplaintRequesterType.CARRIER,
            carrierId,
            ComplaintCreateRequest(subject = "  Assunto  ", message = "  Mensagem  ")
        )

        assertEquals("Assunto", result.subject)
        assertEquals("CARRIER", result.requesterType)
    }

    @Test
    fun `listAll should return page of complaint responses`() {
        val complaint = Complaint(
            requesterType = ComplaintRequesterType.DRIVER,
            requesterId = driverId,
            subject = "Bug",
            message = "Detalhe"
        )
        val pageable = PageRequest.of(0, 10)
        `when`(complaintRepository.findAllByOrderByCreatedAtDesc(pageable))
            .thenReturn(PageImpl(listOf(complaint)))
        `when`(driverRepository.findById(driverId)).thenReturn(Optional.of(driver))

        val result = service.listAll(pageable)

        assertEquals(1, result.totalElements)
    }

    @Test
    fun `reply should throw BAD_REQUEST when response is blank`() {
        val ex = assertThrows(ResponseStatusException::class.java) {
            service.reply(UUID.randomUUID(), adminCarrier.id, ComplaintReplyRequest(response = "   "))
        }
        assertEquals(HttpStatus.BAD_REQUEST, ex.statusCode)
    }

    @Test
    fun `reply should throw NOT_FOUND when admin does not exist`() {
        val adminId = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(adminId)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.reply(UUID.randomUUID(), adminId, ComplaintReplyRequest(response = "Resposta"))
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `reply should throw FORBIDDEN when replier is not admin`() {
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(carrierId)).thenReturn(Optional.of(carrier))

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.reply(UUID.randomUUID(), carrierId, ComplaintReplyRequest(response = "Resposta"))
        }
        assertEquals(HttpStatus.FORBIDDEN, ex.statusCode)
    }

    @Test
    fun `reply should throw NOT_FOUND when complaint does not exist`() {
        val complaintId = UUID.randomUUID()
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(adminCarrier.id)).thenReturn(Optional.of(adminCarrier))
        `when`(complaintRepository.findById(complaintId)).thenReturn(Optional.empty())

        val ex = assertThrows(ResponseStatusException::class.java) {
            service.reply(complaintId, adminCarrier.id, ComplaintReplyRequest(response = "Resposta"))
        }
        assertEquals(HttpStatus.NOT_FOUND, ex.statusCode)
    }

    @Test
    fun `reply should update complaint status to ANSWERED`() {
        val complaintId = UUID.randomUUID()
        val complaint = Complaint(
            id = complaintId,
            requesterType = ComplaintRequesterType.CARRIER,
            requesterId = carrierId,
            subject = "Assunto",
            message = "Mensagem"
        )
        `when`(carrierRepository.findByIdAndDeletedAtIsNull(adminCarrier.id)).thenReturn(Optional.of(adminCarrier))
        `when`(complaintRepository.findById(complaintId)).thenReturn(Optional.of(complaint))
        `when`(complaintRepository.save(any(Complaint::class.java))).thenAnswer { it.arguments[0] }
        `when`(carrierRepository.findById(carrierId)).thenReturn(Optional.of(carrier))

        val result = service.reply(complaintId, adminCarrier.id, ComplaintReplyRequest(response = "Resposta de admin"))

        assertEquals(ComplaintStatus.ANSWERED.name, result.status)
        assertEquals("Resposta de admin", result.adminResponse)
    }
}

