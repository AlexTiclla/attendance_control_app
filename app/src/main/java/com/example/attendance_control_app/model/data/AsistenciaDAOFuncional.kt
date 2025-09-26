package com.example.attendance_control_app.model.data

import android.util.Log
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.entities.Grupo
import com.example.attendance_control_app.model.entities.Materia
import com.example.attendance_control_app.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable




@Serializable
data class DetalleListaResponse(
    val id: Long,
    val presente: Boolean,
    val lugar: String,
    val hora_escaneada: String,
    val estudiante_id: Long,
    val lista_asistencia_id: Long
)

/**
 * DAO funcional para manejar operaciones de asistencia en Supabase
 * Usa la misma sintaxis que funciona en UsuarioDAO
 */
class AsistenciaDAOFuncional {
    
    private val supabase = SupabaseClient.client
    
    companion object {
        private const val TAG = "AsistenciaDAOFuncional"
        private const val TABLA_LISTA_ASISTENCIA = "lista_asistencia"
        private const val TABLA_DETALLE_LISTA = "detalle_lista"
        private const val TABLA_ESTUDIANTE = "estudiante"
        private const val TABLA_GRUPO = "grupo"
        private const val TABLA_MATERIA = "materia"
    }
    
    /**
     * Busca una lista de asistencia por código QR o código manual
     */
    suspend fun buscarListaPorCodigo(codigo: String): ListaAsistencia? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando lista por código: $codigo")
                
                val todasLasListas = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                
                // Buscar por código manual primero
                var resultado = todasLasListas.firstOrNull { it.codigoAsistencia == codigo }
                
                // Si no se encuentra, buscar por contenido QR
                if (resultado == null) {
                    resultado = todasLasListas.firstOrNull { it.urlQr == codigo }
                }
                
                Log.d(TAG, if (resultado != null) "Lista encontrada: ${resultado.id}" else "Lista no encontrada")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar lista por código", e)
                null
            }
        }
    }
    
    /**
     * Busca una lista de asistencia por ID
     */
    suspend fun buscarListaPorId(id: Long): ListaAsistencia? {
        return withContext(Dispatchers.IO) {
            try {
                
                val resultado = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .firstOrNull { it.id == id }
                
                resultado
            } catch (e: Exception) {
                null
            }
        }
    }
    
    /**
     * Verifica si un estudiante ya registró asistencia en una lista específica
     */
    suspend fun verificarAsistenciaExistente(estudianteId: Long, listaAsistenciaId: Long): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                
                // Obtener detalles y filtrar
                val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleListaResponse>()
                    .any { 
                        it.estudiante_id == estudianteId && 
                        it.lista_asistencia_id == listaAsistenciaId 
                    }
                
                detalles
            } catch (e: Exception) {
 
                false
            }
        }
    }
    
    /**
     * Guarda un detalle de lista (registro de asistencia)
     */
    suspend fun guardarDetalleLista(detalle: DetalleLista): Long? {
        return withContext(Dispatchers.IO) {
            try {

                
                // Insertar directamente el objeto DetalleLista
                val response = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .insert(DetalleLista(
                        presente = detalle.presente,
                        lugar = detalle.lugar,
                        horaEscaneada = detalle.horaEscaneada,
                        estudianteId = detalle.estudianteId,
                        listaAsistenciaId = detalle.listaAsistenciaId
                    ))
                    .decodeSingle<DetalleLista>()
                
                response.id
            } catch (e: Exception) {

                null
            }
        }
    }
    
    /**
     * Actualiza el contador de asistencia en una lista
     */
    suspend fun actualizarContadorAsistencia(idLista: Long) {
        withContext(Dispatchers.IO) {
            try {

                
                // Obtener lista actual para verificar
                val listaActual = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .firstOrNull { it.id == idLista }
                

                
                // Contar asistencias presentes
                val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()
                
                
                val detallesFiltrados = detalles.filter { it.listaAsistenciaId == idLista && it.presente }
                
                val conteoResultado = detallesFiltrados.size
                
                // Actualizar el contador en la lista
                val actualizacion = mapOf(
                    "cantidad_asistencia" to conteoResultado
                )
                
                val listaActualizada = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .update(actualizacion) {
                        filter("id", FilterOperator.EQ, idLista)
                    }
                    .decodeSingle<ListaAsistencia>()

                
            } catch (e: Exception) {

                throw e  // Re-lanzar la excepción para que se maneje arriba
            }
        }
    }
    
    /**
     * Obtiene los detalles de asistencia de un estudiante
     */
    suspend fun obtenerDetallesPorEstudiante(estudianteId: Long): List<DetalleLista> {
        return withContext(Dispatchers.IO) {
            try {

                
                val resultado = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.estudianteId == estudianteId }
                    .sortedByDescending { it.horaEscaneada }
                
                resultado
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    
    /**
     * Obtiene las listas de asistencia por sus IDs
     */
    suspend fun obtenerListasAsistencia(idsListas: List<Long>): List<ListaAsistencia> {
        return withContext(Dispatchers.IO) {
            try {
                if (idsListas.isEmpty()) return@withContext emptyList()
                
                
                val resultado = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .filter { it.id in idsListas }
                
                resultado
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    
    /**
     * Obtiene grupos por sus IDs
     */
    suspend fun obtenerGrupos(idsGrupos: List<Long>): List<Grupo> {
        return withContext(Dispatchers.IO) {
            try {
                if (idsGrupos.isEmpty()) return@withContext emptyList()
                
                
                val resultado = supabase.postgrest[TABLA_GRUPO]
                    .select()
                    .decodeList<Grupo>()
                    .filter { it.id in idsGrupos }
                
                resultado
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    
    /**
     * Obtiene materias por sus IDs
     */
    suspend fun obtenerMaterias(idsMaterias: List<Long>): List<Materia> {
        return withContext(Dispatchers.IO) {
            try {
                if (idsMaterias.isEmpty()) return@withContext emptyList()
                
                
                val resultado = supabase.postgrest[TABLA_MATERIA]
                    .select()
                    .decodeList<Materia>()
                    .filter { it.id in idsMaterias }
                
                resultado
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    
    /**
     * Busca un estudiante por ID de usuario
     */
    suspend fun buscarEstudiantePorUsuarioId(usuarioId: Long): Estudiante? {
        return withContext(Dispatchers.IO) {
            try {
                
                val resultado = supabase.postgrest[TABLA_ESTUDIANTE]
                    .select()
                    .decodeList<Estudiante>()
                    .firstOrNull { it.usuarioId == usuarioId }
                
                resultado
            } catch (e: Exception) {
                null
            }
        }
    }
}
