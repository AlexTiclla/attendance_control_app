package com.example.attendance_control_app.model.services

import android.content.Context
import android.util.Log
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.exporters.ExportadorDocumento
import com.example.attendance_control_app.model.exporters.ResultadoExportacion
import com.example.attendance_control_app.model.exporters.pdf.ExportadorPDFService
import com.example.attendance_control_app.model.exporters.adapters.ExportadorExcelAdapter
import com.example.attendance_control_app.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Servicio de negocio para exportación de listas de asistencia.
 * 
 * Responsabilidades:
 * - Lógica de negocio de exportación
 * - Obtener datos de lista de asistencia y detalles
 * - Seleccionar exportador según formato solicitado
 * - Usar interfaz común ExportadorDocumento
 * 
 * Este es el CLIENTE del patrón Adapter que usa la interfaz común.
 * 
 * @property context Contexto de Android
 * @property asistenciaDAO DAO para acceso a datos de asistencia
 */
class ExportarAsistenciaService(
    private val context: Context,
    private val asistenciaDAO: AsistenciaDAOFuncional
) {
    
    companion object {
        private const val TAG = "ExportarAsistenciaService"
        
        // Formatos soportados
        const val FORMATO_PDF = "PDF"
        const val FORMATO_EXCEL = "EXCEL"
    }
    
    /**
     * Exporta una lista de asistencia al formato especificado.
     * 
     * Este es el método principal que:
     * 1. Obtiene datos de lista y detalles
     * 2. Selecciona el exportador según formato
     * 3. Llama al método exportar() de la interfaz común
     * 4. Retorna resultado
     * 
     * @param listaId ID de la lista de asistencia
     * @param formato Formato de exportación (PDF o EXCEL)
     * @return ResultadoExportacion con el resultado de la operación
     */
    suspend fun exportarListaAsistencia(
        listaId: Long,
        formato: String
    ): ResultadoExportacion {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Exportando lista $listaId a formato $formato")
                
                // 1. Obtener datos de lista y detalles
                val datosLista = obtenerDatosLista(listaId)
                if (datosLista == null) {
                    return@withContext ResultadoExportacion(
                        exitoso = false,
                        mensaje = "No se encontró la lista de asistencia"
                    )
                }
                
                val (listaAsistencia, detalles) = datosLista
                
                // Validar que haya detalles
                if (detalles.isEmpty()) {
                    return@withContext ResultadoExportacion(
                        exitoso = false,
                        mensaje = "No hay registros de asistencia para exportar"
                    )
                }
                
                // 2. Seleccionar exportador según formato
                val exportador = seleccionarExportador(formato)
                if (exportador == null) {
                    return@withContext ResultadoExportacion(
                        exitoso = false,
                        mensaje = "Formato no soportado: $formato"
                    )
                }
                
                // 3. Llamar al método exportar() de la interfaz común
                // Aquí es donde el patrón Adapter entra en acción:
                // - PDF: usa ExportadorPDFService directamente
                // - Excel: usa ExportadorExcelAdapter (que envuelve ExportadorExcelService)
                val resultado = exportador.exportar(listaAsistencia, detalles)
                
                Log.d(TAG, "Exportación completada: ${resultado.exitoso}")
                resultado
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al exportar lista: ${e.message}", e)
                ResultadoExportacion(
                    exitoso = false,
                    mensaje = "Error al exportar: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Obtiene los datos de lista y detalles desde la base de datos.
     * 
     * @param listaId ID de la lista de asistencia
     * @return Par de (ListaAsistencia, List<DetalleLista>) o null si no se encuentra
     */
    private suspend fun obtenerDatosLista(listaId: Long): Pair<ListaAsistencia, List<DetalleLista>>? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Obteniendo datos de lista $listaId")
                
                // Obtener lista de asistencia
                val listaAsistencia = asistenciaDAO.buscarListaPorId(listaId) ?: run {
                    Log.w(TAG, "Lista de asistencia no encontrada: $listaId")
                    return@withContext null
                }
                
                // Obtener detalles de asistencia de la lista
                val detalles = obtenerDetallesPorLista(listaId)
                
                Log.d(TAG, "Datos obtenidos: ${detalles.size} detalles")
                Pair(listaAsistencia, detalles)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener datos: ${e.message}", e)
                null
            }
        }
    }
    
    /**
     * Obtiene los detalles de asistencia de una lista específica.
     * 
     * @param listaId ID de la lista de asistencia
     * @return Lista de DetalleLista
     */
    private suspend fun obtenerDetallesPorLista(listaId: Long): List<DetalleLista> {
        return withContext(Dispatchers.IO) {
            try {
                val detalles = SupabaseClient.client.postgrest["detalle_lista"]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.listaAsistenciaId == listaId }
                
                detalles
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener detalles por lista: ${e.message}", e)
                emptyList()
            }
        }
    }
    
    /**
     * Selecciona el exportador apropiado según el formato solicitado.
     * 
     * Este método implementa la selección del patrón Adapter:
     * - PDF: Retorna ExportadorPDFService (implementa directamente ExportadorDocumento)
     * - Excel: Retorna ExportadorExcelAdapter (adapta ExportadorExcelService)
     * 
     * Ambos implementan ExportadorDocumento, por lo que el cliente
     * puede usarlos de forma intercambiable.
     * 
     * @param formato Formato de exportación (PDF o EXCEL)
     * @return Instancia de ExportadorDocumento o null si el formato no es soportado
     */
    private fun seleccionarExportador(formato: String): ExportadorDocumento? {
        return when (formato.uppercase()) {
            FORMATO_PDF -> {
                Log.d(TAG, "Seleccionado exportador PDF (implementación directa)")
                ExportadorPDFService(context)
            }
            FORMATO_EXCEL -> {
                Log.d(TAG, "Seleccionado exportador Excel (a través de adapter)")
                ExportadorExcelAdapter(context)
            }
            else -> {
                Log.w(TAG, "Formato no soportado: $formato")
                null
            }
        }
    }
    
    /**
     * Verifica si un formato es soportado.
     * 
     * @param formato Formato a verificar
     * @return true si el formato es soportado
     */
    fun esFormatoSoportado(formato: String): Boolean {
        return formato.uppercase() in listOf(FORMATO_PDF, FORMATO_EXCEL)
    }
}

