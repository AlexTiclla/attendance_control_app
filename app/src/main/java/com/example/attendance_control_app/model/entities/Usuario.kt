package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: Long? = null,
    val contrasena: String,
    val nombre: String,
    val apellido: String,
    val telefono: String? = null,
    val correo: String? = null,
    val descripcion: String? = null
)
