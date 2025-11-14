package com.example.attendance_control_app.model.exporters

import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.DetalleLista

/**
 * Interfaz común para exportadores de documentos.
 * Define el protocolo que todos los exportadores deben seguir.
 * 
 * Esta es la Client Interface del patrón Adapter según refactoring.guru.
 * 
 * Los exportadores pueden implementar esta interfaz de dos formas:
 * 1. Directamente: Como ExportadorPDFService (ya existe)
 * 2. A través de un Adapter: Como ExportadorExcelAdapter (nuevo)
 */
interface ExportadorDocumento {
    
    /**
     * Exporta una lista de asistencia y sus detalles a un documento.
     * 
     * @param listaAsistencia La lista de asistencia a exportar
     * @param detalles La lista de detalles (asistencias de estudiantes)
     * @return ResultadoExportacion con el resultado de la exportación
     */
    fun exportar(
        listaAsistencia: ListaAsistencia,
        detalles: List<DetalleLista>
    ): ResultadoExportacion
}