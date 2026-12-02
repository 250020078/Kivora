package com.example.kivora.modelo

/*
 * MODELO — Tarea.kt
 * Representa una tarea escolar con su fecha y hora de entrega.
 * Solo guarda datos: no sabe nada de pantallas ni de layouts.
 */

import androidx.annotation.ColorRes
import java.time.LocalDate
import java.time.LocalTime

// "completada" es var porque el usuario la puede marcar / desmarcar.
data class Tarea(
    val id: Int,
    val titulo: String,
    val materia: String,
    val fechaEntrega: LocalDate,
    val horaEntrega: LocalTime,
    var completada: Boolean,
    @ColorRes val colorRes: Int
)
