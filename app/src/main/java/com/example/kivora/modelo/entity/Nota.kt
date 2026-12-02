package com.example.kivora.modelo.entity

// Representa un registro de la tabla de notas
data class Nota(
    val id: Int = 0,                // ID autoincremental de la nota
    val titulo: String,             // Título de la nota
    val contenido: String,          // Texto de la nota
    val fechaCreacion: Long,        // Fecha de creación en milisegundos
    val fechaModificacion: Long     // Fecha de la última edición en milisegundos
)