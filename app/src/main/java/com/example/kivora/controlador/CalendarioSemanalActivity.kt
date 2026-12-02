package com.example.kivora.controlador


/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA 5 — CALENDARIO SEMANAL  (layout: activity_calendario_semanal.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Calcular la semana (lunes a domingo) de la fecha recibida.
 *   - Dibujar la tira de 7 días y los bloques de horario del día elegido.
 *   - Moverse entre semanas con las flechas.
 *   - Al salir, regresar la fecha elegida a la pantalla mensual.
 * ============================================================================
 */

import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.example.kivora.herramientas.EXTRA_FECHA
import com.example.kivora.herramientas.LETRAS_SEMANA
import com.example.kivora.herramientas.diaYMesEs
import com.example.kivora.herramientas.mesCortoEs
import com.example.kivora.herramientas.rangoHoras
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.RepositorioEventos
import com.example.kivora.modelo.TipoEvento
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

class CalendarioSemanalActivity : AppCompatActivity() {

    private val hoy: LocalDate = LocalDate.now()
    private lateinit var fechaSeleccionada: LocalDate

    private lateinit var tvRangoSemana: TextView
    private lateinit var contenedorDiasSemana: LinearLayout
    private lateinit var contenedorBloques: LinearLayout
    private lateinit var scrollBloques: ScrollView
    private lateinit var tvSinBloques: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario_semanal)

        // Padding para no quedar debajo de la barra de estado ni de gestos
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // Fecha inicial: la guardada al girar > la que mandó el mes > hoy
        val fechaTexto = savedInstanceState?.getString(EXTRA_FECHA)
            ?: intent.getStringExtra(EXTRA_FECHA)
        fechaSeleccionada = fechaTexto?.let { LocalDate.parse(it) } ?: hoy

        tvRangoSemana = findViewById(R.id.tvRangoSemana)
        contenedorDiasSemana = findViewById(R.id.contenedorDiasSemana)
        contenedorBloques = findViewById(R.id.contenedorBloques)
        scrollBloques = findViewById(R.id.scrollBloques)
        tvSinBloques = findViewById(R.id.tvSinBloques)

        // Flechas: se mueve la fecha una semana completa. Como la semana
        // se calcula a partir de la fecha, todo lo demás se ajusta solo.
        findViewById<ImageButton>(R.id.btnSemanaAnterior).setOnClickListener {
            fechaSeleccionada = fechaSeleccionada.minusWeeks(1)
            pintarTodo()
        }
        findViewById<ImageButton>(R.id.btnSemanaSiguiente).setOnClickListener {
            fechaSeleccionada = fechaSeleccionada.plusWeeks(1)
            pintarTodo()
        }

        // "Mes" y el botón atrás del teléfono hacen lo mismo:
        // regresar al calendario mensual llevando la fecha elegida
        findViewById<TextView>(R.id.tvVolverMes).setOnClickListener { regresarAlMes() }
        onBackPressedDispatcher.addCallback(this) { regresarAlMes() }

        // Botón "+": formulario para registrar un evento en la base de datos
        findViewById<FloatingActionButton>(R.id.fabAgregar).setOnClickListener {
            mostrarFormularioEvento()
        }

        // En la barra inferior, "Calendario" regresa al mes
        configurarBarraInferior(alTocarCalendario = { regresarAlMes() })
        pintarTodo()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(EXTRA_FECHA, fechaSeleccionada.toString())
    }

    /** Devuelve la fecha a CalendarioMensualActivity y cierra esta pantalla. */
    private fun regresarAlMes() {
        val resultado = Intent().putExtra(EXTRA_FECHA, fechaSeleccionada.toString())
        setResult(RESULT_OK, resultado)
        finish()
    }

    private fun pintarTodo() {
        pintarTiraDeDias()
        pintarBloques()
    }

    // ------------------------------------------------------------------------
    // Rango + tira de 7 días
    // ------------------------------------------------------------------------
    private fun pintarTiraDeDias() {
        // Lunes de la semana. previousOrSame: si ya es lunes se queda igual.
        val lunes = fechaSeleccionada.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val domingo = lunes.plusDays(6)
        tvRangoSemana.text = textoRango(lunes, domingo)

        contenedorDiasSemana.removeAllViews()
        val colorTexto = ContextCompat.getColor(this, R.color.kivora_texto)
        val colorPrimario = ContextCompat.getColor(this, R.color.kivora_primario)
        val colorBlanco = ContextCompat.getColor(this, R.color.white)

        for (i in 0 until 7) {
            val dia = lunes.plusDays(i.toLong())
            val seleccionado = dia == fechaSeleccionada
            val esHoy = dia == hoy

            val vista = layoutInflater.inflate(R.layout.item_dia_semana, contenedorDiasSemana, false)
            vista.findViewById<TextView>(R.id.tvLetraDia).text = LETRAS_SEMANA[i]

            val tvNumero = vista.findViewById<TextView>(R.id.tvNumeroDiaSemana)
            tvNumero.text = dia.dayOfMonth.toString()
            tvNumero.setTypeface(null, if (seleccionado || esHoy) Typeface.BOLD else Typeface.NORMAL)

            if (seleccionado) {
                // Círculo oscuro con número blanco
                tvNumero.setBackgroundResource(R.drawable.bg_dia_seleccionado)
                tvNumero.setTextColor(colorBlanco)
            } else {
                tvNumero.background = null
                // Hoy se distingue con el color primario aunque no esté elegido
                tvNumero.setTextColor(if (esHoy) colorPrimario else colorTexto)
            }

            vista.setOnClickListener {
                fechaSeleccionada = dia
                pintarTodo()
            }
            contenedorDiasSemana.addView(vista)
        }
    }

    /** "5 - 11 oct 2026" · "28 sep - 4 oct 2026" · "29 dic 2025 - 4 ene 2026" */
    private fun textoRango(inicio: LocalDate, fin: LocalDate): String = when {
        inicio.year != fin.year ->
            "${inicio.dayOfMonth} ${inicio.mesCortoEs()} ${inicio.year} - ${fin.dayOfMonth} ${fin.mesCortoEs()} ${fin.year}"
        inicio.month != fin.month ->
            "${inicio.dayOfMonth} ${inicio.mesCortoEs()} - ${fin.dayOfMonth} ${fin.mesCortoEs()} ${fin.year}"
        else ->
            "${inicio.dayOfMonth} - ${fin.dayOfMonth} ${fin.mesCortoEs()} ${fin.year}"
    }

    // ------------------------------------------------------------------------
    // Bloques del horario del día seleccionado
    // ------------------------------------------------------------------------
    private fun pintarBloques() {
        contenedorBloques.removeAllViews()
        val eventos = RepositorioEventos.eventosDelDia(this, fechaSeleccionada)

        // Sin eventos: se oculta la lista y se muestra el mensaje
        scrollBloques.visibility = if (eventos.isEmpty()) View.GONE else View.VISIBLE
        tvSinBloques.visibility = if (eventos.isEmpty()) View.VISIBLE else View.GONE

        for (evento in eventos) {
            val bloque = layoutInflater.inflate(R.layout.item_bloque_horario, contenedorBloques, false)

            // Pinta la barra con el color de la categoría (el drawable es blanco
            // y backgroundTintList lo tiñe; un solo drawable sirve para todos)
            bloque.findViewById<View>(R.id.vBarraCategoria).backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, evento.colorRes))

            bloque.findViewById<TextView>(R.id.tvHorarioBloque).text = evento.rangoHoras()
            bloque.findViewById<TextView>(R.id.tvTituloBloque).text = evento.titulo

            // El detalle (aula, "Entregar en plataforma") solo si existe
            val tvDetalle = bloque.findViewById<TextView>(R.id.tvDetalleBloque)
            tvDetalle.text = evento.detalle
            tvDetalle.visibility = if (evento.detalle.isBlank()) View.GONE else View.VISIBLE

            bloque.setOnClickListener {
                Toast.makeText(this, "Mantén presionado para eliminar", Toast.LENGTH_SHORT).show()
            }
            // Mantener presionado: eliminar el evento de la base de datos
            bloque.setOnLongClickListener {
                confirmarEliminar(evento)
                true
            }
            contenedorBloques.addView(bloque)
        }
    }

    // ------------------------------------------------------------------------
    // Registrar evento (diagrama de secuencia: Pantalla -> Repositorio -> DAO -> BD)
    // ------------------------------------------------------------------------
    private fun mostrarFormularioEvento() {
        val vista = layoutInflater.inflate(R.layout.dialog_nuevo_evento, null)
        val tilTitulo = vista.findViewById<TextInputLayout>(R.id.tilTituloEvento)
        val etTitulo = vista.findViewById<TextInputEditText>(R.id.etTituloEvento)
        val etDetalle = vista.findViewById<TextInputEditText>(R.id.etDetalleEvento)
        val rgTipo = vista.findViewById<RadioGroup>(R.id.rgTipoEvento)
        val tvInicio = vista.findViewById<TextView>(R.id.tvHoraInicio)
        val tvFin = vista.findViewById<TextView>(R.id.tvHoraFin)

        vista.findViewById<TextView>(R.id.tvFechaEvento).text =
            "Para el ${fechaSeleccionada.diaYMesEs()}"

        var inicio = LocalTime.of(8, 0)
        var fin = LocalTime.of(9, 0)
        val formato = DateTimeFormatter.ofPattern("HH:mm")

        fun tipoElegido() = when (rgTipo.checkedRadioButtonId) {
            R.id.rbTarea -> TipoEvento.TAREA
            R.id.rbActividad -> TipoEvento.ACTIVIDAD
            else -> TipoEvento.CLASE
        }

        // Las tareas solo tienen hora de entrega: se oculta la hora de fin
        fun refrescarHoras() {
            val esTarea = tipoElegido() == TipoEvento.TAREA
            tvInicio.text = (if (esTarea) "Entrega  " else "Inicio  ") + inicio.format(formato)
            tvFin.text = "Fin  " + fin.format(formato)
            tvFin.visibility = if (esTarea) View.GONE else View.VISIBLE
        }

        tvInicio.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                inicio = LocalTime.of(h, m)
                // Si el inicio queda después del fin, recorre el fin una hora
                if (!fin.isAfter(inicio)) fin = if (inicio.hour >= 23) LocalTime.of(23, 59) else inicio.plusHours(1)
                refrescarHoras()
            }, inicio.hour, inicio.minute, true).show()
        }
        tvFin.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                fin = LocalTime.of(h, m)
                refrescarHoras()
            }, fin.hour, fin.minute, true).show()
        }
        rgTipo.setOnCheckedChangeListener { _, _ -> refrescarHoras() }
        refrescarHoras()

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle("Nuevo evento")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // se asigna abajo para no cerrar si hay error
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val tipo = tipoElegido()
                val evento = Evento(
                    titulo = etTitulo.text?.toString().orEmpty(),
                    detalle = etDetalle.text?.toString().orEmpty(),
                    fecha = fechaSeleccionada,
                    inicio = inicio,
                    fin = if (tipo == TipoEvento.TAREA) null else fin,
                    tipo = tipo,
                    colorRes = RepositorioEventos.colorPorTipo(tipo)
                )

                when (val r = RepositorioEventos.registrarEvento(this, evento)) {
                    is RepositorioEventos.Resultado.Guardado -> {
                        Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show()
                        dialogo.dismiss()
                        pintarTodo()
                    }
                    is RepositorioEventos.Resultado.Error -> {
                        if (etTitulo.text.isNullOrBlank()) tilTitulo.error = r.mensaje
                        else Toast.makeText(this, r.mensaje, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        dialogo.show()
    }

    private fun confirmarEliminar(evento: Evento) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar evento")
            .setMessage("¿Eliminar \"${evento.titulo}\"?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                if (RepositorioEventos.eliminarEvento(this, evento.id)) {
                    Toast.makeText(this, "Evento eliminado", Toast.LENGTH_SHORT).show()
                    pintarTodo()
                }
            }
            .show()
    }
}
