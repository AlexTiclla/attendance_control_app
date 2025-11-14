package com.example.attendance_control_app.model.data

import android.util.Log
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.entities.Grupo
import com.example.attendance_control_app.model.entities.Materia
import kotlinx.coroutines.delay

/**
 * DAO Mock para manejar operaciones de asistencia
 * Versión temporal que simula datos para desarrollo
 */
class AsistenciaDAOMock {
    
    companion object {
        private const val TAG = "AsistenciaDAOMock"
    }
    
    // Datos mock para desarrollo
    private val listasAsistencia = mutableListOf<ListaAsistencia>()
    private val detallesLista = mutableListOf<DetalleLista>()
    private val estudiantes = mutableListOf<Estudiante>()
    private val grupos = mutableListOf<Grupo>()
    private val materias = mutableListOf<Materia>()
    
    init {
        // Inicializar datos mock
        inicializarDatosMock()
    }
    
    private fun inicializarDatosMock() {
        // Crear materias mock
        materias.addAll(listOf(
            Materia(1, "INF552", "Arquitectura de Software"),
            Materia(2, "INF553", "Desarrollo de Aplicaciones Móviles"),
            Materia(3, "INF554", "Bases de Datos Avanzadas")
        ))
        
        // Crear grupos mock
        grupos.addAll(listOf(
            Grupo(1, "Grupo A", "MAÑANA", "08:00:00", "10:00:00", "LUNES", 1, 1),
            Grupo(2, "Grupo B", "TARDE", "14:00:00", "16:00:00", "MARTES", 1, 1),
            Grupo(3, "Grupo C", "NOCHE", "18:00:00", "20:00:00", "MIÉRCOLES", 2, 2)
        ))
        
        // Crear estudiantes mock
        estudiantes.addAll(listOf(
            Estudiante(1, "2024001", 1),
            Estudiante(2, "2024002", 2),
            Estudiante(3, "2024003", 3)
        ))
        
        // Crear listas de asistencia mock
        listasAsistencia.addAll(listOf(
            ListaAsistencia(1, "2024-09-15", "08:00:00", "10:00:00", 0, "QR_CODE_001", 1),
            ListaAsistencia(2, "2024-09-16", "14:00:00", "16:00:00", 0, "QR_CODE_002", 2),
            ListaAsistencia(3, "2024-09-17", "18:00:00", "20:00:00", 0, "QR_CODE_003", 3)
        ))
    }
    
    /**
     * Busca una lista de asistencia por código QR
     */
    suspend fun buscarListaPorCodigo(codigo: String): ListaAsistencia? {
        return try {
            Log.d(TAG, "Buscando lista por código: $codigo")
            delay(500) // Simular latencia de red
            
            val resultado = listasAsistencia.firstOrNull { it.urlQr == codigo }
            Log.d(TAG, "Lista encontrada: ${resultado?.id}")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al buscar lista por código", e)
            null
        }
    }
    
    /**
     * Busca una lista de asistencia por ID
     */
    suspend fun buscarListaPorId(id: Long): ListaAsistencia? {
        return try {
            Log.d(TAG, "Buscando lista por ID: $id")
            delay(500) // Simular latencia de red
            
            val resultado = listasAsistencia.firstOrNull { it.id == id }
            Log.d(TAG, "Lista encontrada: ${resultado?.id}")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al buscar lista por ID", e)
            null
        }
    }
    
    /**
     * Verifica si un estudiante ya registró asistencia en una lista específica
     */
    suspend fun verificarAsistenciaExistente(estudianteId: Long, listaAsistenciaId: Long): Boolean {
        return try {
            Log.d(TAG, "Verificando asistencia existente - Estudiante: $estudianteId, Lista: $listaAsistenciaId")
            delay(300) // Simular latencia de red
            
            val existe = detallesLista.any { it.estudianteId == estudianteId && it.listaAsistenciaId == listaAsistenciaId }
            Log.d(TAG, "Asistencia ya existe: $existe")
            existe
        } catch (e: Exception) {
            Log.e(TAG, "Error al verificar asistencia existente", e)
            false
        }
    }
    
