package com.example.kivora.modelo

/*
 * MODELO — RepositorioNotas.kt
 * Lee y guarda las notas en la tabla "notas" de SQLite (ver Tablas.kt).
 */

import android.content.ContentValues
import android.database.Cursor
import android.database.DatabaseUtils
import com.example.kivora.modelo.Tablas.Notas as N
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aFechaHora
import com.example.kivora.modelo.database.aLista
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.largo
import com.example.kivora.modelo.database.texto
import java.time.LocalDateTime

object RepositorioNotas {

    private val bd get() = DatabaseHelper.bd

    // La modificada más recientemente arriba
    private const val ORDEN = "${N.FECHA_MODIFICACION} DESC, ${N.ID} DESC"

    fun todas(): List<Nota> = consultar(null, null)

    /**
     * Notas que contienen el texto en el título o en el contenido.
     * Se busca con LIKE en SQLite; los caracteres % y _ que escriba el
     * usuario se "escapan" para que se busquen tal cual.
     */
    fun buscar(texto: String): List<Nota> {
        val t = texto.trim()
        if (t.isEmpty()) return todas()
        val patron = "%" + t.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%"
        return consultar(
            "${N.TITULO} LIKE ? ESCAPE '\\' OR ${N.CONTENIDO} LIKE ? ESCAPE '\\'",
            arrayOf(patron, patron)
        )
    }

    fun agregar(titulo: String, contenido: String, fecha: LocalDateTime = LocalDateTime.now()): Nota {
        val id = bd.insert(N.TABLA, null, ContentValues().apply {
            put(N.TITULO, titulo)
            put(N.CONTENIDO, contenido)
            put(N.FECHA_CREACION, fecha.aTextoBD())
            put(N.FECHA_MODIFICACION, fecha.aTextoBD())
        })
        return Nota(id.toInt(), titulo, contenido, fecha, fecha)
    }

    fun editar(id: Int, titulo: String, contenido: String) {
        bd.update(N.TABLA, ContentValues().apply {
            put(N.TITULO, titulo)
            put(N.CONTENIDO, contenido)
            put(N.FECHA_MODIFICACION, LocalDateTime.now().aTextoBD())
        }, "${N.ID} = ?", arrayOf(id.toString()))
    }

    fun eliminar(id: Int) {
        bd.delete(N.TABLA, "${N.ID} = ?", arrayOf(id.toString()))
    }

    fun total(): Int = DatabaseUtils.queryNumEntries(bd, N.TABLA).toInt()

    // ------------------------------------------------------------------------

    private fun consultar(where: String?, args: Array<String>?): List<Nota> =
        bd.query(N.TABLA, null, where, args, null, null, ORDEN).aLista { leer(it) }

    private fun leer(c: Cursor) = Nota(
        id = c.largo(N.ID).toInt(),
        titulo = c.texto(N.TITULO),
        contenido = c.texto(N.CONTENIDO),
        fechaCreacion = c.texto(N.FECHA_CREACION).aFechaHora(),
        fechaModificacion = c.texto(N.FECHA_MODIFICACION).aFechaHora()
    )
}
