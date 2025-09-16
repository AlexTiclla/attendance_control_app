package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable

@Serializable
data class Materia(
    val id: Long? = null,
    val sigla: String,
    val nombre: String
)
