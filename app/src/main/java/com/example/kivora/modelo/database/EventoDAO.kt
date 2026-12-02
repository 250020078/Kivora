package com.example.kivora.modelo.database

/*
 * MODELO — EventoDAO.kt
 * Guarda y consulta los eventos del calendario en la tabla "evento".
 *
 * Fechas y horas se guardan como texto ISO ("2026-12-01", "08:00") para que
 * se puedan ordenar y comparar directo en SQL.
 * El color se guarda por NOMBRE ("kivora_rosa") y no por R.color.xxx, porque
 * esos números cambian cada vez que compilas y se perderían los colores.
 */

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.kivora.R
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.TipoEvento
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_COLOR
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_DETALLE
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_FECHA
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_FIN
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_INICIO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_TIPO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_TITULO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.E_USUARIO_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.T_EVENTO
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class EventoDAO(context: Context) {

    private val app = context.applicationContext
    private val bd = DatabaseHelper.getInstance(context)

    /** @return id generado, o -1 si hubo un error al guardar. */
    fun insertar(usuarioId: Int, e: Evento): Long {
        val valores = valores(e).apply { put(E_USUARIO_ID, usuarioId) }
        return bd.writableDatabase.insert(T_EVENTO, null, valores)
    }

    fun actualizar(e: Evento): Boolean =
        bd.writableDatabase.update(T_EVENTO, valores(e), "$E_ID = ?", arrayOf(e.id.toString())) > 0

    fun eliminar(id: Long): Boolean =
        bd.writableDatabase.delete(T_EVENTO, "$E_ID = ?", arrayOf(id.toString())) > 0

    /** Eventos de un día, ordenados por hora de inicio. */
    fun eventosDelDia(usuarioId: Int, fecha: LocalDate): List<Evento> =
        bd.readableDatabase.query(
            T_EVENTO, null,
            "$E_USUARIO_ID = ? AND $E_FECHA = ?",
            arrayOf(usuarioId.toString(), fecha.toString()),
            null, null, E_INICIO
        ).use { c -> buildList { while (c.moveToNext()) add(leer(c)) } }

    /**
     * Todas las fechas del mes que tienen al menos un evento.
     * Una sola consulta para pintar los puntitos de todo el calendario mensual.
     */
    fun fechasConEventos(usuarioId: Int, mes: YearMonth): Set<LocalDate> =
        bd.readableDatabase.rawQuery(
            "SELECT DISTINCT $E_FECHA FROM $T_EVENTO " +
                "WHERE $E_USUARIO_ID = ? AND $E_FECHA BETWEEN ? AND ?",
            arrayOf(usuarioId.toString(), mes.atDay(1).toString(), mes.atEndOfMonth().toString())
        ).use { c -> buildSet { while (c.moveToNext()) add(LocalDate.parse(c.getString(0))) } }

    /** true si ya hay otro evento ese día que se cruza con ese horario. */
    fun hayConflicto(usuarioId: Int, fecha: LocalDate, inicio: LocalTime, fin: LocalTime): Boolean =
        bd.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $T_EVENTO WHERE $E_USUARIO_ID = ? AND $E_FECHA = ? " +
                "AND $E_FIN IS NOT NULL AND $E_INICIO < ? AND $E_FIN > ?",
            arrayOf(usuarioId.toString(), fecha.toString(), fin.toString(), inicio.toString())
        ).use { it.moveToFirst() && it.getInt(0) > 0 }

    // ------------------------------------------------------------------
    private fun valores(e: Evento) = ContentValues().apply {
        put(E_TITULO, e.titulo.trim())
        put(E_DETALLE, e.detalle.trim())
        put(E_FECHA, e.fecha.toString())
        put(E_INICIO, e.inicio.toString())
        if (e.fin != null) put(E_FIN, e.fin.toString()) else putNull(E_FIN)
        put(E_TIPO, e.tipo.name)
        put(E_COLOR, app.resources.getResourceEntryName(e.colorRes))
    }

    private fun leer(c: Cursor): Evento {
        val nombreColor = c.getString(c.getColumnIndexOrThrow(E_COLOR))
        // Convierte "kivora_rosa" de vuelta en R.color.kivora_rosa
        val colorRes = app.resources.getIdentifier(nombreColor, "color", app.packageName)
            .takeIf { it != 0 } ?: R.color.kivora_primario
        val fin = c.getString(c.getColumnIndexOrThrow(E_FIN))

        return Evento(
            id = c.getLong(c.getColumnIndexOrThrow(E_ID)),
            titulo = c.getString(c.getColumnIndexOrThrow(E_TITULO)),
            detalle = c.getString(c.getColumnIndexOrThrow(E_DETALLE)),
            fecha = LocalDate.parse(c.getString(c.getColumnIndexOrThrow(E_FECHA))),
            inicio = LocalTime.parse(c.getString(c.getColumnIndexOrThrow(E_INICIO))),
            fin = fin?.let { LocalTime.parse(it) },
            tipo = TipoEvento.valueOf(c.getString(c.getColumnIndexOrThrow(E_TIPO))),
            colorRes = colorRes
        )
    }
}
