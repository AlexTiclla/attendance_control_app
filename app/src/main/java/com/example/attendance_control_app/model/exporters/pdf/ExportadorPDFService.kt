package com.example.attendance_control_app.model.exporters.pdf

import android.content.Context
import android.util.Log
import com.example.attendance_control_app.model.exporters.ExportadorDocumento
import com.example.attendance_control_app.model.exporters.ResultadoExportacion
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.DetalleLista
import java.io.File
import java.io.FileOutputStream

/**
 * Servicio que exporta datos a formato PDF.
 * 
 * NOTA: Este servicio simula ser el exportador original que YA EXISTE.
 * Implementa directamente ExportadorDocumento sin necesidad de adapter.
 * 
 * Es el formato original del sistema, por eso trabaja directamente
 * con la interfaz común.
 * 
 * @property context Contexto de Android para acceso a filesystem
 */
class ExportadorPDFService(private val context: Context) : ExportadorDocumento {
    
    companion object {
        private const val TAG = "ExportadorPDFService"
    }
    
    /**
     * Implementa directamente el método de la interfaz ExportadorDocumento.
     * No necesita conversión de datos porque es el formato original.
     * 
     * @param listaAsistencia Lista de asistencia a exportar
     * @param detalles Detalles de asistencia de los estudiantes
     * @return ResultadoExportacion con el resultado de la operación
     */
    override fun exportar(
        listaAsistencia: ListaAsistencia,
        detalles: List<DetalleLista>
    ): ResultadoExportacion {
        return try {
            Log.d(TAG, "Exportando a PDF: lista ${listaAsistencia.id}")
            
            // Crear directorio si no existe
            val directorio = File(context.getExternalFilesDir(null), "exportaciones")
            if (!directorio.exists()) {
                directorio.mkdirs()
            }
            
            // Crear archivo PDF
            val nombreArchivo = "asistencia_${listaAsistencia.fecha}.pdf"
            val archivo = File(directorio, nombreArchivo)
            
            // Generar contenido PDF
            val contenido = generarContenidoPDF(listaAsistencia, detalles)
            
            // Escribir archivo
            val outputStream = FileOutputStream(archivo)
            outputStream.write(contenido.toByteArray())
            outputStream.close()
            
            Log.d(TAG, "PDF generado exitosamente: ${archivo.absolutePath}")
            
            ResultadoExportacion(
                exitoso = true,
                mensaje = "PDF exportado exitosamente",
                rutaArchivo = archivo.absolutePath
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al exportar PDF: ${e.message}", e)
            ResultadoExportacion(
                exitoso = false,
                mensaje = "Error al exportar PDF: ${e.message}"
            )
        }
    }
    
    /**
     * Genera el contenido del PDF.
     * 
     * NOTA: Esta es una implementación simplificada.
     * En producción se usaría una biblioteca como iText o Apache PDFBox.
     * 
     * @param listaAsistencia Lista de asistencia
     * @param detalles Detalles de asistencia
     * @return Contenido del PDF como String
     */
    private fun generarContenidoPDF(
        listaAsistencia: ListaAsistencia,
        detalles: List<DetalleLista>
    ): String {
        val presentes = detalles.count { it.estaPresente() }
        val ausentes = detalles.size - presentes
        
        return """
            ╔═══════════════════════════════════════════════════════╗
            ║        REPORTE DE ASISTENCIA - PDF                    ║
            ╚═══════════════════════════════════════════════════════╝
            
            Fecha: ${listaAsistencia.fecha}
            Horario: ${listaAsistencia.horaInicio} - ${listaAsistencia.horaFin}
            Grupo: ${listaAsistencia.grupoId}
            Código: ${listaAsistencia.codigoAsistencia ?: "N/A"}
            
            ───────────────────────────────────────────────────────
            ESTADÍSTICAS
            ───────────────────────────────────────────────────────
            Total Estudiantes: ${detalles.size}
            Presentes: $presentes
            Ausentes: $ausentes
            Porcentaje: ${if (detalles.isNotEmpty()) (presentes * 100 / detalles.size) else 0}%
            
            ───────────────────────────────────────────────────────
            DETALLES DE ASISTENCIA
            ───────────────────────────────────────────────────────
            ${detalles.joinToString("\n") { detalle ->
                "Estudiante ${detalle.estudianteId}: ${detalle.estadoAsistencia.uppercase()} - ${detalle.horaEscaneada}"
            }}
            
            ───────────────────────────────────────────────────────
            Generado por Sistema de Control de Asistencia
        """.trimIndent()
    }
}

