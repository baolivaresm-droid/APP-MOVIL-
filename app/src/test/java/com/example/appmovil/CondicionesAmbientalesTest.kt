package com.example.appmovil

import com.example.appmovil.repository.models.CondicionesAmbientales
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CondicionesAmbientalesTest {

    @Test
    fun sinDatosNoEstaDisponibleYloIndicaEnElPdf() {
        val condiciones = CondicionesAmbientales()
        assertFalse(condiciones.disponible)
        assertTrue(condiciones.textoPdf().contains("Sin condiciones ambientales"))
    }

    @Test
    fun resumenIncluyeTemperaturaHumedadPresionYviento() {
        val condiciones = CondicionesAmbientales(
            temperatura = 22.6,
            humedad = 57.0,
            presionSuperficial = 939.9,
            viento = 8.6,
            fuente = CondicionesAmbientales.FUENTE
        )
        val resumen = condiciones.resumen()
        assertTrue(condiciones.disponible)
        assertTrue(resumen.contains("°C"))
        assertTrue(resumen.contains("% HR"))
        assertTrue(resumen.contains("hPa"))
        assertTrue(resumen.contains("km/h"))
    }

    @Test
    fun advertenciasDetectanHumedadAltaYcondensacion() {
        val condiciones = CondicionesAmbientales(
            temperatura = 12.0,
            humedad = 85.0,
            puntoRocio = 11.0,
            viento = 45.0
        )
        val advertencias = condiciones.advertencias()
        assertTrue(advertencias.any { it.contains("Humedad alta") })
        assertTrue(advertencias.any { it.contains("condensacion") })
        assertTrue(advertencias.any { it.contains("Viento fuerte") })
    }
}
