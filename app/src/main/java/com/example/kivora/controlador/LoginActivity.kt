package com.example.kivora.controlador

/*
 * CONTROLADOR — LoginActivity.kt  (layout: activity_login.xml)
 *  - Inicia sesión validando correo y contraseña contra la tabla "usuario".
 *  - "¿No tienes cuenta? Regístrate" abre un formulario que guarda al usuario.
 *  - Si ya había una sesión abierta, entra directo a Inicio.
 */

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.kivora.R
import com.example.kivora.modelo.database.Sesion
import com.example.kivora.modelo.database.UsuarioDAO
import com.example.kivora.modelo.entity.usuario
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var usuarioDAO: UsuarioDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sesión guardada: no hace falta volver a escribir la contraseña
        if (Sesion.activa(this)) {
            irAInicio()
            return
        }

        setContentView(R.layout.activity_login)
        usuarioDAO = UsuarioDAO(this)

        val tilCorreo = findViewById<TextInputLayout>(R.id.tilCorreo)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etCorreo = findViewById<TextInputEditText>(R.id.etCorreo)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)

        findViewById<Button>(R.id.btnIniciarSesion).setOnClickListener {
            val correo = etCorreo.text?.toString().orEmpty().trim()
            val contrasena = etPassword.text?.toString().orEmpty()

            tilCorreo.error = if (correo.isEmpty()) "Escribe tu correo" else null
            tilPassword.error = if (contrasena.isEmpty()) "Escribe tu contraseña" else null
            if (correo.isEmpty() || contrasena.isEmpty()) return@setOnClickListener

            val u = usuarioDAO.iniciarSesion(correo, contrasena)
            if (u == null) {
                tilPassword.error = "Correo o contraseña incorrectos"
            } else {
                Sesion.iniciar(this, u.id, u.nombre)
                irAInicio()
            }
        }

        findViewById<TextView>(R.id.tvRegistrate).setOnClickListener { mostrarRegistro() }
    }

    private fun mostrarRegistro() {
        val vista = layoutInflater.inflate(R.layout.dialog_registro, null)
        val tilNombre = vista.findViewById<TextInputLayout>(R.id.tilRegNombre)
        val tilCorreo = vista.findViewById<TextInputLayout>(R.id.tilRegCorreo)
        val tilPassword = vista.findViewById<TextInputLayout>(R.id.tilRegPassword)
        val etNombre = vista.findViewById<TextInputEditText>(R.id.etRegNombre)
        val etCorreo = vista.findViewById<TextInputEditText>(R.id.etRegCorreo)
        val etPassword = vista.findViewById<TextInputEditText>(R.id.etRegPassword)

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle("Crear cuenta")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Registrarme", null) // se asigna abajo para no cerrar si hay error
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text?.toString().orEmpty().trim()
                val correo = etCorreo.text?.toString().orEmpty().trim()
                val contrasena = etPassword.text?.toString().orEmpty()

                // Validación de datos
                tilNombre.error = if (nombre.isEmpty()) "Escribe tu nombre" else null
                tilCorreo.error = when {
                    !Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> "Correo no válido"
                    usuarioDAO.existeCorreo(correo) -> "Ese correo ya está registrado"
                    else -> null
                }
                tilPassword.error = if (contrasena.length < 6) "Mínimo 6 caracteres" else null
                if (tilNombre.error != null || tilCorreo.error != null || tilPassword.error != null) {
                    return@setOnClickListener
                }

                // Guardado en la base de datos
                val id = usuarioDAO.registrar(usuario(nombre = nombre, correo = correo, contrasena = contrasena))
                if (id == -1L) {
                    tilCorreo.error = "No se pudo registrar, intenta de nuevo"
                } else {
                    Toast.makeText(this, "Cuenta creada. ¡Bienvenido, $nombre!", Toast.LENGTH_SHORT).show()
                    dialogo.dismiss()
                    Sesion.iniciar(this, id.toInt(), nombre)
                    irAInicio()
                }
            }
        }
        dialogo.show()
    }

    private fun irAInicio() {
        startActivity(Intent(this, InicioActivity::class.java))
        finish()
    }
}
