package com.example.kivora.modelo

/*
 * MODELO — RepositorioUsuarios.kt
 * Guarda las cuentas creadas en la pantalla de Registro en la tabla
 * "usuarios" de SQLite (ver Tablas.kt).
 *
 * Seguridad: la contraseña NO se guarda tal cual. Se guarda un hash
 * SHA-256 de (sal + contraseña), donde la "sal" es un valor aleatorio
 * distinto para cada usuario. Al iniciar sesión se vuelve a calcular
 * el hash y se compara.
 */

import android.content.ContentValues
import com.example.kivora.modelo.Tablas.Usuarios as U
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.largo
import com.example.kivora.modelo.database.texto
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDateTime

data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String
)

object RepositorioUsuarios {

    private val bd get() = DatabaseHelper.bd

    fun existe(correo: String): Boolean = buscar(correo) != null

    fun buscar(correo: String): Usuario? =
        bd.query(U.TABLA, arrayOf(U.ID, U.NOMBRE, U.CORREO), "${U.CORREO} = ?",
            arrayOf(llave(correo)), null, null, null
        ).use { c ->
            if (c.moveToFirst()) Usuario(c.largo(U.ID), c.texto(U.NOMBRE), c.texto(U.CORREO)) else null
        }

    /** Regresa false si ya hay una cuenta con ese correo. */
    fun registrar(nombre: String, correo: String, contrasena: String): Boolean {
        if (existe(correo)) return false
        val sal = generarSal()
        val id = bd.insert(U.TABLA, null, ContentValues().apply {
            put(U.NOMBRE, nombre.trim())
            put(U.CORREO, llave(correo))
            put(U.CONTRASENA_HASH, hash(sal, contrasena))
            put(U.SAL, sal)
            put(U.FECHA_REGISTRO, LocalDateTime.now().aTextoBD())
        })
        return id != -1L // insert regresa -1 si falló (ej. correo repetido)
    }

    /** true si la contraseña coincide con la guardada para ese correo. */
    fun contrasenaCorrecta(correo: String, contrasena: String): Boolean =
        bd.query(U.TABLA, arrayOf(U.CONTRASENA_HASH, U.SAL), "${U.CORREO} = ?",
            arrayOf(llave(correo)), null, null, null
        ).use { c ->
            c.moveToFirst() && c.texto(U.CONTRASENA_HASH) == hash(c.texto(U.SAL), contrasena)
        }

    // "Alumno@UPVE.edu.mx" y "alumno@upve.edu.mx" son la misma cuenta
    private fun llave(correo: String) = correo.trim().lowercase()

    private fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.aHex()
    }

    private fun hash(sal: String, contrasena: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((sal + contrasena).toByteArray(Charsets.UTF_8))
            .aHex()

    private fun ByteArray.aHex(): String = joinToString("") { "%02x".format(it) }
}
