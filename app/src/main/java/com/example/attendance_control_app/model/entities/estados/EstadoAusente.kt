package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando el estudiante no registra asistencia.
 *
 * Este es el estado por defecto inicial de cualquier registro de asistencia.
 * 
 * Transiciones permitidas (SIMPLIFICADAS):
 * - AUSENTE → PRESENTE (con presentarseATiempo())
 * - AUSENTE → TARDE (con presentarseTarde())
 * - AUSENTE → JUSTIFICADO (con justificarAsistencia())
 */
class EstadoAusente : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        // Si intenta registrar estando ausente, delega al estado Presente
        // que evaluará si corresponde Presente o Tarde según la hora
        return EstadoPresente().manejarRegistro(contexto)
    }

    override fun presentarseATiempo(contexto: ContextoAsistencia): ResultadoManejo {
        // Transición: AUSENTE → PRESENTE, tiene codigo, se puede ir a presente si se presenta a tiempo, asi que hay codigo aqui
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia registrada - Presente",
            estadoResultante = EstadoPresente()
        )
    }

    override fun presentarseTarde(contexto: ContextoAsistencia): ResultadoManejo {
        // Transición: AUSENTE → TARDE, se puede ir a tarde si se presenta tarde, asi que hay codigo aqui
        val minutosRetraso = java.time.Duration.between(
            contexto.horaInicio,
            contexto.horaRegistro
        ).toMinutes()
        
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia registrada - Llegada tarde ($minutosRetraso minutos de retraso)",
            estadoResultante = EstadoTarde()
        )
    }

    override fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo {
        // Transición: AUSENTE → JUSTIFICADO, se puede justificar desde ausente, asi que hay codigo aqui
       return ResultadoManejo(
            exitoso = true,
            mensaje = "Justificación enviada correctamente",
            estadoResultante = EstadoJustificado()
        )
    }
    override fun convertirEnAusente(): ResultadoManejo {
        // No se puede convertir en ausente desde ausente, NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede convertir en ausente desde ausente")
    }

    override fun obtenerDescripcion(): String = "Ausente"

    override fun obtenerColor(): String = "#F44336" // Rojo

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // Solo puede transicionar a Presente, Tarde o Justificado
        return nuevoEstado is EstadoPresente || 
               nuevoEstado is EstadoTarde || 
               nuevoEstado is EstadoJustificado
    }

    override fun calcularPuntaje(): Double = 0.0

    override fun obtenerTipo(): TipoEstadoAsistencia = TipoEstadoAsistencia.AUSENTE

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EstadoAusente) return false
        return true
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }

    override fun toString(): String = "EstadoAusente(descripcion=${obtenerDescripcion()})"
}
