package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class DetalleLista(
    val id: Long? = null,
    val presente: Boolean,
    val lugar: String,
    @SerialName("hora_escaneada")
    val horaEscaneada: String, // YYYY-MM-DDTHH:mm:ss
    @SerialName("estudiante_id")
    val estudianteId: Long,
    @SerialName("lista_asistencia_id")
    val listaAsistenciaId: Long
)
