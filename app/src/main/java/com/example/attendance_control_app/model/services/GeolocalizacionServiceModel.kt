package com.example.attendance_control_app.model.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import androidx.core.app.ActivityCompat

/**
 * Servicio para manejar funcionalidades de geolocalización
 * Implementa la lógica de negocio para obtener y validar ubicaciones
 */
class GeolocalizacionServiceModel(private val context: Context) : LocationListener {
    
    companion object {
        private const val TAG = "GeolocalizacionService"
        private const val MIN_TIME_BW_UPDATES = 1000 * 60 * 1L // 1 minuto
        private const val MIN_DISTANCE_CHANGE_FOR_UPDATES = 10f // 10 metros
        
        // Coordenadas del aula de clase
        const val AULA_LATITUD = -17.77624553135134
        const val AULA_LONGITUD = -63.195071736075846
        const val RADIO_PERMITIDO = 20.0f // 20 metros
    }
    
    private var locationManager: LocationManager? = null
    private var isGPSEnabled = false
    private var isNetworkEnabled = false
    private var canGetLocation = false
    private var location: Location? = null
    
    init {
        inicializarLocationManager()
    }
    
    /**
     * Inicializa el LocationManager
     */
    private fun inicializarLocationManager() {
        try {
            locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            
            // Verificar si GPS está habilitado
            isGPSEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
            
            // Verificar si la red está habilitada
            isNetworkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ?: false
            
            canGetLocation = isGPSEnabled || isNetworkEnabled
            
            Log.d(TAG, "GPS habilitado: $isGPSEnabled, Red habilitada: $isNetworkEnabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error al inicializar LocationManager", e)
        }
    }
    
    /**
     * Verifica si la aplicación tiene permisos de ubicación
     */
    fun verificarPermisos(): Boolean {
        val fineLocation = ActivityCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        
        val coarseLocation = ActivityCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        
        return fineLocation && coarseLocation
    }
    
    /**
     * Obtiene la ubicación actual del usuario
     * Por defecto usa el modo de prueba para facilitar el desarrollo
     */
    fun obtenerUbicacionActual(modoPrueba: Boolean = false): Location? {
        return if (modoPrueba) {
            obtenerUbicacionPrueba()
        } else {
            obtenerUbicacionReal()
        }
    }

    /**
     * Modo de prueba: devuelve una ubicación dentro del aula
     */
    private fun obtenerUbicacionPrueba(): Location {
        Log.d(TAG, "MODO PRUEBA: Generando ubicación de prueba dentro del aula")
        
        // Crear ubicación de prueba (5 metros desde el punto central del aula)
        val ubicacionPrueba = Location("prueba")
        ubicacionPrueba.latitude = AULA_LATITUD + 0.0000150  // aproximadamente 5 metros al norte
        ubicacionPrueba.longitude = AULA_LONGITUD + 0.0000150  // aproximadamente 5 metros al este
        ubicacionPrueba.accuracy = 10f  // precisión de 10 metros
        
        Log.d(TAG, "Ubicación de prueba generada: ${ubicacionPrueba.latitude}, ${ubicacionPrueba.longitude}")
        return ubicacionPrueba
    }

    /**
     * Modo real: obtiene la ubicación real del dispositivo
     */
    private fun obtenerUbicacionReal(): Location? {
        if (!verificarPermisos()) {
            Log.w(TAG, "No se tienen permisos de ubicación")
            return null
        }
        
        if (!canGetLocation) {
            Log.w(TAG, "No se puede obtener ubicación - GPS y Red deshabilitados")
            return null
        }
        
        try {
            locationManager?.let { manager ->
                // Intentar obtener ubicación del GPS
                if (isGPSEnabled) {
                    manager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        MIN_TIME_BW_UPDATES,
                        MIN_DISTANCE_CHANGE_FOR_UPDATES,
                        this
                    )
                    location = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                }
                
                // Si no hay ubicación GPS, intentar con red
                if (location == null && isNetworkEnabled) {
                    manager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        MIN_TIME_BW_UPDATES,
                        MIN_DISTANCE_CHANGE_FOR_UPDATES,
                        this
                    )
                    location = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Error de permisos al obtener ubicación", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener ubicación", e)
        }
        
        if (location != null) {
            Log.d(TAG, "MODO REAL: Ubicación obtenida: ${location!!.latitude}, ${location!!.longitude}")
        } else {
            Log.w(TAG, "MODO REAL: No se pudo obtener ubicación")
        }
        
