package com.example.kivora.modelo

/*
 * MODELO — Evento.kt
 * Representa un evento del calendario (clase, tarea o actividad).
 * Solo guarda datos: no sabe nada de pantallas ni de layouts.
 */

import androidx.annotation.ColorRes
import java.time.LocalDate
import java.time.LocalTime

// El tipo decide el ícono en la pantalla mensual
enum class TipoEvento { CLASE, TAREA, ACTIVIDAD }

// "fin" es opcional: una tarea solo tiene hora de entrega.
// "colorRes" guarda el ID del color (R.color.kivora_rosa), no el color en sí;
// así los colores se siguen controlando desde colors.xml.
data class Evento(
    val titulo: String,
    val detalle: String,
    val fecha: LocalDate,
    val inicio: LocalTime,
    val fin: LocalTime?,
    val tipo: TipoEvento,
    @ColorRes val colorRes: Int,
    val recordatorio: Boolean = false, // true = avisar 15 min antes (ServicioRecordatorio)
    val id: Long = 0 // id en la tabla "eventos"; 0 = aún no se guarda (o viene del horario/tareas)
)
