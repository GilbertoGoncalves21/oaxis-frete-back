package br.com.oaxis.frete.service

import br.com.oaxis.frete.config.AppProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestClient

class LocationServiceTest {

    private lateinit var service: LocationService

    @BeforeEach
    fun setUp() {
        service = LocationService(
            locationProperties = AppProperties.Location(cityUrl = "https://servicodados.ibge.gov.br/api/v1/localidades/municipios"),
            restClientBuilder = RestClient.builder()
        )
    }

    @Test
    fun `searchCities should return empty list when query is shorter than minimum length`() {
        val result = service.searchCities("a")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `searchCities should return empty list when query is blank`() {
        val result = service.searchCities("")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `searchCities should return empty list when query is single character`() {
        val result = service.searchCities("S")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `searchCities should handle network failure gracefully and return empty list`() {
        val serviceWithBadUrl = LocationService(
            locationProperties = AppProperties.Location(cityUrl = "http://localhost:9999/nonexistent"),
            restClientBuilder = RestClient.builder()
        )

        val result = serviceWithBadUrl.searchCities("São Paulo")

        assertTrue(result.isEmpty())
    }

    @Test
    fun `searchCities should return empty list when query has exactly two characters of invalid city`() {
        // A query with 2+ chars should attempt to search; with bad URL it returns empty
        val serviceWithBadUrl = LocationService(
            locationProperties = AppProperties.Location(cityUrl = "http://localhost:9999/nonexistent"),
            restClientBuilder = RestClient.builder()
        )

        val result = serviceWithBadUrl.searchCities("XZ")

        assertTrue(result.isEmpty())
    }
}

