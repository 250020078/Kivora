package com.example.kivora.modelo

/*
 * MODELO — ServicioRecordatorio.kt
 * Paso "programar(evento)" del diagrama de secuencia de Kivora.
 * Calcula cuándo avisar (15 minutos antes del evento) y guarda el recordatorio.
 * Si ese momento ya pasó, no se puede programar: es el caso
 * "Error al programar" del diagrama.
 *
 * Nota: por ahora solo guarda los recordatorios; para que el teléfono
 * muestre una notificación real habría que usar AlarmManager.
 */

import java.time.LocalDateTime

data class Recordatorio(
    val evento: Evento,
    val momento: LocalDateTime // cuándo se debe avisar
)

object ServicioRecordatorio {

    const val MINUTOS_ANTES = 15L

    private val recordatorios = mutableListOf<Recordatorio>()

    /**
     * Programa el aviso del evento.
     * @return true si se programó; false si la hora del aviso ya pasó.
     */
    fun programar(evento: Evento, ahora: LocalDateTime = LocalDateTime.now()): Boolean {
        val momento = evento.fecha.atTime(evento.inicio).minusMinutes(MINUTOS_ANTES)
        if (momento.isBefore(ahora)) return false
        recordatorios.add(Recordatorio(evento, momento))
        return true
    }

    /** Recordatorios que todavía no llegan, el más próximo primero. */
    fun pendientes(ahora: LocalDateTime = LocalDateTime.now()): List<Recordatorio> =
        recordatorios.filter { !it.momento.isBefore(ahora) }.sortedBy { it.momento }
}
