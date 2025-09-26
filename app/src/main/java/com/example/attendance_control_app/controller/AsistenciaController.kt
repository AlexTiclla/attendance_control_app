package com.example.attendance_control_app.controller

import android.app.Activity
import android.location.Location
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.attendance_control_app.model.services.AsistenciaServiceModel
import com.example.attendance_control_app.model.services.GeolocalizacionServiceModel
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.util.SharedPreferencesHelper

/**
 * Controlador para manejar funcionalidades de asistencia
 * Implementa el patrón MVC coordinando entre vista y servicios
 */
class AsistenciaController(vistaParam: Activity) {
    
    companion object {
        private const val TAG = "AsistenciaController"
    }
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: Activity = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val asistenciaServiceModel: AsistenciaServiceModel
    private val geolocalizacionServiceModel: GeolocalizacionServiceModel


    private val sharedPreferencesHelper: SharedPreferencesHelper
    
    init {
        // Inicializar servicios
        val asistenciaDAO = AsistenciaDAOFuncional()
        asistenciaServiceModel = AsistenciaServiceModel(asistenciaDAO)
        geolocalizacionServiceModel = GeolocalizacionServiceModel(vista)
        sharedPreferencesHelper = SharedPreferencesHelper(vista)
    }
    
    /**
     * Registra asistencia usando código manual, demostrando CU2: Registrar Asistencia con Código
     */
    fun registrarAsistenciaManual(
        codigo: String,
        onResult: (ResultadoAsistencia) -> Unit
    ) {
        if (vista is androidx.lifecycle.LifecycleOwner) {
            vista.lifecycleScope.launch {
                try {
                    
                    // Validar formato del código
                    if (!validarCodigoFormato(codigo)) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Formato de código inválido"
                        ))
                        return@launch
                    }
                    
                    // Obtener estudiante actual
                    val usuarioId = sharedPreferencesHelper.obtenerUsuarioId()
                    if (usuarioId == -1L) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se pudo identificar al usuario"
                        ))
                        return@launch
                    }
                    
                    val estudiante = asistenciaServiceModel.buscarEstudiantePorUsuarioId(usuarioId)
                    if (estudiante == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se encontró información del estudiante"
                        ))
                        return@launch
                    }
                    
                    // Validar código y obtener lista
                    val lista = asistenciaServiceModel.validarCodigo(codigo)
                    if (lista == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Código inválido, expirado o la lista ya ha sido finalizada"
                        ))
                        return@launch
                    }
                    
                    // Obtener ubicación actual
                    val ubicacionActual = geolocalizacionServiceModel.obtenerUbicacionActual()
                    if (ubicacionActual == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se pudo obtener la ubicación actual"
                        ))
                        return@launch
                    }
                    
                    // Validar ubicación
                    val ubicacionAula = crearUbicacionAula() // Crear ubicación del aula accede a los modelos>servicios de geolocalizacion
                    if (!asistenciaServiceModel.validarUbicacion(ubicacionActual, ubicacionAula)) {
                        val distancia = ubicacionActual.distanceTo(ubicacionAula)
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Debes estar dentro de 20m del aula para registrar asistencia. Distancia actual: ${String.format("%.1f", distancia)}m"
                        ))
                        return@launch
                    }
                    
                    // Registrar asistencia
                    val resultado = asistenciaServiceModel.registrarAsistencia(
                        estudiante.id!!, 
                        lista, 
                        ubicacionActual
                    )
                    
                    onResult(ResultadoAsistencia(
                        exitoso = resultado.exitoso,
                        mensaje = resultado.mensaje,
                        detalleId = resultado.detalleId
                    ))
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error en registro manual", e)
                    onResult(ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error interno al procesar el registro"
                    ))
                }
            }
        }
    }
    
    /**
     * Registra asistencia usando datos de QR
     */
    fun registrarAsistenciaQR(
        datosQR: DatosQR,
        onResult: (ResultadoAsistencia) -> Unit
    ) {
        if (vista is androidx.lifecycle.LifecycleOwner) {
            vista.lifecycleScope.launch {
                try {
                    Log.d(TAG, "Iniciando registro QR con lista ID: ${datosQR.listaId}")
                    
                    // Obtener estudiante actual
                    val usuarioId = sharedPreferencesHelper.obtenerUsuarioId()
                    if (usuarioId == -1L) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se pudo identificar al usuario"
                        ))
                        return@launch
                    }
                    
                    val estudiante = asistenciaServiceModel.buscarEstudiantePorUsuarioId(usuarioId)
                    if (estudiante == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se encontró información del estudiante"
                        ))
                        return@launch
                    }
                    
                    // Obtener lista por ID (validar que existe)
                    val asistenciaDAO = AsistenciaDAOFuncional()
                    val lista = asistenciaDAO.buscarListaPorId(datosQR.listaId)
                    if (lista == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Lista de asistencia no válida"
                        ))
                        return@launch
                    }
                    
                    // Validar que la lista esté en progreso
                    if (lista.estado == com.example.attendance_control_app.model.entities.EstadoLista.FINALIZADO) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "La lista de asistencia ya ha sido finalizada"
                        ))
                        return@launch
                    }
                    
                    // Obtener ubicación actual
                    val ubicacionActual = geolocalizacionServiceModel.obtenerUbicacionActual()
                    if (ubicacionActual == null) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "No se pudo obtener la ubicación actual"
                        ))
                        return@launch
                    }
                    
                    // Validar ubicación
                    val ubicacionAula = crearUbicacionAula()
                    if (!asistenciaServiceModel.validarUbicacion(ubicacionActual, ubicacionAula)) {
                        val distancia = ubicacionActual.distanceTo(ubicacionAula)
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Debes estar dentro de 20m del aula para registrar asistencia. Distancia actual: ${String.format("%.1f", distancia)}m"
                        ))
                        return@launch
                    }
                    
                    // Registrar asistencia
                    val resultado = asistenciaServiceModel.registrarAsistencia(
                        estudiante.id!!, 
                        lista, 
                        ubicacionActual
                    )
                    
                    onResult(ResultadoAsistencia(
                        exitoso = resultado.exitoso,
                        mensaje = resultado.mensaje,
                        detalleId = resultado.detalleId
                    ))
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error en registro QR", e)
                    onResult(ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error interno al procesar el registro"
                    ))
                }
            }
        }
    }
    
    /**
     * Obtiene el historial de asistencias del estudiante actual
     */
    fun obtenerHistorialEstudiante(onResult: (List<AsistenciaServiceModel.DetalleAsistenciaCompleto>) -> Unit) {
        if (vista is androidx.lifecycle.LifecycleOwner) {
            vista.lifecycleScope.launch {
                try {
                    Log.d(TAG, "Obteniendo historial del estudiante")
                    
                    // Obtener estudiante actual
                    val usuarioId = sharedPreferencesHelper.obtenerUsuarioId()
                    if (usuarioId == -1L) {
                        Log.w(TAG, "No se pudo identificar al usuario")
                        onResult(emptyList())
                        return@launch
                    }
                    
                    val estudiante = asistenciaServiceModel.buscarEstudiantePorUsuarioId(usuarioId)
                    if (estudiante == null) {
                        Log.w(TAG, "No se encontró información del estudiante")
                        onResult(emptyList())
                        return@launch
                    }
                    
                    // Obtener historial
                    val historial = asistenciaServiceModel.buscarAsistenciasPorEstudiante(estudiante.id!!)
                    Log.d(TAG, "Historial obtenido: ${historial.size} registros")
                    
                    onResult(historial)
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error al obtener historial", e)
                    onResult(emptyList())
                }
            }
        }
    }
    
    /**
     * Valida el formato de un código de asistencia
     */
    private fun validarCodigoFormato(codigo: String): Boolean {
        // Validación simple: código no vacío y con longitud mínima
        return codigo.trim().length >= 6
    }
    
    /**
     * Crea un objeto Location con las coordenadas del aula
     */
    private fun crearUbicacionAula(): Location {
        val ubicacionAula = Location("aula")
        ubicacionAula.latitude = GeolocalizacionServiceModel.AULA_LATITUD
        ubicacionAula.longitude = GeolocalizacionServiceModel.AULA_LONGITUD
        return ubicacionAula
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
     * Clase para representar datos extraídos de un código QR
     */
    data class DatosQR(
        val listaId: Long,
        val fecha: String,
        val grupoId: Long
    )
}
