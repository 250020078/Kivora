package com.example.kivora.modelo.database

/*
 * MODELO — NotaDAO.kt
 * Guarda y consulta las notas del usuario en la tabla "nota".
 */

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_CONTENIDO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_FECHA_CREACION
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_FECHA_MODIFICACION
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_TITULO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.N_USUARIO_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.T_NOTA
import com.example.kivora.modelo.entity.Nota

class NotaDAO(context: Context) {

    private val bd = DatabaseHelper.getInstance(context)

    /** Las fechas de creación/modificación se ponen solas con la hora actual. */
    fun insertar(usuarioId: Int, n: Nota): Long {
        val ahora = System.currentTimeMillis()
        val valores = ContentValues().apply {
            put(N_USUARIO_ID, usuarioId)
            put(N_TITULO, n.titulo.trim())
            put(N_CONTENIDO, n.contenido)
            put(N_FECHA_CREACION, ahora)
            put(N_FECHA_MODIFICACION, ahora)
        }
        return bd.writableDatabase.insert(T_NOTA, null, valores)
    }

    fun actualizar(n: Nota): Boolean {
        val valores = ContentValues().apply {
            put(N_TITULO, n.titulo.trim())
            put(N_CONTENIDO, n.contenido)
            put(N_FECHA_MODIFICACION, System.currentTimeMillis())
        }
        return bd.writableDatabase.update(T_NOTA, valores, "$N_ID = ?", arrayOf(n.id.toString())) > 0
    }

    fun eliminar(id: Int): Boolean =
        bd.writableDatabase.delete(T_NOTA, "$N_ID = ?", arrayOf(id.toString())) > 0

    /** Notas del usuario, la editada más recientemente primero. */
    fun listar(usuarioId: Int): List<Nota> =
        consultar("$N_USUARIO_ID = ?", arrayOf(usuarioId.toString()))

    /** Busca el texto en el título o en el contenido. */
    fun buscar(usuarioId: Int, texto: String): List<Nota> {
        val patron = "%${texto.trim()}%"
        return consultar(
            "$N_USUARIO_ID = ? AND ($N_TITULO LIKE ? OR $N_CONTENIDO LIKE ?)",
            arrayOf(usuarioId.toString(), patron, patron)
        )
    }

    // ------------------------------------------------------------------
    private fun consultar(where: String, args: Array<String>): List<Nota> =
        bd.readableDatabase.query(T_NOTA, null, where, args, null, null, "$N_FECHA_MODIFICACION DESC")
            .use { c -> buildList { while (c.moveToNext()) add(leer(c)) } }

    private fun leer(c: Cursor) = Nota(
        id = c.getInt(c.getColumnIndexOrThrow(N_ID)),
        titulo = c.getString(c.getColumnIndexOrThrow(N_TITULO)),
        contenido = c.getString(c.getColumnIndexOrThrow(N_CONTENIDO)),
        fechaCreacion = c.getLong(c.getColumnIndexOrThrow(N_FECHA_CREACION)),
        fechaModificacion = c.getLong(c.getColumnIndexOrThrow(N_FECHA_MODIFICACION))
    )
}
