package com.example.kivora.modelo

/*
 * MODELO — RepositorioTareas.kt
 * Lee y guarda las tareas en la tabla "tareas" de SQLite (ver Tablas.kt).
 * Las pantallas llaman las mismas funciones de siempre; solo cambió
 * de dónde salen los datos.
 *
 * El calendario (RepositorioEventos) también lee de aquí, así que una
 * tarea nueva aparece automáticamente en el calendario mensual y semanal.
 */

import android.content.ContentValues
import android.database.Cursor
import com.example.kivora.modelo.Tablas.Tareas as T
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aEnteroBD
import com.example.kivora.modelo.database.aFecha
import com.example.kivora.modelo.database.aHora
import com.example.kivora.modelo.database.aLista
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.booleano
import com.example.kivora.modelo.database.largo
import com.example.kivora.modelo.database.texto
import java.time.LocalDate
import java.time.LocalTime

object RepositorioTareas {

    private val bd get() = DatabaseHelper.bd

    // Pendientes primero (la más próxima arriba), luego las completadas
    private const val ORDEN = "${T.COMPLETADA} ASC, ${T.FECHA_ENTREGA} ASC, ${T.HORA_ENTREGA} ASC"

    // Colores fijos para las materias conocidas; las nuevas toman uno de la paleta
    private val colorPorMateria = mapOf(
        "Programación" to "kivora_azul",
        "Psicología" to "kivora_rosa",
        "Taller de TI" to "kivora_salvia",
        "Karate" to "kivora_durazno"
    )

    fun todas(): List<Tarea> = consultar(null, null)

    fun pendientes(): List<Tarea> = consultar("${T.COMPLETADA} = 0", null)

    fun completadas(): List<Tarea> = consultar("${T.COMPLETADA} = 1", null)

    /** Tareas que se entregan en una fecha (las usa el calendario). */
    fun delDia(fecha: LocalDate): List<Tarea> =
        consultar("${T.FECHA_ENTREGA} = ?", arrayOf(fecha.aTextoBD()))

    fun agregar(
        titulo: String,
        materia: String,
        fecha: LocalDate,
        hora: LocalTime,
        completada: Boolean = false
    ): Tarea {
        val color = colorDe(materia)
        val id = bd.insert(T.TABLA, null, ContentValues().apply {
            put(T.TITULO, titulo)
            put(T.MATERIA, materia)
            put(T.FECHA_ENTREGA, fecha.aTextoBD())
            put(T.HORA_ENTREGA, hora.aTextoBD())
            put(T.COMPLETADA, completada.aEnteroBD())
            put(T.COLOR, color)
        })
        return Tarea(id.toInt(), titulo, materia, fecha, hora, completada, Colores.aRecurso(color))
    }

    fun cambiarEstado(id: Int, completada: Boolean) {
        bd.update(T.TABLA, ContentValues().apply { put(T.COMPLETADA, completada.aEnteroBD()) },
            "${T.ID} = ?", arrayOf(id.toString()))
    }

    fun eliminar(id: Int) {
        bd.delete(T.TABLA, "${T.ID} = ?", arrayOf(id.toString()))
    }

    // ------------------------------------------------------------------------

    private fun consultar(where: String?, args: Array<String>?): List<Tarea> =
        bd.query(T.TABLA, null, where, args, null, null, ORDEN).aLista { leer(it) }

    private fun leer(c: Cursor) = Tarea(
        id = c.largo(T.ID).toInt(),
        titulo = c.texto(T.TITULO),
        materia = c.texto(T.MATERIA),
        fechaEntrega = c.texto(T.FECHA_ENTREGA).aFecha(),
        horaEntrega = c.texto(T.HORA_ENTREGA).aHora(),
        completada = c.booleano(T.COMPLETADA),
        colorRes = Colores.aRecurso(c.texto(T.COLOR))
    )

    /**
     * Color de una materia: el que ya tiene en la base de datos; si es nueva,
     * el fijo (si es conocida) o el siguiente de la paleta.
     */
    private fun colorDe(materia: String): String {
        bd.rawQuery(
            "SELECT ${T.COLOR} FROM ${T.TABLA} WHERE ${T.MATERIA} = ? COLLATE NOCASE LIMIT 1",
            arrayOf(materia)
        ).use { if (it.moveToFirst()) return it.getString(0) }

        colorPorMateria[materia]?.let { return it }

        val materiasDistintas = bd.rawQuery(
            "SELECT COUNT(DISTINCT ${T.MATERIA}) FROM ${T.TABLA}", null
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        return Colores.PALETA[materiasDistintas % Colores.PALETA.size]
    }
}
