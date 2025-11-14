package com.example.attendance_control_app.model.entities

import com.example.attendance_control_app.model.entities.estados.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Enum que define los tipos de operaciones que se pueden realizar sobre un estado.
 * Usado por el método request() para delegar al estado actual según el patrón State genérico.
 */
enum class TipoOperacionEstado {
    MANEJAR_REGISTRO,
    PRESENTARSE_A_TIEMPO,
    PRESENTARSE_TARDE,
    JUSTIFICAR_ASISTENCIA,
    CONVERTIR_EN_AUSENTE
}

@Serializable
data class DetalleLista(
    val id: Long? = null,

    // CAMBIO: Reemplazar campo presente por estado_asistencia
    // Valores permitidos: "presente", "ausente", "tarde", "justificado"
    @SerialName("estado_asistencia")
    val estadoAsistencia: String = TipoEstadoAsistencia.AUSENTE.valor,

    val lugar: String,
    @SerialName("hora_escaneada")
    val horaEscaneada: String, // YYYY-MM-DDTHH:mm:ss
    @SerialName("estudiante_id")
    val estudianteId: Long,
    @SerialName("lista_asistencia_id")
    val listaAsistenciaId: Long,
    
    // Campos opcionales que Supabase puede devolver automáticamente
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
) {
    /**
     * Obtiene el estado concreto según el tipo almacenado.
     * Factory method que crea la instancia correcta del estado.
     *
     * @return Instancia de EstadoAsistencia correspondiente al valor almacenado
     */
    fun obtenerEstado(): EstadoAsistencia {
        return when (estadoAsistencia) {
            TipoEstadoAsistencia.PRESENTE.valor -> EstadoPresente()
            TipoEstadoAsistencia.TARDE.valor -> EstadoTarde()
            TipoEstadoAsistencia.JUSTIFICADO.valor -> EstadoJustificado()
            else -> EstadoAusente()
        }
    }

    /**
     * Crea una copia con un nuevo estado.
     * Útil para actualizar el estado de un registro existente.
     *
     * @param nuevoEstado El nuevo estado a asignar
     * @return Nueva instancia de DetalleLista con el estado actualizado
     */
    fun cambiarEstado(nuevoEstado: EstadoAsistencia): DetalleLista {
        return this.copy(estadoAsistencia = nuevoEstado.obtenerTipo().valor)
    }

    /**
     * Verifica si el estudiante está presente (presente o tarde).
     * Útil para contadores y estadísticas.
     *
     * @return true si el estado es presente o tarde, false en caso contrario
     */
    fun estaPresente(): Boolean {
        return estadoAsistencia in listOf(
            TipoEstadoAsistencia.PRESENTE.valor,
            TipoEstadoAsistencia.TARDE.valor
        )
    }

    /**
     * Obtiene el puntaje de asistencia para este detalle.
     *
     * @return Puntaje entre 0.0 y 1.0
     */
    fun obtenerPuntaje(): Double {
        return obtenerEstado().calcularPuntaje()
    }

    /**
     * Método genérico request() que delega al estado actual según el patrón State genérico.
     * Este método es equivalente a request() del diagrama genérico del patrón State.
     * 
     * Delega la operación al estado actual (equivalente a state.handle() del patrón genérico),
     * donde los métodos específicos (justificarAsistencia(), presentarseATiempo(), etc.)
     * son variaciones del método genérico handle().
     *
     * @param operacion Tipo de operación a realizar
     * @param contexto Contexto de asistencia (requerido para algunas operaciones)
     * @param justificacion Justificación (requerida para JUSTIFICAR_ASISTENCIA)
     * @return ResultadoManejo con el resultado de la operación y el estado resultante
     * @throws IllegalArgumentException Si faltan parámetros requeridos para la operación
     */
    fun request(
        operacion: TipoOperacionEstado,
        contexto: ContextoAsistencia? = null,
        justificacion: Justificacion? = null
    ): ResultadoManejo {
        val estado = obtenerEstado()
        
        return when (operacion) {
            TipoOperacionEstado.MANEJAR_REGISTRO -> {
                require(contexto != null) { "ContextoAsistencia es requerido para MANEJAR_REGISTRO" }
                estado.manejarRegistro(contexto)
            }
            TipoOperacionEstado.PRESENTARSE_A_TIEMPO -> {
                require(contexto != null) { "ContextoAsistencia es requerido para PRESENTARSE_A_TIEMPO" }
                estado.presentarseATiempo(contexto)
            }
            TipoOperacionEstado.PRESENTARSE_TARDE -> {
                require(contexto != null) { "ContextoAsistencia es requerido para PRESENTARSE_TARDE" }
                estado.presentarseTarde(contexto)
            }
            TipoOperacionEstado.JUSTIFICAR_ASISTENCIA -> {
                require(justificacion != null) { "Justificacion es requerida para JUSTIFICAR_ASISTENCIA" }
                estado.justificarAsistencia(justificacion)
            }
            TipoOperacionEstado.CONVERTIR_EN_AUSENTE -> {
                estado.convertirEnAusente()
            }
        }
    }
}
