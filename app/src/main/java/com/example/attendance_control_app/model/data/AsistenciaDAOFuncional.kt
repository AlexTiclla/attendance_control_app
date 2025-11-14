package com.example.attendance_control_app.model.data

import android.util.Log
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.EstadoLista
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
    val estado_asistencia: String,  // CAMBIO: ya no es Boolean, ahora es String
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
                Log.d(TAG, "Guardando detalle con estado: ${detalle.estadoAsistencia}")

                // Insertar directamente el objeto DetalleLista
                val response = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .insert(DetalleLista(
                        estadoAsistencia = detalle.estadoAsistencia,  // CAMBIO: usar estadoAsistencia
                        lugar = detalle.lugar,
                        horaEscaneada = detalle.horaEscaneada,
                        estudianteId = detalle.estudianteId,
                        listaAsistenciaId = detalle.listaAsistenciaId
                    ))
                    .decodeSingle<DetalleLista>()

                Log.d(TAG, "Detalle guardado con ID: ${response.id}")
                response.id
            } catch (e: Exception) {
                Log.e(TAG, "Error al guardar detalle", e)
                null
            }
        }
    }
    
    /**
     * Actualiza el contador de asistencia en una lista.
     * CAMBIO: Ahora cuenta estados "presente" y "tarde" como asistencia.
     */
    suspend fun actualizarContadorAsistencia(idLista: Long) {
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Actualizando contador de asistencia para lista: $idLista")

                // Obtener lista actual para verificar
                val listaActual = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .firstOrNull { it.id == idLista }

                Log.d(TAG, "Lista encontrada: ${listaActual?.id}")

                // Contar asistencias (presente y tarde)
                val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()

                // CAMBIO: Filtrar por estadoAsistencia en lugar de presente
                val detallesFiltrados = detalles.filter {
                    it.listaAsistenciaId == idLista && it.estaPresente()
                }

                val conteoResultado = detallesFiltrados.size

                Log.d(TAG, "Conteo de asistencias: $conteoResultado")

                // Actualizar el contador en la lista
                val actualizacion = mapOf(
                    "cantidad_asistencia" to conteoResultado
                )

                supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .update(actualizacion) {
                        filter("id", FilterOperator.EQ, idLista)
                    }

                Log.d(TAG, "Contador actualizado exitosamente")

            } catch (e: Exception) {
                Log.e(TAG, "Error al actualizar contador de asistencia", e)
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
    
    /**
     * Busca un detalle de lista por ID
     */
    suspend fun buscarDetalleListaPorId(id: Long): DetalleLista? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando detalle_lista por ID: $id")
                
                val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()
                
                val resultado = detalles.firstOrNull { it.id == id }
                Log.d(TAG, if (resultado != null) "Detalle encontrado" else "Detalle no encontrado")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar detalle_lista por ID", e)
                null
            }
        }
    }
    
    /**
     * Actualiza un detalle de lista
     */
    suspend fun actualizarDetalleLista(detalle: DetalleLista): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Actualizando detalle_lista ID: ${detalle.id}, nuevo estado: ${detalle.estadoAsistencia}")
                
                if (detalle.id == null) {
                    Log.e(TAG, "No se puede actualizar un detalle sin ID")
                    return@withContext false
                }
                
                // Crear mapa con los datos a actualizar
                val datosActualizacion = mapOf(
                    "estado_asistencia" to detalle.estadoAsistencia
                )
                
                // Actualizar usando update con Map
                supabase.postgrest[TABLA_DETALLE_LISTA]
                    .update(datosActualizacion) {
                        filter(column = "id", operator = FilterOperator.EQ, value = detalle.id)
                    }
                
                Log.d(TAG, "Detalle_lista actualizado exitosamente")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error al actualizar detalle_lista: ${e.message}", e)
                false
            }
        }
    }
    
    /**
     * Obtiene las listas de asistencia activas (en progreso) con sus detalles para un estudiante
     * Retorna TODAS las listas en estado PROGRESO, creando un detalle temporal si no existe uno previo
     * 
     * @param estudianteId ID del estudiante
     * @return Lista de pares (ListaAsistencia, DetalleLista) para listas activas
     */
    suspend fun obtenerListasActivasConDetalles(estudianteId: Long): List<Pair<ListaAsistencia, DetalleLista>> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Obteniendo listas activas con detalles para estudiante: $estudianteId")
                
                // 1. Obtener TODAS las listas de asistencia en estado PROGRESO
                val todasLasListas = supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                    .select()
                    .decodeList<ListaAsistencia>()
                    .filter { it.estado == EstadoLista.PROGRESO }
                
                if (todasLasListas.isEmpty()) {
                    Log.d(TAG, "No hay listas en estado PROGRESO")
                    return@withContext emptyList()
                }
                
                Log.d(TAG, "Encontradas ${todasLasListas.size} listas en progreso")
                
                // 2. Obtener todos los detalles del estudiante para estas listas
                val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.estudianteId == estudianteId }
                
                // 3. Crear mapa de detalles por lista_asistencia_id
                val mapaDetalles = detalles.associateBy { it.listaAsistenciaId }
                
                // 4. Para cada lista activa, crear un par con el detalle (existente o temporal)
                val resultado = todasLasListas.map { lista ->
                    val detalleExistente = mapaDetalles[lista.id]
                    
                    val detalle = detalleExistente ?: DetalleLista(
                        id = null, // Sin ID porque es temporal y no está en BD
                        estadoAsistencia = "ausente", // Estado por defecto
                        lugar = "Sin ubicación",
                        horaEscaneada = "",
                        estudianteId = estudianteId,
                        listaAsistenciaId = lista.id!!
                    )
                    
                    Pair(lista, detalle)
                }
                
                Log.d(TAG, "Retornando ${resultado.size} listas activas (${mapaDetalles.size} con detalle existente, ${resultado.size - mapaDetalles.size} temporales)")
                resultado
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener listas activas con detalles: ${e.message}", e)
                emptyList()
            }
        }
    }
}
