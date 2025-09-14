package com.example.attendance_control_app.model

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: Long?,
    val contrasena: String,
    val nombre: String,
    val apellido: String,
    val telefono: String?,
    val correo: String?,
    val descripcion: String?
)

data class Materia(
    val id: Long?,
    val sigla: String,
    val nombre: String
)

data class Docente(
    val id: Long?,
    val codigoDocente: String,
    val usuarioId: Long
)

data class Grupo(
    val id: Long?,
    val nombre: String,
    val horaInicio: String, // HH:mm:ss
    val horaFin: String,    // HH:mm:ss
    val dia: String,        // p.ej. "LUNES"
    val docenteId: Long,
    val materiaId: Long
)

data class ListaAsistencia(
    val id: Long?,
    val fecha: String,       // YYYY-MM-DD
    val horaInicio: String,  // HH:mm:ss
    val horaFin: String,     // HH:mm:ss
    val cantidadAsistencia: Int,
    val urlQr: String,
    val grupoId: Long
)

data class Estudiante(
    val id: Long?,
    val registro: String,
    val usuarioId: Long
)

data class DetalleLista(
    val id: Long?,
    val presente: Boolean,
    val lugar: String,
    val horaEscaneada: String, // YYYY-MM-DDTHH:mm:ss
    val estudianteId: Long,
    val listaAsistenciaId: Long
)