package com.example.kivora.modelo.database

/*
 * MODELO — HorarioDAO.kt
 * Guarda y consulta los bloques del horario semanal en la tabla "horario".
 */

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_AULA
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_DIA_SEMANA
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_HORA_FIN
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_HORA_INICIO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_MATERIA_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.H_USUARIO_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.T_HORARIO
import com.example.kivora.modelo.entity.Horario

class HorarioDAO(context: Context) {

    private val bd = DatabaseHelper.getInstance(context)

    fun insertar(usuarioId: Int, h: Horario): Long {
        val valores = valores(h).apply { put(H_USUARIO_ID, usuarioId) }
        return bd.writableDatabase.insert(T_HORARIO, null, valores)
    }

    fun actualizar(h: Horario): Boolean =
        bd.writableDatabase.update(T_HORARIO, valores(h), "$H_ID = ?", arrayOf(h.id.toString())) > 0

    fun eliminar(id: Int): Boolean =
        bd.writableDatabase.delete(T_HORARIO, "$H_ID = ?", arrayOf(id.toString())) > 0

    /** Horario completo de la semana, ordenado por día y hora. */
    fun listarSemana(usuarioId: Int): List<Horario> =
        consultar("$H_USUARIO_ID = ?", arrayOf(usuarioId.toString()))

    /** Bloques de un día (1 = lunes ... 7 = domingo). */
    fun listarPorDia(usuarioId: Int, diaSemana: Int): List<Horario> =
        consultar("$H_USUARIO_ID = ? AND $H_DIA_SEMANA = ?", arrayOf(usuarioId.toString(), diaSemana.toString()))

    // ------------------------------------------------------------------
    private fun valores(h: Horario) = ContentValues().apply {
        put(H_MATERIA_ID, h.materiaId)
        put(H_DIA_SEMANA, h.diaSemana)
        put(H_HORA_INICIO, h.horaInicio)
        put(H_HORA_FIN, h.horaFin)
        if (h.aula != null) put(H_AULA, h.aula) else putNull(H_AULA)
    }

    private fun consultar(where: String, args: Array<String>): List<Horario> =
        bd.readableDatabase.query(T_HORARIO, null, where, args, null, null, "$H_DIA_SEMANA, $H_HORA_INICIO")
            .use { c -> buildList { while (c.moveToNext()) add(leer(c)) } }

    private fun leer(c: Cursor) = Horario(
        id = c.getInt(c.getColumnIndexOrThrow(H_ID)),
        materiaId = c.getInt(c.getColumnIndexOrThrow(H_MATERIA_ID)),
        diaSemana = c.getInt(c.getColumnIndexOrThrow(H_DIA_SEMANA)),
        horaInicio = c.getString(c.getColumnIndexOrThrow(H_HORA_INICIO)),
        horaFin = c.getString(c.getColumnIndexOrThrow(H_HORA_FIN)),
        aula = c.getString(c.getColumnIndexOrThrow(H_AULA))
    )
}
