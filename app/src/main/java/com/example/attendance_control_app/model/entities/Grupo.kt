package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Grupo(
    val id: Long? = null,
    val nombre: String,
    val turno: String = "MAÑANA", // MAÑANA, TARDE, NOCHE
    @SerialName("hora_inicio")
    val horaInicio: String, // HH:mm:ss
    @SerialName("hora_fin")
    val horaFin: String,    // HH:mm:ss
    val dia: String,        // p.ej. "LUNES"
    @SerialName("docente_id")
    val docenteId: Long,
    @SerialName("materia_id")
    val materiaId: Long
)
