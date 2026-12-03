package com.example.kivora.controlador

/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA DE TAREAS  (layout: activity_tareas.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Mostrar TODAS las tareas registradas (pendientes arriba, completadas abajo).
 *   - Filtrar: Todas / Pendientes / Completadas.
 *   - Marcar o desmarcar una tarea como completada.
 *   - Agregar una tarea nueva (botón "+") y eliminar (mantener presionado).
 * ============================================================================
 */

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.res.ColorStateList
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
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
import com.example.kivora.modelo.RepositorioTareas
import com.example.kivora.modelo.Tarea
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class TareasActivity : AppCompatActivity() {

    private enum class Filtro { TODAS, PENDIENTES, COMPLETADAS }

    private var filtro = Filtro.TODAS

    private lateinit var tvResumen: TextView
    private lateinit var contenedorTareas: LinearLayout
    private lateinit var scrollTareas: ScrollView
    private lateinit var tvSinTareas: TextView

    private val localeEs: Locale = Locale.forLanguageTag("es-MX")
    private val formatoFecha = DateTimeFormatter.ofPattern("EEE d MMM", localeEs)
    private val formatoHora = DateTimeFormatter.ofPattern("HH:mm")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tareas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        tvResumen = findViewById(R.id.tvResumen)
        contenedorTareas = findViewById(R.id.contenedorTareas)
        scrollTareas = findViewById(R.id.scrollTareas)
        tvSinTareas = findViewById(R.id.tvSinTareas)

        // "Inicio" regresa al menú (Inicio sigue abierta debajo)
        findViewById<TextView>(R.id.tvVolverInicio).setOnClickListener { finish() }

        // Filtros
        findViewById<ChipGroup>(R.id.grupoFiltros).setOnCheckedStateChangeListener { _, ids ->
            filtro = when (ids.firstOrNull()) {
                R.id.chipPendientes -> Filtro.PENDIENTES
                R.id.chipCompletadas -> Filtro.COMPLETADAS
                else -> Filtro.TODAS
            }
            pintarLista()
        }

        findViewById<FloatingActionButton>(R.id.fabNuevaTarea).setOnClickListener {
            mostrarDialogoNuevaTarea()
        }

        // Ninguna opción marcada en la barra (Tareas no está en ella);
        // "Calendario" abre el calendario mensual.
        configurarBarraInferior(
            activa = null,
            alTocarCalendario = {
                startActivity(android.content.Intent(this, CalendarioMensualActivity::class.java))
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
        val pendientes = RepositorioTareas.pendientes().size
        val completadas = RepositorioTareas.completadas().size
        tvResumen.text = "$pendientes ${if (pendientes == 1) "pendiente" else "pendientes"} · " +
            "$completadas ${if (completadas == 1) "completada" else "completadas"}"

        val tareas = when (filtro) {
            Filtro.TODAS -> RepositorioTareas.todas()
            Filtro.PENDIENTES -> RepositorioTareas.pendientes()
            Filtro.COMPLETADAS -> RepositorioTareas.completadas()
        }

        contenedorTareas.removeAllViews()
        val vacio = tareas.isEmpty()
        scrollTareas.visibility = if (vacio) View.GONE else View.VISIBLE
        tvSinTareas.visibility = if (vacio) View.VISIBLE else View.GONE
        tvSinTareas.text = when (filtro) {
            Filtro.PENDIENTES -> "¡No tienes tareas pendientes!"
            Filtro.COMPLETADAS -> "Aún no has completado tareas"
            Filtro.TODAS -> "No tienes tareas registradas.\nToca + para agregar una."
        }

        for (tarea in tareas) contenedorTareas.addView(crearTarjeta(tarea))
    }

    private fun crearTarjeta(tarea: Tarea): View {
        val tarjeta = layoutInflater.inflate(R.layout.item_tarea, contenedorTareas, false)

        tarjeta.findViewById<View>(R.id.vBarraMateria).backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, tarea.colorRes))

        val tvTitulo = tarjeta.findViewById<TextView>(R.id.tvTituloTarea)
        tvTitulo.text = tarea.titulo
        // Tachado si ya está completada
        tvTitulo.paintFlags =
            if (tarea.completada) tvTitulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            else tvTitulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        tvTitulo.setTextColor(
            ContextCompat.getColor(this, if (tarea.completada) R.color.kivora_texto_suave else R.color.kivora_texto)
        )

        tarjeta.findViewById<TextView>(R.id.tvDetalleTarea).text =
            "${tarea.materia} · ${textoFecha(tarea.fechaEntrega)}, ${tarea.horaEntrega.format(formatoHora)}"

        val (estado, colorEstado) = estadoDe(tarea)
        tarjeta.findViewById<TextView>(R.id.tvEstadoTarea).apply {
            text = estado
            setTextColor(ContextCompat.getColor(this@TareasActivity, colorEstado))
        }

        val cb = tarjeta.findViewById<CheckBox>(R.id.cbCompletada)
        cb.isChecked = tarea.completada
        // Casilla y tarjeta hacen lo mismo: cambiar el estado
        val alternar = {
            RepositorioTareas.cambiarEstado(tarea.id, !tarea.completada)
            pintarLista()
        }
        cb.setOnClickListener { alternar() }
        tarjeta.setOnClickListener { alternar() }

        tarjeta.setOnLongClickListener {
            confirmarEliminar(tarea)
            true
        }
        return tarjeta
    }

    /** Texto y color de la etiqueta de la derecha. */
    private fun estadoDe(tarea: Tarea): Pair<String, Int> {
        if (tarea.completada) return "Hecha" to R.color.kivora_texto_suave
        val dias = ChronoUnit.DAYS.between(LocalDate.now(), tarea.fechaEntrega)
        return when {
            dias < 0 -> "Vencida" to R.color.kivora_alerta
            dias == 0L -> "Vence hoy" to R.color.kivora_alerta
            dias == 1L -> "Mañana" to R.color.kivora_primario
            else -> "En $dias días" to R.color.kivora_primario
        }
    }

    /** "jue 12 nov" (sin los puntos que algunos teléfonos agregan) */
    private fun textoFecha(fecha: LocalDate): String =
        fecha.format(formatoFecha).replace(".", "")

    // ------------------------------------------------------------------------
    // Eliminar
    // ------------------------------------------------------------------------
    private fun confirmarEliminar(tarea: Tarea) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar tarea")
            .setMessage("¿Quieres eliminar \"${tarea.titulo}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                RepositorioTareas.eliminar(tarea.id)
                pintarLista()
                Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    // ------------------------------------------------------------------------
    // Nueva tarea
    // ------------------------------------------------------------------------
    private fun mostrarDialogoNuevaTarea() {
        val vista = layoutInflater.inflate(R.layout.dialog_nueva_tarea, null)
        val tilTitulo = vista.findViewById<TextInputLayout>(R.id.tilTituloTarea)
        val etTitulo = vista.findViewById<TextInputEditText>(R.id.etTituloTarea)
        val tilMateria = vista.findViewById<TextInputLayout>(R.id.tilMateria)
        val etMateria = vista.findViewById<TextInputEditText>(R.id.etMateria)
        val btnFecha = vista.findViewById<Button>(R.id.btnFechaEntrega)
        val btnHora = vista.findViewById<Button>(R.id.btnHoraEntrega)

        // Valores por defecto: mañana a las 23:59
        var fecha = LocalDate.now().plusDays(1)
        var hora = LocalTime.of(23, 59)
        btnFecha.text = textoFecha(fecha)
        btnHora.text = hora.format(formatoHora)

        btnFecha.setOnClickListener {
            // DatePickerDialog usa meses 0-11; LocalDate usa 1-12
            DatePickerDialog(this, { _, a, m, d ->
                fecha = LocalDate.of(a, m + 1, d)
                btnFecha.text = textoFecha(fecha)
            }, fecha.year, fecha.monthValue - 1, fecha.dayOfMonth).show()
        }
        btnHora.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                hora = LocalTime.of(h, min)
                btnHora.text = hora.format(formatoHora)
            }, hora.hour, hora.minute, true).show()
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle("Nueva tarea")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // el click se pone abajo para validar
            .create()

        dialogo.setOnShowListener {
            // Se sobrescribe el botón para que el diálogo NO se cierre si hay errores
            dialogo.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val titulo = etTitulo.text?.toString()?.trim().orEmpty()
                val materia = etMateria.text?.toString()?.trim().orEmpty()
                tilTitulo.error = if (titulo.isEmpty()) "Escribe el título" else null
                tilMateria.error = if (materia.isEmpty()) "Escribe la materia" else null
                if (titulo.isEmpty() || materia.isEmpty()) return@setOnClickListener

                RepositorioTareas.agregar(titulo, materia, fecha, hora)
                pintarLista()
                Toast.makeText(this, "Tarea guardada", Toast.LENGTH_SHORT).show()
                dialogo.dismiss()
            }
        }
        dialogo.show()
    }
}
