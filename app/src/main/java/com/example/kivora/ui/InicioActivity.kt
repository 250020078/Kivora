package com.example.kivora.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.kivora.R
import com.example.kivora.databinding.ActivityInicioBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InicioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInicioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInicioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nombre = intent.getStringExtra("nombre_usuario") ?: "usuario"
        binding.tvSaludo.text = getString(R.string.saludo, nombre)

        val formato = SimpleDateFormat("EEE, d 'de' MMM", Locale("es", "MX"))
        binding.tvFecha.text = formato.format(Date()).replaceFirstChar { it.uppercase() }

        mostrarPendientes(emptyList<Any>())
        binding.bottomNav.selectedItemId = R.id.nav_inicio
    }

    private fun mostrarPendientes(lista: List<Any>) {
        val vacio = lista.isEmpty()
        binding.tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        binding.rvHoy.visibility = if (vacio) View.GONE else View.VISIBLE
    }
}