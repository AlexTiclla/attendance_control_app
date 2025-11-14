package com.example.attendance_control_app.model.exporters

/**
 * Resultado de una operación de exportación.
 * DTO utilizado por todos los exportadores para retornar el resultado.
 * 
 * @property exitoso Indica si la exportación fue exitosa
 * @property mensaje Mensaje descriptivo del resultado
 * @property rutaArchivo Ruta del archivo generado (null si falló)
 */
data class ResultadoExportacion(
    val exitoso: Boolean,
    val mensaje: String,
    val rutaArchivo: String? = null
)

