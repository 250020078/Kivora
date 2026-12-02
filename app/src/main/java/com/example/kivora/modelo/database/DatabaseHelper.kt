package com.example.kivora.modelo.database

/*
 * MODELO — DatabaseHelper.kt
 * Conexión única con la base de datos SQLite de Kivora ("kivora.db").
 *
 * Uso desde cualquier DAO:
 *     val db = DatabaseHelper.getInstance(context).writableDatabase
 *
 * Es un Singleton: toda la app comparte una sola conexión, así no hay
 * bloqueos entre pantallas. No llames db.close() en los DAO.
 */

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        const val NOMBRE_BD = "kivora.db"

        // Súbelo en 1 cada vez que cambies una tabla, para que se recree
        const val VERSION_BD = 1

        // ---------- Tabla usuario ----------
        const val T_USUARIO = "usuario"
        const val U_ID = "id"
        const val U_NOMBRE = "nombre"
        const val U_CORREO = "correo"
        const val U_CONTRASENA = "contrasena"      // se guarda con hash SHA-256

        // ---------- Tabla evento ----------
        const val T_EVENTO = "evento"
        const val E_ID = "id"
        const val E_USUARIO_ID = "usuario_id"
        const val E_TITULO = "titulo"
        const val E_DETALLE = "detalle"
        const val E_FECHA = "fecha"                // "2026-12-01"
        const val E_INICIO = "inicio"              // "08:00"
        const val E_FIN = "fin"                    // "10:00" o NULL (tareas)
        const val E_TIPO = "tipo"                  // CLASE / TAREA / ACTIVIDAD
        const val E_COLOR = "color"                // nombre del color: "kivora_rosa"

        // ---------- Tabla nota ----------
        const val T_NOTA = "nota"
        const val N_ID = "id"
        const val N_USUARIO_ID = "usuario_id"
        const val N_TITULO = "titulo"
        const val N_CONTENIDO = "contenido"
        const val N_FECHA_CREACION = "fecha_creacion"          // milisegundos
        const val N_FECHA_MODIFICACION = "fecha_modificacion"  // milisegundos

        // ---------- Tabla horario ----------
        const val T_HORARIO = "horario"
        const val H_ID = "id"
        const val H_USUARIO_ID = "usuario_id"
        const val H_MATERIA_ID = "materia_id"
        const val H_DIA_SEMANA = "dia_semana"      // 1 = lunes ... 7 = domingo
        const val H_HORA_INICIO = "hora_inicio"
        const val H_HORA_FIN = "hora_fin"
        const val H_AULA = "aula"

        @Volatile
        private var instancia: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper =
            instancia ?: synchronized(this) {
                // applicationContext evita fugas de memoria de las Activities
                instancia ?: DatabaseHelper(context.applicationContext).also { instancia = it }
            }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // SQLite trae las llaves foráneas apagadas; las encendemos
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_USUARIO (
                $U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $U_NOMBRE TEXT NOT NULL,
                $U_CORREO TEXT NOT NULL UNIQUE,
                $U_CONTRASENA TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $T_EVENTO (
                $E_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $E_USUARIO_ID INTEGER NOT NULL,
                $E_TITULO TEXT NOT NULL,
                $E_DETALLE TEXT NOT NULL DEFAULT '',
                $E_FECHA TEXT NOT NULL,
                $E_INICIO TEXT NOT NULL,
                $E_FIN TEXT,
                $E_TIPO TEXT NOT NULL,
                $E_COLOR TEXT NOT NULL,
                FOREIGN KEY($E_USUARIO_ID) REFERENCES $T_USUARIO($U_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_evento_fecha ON $T_EVENTO($E_USUARIO_ID, $E_FECHA)")

        db.execSQL(
            """
            CREATE TABLE $T_NOTA (
                $N_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $N_USUARIO_ID INTEGER NOT NULL,
                $N_TITULO TEXT NOT NULL,
                $N_CONTENIDO TEXT NOT NULL DEFAULT '',
                $N_FECHA_CREACION INTEGER NOT NULL,
                $N_FECHA_MODIFICACION INTEGER NOT NULL,
                FOREIGN KEY($N_USUARIO_ID) REFERENCES $T_USUARIO($U_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $T_HORARIO (
                $H_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $H_USUARIO_ID INTEGER NOT NULL,
                $H_MATERIA_ID INTEGER NOT NULL,
                $H_DIA_SEMANA INTEGER NOT NULL CHECK($H_DIA_SEMANA BETWEEN 1 AND 7),
                $H_HORA_INICIO TEXT NOT NULL,
                $H_HORA_FIN TEXT NOT NULL,
                $H_AULA TEXT,
                FOREIGN KEY($H_USUARIO_ID) REFERENCES $T_USUARIO($U_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Etapa de desarrollo: se borra y se vuelve a crear todo.
        // Cuando la app ya tenga usuarios reales, cambia esto por ALTER TABLE.
        db.execSQL("DROP TABLE IF EXISTS $T_HORARIO")
        db.execSQL("DROP TABLE IF EXISTS $T_NOTA")
        db.execSQL("DROP TABLE IF EXISTS $T_EVENTO")
        db.execSQL("DROP TABLE IF EXISTS $T_USUARIO")
        onCreate(db)
    }
}
