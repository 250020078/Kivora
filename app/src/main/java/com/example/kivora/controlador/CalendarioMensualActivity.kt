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
 * ============================================================================
 */

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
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
import com.example.kivora.herramientas.diaYMesEs
import com.example.kivora.herramientas.rangoHoras
import com.example.kivora.herramientas.tituloEs
import com.example.kivora.modelo.RepositorioEventos
import com.example.kivora.modelo.TipoEvento
import java.time.LocalDate
import java.time.YearMonth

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

        configurarBarraInferior()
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

        // Una sola consulta a la base de datos para todos los puntitos del mes
        val diasConEventos = RepositorioEventos.fechasConEventos(this, mesVisible)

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
                        if (fecha in diasConEventos && !seleccionado) View.VISIBLE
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
        val eventos = RepositorioEventos.eventosDelDia(this, fechaSeleccionada)

        // Estado vacío: un mensaje amable en lugar de una pantalla en blanco
        tvSinEventos.visibility = if (eventos.isEmpty()) View.VISIBLE else View.GONE

        for (evento in eventos) {
            val tarjeta = layoutInflater.inflate(R.layout.item_evento_mes, contenedorEventos, false)

            // Clases = ícono de persona; tareas/actividades = círculo
            tarjeta.findViewById<ImageView>(R.id.ivIconoEvento).setImageResource(
                if (evento.tipo == TipoEvento.CLASE) R.drawable.ic_perfil else R.drawable.ic_circulo
            )
            tarjeta.findViewById<TextView>(R.id.tvTituloEvento).text = evento.titulo
            // Tareas muestran "Entregar en plataforma"; lo demás, su horario
            tarjeta.findViewById<TextView>(R.id.tvSubtituloEvento).text =
                if (evento.tipo == TipoEvento.TAREA) evento.detalle else evento.rangoHoras()

            tarjeta.setOnClickListener {
                Toast.makeText(this, evento.titulo, Toast.LENGTH_SHORT).show()
            }
            contenedorEventos.addView(tarjeta)
        }
    }
}
