package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA 1 — INICIAR SESIÓN  (layout: activity_login.xml)
 * ----------------------------------------------------------------------------
 *  Es la PRIMERA pantalla que aparece al ejecutar la app (LAUNCHER).
 *  Responsabilidades:
 *   - Pedir correo y contraseña.
 *   - Validar el correo (obligatorio, con @ y un punto) y la contraseña
 *     (mínimo 8 caracteres, con letras y números) usando ValidadorCredenciales.
 *   - Si el correo ya está registrado, revisar que la contraseña coincida.
 *   - Abrir la pantalla de Inicio (menú) mandando el nombre para el saludo.
 *   - "Regístrate" abre la pantalla de Registro.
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
import androidx.core.widget.doAfterTextChanged
import com.example.kivora.R
import com.example.kivora.herramientas.ValidadorCredenciales
import com.example.kivora.modelo.RepositorioUsuarios
import com.example.kivora.modelo.SesionUsuario
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var tilCorreo: TextInputLayout
    private lateinit var etCorreo: TextInputEditText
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

        tilCorreo = findViewById(R.id.tilCorreo)
        etCorreo = findViewById(R.id.etCorreo)
        tilPassword = findViewById(R.id.tilPassword)
        etPassword = findViewById(R.id.etPassword)

        // El error se quita en cuanto el usuario empieza a corregir el campo
        etCorreo.doAfterTextChanged { tilCorreo.error = null }
        etPassword.doAfterTextChanged { tilPassword.error = null }

        findViewById<Button>(R.id.btnIniciarSesion).setOnClickListener { iniciarSesion() }

        // "Regístrate" abre la pantalla de Registro (CU-01)
        findViewById<TextView>(R.id.tvRegistrate).setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun iniciarSesion() {
        val correo = etCorreo.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()

        val errorCorreo = ValidadorCredenciales.validarCorreo(correo)
        val errorPassword = ValidadorCredenciales.validarContrasena(password)

        // Muestra cada error debajo de su campo (null = sin error)
        tilCorreo.error = errorCorreo
        tilPassword.error = errorPassword

        if (errorCorreo != null) {
            etCorreo.requestFocus()
            return
        }
        if (errorPassword != null) {
            etPassword.requestFocus()
            return
        }

        // Si el correo se registró en esta sesión, la contraseña debe coincidir.
        // Un correo no registrado entra en modo demostración.
        val cuenta = RepositorioUsuarios.buscar(correo)
        if (cuenta != null && !RepositorioUsuarios.contrasenaCorrecta(correo, password)) {
            tilPassword.error = "Contraseña incorrecta"
            etPassword.requestFocus()
            return
        }

        // Guarda la sesión (la usa Perfil) y va a Inicio con el nombre para el saludo
        val nombre = cuenta?.nombre?.substringBefore(' ') ?: ValidadorCredenciales.nombreDesdeCorreo(correo)
        SesionUsuario.iniciar(nombre, correo)
        val intent = Intent(this, InicioActivity::class.java)
        intent.putExtra(InicioActivity.EXTRA_NOMBRE_USUARIO, nombre)
        startActivity(intent)
        // Cerramos el login para que el botón "atrás" no regrese aquí
        finish()
    }
}
