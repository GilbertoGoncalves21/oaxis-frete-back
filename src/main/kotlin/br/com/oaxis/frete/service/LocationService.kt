package br.com.oaxis.frete.service

import br.com.oaxis.frete.config.AppProperties
import br.com.oaxis.frete.dto.CityResponse
import com.fasterxml.jackson.annotation.JsonProperty
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import java.text.Normalizer

private const val CITY_SEARCH_LIMIT = 12
private const val MINIMUM_CITY_SEARCH_LENGTH = 2
private val DIACRITICS_REGEX = "\\p{M}+".toRegex()

@Service
class LocationService(
    private val locationProperties: AppProperties.Location,
    restClientBuilder: RestClient.Builder
) {
    private val restClient: RestClient = restClientBuilder.build()

    @Volatile
    private var cachedCities: List<CityResponse>? = null

    fun searchCities(query: String): List<CityResponse> {
        val normalizedQuery = normalize(query)

        if (normalizedQuery.length < MINIMUM_CITY_SEARCH_LENGTH) {
            return emptyList()
        }

        return getCities()
            .filter { city -> normalize(city.label).contains(normalizedQuery) }
            .take(CITY_SEARCH_LIMIT)
    }

    private fun getCities(): List<CityResponse> {
        val existingCities = cachedCities

        if (existingCities != null) {
            return existingCities
        }

        val loadedCities = loadCities()
        cachedCities = loadedCities
        return loadedCities
    }

    private fun loadCities(): List<CityResponse> =
        try {
            restClient
                .get()
                .uri(locationProperties.cityUrl)
                .retrieve()
                .body(Array<IbgeCityResponse>::class.java)
                ?.mapNotNull { city -> city.toCityResponse() }
                ?.sortedWith(compareBy<CityResponse> { city -> city.state }.thenBy { city -> city.city })
                ?: emptyList()
        } catch (exception: RestClientException) {
            emptyList()
        }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .lowercase()
            .trim()

    private fun IbgeCityResponse.toCityResponse(): CityResponse? {
        val state = microrregiao?.mesorregiao?.uf?.sigla

        if (nome.isBlank() || state.isNullOrBlank()) {
            return null
        }

        return CityResponse(
            city = nome,
            label = "$nome - $state",
            state = state
        )
    }
}

private data class IbgeCityResponse(
    val nome: String = "",
    val microrregiao: IbgeMicroregion? = null
)

private data class IbgeMicroregion(
    val mesorregiao: IbgeMesoregion? = null
)

private data class IbgeMesoregion(
    @JsonProperty("UF")
    val uf: IbgeState? = null
)

private data class IbgeState(
    val sigla: String? = null
)
