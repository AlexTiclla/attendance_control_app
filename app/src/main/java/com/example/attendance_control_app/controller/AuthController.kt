package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.dto.ResultadoAutenticacion
import com.example.attendance_control_app.model.services.AuthServiceModel
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.auth.LoginView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Controlador de autenticación que actúa como intermediario entre la vista y el modelo
 * Maneja la lógica de login, logout y gestión de sesiones siguiendo el patrón MVC
 * 
 * Según el patrón MVC:
 * - Tiene una instancia de la vista (LoginActivity)
 * - Tiene una instancia del modelo (AuthService)
 */
class AuthController(vistaParam: LoginView) {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: LoginView = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val authServiceModel = AuthServiceModel()
    private val sharedPreferencesHelper = SharedPreferencesHelper(vista)
    
    init {
        // Inicializar el servicio con el helper de SharedPreferences
        authServiceModel.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Valida el login de un usuario
     * @param usuario El nombre de usuario (registro para estudiantes, codigo_docente para docentes)
     * @param password La contraseña del usuario
     * @param recordarUsuario Si debe recordar al usuario para futuros logins
     * @return ResultadoAutenticacion con el resultado de la operación
     */
    suspend fun validarLogin(usuario: String, password: String, recordarUsuario: Boolean = false): ResultadoAutenticacion {
        return withContext(Dispatchers.Main) {
            try {
                Log.d("AuthController", "Validando login para usuario: $usuario")
                
                // Validar formato de entrada
                if (!validarCamposLogin(usuario, password)) {
                    val resultado = ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Usuario y contraseña son requeridos"
                    )
                    // Informar a la vista del error
                    vista.runOnUiThread {
                        vista.mostrarError(resultado.mensaje ?: "Error de validación")
                    }
                    return@withContext resultado
                }
                
                // Validar formato del usuario
                if (!authServiceModel.validarFormatoUsuario(usuario)) {
                    val resultado = ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "Formato de usuario inválido"
                    )
                    vista.runOnUiThread {
                        vista.mostrarError(resultado.mensaje ?: "Error de formato")
                    }
                    return@withContext resultado
                }
                
                // Validar formato de la contraseña
                if (!authServiceModel.validarFormatoPassword(password)) {
                    val resultado = ResultadoAutenticacion(
                        exitoso = false,
                        usuario = null,
                        tipoUsuario = null,
                        idTipoUsuario = null,
                        mensaje = "La contraseña debe tener al menos 4 caracteres"
                    )
                    vista.runOnUiThread {
                        vista.mostrarError(resultado.mensaje ?: "Error de formato de contraseña")
                    }
                    return@withContext resultado
                }
                
                // Realizar autenticación
                val resultado = authServiceModel.autenticar(usuario, password)
                
                // Si la autenticación fue exitosa, crear la sesión
                if (resultado.exitoso && resultado.usuario != null && 
                    resultado.tipoUsuario != null && resultado.idTipoUsuario != null) {
                    
                    // Generar sesión
                    val sesion = authServiceModel.generarSesion(
                        resultado.usuario,
                        resultado.tipoUsuario,
                        resultado.idTipoUsuario
                    )
                    
                    // Guardar sesión usando el servicio
                    authServiceModel.guardarSesion(sesion, recordarUsuario, usuario)
                    
                    Log.i("AuthController", "Login exitoso para ${resultado.tipoUsuario}: $usuario")
                    
                    // Informar a la vista del éxito
                    vista.runOnUiThread {
                        vista.mostrarExito("¡Bienvenido!")
                        vista.redirigirSegunTipoUsuario(resultado.tipoUsuario)
                    }
                } else {
                    // Informar a la vista del error
                    vista.runOnUiThread {
                        vista.mostrarError(resultado.mensaje ?: "Error en la autenticación")
                    }
                }
                
                resultado
                
            } catch (e: Exception) {
                Log.e("AuthController", "Error en validarLogin: ${e.message}", e)
                val resultado = manejarErrorAutenticacion(e)
                vista.runOnUiThread {
                    vista.mostrarError(resultado.mensaje ?: "Error interno")
                }
                resultado
            }
        }
    }
    
    /**
     * Cierra la sesión del usuario actual
     * @return true si la operación fue exitosa
     */
    fun cerrarSesion(): Boolean {
        return try {
            Log.d("AuthController", "Cerrando sesión del usuario")
            
            // Invalidar sesión en el servicio
            val invalidacionExitosa = authServiceModel.invalidarSesion()
            
            Log.i("AuthController", "Sesión cerrada exitosamente")
            invalidacionExitosa
            
        } catch (e: Exception) {
            Log.e("AuthController", "Error al cerrar sesión: ${e.message}", e)
            false
        }
    }
    
    /**
     * Verifica si hay una sesión activa
     * @return true si el usuario está logueado
     */
    fun estaLogueado(): Boolean {
        return try {
            authServiceModel.estaLogueado()
        } catch (e: Exception) {
            Log.e("AuthController", "Error al verificar sesión: ${e.message}")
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
            Log.e("AuthController", "Error al obtener tipo de usuario: ${e.message}")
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
            Log.e("AuthController", "Error al obtener ID de usuario: ${e.message}")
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
            Log.e("AuthController", "Error al obtener ID tipo usuario: ${e.message}")
            -1L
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
            Log.e("AuthController", "Error al obtener nombre de usuario: ${e.message}")
            null
        }
    }
    
    /**
     * Verifica si debe recordar al usuario
     * @return true si debe mostrar el último usuario guardado
     */
    fun debeRecordarUsuario(): Boolean {
        return authServiceModel.debeRecordarUsuario()
    }
    
    /**
     * Obtiene el último usuario guardado
     * @return último nombre de usuario o null
     */
    fun obtenerUltimoUsuario(): String? {
        return if (debeRecordarUsuario()) {
            authServiceModel.obtenerUltimoUsuario()
        } else {
            null
        }
    }
    
    /**
     * Valida que los campos de login no estén vacíos
     * @param usuario El nombre de usuario
     * @param password La contraseña
     * @return true si los campos son válidos
     */
    private fun validarCamposLogin(usuario: String, password: String): Boolean {
        return usuario.isNotBlank() && password.isNotBlank()
    }
    
    /**
     * Maneja errores de autenticación y los convierte en ResultadoAutenticacion
     * @param error La excepción ocurrida
     * @return ResultadoAutenticacion con mensaje de error apropiado
     */
    private fun manejarErrorAutenticacion(error: Exception): ResultadoAutenticacion {
        val mensaje = when {
            error.message?.contains("network") == true -> "Error de conexión. Verifique su internet."
            error.message?.contains("timeout") == true -> "Tiempo de espera agotado. Intente nuevamente."
            error.message?.contains("authentication") == true -> "Credenciales inválidas."
            else -> "Error interno del sistema. Contacte al administrador."
        }
        
        Log.e("AuthController", "Error de autenticación: ${error.message}", error)
        
        return ResultadoAutenticacion(
            exitoso = false,
            usuario = null,
            tipoUsuario = null,
            idTipoUsuario = null,
            mensaje = mensaje
        )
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
                Log.w("AuthController", "Datos de sesión incompletos, cerrando sesión")
                cerrarSesion()
                return false
            }
            
            Log.d("AuthController", "Sesión válida para usuario ID: $userId")
            true
            
        } catch (e: Exception) {
            Log.e("AuthController", "Error al validar sesión: ${e.message}")
            cerrarSesion()
            false
        }
    }
}