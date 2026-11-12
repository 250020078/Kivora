package com.example.kivora.modelo

/*
 * MODELO — RepositorioTareas.kt
 * Guarda TODAS las tareas registradas. Por ahora viven en memoria
 * (se reinician al cerrar la app); cuando uses Room o Firebase, solo
 * cambias las funciones de este archivo y las pantallas siguen igual.
 *
 * El calendario (RepositorioEventos) también lee de aquí, así que una
 * tarea nueva aparece automáticamente en el calendario mensual y semanal.
 */

import androidx.annotation.ColorRes
import com.example.kivora.R
import java.time.LocalDate
import java.time.LocalTime

object RepositorioTareas {

    private val tareas = mutableListOf<Tarea>()
    private var siguienteId = 1

    // Colores fijos para las materias conocidas; las nuevas toman uno de la paleta
    private val colorPorMateria = mutableMapOf(
        "Programación" to R.color.kivora_azul,
        "Psicología" to R.color.kivora_rosa,
        "Taller de TI" to R.color.kivora_salvia,
        "Karate" to R.color.kivora_durazno
    )
    private val paleta = listOf(
        R.color.kivora_lavanda, R.color.kivora_arena, R.color.kivora_salvia,
        R.color.kivora_azul, R.color.kivora_rosa, R.color.kivora_durazno
    )

    init {
        // Tareas de ejemplo, relativas a HOY para que siempre se vean actuales
        val hoy = LocalDate.now()
        agregar("Tarea de Programación", "Programación", hoy, LocalTime.of(23, 59))
        agregar("Ensayo sobre la memoria", "Psicología", hoy.plusDays(1), LocalTime.of(12, 0))
        agregar("Diagrama de clases Kivora", "Taller de TI", hoy.plusDays(3), LocalTime.of(23, 59))
        agregar("Práctica de arreglos", "Programación", hoy.plusDays(6), LocalTime.of(18, 0))
        agregar("Lectura capítulo 4", "Psicología", hoy.minusDays(2), LocalTime.of(20, 0), completada = true)
        agregar("Investigación de redes", "Taller de TI", hoy.minusDays(1), LocalTime.of(23, 59))
    }

    /** Todas las tareas: primero las pendientes (la más próxima arriba), luego las completadas. */
    fun todas(): List<Tarea> =
        tareas.sortedWith(
            compareBy<Tarea> { it.completada }
                .thenBy { it.fechaEntrega }
                .thenBy { it.horaEntrega }
        )

    fun pendientes(): List<Tarea> = todas().filter { !it.completada }

    fun completadas(): List<Tarea> = todas().filter { it.completada }

    /** Tareas que se entregan en una fecha (las usa el calendario). */
    fun delDia(fecha: LocalDate): List<Tarea> = todas().filter { it.fechaEntrega == fecha }

    fun agregar(
        titulo: String,
        materia: String,
        fecha: LocalDate,
        hora: LocalTime,
        completada: Boolean = false
    ): Tarea {
        val tarea = Tarea(siguienteId++, titulo, materia, fecha, hora, completada, colorDe(materia))
        tareas.add(tarea)
        return tarea
    }

    fun cambiarEstado(id: Int, completada: Boolean) {
        tareas.find { it.id == id }?.completada = completada
    }

    fun eliminar(id: Int) {
        tareas.removeAll { it.id == id }
    }

    @ColorRes
    private fun colorDe(materia: String): Int =
        colorPorMateria.getOrPut(materia) { paleta[colorPorMateria.size % paleta.size] }
}
