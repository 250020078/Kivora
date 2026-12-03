package com.example.kivora.modelo

/*
 * MODELO — Tablas.kt
 * Define TODAS las tablas de la base de datos SQLite de Kivora:
 * su nombre, sus campos (columnas) y la sentencia CREATE TABLE.
 *
 * DatabaseHelper (modelo/database/databaseHelper.kt) usa estas
 * definiciones para crear la base de datos, y los Repositorios las usan
 * para leer y guardar los datos. Así los nombres de las columnas se
 * escriben en un solo lugar.
 *
 * Formatos que se guardan como TEXT:
 *   - Fechas:       "2026-12-03"         (LocalDate.toString)
 *   - Horas:        "08:00"              (HH:mm)
 *   - Fecha y hora: "2026-12-03T08:45:00" (yyyy-MM-dd'T'HH:mm:ss)
 *   Con estos formatos SQLite puede ordenar y comparar como texto.
 *
 * Booleanos se guardan como INTEGER: 0 = false, 1 = true.
 *
 * Colores: NO se guarda el número de R.color (cambia cada vez que se
 * compila la app); se guarda el NOMBRE del color ("kivora_azul") y se
 * convierte con el objeto Colores de abajo.
 */

import androidx.annotation.ColorRes
import com.example.kivora.R

object Tablas {

    // ------------------------------------------------------------------------
    // USUARIOS — cuentas creadas en la pantalla de Registro
    // ------------------------------------------------------------------------
    object Usuarios {
        const val TABLA = "usuarios"
        const val ID = "id"
        const val NOMBRE = "nombre"
        const val CORREO = "correo"                   // único, se guarda en minúsculas
        const val CONTRASENA_HASH = "contrasena_hash" // la contraseña NUNCA se guarda tal cual
        const val SAL = "sal"                         // valor aleatorio para el hash
        const val FECHA_REGISTRO = "fecha_registro"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID              INTEGER PRIMARY KEY AUTOINCREMENT,
                $NOMBRE          TEXT    NOT NULL,
                $CORREO          TEXT    NOT NULL UNIQUE,
                $CONTRASENA_HASH TEXT    NOT NULL,
                $SAL             TEXT    NOT NULL,
                $FECHA_REGISTRO  TEXT    NOT NULL
            )"""
    }

    // ------------------------------------------------------------------------
    // TAREAS — pantalla de Tareas (y aparecen en el calendario)
    // ------------------------------------------------------------------------
    object Tareas {
        const val TABLA = "tareas"
        const val ID = "id"
        const val TITULO = "titulo"
        const val MATERIA = "materia"
        const val FECHA_ENTREGA = "fecha_entrega"
        const val HORA_ENTREGA = "hora_entrega"
        const val COMPLETADA = "completada"
        const val COLOR = "color"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID            INTEGER PRIMARY KEY AUTOINCREMENT,
                $TITULO        TEXT    NOT NULL,
                $MATERIA       TEXT    NOT NULL,
                $FECHA_ENTREGA TEXT    NOT NULL,
                $HORA_ENTREGA  TEXT    NOT NULL,
                $COMPLETADA    INTEGER NOT NULL DEFAULT 0 CHECK ($COMPLETADA IN (0, 1)),
                $COLOR         TEXT    NOT NULL
            )"""

