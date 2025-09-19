package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.dto.ResultadoActualizacion
import com.example.attendance_control_app.model.entities.Usuario
import com.example.attendance_control_app.model.services.PerfilServiceModel
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.common.PerfilView

/**
 * Controlador de perfil que actúa como intermediario entre la vista y el modelo
 * Maneja la lógica de obtención y actualización de perfiles siguiendo el patrón MVC
 * 
 * Según el patrón MVC:
 * - Tiene una instancia de la vista (PerfilActivity)
 * - Tiene una instancia del modelo (PerfilService)
 */
class PerfilController(vistaParam: PerfilView) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: PerfilView = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val perfilServiceModel = PerfilServiceModel()
    private val sharedPreferencesHelper = SharedPreferencesHelper(vista)
    
    init {
        // Inicializar el servicio con el helper de SharedPreferences
        perfilServiceModel.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Obtiene el perfil del usuario actual
     * @return Usuario si se encuentra, null en caso contrario
     */
    suspend fun obtenerPerfilUsuario(): Usuario? {
        return try {
            Log.d("PerfilController", "Obteniendo perfil del usuario actual")
            
            // Obtener ID del usuario actual de la sesión
            val idUsuario = sharedPreferencesHelper.obtenerUsuarioId()
            if (idUsuario == -1L) {
                Log.e("PerfilController", "No hay usuario logueado")
                vista.mostrarError("No hay sesión activa")
                return null
            }
            
            // Obtener el usuario usando el servicio
            val usuario = perfilServiceModel.obtenerUsuario(idUsuario)
            if (usuario == null) {
                Log.w("PerfilController", "Usuario no encontrado con ID: $idUsuario")
                vista.mostrarError("Usuario no encontrado")
            }
            
            usuario
            
        } catch (e: Exception) {
            Log.e("PerfilController", "Error al obtener perfil: ${e.message}", e)
            vista.mostrarError("Error al cargar el perfil")
            null
        }
    }
    
    /**
     * Actualiza el perfil del usuario actual
     * @param nuevosDatos Mapa con los nuevos datos del usuario
     * @return ResultadoActualizacion con el resultado de la operación
     */
    suspend fun actualizarPerfil(nuevosDatos: Map<String, Any>): ResultadoActualizacion {
        return try {
            Log.d("PerfilController", "Actualizando perfil del usuario")
            
            // Obtener ID del usuario actual de la sesión
            val idUsuario = sharedPreferencesHelper.obtenerUsuarioId()
            if (idUsuario == -1L) {
                Log.e("PerfilController", "No hay usuario logueado")
                return ResultadoActualizacion(
                    exitoso = false,
                    mensaje = "No hay sesión activa"
                )
            }
            
            // Convertir datos a Map<String, String?> para evitar problemas de serialización
            val datosConvertidos = nuevosDatos.mapValues { (_, value) ->
                when (value) {
                    is String -> value
                    else -> value.toString()
                }
            }
            
            // Validar datos antes de actualizar
            if (!perfilServiceModel.validarDatos(datosConvertidos)) {
                return ResultadoActualizacion(
                    exitoso = false,
                    mensaje = "Datos inválidos"
                )
            }
            
            // Realizar actualización usando el servicio
            val actualizacionExitosa = perfilServiceModel.actualizarUsuario(idUsuario, datosConvertidos)
            
            if (actualizacionExitosa) {
                Log.i("PerfilController", "Perfil actualizado exitosamente para usuario ID: $idUsuario")
                
                // Actualizar el nombre en SharedPreferences si se cambió
                val nuevoNombre = "${datosConvertidos["nombre"]} ${datosConvertidos["apellido"]}"
                sharedPreferencesHelper.actualizarNombreUsuario(nuevoNombre)
                
                ResultadoActualizacion(
                    exitoso = true,
                    mensaje = "Perfil actualizado correctamente"
                )
            } else {
                Log.w("PerfilController", "No se pudo actualizar el perfil")
                ResultadoActualizacion(
                    exitoso = false,
                    mensaje = "Error al actualizar el perfil"
                )
            }
            
        } catch (e: Exception) {
            Log.e("PerfilController", "Error al actualizar perfil: ${e.message}", e)
            manejarErrorActualizacion(e)
        }
    }
    
    /**
     * Maneja errores de actualización y los convierte en ResultadoActualizacion
     * @param error La excepción ocurrida
     * @return ResultadoActualizacion con mensaje de error apropiado
     */
    private fun manejarErrorActualizacion(error: Exception): ResultadoActualizacion {
        val mensaje = when {
            error.message?.contains("network") == true -> "Error de conexión. Verifique su internet."
            error.message?.contains("timeout") == true -> "Tiempo de espera agotado. Intente nuevamente."
            error.message?.contains("validation") == true -> "Datos inválidos. Verifique la información."
            else -> "Error interno del sistema. Contacte al administrador."
        }
        
        Log.e("PerfilController", "Error de actualización: ${error.message}", error)
        
        return ResultadoActualizacion(
            exitoso = false,
            mensaje = mensaje
        )
    }
}