    /**
     * Guarda un detalle de lista (registro de asistencia)
     */
    suspend fun guardarDetalleLista(detalle: DetalleLista): Long? {
        return try {
            Log.d(TAG, "Guardando detalle de lista: $detalle")
            delay(800) // Simular latencia de red
            
            val nuevoId = (detallesLista.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1
            val detalleConId = detalle.copy(id = nuevoId)
            detallesLista.add(detalleConId)
            
            Log.d(TAG, "Detalle guardado con ID: $nuevoId")
            nuevoId
        } catch (e: Exception) {
            Log.e(TAG, "Error al guardar detalle de lista", e)
            null
        }
    }
    
    /**
     * Actualiza el contador de asistencia en una lista
     */
    suspend fun actualizarContadorAsistencia(idLista: Long) {
        try {
            Log.d(TAG, "Actualizando contador de asistencia para lista: $idLista")
            delay(200) // Simular latencia de red

            // CAMBIO: Contar asistencias (presente y tarde)
            val cantidadAsistencia = detallesLista.count { it.listaAsistenciaId == idLista && it.estaPresente() }

            // Actualizar la lista
            val indice = listasAsistencia.indexOfFirst { it.id == idLista }
            if (indice != -1) {
                val listaActualizada = listasAsistencia[indice].copy(cantidadAsistencia = cantidadAsistencia)
                listasAsistencia[indice] = listaActualizada
            }
            
            Log.d(TAG, "Contador actualizado - Lista: $idLista, Cantidad: $cantidadAsistencia")
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar contador de asistencia", e)
        }
    }
    
    /**
     * Obtiene los detalles de asistencia de un estudiante
     */
    suspend fun obtenerDetallesPorEstudiante(estudianteId: Long): List<DetalleLista> {
        return try {
            Log.d(TAG, "Obteniendo detalles por estudiante: $estudianteId")
            delay(600) // Simular latencia de red
            
            val resultado = detallesLista
                .filter { it.estudianteId == estudianteId }
                .sortedByDescending { it.horaEscaneada }
            
            Log.d(TAG, "Encontrados ${resultado.size} detalles para estudiante $estudianteId")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener detalles por estudiante", e)
            emptyList()
        }
    }
    
    /**
     * Obtiene las listas de asistencia por sus IDs
     */
    suspend fun obtenerListasAsistencia(idsListas: List<Long>): List<ListaAsistencia> {
        return try {
            if (idsListas.isEmpty()) return emptyList()
            
            Log.d(TAG, "Obteniendo listas de asistencia: $idsListas")
            delay(400) // Simular latencia de red
            
            val resultado = listasAsistencia.filter { it.id in idsListas }
            Log.d(TAG, "Encontradas ${resultado.size} listas de asistencia")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener listas de asistencia", e)
            emptyList()
        }
    }
    
    /**
     * Obtiene grupos por sus IDs
     */
    suspend fun obtenerGrupos(idsGrupos: List<Long>): List<Grupo> {
        return try {
            if (idsGrupos.isEmpty()) return emptyList()
            
            Log.d(TAG, "Obteniendo grupos: $idsGrupos")
            delay(300) // Simular latencia de red
            
            val resultado = grupos.filter { it.id in idsGrupos }
            Log.d(TAG, "Encontrados ${resultado.size} grupos")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener grupos", e)
            emptyList()
        }
    }
    
    /**
     * Obtiene materias por sus IDs
     */
    suspend fun obtenerMaterias(idsMaterias: List<Long>): List<Materia> {
        return try {
            if (idsMaterias.isEmpty()) return emptyList()
            
            Log.d(TAG, "Obteniendo materias: $idsMaterias")
            delay(300) // Simular latencia de red
            
            val resultado = materias.filter { it.id in idsMaterias }
            Log.d(TAG, "Encontradas ${resultado.size} materias")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener materias", e)
            emptyList()
        }
    }
    
    /**
     * Busca un estudiante por ID de usuario
     */
    suspend fun buscarEstudiantePorUsuarioId(usuarioId: Long): Estudiante? {
        return try {
            Log.d(TAG, "Buscando estudiante por usuario ID: $usuarioId")
            delay(400) // Simular latencia de red
            
            val resultado = estudiantes.firstOrNull { it.usuarioId == usuarioId }
            Log.d(TAG, "Estudiante encontrado: ${resultado?.id}")
            resultado
        } catch (e: Exception) {
            Log.e(TAG, "Error al buscar estudiante por usuario ID", e)
            null
        }
    }
}
