package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA DE NOTAS  (layout: activity_notas.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Mostrar TODAS las notas (la editada más recientemente arriba).
 *   - Buscar por título o contenido mientras se escribe.
 *   - Agregar una nota nueva (botón "+").
 *   - Editar una nota (tocarla) y eliminarla (mantener presionado).
 * ============================================================================
 */

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.kivora.R
import com.example.kivora.modelo.Nota
import com.example.kivora.modelo.RepositorioNotas
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class NotasActivity : AppCompatActivity() {

    private lateinit var etBuscar: TextInputEditText
    private lateinit var tvResumen: TextView
    private lateinit var contenedorNotas: LinearLayout
    private lateinit var scrollNotas: ScrollView
    private lateinit var tvSinNotas: TextView

    private val formatoFecha = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.forLanguageTag("es-MX"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        etBuscar = findViewById(R.id.etBuscarNota)
        tvResumen = findViewById(R.id.tvResumenNotas)
        contenedorNotas = findViewById(R.id.contenedorNotas)
        scrollNotas = findViewById(R.id.scrollNotas)
        tvSinNotas = findViewById(R.id.tvSinNotas)

        // "Inicio" regresa al menú (Inicio sigue abierta debajo)
        findViewById<TextView>(R.id.tvVolverInicio).setOnClickListener { finish() }

        // Buscador: la lista se filtra con cada letra que se escribe
        etBuscar.doAfterTextChanged { pintarLista() }

        findViewById<FloatingActionButton>(R.id.fabNuevaNota).setOnClickListener {
            mostrarDialogoNota(null)
        }

        // Notas no está en la barra: ninguna opción marcada;
        // "Calendario" abre el calendario mensual.
        configurarBarraInferior(
            activa = null,
            alTocarCalendario = {
                startActivity(Intent(this, CalendarioMensualActivity::class.java))
            }
        )
    }

    // Se repinta al volver, por si se cambió algo desde otra pantalla
    // (ej. Tareas → Perfil → Tareas)
    override fun onResume() {
        super.onResume()
        pintarLista()
    }

    // ------------------------------------------------------------------------
    // Lista
    // ------------------------------------------------------------------------
    private fun pintarLista() {
        val busqueda = etBuscar.text?.toString().orEmpty().trim()
        val notas = RepositorioNotas.buscar(busqueda)

        val total = RepositorioNotas.total()
        tvResumen.text = if (busqueda.isEmpty()) {
            "$total ${if (total == 1) "nota" else "notas"}"
        } else {
            "${notas.size} de $total ${if (total == 1) "nota" else "notas"}"
        }

        contenedorNotas.removeAllViews()
        val vacio = notas.isEmpty()
        scrollNotas.visibility = if (vacio) View.GONE else View.VISIBLE
        tvSinNotas.visibility = if (vacio) View.VISIBLE else View.GONE
        tvSinNotas.text = if (busqueda.isEmpty()) {
            "No tienes notas registradas.\nToca + para escribir una."
        } else {
            "Ninguna nota coincide con \"$busqueda\""
        }

        for (nota in notas) contenedorNotas.addView(crearTarjeta(nota))
    }

    private fun crearTarjeta(nota: Nota): View {
        val tarjeta = layoutInflater.inflate(R.layout.item_nota, contenedorNotas, false)

        tarjeta.findViewById<TextView>(R.id.tvTituloNota).text = nota.titulo
        tarjeta.findViewById<TextView>(R.id.tvContenidoNota).text = nota.contenido
        tarjeta.findViewById<TextView>(R.id.tvFechaNota).text = textoFecha(nota)

        tarjeta.setOnClickListener { mostrarDialogoNota(nota) }
        tarjeta.setOnLongClickListener {
            confirmarEliminar(nota)
            true
        }
        return tarjeta
    }

    /** "Creada: mar 10 nov, 18:30" o "Editada: …" si se modificó después. */
    private fun textoFecha(nota: Nota): String {
        val editada = nota.fechaModificacion.isAfter(nota.fechaCreacion)
        val etiqueta = if (editada) "Editada" else "Creada"
        return "$etiqueta: ${formato(nota.fechaModificacion)}"
    }

    /** Fecha sin los puntos que algunos teléfonos agregan ("mar." → "mar") */
    private fun formato(fecha: LocalDateTime): String = fecha.format(formatoFecha).replace(".", "")

    // ------------------------------------------------------------------------
    // Eliminar
    // ------------------------------------------------------------------------
    private fun confirmarEliminar(nota: Nota) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar nota")
            .setMessage("¿Quieres eliminar \"${nota.titulo}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                RepositorioNotas.eliminar(nota.id)
                pintarLista()
                Toast.makeText(this, "Nota eliminada", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    // ------------------------------------------------------------------------
    // Nueva nota / editar nota (el mismo diálogo sirve para las dos)
    // ------------------------------------------------------------------------
    /** @param nota null = nota nueva; si no, se edita esa nota. */
    private fun mostrarDialogoNota(nota: Nota?) {
        val vista = layoutInflater.inflate(R.layout.dialog_nueva_nota, null)
        val tilTitulo = vista.findViewById<TextInputLayout>(R.id.tilTituloNota)
        val etTitulo = vista.findViewById<TextInputEditText>(R.id.etTituloNota)
        val tilContenido = vista.findViewById<TextInputLayout>(R.id.tilContenidoNota)
        val etContenido = vista.findViewById<TextInputEditText>(R.id.etContenidoNota)

        // Si se está editando, los campos empiezan con el texto actual
        if (nota != null) {
            etTitulo.setText(nota.titulo)
            etContenido.setText(nota.contenido)
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle(if (nota == null) "Nueva nota" else "Editar nota")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // el click se pone abajo para validar
            .create()

        dialogo.setOnShowListener {
            // Se sobrescribe el botón para que el diálogo NO se cierre si hay errores
            dialogo.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val titulo = etTitulo.text?.toString()?.trim().orEmpty()
                val contenido = etContenido.text?.toString()?.trim().orEmpty()
                tilTitulo.error = if (titulo.isEmpty()) "Escribe el título" else null
                tilContenido.error = if (contenido.isEmpty()) "Escribe el contenido" else null
                if (titulo.isEmpty() || contenido.isEmpty()) return@setOnClickListener

                if (nota == null) {
                    RepositorioNotas.agregar(titulo, contenido)
                    etBuscar.setText("") // se limpia la búsqueda para que se vea la nota nueva
                    Toast.makeText(this, "Nota guardada", Toast.LENGTH_SHORT).show()
                } else {
                    RepositorioNotas.editar(nota.id, titulo, contenido)
                    Toast.makeText(this, "Nota actualizada", Toast.LENGTH_SHORT).show()
                }
                pintarLista()
                dialogo.dismiss()
            }
        }
        dialogo.show()
    }
}
