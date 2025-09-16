package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Estudiante(
    val id: Long? = null,
    val registro: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)
