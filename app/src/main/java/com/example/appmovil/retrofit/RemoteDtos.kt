package com.example.appmovil.retrofit

import com.example.appmovil.repository.models.CondicionesAmbientales

/**
 * DTO de red para mediciones.
 *
 * No incluye `fotoPath`: es una ruta local del dispositivo y no debe viajar
 * al backend. `id` es el id remoto del servidor cuando se actualiza.
 */
data class MedicionDto(
    val id: Long? = null,
    val maquinaId: Long,
    val usuarioId: Long? = null,
    val valores: String,
    val observaciones: String = "",
    val fechaHora: String,
    val precio: Double? = null,
    val condiciones: CondicionesAmbientales = CondicionesAmbientales()
)

/**
 * DTO de red para informes/protocolos.
 *
 * No incluye `pdfPath` ni `fotoPath`: son rutas locales. `pdfPath` se usa para
 * compartir el PDF en el dispositivo; `fotoPath` referencia evidencia local.
 */
data class InformeDto(
    val id: Long? = null,
    val medicionId: Long,
    val empresaId: Long,
    val sucursalId: Long,
    val maquinaId: Long,
    val usuarioId: Long,
    val codigo: String,
    val categoria: String,
    val valores: String,
    val observaciones: String = "",
    val precio: Double? = null,
    val fechaHora: String,
    val previaValores: String? = null,
    val previaFecha: String? = null,
    val condiciones: CondicionesAmbientales = CondicionesAmbientales()
)
