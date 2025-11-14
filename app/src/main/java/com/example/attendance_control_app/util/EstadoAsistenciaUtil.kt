package com.example.attendance_control_app.util

import com.example.attendance_control_app.model.entities.TipoEstadoAsistencia
import com.example.attendance_control_app.model.entities.EstadoAsistencia
import com.example.attendance_control_app.model.entities.estados.*

/**
 * Utilidades para trabajar con estados de asistencia.
 * Proporciona métodos helper para UI, validaciones y conversiones.
 */
object EstadoAsistenciaUtil {

    // Constantes para los valores de estado
    const val PRESENTE = "presente"
    const val AUSENTE = "ausente"
    const val TARDE = "tarde"
    const val JUSTIFICADO = "justificado"

    /**
     * Valida si un estado es válido según los valores permitidos.
     *
     * @param estado El valor string del estado a validar
     * @return true si el estado es válido, false en caso contrario
     */
    fun esEstadoValido(estado: String): Boolean {
        return estado in listOf(PRESENTE, AUSENTE, TARDE, JUSTIFICADO)
    }

    /**
     * Obtiene el color hexadecimal para UI según el estado.
     * Útil para badges, chips y otros elementos visuales.
     *
     * @param estado El valor string del estado
     * @return Color en formato hexadecimal (ej: "#4CAF50")
     */
    fun obtenerColor(estado: String): String {
        return when (estado) {
            PRESENTE -> "#4CAF50"      // Verde
            AUSENTE -> "#F44336"       // Rojo
            TARDE -> "#FF9800"         // Naranja
            JUSTIFICADO -> "#2196F3"   // Azul
            else -> "#9E9E9E"          // Gris (estado desconocido)
        }
    }

    /**
     * Obtiene el texto legible para mostrar en UI.
     *
     * @param estado El valor string del estado
     * @return Texto descriptivo del estado
     */
    fun obtenerTexto(estado: String): String {
        return when (estado) {
            PRESENTE -> "Presente"
            AUSENTE -> "Ausente"
            TARDE -> "Llegada Tarde"
            JUSTIFICADO -> "Justificado"
            else -> "Desconocido"
        }
    }

    /**
     * Obtiene un texto descriptivo más largo para el estado.
     *
     * @param estado El valor string del estado
     * @return Descripción extendida del estado
     */
    fun obtenerDescripcionLarga(estado: String): String {
        return when (estado) {
            PRESENTE -> "El estudiante registró su asistencia a tiempo"
            AUSENTE -> "El estudiante no registró su asistencia"
            TARDE -> "El estudiante llegó tarde (después del margen permitido)"
            JUSTIFICADO -> "La ausencia o tardanza está justificada"
            else -> "Estado de asistencia desconocido"
        }
    }

    /**
     * Calcula el puntaje del estado para estadísticas.
     * Los valores son:
     * - Presente: 1.0 (100%)
     * - Tarde: 0.7 (70%)
     * - Justificado: 0.5 (50%)
     * - Ausente: 0.0 (0%)
     *
     * @param estado El valor string del estado
     * @return Puntaje entre 0.0 y 1.0
     */
    fun calcularPuntaje(estado: String): Double {
        return when (estado) {
            PRESENTE -> 1.0
            TARDE -> 0.7
            JUSTIFICADO -> 0.5
            AUSENTE -> 0.0
            else -> 0.0
        }
    }

    /**
     * Obtiene una instancia del estado concreto desde un string.
     * Factory method para crear instancias de EstadoAsistencia.
     *
     * @param estado El valor string del estado
     * @return Instancia de EstadoAsistencia correspondiente
     */
    fun obtenerInstanciaEstado(estado: String): EstadoAsistencia {
        return when (estado) {
            PRESENTE -> EstadoPresente()
            TARDE -> EstadoTarde()
            JUSTIFICADO -> EstadoJustificado()
            else -> EstadoAusente()
        }
    }

    /**
     * Verifica si un estado cuenta como "asistió" para estadísticas.
     * Presente y Tarde cuentan como asistencia.
     *
     * @param estado El valor string del estado
     * @return true si cuenta como asistencia, false en caso contrario
     */
    fun cuentaComoAsistencia(estado: String): Boolean {
        return estado in listOf(PRESENTE, TARDE)
    }

