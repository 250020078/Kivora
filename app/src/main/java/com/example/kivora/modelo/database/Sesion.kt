package com.example.kivora.modelo.database

/*
 * MODELO — Sesion.kt
 * Recuerda qué usuario inició sesión (aunque se cierre la app), para que
 * cada pantalla sepa de quién son los eventos, notas y horarios.
 */

import android.content.Context

object Sesion {

    private const val PREFS = "kivora_sesion"
    private const val CLAVE_ID = "usuario_id"
    private const val CLAVE_NOMBRE = "usuario_nombre"
    const val SIN_SESION = -1

    fun iniciar(context: Context, usuarioId: Int, nombre: String) {
        prefs(context).edit()
            .putInt(CLAVE_ID, usuarioId)
            .putString(CLAVE_NOMBRE, nombre)
            .apply()
    }

    fun cerrar(context: Context) = prefs(context).edit().clear().apply()

    fun usuarioId(context: Context): Int = prefs(context).getInt(CLAVE_ID, SIN_SESION)

    fun nombre(context: Context): String = prefs(context).getString(CLAVE_NOMBRE, "") ?: ""

    fun activa(context: Context): Boolean = usuarioId(context) != SIN_SESION

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
