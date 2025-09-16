package com.example.attendance_control_app.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Helper para manejar permisos de la aplicación
 */
object PermisosHelper {
    
    const val REQUEST_CODE_LOCATION = 1001
    const val REQUEST_CODE_CAMERA = 1002
    const val REQUEST_CODE_ALL_PERMISSIONS = 1003
    
    // Permisos requeridos
    val PERMISOS_UBICACION = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    
    val PERMISOS_CAMARA = arrayOf(
        Manifest.permission.CAMERA
    )
    
    val TODOS_LOS_PERMISOS = PERMISOS_UBICACION + PERMISOS_CAMARA
    
    /**
     * Verifica si un permiso específico está concedido
     */
    fun verificarPermiso(context: Context, permiso: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Verifica si todos los permisos de un array están concedidos
     */
    fun verificarPermisos(context: Context, permisos: Array<String>): Boolean {
        return permisos.all { verificarPermiso(context, it) }
    }
    
    /**
     * Verifica si los permisos de ubicación están concedidos
     */
    fun verificarPermisosUbicacion(context: Context): Boolean {
        return verificarPermisos(context, PERMISOS_UBICACION)
    }
    
    /**
     * Verifica si los permisos de cámara están concedidos
     */
    fun verificarPermisosCamara(context: Context): Boolean {
        return verificarPermisos(context, PERMISOS_CAMARA)
    }
    
    /**
     * Verifica si todos los permisos están concedidos
     */
    fun verificarTodosLosPermisos(context: Context): Boolean {
        return verificarPermisos(context, TODOS_LOS_PERMISOS)
    }
    
    /**
     * Solicita permisos específicos
     */
    fun solicitarPermiso(activity: Activity, permisos: Array<String>, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, permisos, requestCode)
    }
    
    /**
     * Solicita permisos de ubicación
     */
    fun solicitarPermisosUbicacion(activity: Activity) {
        solicitarPermiso(activity, PERMISOS_UBICACION, REQUEST_CODE_LOCATION)
    }
    
    /**
     * Solicita permisos de cámara
     */
    fun solicitarPermisosCamara(activity: Activity) {
        solicitarPermiso(activity, PERMISOS_CAMARA, REQUEST_CODE_CAMERA)
    }
    
    /**
     * Solicita todos los permisos
     */
    fun solicitarTodosLosPermisos(activity: Activity) {
        solicitarPermiso(activity, TODOS_LOS_PERMISOS, REQUEST_CODE_ALL_PERMISSIONS)
    }
    
    /**
     * Verifica si se debe mostrar una explicación para un permiso
     */
    fun debeExplicarRazon(activity: Activity, permiso: String): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso)
    }
    
    /**
     * Verifica si se debe mostrar explicación para los permisos de ubicación
     */
    fun debeExplicarRazonUbicacion(activity: Activity): Boolean {
        return PERMISOS_UBICACION.any { debeExplicarRazon(activity, it) }
    }
    
    /**
     * Verifica si se debe mostrar explicación para los permisos de cámara
     */
    fun debeExplicarRazonCamara(activity: Activity): Boolean {
        return PERMISOS_CAMARA.any { debeExplicarRazon(activity, it) }
    }
    
    /**
     * Maneja el resultado de una solicitud de permisos
     */
    fun manejarResultadoPermisos(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ): ResultadoPermisos {
        val permisosOtorgados = mutableListOf<String>()
        val permisosDenegados = mutableListOf<String>()
        
        for (i in permissions.indices) {
            if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                permisosOtorgados.add(permissions[i])
            } else {
                permisosDenegados.add(permissions[i])
            }
        }
        
        return ResultadoPermisos(
            requestCode = requestCode,
            permisosOtorgados = permisosOtorgados,
            permisosDenegados = permisosDenegados,
            todosOtorgados = permisosDenegados.isEmpty()
        )
    }
    
    /**
     * Clase para representar el resultado de una solicitud de permisos
     */
    data class ResultadoPermisos(
        val requestCode: Int,
        val permisosOtorgados: List<String>,
        val permisosDenegados: List<String>,
        val todosOtorgados: Boolean
    )
}
