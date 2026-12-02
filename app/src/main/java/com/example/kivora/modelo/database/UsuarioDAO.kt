package com.example.kivora.modelo.database

/*
 * MODELO — UsuarioDAO.kt
 * Registro e inicio de sesión contra la tabla "usuario".
 * La contraseña NUNCA se guarda en texto plano: se guarda su hash SHA-256.
 */

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import com.example.kivora.modelo.database.DatabaseHelper.Companion.T_USUARIO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.U_CONTRASENA
import com.example.kivora.modelo.database.DatabaseHelper.Companion.U_CORREO
import com.example.kivora.modelo.database.DatabaseHelper.Companion.U_ID
import com.example.kivora.modelo.database.DatabaseHelper.Companion.U_NOMBRE
import com.example.kivora.modelo.entity.usuario
import java.security.MessageDigest

class UsuarioDAO(context: Context) {

    private val bd = DatabaseHelper.getInstance(context)

    /**
     * Guarda un usuario nuevo. "u.contrasena" llega en texto plano y aquí se cifra.
     * @return el id generado, o -1 si el correo ya estaba registrado.
     */
    fun registrar(u: usuario): Long {
        val valores = ContentValues().apply {
            put(U_NOMBRE, u.nombre.trim())
            put(U_CORREO, normalizar(u.correo))
            put(U_CONTRASENA, hash(u.contrasena))
        }
        return try {
            bd.writableDatabase.insertWithOnConflict(
                T_USUARIO, null, valores, SQLiteDatabase.CONFLICT_ABORT
            )
        } catch (e: SQLiteConstraintException) {
            -1L // correo repetido (columna UNIQUE)
        }
    }

    /** @return el usuario si correo y contraseña coinciden; null si no. */
    fun iniciarSesion(correo: String, contrasena: String): usuario? =
        bd.readableDatabase.query(
            T_USUARIO, null,
            "$U_CORREO = ? AND $U_CONTRASENA = ?",
            arrayOf(normalizar(correo), hash(contrasena)),
            null, null, null
        ).use { c -> if (c.moveToFirst()) leer(c) else null }

    fun existeCorreo(correo: String): Boolean =
        bd.readableDatabase.query(
            T_USUARIO, arrayOf(U_ID), "$U_CORREO = ?",
            arrayOf(normalizar(correo)), null, null, null
        ).use { it.count > 0 }

    fun obtenerPorId(id: Int): usuario? =
        bd.readableDatabase.query(
            T_USUARIO, null, "$U_ID = ?", arrayOf(id.toString()), null, null, null
        ).use { c -> if (c.moveToFirst()) leer(c) else null }

    fun actualizarNombre(id: Int, nombre: String): Boolean {
        val valores = ContentValues().apply { put(U_NOMBRE, nombre.trim()) }
        return bd.writableDatabase.update(T_USUARIO, valores, "$U_ID = ?", arrayOf(id.toString())) > 0
    }

    fun cambiarContrasena(id: Int, actual: String, nueva: String): Boolean {
        val valores = ContentValues().apply { put(U_CONTRASENA, hash(nueva)) }
        return bd.writableDatabase.update(
            T_USUARIO, valores, "$U_ID = ? AND $U_CONTRASENA = ?",
            arrayOf(id.toString(), hash(actual))
        ) > 0
    }

    /** Borra al usuario y, por ON DELETE CASCADE, también sus eventos, notas y horarios. */
    fun eliminar(id: Int): Boolean =
        bd.writableDatabase.delete(T_USUARIO, "$U_ID = ?", arrayOf(id.toString())) > 0

    // ------------------------------------------------------------------
    private fun leer(c: Cursor) = usuario(
        id = c.getInt(c.getColumnIndexOrThrow(U_ID)),
        nombre = c.getString(c.getColumnIndexOrThrow(U_NOMBRE)),
        correo = c.getString(c.getColumnIndexOrThrow(U_CORREO)),
        contrasena = c.getString(c.getColumnIndexOrThrow(U_CONTRASENA)) // es el hash
    )

    private fun normalizar(correo: String) = correo.trim().lowercase()

    private fun hash(texto: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(texto.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
