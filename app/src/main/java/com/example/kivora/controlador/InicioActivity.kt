package com.example.kivora.controlador

/*
 * CONTROLADOR — InicioActivity.kt  (layout: activity_inicio.xml)
 *  - Saluda al usuario que inició sesión (nombre guardado en la base de datos).
 *  - Muestra los eventos de hoy leídos de la tabla "evento".
 *  - Tocar el avatar permite cerrar sesión.
 */

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kivora.R
import com.example.kivora.herramientas.rangoHoras
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.RepositorioEventos
import com.example.kivora.modelo.TipoEvento
import com.example.kivora.modelo.database.Sesion
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class InicioActivity : AppCompatActivity() {

    private lateinit var rvHoy: RecyclerView
    private lateinit var tvVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sin sesión no hay datos que mostrar: regresar al login
        if (!Sesion.activa(this)) {
            irALogin()
            return
        }

        setContentView(R.layout.activity_inicio)

        findViewById<TextView>(R.id.tvSaludo).text =
            getString(R.string.saludo, Sesion.nombre(this))

        val formato = DateTimeFormatter.ofPattern("EEE, d 'de' MMM", Locale.forLanguageTag("es-MX"))
        findViewById<TextView>(R.id.tvFecha).text =
            LocalDate.now().format(formato).replace(".", "").replaceFirstChar { it.uppercase() }

        rvHoy = findViewById(R.id.rvHoy)
        rvHoy.layoutManager = LinearLayoutManager(this)
        tvVacio = findViewById(R.id.tvVacio)

        findViewById<View>(R.id.atajoCalendario).setOnClickListener {
            startActivity(Intent(this, CalendarioMensualActivity::class.java))
        }

        findViewById<ImageView>(R.id.ivAvatar).setOnClickListener { confirmarCerrarSesion() }

        findViewById<BottomNavigationView>(R.id.bottomNav).setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_calendario -> {
                    startActivity(Intent(this, CalendarioMensualActivity::class.java))
                    false
                }
                R.id.nav_perfil -> {
                    confirmarCerrarSesion()
                    false
                }
                else -> true
            }
        }
    }

    // Se recarga cada vez que vuelves a esta pantalla (por si agregaste eventos)
    override fun onResume() {
        super.onResume()
        if (!::rvHoy.isInitialized) return
        val eventos = RepositorioEventos.eventosDelDia(this, LocalDate.now())
        rvHoy.adapter = EventosHoyAdapter(eventos)
        tvVacio.visibility = if (eventos.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmarCerrarSesion() {
        MaterialAlertDialogBuilder(this)
            .setTitle(Sesion.nombre(this))
            .setMessage("¿Quieres cerrar sesión?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesión") { _, _ ->
                Sesion.cerrar(this)
                irALogin()
            }
            .show()
    }

    private fun irALogin() {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    /** Lista sencilla de los eventos de hoy, reutilizando item_evento_mes.xml. */
    private class EventosHoyAdapter(private val eventos: List<Evento>) :
        RecyclerView.Adapter<EventosHoyAdapter.Fila>() {

        class Fila(v: View) : RecyclerView.ViewHolder(v) {
            val icono: ImageView = v.findViewById(R.id.ivIconoEvento)
            val titulo: TextView = v.findViewById(R.id.tvTituloEvento)
            val subtitulo: TextView = v.findViewById(R.id.tvSubtituloEvento)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Fila(android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_evento_mes, parent, false))

        override fun getItemCount() = eventos.size

        override fun onBindViewHolder(fila: Fila, posicion: Int) {
            val e = eventos[posicion]
            fila.icono.setImageResource(
                if (e.tipo == TipoEvento.CLASE) R.drawable.ic_perfil else R.drawable.ic_circulo
            )
            fila.titulo.text = e.titulo
            fila.subtitulo.text = if (e.detalle.isBlank()) e.rangoHoras() else "${e.rangoHoras()} · ${e.detalle}"
        }
    }
}
