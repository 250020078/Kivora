package com.example.kivora.modelo

/*
 * MODELO — SesionUsuario.kt
 * Guarda quién inició sesión mientras la app está abierta.
 * La llenan Login y Registro; la leen Inicio y Perfil.
 */

object SesionUsuario {

    var nombre: String = ""
        private set
    var correo: String = ""
        private set

    val activa: Boolean
        get() = correo.isNotEmpty()

    /** Primera letra del nombre para el círculo del perfil ("Hecmar" → "H"). */
    val inicial: String
        get() = nombre.trim().firstOrNull()?.uppercase() ?: "?"

    fun iniciar(nombre: String, correo: String) {
        this.nombre = nombre.trim()
        this.correo = correo.trim()
    }

    fun cerrar() {
        nombre = ""
        correo = ""
    }
}
