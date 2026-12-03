package com.example.kivora

/*
 * KivoraApp.kt
 * Clase Application: Android la crea ANTES que cualquier pantalla.
 * Aquí se abre la conexión con la base de datos SQLite una sola vez,
 * así todas las Activities y repositorios la encuentran lista.
 * (Está registrada en AndroidManifest.xml con android:name=".KivoraApp")
 */

import android.app.Application
import com.example.kivora.modelo.database.DatabaseHelper

class KivoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DatabaseHelper.iniciar(this)
    }
}
