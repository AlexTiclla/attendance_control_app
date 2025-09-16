package com.example.attendance_control_app.model.dto

import com.example.attendance_control_app.model.entities.Usuario

data class ResultadoAutenticacion(
    val exitoso: Boolean,
    val usuario: Usuario?,
    val tipoUsuario: String?, // "ESTUDIANTE" o "DOCENTE"
    val idTipoUsuario: Long?, // ID del estudiante o docente específico
    val mensaje: String?
)