        return location
    }
    
    /**
     * Valida si la ubicación actual está dentro del rango permitido del aula
     * Por defecto usa el modo de prueba para facilitar el desarrollo
     */
    fun validarUbicacionEnRango(
        ubicacionActual: Location?,
        ubicacionClase: Location = crearUbicacionAula(),
        radioPermitido: Float = RADIO_PERMITIDO,
        modoPrueba: Boolean = false
    ): Boolean {
        return if (modoPrueba) {
            validarUbicacionPrueba()
        } else {
            validarUbicacionReal(ubicacionActual, ubicacionClase, radioPermitido)
        }
    }
    
    /**
     * Modo de prueba: siempre devuelve true
     */
    private fun validarUbicacionPrueba(): Boolean {
        Log.d(TAG, "MODO PRUEBA: Ubicación siempre en rango")
        Log.d(TAG, "Coordenadas del aula: $AULA_LATITUD, $AULA_LONGITUD")
        Log.d(TAG, "Radio permitido: ${RADIO_PERMITIDO}m")
        Log.d(TAG, "Resultado: EN RANGO (simulado)")
        return true
    }
    
    /**
     * Modo real: valida la distancia real al aula
     */
    private fun validarUbicacionReal(
        ubicacionActual: Location?,
        ubicacionClase: Location,
        radioPermitido: Float
    ): Boolean {
        if (ubicacionActual == null) {
            Log.w(TAG, "Ubicación actual es null")
            return false
        }

        val distancia = ubicacionActual.distanceTo(ubicacionClase)
        val enRango = distancia <= radioPermitido

        Log.d(TAG, "MODO REAL: Validando ubicación")
        Log.d(TAG, "Ubicación actual: ${ubicacionActual.latitude}, ${ubicacionActual.longitude}")
        Log.d(TAG, "Ubicación aula: ${ubicacionClase.latitude}, ${ubicacionClase.longitude}")
        Log.d(TAG, "Distancia: ${distancia}m, Radio permitido: ${radioPermitido}m")
        Log.d(TAG, "Resultado: ${if (enRango) "EN RANGO" else "FUERA DE RANGO"}")

        return enRango
    }
    
    /**
     * Crea un objeto Location con las coordenadas del aula
     */
    private fun crearUbicacionAula(): Location {
        val ubicacionAula = Location("aula")
        ubicacionAula.latitude = AULA_LATITUD
        ubicacionAula.longitude = AULA_LONGITUD
        return ubicacionAula
    }
    
    /**
     * Calcula la distancia entre dos ubicaciones en metros
     */
    fun calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float {
        return ubicacion1.distanceTo(ubicacion2)
    }
    
    /**
     * Detiene las actualizaciones de ubicación
     */
    fun detenerActualizacionesUbicacion() {
        try {
            locationManager?.removeUpdates(this)
        } catch (e: Exception) {
            Log.e(TAG, "Error al detener actualizaciones de ubicación", e)
        }
    }
    
    // Métodos del LocationListener
    override fun onLocationChanged(location: Location) {
        this.location = location
        Log.d(TAG, "Ubicación actualizada: ${location.latitude}, ${location.longitude}")
    }
    
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        Log.d(TAG, "Estado del proveedor $provider cambió a $status")
    }
    
    override fun onProviderEnabled(provider: String) {
        Log.d(TAG, "Proveedor $provider habilitado")
        if (provider == LocationManager.GPS_PROVIDER) {
            isGPSEnabled = true
        } else if (provider == LocationManager.NETWORK_PROVIDER) {
            isNetworkEnabled = true
        }
        canGetLocation = isGPSEnabled || isNetworkEnabled
    }
    
    override fun onProviderDisabled(provider: String) {
        Log.d(TAG, "Proveedor $provider deshabilitado")
        if (provider == LocationManager.GPS_PROVIDER) {
            isGPSEnabled = false
        } else if (provider == LocationManager.NETWORK_PROVIDER) {
            isNetworkEnabled = false
        }
        canGetLocation = isGPSEnabled || isNetworkEnabled
    }
    
    /**
     * Verifica si se puede obtener ubicación
     */
    fun puedeObtenerUbicacion(): Boolean {
        return canGetLocation && verificarPermisos()
    }
}
