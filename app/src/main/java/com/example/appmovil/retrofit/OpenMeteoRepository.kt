package com.example.appmovil.retrofit

import com.example.appmovil.repository.models.CondicionesAmbientales
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OpenMeteoRepository(
    private val geocoding: GeocodingApi = ApiClient.geocoding,
    private val weather: OpenMeteoApi = ApiClient.openMeteo
) {
    private data class CacheEntry(
        val consultadoEn: Long,
        val condiciones: CondicionesAmbientales
    )

    private val cache = mutableMapOf<String, CacheEntry>()

    suspend fun obtener(
        comuna: String,
        forzar: Boolean = false
    ): Result<CondicionesAmbientales> = withContext(Dispatchers.IO) {
        val clave = comuna.trim().lowercase()
        if (clave.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("La sucursal no tiene una comuna configurada")
            )
        }

        val cacheado = cache[clave]
        if (!forzar && cacheado != null &&
            System.currentTimeMillis() - cacheado.consultadoEn < 10 * 60 * 1000L
        ) {
            return@withContext Result.success(cacheado.condiciones)
        }

        runCatching {
            val busqueda = if (clave.contains("chile")) comuna.trim() else "$comuna, Chile"
            val lugar = geocoding.buscar(busqueda)
                .results
                ?.firstOrNull()
                ?: error("No se encontro la comuna $comuna en Open-Meteo")

            val respuesta = weather.actual(lugar.latitude, lugar.longitude)
            val actual = respuesta.current
                ?: error("Open-Meteo no devolvio condiciones actuales")

            CondicionesAmbientales(
                temperatura = actual.temperatura,
                humedad = actual.humedad,
                puntoRocio = actual.puntoRocio,
                presionSuperficial = actual.presionSuperficial,
                presionNivelMar = actual.presionNivelMar,
                viento = actual.viento,
                altitud = respuesta.elevation ?: lugar.elevation,
                codigoClima = actual.codigoClima,
                fechaConsulta = actual.time,
                fuente = CondicionesAmbientales.FUENTE
            ).also { condiciones ->
                cache[clave] = CacheEntry(System.currentTimeMillis(), condiciones)
            }
        }
    }
}
