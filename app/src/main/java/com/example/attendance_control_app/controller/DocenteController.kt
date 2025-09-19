package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.services.AuthServiceModel
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.teacher.DocenteMainView

/**
 * Controlador para DocenteMainActivity siguiendo el patrón MVC
 */
class DocenteController(vistaParam: DocenteMainView) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: DocenteMainView = vistaParam
    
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
            Log.e("DocenteController", "Error al validar sesión: ${e.message}")
            cerrarSesion()
            false
        }
    }
    
    fun obtenerTipoUsuarioActual(): String? = authServiceModel.obtenerTipoUsuario()
    
    fun obtenerNombreUsuarioActual(): String? = authServiceModel.obtenerNombreUsuario()
    
    fun cerrarSesion(): Boolean {
        return try {
            Log.d("DocenteController", "Cerrando sesión del docente")
            
            // Invalidar sesión en el servicio
            val invalidacionExitosa = authServiceModel.invalidarSesion()
            
            Log.i("DocenteController", "Sesión cerrada exitosamente desde DocenteMainActivity")
            invalidacionExitosa
            
        } catch (e: Exception) {
            Log.e("DocenteController", "Error al cerrar sesión: ${e.message}", e)
            false
        }
    }
}
