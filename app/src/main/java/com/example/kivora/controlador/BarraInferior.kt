package com.example.kivora.controlador


/*
 * CONTROLADOR — BarraInferior.kt
 * Maneja los toques de la barra de navegación inferior
 * (layout_barra_inferior.xml). La usan Calendario mensual, semanal y Tareas.
 */

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.IdRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.kivora.R

/**
 * Función de extensión: cualquier Activity que incluya layout_barra_inferior
 * puede llamar configurarBarraInferior().
 *
 * @param activa opción que se marca como activa (R.id.navCalendario, etc.)
 *        o null si la pantalla no pertenece a ninguna (ej. Tareas).
 * @param alTocarCalendario qué hacer al tocar "Calendario". En el mensual no
 *        hace nada (ya estamos ahí); en el semanal regresa al mensual.
 */
fun Activity.configurarBarraInferior(
    @IdRes activa: Int? = R.id.navCalendario,
    alTocarCalendario: () -> Unit = {}
) {
    marcarActiva(activa)

    findViewById<View>(R.id.navInicio).setOnClickListener {
        // Regresa a la pantalla de Inicio que ya está abierta (no crea otra),
        // conservando el saludo con el nombre del usuario.
        val intent = Intent(this, InicioActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }
    findViewById<View>(R.id.navCalendario).setOnClickListener {
        alTocarCalendario()
    }
    findViewById<View>(R.id.navNotificaciones).setOnClickListener {
        Toast.makeText(this, "Notificaciones: próximamente", Toast.LENGTH_SHORT).show()
    }
    findViewById<View>(R.id.navPerfil).setOnClickListener {
        // Si ya estamos en Perfil no se abre otra vez
        if (this !is PerfilActivity) startActivity(Intent(this, PerfilActivity::class.java))
    }
}

/** Pinta oscura y en negrita la opción activa; las demás en gris. */
private fun Activity.marcarActiva(@IdRes activa: Int?) {
    val oscuro = ContextCompat.getColor(this, R.color.kivora_texto)
    val gris = ContextCompat.getColor(this, R.color.kivora_texto_suave)
    val opciones = listOf(R.id.navInicio, R.id.navCalendario, R.id.navNotificaciones, R.id.navPerfil)

    for (id in opciones) {
        val esActiva = id == activa
        val color = if (esActiva) oscuro else gris
        // Cada opción es un LinearLayout con: [0] ícono, [1] texto
        val opcion = findViewById<ViewGroup>(id)
        ImageViewCompat.setImageTintList(opcion.getChildAt(0) as ImageView, ColorStateList.valueOf(color))
        (opcion.getChildAt(1) as TextView).apply {
            setTextColor(color)
            setTypeface(null, if (esActiva) Typeface.BOLD else Typeface.NORMAL)
        }
    }
}
