package br.com.oaxis.frete.controller

import br.com.oaxis.frete.dto.CityResponse
import br.com.oaxis.frete.service.LocationService
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Locations", description = "Location lookup endpoints")
@SecurityRequirement(name = "cookieAuth")
@RestController
@RequestMapping("/api/locations")
class LocationController(private val locationService: LocationService) {

    @GetMapping("/cities")
    fun searchCities(@RequestParam query: String): ResponseEntity<List<CityResponse>> =
        ResponseEntity.ok(locationService.searchCities(query))
}
