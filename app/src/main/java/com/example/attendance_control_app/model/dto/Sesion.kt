package com.example.attendance_control_app.model.dto

data class Sesion(
    val idUsuario: Long,
    val nombreUsuario: String,
    val tipoUsuario: String,
    val idTipoUsuario: Long,
    val fechaInicio: String
)
