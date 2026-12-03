package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA DE METAS  (layout: activity_metas.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Mostrar TODAS las metas (en progreso arriba, logradas abajo).
 *   - Filtrar: Todas / En progreso / Logradas.
 *   - Aumentar el avance de una meta (+10 %).
 *   - Agregar una meta nueva (botón "+") y eliminar (mantener presionado).
 * ============================================================================
 */

import android.app.DatePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.example.kivora.modelo.Meta
import com.example.kivora.modelo.RepositorioMetas
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MetasActivity : AppCompatActivity() {

    private enum class Filtro { TODAS, EN_PROGRESO, LOGRADAS }

    private var filtro = Filtro.TODAS

    private lateinit var tvResumen: TextView
    private lateinit var contenedorMetas: LinearLayout
    private lateinit var scrollMetas: ScrollView
    private lateinit var tvSinMetas: TextView

    private val formatoFecha = DateTimeFormatter.ofPattern("EEE d MMM", Locale.forLanguageTag("es-MX"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_metas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        tvResumen = findViewById(R.id.tvResumenMetas)
        contenedorMetas = findViewById(R.id.contenedorMetas)
        scrollMetas = findViewById(R.id.scrollMetas)
        tvSinMetas = findViewById(R.id.tvSinMetas)

        // "Inicio" regresa al menú (Inicio sigue abierta debajo)
        findViewById<TextView>(R.id.tvVolverInicio).setOnClickListener { finish() }

        // Filtros
        findViewById<ChipGroup>(R.id.grupoFiltrosMetas).setOnCheckedStateChangeListener { _, ids ->
            filtro = when (ids.firstOrNull()) {
                R.id.chipMetasProgreso -> Filtro.EN_PROGRESO
                R.id.chipMetasLogradas -> Filtro.LOGRADAS
                else -> Filtro.TODAS
            }
            pintarLista()
        }

        findViewById<FloatingActionButton>(R.id.fabNuevaMeta).setOnClickListener {
            mostrarDialogoNuevaMeta()
        }

        // Metas no está en la barra: ninguna opción marcada;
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
        val enProgreso = RepositorioMetas.enProgreso().size
        val logradas = RepositorioMetas.logradas().size
        tvResumen.text = "$enProgreso en progreso · " +
            "$logradas ${if (logradas == 1) "lograda" else "logradas"}"

        val metas = when (filtro) {
            Filtro.TODAS -> RepositorioMetas.todas()
            Filtro.EN_PROGRESO -> RepositorioMetas.enProgreso()
            Filtro.LOGRADAS -> RepositorioMetas.logradas()
        }

        contenedorMetas.removeAllViews()
        val vacio = metas.isEmpty()
        scrollMetas.visibility = if (vacio) View.GONE else View.VISIBLE
        tvSinMetas.visibility = if (vacio) View.VISIBLE else View.GONE
        tvSinMetas.text = when (filtro) {
            Filtro.EN_PROGRESO -> "No tienes metas en progreso"
            Filtro.LOGRADAS -> "Aún no has logrado ninguna meta.\n¡Tú puedes!"
            Filtro.TODAS -> "No tienes metas registradas.\nToca + para agregar una."
        }

        for (meta in metas) contenedorMetas.addView(crearTarjeta(meta))
    }

    private fun crearTarjeta(meta: Meta): View {
        val tarjeta = layoutInflater.inflate(R.layout.item_meta, contenedorMetas, false)

        tarjeta.findViewById<View>(R.id.vBarraMeta).backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, meta.colorRes))

        tarjeta.findViewById<TextView>(R.id.tvTituloMeta).text = meta.titulo

        tarjeta.findViewById<TextView>(R.id.tvDescripcionMeta).apply {
            text = meta.descripcion
            visibility = if (meta.descripcion.isEmpty()) View.GONE else View.VISIBLE
        }

        tarjeta.findViewById<TextView>(R.id.tvPorcentajeMeta).text =
            if (meta.completada) "¡Lograda!" else "${meta.progreso} %"

        tarjeta.findViewById<LinearProgressIndicator>(R.id.pbProgresoMeta).progress = meta.progreso

        tarjeta.findViewById<TextView>(R.id.tvFechaMeta).text = textoFechaLimite(meta)

        tarjeta.findViewById<Button>(R.id.btnAvanzarMeta).apply {
            // Una meta lograda ya no puede avanzar más
            visibility = if (meta.completada) View.GONE else View.VISIBLE
            setOnClickListener {
                // avanzar() guarda en la base de datos y regresa la meta actualizada
                val actualizada = RepositorioMetas.avanzar(meta.id, 10)
                if (actualizada?.completada == true) {
                    Toast.makeText(this@MetasActivity, "¡Meta lograda!", Toast.LENGTH_SHORT).show()
                }
                pintarLista()
            }
        }

        tarjeta.setOnLongClickListener {
            confirmarEliminar(meta)
            true
        }
        return tarjeta
    }

    private fun textoFechaLimite(meta: Meta): String {
        val fecha = meta.fechaLimite ?: return "Sin fecha límite"
        val texto = "Fecha límite: ${textoFecha(fecha)}"
        return if (!meta.completada && fecha.isBefore(LocalDate.now())) "$texto (vencida)" else texto
    }

    /** "jue 10 dic" (sin los puntos que algunos teléfonos agregan) */
    private fun textoFecha(fecha: LocalDate): String =
        fecha.format(formatoFecha).replace(".", "")

    // ------------------------------------------------------------------------
    // Eliminar
    // ------------------------------------------------------------------------
    private fun confirmarEliminar(meta: Meta) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar meta")
            .setMessage("¿Quieres eliminar \"${meta.titulo}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                RepositorioMetas.eliminar(meta.id)
                pintarLista()
                Toast.makeText(this, "Meta eliminada", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    // ------------------------------------------------------------------------
    // Nueva meta
    // ------------------------------------------------------------------------
    private fun mostrarDialogoNuevaMeta() {
        val vista = layoutInflater.inflate(R.layout.dialog_nueva_meta, null)
        val tilTitulo = vista.findViewById<TextInputLayout>(R.id.tilTituloMeta)
        val etTitulo = vista.findViewById<TextInputEditText>(R.id.etTituloMeta)
        val etDescripcion = vista.findViewById<TextInputEditText>(R.id.etDescripcionMeta)
        val btnFecha = vista.findViewById<Button>(R.id.btnFechaLimiteMeta)

        // La fecha límite es opcional
        var fechaLimite: LocalDate? = null
        btnFecha.setOnClickListener {
            val inicial = fechaLimite ?: LocalDate.now().plusWeeks(1)
            // DatePickerDialog usa meses 0-11; LocalDate usa 1-12
            DatePickerDialog(this, { _, a, m, d ->
                val elegida = LocalDate.of(a, m + 1, d)
                fechaLimite = elegida
                btnFecha.text = "Fecha límite: ${textoFecha(elegida)}"
            }, inicial.year, inicial.monthValue - 1, inicial.dayOfMonth).apply {
                datePicker.minDate = System.currentTimeMillis() // no se permiten fechas pasadas
            }.show()
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle("Nueva meta")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // el click se pone abajo para validar
            .create()

        dialogo.setOnShowListener {
            // Se sobrescribe el botón para que el diálogo NO se cierre si hay errores
            dialogo.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val titulo = etTitulo.text?.toString()?.trim().orEmpty()
                val descripcion = etDescripcion.text?.toString()?.trim().orEmpty()
                tilTitulo.error = if (titulo.isEmpty()) "Escribe tu meta" else null
                if (titulo.isEmpty()) return@setOnClickListener

                RepositorioMetas.agregar(titulo, descripcion, fechaLimite)
                pintarLista()
                Toast.makeText(this, "Meta guardada", Toast.LENGTH_SHORT).show()
                dialogo.dismiss()
            }
        }
        dialogo.show()
    }
}
