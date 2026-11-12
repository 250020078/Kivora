package com.example.kivora.controlador

/*
 * CONTROLADOR — EventosHoyAdapter.kt
 * Llena la lista "Hoy" de la pantalla de Inicio (RecyclerView rvHoy)
 * con las clases, tareas y eventos del día. Reusa la tarjeta
 * item_evento_mes.xml del calendario para que se vean iguales.
 */

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kivora.R
import com.example.kivora.herramientas.rangoHoras
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.TipoEvento

class EventosHoyAdapter(
    private val alTocar: (Evento) -> Unit
) : RecyclerView.Adapter<EventosHoyAdapter.Tarjeta>() {

    private var eventos: List<Evento> = emptyList()

    fun actualizar(nuevos: List<Evento>) {
        eventos = nuevos
        notifyDataSetChanged()
    }

    class Tarjeta(vista: View) : RecyclerView.ViewHolder(vista) {
        val icono: ImageView = vista.findViewById(R.id.ivIconoEvento)
        val titulo: TextView = vista.findViewById(R.id.tvTituloEvento)
        val subtitulo: TextView = vista.findViewById(R.id.tvSubtituloEvento)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tarjeta =
        Tarjeta(LayoutInflater.from(parent.context).inflate(R.layout.item_evento_mes, parent, false))

    override fun onBindViewHolder(holder: Tarjeta, position: Int) {
        val evento = eventos[position]
        // Clases = ícono de persona; tareas/actividades = círculo (igual que en el calendario)
        holder.icono.setImageResource(
            if (evento.tipo == TipoEvento.CLASE) R.drawable.ic_perfil else R.drawable.ic_circulo
        )
        holder.titulo.text = evento.titulo
        // "Aula 204 · 08:00 - 10:00"; si no hay lugar, solo el horario
        holder.subtitulo.text =
            if (evento.detalle.isEmpty()) evento.rangoHoras()
            else "${evento.detalle} · ${evento.rangoHoras()}"
        holder.itemView.setOnClickListener { alTocar(evento) }
    }

    override fun getItemCount(): Int = eventos.size
}
