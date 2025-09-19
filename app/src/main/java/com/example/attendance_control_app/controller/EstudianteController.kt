package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.services.AuthServiceModel
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.student.EstudianteMainView

/**
 * Controlador para EstudianteMainActivity siguiendo el patrón MVC
 */
class EstudianteController(vistaParam: EstudianteMainView) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: EstudianteMainView = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val authServiceModel = AuthServiceModel()
    private val sharedPreferencesHelper = SharedPreferencesHelper(vista)
    
    init {
        authServiceModel.inicializar(sharedPreferencesHelper)
    }
    
    fun estaLogueado(): Boolean = authServiceModel.estaLogueado()
    
    fun validarSesionActual(): Boolean {
        return try {
            if (!estaLogueado()) return false
            
            val userId = authServiceModel.obtenerUsuarioId()
            val tipoUsuario = authServiceModel.obtenerTipoUsuario()
            val tipoUsuarioId = authServiceModel.obtenerIdTipoUsuario()
            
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
    
    fun obtenerTipoUsuarioActual(): String? = authServiceModel.obtenerTipoUsuario()
    
    fun obtenerNombreUsuarioActual(): String? = authServiceModel.obtenerNombreUsuario()
    
    fun cerrarSesion(): Boolean {
        return try {
            Log.d("EstudianteController", "Cerrando sesión del estudiante")
            
            // Invalidar sesión en el servicio
            val invalidacionExitosa = authServiceModel.invalidarSesion()
            
            Log.i("EstudianteController", "Sesión cerrada exitosamente desde EstudianteMainActivity")
            invalidacionExitosa
            
        } catch (e: Exception) {
            Log.e("EstudianteController", "Error al cerrar sesión: ${e.message}", e)
            false
        }
    }
}
