package com.example.attendance_control_app.model.services

import android.util.Log
import android.graphics.Bitmap
import android.graphics.Color
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import com.example.attendance_control_app.controller.AsistenciaController
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.util.Hashtable

/**
 * Servicio para manejar funcionalidades de códigos QR
 * Implementa la lógica de negocio para decodificar y procesar QRs
 */
class QRServiceModel(private val context: Context) {
    
    companion object {
        private const val TAG = "QRService"
        private const val QR_PREFIX = "ATTENDANCE_"
        private val json = Json { ignoreUnknownKeys = true }
    }
    
    /**
     * Decodifica un código QR y extrae los datos de asistencia
     */
    fun decodificarQR(codigoQR: String): AsistenciaController.DatosQR? {
        return try {
            Log.d(TAG, "Decodificando QR: $codigoQR")
            
            if (!validarFormatoQR(codigoQR)) {
                Log.w(TAG, "Formato de QR inválido")
                return null
            }
            
            // Remover prefijo si existe
            val datos = if (codigoQR.startsWith(QR_PREFIX)) {
                codigoQR.removePrefix(QR_PREFIX)
            } else {
                codigoQR
            }
            
            // Intentar decodificar como JSON
            val datosDecodificados = decodificarDatosJSON(datos)
            if (datosDecodificados != null) {
                Log.d(TAG, "QR decodificado exitosamente - Lista ID: ${datosDecodificados.listaId}")
                return datosDecodificados
            }
            
            // Fallback: intentar decodificar como código simple (ID de lista)
            val listaId = datos.toLongOrNull()
            if (listaId != null) {
                Log.d(TAG, "QR decodificado como ID simple: $listaId")
                return AsistenciaController.DatosQR(
                    listaId = listaId,
                    fecha = "",
                    grupoId = 0L
                )
            }
            
            Log.w(TAG, "No se pudo decodificar el QR")
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error al decodificar QR", e)
            null
        }
    }
    
    /**
     * Valida el formato básico del código QR
     */
    private fun validarFormatoQR(datos: String): Boolean {
        return datos.isNotBlank() && datos.length >= 6
    }
    
    /**
     * Intenta decodificar los datos como JSON
     */
    private fun decodificarDatosJSON(datos: String): AsistenciaController.DatosQR? {
        return try {
            val jsonElement = json.parseToJsonElement(datos)
            val jsonObject = jsonElement.jsonObject
            
            val listaId = jsonObject["lista_id"]?.jsonPrimitive?.long
            val fecha = jsonObject["fecha"]?.jsonPrimitive?.content ?: ""
            val grupoId = jsonObject["grupo_id"]?.jsonPrimitive?.long ?: 0L
            
            if (listaId != null) {
                AsistenciaController.DatosQR(
                    listaId = listaId,
                    fecha = fecha,
                    grupoId = grupoId
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.d(TAG, "No es JSON válido, intentando otros formatos")
            null
        }
    }
    
    /**
     * Desencripta datos si están encriptados (para futuras implementaciones)
     */
    private fun desencriptarDatos(datosEncriptados: String): String {
        // Por ahora, retornar los datos sin cambios
        // En el futuro se puede implementar desencriptación real
        return datosEncriptados
    }
    
    /**
     * Valida que los datos QR no hayan expirado
     */
    fun validarExpiracion(datosQR: AsistenciaController.DatosQR): Boolean {
        // Por ahora, todos los QR son válidos
        // En el futuro se puede implementar validación de tiempo basada en datosQR.timestamp
        Log.d(TAG, "Validando expiración para lista ID: ${datosQR.listaId}")
        return true
    }
    
    /**
     * Genera el contenido de un QR para una lista de asistencia (para docentes)
     */
    fun generarContenidoQR(listaId: Long, fecha: String, grupoId: Long): String {
        val jsonString = """
            {
                "lista_id": $listaId,
                "fecha": "$fecha",
                "grupo_id": $grupoId,
                "timestamp": ${System.currentTimeMillis()}
            }
        """.trimIndent()
        
        return "$QR_PREFIX$jsonString"
    }

    fun generarQR(contenido: String, callback: (Bitmap?) -> Unit) {
        try {
            Log.d(TAG, "Generando QR para: $contenido")
            
            val writer = QRCodeWriter()
            val hints = Hashtable<EncodeHintType, String>()
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            
            val bitMatrix: BitMatrix = writer.encode(
                contenido,
                BarcodeFormat.QR_CODE,
                400,
                400,
                hints
            )
            
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            
            Log.d(TAG, "QR generado exitosamente")
            callback(bitmap)
        } catch (e: WriterException) {
            Log.e(TAG, "Error al escribir QR", e)
            callback(null)
        } catch (e: Exception) {
            Log.e(TAG, "Error al generar QR", e)
            callback(null)
        }
    }
    
    fun descargarYCompartirQR(contenido: String, codigoAsistencia: String, callback: (Boolean) -> Unit) {
        try {
            Log.d(TAG, "Descargando y compartiendo QR para código: $codigoAsistencia")
            
            // Generar el QR
            generarQR(contenido) { bitmap ->
                if (bitmap != null) {
                    // Guardar el bitmap en almacenamiento
                    val nombreArchivo = "QR_Asistencia_$codigoAsistencia.png"
                    val archivo = guardarBitmapEnAlmacenamiento(bitmap, nombreArchivo)
                    
                    if (archivo != null) {
                        // Crear intent para compartir
                        val shareIntent = crearIntentCompartir(archivo, codigoAsistencia)
                        context.startActivity(Intent.createChooser(shareIntent, "Compartir QR de Asistencia"))
                        callback(true)
                    } else {
                        Log.e(TAG, "Error al guardar archivo QR")
                        callback(false)
                    }
                } else {
                    Log.e(TAG, "Error al generar bitmap del QR")
                    callback(false)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al descargar y compartir QR", e)
            callback(false)
        }
    }
    
    /**
     * Guarda un bitmap en el almacenamiento externo
     */
    private fun guardarBitmapEnAlmacenamiento(bitmap: Bitmap, nombreArchivo: String): File? {
        return try {
            val directorio = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "QR_Asistencia")
            if (!directorio.exists()) {
                directorio.mkdirs()
            }
            
            val archivo = File(directorio, nombreArchivo)
            val outputStream = FileOutputStream(archivo)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()
            
            Log.d(TAG, "QR guardado en: ${archivo.absolutePath}")
            archivo
        } catch (e: IOException) {
            Log.e(TAG, "Error al guardar bitmap", e)
            null
        }
    }
    
    /**
     * Crea un intent para compartir el archivo QR
     */
    private fun crearIntentCompartir(archivo: File, codigoAsistencia: String): Intent {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "image/png"
        
        // Usar FileProvider para compartir el archivo de manera segura
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivo
        )
        
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
        shareIntent.putExtra(Intent.EXTRA_TEXT, 
            "Código QR para asistencia\nCódigo manual: $codigoAsistencia\n\nEscanea el QR o ingresa el código para registrar tu asistencia.")
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Código de Asistencia - $codigoAsistencia")
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        
        return shareIntent
    }
}
