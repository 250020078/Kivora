package com.example.kivora.herramientas


/*
 * HERRAMIENTAS — FormatoFechas.kt
 * Funciones de apoyo para escribir fechas y horas en español.
 * Las usan los controladores para llenar los textos de las vistas.
 */

import com.example.kivora.modelo.Evento
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Clave para mandar la fecha seleccionada entre las dos pantallas (Intent)
const val EXTRA_FECHA = "extra_fecha"

private val localeEs: Locale = Locale.forLanguageTag("es-MX")
private val formatoHora: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** "Octubre 2026" */
fun YearMonth.tituloEs(): String =
    month.getDisplayName(TextStyle.FULL, localeEs).replaceFirstChar { it.uppercase() } + " " + year

/** "oct" (se quita el punto que algunos teléfonos agregan: "oct.") */
fun LocalDate.mesCortoEs(): String =
    month.getDisplayName(TextStyle.SHORT, localeEs).replace(".", "")

/** "15 de octubre" */
fun LocalDate.diaYMesEs(): String =
    "$dayOfMonth de " + month.getDisplayName(TextStyle.FULL, localeEs)

/** "08:00 - 10:00", o "Entrega 23:59" si es tarea */
fun Evento.rangoHoras(): String =
    if (fin != null) "${inicio.format(formatoHora)} - ${fin.format(formatoHora)}"
    else "Entrega ${inicio.format(formatoHora)}"

/** Letras de la semana empezando en lunes */
val LETRAS_SEMANA = listOf("L", "M", "M", "J", "V", "S", "D")