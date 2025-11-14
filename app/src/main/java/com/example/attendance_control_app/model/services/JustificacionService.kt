package com.example.attendance_control_app.model.services

import android.util.Log
import com.example.attendance_control_app.model.data.JustificacionDAO
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.entities.Justificacion
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.TipoOperacionEstado
import com.example.attendance_control_app.model.entities.estados.EstadoJustificado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

/**
 * Resultado de una operación de justificación
 */
data class ResultadoJustificacion(
    val exitoso: Boolean,
    val mensaje: String,
    val justificacion: Justificacion? = null
)

/**
 * Servicio para manejar lógica de negocio de justificaciones
 */
class JustificacionService(
    private val justificacionDAO: JustificacionDAO,
    private val asistenciaDAO: AsistenciaDAOFuncional
) {
    
    companion object {
        private const val TAG = "JustificacionService"
    }
    
    /**
     * Envía una justificación de asistencia usando el ID de la lista de asistencia
     * Crea automáticamente el detalle_lista si no existe
     * 
     * @param estudianteId ID del estudiante que justifica
     * @param listaAsistenciaId ID de la lista de asistencia a justificar
     * @param fotoUri URI de la foto de la justificación
     * @param descripcion Descripción del motivo de la justificación
     * @return ResultadoJustificacion con el resultado de la operación
     */
    suspend fun enviarJustificacionPorLista(
        estudianteId: Int,
        listaAsistenciaId: Long,
        fotoUri: String,
        descripcion: String
    ): ResultadoJustificacion {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Enviando justificación - Estudiante: $estudianteId, Lista: $listaAsistenciaId")
                
                // 1. Validar datos
                val validacion = validarDatos(estudianteId, listaAsistenciaId.toInt(), fotoUri, descripcion)
                if (!validacion.exitoso) {
                    return@withContext validacion
                }
                
                // 2. Buscar si existe un detalle_lista para este estudiante y esta lista
                val detalleExistente = buscarOCrearDetalleLista(estudianteId.toLong(), listaAsistenciaId)
                if (detalleExistente == null) {
                    Log.e(TAG, "Error al obtener o crear el detalle de lista")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Error al procesar el registro de asistencia"
                    )
                }
                
                val detalleListaId = detalleExistente.id!!.toInt()
                
                // 3. Validar que no haya marcado asistencia previamente
                // Si ya marcó presente o tarde, NO puede justificar
                if (detalleExistente.estadoAsistencia == "presente") {
                    Log.w(TAG, "El estudiante ya marcó asistencia como PRESENTE")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Ya registraste asistencia como PRESENTE. No puedes justificar."
                    )
                }
                
                if (detalleExistente.estadoAsistencia == "tarde") {
                    Log.w(TAG, "El estudiante ya marcó asistencia como TARDE")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Ya registraste asistencia como TARDE. No puedes justificar."
                    )
                }
                
                // 4. Verificar que no existe ya una justificación para este detalle
                val existeJustificacion = justificacionDAO.existeJustificacion(detalleListaId)
                if (existeJustificacion) {
                    Log.w(TAG, "Ya existe una justificación para esta lista de asistencia")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Ya enviaste una justificación para esta lista de asistencia"
                    )
                }
                
                // 5. Crear la justificación
                val justificacion = Justificacion(
                    estudianteId = estudianteId,
                    detalleListaId = detalleListaId,
                    fotoUri = fotoUri,
                    descripcion = descripcion,
                    fechaJustificacion = LocalDateTime.now()
                )
                
                // 6. Usar el patrón State para actualizar el estado mediante request()
                // Esto es consistente con el patrón genérico: Context.request() delega a State.handle()
                val resultado = detalleExistente.request(
                    operacion = TipoOperacionEstado.JUSTIFICAR_ASISTENCIA,
                    justificacion = justificacion
                )
                
                if (!resultado.exitoso) {
                    Log.e(TAG, "Error al procesar justificación: ${resultado.mensaje}")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = resultado.mensaje
                    )
                }
                
                // 7. Guardar justificación en la BD
                val guardado = justificacionDAO.guardarJustificacion(justificacion)
                if (!guardado) {
                    Log.e(TAG, "Error al guardar la justificación en la BD")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Error al guardar la justificación"
                    )
                }
                
                // 8. Actualizar estado de asistencia usando el estado resultante del patrón State
                val detalleActualizado = detalleExistente.cambiarEstado(resultado.estadoResultante)
                val estadoActualizado = asistenciaDAO.actualizarDetalleLista(detalleActualizado)
                if (!estadoActualizado) {
                    Log.w(TAG, "La justificación se guardó pero no se pudo actualizar el estado")
                    // No fallamos aquí, la justificación ya está guardada
                }
                
                Log.d(TAG, "Justificación enviada exitosamente")
                return@withContext ResultadoJustificacion(
                    exitoso = true,
                    mensaje = resultado.mensaje,
                    justificacion = justificacion
                )
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al enviar justificación: ${e.message}", e)
                return@withContext ResultadoJustificacion(
                    exitoso = false,
                    mensaje = "Error al procesar la justificación: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Busca el detalle_lista para un estudiante y lista, o lo crea si no existe
     * 
     * @param estudianteId ID del estudiante
     * @param listaAsistenciaId ID de la lista de asistencia
     * @return El detalle_lista encontrado o creado, o null si hubo un error
     */
    private suspend fun buscarOCrearDetalleLista(estudianteId: Long, listaAsistenciaId: Long): DetalleLista? {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Buscar detalles existentes del estudiante
                val detalles = asistenciaDAO.obtenerDetallesPorEstudiante(estudianteId)
                val detalleExistente = detalles.firstOrNull { it.listaAsistenciaId == listaAsistenciaId }
                
                if (detalleExistente != null) {
                    Log.d(TAG, "Detalle_lista existente encontrado: ${detalleExistente.id}")
                    return@withContext detalleExistente
                }
                
                // 2. No existe, crear uno nuevo con estado "ausente"
                Log.d(TAG, "No existe detalle_lista, creando uno nuevo con estado 'ausente'")
                val nuevoDetalle = DetalleLista(
                    id = null,
                    estadoAsistencia = "ausente",
                    lugar = "Sin ubicación",
                    horaEscaneada = LocalDateTime.now().toString(),
                    estudianteId = estudianteId,
                    listaAsistenciaId = listaAsistenciaId
                )
                
                // 3. Guardar en la BD
                val idNuevo = asistenciaDAO.guardarDetalleLista(nuevoDetalle)
                if (idNuevo == null) {
                    Log.e(TAG, "Error al crear el detalle_lista")
                    return@withContext null
                }
                
                // 4. Recuperar el detalle recién creado
                val detalleCreado = asistenciaDAO.buscarDetalleListaPorId(idNuevo)
                Log.d(TAG, "Detalle_lista creado con ID: $idNuevo")
                detalleCreado
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al buscar o crear detalle_lista: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * Envía una justificación de asistencia (MÉTODO ANTERIOR - DEPRECADO)
     * 
     * @param estudianteId ID del estudiante que justifica
     * @param detalleListaId ID del detalle de lista asociado
     * @param fotoUri URI de la foto de la justificación
     * @param descripcion Descripción del motivo de la justificación
     * @return ResultadoJustificacion con el resultado de la operación
     */
    @Deprecated("Usar enviarJustificacionPorLista en su lugar")
    suspend fun enviarJustificacion(
        estudianteId: Int,
        detalleListaId: Int,
        fotoUri: String,
        descripcion: String
    ): ResultadoJustificacion {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Enviando justificación - Estudiante: $estudianteId, Detalle: $detalleListaId")
                
                // 1. Validar datos
                val validacion = validarDatos(estudianteId, detalleListaId, fotoUri, descripcion)
                if (!validacion.exitoso) {
                    return@withContext validacion
                }
                
                // 2. Verificar que el detalle_lista existe, si no existe, crearlo automáticamente
                var detalleLista = asistenciaDAO.buscarDetalleListaPorId(detalleListaId.toLong())
                
                // Si no existe el detalle, significa que el estudiante nunca registró asistencia
                // Crear un registro con estado "ausente" automáticamente
                if (detalleLista == null) {
                    Log.d(TAG, "No existe detalle para el estudiante, creando uno con estado 'ausente'")
                    
                    // Crear detalle con estado ausente
                    val nuevoDetalle = DetalleLista(
                        id = null,
                        estadoAsistencia = "ausente",
                        lugar = "Sin ubicación",
                        horaEscaneada = java.time.LocalDateTime.now().toString(),
                        estudianteId = estudianteId.toLong(),
                        listaAsistenciaId = detalleListaId.toLong()
                    )
                    
                    // Guardar el detalle en la BD
                    val idNuevoDetalle = asistenciaDAO.guardarDetalleLista(nuevoDetalle)
                    if (idNuevoDetalle == null) {
                        Log.e(TAG, "Error al crear el detalle de lista para justificar")
                        return@withContext ResultadoJustificacion(
                            exitoso = false,
                            mensaje = "Error al crear el registro de asistencia"
                        )
                    }
                    
                    // Buscar el detalle recién creado
                    detalleLista = asistenciaDAO.buscarDetalleListaPorId(idNuevoDetalle)
                    if (detalleLista == null) {
                        Log.e(TAG, "Error al recuperar el detalle recién creado")
                        return@withContext ResultadoJustificacion(
                            exitoso = false,
                            mensaje = "Error al crear el registro de asistencia"
                        )
                    }
                    
                    Log.d(TAG, "Detalle creado con ID: $idNuevoDetalle")
                }
                
                // 3. Verificar que el detalle_lista pertenece al estudiante
                if (detalleLista.estudianteId != estudianteId.toLong()) {
                    Log.e(TAG, "El detalle_lista no pertenece al estudiante")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "No tienes permiso para justificar esta asistencia"
                    )
                }
                
                // 4. Verificar que no existe ya una justificación para este detalle
                val existeJustificacion = justificacionDAO.existeJustificacion(detalleListaId)
                if (existeJustificacion) {
                    Log.w(TAG, "Ya existe una justificación para este detalle_lista")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Ya existe una justificación para esta asistencia"
                    )
                }
                
                // 5. Crear la justificación
                val justificacion = Justificacion(
                    estudianteId = estudianteId,
                    detalleListaId = detalleListaId,
                    fotoUri = fotoUri,
                    descripcion = descripcion,
                    fechaJustificacion = LocalDateTime.now()
                )
                
                // 6. Guardar justificación en la BD
                val guardado = justificacionDAO.guardarJustificacion(justificacion)
                if (!guardado) {
                    Log.e(TAG, "Error al guardar la justificación en la BD")
                    return@withContext ResultadoJustificacion(
                        exitoso = false,
                        mensaje = "Error al guardar la justificación"
                    )
                }
                
                // 7. Actualizar estado de asistencia a 'justificado'
                val estadoActualizado = actualizarEstadoAsistencia(detalleListaId)
                if (!estadoActualizado) {
                    Log.w(TAG, "La justificación se guardó pero no se pudo actualizar el estado")
                    // No fallamos aquí, la justificación ya está guardada
                }
                
                Log.d(TAG, "Justificación enviada exitosamente")
                return@withContext ResultadoJustificacion(
                    exitoso = true,
                    mensaje = "Justificación enviada correctamente",
                    justificacion = justificacion
                )
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al enviar justificación: ${e.message}", e)
                return@withContext ResultadoJustificacion(
                    exitoso = false,
                    mensaje = "Error al procesar la justificación: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Obtiene una justificación por el ID del detalle de lista
     * 
     * @param detalleListaId ID del detalle de lista
     * @return La justificación encontrada o null si no existe
     */
    suspend fun obtenerJustificacion(detalleListaId: Int): Justificacion? {
        return withContext(Dispatchers.IO) {
            try {
                justificacionDAO.obtenerJustificacionPorDetalleId(detalleListaId)
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener justificación: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * Obtiene todas las justificaciones de un estudiante
     * 
     * @param estudianteId ID del estudiante
     * @return Lista de justificaciones del estudiante
     */
    suspend fun obtenerJustificacionesPorEstudiante(estudianteId: Int): List<Justificacion> {
        return withContext(Dispatchers.IO) {
            try {
                justificacionDAO.obtenerJustificacionesPorEstudiante(estudianteId)
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener justificaciones: ${e.message}", e)
                emptyList()
            }
        }
    }
    
    /**
     * Valida los datos de la justificación
     */
    private fun validarDatos(
        estudianteId: Int,
        detalleListaId: Int,
        fotoUri: String,
        descripcion: String
    ): ResultadoJustificacion {
        // Validar estudianteId
        if (estudianteId <= 0) {
            return ResultadoJustificacion(
                exitoso = false,
                mensaje = "ID de estudiante no válido"
            )
        }
        
        // Validar detalleListaId
        if (detalleListaId <= 0) {
            return ResultadoJustificacion(
                exitoso = false,
                mensaje = "ID de detalle de lista no válido"
            )
        }
        
        // Validar fotoUri
        if (fotoUri.isBlank()) {
            return ResultadoJustificacion(
                exitoso = false,
                mensaje = "La foto es obligatoria"
            )
        }
        
        // Validar descripción
        if (descripcion.isBlank()) {
            return ResultadoJustificacion(
                exitoso = false,
                mensaje = "La descripción es obligatoria"
            )
        }
        
        // Validar longitud mínima de descripción (10 caracteres según BD)
        if (descripcion.trim().length < 10) {
            return ResultadoJustificacion(
                exitoso = false,
                mensaje = "La descripción debe tener al menos 10 caracteres"
            )
        }
        
        return ResultadoJustificacion(exitoso = true, mensaje = "Validación exitosa")
    }
    
    /**
     * Actualiza el estado de asistencia a 'justificado'
     */
    private suspend fun actualizarEstadoAsistencia(detalleListaId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Obtener el detalle actual
                val detalle = asistenciaDAO.buscarDetalleListaPorId(detalleListaId.toLong())
                if (detalle == null) {
                    Log.e(TAG, "No se encontró el detalle_lista para actualizar")
                    return@withContext false
                }
                
                // Crear nuevo detalle con estado 'justificado'
                val detalleActualizado = detalle.copy(
                    estadoAsistencia = "justificado"
                )
                
                // Actualizar en la BD
                val actualizado = asistenciaDAO.actualizarDetalleLista(detalleActualizado)
                
                if (actualizado) {
                    Log.d(TAG, "Estado de asistencia actualizado a 'justificado'")
                } else {
                    Log.w(TAG, "No se pudo actualizar el estado de asistencia")
                }
                
                actualizado
            } catch (e: Exception) {
                Log.e(TAG, "Error al actualizar estado de asistencia: ${e.message}", e)
                false
            }
        }
    }
}

