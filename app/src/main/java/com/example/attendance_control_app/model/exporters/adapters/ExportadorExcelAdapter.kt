package com.example.attendance_control_app.model.exporters.adapters

import android.content.Context
import android.util.Log
import com.example.attendance_control_app.model.exporters.ExportadorDocumento
import com.example.attendance_control_app.model.exporters.ResultadoExportacion
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.exporters.excel.ExportadorExcelService
import com.example.attendance_control_app.model.exporters.excel.TablaExcel

/**
 * Adaptador que permite usar ExportadorExcelService como ExportadorDocumento.
 * 
 * Este es el ADAPTER del patrón Adapter según refactoring.guru.
 * 
 * Responsabilidades:
 * - Implementa ExportadorDocumento (Client Interface)
 * - Envuelve ExportadorExcelService (Service/Adaptee)
 * - Traduce datos del formato común al formato específico de Excel
 * - Adapta la llamada entre interfaces incompatibles
 * 
 * Flujo del patrón Adapter:
 * 1. Cliente llama a exportar() (interfaz común)
 * 2. Adapter convierte datos (ListaAsistencia/DetalleLista → TablaExcel)
 * 3. Adapter llama a generarExcel() del Service (interfaz incompatible)
 * 4. Adapter convierte resultado (String → ResultadoExportacion)
 * 5. Adapter retorna resultado en formato común
 * 
 * @property context Contexto de Android para el service
 */
class ExportadorExcelAdapter(context: Context) : ExportadorDocumento {
    
    companion object {
        private const val TAG = "ExportadorExcelAdapter"
    }
    
    // Envuelve el servicio de Excel (Adaptee)
    private val exportadorExcelService: ExportadorExcelService = ExportadorExcelService(context)
    
    /**
     * Implementa el método de la interfaz ExportadorDocumento.
     * Este es el punto de entrada del patrón Adapter.
     * 
     * Convierte los datos del formato común al formato específico de Excel
     * y delega al servicio de Excel.
     * 
     * @param listaAsistencia Lista de asistencia (formato común)
     * @param detalles Detalles de asistencia (formato común)
     * @return ResultadoExportacion (formato común)
     */
    override fun exportar(
        listaAsistencia: ListaAsistencia,
        detalles: List<DetalleLista>
    ): ResultadoExportacion {
        return try {
            Log.d(TAG, "Adaptando exportación a Excel para lista ${listaAsistencia.id}")
            
            // PASO 1: Convertir datos del formato común al formato específico de Excel
            val tablaExcel = convertirATablaExcel(listaAsistencia, detalles)
            
            // PASO 2: Llamar al servicio de Excel con el formato que espera
            // Esta es la interfaz incompatible: generarExcel(TablaExcel): String
            val rutaArchivo = exportadorExcelService.generarExcel(tablaExcel)
            
            // PASO 3: Convertir el resultado al formato común
            Log.d(TAG, "Excel generado exitosamente: $rutaArchivo")
            ResultadoExportacion(
                exitoso = true,
                mensaje = "Excel exportado exitosamente",
                rutaArchivo = rutaArchivo
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al adaptar exportación Excel: ${e.message}", e)
            ResultadoExportacion(
                exitoso = false,
                mensaje = "Error al exportar Excel: ${e.message}"
            )
        }
    }
    
    /**
     * Convierte los datos del formato común al formato específico de Excel.
     * Esta es la TRADUCCIÓN DE DATOS que realiza el adaptador.
     * 
     * Transforma:
     * - ListaAsistencia + List<DetalleLista> → TablaExcel
     * 
     * @param listaAsistencia Lista de asistencia en formato común
     * @param detalles Detalles de asistencia en formato común
     * @return TablaExcel en el formato específico que espera ExportadorExcelService
     */
    private fun convertirATablaExcel(
        listaAsistencia: ListaAsistencia,
        detalles: List<DetalleLista>
    ): TablaExcel {
        Log.d(TAG, "Convirtiendo datos al formato TablaExcel")
        
        // Definir encabezados de la tabla
        val encabezados = listOf(
            "ID Estudiante",
            "Estado",
            "Lugar",
            "Hora Escaneada",
            "Fecha Lista",
            "Horario"
        )
        
        // Convertir cada detalle en una fila
        val filas = detalles.map { detalle ->
            listOf(
                detalle.estudianteId.toString(),
                detalle.estadoAsistencia.uppercase(),
                detalle.lugar,
                detalle.horaEscaneada,
                listaAsistencia.fecha,
                "${listaAsistencia.horaInicio} - ${listaAsistencia.horaFin}"
            )
        }
        
        return TablaExcel(
            fecha = listaAsistencia.fecha,
            encabezados = encabezados,
            filas = filas
        )
    }
}

