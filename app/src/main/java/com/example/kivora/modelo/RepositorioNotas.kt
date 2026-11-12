package com.example.kivora.modelo

/*
 * MODELO — RepositorioNotas.kt
 * Guarda TODAS las notas registradas. Viven en memoria
 * (se reinician al cerrar la app), igual que las tareas y las metas.
 */

import java.time.LocalDateTime

object RepositorioNotas {

    private val notas = mutableListOf<Nota>()
    private var siguienteId = 1

    init {
        // Notas de ejemplo para que la pantalla no aparezca vacía
        val ahora = LocalDateTime.now()
        agregar(
            "Patrón MVC",
            "Modelo: datos. Vista: layouts XML. Controlador: Activities que conectan ambos.",
            ahora.minusDays(2)
        )
        agregar(
            "Comandos de Git",
            "git checkout -b rama · git add . · git commit -m \"mensaje\" · git push origin rama",
            ahora.minusDays(1)
        )
        agregar("Ideas para el ensayo", "Memoria a corto plazo vs. largo plazo. Buscar 2 autores.", ahora)
    }

    /** Todas las notas, la modificada más recientemente arriba. */
    fun todas(): List<Nota> = notas.sortedByDescending { it.fechaModificacion }

    /** Notas que contienen el texto en el título o en el contenido. */
    fun buscar(texto: String): List<Nota> {
        val t = texto.trim()
        return if (t.isEmpty()) todas() else todas().filter { it.contiene(t) }
    }

    fun agregar(titulo: String, contenido: String, fecha: LocalDateTime = LocalDateTime.now()): Nota {
        val nota = Nota(siguienteId++, titulo, contenido, fecha, fecha)
        notas.add(nota)
        return nota
    }

    fun editar(id: Int, titulo: String, contenido: String) {
        notas.find { it.id == id }?.apply {
            this.titulo = titulo
            this.contenido = contenido
            fechaModificacion = LocalDateTime.now()
        }
    }

    fun eliminar(id: Int) {
        notas.removeAll { it.id == id }
    }

    fun total(): Int = notas.size
}
