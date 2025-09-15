package com.example.attendance_control_app.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

// Entidades del dominio siguiendo la estructura de la base de datos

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

@Serializable
data class Materia(
    val id: Long? = null,
    val sigla: String,
    val nombre: String
)

@Serializable
data class Docente(
    val id: Long? = null,
    @SerialName("codigo_docente")
    val codigoDocente: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)

@Serializable
data class Estudiante(
    val id: Long? = null,
    val registro: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)

@Serializable
data class Grupo(
    val id: Long? = null,
    val nombre: String,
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
    val grupoId: Long
)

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

// DTOs para manejo de datos específicos de autenticación

data class ResultadoAutenticacion(
    val exitoso: Boolean,
    val usuario: Usuario?,
    val tipoUsuario: String?, // "ESTUDIANTE" o "DOCENTE"
    val idTipoUsuario: Long?, // ID del estudiante o docente específico
    val mensaje: String?
)

data class Sesion(
    val idUsuario: Long,
    val nombreUsuario: String,
    val tipoUsuario: String,
    val idTipoUsuario: Long,
    val fechaInicio: String
)