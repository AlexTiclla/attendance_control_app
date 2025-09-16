package com.example.attendance_control_app.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * Helper para el manejo de SharedPreferences
 * Gestiona el almacenamiento local de datos de sesión
 */
class SharedPreferencesHelper(context: Context) {
    
    companion object {
        private const val PREF_NAME = "attendance_control_prefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_TYPE = "user_type"
        private const val KEY_USER_TYPE_ID = "user_type_id"
        private const val KEY_SESSION_START = "session_start"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_LAST_USERNAME = "last_username"
    }
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    /**
     * Guarda un dato tipo String
     * @param clave La clave del dato
     * @param valor El valor a guardar
     */
    fun guardarDato(clave: String, valor: String) {
        try {
            sharedPreferences.edit()
                .putString(clave, valor)
                .apply()
            Log.d("SharedPrefsHelper", "Dato guardado: $clave")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al guardar dato: ${e.message}")
        }
    }
    
    /**
     * Obtiene un dato tipo String
     * @param clave La clave del dato
     * @return El valor almacenado o null si no existe
     */
    fun obtenerDato(clave: String): String? {
        return try {
            sharedPreferences.getString(clave, null)
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al obtener dato: ${e.message}")
            null
        }
    }
    
    /**
     * Guarda un dato tipo Long
     * @param clave La clave del dato
     * @param valor El valor a guardar
     */
    fun guardarDatoLong(clave: String, valor: Long) {
        try {
            sharedPreferences.edit()
                .putLong(clave, valor)
                .apply()
            Log.d("SharedPrefsHelper", "Dato Long guardado: $clave = $valor")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al guardar dato Long: ${e.message}")
        }
    }
    
    /**
     * Obtiene un dato tipo Long
     * @param clave La clave del dato
     * @return El valor almacenado o -1 si no existe
     */
    fun obtenerDatoLong(clave: String): Long {
        return try {
            sharedPreferences.getLong(clave, -1L)
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al obtener dato Long: ${e.message}")
            -1L
        }
    }
    
    /**
     * Guarda un dato tipo Boolean
     * @param clave La clave del dato
     * @param valor El valor a guardar
     */
    fun guardarDatoBoolean(clave: String, valor: Boolean) {
        try {
            sharedPreferences.edit()
                .putBoolean(clave, valor)
                .apply()
            Log.d("SharedPrefsHelper", "Dato Boolean guardado: $clave = $valor")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al guardar dato Boolean: ${e.message}")
        }
    }
    
    /**
     * Obtiene un dato tipo Boolean
     * @param clave La clave del dato
     * @return El valor almacenado o false si no existe
     */
    fun obtenerDatoBoolean(clave: String): Boolean {
        return try {
            sharedPreferences.getBoolean(clave, false)
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al obtener dato Boolean: ${e.message}")
            false
        }
    }
    
    /**
     * Elimina un dato específico
     * @param clave La clave del dato a eliminar
     */
    fun eliminarDato(clave: String) {
        try {
            sharedPreferences.edit()
                .remove(clave)
                .apply()
            Log.d("SharedPrefsHelper", "Dato eliminado: $clave")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al eliminar dato: ${e.message}")
        }
    }
    
    /**
     * Limpia todos los datos almacenados
     */
    fun limpiarTodo() {
        try {
            sharedPreferences.edit()
                .clear()
                .apply()
            Log.d("SharedPrefsHelper", "Todos los datos limpiados")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al limpiar datos: ${e.message}")
        }
    }
    
    // Métodos específicos para manejo de sesión
    
    /**
     * Guarda los datos de la sesión del usuario
     * @param userId ID del usuario
     * @param userName Nombre de usuario
     * @param userType Tipo de usuario (ESTUDIANTE o DOCENTE)
     * @param userTypeId ID específico del tipo de usuario
     * @param sessionStart Timestamp de inicio de sesión
     */
    fun guardarSesion(userId: Long, userName: String, userType: String, userTypeId: Long, sessionStart: String) {
        try {
            sharedPreferences.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, userName)
                .putString(KEY_USER_TYPE, userType)
                .putLong(KEY_USER_TYPE_ID, userTypeId)
                .putString(KEY_SESSION_START, sessionStart)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply()
            Log.d("SharedPrefsHelper", "Sesión guardada para usuario: $userName")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al guardar sesión: ${e.message}")
        }
    }
    
    /**
     * Verifica si hay una sesión activa
     * @return true si hay una sesión activa, false en caso contrario
     */
    fun estaLogueado(): Boolean {
        return obtenerDatoBoolean(KEY_IS_LOGGED_IN)
    }
    
    /**
     * Obtiene el ID del usuario logueado
     * @return ID del usuario o -1 si no hay sesión
     */
    fun obtenerUsuarioId(): Long {
        return obtenerDatoLong(KEY_USER_ID)
    }
    
    /**
     * Obtiene el nombre del usuario logueado
     * @return Nombre del usuario o null si no hay sesión
     */
    fun obtenerNombreUsuario(): String? {
        return obtenerDato(KEY_USER_NAME)
    }
    
    /**
     * Obtiene el tipo de usuario logueado
     * @return Tipo de usuario o null si no hay sesión
     */
    fun obtenerTipoUsuario(): String? {
        return obtenerDato(KEY_USER_TYPE)
    }
    
    /**
     * Obtiene el ID específico del tipo de usuario
     * @return ID del tipo de usuario o -1 si no hay sesión
     */
    fun obtenerIdTipoUsuario(): Long {
        return obtenerDatoLong(KEY_USER_TYPE_ID)
    }
    
    /**
     * Guarda la preferencia de "Recordarme"
     * @param recordar true para recordar el usuario
     * @param username nombre de usuario a recordar
     */
    fun guardarRecordarUsuario(recordar: Boolean, username: String? = null) {
        sharedPreferences.edit()
            .putBoolean(KEY_REMEMBER_ME, recordar)
            .putString(KEY_LAST_USERNAME, if (recordar) username else null)
            .apply()
    }
    
    /**
     * Verifica si debe recordar al usuario
     * @return true si debe recordar, false en caso contrario
     */
    fun debeRecordarUsuario(): Boolean {
        return obtenerDatoBoolean(KEY_REMEMBER_ME)
    }
    
    /**
     * Obtiene el último nombre de usuario guardado
     * @return último nombre de usuario o null
     */
    fun obtenerUltimoUsuario(): String? {
        return obtenerDato(KEY_LAST_USERNAME)
    }
    
    /**
     * Actualiza el nombre del usuario en la sesión actual
     * @param nuevoNombre El nuevo nombre completo del usuario
     */
    fun actualizarNombreUsuario(nuevoNombre: String) {
        try {
            sharedPreferences.edit()
                .putString(KEY_USER_NAME, nuevoNombre)
                .apply()
            Log.d("SharedPrefsHelper", "Nombre de usuario actualizado: $nuevoNombre")
        } catch (e: Exception) {
            Log.e("SharedPrefsHelper", "Error al actualizar nombre de usuario: ${e.message}")
        }
    }
    
    /**
     * Cierra la sesión eliminando todos los datos de sesión
     */
    fun cerrarSesion() {
        val recordar = debeRecordarUsuario()
        val ultimoUsuario = obtenerUltimoUsuario()
        
        limpiarTodo()
        
        // Restaurar preferencias de "recordar usuario" si estaban activas
        if (recordar && ultimoUsuario != null) {
            guardarRecordarUsuario(true, ultimoUsuario)
        }
        
        Log.d("SharedPrefsHelper", "Sesión cerrada")
    }
}
