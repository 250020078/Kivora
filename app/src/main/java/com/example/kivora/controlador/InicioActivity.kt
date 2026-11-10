package com.example.kivora.controlador

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.kivora.R

class InicioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)

        findViewById<View>(R.id.atajoCalendario).setOnClickListener {
            startActivity(Intent(this, CalendarioMensualActivity::class.java))
        }
    }
}