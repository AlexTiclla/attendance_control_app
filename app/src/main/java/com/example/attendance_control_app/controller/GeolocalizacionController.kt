package com.example.attendance_control_app.controller

import android.app.Activity
import android.location.Location
import android.util.Log
import com.example.attendance_control_app.model.services.GeolocalizacionService
import com.example.attendance_control_app.util.PermisosHelper

/**
 * Controlador para manejar funcionalidades de geolocalización
 * Implementa el patrón MVC coordinando entre vista y servicios
 */
class GeolocalizacionController(vistaParam: Activity) {
    
    companion object {
        private const val TAG = "GeolocalizacionController"
    }
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: Activity = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val geolocalizacionService: GeolocalizacionService = GeolocalizacionService(vista)
    
    /**
     * Verifica si los permisos de ubicación están concedidos
     */
    fun verificarPermisos(): Boolean {
        val permisosOtorgados = PermisosHelper.verificarPermisosUbicacion(vista)
        Log.d(TAG, "Permisos de ubicación otorgados: $permisosOtorgados")
        return permisosOtorgados
    }
    
    /**
     * Solicita permisos de ubicación al usuario
     */
    fun solicitarPermisos() {
        Log.d(TAG, "Solicitando permisos de ubicación")
        
        if (PermisosHelper.debeExplicarRazonUbicacion(vista)) {
            Log.d(TAG, "Se debe mostrar explicación al usuario")
            // La vista debería mostrar una explicación antes de solicitar permisos
        }
        
        PermisosHelper.solicitarPermisosUbicacion(vista)
    }
    
    /**
     * Maneja el resultado de la solicitud de permisos
     */
    fun manejarResultadoPermisos(grantResults: IntArray): Boolean {
        if (grantResults.isNotEmpty()) {
            val todosOtorgados = grantResults.all { it == android.content.pm.PackageManager.PERMISSION_GRANTED }
            Log.d(TAG, "Resultado de permisos - Todos otorgados: $todosOtorgados")
            return todosOtorgados
        }
        return false
    }
    
    /**
     * Obtiene la ubicación actual del usuario
     */
    fun obtenerUbicacionActual(): Location? {
        if (!verificarPermisos()) {
            Log.w(TAG, "No se pueden obtener ubicación - permisos no concedidos")
            return null
        }
        
        return geolocalizacionService.obtenerUbicacionActual()
    }
    
    /**
     * Valida si el usuario está dentro del rango permitido para registrar asistencia
     */
    fun validarUbicacionParaAsistencia(): ResultadoValidacionUbicacion {
        if (!verificarPermisos()) {
            return ResultadoValidacionUbicacion(
                valida = false,
                mensaje = "Permisos de ubicación no concedidos",
                ubicacionActual = null,
                distanciaAlAula = null
            )
        }
        
        val ubicacionActual = obtenerUbicacionActual()
        if (ubicacionActual == null) {
            return ResultadoValidacionUbicacion(
                valida = false,
                mensaje = "No se pudo obtener la ubicación actual",
                ubicacionActual = null,
                distanciaAlAula = null
            )
        }
        
        val enRango = geolocalizacionService.validarUbicacionEnRango(ubicacionActual)
        val ubicacionAula = Location("aula").apply {
            latitude = GeolocalizacionService.AULA_LATITUD
            longitude = GeolocalizacionService.AULA_LONGITUD
        }
        val distancia = geolocalizacionService.calcularDistancia(ubicacionActual, ubicacionAula)
        
        return ResultadoValidacionUbicacion(
            valida = enRango,
            mensaje = if (enRango) {
                "Ubicación válida para registrar asistencia"
            } else {
                "Debe estar dentro de ${GeolocalizacionService.RADIO_PERMITIDO}m del aula para registrar asistencia. Distancia actual: ${String.format("%.1f", distancia)}m"
            },
            ubicacionActual = ubicacionActual,
            distanciaAlAula = distancia
        )
    }
    
    /**
     * Verifica si el servicio de ubicación puede funcionar
     */
    fun puedeObtenerUbicacion(): Boolean {
        return geolocalizacionService.puedeObtenerUbicacion()
    }
    
    /**
     * Detiene las actualizaciones de ubicación
     */
    fun detenerActualizacionesUbicacion() {
        geolocalizacionService.detenerActualizacionesUbicacion()
    }
    
    /**
     * Clase para representar el resultado de validación de ubicación
     */
    data class ResultadoValidacionUbicacion(
        val valida: Boolean,
        val mensaje: String,
        val ubicacionActual: Location?,
        val distanciaAlAula: Float?
    )
}
