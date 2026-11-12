package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA 2 — INICIO / MENÚ  (layout: activity_inicio.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Mostrar el saludo con el nombre que se escribió en el login.
 *   - Mostrar la fecha de hoy.
 *   - Menú de accesos rápidos: "Calendario" abre el calendario MENSUAL.
 *   - Barra inferior: "Calendario" también abre el calendario mensual.
 * ============================================================================
 */

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.example.kivora.databinding.ActivityInicioBinding
import com.example.kivora.modelo.Evento
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InicioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInicioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityInicioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Padding para no quedar debajo de la barra de estado ni de gestos
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        val nombre = intent.getStringExtra(EXTRA_NOMBRE_USUARIO) ?: "usuario"
        binding.tvSaludo.text = getString(R.string.saludo, nombre)

        val formato = SimpleDateFormat("EEE, d 'de' MMM", Locale.forLanguageTag("es-MX"))
        binding.tvFecha.text = formato.format(Date()).replaceFirstChar { it.uppercase() }

        mostrarPendientes(emptyList())

        // ---------- Menú de accesos rápidos ----------
        binding.atajoCalendario.setOnClickListener { abrirCalendario() }
        binding.atajoTareas.setOnClickListener {
            startActivity(Intent(this, TareasActivity::class.java))
        }
        binding.atajoNotas.setOnClickListener {
            startActivity(Intent(this, NotasActivity::class.java))
        }
        binding.atajoHorario.setOnClickListener { proximamente("Horario") }
        binding.atajoMetas.setOnClickListener {
            startActivity(Intent(this, MetasActivity::class.java))
        }
        binding.atajoMas.setOnClickListener { proximamente("Más opciones") }

        // ---------- Barra inferior ----------
        // Primero se marca "Inicio" y DESPUÉS se pone el listener,
        // para que no se dispare al abrir la pantalla.
        binding.bottomNav.selectedItemId = R.id.nav_inicio
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> true
                R.id.nav_calendario -> {
                    abrirCalendario()
                    false // no se queda marcado: seguimos en Inicio
                }
                R.id.nav_notificaciones -> { proximamente("Notificaciones"); false }
                R.id.nav_perfil -> {
                    startActivity(Intent(this, PerfilActivity::class.java))
                    false // no se queda marcado: seguimos en Inicio
                }
                else -> false
            }
        }
    }

    /** Abre la pantalla del calendario MENSUAL (desde ahí se va al semanal). */
    private fun abrirCalendario() {
        startActivity(Intent(this, CalendarioMensualActivity::class.java))
    }

    private fun proximamente(seccion: String) {
        Toast.makeText(this, "$seccion: próximamente", Toast.LENGTH_SHORT).show()
    }

    private fun mostrarPendientes(lista: List<Evento>) {
        val vacio = lista.isEmpty()
        binding.tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        binding.rvHoy.visibility = if (vacio) View.GONE else View.VISIBLE
    }

    companion object {
        // Clave del Intent para recibir el nombre del usuario
        const val EXTRA_NOMBRE_USUARIO = "nombre_usuario"
    }
}
