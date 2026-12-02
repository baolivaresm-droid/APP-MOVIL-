package com.example.appmovil

import com.example.appmovil.viewmodels.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun passwordValidaMayusculaMinusculaNumeroYSimbolo() {
        assertNull(Validaciones.password("Induztek2026!"))
        assertEquals(
            "Debe incluir una mayúscula",
            Validaciones.password("induztek2026!")
        )
        assertEquals(
            "Debe incluir un símbolo",
            Validaciones.password("Induztek2026")
        )
        assertEquals(
            "Mínimo 8 caracteres",
            Validaciones.password("Ab1!")
        )
    }

    @Test
    fun rutAceptaFormatoChilenoYRechazaLargoIncorrecto() {
        assertNull(Validaciones.rut("76.123.456-7"))
        assertEquals(
            "El RUT debe tener 9 dígitos, ej: 76.123.456-7",
            Validaciones.rut("123-4")
        )
        assertEquals(
            "El RUT solo contiene números",
            Validaciones.rut("76.123.45K-7")
        )
    }

    @Test
    fun medicionYprecioValidanElProtocolo() {
        assertNull(Validaciones.medicion("Aislamiento 2.8 GΩ"))
        assertEquals(
            "Medición muy corta, ej: 2.8 GΩ",
            Validaciones.medicion("2")
        )
        assertNull(Validaciones.precio("85000"))
        assertNull(Validaciones.precio("85.000,50"))
        assertEquals("Ingresa un valor numérico", Validaciones.precio("abc"))
    }

    @Test
    fun codigoMaquinaSoloPermiteLetrasNumerosYGuion() {
        assertNull(Validaciones.codigoMaquina("REL-123"))
        assertEquals(
            "Solo letras, números y guion",
            Validaciones.codigoMaquina("REL 123")
        )
    }

    @Test
    fun precioRechazaValoresNegativos() {
        assertEquals(
            "El valor no puede ser negativo",
            Validaciones.precio("-1")
        )
        assertEquals(
            "El valor no puede ser negativo",
            Validaciones.precio("-85000")
        )
        assertEquals(
            "El valor no puede ser negativo",
            Validaciones.precio("-85.000,50")
        )
        assertNull(Validaciones.precio("0"))
    }

    @Test
    fun precioVacioEsValidoPorqueElCampoEsOpcional() {
        assertNull(Validaciones.precio(""))
        assertNull(Validaciones.precio("   "))
        assertNull(Validaciones.precioNumero(""))
        assertEquals(85000.0, Validaciones.precioNumero("85000") ?: 0.0, 0.001)
    }

    @Test
    fun precioNumeroInterpretaMontosEnFormatoChileno() {
        assertEquals(85000.0, Validaciones.precioNumero("85000") ?: 0.0, 0.001)
        assertEquals(85000.0, Validaciones.precioNumero("85.000") ?: 0.0, 0.001)
        assertEquals(1250000.0, Validaciones.precioNumero("1.250.000") ?: 0.0, 0.001)
        assertEquals(85000.50, Validaciones.precioNumero("85.000,50") ?: 0.0, 0.001)
        assertEquals(85000.50, Validaciones.precioNumero("85000,50") ?: 0.0, 0.001)
        assertEquals(85000.5, Validaciones.precioNumero("85000.5") ?: 0.0, 0.001)

        assertNull(Validaciones.precioNumero("texto"))
        assertNull(Validaciones.precioNumero("85.000.50"))
        assertNull(Validaciones.precioNumero("85,00,50"))
        assertNull(Validaciones.precioNumero("85 000"))

        assertEquals("85000,5", Validaciones.precioParaEdicion(85000.5))
        assertEquals("1250000", Validaciones.precioParaEdicion(1_250_000.0))
        assertEquals("10000000", Validaciones.precioParaEdicion(10_000_000.0))
        assertEquals("1,005", Validaciones.precioParaEdicion(1.005))
        assertEquals(
            85000.5,
            Validaciones.precioNumero(Validaciones.precioParaEdicion(85000.5)) ?: 0.0,
            0.001
        )
    }
}
