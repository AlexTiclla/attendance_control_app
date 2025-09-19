package com.example.attendance_control_app.model.services

import android.util.Log
import com.example.attendance_control_app.model.dto.ResultadoAutenticacion
import com.example.attendance_control_app.model.dto.Sesion
import com.example.attendance_control_app.model.entities.Usuario
import com.example.attendance_control_app.model.data.UsuarioDAO
import com.example.attendance_control_app.util.SharedPreferencesHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

/**
 * Servicio de autenticación que maneja la lógica de negocio para login y logout
 * Implementa las validaciones de seguridad y generación de sesiones
 */
class AuthServiceModel {
    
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
     * Autentica un usuario en el sistema
     * @param nombreUsuario El nombre de usuario (registro para estudiantes, codigo_docente para docentes)
     * @param password La contraseña del usuario
     * @return ResultadoAutenticacion con el resultado de la operación
     */
    suspend fun autenticar(nombreUsuario: String, password: String): ResultadoAutenticacion {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("AuthService", "Iniciando autenticación para usuario: $nombreUsuario")
                
                // Validar que los campos no estén vacíos
                if (nombreUsuario.isBlank() || password.isBlank()) {
                    return@withContext ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Usuario y contraseña son requeridos"
                    )
                }
                
                // Buscar el usuario en la base de datos
                val usuario = usuarioDAO.buscarUsuario(nombreUsuario)
                if (usuario == null) {
                    Log.w("AuthService", "Usuario no encontrado: $nombreUsuario")
                    return@withContext ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Usuario no encontrado"
                    )
                }
                
                // Verificar la contraseña
                if (!verificarPassword(password, usuario.contrasena)) {
                    Log.w("AuthService", "Contraseña incorrecta para usuario: $nombreUsuario")
                    return@withContext ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Contraseña incorrecta"
                    )
                }
                
                // Obtener el tipo de usuario y su ID específico
                val (tipoUsuario, idTipoUsuario) = usuarioDAO.obtenerTipoUsuario(nombreUsuario)
                if (tipoUsuario == null || idTipoUsuario == null) {
                    Log.e("AuthService", "No se pudo determinar el tipo de usuario para: $nombreUsuario")
                    return@withContext ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Error en la configuración del usuario"
                    )
                }
                
                Log.i("AuthService", "Autenticación exitosa para $nombreUsuario como $tipoUsuario")
                
                // Retornar resultado exitoso
                ResultadoAutenticacion(
                    exitoso = true,
                    usuario = usuario,
                    tipoUsuario = tipoUsuario,
                    idTipoUsuario = idTipoUsuario,
                    mensaje = "Autenticación exitosa"
                )
                
            } catch (e: Exception) {
                Log.e("AuthService", "Error durante la autenticación: ${e.message}", e)
                ResultadoAutenticacion(
                    exitoso = false,
                    usuario = null,
                    tipoUsuario = null,
                    idTipoUsuario = null,
                    mensaje = "Error interno del sistema"
                )
            }
        }
    }
    
    /**
     * Genera una sesión para el usuario autenticado
     * @param usuario Usuario autenticado
     * @param tipoUsuario Tipo de usuario (ESTUDIANTE o DOCENTE)
     * @param idTipoUsuario ID específico del tipo de usuario
     * @return Sesion generada
     */
    fun generarSesion(usuario: Usuario, tipoUsuario: String, idTipoUsuario: Long): Sesion {
        val fechaInicio = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            .format(Date())
        
        return Sesion(
            idUsuario = usuario.id ?: 0L,
            nombreUsuario = "${usuario.nombre} ${usuario.apellido}",
            tipoUsuario = tipoUsuario,
            idTipoUsuario = idTipoUsuario,
            fechaInicio = fechaInicio
        )
    }
    
    /**
     * Guarda la sesión en SharedPreferences
     * @param sesion La sesión a guardar
     * @param recordarUsuario Si debe recordar al usuario
     * @param usuario El nombre de usuario original
     */
    fun guardarSesion(sesion: Sesion, recordarUsuario: Boolean, usuario: String) {
        if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.guardarSesion(
                sesion.idUsuario,
                usuario,
                sesion.tipoUsuario,
                sesion.idTipoUsuario,
                sesion.fechaInicio
            )
            sharedPreferencesHelper.guardarRecordarUsuario(recordarUsuario, usuario)
        }
    }
    
    /**
     * Invalida la sesión actual del usuario
     * @return true si la operación fue exitosa
     */
    fun invalidarSesion(): Boolean {
        return try {
            if (::sharedPreferencesHelper.isInitialized) {
                sharedPreferencesHelper.cerrarSesion()
            }
            Log.d("AuthService", "Sesión invalidada exitosamente")
            true
        } catch (e: Exception) {
            Log.e("AuthService", "Error al invalidar sesión: ${e.message}")
            false
        }
    }
    
    /**
     * Verifica si hay una sesión activa
     * @return true si el usuario está logueado
     */
    fun estaLogueado(): Boolean {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.estaLogueado()
        } else {
            false
        }
    }
    
    /**
     * Obtiene el tipo de usuario de la sesión actual
     * @return Tipo de usuario o null
     */
    fun obtenerTipoUsuario(): String? {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.obtenerTipoUsuario()
        } else {
            null
        }
    }
    
    /**
     * Obtiene el ID del usuario de la sesión actual
     * @return ID del usuario
     */
    fun obtenerUsuarioId(): Long {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.obtenerUsuarioId()
        } else {
            -1L
        }
    }
    
    /**
     * Obtiene el ID específico del tipo de usuario
     * @return ID del tipo de usuario
     */
    fun obtenerIdTipoUsuario(): Long {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.obtenerIdTipoUsuario()
        } else {
            -1L
        }
    }
    
    /**
     * Obtiene el nombre del usuario actual
     * @return Nombre del usuario
     */
    fun obtenerNombreUsuario(): String? {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.obtenerNombreUsuario()
        } else {
            null
        }
    }
    
    /**
     * Verifica si debe recordar al usuario
     * @return true si debe recordar
     */
    fun debeRecordarUsuario(): Boolean {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.debeRecordarUsuario()
        } else {
            false
        }
    }
    
    /**
     * Obtiene el último usuario guardado
     * @return último usuario o null
     */
    fun obtenerUltimoUsuario(): String? {
        return if (::sharedPreferencesHelper.isInitialized) {
            sharedPreferencesHelper.obtenerUltimoUsuario()
        } else {
            null
        }
    }
    
    /**
     * Verifica si una contraseña coincide con el hash almacenado
     * @param passwordIngresado La contraseña ingresada por el usuario
     * @param passwordAlmacenado La contraseña almacenada en la base de datos
     * @return true si las contraseñas coinciden
     */
    private fun verificarPassword(passwordIngresado: String, passwordAlmacenado: String): Boolean {
        return try {
            // Por ahora comparamos directamente (en producción se debería usar hash)
            // TODO: Implementar hashing de contraseñas con salt
            passwordIngresado == passwordAlmacenado
        } catch (e: Exception) {
            Log.e("AuthService", "Error al verificar contraseña: ${e.message}")
            false
        }
    }
    
    /**
     * Genera un hash de una contraseña (para uso futuro)
     * @param password La contraseña a hashear
     * @return Hash de la contraseña
     */
    private fun hashPassword(password: String): String {
        try {
            val md = MessageDigest.getInstance("SHA-256")
            val hashBytes = md.digest(password.toByteArray())
            return hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            Log.e("AuthService", "Error al generar hash: ${e.message}")
            throw e
        }
    }
    
    /**
     * Valida el formato del nombre de usuario
     * @param nombreUsuario El nombre de usuario a validar
     * @return true si el formato es válido
     */
    fun validarFormatoUsuario(nombreUsuario: String): Boolean {
        return when {
            nombreUsuario.isBlank() -> false
            // Formato de registro de estudiante (números)
            nombreUsuario.all { it.isDigit() } && nombreUsuario.length >= 8 -> true
            // Formato de código de docente (letras y números)
            nombreUsuario.matches(Regex("^[A-Za-z0-9]+$")) && nombreUsuario.length >= 3 -> true
            else -> false
        }
    }
    
    /**
     * Valida el formato de la contraseña
     * @param password La contraseña a validar
     * @return true si el formato es válido
     */
    fun validarFormatoPassword(password: String): Boolean {
        return password.isNotBlank() && password.length >= 4
    }
    
    /**
     * Maneja errores de autenticación y los convierte en mensajes amigables
     * @param error La excepción ocurrida
     * @return ResultadoAutenticacion con mensaje de error apropiado
     */
    private fun manejarErrorAutenticacion(error: Exception): ResultadoAutenticacion {
        val mensaje = when {
            error.message?.contains("network") == true -> "Error de conexión. Verifique su internet."
            error.message?.contains("timeout") == true -> "Tiempo de espera agotado. Intente nuevamente."
            else -> "Error interno del sistema. Contacte al administrador."
        }
        
        Log.e("AuthService", "Error de autenticación: ${error.message}", error)
        
        return ResultadoAutenticacion(
            exitoso = false,
            usuario = null,
            tipoUsuario = null,
            idTipoUsuario = null,
            mensaje = mensaje
        )
    }
}