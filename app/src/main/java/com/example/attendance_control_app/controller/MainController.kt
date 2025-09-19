package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.MainActivity
import com.example.attendance_control_app.model.services.AuthServiceModel
import com.example.attendance_control_app.util.SharedPreferencesHelper

/**
 * Controlador principal que actúa como intermediario entre MainActivity y el modelo
 * Maneja la lógica de verificación de sesión y redirección siguiendo el patrón MVC
 * 
 * Según el patrón MVC:
 * - Tiene una instancia de la vista (MainActivity)
 * - Tiene una instancia del modelo (AuthService)
 */
class MainController(vistaParam: MainActivity) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: MainActivity = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val authServiceModel = AuthServiceModel()
    private val sharedPreferencesHelper = SharedPreferencesHelper(vista)
    
    init {
        // Inicializar el servicio con el helper de SharedPreferences
        authServiceModel.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Verifica si hay una sesión activa
     * @return true si el usuario está logueado
     */
    fun estaLogueado(): Boolean {
        return try {
            authServiceModel.estaLogueado()
        } catch (e: Exception) {
            Log.e("MainController", "Error al verificar sesión: ${e.message}")
            false
        }
    }
    
    /**
     * Obtiene el tipo de usuario de la sesión actual
     * @return Tipo de usuario ("ESTUDIANTE" o "DOCENTE") o null si no hay sesión
     */
    fun obtenerTipoUsuarioActual(): String? {
        return try {
            if (estaLogueado()) {
                authServiceModel.obtenerTipoUsuario()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("MainController", "Error al obtener tipo de usuario: ${e.message}")
            null
        }
    }
    
    /**
     * Obtiene el ID del usuario de la sesión actual
     * @return ID del usuario o -1 si no hay sesión
     */
    fun obtenerIdUsuarioActual(): Long {
        return try {
            if (estaLogueado()) {
                authServiceModel.obtenerUsuarioId()
            } else {
                -1L
            }
        } catch (e: Exception) {
            Log.e("MainController", "Error al obtener ID de usuario: ${e.message}")
            -1L
        }
    }
    
    /**
     * Obtiene el ID específico del tipo de usuario (estudiante_id o docente_id)
     * @return ID del tipo de usuario o -1 si no hay sesión
     */
    fun obtenerIdTipoUsuarioActual(): Long {
        return try {
            if (estaLogueado()) {
                authServiceModel.obtenerIdTipoUsuario()
            } else {
                -1L
            }
        } catch (e: Exception) {
            Log.e("MainController", "Error al obtener ID tipo usuario: ${e.message}")
            -1L
        }
    }
    
    /**
     * Cierra la sesión del usuario actual
     * @return true si la operación fue exitosa
     */
    fun cerrarSesion(): Boolean {
        return try {
            Log.d("MainController", "Cerrando sesión del usuario")
            
            // Invalidar sesión en el servicio
            val invalidacionExitosa = authServiceModel.invalidarSesion()
            
            Log.i("MainController", "Sesión cerrada exitosamente desde MainActivity")
            invalidacionExitosa
            
        } catch (e: Exception) {
            Log.e("MainController", "Error al cerrar sesión: ${e.message}", e)
            false
        }
    }
    
    /**
     * Valida la sesión actual y la renueva si es necesario
     * @return true si la sesión es válida
     */
    fun validarSesionActual(): Boolean {
        return try {
            if (!estaLogueado()) {
                return false
            }
            
            // Verificar que todos los datos de sesión estén presentes
            val userId = obtenerIdUsuarioActual()
            val tipoUsuario = obtenerTipoUsuarioActual()
            val tipoUsuarioId = obtenerIdTipoUsuarioActual()
            
            if (userId == -1L || tipoUsuario == null || tipoUsuarioId == -1L) {
                Log.w("MainController", "Datos de sesión incompletos, cerrando sesión")
                cerrarSesion()
                return false
            }
            
            Log.d("MainController", "Sesión válida para usuario ID: $userId")
            true
            
        } catch (e: Exception) {
            Log.e("MainController", "Error al validar sesión: ${e.message}")
            cerrarSesion()
            false
        }
    }
    
    /**
     * Obtiene el nombre completo del usuario actual
     * @return Nombre del usuario o null si no hay sesión
     */
    fun obtenerNombreUsuarioActual(): String? {
        return try {
            if (estaLogueado()) {
                authServiceModel.obtenerNombreUsuario()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("MainController", "Error al obtener nombre de usuario: ${e.message}")
            null
        }
    }
}
