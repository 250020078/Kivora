package com.example.kivora.modelo.database

/*
 * MODELO / DATABASE — databaseHelper.kt
 * Conexión con la base de datos SQLite de Kivora ("kivora.db").
 *
 *  - SQLiteOpenHelper (viene incluido en Android, no necesita librerías)
 *    crea el archivo de la base de datos la primera vez que se usa.
 *  - onCreate(): crea las tablas definidas en modelo/Tablas.kt y
 *    guarda unos datos de ejemplo para que las pantallas no salgan vacías.
 *  - onUpgrade(): si sube VERSION_BD, borra y vuelve a crear las tablas.
 *
 * Se usa UNA sola conexión para toda la app (patrón Singleton):
 *   1. KivoraApp llama DatabaseHelper.iniciar(context) al abrir la app.
 *   2. Los repositorios usan DatabaseHelper.bd para leer y escribir.
 */

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.kivora.modelo.Tablas
import com.example.kivora.modelo.TipoEvento
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        const val NOMBRE_BD = "kivora.db"
        // Súbela (2, 3, ...) cada vez que cambies las tablas en Tablas.kt
        const val VERSION_BD = 1

        @Volatile
        private var instancia: DatabaseHelper? = null

        /** Abre (o crea) la conexión. Se llama una vez desde KivoraApp. */
        fun iniciar(context: Context): DatabaseHelper =
            instancia ?: synchronized(this) {
                instancia ?: DatabaseHelper(context).also { instancia = it }
            }

        /**
         * La base de datos lista para leer y escribir.
         * SQLiteOpenHelper la guarda abierta, así que pedirla varias veces no cuesta.
         */
        val bd: SQLiteDatabase
            get() = (instancia
                ?: error("La base de datos no está iniciada: falta DatabaseHelper.iniciar(context) en KivoraApp"))
                .writableDatabase
    }

    // Activa las llaves foráneas (por defecto SQLite las ignora)
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // Solo se ejecuta la PRIMERA vez (cuando todavía no existe kivora.db)
    override fun onCreate(db: SQLiteDatabase) {
        Tablas.CREAR_TODO.forEach { db.execSQL(it) }
        insertarDatosDeEjemplo(db)
    }

    // Se ejecuta cuando VERSION_BD es mayor que la versión guardada en el teléfono
    override fun onUpgrade(db: SQLiteDatabase, versionAnterior: Int, versionNueva: Int) {
        Tablas.TODAS_LAS_TABLAS.forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }

    // ------------------------------------------------------------------------
    // Datos de ejemplo (los mismos que antes estaban en los repositorios).
    // OJO: aquí se usa el "db" que recibe onCreate, NO DatabaseHelper.bd,
    // porque la base todavía se está creando.
    // ------------------------------------------------------------------------
    private fun insertarDatosDeEjemplo(db: SQLiteDatabase) {
        val hoy = LocalDate.now()
        val ahora = LocalDateTime.now()

        // ---------- Horario semanal ----------
        fun clase(dia: DayOfWeek, titulo: String, detalle: String, inicio: String, fin: String?,
                  tipo: TipoEvento, color: String) {
            db.insert(Tablas.Horario.TABLA, null, ContentValues().apply {
                put(Tablas.Horario.DIA_SEMANA, dia.value)
                put(Tablas.Horario.TITULO, titulo)
                put(Tablas.Horario.DETALLE, detalle)
                put(Tablas.Horario.HORA_INICIO, inicio)
                put(Tablas.Horario.HORA_FIN, fin)
                put(Tablas.Horario.TIPO, tipo.name)
                put(Tablas.Horario.COLOR, color)
            })
        }
        val c = TipoEvento.CLASE
        val a = TipoEvento.ACTIVIDAD
        clase(DayOfWeek.MONDAY, "Psicología", "Aula 204", "08:00", "10:00", c, "kivora_rosa")
        clase(DayOfWeek.MONDAY, "Taller de TI", "Laboratorio 3", "11:00", "13:00", c, "kivora_azul")
        clase(DayOfWeek.MONDAY, "Karate", "Dojo", "16:00", "17:00", a, "kivora_durazno")
        clase(DayOfWeek.TUESDAY, "Psicología", "Aula 204", "08:00", "10:00", c, "kivora_rosa")
        clase(DayOfWeek.TUESDAY, "Descanso / Comer", "", "14:40", "16:00", a, "kivora_arena")
        clase(DayOfWeek.TUESDAY, "Apoyo a niños (Karate)", "Dojo", "17:00", "18:00", a, "kivora_lavanda")
        clase(DayOfWeek.WEDNESDAY, "Programación", "Aula 105", "09:00", "11:00", c, "kivora_azul")
        clase(DayOfWeek.WEDNESDAY, "Karate", "Dojo", "16:00", "17:00", a, "kivora_durazno")
        clase(DayOfWeek.WEDNESDAY, "Entrenamiento personal", "Gimnasio", "18:00", "20:00", a, "kivora_arena")
        clase(DayOfWeek.THURSDAY, "Taller de TI", "Laboratorio 3", "11:00", "13:00", c, "kivora_azul")
        clase(DayOfWeek.FRIDAY, "Psicología", "Aula 204", "08:00", "10:00", c, "kivora_rosa")
        clase(DayOfWeek.FRIDAY, "Entrenamiento de Karate", "Dojo", "18:00", "20:00", a, "kivora_durazno")
        clase(DayOfWeek.SATURDAY, "Clase de Psicología", "Aula 204", "08:00", "10:00", c, "kivora_rosa")
        clase(DayOfWeek.SATURDAY, "Entrenamiento de Karate", "Dojo", "18:00", "20:00", a, "kivora_durazno")
        // Domingo sin eventos: así también se prueba el "estado vacío"

        // ---------- Tareas ----------
        fun tarea(titulo: String, materia: String, fecha: LocalDate, hora: LocalTime,
                  color: String, completada: Boolean = false) {
            db.insert(Tablas.Tareas.TABLA, null, ContentValues().apply {
                put(Tablas.Tareas.TITULO, titulo)
                put(Tablas.Tareas.MATERIA, materia)
                put(Tablas.Tareas.FECHA_ENTREGA, fecha.aTextoBD())
                put(Tablas.Tareas.HORA_ENTREGA, hora.aTextoBD())
                put(Tablas.Tareas.COMPLETADA, completada.aEnteroBD())
                put(Tablas.Tareas.COLOR, color)
            })
        }
        tarea("Tarea de Programación", "Programación", hoy, LocalTime.of(23, 59), "kivora_azul")
        tarea("Ensayo sobre la memoria", "Psicología", hoy.plusDays(1), LocalTime.of(12, 0), "kivora_rosa")
        tarea("Diagrama de clases Kivora", "Taller de TI", hoy.plusDays(3), LocalTime.of(23, 59), "kivora_salvia")
        tarea("Práctica de arreglos", "Programación", hoy.plusDays(6), LocalTime.of(18, 0), "kivora_azul")
        tarea("Lectura capítulo 4", "Psicología", hoy.minusDays(2), LocalTime.of(20, 0), "kivora_rosa", completada = true)
        tarea("Investigación de redes", "Taller de TI", hoy.minusDays(1), LocalTime.of(23, 59), "kivora_salvia")

        // ---------- Metas ----------
        fun meta(titulo: String, descripcion: String, fecha: LocalDate?, progreso: Int, color: String) {
            db.insert(Tablas.Metas.TABLA, null, ContentValues().apply {
                put(Tablas.Metas.TITULO, titulo)
                put(Tablas.Metas.DESCRIPCION, descripcion)
                put(Tablas.Metas.FECHA_LIMITE, fecha?.aTextoBD())
                put(Tablas.Metas.PROGRESO, progreso)
                put(Tablas.Metas.COLOR, color)
            })
        }
        meta("Aprobar Programación móvil", "Entregar todos los avances de Kivora", hoy.plusWeeks(4), 40, "kivora_salvia")
        meta("Leer 2 libros este mes", "", hoy.plusDays(20), 50, "kivora_rosa")
        meta("Entrenar karate 3 veces por semana", "Lunes, miércoles y viernes", null, 100, "kivora_azul")

        // ---------- Notas ----------
        fun nota(titulo: String, contenido: String, fecha: LocalDateTime) {
            db.insert(Tablas.Notas.TABLA, null, ContentValues().apply {
                put(Tablas.Notas.TITULO, titulo)
                put(Tablas.Notas.CONTENIDO, contenido)
                put(Tablas.Notas.FECHA_CREACION, fecha.aTextoBD())
                put(Tablas.Notas.FECHA_MODIFICACION, fecha.aTextoBD())
            })
        }
        nota("Patrón MVC",
            "Modelo: datos. Vista: layouts XML. Controlador: Activities que conectan ambos.",
            ahora.minusDays(2))
        nota("Comandos de Git",
            "git checkout -b rama · git add . · git commit -m \"mensaje\" · git push origin rama",
            ahora.minusDays(1))
        nota("Ideas para el ensayo", "Memoria a corto plazo vs. largo plazo. Buscar 2 autores.", ahora)
    }
}

