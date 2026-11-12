package com.example.kivora.modelo

/*
 * MODELO — Meta.kt
 * Representa una meta personal o académica con su avance (0 a 100 %).
 * Solo guarda datos: no sabe nada de pantallas ni de layouts.
 */

import androidx.annotation.ColorRes
import java.time.LocalDate

// "progreso" es var porque el usuario lo va aumentando.
data class Meta(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val fechaLimite: LocalDate?, // null = sin fecha límite
    var progreso: Int,
    @ColorRes val colorRes: Int
) {
    /** Una meta está completada cuando llega al 100 %. */
    val completada: Boolean
        get() = progreso >= 100
}
