package com.example.attendance_control_app.model.entities

import java.time.LocalDateTime

/**
 * Interfaz que define el contrato para los estados de asistencia.
 * Implementa el patrón State.
 *
 * Este patrón permite que un objeto (DetalleLista) altere su comportamiento
 * cuando su estado interno cambia. El objeto parecerá cambiar de clase.
 *
 * @see EstadoPresente
 * @see EstadoAusente
 * @see EstadoTarde
 * @see EstadoJustificado
 */
interface EstadoAsistencia {

    /**
     * Maneja el registro de asistencia según el estado actual.
     * Cada estado concreto implementa su propia lógica de manejo.
     *
     * @param contexto Información del contexto de asistencia (hora, ubicación, etc.)
     * @return ResultadoManejo con el resultado del procesamiento y el estado resultante
     */
    fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo

    /**
     * Obtiene la descripción legible del estado para mostrar en la UI.
     *
     * @return Descripción del estado (ej: "Presente", "Ausente", "Tarde", "Justificado")
     */
    fun obtenerDescripcion(): String

    /**
     * Obtiene el color representativo del estado en formato hexadecimal.
     * Útil para representación visual en la UI.
     *
     * @return Color en formato hex (ej: "#4CAF50" para verde)
     */
    fun obtenerColor(): String

    /**
     * Verifica si se puede transicionar desde el estado actual a otro estado.
     * Implementa las reglas de transición entre estados.
     *
     * REGLA SIMPLIFICADA: Solo se puede transicionar desde AUSENTE
     * - AUSENTE -> PRESENTE (con presentarseATiempo())
     * - AUSENTE -> TARDE (con presentarseTarde())
     * - AUSENTE -> JUSTIFICADO (con justificarAsistencia())
     *
     * @param nuevoEstado El estado al que se quiere transicionar
     * @return true si la transición es válida, false en caso contrario
     */
    fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean

    /**
     * Transición específica: Estudiante se presenta a tiempo.
     * Solo válido desde estado AUSENTE.
     *
     * @param contexto Información del contexto de asistencia
     * @return ResultadoManejo con el resultado
     */
    fun presentarseATiempo(contexto: ContextoAsistencia): ResultadoManejo

    /**
     * Transición específica: Estudiante se presenta tarde.
     * Solo válido desde estado AUSENTE.
     *
     * @param contexto Información del contexto de asistencia
     * @return ResultadoManejo con el resultado
     */
    fun presentarseTarde(contexto: ContextoAsistencia): ResultadoManejo

    /**
     * Transición específica: Estudiante justifica su asistencia.
     * Solo válido desde estado AUSENTE.
     *
     * @param justificacion Objeto con la información de justificación (foto + descripción)
     * @return ResultadoManejo con el resultado
     */
    fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo

    /**
     * Transición específica: Docente convierte la justificación en ausente.
     * Solo válido desde estado JUSTIFICADO.
     *
     * @return ResultadoManejo con el resultado
     */
    fun convertirEnAusente(): ResultadoManejo

    /**
     * Calcula el puntaje de asistencia para estadísticas.
     * Los valores son:
     * - Presente: 1.0 (100%)
     * - Tarde: 0.7 (70%)
     * - Justificado: 0.5 (50%)
     * - Ausente: 0.0 (0%)
     *
     * @return Puntaje entre 0.0 y 1.0
     */
    fun calcularPuntaje(): Double

    /**
     * Obtiene el tipo de estado como enum.
     *
     * @return TipoEstadoAsistencia correspondiente al estado
     */
    fun obtenerTipo(): TipoEstadoAsistencia
}

/**
 * Enum que identifica los tipos de estado de asistencia.
 * Usado para persistencia y serialización.
 */
enum class TipoEstadoAsistencia(val valor: String) {
    PRESENTE("presente"),
    AUSENTE("ausente"),
    TARDE("tarde"),
    JUSTIFICADO("justificado");

    companion object {
        /**
         * Obtiene el tipo de estado desde su valor de string.
         *
         * @param valor El valor string del estado
         * @return El TipoEstadoAsistencia correspondiente, o AUSENTE por defecto
         */
        fun fromValor(valor: String): TipoEstadoAsistencia {
            return values().find { it.valor == valor } ?: AUSENTE
        }
    }
}

/**
 * Información de justificación de asistencia proporcionada por el estudiante.
 *
 * @property estudianteId ID del estudiante que justifica
 * @property detalleListaId ID del detalle de lista asociado
 * @property fotoUri URI de la foto/imagen de la justificación (almacenada localmente o en servidor)
 * @property descripcion Descripción/motivo de la justificación proporcionada por el estudiante
 * @property fechaJustificacion Fecha y hora en que se envió la justificación
 */
data class Justificacion(
    val id: Int = 0,
    val estudianteId: Int,
    val detalleListaId: Int,
    val fotoUri: String,
    val descripcion: String,
    val fechaJustificacion: LocalDateTime = LocalDateTime.now()
)

/**
 * Contexto con información relevante para el manejo de estados.
 * Contiene toda la información necesaria para que un estado decida
 * cómo procesar un registro de asistencia.
 *
 * @property horaRegistro Hora en que se registra la asistencia
 * @property horaInicio Hora de inicio de la clase
 * @property horaFin Hora de fin de la clase
 * @property margenTarde Minutos de tolerancia antes de marcar como "Tarde" (default: 15 min)
 * @property ubicacion Ubicación donde se registra (coordenadas o descripción)
 * @property tipoRegistro Tipo de registro ("QR", "MANUAL", etc.)
 */
data class ContextoAsistencia(
    val horaRegistro: LocalDateTime,
    val horaInicio: LocalDateTime,
    val horaFin: LocalDateTime,
    val margenTarde: Int = 15, // Minutos de tolerancia
    val ubicacion: String,
    val tipoRegistro: String
)

/**
 * Resultado del manejo de un registro de asistencia.
 *
 * @property exitoso Indica si el registro fue procesado exitosamente
 * @property mensaje Mensaje descriptivo del resultado para mostrar al usuario
 * @property estadoResultante El estado final después de procesar el registro
 */
data class ResultadoManejo(
    val exitoso: Boolean,
    val mensaje: String,
    val estadoResultante: EstadoAsistencia
)
