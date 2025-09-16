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
     * Busca una lista de asistencia por código QR
     */
    suspend fun buscarListaPorCodigo(codigo: String): ListaAsistencia? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando lista por código: $codigo")
                
                val resultado = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .firstOrNull { it.urlQr == codigo }
                
                Log.d(TAG, "Lista encontrada: ${resultado?.id}")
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
                Log.d(TAG, "Buscando lista por ID: $id")
                
                val resultado = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .firstOrNull { it.id == id }
                
                Log.d(TAG, "Lista encontrada: ${resultado?.id}")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar lista por ID", e)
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
                Log.d(TAG, "Verificando asistencia existente - Estudiante: $estudianteId, Lista: $listaAsistenciaId")
                
                val resultado = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select(Columns.list("id"))
                    .decodeList<Map<String, Any>>()
                    .any { 
                        it["estudiante_id"]?.toString()?.toLongOrNull() == estudianteId && 
                        it["lista_asistencia_id"]?.toString()?.toLongOrNull() == listaAsistenciaId 
                    }
                
                Log.d(TAG, "Asistencia ya existe: $resultado")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al verificar asistencia existente", e)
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
                Log.d(TAG, "Guardando detalle de lista: $detalle")
                
                val resultado = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .insert(detalle)
                    .decodeSingle<Map<String, Any>>()
                
                val id = resultado["id"]?.toString()?.toLongOrNull()
                Log.d(TAG, "Detalle guardado con ID: $id")
                id
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar detalle de lista", e)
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
                Log.d(TAG, "Actualizando contador de asistencia para lista: $idLista")
                
                // Contar asistencias presentes
                val conteoResultado = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select(Columns.list("id"))
                    .decodeList<Map<String, Any>>()
                    .count { 
                        it["lista_asistencia_id"]?.toString()?.toLongOrNull() == idLista && 
                        it["presente"]?.toString()?.toBooleanStrictOrNull() == true 
                    }
                
                // Actualizar el contador en la lista
                supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .update(mapOf("cantidad_asistencia" to conteoResultado)) {
                        filter(column = "id", operator = FilterOperator.EQ, value = idLista)
                    }
                
                Log.d(TAG, "Contador actualizado - Lista: $idLista, Cantidad: $conteoResultado")
            } catch (e: Exception) {
                Log.e(TAG, "Error al actualizar contador de asistencia", e)
            }
        }
    }
    
    /**
     * Obtiene los detalles de asistencia de un estudiante
     */
    suspend fun obtenerDetallesPorEstudiante(estudianteId: Long): List<DetalleLista> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Obteniendo detalles por estudiante: $estudianteId")
                
                val resultado = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.estudianteId == estudianteId }
                    .sortedByDescending { it.horaEscaneada }
                
                Log.d(TAG, "Encontrados ${resultado.size} detalles para estudiante $estudianteId")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener detalles por estudiante", e)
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
                
                Log.d(TAG, "Obteniendo listas de asistencia: $idsListas")
                
                val resultado = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .filter { it.id in idsListas }
                
                Log.d(TAG, "Encontradas ${resultado.size} listas de asistencia")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener listas de asistencia", e)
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
                
                Log.d(TAG, "Obteniendo grupos: $idsGrupos")
                
                val resultado = supabase.postgrest[TABLA_GRUPO]
                    .select()
                    .decodeList<Grupo>()
                    .filter { it.id in idsGrupos }
                
                Log.d(TAG, "Encontrados ${resultado.size} grupos")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener grupos", e)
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
                
                Log.d(TAG, "Obteniendo materias: $idsMaterias")
                
                val resultado = supabase.postgrest[TABLA_MATERIA]
                    .select()
                    .decodeList<Materia>()
                    .filter { it.id in idsMaterias }
                
                Log.d(TAG, "Encontradas ${resultado.size} materias")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener materias", e)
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
                Log.d(TAG, "Buscando estudiante por usuario ID: $usuarioId")
                
                val resultado = supabase.postgrest[TABLA_ESTUDIANTE]
                    .select()
                    .decodeList<Estudiante>()
                    .firstOrNull { it.usuarioId == usuarioId }
                
                Log.d(TAG, "Estudiante encontrado: ${resultado?.id}")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar estudiante por usuario ID", e)
                null
            }
        }
    }
}
