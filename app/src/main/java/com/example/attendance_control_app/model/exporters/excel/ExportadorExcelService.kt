package com.example.attendance_control_app.model.exporters.excel

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream

/**
 * Servicio de terceros que exporta datos a formato Excel.
 * 
 * IMPORTANTE: Este es un Service/Adaptee con INTERFAZ INCOMPATIBLE.
 * NO implementa ExportadorDocumento, por eso necesita un Adapter.
 * 
 * Simula un servicio de biblioteca externa con una interfaz diferente.
 * El método generarExcel() no coincide con exportar() de ExportadorDocumento.
 * 
 * @property context Contexto de Android para acceso a filesystem
 */
class ExportadorExcelService(private val context: Context) {
    
    companion object {
        private const val TAG = "ExportadorExcelService"
    }
    
    /**
     * Genera un archivo Excel con los datos proporcionados.
     * 
     * NOTA: Esta interfaz es INCOMPATIBLE con ExportadorDocumento.
     * - Recibe TablaExcel en lugar de ListaAsistencia + DetalleLista
     * - Retorna String en lugar de ResultadoExportacion
     * - Método se llama generarExcel() en lugar de exportar()
     * 
     * Por estas incompatibilidades necesitamos un Adapter.
     * 
     * @param tablaExcel Estructura de datos específica para Excel
     * @return Ruta del archivo Excel generado
     * @throws Exception Si hay error al generar el archivo
     */
    fun generarExcel(tablaExcel: TablaExcel): String {
        Log.d(TAG, "Generando Excel con ${tablaExcel.filas.size} filas")
        
        // Crear directorio si no existe
        val directorio = File(context.getExternalFilesDir(null), "exportaciones")
        if (!directorio.exists()) {
            directorio.mkdirs()
        }
        
        // Crear archivo Excel
        val nombreArchivo = "asistencia_${tablaExcel.fecha}.xlsx"
        val archivo = File(directorio, nombreArchivo)
        
        // Generar contenido Excel (simplificado - CSV format)
        // En producción se usaría Apache POI
        val contenido = construirContenidoExcel(tablaExcel)
        val outputStream = FileOutputStream(archivo)
        outputStream.write(contenido.toByteArray())
        outputStream.close()
        
        Log.d(TAG, "Excel generado exitosamente: ${archivo.absolutePath}")
        return archivo.absolutePath
    }
    
    /**
     * Construye el contenido del archivo Excel.
     * 
     * NOTA: Implementación simplificada usando formato CSV/TSV.
     * En producción se usaría Apache POI para generar archivos .xlsx reales.
     * 
     * @param tablaExcel Datos en formato de tabla
     * @return Contenido del archivo como String
     */
    private fun construirContenidoExcel(tablaExcel: TablaExcel): String {
        val separador = "\t" // Tab para simular Excel
        
        // Construir cabecera
        val header = tablaExcel.encabezados.joinToString(separador)
        
        // Construir filas
        val filas = tablaExcel.filas.joinToString("\n") { fila ->
            fila.joinToString(separador)
        }
        
        return """
            REPORTE DE ASISTENCIA - EXCEL
            Fecha: ${tablaExcel.fecha}
            
            $header
            $filas
            
            Total de registros: ${tablaExcel.filas.size}
        """.trimIndent()
    }
}

