package com.example.kivora.modelo


/*
 * MODELO — RepositorioEventos.kt
 * Fuente de los eventos del calendario. Ahora lee y guarda en la base de
 * datos SQLite (tabla "evento") a través de EventoDAO, siempre para el
 * usuario que inició sesión. Los controladores solo hablan con este objeto,
 * nunca directo con la base de datos.
 */

import android.content.Context
import com.example.kivora.R
import com.example.kivora.modelo.database.EventoDAO
import com.example.kivora.modelo.database.Sesion
import java.time.LocalDate
import java.time.YearMonth

object RepositorioEventos {

    /** Color por defecto según el tipo de evento. */
    fun colorPorTipo(tipo: TipoEvento): Int = when (tipo) {
        TipoEvento.CLASE -> R.color.kivora_azul
        TipoEvento.TAREA -> R.color.kivora_rosa
        TipoEvento.ACTIVIDAD -> R.color.kivora_durazno
    }

    /** Eventos de una fecha, ordenados por hora de inicio. */
    fun eventosDelDia(context: Context, fecha: LocalDate): List<Evento> {
        val usuarioId = Sesion.usuarioId(context)
        if (usuarioId == Sesion.SIN_SESION) return emptyList()
        return EventoDAO(context).eventosDelDia(usuarioId, fecha)
    }

    /** Días del mes con eventos (para pintar los puntitos). */
    fun fechasConEventos(context: Context, mes: YearMonth): Set<LocalDate> {
        val usuarioId = Sesion.usuarioId(context)
        if (usuarioId == Sesion.SIN_SESION) return emptySet()
        return EventoDAO(context).fechasConEventos(usuarioId, mes)
    }

    /** Para pintar el puntito bajo un día concreto. */
    fun tieneEventos(context: Context, fecha: LocalDate): Boolean =
        eventosDelDia(context, fecha).isNotEmpty()

    // ------------------------------------------------------------------
    //  Registro de un evento (diagrama de secuencia "Registro de evento")
    // ------------------------------------------------------------------

    sealed class Resultado {
        data class Guardado(val id: Long) : Resultado()
        data class Error(val mensaje: String) : Resultado()
    }

    /** Valida los datos y, si son correctos, guarda el evento en la base de datos. */
    fun registrarEvento(context: Context, evento: Evento): Resultado {
        val usuarioId = Sesion.usuarioId(context)
        if (usuarioId == Sesion.SIN_SESION) return Resultado.Error("Inicia sesión para guardar eventos")

        validar(evento)?.let { return Resultado.Error(it) }

        val dao = EventoDAO(context)
        if (evento.fin != null && dao.hayConflicto(usuarioId, evento.fecha, evento.inicio, evento.fin)) {
            return Resultado.Error("Ya tienes otro evento en ese horario")
        }

        val id = dao.insertar(usuarioId, evento)
        return if (id == -1L) Resultado.Error("No se pudo guardar el evento")
        else Resultado.Guardado(id)
    }

    fun eliminarEvento(context: Context, id: Long): Boolean = EventoDAO(context).eliminar(id)

    private fun validar(e: Evento): String? = when {
        e.titulo.isBlank() -> "Escribe un título"
        e.fin != null && !e.fin.isAfter(e.inicio) -> "La hora de fin debe ser después de la de inicio"
        else -> null
    }
}