        const val INDICE = "CREATE INDEX idx_tareas_fecha ON $TABLA ($FECHA_ENTREGA)"
    }

    // ------------------------------------------------------------------------
    // METAS — pantalla de Metas
    // ------------------------------------------------------------------------
    object Metas {
        const val TABLA = "metas"
        const val ID = "id"
        const val TITULO = "titulo"
        const val DESCRIPCION = "descripcion"
        const val FECHA_LIMITE = "fecha_limite" // NULL = sin fecha límite
        const val PROGRESO = "progreso"         // 0 a 100
        const val COLOR = "color"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $TITULO       TEXT    NOT NULL,
                $DESCRIPCION  TEXT    NOT NULL DEFAULT '',
                $FECHA_LIMITE TEXT,
                $PROGRESO     INTEGER NOT NULL DEFAULT 0 CHECK ($PROGRESO BETWEEN 0 AND 100),
                $COLOR        TEXT    NOT NULL
            )"""
    }

    // ------------------------------------------------------------------------
    // NOTAS — pantalla de Notas
    // ------------------------------------------------------------------------
    object Notas {
        const val TABLA = "notas"
        const val ID = "id"
        const val TITULO = "titulo"
        const val CONTENIDO = "contenido"
        const val FECHA_CREACION = "fecha_creacion"
        const val FECHA_MODIFICACION = "fecha_modificacion"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID                 INTEGER PRIMARY KEY AUTOINCREMENT,
                $TITULO             TEXT NOT NULL,
                $CONTENIDO          TEXT NOT NULL,
                $FECHA_CREACION     TEXT NOT NULL,
                $FECHA_MODIFICACION TEXT NOT NULL
            )"""
    }

    // ------------------------------------------------------------------------
    // HORARIO — clases y actividades fijas que se repiten cada semana
    // (lo que antes estaba escrito a mano en RepositorioEventos)
    // ------------------------------------------------------------------------
    object Horario {
        const val TABLA = "horario"
        const val ID = "id"
        const val DIA_SEMANA = "dia_semana"   // 1 = lunes ... 7 = domingo (DayOfWeek.value)
        const val TITULO = "titulo"
        const val DETALLE = "detalle"         // aula, lugar...
        const val HORA_INICIO = "hora_inicio"
        const val HORA_FIN = "hora_fin"       // NULL si no tiene hora de fin
        const val TIPO = "tipo"               // CLASE, TAREA o ACTIVIDAD (TipoEvento)
        const val COLOR = "color"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID          INTEGER PRIMARY KEY AUTOINCREMENT,
                $DIA_SEMANA  INTEGER NOT NULL CHECK ($DIA_SEMANA BETWEEN 1 AND 7),
                $TITULO      TEXT    NOT NULL,
                $DETALLE     TEXT    NOT NULL DEFAULT '',
                $HORA_INICIO TEXT    NOT NULL,
                $HORA_FIN    TEXT,
                $TIPO        TEXT    NOT NULL,
                $COLOR       TEXT    NOT NULL
            )"""

        const val INDICE = "CREATE INDEX idx_horario_dia ON $TABLA ($DIA_SEMANA)"
    }

    // ------------------------------------------------------------------------
    // EVENTOS — los que registra el usuario con el botón "+" del calendario (CU-06)
    // ------------------------------------------------------------------------
    object Eventos {
        const val TABLA = "eventos"
        const val ID = "id"
        const val TITULO = "titulo"
        const val DETALLE = "detalle"
        const val FECHA = "fecha"
        const val HORA_INICIO = "hora_inicio"
        const val HORA_FIN = "hora_fin"
        const val TIPO = "tipo"
        const val COLOR = "color"
        const val RECORDATORIO = "recordatorio" // 1 = avisar antes del evento

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $TITULO       TEXT    NOT NULL,
                $DETALLE      TEXT    NOT NULL DEFAULT '',
                $FECHA        TEXT    NOT NULL,
                $HORA_INICIO  TEXT    NOT NULL,
                $HORA_FIN     TEXT,
                $TIPO         TEXT    NOT NULL,
                $COLOR        TEXT    NOT NULL,
                $RECORDATORIO INTEGER NOT NULL DEFAULT 0 CHECK ($RECORDATORIO IN (0, 1))
            )"""

        const val INDICE = "CREATE INDEX idx_eventos_fecha ON $TABLA ($FECHA)"
    }

    // ------------------------------------------------------------------------
    // RECORDATORIOS — avisos programados (ServicioRecordatorio).
    // Si se borra el evento, su recordatorio se borra solo (ON DELETE CASCADE).
    // ------------------------------------------------------------------------
    object Recordatorios {
        const val TABLA = "recordatorios"
        const val ID = "id"
        const val EVENTO_ID = "evento_id"
        const val MOMENTO = "momento" // cuándo avisar: "2026-12-03T08:45:00"

        const val CREAR = """
            CREATE TABLE $TABLA (
                $ID        INTEGER PRIMARY KEY AUTOINCREMENT,
                $EVENTO_ID INTEGER NOT NULL
                           REFERENCES ${Eventos.TABLA}(${Eventos.ID}) ON DELETE CASCADE,
                $MOMENTO   TEXT    NOT NULL
            )"""
    }

    /** Sentencias para crear todo, en orden (las tablas referenciadas van primero). */
    val CREAR_TODO = listOf(
        Usuarios.CREAR,
        Tareas.CREAR, Tareas.INDICE,
        Metas.CREAR,
        Notas.CREAR,
        Horario.CREAR, Horario.INDICE,
        Eventos.CREAR, Eventos.INDICE,
        Recordatorios.CREAR
    )

    /** Tablas en orden inverso para borrarlas (primero las que dependen de otras). */
    val TODAS_LAS_TABLAS = listOf(
        Recordatorios.TABLA, Eventos.TABLA, Horario.TABLA,
        Notas.TABLA, Metas.TABLA, Tareas.TABLA, Usuarios.TABLA
    )
}

/**
 * Convierte entre el nombre del color que se guarda en la base de datos
 * ("kivora_azul") y el recurso R.color que usan las pantallas.
 */
object Colores {

    private val porNombre: Map<String, Int> = mapOf(
        "kivora_salvia" to R.color.kivora_salvia,
        "kivora_rosa" to R.color.kivora_rosa,
        "kivora_azul" to R.color.kivora_azul,
        "kivora_durazno" to R.color.kivora_durazno,
        "kivora_arena" to R.color.kivora_arena,
        "kivora_lavanda" to R.color.kivora_lavanda
    )

    /** Colores que se van asignando a las metas y materias nuevas. */
    val PALETA: List<String> = porNombre.keys.toList()

    /** "kivora_azul" → R.color.kivora_azul (si no se conoce, salvia). */
    @ColorRes
    fun aRecurso(nombre: String): Int = porNombre[nombre] ?: R.color.kivora_salvia

    /** R.color.kivora_azul → "kivora_azul" */
    fun aNombre(@ColorRes recurso: Int): String =
        porNombre.entries.firstOrNull { it.value == recurso }?.key ?: "kivora_salvia"
}
