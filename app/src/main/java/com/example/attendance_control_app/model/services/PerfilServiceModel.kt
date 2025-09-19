package com.example.attendance_control_app.model.services

import android.util.Log
import com.example.attendance_control_app.model.entities.Usuario
import com.example.attendance_control_app.model.data.UsuarioDAO
import com.example.attendance_control_app.util.SharedPreferencesHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Servicio de perfil que maneja la lógica de negocio para gestión de perfiles de usuario
 * Implementa las validaciones y operaciones de actualización de datos
 */
class PerfilServiceModel {
    
    private val usuarioDAO = UsuarioDAO()
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    
    /**
     * Inicializa el servicio con el helper de SharedPreferences
     * Este método debe ser llamado desde el controlador
     */
    fun inicializar(sharedPreferencesHelper: SharedPreferencesHelper) {
        this.sharedPreferencesHelper = sharedPreferencesHelper
    }
    
    /**
     * Obtiene un usuario por su ID
     * @param idUsuario El ID del usuario a buscar
     * @return Usuario si se encuentra, null en caso contrario
     */
    suspend fun obtenerUsuario(idUsuario: Long): Usuario? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("PerfilService", "Buscando usuario con ID: $idUsuario")
                
                val usuario = usuarioDAO.buscarUsuarioPorId(idUsuario)
                if (usuario != null) {
                    Log.i("PerfilService", "Usuario encontrado: ${usuario.nombre} ${usuario.apellido}")
                } else {
                    Log.w("PerfilService", "Usuario no encontrado con ID: $idUsuario")
                }
                
                usuario
                
            } catch (e: Exception) {
                Log.e("PerfilService", "Error al obtener usuario: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * Valida los datos del perfil antes de actualizar
     * @param nuevosDatos Mapa con los nuevos datos del usuario
     * @return true si los datos son válidos
     */
    fun validarDatos(nuevosDatos: Map<String, String?>): Boolean {
        return try {
            val nombre = nuevosDatos["nombre"]
            val apellido = nuevosDatos["apellido"]
            val telefono = nuevosDatos["telefono"]
            val correo = nuevosDatos["correo"]
            
            when {
                nombre.isNullOrBlank() -> {
                    Log.w("PerfilService", "Nombre vacío o nulo")
                    false
                }
                apellido.isNullOrBlank() -> {
                    Log.w("PerfilService", "Apellido vacío o nulo")
                    false
                }
                nombre.length < 2 -> {
                    Log.w("PerfilService", "Nombre muy corto: ${nombre.length} caracteres")
                    false
                }
                apellido.length < 2 -> {
                    Log.w("PerfilService", "Apellido muy corto: ${apellido.length} caracteres")
                    false
                }
                !telefono.isNullOrEmpty() && telefono.length < 7 -> {
                    Log.w("PerfilService", "Teléfono inválido: ${telefono.length} caracteres")
                    false
                }
                !correo.isNullOrEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> {
                    Log.w("PerfilService", "Formato de correo inválido: $correo")
                    false
                }
                else -> {
                    Log.d("PerfilService", "Datos válidos para actualización")
                    true
                }
            }
            
        } catch (e: Exception) {
            Log.e("PerfilService", "Error al validar datos: ${e.message}", e)
            false
        }
    }
    
    /**
     * Actualiza los datos de un usuario
     * @param idUsuario El ID del usuario a actualizar
     * @param nuevosDatos Mapa con los nuevos datos del usuario
     * @return true si la actualización fue exitosa
     */
    suspend fun actualizarUsuario(idUsuario: Long, nuevosDatos: Map<String, String?>): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("PerfilService", "Iniciando actualización de usuario ID: $idUsuario")
                
                // Validar datos antes de actualizar
                if (!validarDatos(nuevosDatos)) {
                    Log.e("PerfilService", "Datos inválidos para actualización")
                    return@withContext false
                }
                
                // Verificar que el usuario existe
                val usuarioExistente = usuarioDAO.buscarUsuarioPorId(idUsuario)
                if (usuarioExistente == null) {
                    Log.e("PerfilService", "Usuario no encontrado para actualización: $idUsuario")
                    return@withContext false
                }
                
                // Realizar actualización
                val filasAfectadas = usuarioDAO.actualizarUsuario(idUsuario, nuevosDatos)
                val exitoso = filasAfectadas > 0
                
                if (exitoso) {
                    Log.i("PerfilService", "Usuario actualizado exitosamente. Filas afectadas: $filasAfectadas")
                } else {
                    Log.w("PerfilService", "No se actualizó ningún registro. Filas afectadas: $filasAfectadas")
                }
                
                exitoso
                
            } catch (e: Exception) {
                Log.e("PerfilService", "Error al actualizar usuario: ${e.message}", e)
                false
            }
        }
    }
    
    /**
     * Obtiene el nombre completo del usuario para mostrar en la interfaz
     * @param idUsuario El ID del usuario
     * @return Nombre completo del usuario o null si no se encuentra
     */
    suspend fun obtenerNombreCompleto(idUsuario: Long): String? {
        return try {
            val usuario = obtenerUsuario(idUsuario)
            if (usuario != null) {
                "${usuario.nombre} ${usuario.apellido}"
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("PerfilService", "Error al obtener nombre completo: ${e.message}", e)
            null
        }
    }
}
