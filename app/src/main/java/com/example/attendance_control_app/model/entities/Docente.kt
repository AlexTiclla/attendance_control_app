package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Docente(
    val id: Long? = null,
    @SerialName("codigo_docente")
    val codigoDocente: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)
