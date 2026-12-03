package com.example.kivora.modelo

/*
 * MODELO — RepositorioEventos.kt
 * Fuente de los eventos del calendario. Junta tres tablas de SQLite:
 *   - "horario": clases y actividades que se repiten cada semana.
 *   - "tareas":  tareas PENDIENTES que se entregan ese día (RepositorioTareas).
 *   - "eventos": los que el usuario registra con el botón "+" (CU-06).
 */

import android.content.ContentValues
import android.database.Cursor
import com.example.kivora.modelo.Tablas.Eventos as E
import com.example.kivora.modelo.Tablas.Horario as H
import com.example.kivora.modelo.database.DatabaseHelper
import com.example.kivora.modelo.database.aEnteroBD
import com.example.kivora.modelo.database.aFecha
import com.example.kivora.modelo.database.aHora
import com.example.kivora.modelo.database.aLista
import com.example.kivora.modelo.database.aTextoBD
import com.example.kivora.modelo.database.booleano
import com.example.kivora.modelo.database.largo
import com.example.kivora.modelo.database.texto
import com.example.kivora.modelo.database.textoONulo
import java.time.LocalDate

object RepositorioEventos {

    private val bd get() = DatabaseHelper.bd

    /**
     * Guarda un evento nuevo; aparece en el calendario mensual, semanal e Inicio.
     * @return el mismo evento ya con su id de la base de datos.
     */
    fun agregar(evento: Evento): Evento {
        val id = bd.insert(E.TABLA, null, ContentValues().apply {
            put(E.TITULO, evento.titulo)
            put(E.DETALLE, evento.detalle)
            put(E.FECHA, evento.fecha.aTextoBD())
            put(E.HORA_INICIO, evento.inicio.aTextoBD())
            put(E.HORA_FIN, evento.fin?.aTextoBD())
            put(E.TIPO, evento.tipo.name)
            put(E.COLOR, Colores.aNombre(evento.colorRes))
            put(E.RECORDATORIO, evento.recordatorio.aEnteroBD())
        })
        return evento.copy(id = id)
    }

    fun eliminar(id: Long) {
        // Su recordatorio se borra solo (ON DELETE CASCADE)
        bd.delete(E.TABLA, "${E.ID} = ?", arrayOf(id.toString()))
    }

    /** Eventos de una fecha (horario + tareas pendientes + registrados), ordenados por hora. */
    fun eventosDelDia(fecha: LocalDate): List<Evento> {
        val delHorario = bd.query(
            H.TABLA, null, "${H.DIA_SEMANA} = ?", arrayOf(fecha.dayOfWeek.value.toString()),
            null, null, null
        ).aLista { c ->
            Evento(
                titulo = c.texto(H.TITULO),
                detalle = c.texto(H.DETALLE),
                fecha = fecha,
                inicio = c.texto(H.HORA_INICIO).aHora(),
                fin = c.textoONulo(H.HORA_FIN)?.aHora(),
                tipo = TipoEvento.valueOf(c.texto(H.TIPO)),
                colorRes = Colores.aRecurso(c.texto(H.COLOR))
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

        val registrados = bd.query(
            E.TABLA, null, "${E.FECHA} = ?", arrayOf(fecha.aTextoBD()), null, null, null
        ).aLista { leerEvento(it) }

        return (delHorario + tareas + registrados).sortedBy { it.inicio }
    }

    /** Para pintar el puntito bajo los días con eventos. */
    fun tieneEventos(fecha: LocalDate): Boolean = eventosDelDia(fecha).isNotEmpty()

    /**
     * Convierte una fila de la tabla "eventos" en un Evento.
     * También la usa ServicioRecordatorio (por eso no es private).
     */
    internal fun leerEvento(c: Cursor) = Evento(
        titulo = c.texto(E.TITULO),
        detalle = c.texto(E.DETALLE),
        fecha = c.texto(E.FECHA).aFecha(),
        inicio = c.texto(E.HORA_INICIO).aHora(),
        fin = c.textoONulo(E.HORA_FIN)?.aHora(),
        tipo = TipoEvento.valueOf(c.texto(E.TIPO)),
        colorRes = Colores.aRecurso(c.texto(E.COLOR)),
        recordatorio = c.booleano(E.RECORDATORIO),
        id = c.largo(E.ID)
    )
}
