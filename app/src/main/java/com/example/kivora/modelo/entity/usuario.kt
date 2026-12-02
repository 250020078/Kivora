package com.example.kivora.modelo.entity

// Representa un registro de la tabla de usuarios
data class usuario(
    val id: Int = 0,            // ID autoincremental del usuario
    val nombre: String,         // Nombre que se muestra en el saludo
    val correo: String,         // Correo para iniciar sesión (único)
    val contrasena: String      // Contraseña (guárdala con hash, no en texto plano)
)