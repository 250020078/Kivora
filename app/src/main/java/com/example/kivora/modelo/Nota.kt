package com.example.kivora.modelo

/*
 * MODELO — Nota.kt
 * Representa una nota o apunte de clase.
 * Solo guarda datos: no sabe nada de pantallas ni de layouts.
 */

import java.time.LocalDateTime

// titulo, contenido y fechaModificacion son var porque la nota se puede editar.
data class Nota(
    val id: Int,
    var titulo: String,
    var contenido: String,
    val fechaCreacion: LocalDateTime,
    var fechaModificacion: LocalDateTime
) {
    /** true si el texto aparece en el título o en el contenido (sin importar mayúsculas). */
    fun contiene(texto: String): Boolean =
        titulo.contains(texto, ignoreCase = true) || contenido.contains(texto, ignoreCase = true)
}
