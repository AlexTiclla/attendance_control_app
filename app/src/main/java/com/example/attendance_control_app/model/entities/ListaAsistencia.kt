package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ListaAsistencia(
    val id: Long? = null,
    val fecha: String,       // YYYY-MM-DD
    @SerialName("hora_inicio")
    val horaInicio: String,  // HH:mm:ss
    @SerialName("hora_fin")
    val horaFin: String,     // HH:mm:ss
    @SerialName("cantidad_asistencia")
    val cantidadAsistencia: Int,
    @SerialName("url_qr")
    val urlQr: String,
    @SerialName("grupo_id")
    val grupoId: Long,
    @SerialName("codigo_asistencia")
    val codigoAsistencia: String? = null,  // Código opcional para registro manual
    @SerialName("estado")
    val estado: EstadoLista = EstadoLista.PROGRESO
)

@Serializable
enum class EstadoLista(val valor: String) {
    @SerialName("progreso")
    PROGRESO("progreso"),
    @SerialName("finalizado")
    FINALIZADO("finalizado")
}