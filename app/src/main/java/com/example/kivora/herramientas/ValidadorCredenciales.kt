package com.example.kivora.herramientas

/*
 * HERRAMIENTAS — ValidadorCredenciales.kt
 * Reglas para validar el correo y la contraseña del login.
 * Cada función regresa null si el dato es válido, o el mensaje de error
 * que se muestra debajo del campo.
 *
 *  - Correo: obligatorio, con "@" y un "." después de la arroba
 *            (ej. alumno@upve.edu.mx).
 *  - Contraseña: obligatoria, mínimo 8 caracteres, con al menos una letra
 *                y al menos un número (solo letras y números).
 *  - Registro: nombre con solo letras y confirmación igual a la contraseña.
 */

object ValidadorCredenciales {

    const val LONGITUD_MINIMA = 8

    // texto@texto.texto, sin espacios
    private val patronCorreo = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validarCorreo(correo: String): String? {
        val c = correo.trim()
        return when {
            c.isEmpty() -> "Escribe tu correo"
            !c.contains('@') -> "El correo debe tener @"
            !c.substringAfter('@').contains('.') -> "El correo debe tener un punto (.) después de la @"
            !patronCorreo.matches(c) -> "Correo inválido (ej. alumno@upve.edu.mx)"
            else -> null
        }
    }

    fun validarContrasena(contrasena: String): String? = when {
        contrasena.isEmpty() -> "Escribe tu contraseña"
        contrasena.length < LONGITUD_MINIMA -> "Debe tener al menos $LONGITUD_MINIMA caracteres"
        !contrasena.all { it.isLetterOrDigit() } -> "Usa solo letras y números (sin espacios ni símbolos)"
        contrasena.none { it.isLetter() } -> "Debe incluir al menos una letra"
        contrasena.none { it.isDigit() } -> "Debe incluir al menos un número"
        else -> null
    }

    /** Nombre del registro: obligatorio y de al menos 2 letras. */
    fun validarNombre(nombre: String): String? {
        val n = nombre.trim()
        return when {
            n.isEmpty() -> "Escribe tu nombre"
            n.length < 2 -> "El nombre es muy corto"
            !n.all { it.isLetter() || it == ' ' } -> "Usa solo letras"
            else -> null
        }
    }

    /** La confirmación debe ser igual a la contraseña. */
    fun validarConfirmacion(contrasena: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Confirma tu contraseña"
        confirmacion != contrasena -> "Las contraseñas no coinciden"
        else -> null
    }

    /**
     * Nombre para el saludo de Inicio a partir del correo:
     * "hecmar.arnoldo@upve.edu.mx" → "Hecmar".
     */
    fun nombreDesdeCorreo(correo: String): String =
        correo.trim()
            .substringBefore('@')
            .split('.', '_', '-')
            .first()
            .replaceFirstChar { it.uppercase() }
}
