package com.example.kivora.modelo.entity

// Representa un registro de la tabla de horarios
data class Horario(
    val id: Int = 0,                // ID autoincremental del horario
    val materiaId: Int,             // ID de la materia a la que pertenece
    val diaSemana: Int,             // Día de la semana (1 = lunes ... 7 = domingo)
    val horaInicio: String,         // Hora de inicio, ej. "08:00"
    val horaFin: String,            // Hora de fin, ej. "09:30"
    val aula: String? = null        // Aula o salón (opcional)
)