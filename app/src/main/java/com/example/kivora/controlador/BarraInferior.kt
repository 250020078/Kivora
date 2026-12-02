package com.example.kivora.controlador


/*
 * CONTROLADOR — BarraInferior.kt
 * Maneja los toques de la barra de navegación inferior
 * (layout_barra_inferior.xml). Lo usan ambas pantallas del calendario.
 */

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.Toast
import com.example.kivora.R

// Función de extensión: cualquier Activity que incluya layout_barra_inferior
// puede llamar configurarBarraInferior() y listo.
// Por ahora las otras secciones muestran un aviso; cuando crees sus
// pantallas, cambia el Toast por un startActivity(...).
fun Activity.configurarBarraInferior() {
    findViewById<View>(R.id.navInicio).setOnClickListener {
        // Regresa a la pantalla de Inicio que ya está abierta (sin duplicarla)
        startActivity(
            Intent(this, InicioActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
    }
    findViewById<View>(R.id.navCalendario).setOnClickListener {
        // Ya estamos en Calendario: no hace nada
    }
    findViewById<View>(R.id.navNotificaciones).setOnClickListener {
        Toast.makeText(this, "Notificaciones: próximamente", Toast.LENGTH_SHORT).show()
    }
    findViewById<View>(R.id.navPerfil).setOnClickListener {
        Toast.makeText(this, "Perfil: próximamente", Toast.LENGTH_SHORT).show()
    }
}