// ============================================================================
// Conversiones entre los tipos de Kotlin y lo que se guarda en SQLite.
// Las usan DatabaseHelper y los repositorios.
// ============================================================================

private val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val FORMATO_FECHA_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

fun LocalDate.aTextoBD(): String = toString()                         // "2026-12-03"
fun LocalTime.aTextoBD(): String = format(FORMATO_HORA)               // "08:00"
fun LocalDateTime.aTextoBD(): String = format(FORMATO_FECHA_HORA)     // "2026-12-03T08:45:00"
fun Boolean.aEnteroBD(): Int = if (this) 1 else 0

fun String.aFecha(): LocalDate = LocalDate.parse(this)
fun String.aHora(): LocalTime = LocalTime.parse(this)
fun String.aFechaHora(): LocalDateTime = LocalDateTime.parse(this)

// Lectura de columnas de un Cursor por NOMBRE (no por número)
fun Cursor.texto(columna: String): String = getString(getColumnIndexOrThrow(columna))
fun Cursor.textoONulo(columna: String): String? =
    getColumnIndexOrThrow(columna).let { if (isNull(it)) null else getString(it) }
fun Cursor.entero(columna: String): Int = getInt(getColumnIndexOrThrow(columna))
fun Cursor.largo(columna: String): Long = getLong(getColumnIndexOrThrow(columna))
fun Cursor.booleano(columna: String): Boolean = entero(columna) == 1

/** Recorre todas las filas del cursor, las convierte con [leer] y lo cierra. */
inline fun <T> Cursor.aLista(leer: (Cursor) -> T): List<T> = use {
    buildList { while (moveToNext()) add(leer(this@aLista)) }
}
