package br.com.oaxis.frete.service

import java.text.Normalizer

internal data class GeoCoordinate(val latitude: Double, val longitude: Double) {
    fun distanceTo(other: GeoCoordinate): Double {
        val earthRadiusKm = 6371.0
        val deltaLatitude = Math.toRadians(other.latitude - latitude)
        val deltaLongitude = Math.toRadians(other.longitude - longitude)
        val originLatitude = Math.toRadians(latitude)
        val targetLatitude = Math.toRadians(other.latitude)

        val a = kotlin.math.sin(deltaLatitude / 2).let { it * it } +
            kotlin.math.cos(originLatitude) *
            kotlin.math.cos(targetLatitude) *
            kotlin.math.sin(deltaLongitude / 2).let { it * it }

        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return earthRadiusKm * c
    }
}

internal object BrazilianStateCoordinates {
    private val coordinates = mapOf(
        "AC" to GeoCoordinate(-9.97499, -67.82430),
        "AL" to GeoCoordinate(-9.66599, -35.73500),
        "AP" to GeoCoordinate(0.03493, -51.06939),
        "AM" to GeoCoordinate(-3.11903, -60.02173),
        "BA" to GeoCoordinate(-12.97140, -38.50140),
        "CE" to GeoCoordinate(-3.71722, -38.54330),
        "DF" to GeoCoordinate(-15.79389, -47.88278),
        "ES" to GeoCoordinate(-20.31550, -40.31280),
        "GO" to GeoCoordinate(-16.68640, -49.26430),
        "MA" to GeoCoordinate(-2.53874, -44.28250),
        "MT" to GeoCoordinate(-15.60100, -56.09740),
        "MS" to GeoCoordinate(-20.46970, -54.62010),
        "MG" to GeoCoordinate(-19.91670, -43.93450),
        "PA" to GeoCoordinate(-1.45580, -48.50440),
        "PB" to GeoCoordinate(-7.11500, -34.86410),
        "PR" to GeoCoordinate(-25.42840, -49.27330),
        "PE" to GeoCoordinate(-8.04760, -34.87700),
        "PI" to GeoCoordinate(-5.08920, -42.80160),
        "RJ" to GeoCoordinate(-22.90680, -43.17290),
        "RN" to GeoCoordinate(-5.77930, -35.20090),
        "RS" to GeoCoordinate(-30.03460, -51.21770),
        "RO" to GeoCoordinate(-8.76116, -63.90043),
        "RR" to GeoCoordinate(2.82384, -60.67530),
        "SC" to GeoCoordinate(-27.59540, -48.54800),
        "SP" to GeoCoordinate(-23.55050, -46.63330),
        "SE" to GeoCoordinate(-10.94720, -37.07310),
        "TO" to GeoCoordinate(-10.18450, -48.33360)
    )

    fun fromLocation(location: String): GeoCoordinate? {
        val state = location.substringAfterLast(" - ", "").trim().uppercase()
        return if (state.length == 2) coordinates[state] else null
    }
}

internal object BrazilianCityCoordinates {
    private val DIACRITICS_REGEX = "\\p{M}+".toRegex()

    private val cities: Map<String, GeoCoordinate> = buildCityMap()

    fun fromLocation(location: String): GeoCoordinate? {
        val trimmedLocation = location.trim()
        val separatorIndex = trimmedLocation.lastIndexOf(" - ")

        if (separatorIndex < 1) {
            return null
        }

        val city = trimmedLocation.substring(0, separatorIndex).trim()
        val state = trimmedLocation.substring(separatorIndex + 3).trim().uppercase()

        if (city.isEmpty() || state.length != 2) {
            return null
        }

        return cities[buildKey(city, state)]
    }

