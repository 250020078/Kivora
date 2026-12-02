package com.example.kivora.modelo


/*
 * MODELO — RepositorioEventos.kt
 * Fuente de los eventos. Por ahora simula el horario del estudiante;
 * cuando uses Room o Firebase, solo cambias eventosDelDia() y los
 * controladores siguen funcionando igual.
 */

import androidx.annotation.ColorRes
import com.example.kivora.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

// Simula el horario semanal. Se organiza POR DÍA DE LA SEMANA para que
// cualquier mes o semana que abras tenga información.
// Cuando uses una base de datos (Room o Firebase), solo cambias eventosDelDia().
object RepositorioEventos {

    private class Plantilla(
        val titulo: String,
        val detalle: String,
        val inicio: String,
        val fin: String?,
        val tipo: TipoEvento,
        @ColorRes val colorRes: Int
    )

    private val horario: Map<DayOfWeek, List<Plantilla>> = mapOf(
        DayOfWeek.MONDAY to listOf(
            Plantilla("Psicología", "Aula 204", "08:00", "10:00", TipoEvento.CLASE, R.color.kivora_rosa),
            Plantilla("Taller de TI", "Laboratorio 3", "11:00", "13:00", TipoEvento.CLASE, R.color.kivora_azul),
            Plantilla("Karate", "Dojo", "16:00", "17:00", TipoEvento.ACTIVIDAD, R.color.kivora_durazno)
        ),
        DayOfWeek.TUESDAY to listOf(
            Plantilla("Psicología", "Aula 204", "08:00", "10:00", TipoEvento.CLASE, R.color.kivora_rosa),
            Plantilla("Descanso / Comer", "", "14:40", "16:00", TipoEvento.ACTIVIDAD, R.color.kivora_arena),
            Plantilla("Apoyo a niños (Karate)", "Dojo", "17:00", "18:00", TipoEvento.ACTIVIDAD, R.color.kivora_lavanda)
        ),
        DayOfWeek.WEDNESDAY to listOf(
            Plantilla("Programación", "Aula 105", "09:00", "11:00", TipoEvento.CLASE, R.color.kivora_azul),
            Plantilla("Karate", "Dojo", "16:00", "17:00", TipoEvento.ACTIVIDAD, R.color.kivora_durazno),
            Plantilla("Entrenamiento personal", "Gimnasio", "18:00", "20:00", TipoEvento.ACTIVIDAD, R.color.kivora_arena)
        ),
        DayOfWeek.THURSDAY to listOf(
            Plantilla("Taller de TI", "Laboratorio 3", "11:00", "13:00", TipoEvento.CLASE, R.color.kivora_azul)
        ),
        DayOfWeek.FRIDAY to listOf(
            Plantilla("Psicología", "Aula 204", "08:00", "10:00", TipoEvento.CLASE, R.color.kivora_rosa),
            Plantilla("Entrenamiento de Karate", "Dojo", "18:00", "20:00", TipoEvento.ACTIVIDAD, R.color.kivora_durazno)
        ),
        DayOfWeek.SATURDAY to listOf(
            Plantilla("Clase de Psicología", "Aula 204", "08:00", "10:00", TipoEvento.CLASE, R.color.kivora_rosa),
            Plantilla("Entrenamiento de Karate", "Dojo", "18:00", "20:00", TipoEvento.ACTIVIDAD, R.color.kivora_durazno)
        )
        // Domingo sin eventos: así también se prueba el "estado vacío"
    )

    // Eventos que el usuario registra con el botón "+" del calendario (CU-06)
    private val eventosRegistrados = mutableListOf<Evento>()

    /** Guarda un evento nuevo; aparece en el calendario mensual, semanal e Inicio. */
    fun agregar(evento: Evento) {
        eventosRegistrados.add(evento)
    }

    /**
     * Eventos de una fecha, ordenados por hora de inicio.
     * Junta las clases/actividades del horario con las tareas PENDIENTES
     * que se entregan ese día (vienen de RepositorioTareas)
     * y los eventos que registró el usuario.
     */
    fun eventosDelDia(fecha: LocalDate): List<Evento> {
        val delHorario = horario[fecha.dayOfWeek].orEmpty().map {
            Evento(
                titulo = it.titulo,
                detalle = it.detalle,
                fecha = fecha,
                inicio = LocalTime.parse(it.inicio),
                fin = it.fin?.let { f -> LocalTime.parse(f) },
                tipo = it.tipo,
                colorRes = it.colorRes
            )
        }
        val tareas = RepositorioTareas.delDia(fecha)
            .filter { !it.completada }
            .map {
                Evento(
                    titulo = it.titulo,
                    detalle = it.materia,
                    fecha = fecha,
                    inicio = it.horaEntrega,
                    fin = null, // las tareas solo tienen hora de entrega
                    tipo = TipoEvento.TAREA,
                    colorRes = it.colorRes
                )
            }
        val registrados = eventosRegistrados.filter { it.fecha == fecha }
        return (delHorario + tareas + registrados).sortedBy { it.inicio }
    }

    /** Para pintar el puntito bajo los días con eventos. */
    fun tieneEventos(fecha: LocalDate): Boolean = eventosDelDia(fecha).isNotEmpty()
}
