package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.entities.Grupo
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Materia
import com.example.attendance_control_app.model.services.JustificacionService
import com.example.attendance_control_app.view.student.JustificarAsistenciaView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Controlador para gestionar la lógica de presentación de justificación de asistencia.
 * 
 * Responsabilidades:
 * - Validar entradas del usuario
 * - Coordinar llamadas entre Vista y Modelo
 * - Manejar estados de la UI (carga, éxito, error)
 * - Transformar datos del modelo para la vista
 * 
 * Arquitectura MVC:
 * - El controlador tiene una referencia directa a la vista (sin interfaz)
 * - Coordina las interacciones entre el modelo y la vista
 * 
 * @property justificacionService Servicio de lógica de negocio de justificaciones
 * @property asistenciaDAO DAO para operaciones de asistencia
 * @property view Referencia directa a la vista (JustificarAsistenciaView)
 */
class JustificacionController(
    private val justificacionService: JustificacionService,
    private val asistenciaDAO: AsistenciaDAOFuncional,
    private val view: JustificarAsistenciaView
) {
    
    companion object {
        private const val TAG = "JustificacionController"
    }
    
    // Cache de datos
    private var listasActivasConDetalles = emptyList<Pair<ListaAsistencia, Any>>()
    private var gruposMap: Map<Long, Grupo> = emptyMap()
    private var materiasMap: Map<Long, Materia> = emptyMap()
    
    /**
     * Carga las listas de asistencia activas para el estudiante
     * y las muestra en la vista mediante el spinner.
     * 
     * @param estudianteId ID del estudiante actual
     */
    suspend fun cargarListasActivas(estudianteId: Long) {
        withContext(Dispatchers.Main) {
            view.habilitarControles(false)
        }
        
        try {
            // Obtener listas activas con detalles desde el modelo
            listasActivasConDetalles = asistenciaDAO.obtenerListasActivasConDetalles(estudianteId)
            
            if (listasActivasConDetalles.isEmpty()) {
                withContext(Dispatchers.Main) {
                    view.mostrarError("No hay listas de asistencia activas disponibles para justificar")
                    view.cerrarVista()
                }
                return
            }
            
            // Obtener información de grupos y materias
            val idsGrupos = listasActivasConDetalles.map { it.first.grupoId }.distinct()
            val grupos = asistenciaDAO.obtenerGrupos(idsGrupos)
            gruposMap = grupos.associateBy { it.id!! }
            
            val idsMaterias = grupos.map { it.materiaId }.distinct()
            val materias = asistenciaDAO.obtenerMaterias(idsMaterias)
            materiasMap = materias.associateBy { it.id!! }
            
            // Transformar datos para la vista
            val items = mutableListOf<String>("Selecciona una lista de asistencia...")
            listasActivasConDetalles.forEach { (lista, _) ->
                val grupo = gruposMap[lista.grupoId]
                val materia = grupo?.let { materiasMap[it.materiaId] }
                val texto = buildString {
                    append("${lista.fecha} - ")
                    materia?.let { append("${it.sigla} - ") }
                    grupo?.let { append(it.nombre) }
                    append(" (${lista.horaInicio} - ${lista.horaFin})")
                }
                items.add(texto)
            }
            
            // Actualizar vista
            withContext(Dispatchers.Main) {
                view.configurarSpinner(items)
                view.habilitarControles(true)
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar listas activas: ${e.message}", e)
            withContext(Dispatchers.Main) {
                view.mostrarError("Error al cargar las listas de asistencia: ${e.message}")
                view.cerrarVista()
            }
        }
    }
    
    /**
     * Valida los datos de entrada de la justificación
     * 
     * @param posicionSeleccionada Posición seleccionada en el spinner
     * @param tieneFoto Indica si se ha seleccionado una foto
     * @param descripcion Texto de la descripción ingresada
     * @return true si todos los datos son válidos, false en caso contrario
     */
    fun validarEntradas(
        posicionSeleccionada: Int,
        tieneFoto: Boolean,
        descripcion: String
    ): Boolean {
        // Validar lista de asistencia seleccionada
        if (posicionSeleccionada == 0 || posicionSeleccionada > listasActivasConDetalles.size) {
            view.mostrarErrorValidacion("lista", "Por favor selecciona una lista de asistencia")
            return false
        }
        
        // Validar foto
        if (!tieneFoto) {
            view.mostrarErrorValidacion("foto", "Por favor selecciona o toma una foto")
            return false
        }
        
        // Validar descripción no vacía
        if (descripcion.isBlank()) {
            view.mostrarErrorValidacion("descripcion", "Por favor describe el motivo")
            return false
        }
        
        // Validar longitud mínima de descripción
        if (descripcion.trim().length < 10) {
            view.mostrarErrorValidacion("descripcion", "La descripción debe tener al menos 10 caracteres")
            return false
        }
        
        return true
    }
    
    /**
     * Obtiene el ID de la lista de asistencia seleccionada en el spinner
     * 
     * @param posicionSeleccionada Posición seleccionada en el spinner
     * @return ID de la lista de asistencia, o null si no es válida
     */
    fun obtenerListaAsistenciaSeleccionada(posicionSeleccionada: Int): Long? {
        if (posicionSeleccionada <= 0 || posicionSeleccionada > listasActivasConDetalles.size) {
            return null
        }
        return listasActivasConDetalles[posicionSeleccionada - 1].first.id
    }
    
    /**
     * Envía la justificación al servidor
     * Coordina la llamada al servicio y maneja los resultados para actualizar la vista
     * 
     * @param estudianteId ID del estudiante que justifica
     * @param listaAsistenciaId ID de la lista de asistencia
     * @param fotoUri URI de la foto subida al servidor
     * @param descripcion Descripción del motivo de justificación
     */
    suspend fun enviarJustificacion(
        estudianteId: Int,
        listaAsistenciaId: Long,
        fotoUri: String,
        descripcion: String
    ) {
        withContext(Dispatchers.Main) {
            view.mostrarCargando("Enviando justificación...")
        }
        
        try {
            // Llamar al servicio del modelo
            val resultado = justificacionService.enviarJustificacionPorLista(
                estudianteId = estudianteId,
                listaAsistenciaId = listaAsistenciaId,
                fotoUri = fotoUri,
                descripcion = descripcion
            )
            
            // Actualizar vista según el resultado
            withContext(Dispatchers.Main) {
                view.ocultarCargando()
                
                if (resultado.exitoso) {
                    view.mostrarExito(resultado.mensaje)
                    view.mostrarDialogoExito(
                        "Tu justificación ha sido enviada exitosamente. El docente la revisará."
                    )
                } else {
                    view.mostrarError("Error: ${resultado.mensaje}")
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al enviar justificación: ${e.message}", e)
            withContext(Dispatchers.Main) {
                view.ocultarCargando()
                view.mostrarError("Error al procesar la justificación: ${e.message}")
            }
        }
    }
    
    /**
     * Maneja el evento de cancelación de la justificación
     * Puede agregar lógica adicional si es necesario (ej: limpiar datos temporales)
     */
    fun cancelarJustificacion() {
        Log.d(TAG, "Justificación cancelada por el usuario")
        view.cerrarVista()
    }
}