    private fun buildKey(city: String, state: String): String {
        val normalized = Normalizer.normalize(city, Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .lowercase()
            .trim()
        return "$normalized|${state.uppercase()}"
    }

    private fun buildCityMap(): Map<String, GeoCoordinate> {
        val entries = listOf(
            Triple("Rio Branco", "AC", GeoCoordinate(-9.97499, -67.82430)),
            Triple("Maceio", "AL", GeoCoordinate(-9.66599, -35.73500)),
            Triple("Arapiraca", "AL", GeoCoordinate(-9.75272, -36.66136)),
            Triple("Macapa", "AP", GeoCoordinate(0.03493, -51.06939)),
            Triple("Manaus", "AM", GeoCoordinate(-3.11903, -60.02173)),
            Triple("Salvador", "BA", GeoCoordinate(-12.97140, -38.50140)),
            Triple("Feira de Santana", "BA", GeoCoordinate(-12.26664, -38.96629)),
            Triple("Vitoria da Conquista", "BA", GeoCoordinate(-14.86611, -40.83944)),
            Triple("Ilheus", "BA", GeoCoordinate(-14.79377, -39.04695)),
            Triple("Itabuna", "BA", GeoCoordinate(-14.78579, -39.28028)),
            Triple("Camacari", "BA", GeoCoordinate(-12.69753, -38.32391)),
            Triple("Juazeiro", "BA", GeoCoordinate(-9.41160, -40.49917)),
            Triple("Fortaleza", "CE", GeoCoordinate(-3.71722, -38.54330)),
            Triple("Caucaia", "CE", GeoCoordinate(-3.73611, -38.65306)),
            Triple("Juazeiro do Norte", "CE", GeoCoordinate(-7.21306, -39.31528)),
            Triple("Sobral", "CE", GeoCoordinate(-3.68611, -40.34972)),
            Triple("Brasilia", "DF", GeoCoordinate(-15.79389, -47.88278)),
            Triple("Vitoria", "ES", GeoCoordinate(-20.31550, -40.31280)),
            Triple("Vila Velha", "ES", GeoCoordinate(-20.32972, -40.29222)),
            Triple("Serra", "ES", GeoCoordinate(-20.13139, -40.30778)),
            Triple("Cariacica", "ES", GeoCoordinate(-20.26667, -40.41667)),
            Triple("Cachoeiro de Itapemirim", "ES", GeoCoordinate(-20.84889, -41.11250)),
            Triple("Goiania", "GO", GeoCoordinate(-16.68640, -49.26430)),
            Triple("Aparecida de Goiania", "GO", GeoCoordinate(-16.82329, -49.24389)),
            Triple("Anapolis", "GO", GeoCoordinate(-16.32867, -48.95315)),
            Triple("Rio Verde", "GO", GeoCoordinate(-17.79278, -50.91944)),
            Triple("Sao Luis", "MA", GeoCoordinate(-2.53874, -44.28250)),
            Triple("Imperatriz", "MA", GeoCoordinate(-5.51667, -47.49167)),
            Triple("Cuiaba", "MT", GeoCoordinate(-15.60100, -56.09740)),
            Triple("Varzea Grande", "MT", GeoCoordinate(-15.64667, -56.13278)),
            Triple("Rondonopolis", "MT", GeoCoordinate(-16.46708, -54.63750)),
            Triple("Sinop", "MT", GeoCoordinate(-11.86472, -55.50278)),
            Triple("Campo Grande", "MS", GeoCoordinate(-20.46970, -54.62010)),
            Triple("Dourados", "MS", GeoCoordinate(-22.22083, -54.80556)),
            Triple("Tres Lagoas", "MS", GeoCoordinate(-20.75111, -51.67833)),
            Triple("Belo Horizonte", "MG", GeoCoordinate(-19.91670, -43.93450)),
            Triple("Uberlandia", "MG", GeoCoordinate(-18.91861, -48.27722)),
            Triple("Contagem", "MG", GeoCoordinate(-19.93167, -44.05361)),
            Triple("Juiz de Fora", "MG", GeoCoordinate(-21.76417, -43.34944)),
            Triple("Betim", "MG", GeoCoordinate(-19.96778, -44.19833)),
            Triple("Montes Claros", "MG", GeoCoordinate(-16.73500, -43.86167)),
            Triple("Ribeirao das Neves", "MG", GeoCoordinate(-19.76694, -44.08667)),
            Triple("Uberaba", "MG", GeoCoordinate(-19.74722, -47.93194)),
            Triple("Governador Valadares", "MG", GeoCoordinate(-18.85111, -41.94944)),
            Triple("Ipatinga", "MG", GeoCoordinate(-19.46833, -42.53667)),
            Triple("Sete Lagoas", "MG", GeoCoordinate(-19.46583, -44.24667)),
            Triple("Divinopolis", "MG", GeoCoordinate(-20.13889, -44.88444)),
            Triple("Pocos de Caldas", "MG", GeoCoordinate(-21.78778, -46.56083)),
            Triple("Belem", "PA", GeoCoordinate(-1.45580, -48.50440)),
            Triple("Ananindeua", "PA", GeoCoordinate(-1.36556, -48.37222)),
            Triple("Santarem", "PA", GeoCoordinate(-2.44306, -54.70833)),
            Triple("Maraba", "PA", GeoCoordinate(-5.36889, -49.11750)),
            Triple("Joao Pessoa", "PB", GeoCoordinate(-7.11500, -34.86410)),
            Triple("Campina Grande", "PB", GeoCoordinate(-7.21528, -35.88111)),
            Triple("Curitiba", "PR", GeoCoordinate(-25.42840, -49.27330)),
            Triple("Londrina", "PR", GeoCoordinate(-23.31028, -51.16278)),
            Triple("Maringa", "PR", GeoCoordinate(-23.42528, -51.93861)),
            Triple("Ponta Grossa", "PR", GeoCoordinate(-25.09500, -50.16194)),
            Triple("Cascavel", "PR", GeoCoordinate(-24.95583, -53.45528)),
            Triple("Sao Jose dos Pinhais", "PR", GeoCoordinate(-25.53028, -49.20639)),
            Triple("Foz do Iguacu", "PR", GeoCoordinate(-25.54639, -54.58889)),
            Triple("Guarapuava", "PR", GeoCoordinate(-25.39000, -51.45806)),
            Triple("Recife", "PE", GeoCoordinate(-8.04760, -34.87700)),
            Triple("Jaboatao dos Guararapes", "PE", GeoCoordinate(-8.11278, -35.01472)),
            Triple("Olinda", "PE", GeoCoordinate(-8.00889, -34.85528)),
            Triple("Caruaru", "PE", GeoCoordinate(-8.28500, -35.97639)),
            Triple("Petrolina", "PE", GeoCoordinate(-9.39167, -40.50083)),
            Triple("Teresina", "PI", GeoCoordinate(-5.08920, -42.80160)),
            Triple("Parnaiba", "PI", GeoCoordinate(-2.90528, -41.77667)),
            Triple("Rio de Janeiro", "RJ", GeoCoordinate(-22.90680, -43.17290)),
            Triple("Sao Goncalo", "RJ", GeoCoordinate(-22.82694, -43.05361)),
            Triple("Duque de Caxias", "RJ", GeoCoordinate(-22.78556, -43.30528)),
            Triple("Nova Iguacu", "RJ", GeoCoordinate(-22.75917, -43.45111)),
            Triple("Niteroi", "RJ", GeoCoordinate(-22.88361, -43.10361)),
            Triple("Belford Roxo", "RJ", GeoCoordinate(-22.76417, -43.39917)),
            Triple("Sao Joao de Meriti", "RJ", GeoCoordinate(-22.80389, -43.37222)),
            Triple("Campos dos Goytacazes", "RJ", GeoCoordinate(-21.76417, -41.32750)),
            Triple("Petropolis", "RJ", GeoCoordinate(-22.50500, -43.17861)),
            Triple("Volta Redonda", "RJ", GeoCoordinate(-22.52306, -44.10417)),
            Triple("Macae", "RJ", GeoCoordinate(-22.37083, -41.78611)),
            Triple("Natal", "RN", GeoCoordinate(-5.77930, -35.20090)),
            Triple("Mossoro", "RN", GeoCoordinate(-5.18750, -37.34444)),
            Triple("Porto Alegre", "RS", GeoCoordinate(-30.03460, -51.21770)),
            Triple("Caxias do Sul", "RS", GeoCoordinate(-29.16778, -51.17889)),
            Triple("Pelotas", "RS", GeoCoordinate(-31.77194, -52.34250)),
            Triple("Canoas", "RS", GeoCoordinate(-29.91778, -51.18389)),
            Triple("Santa Maria", "RS", GeoCoordinate(-29.68417, -53.80694)),
            Triple("Gravatai", "RS", GeoCoordinate(-29.94417, -50.99194)),
            Triple("Viamao", "RS", GeoCoordinate(-30.08111, -51.02333)),
            Triple("Novo Hamburgo", "RS", GeoCoordinate(-29.67806, -51.13056)),
            Triple("Sao Leopoldo", "RS", GeoCoordinate(-29.76000, -51.14778)),
            Triple("Porto Velho", "RO", GeoCoordinate(-8.76116, -63.90043)),
            Triple("Ji-Parana", "RO", GeoCoordinate(-10.87750, -61.93194)),
            Triple("Boa Vista", "RR", GeoCoordinate(2.82384, -60.67530)),
            Triple("Florianopolis", "SC", GeoCoordinate(-27.59540, -48.54800)),
            Triple("Joinville", "SC", GeoCoordinate(-26.30444, -48.84556)),
            Triple("Blumenau", "SC", GeoCoordinate(-26.91944, -49.06611)),
            Triple("Sao Jose", "SC", GeoCoordinate(-27.61500, -48.63389)),
            Triple("Chapeco", "SC", GeoCoordinate(-27.10000, -52.61500)),
            Triple("Itajai", "SC", GeoCoordinate(-26.90778, -48.66194)),
            Triple("Criciuma", "SC", GeoCoordinate(-28.67750, -49.36972)),
            Triple("Lages", "SC", GeoCoordinate(-27.81528, -50.32639)),
            Triple("Sao Paulo", "SP", GeoCoordinate(-23.55050, -46.63330)),
            Triple("Guarulhos", "SP", GeoCoordinate(-23.46278, -46.53333)),
            Triple("Campinas", "SP", GeoCoordinate(-22.90556, -47.06083)),
            Triple("Sao Bernardo do Campo", "SP", GeoCoordinate(-23.69389, -46.56500)),
            Triple("Santo Andre", "SP", GeoCoordinate(-23.66389, -46.53833)),
            Triple("Osasco", "SP", GeoCoordinate(-23.53278, -46.79194)),
            Triple("Sao Jose dos Campos", "SP", GeoCoordinate(-23.18056, -45.88694)),
            Triple("Ribeirao Preto", "SP", GeoCoordinate(-21.17750, -47.81028)),
            Triple("Sorocaba", "SP", GeoCoordinate(-23.50167, -47.45806)),
            Triple("Santos", "SP", GeoCoordinate(-23.96083, -46.33361)),
            Triple("Maua", "SP", GeoCoordinate(-23.66778, -46.46139)),
            Triple("Sao Jose do Rio Preto", "SP", GeoCoordinate(-20.81972, -49.37944)),
            Triple("Mogi das Cruzes", "SP", GeoCoordinate(-23.52278, -46.18833)),
            Triple("Diadema", "SP", GeoCoordinate(-23.68583, -46.62278)),
            Triple("Jundiai", "SP", GeoCoordinate(-23.18639, -46.88389)),
            Triple("Piracicaba", "SP", GeoCoordinate(-22.72528, -47.64917)),
            Triple("Carapicuiba", "SP", GeoCoordinate(-23.52278, -46.83583)),
            Triple("Bauru", "SP", GeoCoordinate(-22.31472, -49.06083)),
            Triple("Itaquaquecetuba", "SP", GeoCoordinate(-23.48611, -46.34861)),
            Triple("Sao Vicente", "SP", GeoCoordinate(-23.96333, -46.39194)),
            Triple("Franca", "SP", GeoCoordinate(-20.53861, -47.40083)),
            Triple("Praia Grande", "SP", GeoCoordinate(-24.00583, -46.40278)),
            Triple("Guaruja", "SP", GeoCoordinate(-23.99361, -46.25639)),
            Triple("Limeira", "SP", GeoCoordinate(-22.56472, -47.40167)),
            Triple("Taubate", "SP", GeoCoordinate(-23.02639, -45.55528)),
            Triple("Suzano", "SP", GeoCoordinate(-23.54250, -46.31083)),
            Triple("Embu das Artes", "SP", GeoCoordinate(-23.64889, -46.85222)),
            Triple("Aracaju", "SE", GeoCoordinate(-10.94720, -37.07310)),
            Triple("Nossa Senhora do Socorro", "SE", GeoCoordinate(-10.85556, -37.12806)),
            Triple("Palmas", "TO", GeoCoordinate(-10.18450, -48.33360)),
            Triple("Araguaina", "TO", GeoCoordinate(-7.19111, -48.20722))
        )

        return entries.associate { (city, state, coordinate) ->
            buildKey(city, state) to coordinate
        }
    }
}
