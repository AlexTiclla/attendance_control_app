package com.example.attendance_control_app.controller

import android.app.Activity
import android.util.Log
import com.example.attendance_control_app.model.services.QRService

/**
 * Controlador para manejar funcionalidades de códigos QR
 * Implementa el patrón MVC coordinando entre vista y servicios
 */
class QRController(private val activity: Activity) {
    
    companion object {
        private const val TAG = "QRController"
    }
    
    private val qrService: QRService = QRService()
    private val asistenciaController: AsistenciaController = AsistenciaController(activity)
    
    /**
     * Procesa un código QR escaneado
     */
    fun procesarQR(codigoQR: String): AsistenciaController.DatosQR? {
        Log.d(TAG, "Procesando QR: $codigoQR")
        
        return try {
            val datosQR = qrService.decodificarQR(codigoQR)
            if (datosQR == null) {
                Log.w(TAG, "No se pudo decodificar el QR")
                return null
            }
            
            // Validar expiración
            if (!qrService.validarExpiracion(datosQR)) {
                Log.w(TAG, "QR expirado")
                return null
            }
            
            Log.d(TAG, "QR procesado exitosamente - Lista ID: ${datosQR.listaId}")
            datosQR
        } catch (e: Exception) {
            Log.e(TAG, "Error al procesar QR", e)
            null
        }
    }
    
    /**
     * Registra asistencia usando los datos del QR
     */
    fun registrarAsistenciaQR(
        datosQR: AsistenciaController.DatosQR,
        onResult: (AsistenciaController.ResultadoAsistencia) -> Unit
    ) {
        Log.d(TAG, "Registrando asistencia con QR - Lista ID: ${datosQR.listaId}")
        
        asistenciaController.registrarAsistenciaQR(datosQR, onResult)
    }
    
    /**
     * Valida el formato de un código QR
     */
    fun validarFormatoQR(codigoQR: String): Boolean {
        return codigoQR.isNotBlank() && codigoQR.length >= 6
    }
}
