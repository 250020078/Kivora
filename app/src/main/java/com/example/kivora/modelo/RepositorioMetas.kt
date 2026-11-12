package com.example.kivora.modelo

/*
 * MODELO — RepositorioMetas.kt
 * Guarda TODAS las metas registradas. Viven en memoria
 * (se reinician al cerrar la app), igual que las tareas.
 */

import com.example.kivora.R
import java.time.LocalDate

object RepositorioMetas {

    private val metas = mutableListOf<Meta>()
    private var siguienteId = 1

    // Cada meta nueva toma el siguiente color de la paleta
    private val paleta = listOf(
        R.color.kivora_salvia, R.color.kivora_azul, R.color.kivora_lavanda,
        R.color.kivora_durazno, R.color.kivora_rosa, R.color.kivora_arena
    )

    init {
        // Metas de ejemplo para que la pantalla no aparezca vacía
        val hoy = LocalDate.now()
        agregar("Aprobar Programación móvil", "Entregar todos los avances de Kivora", hoy.plusWeeks(4), progreso = 40)
        agregar("Leer 2 libros este mes", "", hoy.plusDays(20), progreso = 50)
        agregar("Entrenar karate 3 veces por semana", "Lunes, miércoles y viernes", null, progreso = 100)
    }

    /** Todas las metas: primero las que faltan (la de fecha más próxima arriba), luego las logradas. */
    fun todas(): List<Meta> =
        metas.sortedWith(
            compareBy<Meta> { it.completada }
                .thenBy { it.fechaLimite ?: LocalDate.MAX }
        )

    fun enProgreso(): List<Meta> = todas().filter { !it.completada }

    fun logradas(): List<Meta> = todas().filter { it.completada }

    fun agregar(
        titulo: String,
        descripcion: String,
        fechaLimite: LocalDate?,
        progreso: Int = 0
    ): Meta {
        val meta = Meta(
            id = siguienteId++,
            titulo = titulo,
            descripcion = descripcion,
            fechaLimite = fechaLimite,
            progreso = progreso.coerceIn(0, 100),
            colorRes = paleta[metas.size % paleta.size]
        )
        metas.add(meta)
        return meta
    }

    /** Suma (o resta) puntos de avance sin salirse del rango 0–100. */
    fun avanzar(id: Int, puntos: Int) {
        metas.find { it.id == id }?.let { it.progreso = (it.progreso + puntos).coerceIn(0, 100) }
    }

    fun eliminar(id: Int) {
        metas.removeAll { it.id == id }
    }
}
