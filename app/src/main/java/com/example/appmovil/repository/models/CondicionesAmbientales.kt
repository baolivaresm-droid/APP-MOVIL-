package com.example.appmovil.repository.models

import java.util.Locale

/**
 * Foto de las condiciones ambientales al momento de la medicion.
 * Se obtiene desde Open-Meteo y se guarda junto a la medicion y al informe.
 */
data class CondicionesAmbientales(
    val temperatura: Double? = null,
    val humedad: Double? = null,
    val puntoRocio: Double? = null,
    val presionSuperficial: Double? = null,
    val presionNivelMar: Double? = null,
    val viento: Double? = null,
    val altitud: Double? = null,
    val codigoClima: Int? = null,
    val fechaConsulta: String? = null,
    val fuente: String? = null
) {
    val disponible: Boolean
        get() = temperatura != null || humedad != null || presionSuperficial != null

    fun resumen(): String {
        if (!disponible) return "Sin condiciones ambientales registradas"
        val partes = buildList {
            temperatura?.let { add("${formato(it)} °C") }
            humedad?.let { add("${formato(it)} % HR") }
            presionSuperficial?.let { add("${formato(it)} hPa") }
            viento?.let { add("${formato(it)} km/h") }
        }
        return partes.joinToString(" · ")
    }

    /**
     * Alertas simples para el tecnico. No reemplazan el criterio tecnico,
     * solo ayudan a detectar condiciones que pueden afectar la prueba.
     */
    fun advertencias(): List<String> = buildList {
        val h = humedad
        val t = temperatura
        val rocio = puntoRocio
        if (h != null && h >= 80.0) {
            add("Humedad alta: revisar aislamiento y riesgo de condensacion.")
        }
        if (t != null && rocio != null && (t - rocio) <= 2.0) {
            add("Punto de rocio muy cercano a la temperatura: riesgo de condensacion.")
        }
        if (viento != null && viento >= 40.0) {
            add("Viento fuerte: precaucion en terreno.")
        }
        if (temperatura != null && (temperatura <= 0.0 || temperatura >= 40.0)) {
            add("Temperatura extrema: revisar condiciones de operacion del equipo.")
        }
    }

    fun textoPdf(): String {
        if (!disponible) return "Sin condiciones ambientales registradas."
        return buildList {
            temperatura?.let { add("Temperatura: ${formato(it)} °C") }
            humedad?.let { add("Humedad relativa: ${formato(it)} %") }
            puntoRocio?.let { add("Punto de rocio: ${formato(it)} °C") }
            presionSuperficial?.let { add("Presion superficial: ${formato(it)} hPa") }
            presionNivelMar?.let { add("Presion nivel del mar: ${formato(it)} hPa") }
            viento?.let { add("Viento: ${formato(it)} km/h") }
            altitud?.let { add("Altitud: ${formato(it)} m") }
            fechaConsulta?.let { add("Consultado: $it") }
            fuente?.let { add("Fuente: $it") }
        }.joinToString("\n")
    }

    private fun formato(valor: Double): String =
        String.format(Locale.getDefault(), "%.1f", valor)

    companion object {
        const val FUENTE = "Open-Meteo"
    }
}
