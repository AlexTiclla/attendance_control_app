package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando la ausencia está justificada.
 *
 * Este estado se asigna cuando el estudiante envía una justificación
 * válida (foto + descripción del motivo).
 *
 * Transiciones permitidas: NINGUNA
 * Una vez marcado como JUSTIFICADO, no se puede cambiar de estado.
 * Solo se puede llegar a este estado desde AUSENTE.
 */
class EstadoJustificado : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia marcada como justificada",
            estadoResultante = this
        )
    }

    override fun presentarseATiempo(contexto: ContextoAsistencia): ResultadoManejo {
        // el docente le puede marcar como presente.
        // Aqui deberia haber codigo ya que el docente puede marcar como presente.
        return ResultadoManejo(
            exitoso = true,
            mensaje = "El docente ha validado la justificacion y ha marcado como presente",
            estadoResultante = this
        )
    }

    override fun presentarseTarde(contexto: ContextoAsistencia): ResultadoManejo {
        // Ya está justificado, no puede presentarse
        // no deberia haber nada de codigo aqui, ya que el estudiante no puede presentarse tarde si ya esta justificado.
        throw UnsupportedOperationException("No se puede presentarse tarde desde justificado")
    }

    override fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo {
        // Ya está justificado
        // no deberia haber nada de codigo aqui, ya que el estudiante no puede justificarse nuevamente.
        throw UnsupportedOperationException("No se puede justificar desde justificado")
    }

   
    override fun convertirEnAusente(): ResultadoManejo {
        // Desde justificado se puede convertir en ausente. El docente decide si la justificacion es valida o no
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Justificación convertida en ausente",
            estadoResultante = EstadoAusente()
        )
    }

    override fun obtenerDescripcion(): String = "Justificado"

    override fun obtenerColor(): String = "#2196F3" // Azul

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // NO se permite ninguna transición desde Justificado,
        // deberia poderser transicionar a Presente o Ausente. Acualmente el docente decide
        // si la justificacion es valida y convierte el estado a Presente o Ausente.
        // PUEDE TRANSICIONAR A PRESENTE O AUSENTE
        return nuevoEstado is EstadoPresente || nuevoEstado is EstadoAusente
    }

    override fun calcularPuntaje(): Double = 0.5

    override fun obtenerTipo(): TipoEstadoAsistencia = TipoEstadoAsistencia.JUSTIFICADO

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EstadoJustificado) return false
        return true
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }

    override fun toString(): String = "EstadoJustificado(descripcion=${obtenerDescripcion()})"
}
