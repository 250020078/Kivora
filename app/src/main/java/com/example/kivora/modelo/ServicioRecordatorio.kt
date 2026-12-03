package com.example.kivora.modelo

/*
 * MODELO — ServicioRecordatorio.kt
 * Paso "programar(evento)" del diagrama de secuencia de Kivora.
 * Calcula cuándo avisar (15 minutos antes del evento) y guarda el
 * recordatorio en la tabla "recordatorios" de SQLite.
 * Si ese momento ya pasó, no se puede programar: es el caso
 * "Error al programar" del diagrama.
 *
 * Nota: por ahora solo guarda los recordatorios; para que el teléfono
 * muestre una notificación real habría que usar AlarmManager.
 */

import android.content.ContentValues
import com.example.kivora.modelo.Tablas.Eventos as E
import com.example.kivora.modelo.Tablas.Recordatorios as Rec
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aFechaHora
import com.example.kivora.modelo.database.aLista
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.texto
import java.time.LocalDateTime

data class Recordatorio(
    val evento: Evento,
    val momento: LocalDateTime // cuándo se debe avisar
)

object ServicioRecordatorio {

    const val MINUTOS_ANTES = 15L

    private val bd get() = DatabaseHelper.bd

    /**
     * Calcula el momento del aviso (no toca la base de datos, por eso
     * se puede probar en las pruebas unitarias).
     * @return el momento, o null si ya pasó.
     */
    fun calcularMomento(evento: Evento, ahora: LocalDateTime = LocalDateTime.now()): LocalDateTime? {
        val momento = evento.fecha.atTime(evento.inicio).minusMinutes(MINUTOS_ANTES)
        return if (momento.isBefore(ahora)) null else momento
    }

    /**
     * Programa el aviso del evento y lo guarda en la base de datos.
     * El evento ya debe estar guardado (con id) por RepositorioEventos.agregar().
     * @return true si se programó; false si la hora del aviso ya pasó.
     */
    fun programar(evento: Evento, ahora: LocalDateTime = LocalDateTime.now()): Boolean {
        val momento = calcularMomento(evento, ahora) ?: return false
        require(evento.id > 0) { "Guarda el evento con RepositorioEventos.agregar() antes de programarlo" }
        bd.insert(Rec.TABLA, null, ContentValues().apply {
            put(Rec.EVENTO_ID, evento.id)
            put(Rec.MOMENTO, momento.aTextoBD())
        })
        return true
    }

    /** Recordatorios que todavía no llegan, el más próximo primero. */
    fun pendientes(ahora: LocalDateTime = LocalDateTime.now()): List<Recordatorio> =
        bd.rawQuery(
            """SELECT e.*, r.${Rec.MOMENTO}
               FROM ${Rec.TABLA} r
               JOIN ${E.TABLA} e ON e.${E.ID} = r.${Rec.EVENTO_ID}
               WHERE r.${Rec.MOMENTO} >= ?
               ORDER BY r.${Rec.MOMENTO}""",
            arrayOf(ahora.aTextoBD())
        ).aLista { c ->
            Recordatorio(RepositorioEventos.leerEvento(c), c.texto(Rec.MOMENTO).aFechaHora())
        }
}
