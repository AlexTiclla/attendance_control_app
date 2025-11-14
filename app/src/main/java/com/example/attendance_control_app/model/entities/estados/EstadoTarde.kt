package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando el estudiante llega tarde.
 *
 * Este estado se asigna cuando el estudiante registra su asistencia
 * después del margen de tiempo permitido (por defecto, más de 15 minutos
 * después del inicio de la clase).
 *
 * Transiciones permitidas: NINGUNA
 * Una vez marcado como TARDE, no se puede cambiar de estado.
 * Solo se puede llegar a este estado desde AUSENTE.
 */
class EstadoTarde : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia registrada - Llegada tarde (después de ${contexto.margenTarde} min)",
            estadoResultante = this
        )
    }

    override fun presentarseATiempo(contexto: ContextoAsistencia): ResultadoManejo {
        // Ya está marcado como tarde, no puede cambiar
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede presentarse a tiempo desde tarde")
    }

    override fun presentarseTarde(contexto: ContextoAsistencia): ResultadoManejo {
        // Ya está marcado como tarde
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede presentarse tarde desde tarde")
    }

    override fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo {
        // Ya está marcado como tarde, no puede justificar
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede justificar desde tarde")
    }

    override fun convertirEnAusente(): ResultadoManejo {
        // No se puede convertir en ausente desde tarde, NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede convertir en ausente desde tarde")
    }

    override fun obtenerDescripcion(): String = "Tarde"

    override fun obtenerColor(): String = "#FF9800" // Naranja

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // NO se permite ninguna transición desde Tarde
        return false
    }

    override fun calcularPuntaje(): Double = 0.7

    override fun obtenerTipo(): TipoEstadoAsistencia = TipoEstadoAsistencia.TARDE

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EstadoTarde) return false
        return true
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }

    override fun toString(): String = "EstadoTarde(descripcion=${obtenerDescripcion()})"
}
