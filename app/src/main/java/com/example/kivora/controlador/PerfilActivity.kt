package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA DE PERFIL  (layout: activity_perfil.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Mostrar el nombre, el correo y la inicial del usuario (SesionUsuario).
 *   - Mostrar un resumen: tareas pendientes, metas en progreso y notas.
 *     Cada número abre su pantalla.
 *   - Cerrar sesión: regresa al Login y borra el historial de pantallas.
 * ============================================================================
 */

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.example.kivora.modelo.RepositorioMetas
import com.example.kivora.modelo.RepositorioNotas
import com.example.kivora.modelo.RepositorioTareas
import com.example.kivora.modelo.SesionUsuario
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PerfilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // "Inicio" regresa al menú (Inicio sigue abierta debajo)
        findViewById<TextView>(R.id.tvVolverInicio).setOnClickListener { finish() }

        // Cada número del resumen abre su pantalla
        findViewById<android.view.View>(R.id.resumenTareas).setOnClickListener {
            startActivity(Intent(this, TareasActivity::class.java))
        }
        findViewById<android.view.View>(R.id.resumenMetas).setOnClickListener {
            startActivity(Intent(this, MetasActivity::class.java))
        }
        findViewById<android.view.View>(R.id.resumenNotas).setOnClickListener {
            startActivity(Intent(this, NotasActivity::class.java))
        }

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener { confirmarCerrarSesion() }

        // "Perfil" queda marcado en la barra; "Calendario" abre el mensual
        configurarBarraInferior(
            activa = R.id.navPerfil,
            alTocarCalendario = {
                startActivity(Intent(this, CalendarioMensualActivity::class.java))
            }
        )
    }

    // Se repinta al volver, por si se agregaron tareas, metas o notas
    override fun onResume() {
        super.onResume()
        pintarDatos()
    }

    private fun pintarDatos() {
        val nombre = SesionUsuario.nombre.ifEmpty { "Usuario" }
        val correo = SesionUsuario.correo.ifEmpty { "Sin correo" }

        findViewById<TextView>(R.id.tvInicial).text = SesionUsuario.inicial
        findViewById<TextView>(R.id.tvNombrePerfil).text = nombre
        findViewById<TextView>(R.id.tvCorreoPerfil).text = correo
        findViewById<TextView>(R.id.tvDatoNombre).text = nombre
        findViewById<TextView>(R.id.tvDatoCorreo).text = correo

        findViewById<TextView>(R.id.tvNumTareas).text = RepositorioTareas.pendientes().size.toString()
        findViewById<TextView>(R.id.tvNumMetas).text = RepositorioMetas.enProgreso().size.toString()
        findViewById<TextView>(R.id.tvNumNotas).text = RepositorioNotas.total().toString()
    }

    private fun confirmarCerrarSesion() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Quieres salir de tu cuenta?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesión") { _, _ ->
                SesionUsuario.cerrar()
                // NEW_TASK + CLEAR_TASK: borra todas las pantallas abiertas,
                // así "atrás" no regresa a la app sin sesión.
                val intent = Intent(this, LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()
            }
            .show()
    }
}
