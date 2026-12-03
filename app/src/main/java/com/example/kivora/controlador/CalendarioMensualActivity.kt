package com.example.kivora.controlador


/*
 * ============================================================================
 *  CONTROLADOR — PANTALLA 4 — CALENDARIO MENSUAL  (layout: activity_calendario_mensual.xml)
 * ----------------------------------------------------------------------------
 *  Responsabilidades:
 *   - Dibujar la cuadrícula del mes visible.
 *   - Marcar el día seleccionado, el día de hoy y los días con eventos.
 *   - Mostrar las tarjetas de eventos del día seleccionado.
 *   - Abrir la pantalla 5 (semanal) y recibir de vuelta la fecha elegida allá.
 *   - Registrar un evento nuevo con el botón "+" (CU-06), siguiendo el
 *     diagrama de secuencia: validar → guardar → programar recordatorio.
 * ============================================================================
 */

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kivora.R
import com.example.kivora.herramientas.EXTRA_FECHA
import com.example.kivora.herramientas.ValidadorEvento
import com.example.kivora.herramientas.diaYMesEs
import com.example.kivora.herramientas.rangoHoras
import com.example.kivora.herramientas.tituloEs
import com.example.kivora.modelo.Evento
import com.example.kivora.modelo.RepositorioEventos
import com.example.kivora.modelo.ServicioRecordatorio
import com.example.kivora.modelo.TipoEvento
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarioMensualActivity : AppCompatActivity() {

    // ---------- Estado de la pantalla ----------
    private val hoy: LocalDate = LocalDate.now()
    private var fechaSeleccionada: LocalDate = hoy
    // El mes que se VE puede ser distinto al del día seleccionado
    // (puedes ir a noviembre sin perder el día elegido en octubre)
    private var mesVisible: YearMonth = YearMonth.from(hoy)

    // ---------- Vistas ----------
    private lateinit var tvTituloMes: TextView
    private lateinit var contenedorDias: LinearLayout
    private lateinit var tvTituloEventos: TextView
    private lateinit var contenedorEventos: LinearLayout
    private lateinit var tvSinEventos: TextView

    // Abre la pantalla semanal y, al volver, recibe la fecha que se eligió allá.
    // registerForActivityResult es la forma moderna (reemplaza a startActivityForResult).
    private val abrirSemana = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        val fechaTexto = resultado.data?.getStringExtra(EXTRA_FECHA)
        if (resultado.resultCode == RESULT_OK && fechaTexto != null) {
            fechaSeleccionada = LocalDate.parse(fechaTexto)
            mesVisible = YearMonth.from(fechaSeleccionada)
            pintarTodo()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario_mensual)

        // Con edge-to-edge la app dibuja detrás de la barra de estado y la de
        // gestos; este bloque agrega el padding justo para que nada quede tapado.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        // Si se giró la pantalla, recuperamos lo que el usuario tenía elegido
        savedInstanceState?.let {
            fechaSeleccionada = LocalDate.parse(it.getString(EXTRA_FECHA, hoy.toString()))
            mesVisible = YearMonth.parse(it.getString("mes_visible", mesVisible.toString()))
        }

        // Enlazamos las vistas del XML
        tvTituloMes = findViewById(R.id.tvTituloMes)
        contenedorDias = findViewById(R.id.contenedorDias)
        tvTituloEventos = findViewById(R.id.tvTituloEventos)
        contenedorEventos = findViewById(R.id.contenedorEventos)
        tvSinEventos = findViewById(R.id.tvSinEventos)

        // Flechas: cambian el mes visible y redibujan
        findViewById<ImageButton>(R.id.btnMesAnterior).setOnClickListener {
            mesVisible = mesVisible.minusMonths(1)
            pintarCuadricula()
        }
        findViewById<ImageButton>(R.id.btnMesSiguiente).setOnClickListener {
            mesVisible = mesVisible.plusMonths(1)
            pintarCuadricula()
        }

        // "Ver semana": manda la fecha seleccionada a la pantalla 5
        findViewById<TextView>(R.id.tvVerSemana).setOnClickListener {
            val intent = Intent(this, CalendarioSemanalActivity::class.java)
            intent.putExtra(EXTRA_FECHA, fechaSeleccionada.toString())
            abrirSemana.launch(intent)
        }

        // "+": registrar un evento nuevo en el día seleccionado
        findViewById<FloatingActionButton>(R.id.fabNuevoEvento).setOnClickListener {
            mostrarDialogoNuevoEvento()
        }

        configurarBarraInferior()
    }

    // Se repinta cada vez que se vuelve a esta pantalla, por si se agregó o
    // completó una tarea en otra pantalla (Tareas, Perfil, etc.)
    override fun onResume() {
        super.onResume()
        pintarTodo()
    }

    // Guarda el estado antes de que Android destruya la Activity (ej. al girar)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(EXTRA_FECHA, fechaSeleccionada.toString())
        outState.putString("mes_visible", mesVisible.toString())
    }

    private fun pintarTodo() {
        pintarCuadricula()
        pintarEventos()
    }

    // ------------------------------------------------------------------------
    // Cuadrícula del mes
    // ------------------------------------------------------------------------
    private fun pintarCuadricula() {
        tvTituloMes.text = mesVisible.tituloEs()
        contenedorDias.removeAllViews() // borramos el mes anterior

        // ¿En qué columna cae el día 1? dayOfWeek.value: lunes=1 ... domingo=7.
        // Restamos 1 para que lunes sea la columna 0, como en el diseño.
        val desfase = mesVisible.atDay(1).dayOfWeek.value - 1
        val diasDelMes = mesVisible.lengthOfMonth()
        val filas = (desfase + diasDelMes + 6) / 7 // división redondeando hacia arriba

        val inflater = layoutInflater
        val colorTexto = ContextCompat.getColor(this, R.color.kivora_texto)
        val colorBlanco = ContextCompat.getColor(this, R.color.white)

        for (fila in 0 until filas) {
            // Una fila horizontal por semana
            val filaView = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

            for (columna in 0 until 7) {
                // Inflamos con "filaView" como padre (sin adjuntar) para que se
                // respeten width=0dp y weight=1 definidos en item_dia_mes.xml
                val celda = inflater.inflate(R.layout.item_dia_mes, filaView, false)
                val tvNumero = celda.findViewById<TextView>(R.id.tvNumeroDia)
                val vPunto = celda.findViewById<View>(R.id.vPuntoEvento)

                val numeroDia = fila * 7 + columna - desfase + 1

                if (numeroDia !in 1..diasDelMes) {
                    // Celda vacía (antes del día 1 o después del último):
                    // INVISIBLE conserva el espacio para que las columnas no se muevan
                    celda.visibility = View.INVISIBLE
                } else {
                    val fecha = mesVisible.atDay(numeroDia)
                    val seleccionado = fecha == fechaSeleccionada
                    val esHoy = fecha == hoy

                    tvNumero.text = numeroDia.toString()

                    // Fondo del número según su estado
                    when {
                        seleccionado -> {
                            tvNumero.setBackgroundResource(R.drawable.bg_dia_seleccionado)
                            tvNumero.setTextColor(colorBlanco)
                        }
                        esHoy -> {
                            tvNumero.setBackgroundResource(R.drawable.bg_dia_hoy)
                            tvNumero.setTextColor(colorTexto)
                        }
                        else -> {
                            tvNumero.background = null
                            tvNumero.setTextColor(colorTexto)
                        }
                    }
                    tvNumero.setTypeface(null, if (seleccionado || esHoy) Typeface.BOLD else Typeface.NORMAL)

                    // Puntito solo si hay eventos y el día no está seleccionado
                    vPunto.visibility =
                        if (RepositorioEventos.tieneEventos(fecha) && !seleccionado) View.VISIBLE
                        else View.INVISIBLE

                    // Al tocar un día: se selecciona y se redibuja todo
                    tvNumero.setOnClickListener {
                        fechaSeleccionada = fecha
                        pintarTodo()
                    }
                }
                filaView.addView(celda)
            }
            contenedorDias.addView(filaView)
        }
    }

    // ------------------------------------------------------------------------
    // Lista "Eventos de hoy"
    // ------------------------------------------------------------------------
    private fun pintarEventos() {
        tvTituloEventos.text =
            if (fechaSeleccionada == hoy) "Eventos de hoy"
            else "Eventos del ${fechaSeleccionada.diaYMesEs()}"

        contenedorEventos.removeAllViews()
        val eventos = RepositorioEventos.eventosDelDia(fechaSeleccionada)

        // Estado vacío: un mensaje amable en lugar de una pantalla en blanco
        tvSinEventos.visibility = if (eventos.isEmpty()) View.VISIBLE else View.GONE

        for (evento in eventos) {
            val tarjeta = layoutInflater.inflate(R.layout.item_evento_mes, contenedorEventos, false)

            // Clases = ícono de persona; tareas/actividades = círculo
            tarjeta.findViewById<ImageView>(R.id.ivIconoEvento).setImageResource(
                if (evento.tipo == TipoEvento.CLASE) R.drawable.ic_perfil else R.drawable.ic_circulo
            )
            tarjeta.findViewById<TextView>(R.id.tvTituloEvento).text = evento.titulo
            // Tareas muestran "Materia · Entrega 23:59"; lo demás, su horario
            tarjeta.findViewById<TextView>(R.id.tvSubtituloEvento).text =
                if (evento.tipo == TipoEvento.TAREA) "${evento.detalle} · ${evento.rangoHoras()}"
                else evento.rangoHoras()

            tarjeta.setOnClickListener {
                Toast.makeText(this, evento.titulo, Toast.LENGTH_SHORT).show()
            }
            contenedorEventos.addView(tarjeta)
        }
    }

    // ------------------------------------------------------------------------
    // Nuevo evento (CU-06) — sigue el diagrama de secuencia de Kivora:
    //   1. Mostrar formulario      2. validarDatos()
    //   3. Guardar el evento       4. Si el recordatorio está activo: programar()
    // ------------------------------------------------------------------------
    private fun mostrarDialogoNuevoEvento() {
        val vista = layoutInflater.inflate(R.layout.dialog_nuevo_evento, null)
        val tilTitulo = vista.findViewById<TextInputLayout>(R.id.tilTituloEvento)
        val etTitulo = vista.findViewById<TextInputEditText>(R.id.etTituloEvento)
        val etLugar = vista.findViewById<TextInputEditText>(R.id.etLugarEvento)
        val grupoTipo = vista.findViewById<ChipGroup>(R.id.grupoTipoEvento)
        val btnFecha = vista.findViewById<Button>(R.id.btnFechaEvento)
        val btnInicio = vista.findViewById<Button>(R.id.btnHoraInicio)
        val btnFin = vista.findViewById<Button>(R.id.btnHoraFin)
        val tvErrorFecha = vista.findViewById<TextView>(R.id.tvErrorFecha)
        val tvErrorHoras = vista.findViewById<TextView>(R.id.tvErrorHoras)
        val swRecordatorio = vista.findViewById<MaterialSwitch>(R.id.swRecordatorio)

        val formatoHora = DateTimeFormatter.ofPattern("HH:mm")

        // Valores por defecto: el día seleccionado, de la siguiente hora en punto a una hora después
        var fecha = if (fechaSeleccionada.isBefore(hoy)) hoy else fechaSeleccionada
        var inicio = LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0)
        if (inicio.hour == 0) inicio = LocalTime.of(9, 0) // evita que pase al día siguiente
        var fin = inicio.plusHours(1)
        if (!fin.isAfter(inicio)) fin = LocalTime.of(23, 59)

        fun pintarBotones() {
            btnFecha.text = "Fecha: ${fecha.diaYMesEs()}"
            btnInicio.text = "Inicio: ${inicio.format(formatoHora)}"
            btnFin.text = "Fin: ${fin.format(formatoHora)}"
        }
        pintarBotones()

        btnFecha.setOnClickListener {
            // DatePickerDialog usa meses 0-11; LocalDate usa 1-12
            DatePickerDialog(this, { _, a, m, d ->
                fecha = LocalDate.of(a, m + 1, d)
                tvErrorFecha.visibility = View.GONE
                pintarBotones()
            }, fecha.year, fecha.monthValue - 1, fecha.dayOfMonth).show()
        }
        btnInicio.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                inicio = LocalTime.of(h, min)
                // Si el fin quedó antes del inicio, se mueve una hora después
                if (!fin.isAfter(inicio) && inicio.hour < 23) fin = inicio.plusHours(1)
                tvErrorHoras.visibility = View.GONE
                pintarBotones()
            }, inicio.hour, inicio.minute, true).show()
        }
        btnFin.setOnClickListener {
            TimePickerDialog(this, { _, h, min ->
                fin = LocalTime.of(h, min)
                tvErrorHoras.visibility = View.GONE
                pintarBotones()
            }, fin.hour, fin.minute, true).show()
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle("Nuevo evento")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null) // el click se pone abajo para validar
            .create()

        dialogo.setOnShowListener {
            // Se sobrescribe el botón para que el diálogo NO se cierre si hay errores
            dialogo.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val titulo = etTitulo.text?.toString()?.trim().orEmpty()
                val lugar = etLugar.text?.toString()?.trim().orEmpty()

                // 2. validarDatos(): si hay errores → "Solicitar correcciones"
                val errores = ValidadorEvento.validar(titulo, fecha, inicio, fin, hoy)
                tilTitulo.error = errores.titulo
                mostrarError(tvErrorFecha, errores.fecha)
                mostrarError(tvErrorHoras, errores.horas)
                if (errores.hayErrores) return@setOnClickListener

                // 3. Guardar el evento
                val esClase = grupoTipo.checkedChipId == R.id.chipTipoClase
                val evento = Evento(
                    titulo = titulo,
                    detalle = lugar,
                    fecha = fecha,
                    inicio = inicio,
                    fin = fin,
                    tipo = if (esClase) TipoEvento.CLASE else TipoEvento.ACTIVIDAD,
                    colorRes = if (esClase) R.color.kivora_azul else R.color.kivora_salvia,
                    recordatorio = swRecordatorio.isChecked
                )
                // agregar() regresa el evento con su id de la base de datos,
                // que se necesita para guardar su recordatorio
                val guardado = RepositorioEventos.agregar(evento)

                // 4. opt [Recordatorio activado] → programar(evento)
                val mensaje = when {
                    !guardado.recordatorio -> "Evento guardado"
                    ServicioRecordatorio.programar(guardado) ->
                        "Evento guardado. Te avisaremos ${ServicioRecordatorio.MINUTOS_ANTES} min antes"
                    else -> "Evento guardado, pero no se pudo programar el recordatorio: la hora ya pasó"
                }
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()

                // Se muestra el día del evento nuevo
                fechaSeleccionada = fecha
                mesVisible = YearMonth.from(fecha)
                pintarTodo()
                dialogo.dismiss()
            }
        }
        dialogo.show()
    }

    /** Muestra el mensaje de error debajo del campo, o lo oculta si es null. */
    private fun mostrarError(tv: TextView, error: String?) {
        tv.text = error.orEmpty()
        tv.visibility = if (error == null) View.GONE else View.VISIBLE
    }
}
