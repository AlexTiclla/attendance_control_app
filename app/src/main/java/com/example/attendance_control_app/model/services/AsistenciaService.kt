package com.example.attendance_control_app.model.services

import android.location.Location
import android.util.Log
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.entities.Grupo
import com.example.attendance_control_app.model.entities.Materia
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Servicio para manejar lógica de negocio de asistencia
 */
class AsistenciaService(private val asistenciaDAO: AsistenciaDAOFuncional) {
    
    companion object {
        private const val TAG = "AsistenciaService"
        private const val RADIO_PERMITIDO = 20.0f // 20 metros
    }
    
    /**
     * Valida un código de asistencia y retorna la lista correspondiente
     */
    suspend fun validarCodigo(codigo: String): ListaAsistencia? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Validando código: $codigo")
                
                if (codigo.isBlank()) {
                    Log.w(TAG, "Código vacío")
                    return@withContext null
                }
                
                val lista = asistenciaDAO.buscarListaPorCodigo(codigo)
                if (lista == null) {
                    Log.w(TAG, "No se encontró lista con código: $codigo")
                    return@withContext null
                }
                
                // Validar que la lista esté activa (dentro del horario)
                if (!validarHorarioLista(lista)) {
                    Log.w(TAG, "Lista fuera del horario permitido")
                    return@withContext null
                }
                
                Log.d(TAG, "Código válido - Lista ID: ${lista.id}")
                lista
            } catch (e: Exception) {
                Log.e(TAG, "Error al validar código", e)
                null
            }
        }
    }
    
    /**
     * Valida que la ubicación actual esté dentro del rango permitido
     */
    fun validarUbicacion(ubicacionActual: Location, ubicacionClase: Location): Boolean {
        val distancia = calcularDistancia(ubicacionActual, ubicacionClase)
        val valida = distancia <= RADIO_PERMITIDO
        
        Log.d(TAG, "Validación de ubicación - Distancia: ${distancia}m, Válida: $valida")
        return valida
    }
    
    /**
     * Registra la asistencia de un estudiante
     */
    suspend fun registrarAsistencia(
        estudianteId: Long, 
        listaAsistencia: ListaAsistencia, 
        ubicacionActual: Location
    ): ResultadoAsistencia {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Registrando asistencia - Estudiante: $estudianteId, Lista: ${listaAsistencia.id}")
                
                // Verificar si ya registró asistencia
                val yaRegistro = asistenciaDAO.verificarAsistenciaExistente(
                    estudianteId, 
                    listaAsistencia.id!!
                )
                
                if (yaRegistro) {
                    Log.w(TAG, "El estudiante ya registró asistencia en esta lista")
                    return@withContext ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Ya registraste asistencia para esta clase"
                    )
                }
                
                // Crear detalle de asistencia
                val detalle = DetalleLista(
                    presente = true,
                    lugar = "${ubicacionActual.latitude}, ${ubicacionActual.longitude}",
                    horaEscaneada = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    estudianteId = estudianteId,
                    listaAsistenciaId = listaAsistencia.id
                )
                
                // Guardar el detalle
                val detalleId = asistenciaDAO.guardarDetalleLista(detalle)
                if (detalleId == null) {
                    Log.e(TAG, "Error al guardar detalle de asistencia")
                    return@withContext ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error al registrar asistencia"
                    )
                }
                
                // Actualizar contador de asistencia
                asistenciaDAO.actualizarContadorAsistencia(listaAsistencia.id)
                
                Log.d(TAG, "Asistencia registrada exitosamente - Detalle ID: $detalleId")
                ResultadoAsistencia(
                    exitoso = true,
                    mensaje = "Asistencia registrada exitosamente",
                    detalleId = detalleId
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error al registrar asistencia", e)
                ResultadoAsistencia(
                    exitoso = false,
                    mensaje = "Error interno al registrar asistencia"
                )
            }
        }
    }
    
    /**
     * Obtiene el historial de asistencias de un estudiante
     */
    suspend fun buscarAsistenciasPorEstudiante(estudianteId: Long): List<DetalleAsistenciaCompleto> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Buscando asistencias del estudiante: $estudianteId")
                
                // Obtener detalles de asistencia
                val detalles = asistenciaDAO.obtenerDetallesPorEstudiante(estudianteId)
                if (detalles.isEmpty()) {
                    Log.d(TAG, "No se encontraron asistencias para el estudiante")
                    return@withContext emptyList()
                }
                
                // Obtener información completa
                obtenerInformacionCompleta(detalles)
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar asistencias por estudiante", e)
                emptyList()
            }
        }
    }
    
    /**
     * Obtiene información completa de las asistencias incluyendo datos de lista, grupo y materia
     */
    suspend fun obtenerInformacionCompleta(detalles: List<DetalleLista>): List<DetalleAsistenciaCompleto> {
        return withContext(Dispatchers.IO) {
            try {
                if (detalles.isEmpty()) return@withContext emptyList()
                
                // Obtener IDs únicos de listas
                val idsListas = detalles.map { it.listaAsistenciaId }.distinct()
                
                // Obtener listas de asistencia
                val listas = asistenciaDAO.obtenerListasAsistencia(idsListas)
                val mapaListas = listas.associateBy { it.id!! }
                
                // Obtener IDs únicos de grupos
                val idsGrupos = listas.map { it.grupoId }.distinct()
                
                // Obtener grupos
                val grupos = asistenciaDAO.obtenerGrupos(idsGrupos)
                val mapaGrupos = grupos.associateBy { it.id!! }
                
                // Obtener IDs únicos de materias
                val idsMaterias = grupos.map { it.materiaId }.distinct()
                
                // Obtener materias
                val materias = asistenciaDAO.obtenerMaterias(idsMaterias)
                val mapaMaterias = materias.associateBy { it.id!! }
                
                // Crear lista completa
                val detallesCompletos = detalles.mapNotNull { detalle ->
                    val lista = mapaListas[detalle.listaAsistenciaId]
                    if (lista != null) {
                        val grupo = mapaGrupos[lista.grupoId]
                        val materia = if (grupo != null) mapaMaterias[grupo.materiaId] else null
                        
                        DetalleAsistenciaCompleto(
                            detalle = detalle,
                            lista = lista,
                            grupo = grupo,
                            materia = materia
                        )
                    } else null
                }
                
                Log.d(TAG, "Información completa obtenida: ${detallesCompletos.size} registros")
                detallesCompletos
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener información completa", e)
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
                asistenciaDAO.buscarEstudiantePorUsuarioId(usuarioId)
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar estudiante por usuario ID", e)
                null
            }
        }
    }
    
    /**
     * Valida que la lista de asistencia esté dentro del horario permitido
     */
    private fun validarHorarioLista(lista: ListaAsistencia): Boolean {
        // Por ahora, simplemente validamos que exista
        // En el futuro se puede agregar validación de horarios específicos
        return lista.id != null
    }
    
    /**
     * Calcula la distancia entre dos ubicaciones en metros
     */
    private fun calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float {
        return ubicacion1.distanceTo(ubicacion2)
    }
    
    /**
     * Clase para representar el resultado de un registro de asistencia
     */
    data class ResultadoAsistencia(
        val exitoso: Boolean,
        val mensaje: String,
        val detalleId: Long? = null
    )
    
    /**
     * Clase para representar un detalle de asistencia con información completa
     */
    data class DetalleAsistenciaCompleto(
        val detalle: DetalleLista,
        val lista: ListaAsistencia,
        val grupo: Grupo?,
        val materia: Materia?
    )
}
