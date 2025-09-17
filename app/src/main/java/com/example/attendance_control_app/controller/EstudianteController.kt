package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.services.AuthService
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.student.EstudianteMainActivity

/**
 * Controlador para EstudianteMainActivity siguiendo el patrón MVC
 */
class EstudianteController(vistaParam: EstudianteMainActivity) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: EstudianteMainActivity = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val authService = AuthService()
    private val sharedPreferencesHelper = SharedPreferencesHelper(vista)
    
    init {
        authService.inicializar(sharedPreferencesHelper)
    }
    
    fun estaLogueado(): Boolean = authService.estaLogueado()
    
    fun validarSesionActual(): Boolean {
        return try {
            if (!estaLogueado()) return false
            
            val userId = authService.obtenerUsuarioId()
            val tipoUsuario = authService.obtenerTipoUsuario()
            val tipoUsuarioId = authService.obtenerIdTipoUsuario()
            
            if (userId == -1L || tipoUsuario == null || tipoUsuarioId == -1L) {
                cerrarSesion()
                return false
            }
            
            true
        } catch (e: Exception) {
            Log.e("EstudianteController", "Error al validar sesión: ${e.message}")
            cerrarSesion()
            false
        }
    }
    
    fun obtenerTipoUsuarioActual(): String? = authService.obtenerTipoUsuario()
    
    fun obtenerNombreUsuarioActual(): String? = authService.obtenerNombreUsuario()
    
    fun cerrarSesion(): Boolean {
        return try {
            Log.d("EstudianteController", "Cerrando sesión del estudiante")
            
            // Invalidar sesión en el servicio
            val invalidacionExitosa = authService.invalidarSesion()
            
            Log.i("EstudianteController", "Sesión cerrada exitosamente desde EstudianteMainActivity")
            invalidacionExitosa
            
        } catch (e: Exception) {
            Log.e("EstudianteController", "Error al cerrar sesión: ${e.message}", e)
            false
        }
    }
}