    /**
     * Obtiene el emoji representativo del estado.
     * Útil para notificaciones y mensajes.
     *
     * @param estado El valor string del estado
     * @return Emoji correspondiente al estado
     */
    fun obtenerEmoji(estado: String): String {
        return when (estado) {
            PRESENTE -> "✅"
            AUSENTE -> "❌"
            TARDE -> "⚠️"
            JUSTIFICADO -> "📝"
            else -> "❓"
        }
    }

    /**
     * Obtiene todos los estados disponibles como lista.
     *
     * @return Lista con todos los valores de estado válidos
     */
    fun obtenerTodosLosEstados(): List<String> {
        return listOf(PRESENTE, AUSENTE, TARDE, JUSTIFICADO)
    }

    /**
     * Obtiene el orden de prioridad del estado para ordenamiento.
     * Útil para ordenar listas por importancia.
     * Orden: Presente -> Tarde -> Justificado -> Ausente
     *
     * @param estado El valor string del estado
     * @return Índice de prioridad (menor = mayor prioridad)
     */
    fun obtenerPrioridad(estado: String): Int {
        return when (estado) {
            PRESENTE -> 1
            TARDE -> 2
            JUSTIFICADO -> 3
            AUSENTE -> 4
            else -> 5
        }
    }

    /**
     * Calcula estadísticas de una lista de estados.
     *
     * @param estados Lista de valores string de estados
     * @return Mapa con el conteo de cada estado
     */
    fun calcularEstadisticas(estados: List<String>): Map<String, Int> {
        return estados.groupingBy { it }.eachCount()
    }

    /**
     * Calcula el porcentaje de asistencia efectiva.
     *
     * @param estados Lista de valores string de estados
     * @return Porcentaje de asistencia (0.0 a 100.0)
     */
    fun calcularPorcentajeAsistencia(estados: List<String>): Double {
        if (estados.isEmpty()) return 0.0

        val asistencias = estados.count { cuentaComoAsistencia(it) }
        return (asistencias.toDouble() / estados.size) * 100.0
    }

    /**
     * Calcula el promedio ponderado de asistencia.
     * Considera los puntajes de cada estado.
     *
     * @param estados Lista de valores string de estados
     * @return Promedio ponderado (0.0 a 100.0)
     */
    fun calcularPromedioPonderado(estados: List<String>): Double {
        if (estados.isEmpty()) return 0.0

        val sumaPuntajes = estados.sumOf { calcularPuntaje(it) }
        return (sumaPuntajes / estados.size) * 100.0
    }

    /**
     * Verifica si se puede cambiar de un estado a otro.
     * Implementa las reglas de transición de estados.
     *
     * @param estadoActual El estado actual
     * @param estadoNuevo El estado al que se quiere cambiar
     * @return true si la transición es válida, false en caso contrario
     */
    fun puedeTransicionar(estadoActual: String, estadoNuevo: String): Boolean {
        val actual = obtenerInstanciaEstado(estadoActual)
        val nuevo = obtenerInstanciaEstado(estadoNuevo)
        return actual.puedeTransicionarA(nuevo)
    }

    /**
     * Obtiene un mensaje descriptivo para una transición de estado.
     *
     * @param estadoAnterior El estado anterior
     * @param estadoNuevo El estado nuevo
     * @return Mensaje descriptivo de la transición
     */
    fun obtenerMensajeTransicion(estadoAnterior: String, estadoNuevo: String): String {
        return when {
            estadoAnterior == estadoNuevo -> "El estado no ha cambiado"
            estadoAnterior == AUSENTE && estadoNuevo == PRESENTE ->
                "Estudiante registró asistencia a tiempo"
            estadoAnterior == AUSENTE && estadoNuevo == TARDE ->
                "Estudiante registró asistencia con retraso"
            estadoAnterior == TARDE && estadoNuevo == PRESENTE ->
                "Estado corregido de Tarde a Presente"
            estadoAnterior == TARDE && estadoNuevo == JUSTIFICADO ->
                "Tardanza justificada por el docente"
            estadoAnterior == AUSENTE && estadoNuevo == JUSTIFICADO ->
                "Ausencia justificada por el docente"
            estadoNuevo == JUSTIFICADO ->
                "Estado cambiado a Justificado"
            else -> "Estado actualizado de ${obtenerTexto(estadoAnterior)} a ${obtenerTexto(estadoNuevo)}"
        }
    }
}
