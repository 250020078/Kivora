package com.example.kivora.herramientas

/*
 * HERRAMIENTAS — ValidadorEvento.kt
 * Reglas del formulario "Nuevo evento" (paso validarDatos del diagrama
 * de secuencia). Cada campo regresa null si es válido, o su mensaje de error.
 *
 *  - Título: obligatorio, máximo 40 caracteres.
 *  - Fecha: no puede ser un día que ya pasó.
 *  - Horas: la hora de fin debe ser después de la hora de inicio.
 */

import java.time.LocalDate
import java.time.LocalTime

data class ErroresEvento(
    val titulo: String? = null,
    val fecha: String? = null,
    val horas: String? = null
) {
    val hayErrores: Boolean
        get() = titulo != null || fecha != null || horas != null
}

object ValidadorEvento {

    const val LONGITUD_MAXIMA_TITULO = 40

    fun validar(
        titulo: String,
        fecha: LocalDate,
        inicio: LocalTime,
        fin: LocalTime,
        hoy: LocalDate = LocalDate.now()
    ): ErroresEvento {
        val t = titulo.trim()
        return ErroresEvento(
            titulo = when {
                t.isEmpty() -> "Escribe el título del evento"
                t.length > LONGITUD_MAXIMA_TITULO -> "Máximo $LONGITUD_MAXIMA_TITULO caracteres"
                else -> null
            },
            fecha = if (fecha.isBefore(hoy)) "Esa fecha ya pasó" else null,
            horas = if (!fin.isAfter(inicio)) "La hora de fin debe ser después del inicio" else null
        )
    }
}
