package com.example.appmovil

import com.example.appmovil.retrofit.InformeDto
import com.example.appmovil.retrofit.MedicionDto
import com.google.gson.Gson
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteDtosTest {

    @Test
    fun medicionDtoNoEnviaRutaLocalFoto() {
        val json = Gson().toJson(
            MedicionDto(
                maquinaId = 1L,
                usuarioId = 2L,
                valores = "Aislamiento 2.8 GΩ",
                observaciones = "ok",
                fechaHora = "2026-11-30T20:15:00",
                precio = 85000.0
            )
        )

        assertFalse(json.contains("fotoPath"))
        assertTrue(json.contains("condiciones"))
    }

    @Test
    fun informeDtoNoEnviaRutasLocalesPdfNiFoto() {
        val json = Gson().toJson(
            InformeDto(
                medicionId = 10L,
                empresaId = 1L,
                sucursalId = 3L,
                maquinaId = 4L,
                usuarioId = 2L,
                codigo = "TRA-001",
                categoria = "Transformadores",
                valores = "Aislamiento 2.8 GΩ",
                observaciones = "ok",
                fechaHora = "2026-11-30T20:15:00",
                previaValores = null,
                previaFecha = null
            )
        )

        assertFalse(json.contains("pdfPath"))
        assertFalse(json.contains("fotoPath"))
        assertTrue(json.contains("condiciones"))
    }
}
