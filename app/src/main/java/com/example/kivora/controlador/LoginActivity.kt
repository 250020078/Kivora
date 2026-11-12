package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA 1 — INICIAR SESIÓN  (layout: activity_login.xml)
 * ----------------------------------------------------------------------------
 *  Es la PRIMERA pantalla que aparece al ejecutar la app (LAUNCHER).
 *  Responsabilidades:
 *   - Pedir nombre y contraseña.
 *   - Validar que no estén vacíos.
 *   - Abrir la pantalla de Inicio (menú) mandando el nombre del usuario.
 * ============================================================================
 */

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var tilNombre: TextInputLayout
    private lateinit var etNombre: TextInputEditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Padding para que nada quede debajo de la barra de estado / gestos
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        tilNombre = findViewById(R.id.tilNombre)
        etNombre = findViewById(R.id.etNombre)
        tilPassword = findViewById(R.id.tilPassword)
        etPassword = findViewById(R.id.etPassword)

        findViewById<Button>(R.id.btnIniciarSesion).setOnClickListener { iniciarSesion() }

        findViewById<TextView>(R.id.tvRegistrate).setOnClickListener {
            Toast.makeText(this, "Registro: próximamente", Toast.LENGTH_SHORT).show()
        }
    }

    private fun iniciarSesion() {
        val nombre = etNombre.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()

        // Limpia errores anteriores
        tilNombre.error = null
        tilPassword.error = null

        var valido = true
        if (nombre.isEmpty()) {
            tilNombre.error = "Escribe tu nombre"
            valido = false
        }
        if (password.isEmpty()) {
            tilPassword.error = "Escribe tu contraseña"
            valido = false
        }
        if (!valido) return

        // Va a la pantalla de Inicio (menú) con el nombre para el saludo
        val intent = Intent(this, InicioActivity::class.java)
        intent.putExtra(InicioActivity.EXTRA_NOMBRE_USUARIO, nombre)
        startActivity(intent)
        // Cerramos el login para que el botón "atrás" no regrese aquí
        finish()
    }
}
