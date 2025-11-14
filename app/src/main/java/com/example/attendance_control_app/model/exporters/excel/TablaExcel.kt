package com.example.attendance_control_app.model.exporters.excel

/**
 * Estructura de datos específica para exportación Excel.
 * Esta estructura es diferente a la que espera ExportadorDocumento.
 * 
 * Representa los datos en formato de tabla (filas y columnas)
 * como lo espera el servicio de Excel.
 * 
 * @property fecha Fecha del reporte
 * @property encabezados Lista de nombres de columnas
 * @property filas Lista de filas, donde cada fila es una lista de valores
 */
data class TablaExcel(
    val fecha: String,
    val encabezados: List<String>,
    val filas: List<List<String>>
)

