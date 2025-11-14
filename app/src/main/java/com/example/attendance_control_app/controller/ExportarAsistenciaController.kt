package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.services.ExportarAsistenciaService
import com.example.attendance_control_app.view.teacher.ExportarAsistenciaView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Controlador para gestionar la lógica de presentación de exportación de asistencia.
 * 
 * Arquitectura MVC:
 * - Tiene instancia de la vista (ExportarAsistenciaView)
 * - Tiene instancia del modelo (ExportarAsistenciaService)
 * - Coordina las interacciones entre vista y modelo
 * 
 * Responsabilidades:
 * - Validar entradas del usuario
 * - Coordinar llamadas entre Vista y Modelo
 * - Manejar estados de la UI (carga, éxito, error)
 * - Transformar datos del modelo para la vista
 * 
 * @property view Referencia directa a la vista
 * @property exportarAsistenciaService Servicio de lógica de negocio
 */
class ExportarAsistenciaController(
    private val view: ExportarAsistenciaView,
    private val exportarAsistenciaService: ExportarAsistenciaService
) {
    
    companion object {
        private const val TAG = "ExportarAsistenciaController"
    }
    
    /**
     * Exporta una lista de asistencia al formato especificado.
     * 
     * Este es el método principal del controlador que:
     * 1. Valida entrada
     * 2. Muestra estado de carga en la vista
     * 3. Llama al servicio para exportar
     * 4. Maneja el resultado (éxito/error)
     * 5. Actualiza la vista con el resultado
     * 
     * @param listaId ID de la lista de asistencia
     * @param formato Formato de exportación (PDF o EXCEL)
     */
    suspend fun exportarAsistencia(listaId: Long, formato: String) {
        try {
            Log.d(TAG, "Iniciando exportación: lista=$listaId, formato=$formato")
            
            // 1. Validar entrada
            val validacion = validarEntrada(listaId, formato)
            if (!validacion.first) {
                withContext(Dispatchers.Main) {
                    view.ocultarCargando()
                    view.mostrarError(validacion.second)
                }
                return
            }
            
            // 2. Mostrar estado de carga
            withContext(Dispatchers.Main) {
                view.mostrarCargando("Exportando a $formato...")
            }
            
            // 3. Llamar al servicio para exportar
            val resultado = exportarAsistenciaService.exportarListaAsistencia(listaId, formato)
            
            // 4. Ocultar cargando
            withContext(Dispatchers.Main) {
                view.ocultarCargando()
            }
            
            // 5. Manejar resultado
            if (resultado.exitoso) {
                manejarExito(resultado)
            } else {
                manejarError(resultado.mensaje)
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error en exportación: ${e.message}", e)
            withContext(Dispatchers.Main) {
                view.ocultarCargando()
                manejarError("Error inesperado: ${e.message}")
            }
        }
    }
    
    /**
     * Valida los datos de entrada antes de exportar.
     * 
     * @param listaId ID de la lista de asistencia
     * @param formato Formato de exportación
     * @return Par (esValido, mensajeError)
     */
    private fun validarEntrada(listaId: Long, formato: String): Pair<Boolean, String> {
        // Validar listaId
        if (listaId <= 0) {
            Log.w(TAG, "ID de lista inválido: $listaId")
            return Pair(false, "ID de lista inválido")
        }
        
        // Validar formato
        if (formato.isBlank()) {
            Log.w(TAG, "Formato vacío")
            return Pair(false, "Debe seleccionar un formato de exportación")
        }
        
        // Validar formato soportado
        if (!exportarAsistenciaService.esFormatoSoportado(formato)) {
            Log.w(TAG, "Formato no soportado: $formato")
            return Pair(false, "Formato no soportado: $formato")
        }
        
        return Pair(true, "")
    }
    
    /**
     * Maneja el resultado exitoso de la exportación.
     * Actualiza la vista con mensaje de éxito y opción de compartir.
     * 
     * @param resultado ResultadoExportacion con los datos del resultado
     */
    private suspend fun manejarExito(resultado: com.example.attendance_control_app.model.exporters.ResultadoExportacion) {
        withContext(Dispatchers.Main) {
            Log.d(TAG, "Exportación exitosa: ${resultado.rutaArchivo}")
            view.mostrarExito(resultado.mensaje, resultado.rutaArchivo ?: "")
        }
    }
    
    /**
     * Maneja errores en la exportación.
     * Actualiza la vista con mensaje de error.
     * 
     * @param mensaje Mensaje de error
     */
    private suspend fun manejarError(mensaje: String) {
        withContext(Dispatchers.Main) {
            Log.e(TAG, "Error en exportación: $mensaje")
            view.mostrarError(mensaje)
        }
    }
    
    /**
     * Verifica si un formato específico es soportado.
     * 
     * @param formato Formato a verificar
     * @return true si el formato es soportado
     */
    fun esFormatoSoportado(formato: String): Boolean {
        return exportarAsistenciaService.esFormatoSoportado(formato)
    }
}

