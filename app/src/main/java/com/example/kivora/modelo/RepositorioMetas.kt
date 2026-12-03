package com.example.kivora.modelo

/*
 * MODELO — RepositorioMetas.kt
 * Lee y guarda las metas en la tabla "metas" de SQLite (ver Tablas.kt).
 */

import android.content.ContentValues
import android.database.Cursor
import android.database.DatabaseUtils
import com.example.kivora.modelo.Tablas.Metas as M
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aFecha
import com.example.kivora.modelo.database.aLista
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.entero
import com.example.kivora.modelo.database.largo
import com.example.kivora.modelo.database.texto
import com.example.kivora.modelo.database.textoONulo
import java.time.LocalDate

object RepositorioMetas {

    private val bd get() = DatabaseHelper.bd

    // Primero las que faltan (la de fecha más próxima arriba; las que no tienen
    // fecha al final), luego las logradas
    private const val ORDEN =
        "(${M.PROGRESO} >= 100) ASC, (${M.FECHA_LIMITE} IS NULL) ASC, ${M.FECHA_LIMITE} ASC"

    fun todas(): List<Meta> = consultar(null)

    fun enProgreso(): List<Meta> = consultar("${M.PROGRESO} < 100")

    fun logradas(): List<Meta> = consultar("${M.PROGRESO} >= 100")

    fun agregar(
        titulo: String,
        descripcion: String,
        fechaLimite: LocalDate?,
        progreso: Int = 0
    ): Meta {
        // Cada meta nueva toma el siguiente color de la paleta
        val total = DatabaseUtils.queryNumEntries(bd, M.TABLA).toInt()
        val color = Colores.PALETA[total % Colores.PALETA.size]
        val p = progreso.coerceIn(0, 100)

        val id = bd.insert(M.TABLA, null, ContentValues().apply {
            put(M.TITULO, titulo)
            put(M.DESCRIPCION, descripcion)
            put(M.FECHA_LIMITE, fechaLimite?.aTextoBD())
            put(M.PROGRESO, p)
            put(M.COLOR, color)
        })
        return Meta(id.toInt(), titulo, descripcion, fechaLimite, p, Colores.aRecurso(color))
    }

    /**
     * Suma (o resta) puntos de avance sin salirse del rango 0–100.
     * @return la meta ya actualizada (o null si no existe).
     */
    fun avanzar(id: Int, puntos: Int): Meta? {
        bd.execSQL(
            "UPDATE ${M.TABLA} SET ${M.PROGRESO} = MIN(100, MAX(0, ${M.PROGRESO} + ?)) WHERE ${M.ID} = ?",
            arrayOf<Any>(puntos, id)
        )
        return consultar("${M.ID} = $id").firstOrNull()
    }

    fun eliminar(id: Int) {
        bd.delete(M.TABLA, "${M.ID} = ?", arrayOf(id.toString()))
    }

    // ------------------------------------------------------------------------

    private fun consultar(where: String?): List<Meta> =
        bd.query(M.TABLA, null, where, null, null, null, ORDEN).aLista { leer(it) }

    private fun leer(c: Cursor) = Meta(
        id = c.largo(M.ID).toInt(),
        titulo = c.texto(M.TITULO),
        descripcion = c.texto(M.DESCRIPCION),
        fechaLimite = c.textoONulo(M.FECHA_LIMITE)?.aFecha(),
        progreso = c.entero(M.PROGRESO),
        colorRes = Colores.aRecurso(c.texto(M.COLOR))
    )
}
