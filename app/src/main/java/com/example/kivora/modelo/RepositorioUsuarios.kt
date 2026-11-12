package com.example.kivora.modelo

/*
 * MODELO — RepositorioUsuarios.kt
 * Guarda las cuentas creadas en la pantalla de Registro.
 * Viven en memoria (se reinician al cerrar la app), igual que lo demás.
 */

data class Usuario(
    val nombre: String,
    val correo: String,
    val contrasena: String
)

object RepositorioUsuarios {

    // La llave es el correo en minúsculas: "Alumno@UPVE.edu.mx" y
    // "alumno@upve.edu.mx" son la misma cuenta.
    private val usuarios = mutableMapOf<String, Usuario>()

    fun existe(correo: String): Boolean = usuarios.containsKey(llave(correo))

    fun buscar(correo: String): Usuario? = usuarios[llave(correo)]

    /** Regresa false si ya hay una cuenta con ese correo. */
    fun registrar(nombre: String, correo: String, contrasena: String): Boolean {
        if (existe(correo)) return false
        usuarios[llave(correo)] = Usuario(nombre.trim(), correo.trim(), contrasena)
        return true
    }

    private fun llave(correo: String) = correo.trim().lowercase()
}
