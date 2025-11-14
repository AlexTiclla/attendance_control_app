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
import java.time.LocalTime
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
        private const val MARGEN_TOLERANCIA_MINUTOS = 1 // Margen de tolerancia para considerar "presente"
    }
    
    /**
     * Valida un código de asistencia y retorna la lista correspondiente
     */
    suspend fun validarCodigo(codigo: String): ListaAsistencia? {
        return withContext(Dispatchers.IO) {
            try {
                
                if (codigo.isBlank()) {
                    Log.w(TAG, "Código vacío")
                    return@withContext null
                }
                
                val lista = asistenciaDAO.buscarListaPorCodigo(codigo)
                if (lista == null) {
                    return@withContext null
                }
                
                // Validar que la lista esté activa (dentro del horario)
                if (!validarHorarioLista(lista)) {
                    return@withContext null
                }
                
                // Validar que la lista no esté finalizada
                if (!validarEstadoLista(lista)) {
                    return@withContext null
                }
                
                lista
            } catch (e: Exception) {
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
                // Verificar si ya registró asistencia
                val yaRegistro = asistenciaDAO.verificarAsistenciaExistente(
                    estudianteId, 
                    listaAsistencia.id!!
                )
                
                // Un estudiante no puede registrar asistencia más de una vez para la misma lista
                if (yaRegistro) { 
                    return@withContext ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Ya registraste asistencia para esta clase"
                    )
                }
                
                // Determinar estado automáticamente basándose en la hora de registro
                val estadoAsistencia = determinarEstadoAsistencia(listaAsistencia)
                
                // Crear detalle de asistencia con estado determinado automáticamente
                val detalle = DetalleLista(
                    estadoAsistencia = estadoAsistencia,
                    lugar = "${ubicacionActual.latitude}, ${ubicacionActual.longitude}",
                    horaEscaneada = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    estudianteId = estudianteId,
                    listaAsistenciaId = listaAsistencia.id
                )
                
                try {
                    
                    // Guardar el detalle
                    val detalleId = asistenciaDAO.guardarDetalleLista(detalle)
                    
                    if (detalleId == null) {
                        return@withContext ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Error al registrar asistencia"
                        )
                    }
                    
                    
                    // Actualizar contador de asistencia
                    try {
                        asistenciaDAO.actualizarContadorAsistencia(listaAsistencia.id)
                    } catch (e: Exception) {
                        // Aún así continuamos porque el detalle se guardó
                    }
          
                    // Mensaje personalizado según el estado
                    val mensajeEstado = when (estadoAsistencia) {
                        "presente" -> "Asistencia registrada: Presente ✓"
                        "tarde" -> "Asistencia registrada: Tarde (llegaste después de los $MARGEN_TOLERANCIA_MINUTOS minutos de tolerancia)"
                        else -> "Asistencia registrada exitosamente"
                    }
                    
                    ResultadoAsistencia(
                        exitoso = true,
                        mensaje = mensajeEstado,
                        detalleId = detalleId
                    )
                } catch (e: Exception) {
                    ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error al registrar asistencia: ${e.message}"
                    )
                }
            } catch (e: Exception) {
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
                
                // Obtener detalles de asistencia
                val detalles = asistenciaDAO.obtenerDetallesPorEstudiante(estudianteId)
                if (detalles.isEmpty()) {
                    return@withContext emptyList()
                }
                
                // Obtener información completa
                obtenerInformacionCompleta(detalles)
            } catch (e: Exception) {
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
                
                detallesCompletos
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
                asistenciaDAO.buscarEstudiantePorUsuarioId(usuarioId)
            } catch (e: Exception) {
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
     * Valida que la lista de asistencia esté en estado PROGRESO
     */
    private fun validarEstadoLista(lista: ListaAsistencia): Boolean {
        return lista.estado == com.example.attendance_control_app.model.entities.EstadoLista.PROGRESO
    }
    
    /**
     * Calcula la distancia entre dos ubicaciones en metros
     */
    private fun calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float {
        return ubicacion1.distanceTo(ubicacion2)
    }
    
    /**
     * Determina el estado de asistencia basándose en la hora de registro
     * - Si registra ANTES de la hora de inicio o dentro de los primeros 15 minutos: "presente"
     * - Si registra después de 15 minutos desde el inicio: "tarde"
     * 
     * @param lista La lista de asistencia con la hora de inicio
     * @return El estado de asistencia ("presente" o "tarde")
     */
    private fun determinarEstadoAsistencia(lista: ListaAsistencia): String {
        try {
            val horaActual = LocalTime.now()
            val horaInicio = LocalTime.parse(lista.horaInicio, DateTimeFormatter.ofPattern("HH:mm:ss"))
            
            // Calcular minutos transcurridos desde el inicio de la clase
            val minutosTranscurridos = java.time.Duration.between(horaInicio, horaActual).toMinutes()
            
            Log.d(TAG, "==========================================")
            Log.d(TAG, "DETERMINANDO ESTADO DE ASISTENCIA")
            Log.d(TAG, "Hora de inicio de clase: $horaInicio")
            Log.d(TAG, "Hora actual de registro: $horaActual")
            Log.d(TAG, "Minutos transcurridos desde inicio: $minutosTranscurridos")
            Log.d(TAG, "Margen de tolerancia: $MARGEN_TOLERANCIA_MINUTOS minutos")
            Log.d(TAG, "==========================================")
            
            // Lógica corregida:
            // - Si minutosTranscurridos es NEGATIVO: llegó temprano -> PRESENTE
            // - Si minutosTranscurridos es entre 0 y 15: llegó dentro del margen -> PRESENTE
            // - Si minutosTranscurridos es mayor a 15: llegó tarde -> TARDE
            
            val estado = when {
                minutosTranscurridos < 0 -> {
                    Log.d(TAG, "✓ Estado: PRESENTE (llegó ${-minutosTranscurridos} minutos antes de la hora de inicio)")
                    "presente"
                }
                minutosTranscurridos <= MARGEN_TOLERANCIA_MINUTOS -> {
                    Log.d(TAG, "✓ Estado: PRESENTE (llegó $minutosTranscurridos minutos después del inicio, dentro del margen)")
                    "presente"
                }
                else -> {
                    Log.d(TAG, "✗ Estado: TARDE (llegó $minutosTranscurridos minutos después del inicio, fuera del margen)")
                    "tarde"
                }
            }
            
            Log.d(TAG, "Estado final determinado: ${estado.uppercase()}")
            return estado
            
        } catch (e: Exception) {
            Log.e(TAG, "ERROR al determinar estado de asistencia", e)
            Log.e(TAG, "Hora de inicio recibida: ${lista.horaInicio}")
            Log.e(TAG, "Usando PRESENTE como valor por defecto")
            // En caso de error al parsear, usar presente como valor por defecto
            return "presente"
        }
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
