package com.example.attendance_control_app.controller

import android.app.Activity
import android.util.Log
import android.graphics.Bitmap
import com.example.attendance_control_app.model.services.QRServiceModel

/**
 * Controlador para manejar funcionalidades de códigos QR
 * Implementa el patrón MVC coordinando entre vista y servicios
 */

class QRController(vistaParam: Activity) {
    
    companion object {
        private const val TAG = "QRController"
    }
    
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador
    private val vista: Activity = vistaParam
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val qrServiceModel: QRServiceModel = QRServiceModel(vista)
    private val asistenciaController: AsistenciaController = AsistenciaController(vista)
    

    
    /**
     * Procesa un código QR escaneado
     */
    fun procesarQR(codigoQR: String): AsistenciaController.DatosQR? {
        Log.d(TAG, "Procesando QR: $codigoQR")
        
        return try {
            val datosQR = qrServiceModel.decodificarQR(codigoQR)
            if (datosQR == null) {
                Log.w(TAG, "No se pudo decodificar el QR")
                return null
            }
            
            // Validar expiración
            if (!qrServiceModel.validarExpiracion(datosQR)) {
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

    /**
 * Genera un código QR a partir de una URL
 */
fun generarQR(url: String, callback: (Bitmap?) -> Unit) {
    qrServiceModel.generarQR(url) { bitmap ->
        callback(bitmap)
    }
}

/**
 * Descarga y comparte un código QR
 */
fun descargarYCompartirQR(contenido: String, codigoAsistencia: String, callback: (Boolean) -> Unit) {
    qrServiceModel.descargarYCompartirQR(contenido, codigoAsistencia) { exito ->
        callback(exito)
    }
}
}
