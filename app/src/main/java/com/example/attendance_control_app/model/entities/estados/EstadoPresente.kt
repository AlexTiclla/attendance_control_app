package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*
import java.time.Duration

/**
 * Representa el estado cuando el estudiante llega a tiempo.
 *
 * Este estado se asigna cuando el estudiante registra su asistencia
 * dentro del margen de tiempo permitido (por defecto, 15 minutos después
 * del inicio de la clase).
 *
 * Transiciones permitidas: NINGUNA
 * Una vez marcado como PRESENTE, no se puede cambiar de estado.
 * Solo se puede llegar a este estado desde AUSENTE.
 */
class EstadoPresente : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        // Calcular minutos de retraso desde el inicio de la clase
        val minutosRetraso = Duration.between(
            contexto.horaInicio,
            contexto.horaRegistro
        ).toMinutes()

        return when {
            // Si está dentro del margen de tolerancia, marca como presente
            minutosRetraso <= contexto.margenTarde -> {
                ResultadoManejo(
                    exitoso = true,
                    mensaje = "Asistencia registrada - Presente",
                    estadoResultante = this
                )
            }
            // Si excede el margen, transiciona automáticamente a TARDE
            else -> {
                ResultadoManejo(
                    exitoso = true,
                    mensaje = "Asistencia registrada - Llegada tarde ($minutosRetraso min de retraso)",
                    estadoResultante = EstadoTarde()
                )
            }
        }
    }

    override fun presentarseATiempo(contexto: ContextoAsistencia): ResultadoManejo {
        // Ya está presente, no puede volver a presentarse
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede presentarse a tiempo desde presente")
    }

    override fun presentarseTarde(contexto: ContextoAsistencia): ResultadoManejo {
        // Ya está presente, no puede cambiar a tarde
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede presentarse tarde desde presente")
    }

    override fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo {
        // Ya está presente, no necesita justificación
        // NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede justificar desde presente")
    }

    override fun convertirEnAusente(): ResultadoManejo {
        // No se puede convertir en ausente desde presente, NO DEBERIA HABER NADA DE CODIGO AQUI
        throw UnsupportedOperationException("No se puede convertir en ausente desde presente")
    }

    override fun obtenerDescripcion(): String = "Presente"

    override fun obtenerColor(): String = "#4CAF50" // Verde

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // NO se permite ninguna transición desde Presente
        return false
    }

    override fun calcularPuntaje(): Double = 1.0

    override fun obtenerTipo(): TipoEstadoAsistencia = TipoEstadoAsistencia.PRESENTE

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EstadoPresente) return false
        return true
    }

    override fun hashCode(): Int {
        return javaClass.hashCode()
    }

    override fun toString(): String = "EstadoPresente(descripcion=${obtenerDescripcion()})"
}
