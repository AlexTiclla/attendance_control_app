package com.example.attendance_control_app.controller

import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.attendance_control_app.model.services.AsistenciaService
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.student.HistorialEstudianteView

/**
 * Controlador para manejar funcionalidades de historial de asistencia
 * Implementa el patrón MVC coordinando entre vista y servicios
 */
class HistorialController(vistaParam: HistorialEstudianteView) {
    
    companion object {
        private const val TAG = "HistorialController"
    }
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: HistorialEstudianteView = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val AsistenciaService: AsistenciaService
    private val sharedPreferencesHelper: SharedPreferencesHelper
    
    init {
        // Inicializar servicios
        val asistenciaDAO = AsistenciaDAOFuncional()
        AsistenciaService = AsistenciaService(asistenciaDAO)
        sharedPreferencesHelper = SharedPreferencesHelper(vista)
    }
    
    /**
     * Obtiene el historial de asistencias del estudiante actual
     */
    fun obtenerHistorialEstudiante(
        onResult: (List<AsistenciaService.DetalleAsistenciaCompleto>) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        vista.lifecycleScope.launch {
            try {
                Log.d(TAG, "Obteniendo historial del estudiante")
                
                // Obtener estudiante actual
                val usuarioId = sharedPreferencesHelper.obtenerUsuarioId()
                if (usuarioId == -1L) {
                    Log.w(TAG, "No se pudo identificar al usuario")
                    onError("No se pudo identificar al usuario")
                    return@launch
                }
                
                val estudiante = AsistenciaService.buscarEstudiantePorUsuarioId(usuarioId)
                if (estudiante == null) {
                    Log.w(TAG, "No se encontró información del estudiante")
                    onError("No se encontró información del estudiante")
                    return@launch
                }
                
                // Obtener historial
                val historial = AsistenciaService.buscarAsistenciasPorEstudiante(estudiante.id!!)
                Log.d(TAG, "Historial obtenido: ${historial.size} registros")
                
                onResult(historial)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener historial", e)
                onError("Error al cargar el historial: ${e.message}")
            }
        }
    }
    
    /**
     * Filtra el historial por fecha
     */
    fun filtrarPorFecha(
        historial: List<AsistenciaService.DetalleAsistenciaCompleto>,
        fechaInicio: String?,
        fechaFin: String?
    ): List<AsistenciaService.DetalleAsistenciaCompleto> {
        return try {
            if (fechaInicio.isNullOrBlank() && fechaFin.isNullOrBlank()) {
                return historial
            }
            
            historial.filter { item ->
                val fechaAsistencia = item.detalle.horaEscaneada.substring(0, 10) // YYYY-MM-DD
                
                val dentroRangoInicio = fechaInicio?.let { fechaAsistencia >= it } ?: true
                val dentroRangoFin = fechaFin?.let { fechaAsistencia <= it } ?: true
                
                dentroRangoInicio && dentroRangoFin
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al filtrar por fecha", e)
            historial
        }
    }
    
    /**
     * Filtra el historial por materia
     */
    fun filtrarPorMateria(
        historial: List<AsistenciaService.DetalleAsistenciaCompleto>,
        nombreMateria: String?
    ): List<AsistenciaService.DetalleAsistenciaCompleto> {
        return try {
            if (nombreMateria.isNullOrBlank()) {
                return historial
            }
            
            historial.filter { item ->
                item.materia?.nombre?.contains(nombreMateria, ignoreCase = true) == true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al filtrar por materia", e)
            historial
        }
    }
    
    /**
     * Obtiene estadísticas del historial.
     * CAMBIO: Ahora usa estadoAsistencia en lugar de presente.
     */
    fun obtenerEstadisticas(historial: List<AsistenciaService.DetalleAsistenciaCompleto>): EstadisticasHistorial {
        return try {
            val totalAsistencias = historial.size
            // CAMBIO: Usar estaPresente() que incluye presente y tarde
            val asistenciasPresentes = historial.count { it.detalle.estaPresente() }
            val porcentajeAsistencia = if (totalAsistencias > 0) {
                (asistenciasPresentes * 100.0f) / totalAsistencias
            } else {
                0.0f
            }

            // Agrupar por materia
            val asistenciasPorMateria = historial.groupBy { it.materia?.nombre ?: "Sin materia" }
                .mapValues { (_, asistencias) ->
                    asistencias.count { it.detalle.estaPresente() }
                }

            EstadisticasHistorial(
                totalAsistencias = totalAsistencias,
                asistenciasPresentes = asistenciasPresentes,
                porcentajeAsistencia = porcentajeAsistencia,
                asistenciasPorMateria = asistenciasPorMateria
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error al calcular estadísticas", e)
            EstadisticasHistorial()
        }
    }
    
    /**
     * Clase para representar estadísticas del historial
     */
    data class EstadisticasHistorial(
        val totalAsistencias: Int = 0,
        val asistenciasPresentes: Int = 0,
        val porcentajeAsistencia: Float = 0.0f,
        val asistenciasPorMateria: Map<String, Int> = emptyMap()
    )
}
