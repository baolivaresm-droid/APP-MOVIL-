package com.example.appmovil

import com.example.appmovil.retrofit.CurrentWeather
import com.example.appmovil.retrofit.GeocodingApi
import com.example.appmovil.retrofit.GeocodingResponse
import com.example.appmovil.retrofit.GeocodingResult
import com.example.appmovil.retrofit.OpenMeteoApi
import com.example.appmovil.retrofit.OpenMeteoRepository
import com.example.appmovil.retrofit.WeatherResponse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenMeteoRepositoryTest {

    @Test
    fun geocodificaLaComunaYmapeaLaRespuestaDeOpenMeteo() = runTest {
        val geocoding = object : GeocodingApi {
            override suspend fun buscar(
                name: String,
                count: Int,
                language: String,
                format: String
            ): GeocodingResponse = GeocodingResponse(
                results = listOf(
                    GeocodingResult(
                        name = "La Florida",
                        latitude = -33.53833,
                        longitude = -70.55446,
                        elevation = 648.0,
                        country = "Chile",
                        admin1 = "Region Metropolitana"
                    )
                )
            )
        }
        val weather = object : OpenMeteoApi {
            override suspend fun actual(
                latitude: Double,
                longitude: Double,
                current: String,
                timezone: String
            ): WeatherResponse = WeatherResponse(
                latitude = latitude,
                longitude = longitude,
                elevation = 648.0,
                timezone = "America/Santiago",
                current = CurrentWeather(
                    temperatura = 22.6,
                    humedad = 57.0,
                    puntoRocio = 13.8,
                    presionSuperficial = 939.9,
                    presionNivelMar = 1012.4,
                    viento = 8.6,
                    codigoClima = 1,
                    time = "2026-11-30T20:15"
                )
            )
        }

        val resultado = OpenMeteoRepository(geocoding, weather)
            .obtener("La Florida, Chile")

        assertTrue(resultado.isSuccess)
        val condiciones = resultado.getOrThrow()
        assertEquals(22.6, condiciones.temperatura ?: 0.0, 0.001)
        assertEquals(57.0, condiciones.humedad ?: 0.0, 0.001)
        assertEquals(939.9, condiciones.presionSuperficial ?: 0.0, 0.001)
        assertEquals(648.0, condiciones.altitud ?: 0.0, 0.001)
        assertEquals("Open-Meteo", condiciones.fuente)
    }

    @Test
    fun sucursalSinComunaFallaSinConsultarOpenMeteo() = runTest {
        var geocodingLlamado = false
        var weatherLlamado = false

        val geocoding = object : GeocodingApi {
            override suspend fun buscar(
                name: String,
                count: Int,
                language: String,
                format: String
            ): GeocodingResponse {
                geocodingLlamado = true
                error("No se debe geocodificar una sucursal sin comuna")
            }
        }
        val weather = object : OpenMeteoApi {
            override suspend fun actual(
                latitude: Double,
                longitude: Double,
                current: String,
                timezone: String
            ): WeatherResponse {
                weatherLlamado = true
                error("No se debe consultar el clima de una sucursal sin comuna")
            }
        }

        val resultado = OpenMeteoRepository(geocoding, weather).obtener("   ")

        assertTrue(resultado.isFailure)
        val error = resultado.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertEquals(
            "La sucursal no tiene una comuna configurada",
            error?.message
        )
        assertFalse(geocodingLlamado)
        assertFalse(weatherLlamado)
    }

    @Test
    fun respuestaSinDatosActualesFallaConMensajeClaro() = runTest {
        val geocoding = object : GeocodingApi {
            override suspend fun buscar(
                name: String,
                count: Int,
                language: String,
                format: String
            ): GeocodingResponse = GeocodingResponse(
                results = listOf(
                    GeocodingResult(
                        name = "La Florida",
                        latitude = -33.53833,
                        longitude = -70.55446,
                        elevation = 648.0,
                        country = "Chile",
                        admin1 = "Region Metropolitana"
                    )
                )
            )
        }
        val weather = object : OpenMeteoApi {
            override suspend fun actual(
                latitude: Double,
                longitude: Double,
                current: String,
                timezone: String
            ): WeatherResponse = WeatherResponse(
                latitude = latitude,
                longitude = longitude,
                elevation = 648.0,
                timezone = "America/Santiago",
                current = null
            )
        }

        val resultado = OpenMeteoRepository(geocoding, weather)
            .obtener("La Florida, Chile")

        assertTrue(resultado.isFailure)
        val error = resultado.exceptionOrNull()
        assertTrue(error is IllegalStateException)
        assertEquals(
            "Open-Meteo no devolvio condiciones actuales",
            error?.message
        )
    }
}
