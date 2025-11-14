package com.example.attendance_control_app.model.data

import android.util.Log
import com.example.attendance_control_app.model.entities.Justificacion
import com.example.attendance_control_app.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Response de Supabase para Justificacion (con ID)
 * Usado para obtener justificaciones existentes
 */
@Serializable
data class JustificacionResponse(
    val id: Int,
    val estudiante_id: Int,
    val detalle_lista_id: Int,
    val foto_uri: String,
    val descripcion: String,
    val fecha_justificacion: String, // TIMESTAMP viene como String desde Supabase
    val fecha_creacion: String? = null // TIMESTAMP viene como String desde Supabase
)

/**
 * Request para insertar Justificacion (sin ID)
 * El ID se genera automáticamente en la base de datos
 */
@Serializable
data class JustificacionInsertRequest(
    val estudiante_id: Int,
    val detalle_lista_id: Int,
    val foto_uri: String,
    val descripcion: String,
    val fecha_justificacion: String
)

/**
 * DAO para manejar operaciones de justificaciones en Supabase
 */
class JustificacionDAO {
    
    private val supabase = SupabaseClient.client
    
    companion object {
        private const val TAG = "JustificacionDAO"
        private const val TABLA_JUSTIFICACIONES = "justificaciones"
    }
    
    /**
     * Guarda una justificación en la base de datos
     * @param justificacion La justificación a guardar
     * @return true si se guardó exitosamente, false en caso contrario
     */
    suspend fun guardarJustificacion(justificacion: Justificacion): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Guardando justificación para estudiante ${justificacion.estudianteId}, detalle ${justificacion.detalleListaId}")
                
                // Convertir LocalDateTime a String para Supabase
                val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
                val fechaJustificacionStr = justificacion.fechaJustificacion.format(formatter)
                
                // Crear request sin el campo id para que Supabase lo genere automáticamente
                val insertRequest = JustificacionInsertRequest(
                    estudiante_id = justificacion.estudianteId,
                    detalle_lista_id = justificacion.detalleListaId,
                    foto_uri = justificacion.fotoUri,
                    descripcion = justificacion.descripcion,
                    fecha_justificacion = fechaJustificacionStr
                )
                
                supabase.postgrest[TABLA_JUSTIFICACIONES]
                    .insert(insertRequest)
                
                Log.d(TAG, "Justificación guardada exitosamente")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar justificación: ${e.message}", e)
                false
            }
        }
    }
    
    /**
     * Obtiene una justificación por el ID del detalle de lista
     * @param detalleListaId ID del detalle de lista
     * @return La justificación encontrada o null si no existe
     */
    suspend fun obtenerJustificacionPorDetalleId(detalleListaId: Int): Justificacion? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando justificación para detalle_lista_id: $detalleListaId")
                
                val justificaciones = supabase.postgrest[TABLA_JUSTIFICACIONES]
                    .select {
                        filter(column = "detalle_lista_id", operator = FilterOperator.EQ, value = detalleListaId)
                    }
                    .decodeList<JustificacionResponse>()
                
                val justificacionResponse = justificaciones.firstOrNull()
                
                if (justificacionResponse != null) {
                    Log.d(TAG, "Justificación encontrada: ${justificacionResponse.id}")
                    convertirAResponse(justificacionResponse)
                } else {
                    Log.d(TAG, "No se encontró justificación para detalle_lista_id: $detalleListaId")
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener justificación: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * Obtiene todas las justificaciones de un estudiante
     * @param estudianteId ID del estudiante
     * @return Lista de justificaciones del estudiante
     */
    suspend fun obtenerJustificacionesPorEstudiante(estudianteId: Int): List<Justificacion> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando justificaciones para estudiante_id: $estudianteId")
                
                val justificaciones = supabase.postgrest[TABLA_JUSTIFICACIONES]
                    .select {
                        filter(column = "estudiante_id", operator = FilterOperator.EQ, value = estudianteId)
                    }
                    .decodeList<JustificacionResponse>()
                
                Log.d(TAG, "Justificaciones encontradas: ${justificaciones.size}")
                justificaciones.map { convertirAResponse(it) }
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener justificaciones: ${e.message}", e)
                emptyList()
            }
        }
    }
    
    /**
     * Verifica si existe una justificación para un detalle de lista
     * @param detalleListaId ID del detalle de lista
     * @return true si existe una justificación, false en caso contrario
     */
    suspend fun existeJustificacion(detalleListaId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val justificaciones = supabase.postgrest[TABLA_JUSTIFICACIONES]
                    .select(columns = Columns.ALL) {
                        filter(column = "detalle_lista_id", operator = FilterOperator.EQ, value = detalleListaId)
                    }
                    .decodeList<JustificacionResponse>()
                
                justificaciones.isNotEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Error al verificar existencia de justificación: ${e.message}", e)
                false
            }
        }
    }
    
    /**
     * Convierte JustificacionResponse a Justificacion
     */
    private fun convertirAResponse(response: JustificacionResponse): Justificacion {
        // Convertir String a LocalDateTime
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        val fechaJustificacion = try {
            LocalDateTime.parse(response.fecha_justificacion, formatter)
        } catch (e: Exception) {
            Log.w(TAG, "Error al parsear fecha_justificacion: ${response.fecha_justificacion}", e)
            LocalDateTime.now()
        }
        
        return Justificacion(
            id = response.id,
            estudianteId = response.estudiante_id,
            detalleListaId = response.detalle_lista_id,
            fotoUri = response.foto_uri,
            descripcion = response.descripcion,
            fechaJustificacion = fechaJustificacion
        )
    }
}

