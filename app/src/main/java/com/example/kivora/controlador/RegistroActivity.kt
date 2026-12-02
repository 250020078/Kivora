package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA DE REGISTRO (CU-01)  (layout: activity_registro.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Pedir nombre, correo, contraseña y confirmación.
 *   - Validar con las mismas reglas del login (ValidadorCredenciales).
 *   - Revisar que el correo no esté registrado.
 *   - Crear la cuenta, iniciar la sesión y abrir Inicio.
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
import androidx.core.widget.doAfterTextChanged
import com.example.kivora.R
import com.example.kivora.herramientas.ValidadorCredenciales
import com.example.kivora.modelo.RepositorioUsuarios
import com.example.kivora.modelo.SesionUsuario
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegistroActivity : AppCompatActivity() {

    private lateinit var tilNombre: TextInputLayout
    private lateinit var etNombre: TextInputEditText
    private lateinit var tilCorreo: TextInputLayout
    private lateinit var etCorreo: TextInputEditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText
    private lateinit var tilConfirmar: TextInputLayout
    private lateinit var etConfirmar: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        tilNombre = findViewById(R.id.tilNombreRegistro)
        etNombre = findViewById(R.id.etNombreRegistro)
        tilCorreo = findViewById(R.id.tilCorreoRegistro)
        etCorreo = findViewById(R.id.etCorreoRegistro)
        tilPassword = findViewById(R.id.tilPasswordRegistro)
        etPassword = findViewById(R.id.etPasswordRegistro)
        tilConfirmar = findViewById(R.id.tilConfirmarRegistro)
        etConfirmar = findViewById(R.id.etConfirmarRegistro)

        // El error se quita en cuanto el usuario empieza a corregir el campo
        etNombre.doAfterTextChanged { tilNombre.error = null }
        etCorreo.doAfterTextChanged { tilCorreo.error = null }
        etPassword.doAfterTextChanged { tilPassword.error = null }
        etConfirmar.doAfterTextChanged { tilConfirmar.error = null }

        findViewById<Button>(R.id.btnCrearCuenta).setOnClickListener { crearCuenta() }

        // Regresa al Login (que sigue abierto debajo)
        findViewById<TextView>(R.id.tvIrLogin).setOnClickListener { finish() }
    }

    private fun crearCuenta() {
        val nombre = etNombre.text?.toString()?.trim().orEmpty()
        val correo = etCorreo.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()
        val confirmar = etConfirmar.text?.toString().orEmpty()

        // 1. Validar los datos (null = sin error)
        var errorCorreo = ValidadorCredenciales.validarCorreo(correo)
        if (errorCorreo == null && RepositorioUsuarios.existe(correo)) {
            errorCorreo = "Ya existe una cuenta con este correo"
        }
        val errores = listOf(
            tilNombre to ValidadorCredenciales.validarNombre(nombre),
            tilCorreo to errorCorreo,
            tilPassword to ValidadorCredenciales.validarContrasena(password),
            tilConfirmar to ValidadorCredenciales.validarConfirmacion(password, confirmar)
        )
        errores.forEach { (campo, error) -> campo.error = error }

        // Si hay errores, se pone el cursor en el primer campo con error
        val primerError = errores.firstOrNull { it.second != null }
        if (primerError != null) {
            primerError.first.editText?.requestFocus()
            return
        }

        // 2. Guardar la cuenta e iniciar sesión
        RepositorioUsuarios.registrar(nombre, correo, password)
        SesionUsuario.iniciar(nombre, correo)
        Toast.makeText(this, "¡Bienvenido a Kivora, $nombre!", Toast.LENGTH_SHORT).show()

        // 3. Abrir Inicio y cerrar Login + Registro para que "atrás" no regrese aquí
        val intent = Intent(this, InicioActivity::class.java)
        intent.putExtra(InicioActivity.EXTRA_NOMBRE_USUARIO, nombre.substringBefore(' '))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
