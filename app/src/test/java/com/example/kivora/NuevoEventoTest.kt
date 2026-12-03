package com.example.kivora

import com.example.kivora.herramientas.ValidadorEvento
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.ServicioRecordatorio
import com.example.kivora.modelo.TipoEvento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Pruebas del registro de eventos (CU-06), según el diagrama de secuencia:
 * validarDatos() y programar(evento).
 * En Android Studio: clic derecho sobre este archivo → Run 'NuevoEventoTest'.
 */
class NuevoEventoTest {

    private val hoy = LocalDate.of(2026, 11, 12)
    private val nueve = LocalTime.of(9, 0)
    private val diez = LocalTime.of(10, 0)

    private fun evento(fecha: LocalDate, inicio: LocalTime) =
        Evento("Clase", "Aula 1", fecha, inicio, inicio.plusHours(1), TipoEvento.CLASE, 0, recordatorio = true)

    // ---------- validarDatos() ----------
    @Test fun datosCorrectosNoTienenErrores() =
        assertFalse(ValidadorEvento.validar("Examen", hoy, nueve, diez, hoy).hayErrores)

    @Test fun tituloVacioEsError() =
        assertNotNull(ValidadorEvento.validar("  ", hoy, nueve, diez, hoy).titulo)

    @Test fun tituloMuyLargoEsError() =
        assertNotNull(ValidadorEvento.validar("x".repeat(41), hoy, nueve, diez, hoy).titulo)

    @Test fun fechaPasadaEsError() =
        assertNotNull(ValidadorEvento.validar("Examen", hoy.minusDays(1), nueve, diez, hoy).fecha)

    @Test fun finAntesDelInicioEsError() =
        assertNotNull(ValidadorEvento.validar("Examen", hoy, diez, nueve, hoy).horas)

    @Test fun finIgualAlInicioEsError() =
        assertNotNull(ValidadorEvento.validar("Examen", hoy, nueve, nueve, hoy).horas)

    @Test fun soloMarcaElCampoConError() {
        val errores = ValidadorEvento.validar("", hoy, nueve, diez, hoy)
        assertNotNull(errores.titulo)
        assertNull(errores.fecha)
        assertNull(errores.horas)
    }

    // ---------- programar(evento): cálculo del momento del aviso ----------
    // Se prueba calcularMomento() porque programar() además guarda en SQLite,
    // y la base de datos solo existe en el teléfono/emulador.
    @Test fun recordatorioFuturoSeProgramaQuinceMinutosAntes() {
        val ahora = LocalDateTime.of(2026, 11, 12, 8, 0)
        val momento = ServicioRecordatorio.calcularMomento(evento(hoy, nueve), ahora)
        assertEquals(LocalDateTime.of(2026, 11, 12, 8, 45), momento)
    }

    @Test fun recordatorioQueYaPasoNoSeProgramaError() {
        val ahora = LocalDateTime.of(2026, 11, 12, 8, 50) // el aviso era a las 8:45
        assertNull(ServicioRecordatorio.calcularMomento(evento(hoy, nueve), ahora))
    }
}
