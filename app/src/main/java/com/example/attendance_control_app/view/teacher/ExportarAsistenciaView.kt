package com.example.attendance_control_app.view.teacher

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.ExportarAsistenciaController
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.services.ExportarAsistenciaService
import kotlinx.coroutines.launch
import java.io.File

/**
 * Actividad para exportar listas de asistencia a diferentes formatos.
 * Implementa la interfaz de usuario siguiendo el patrón MVC.
 * 
 * Arquitectura MVC:
 * - Vista: Esta clase (maneja UI y eventos)
 * - Controlador: ExportarAsistenciaController (coordina vista y modelo)
 * - Modelo: ExportarAsistenciaService (lógica de negocio)
 * 
 * El docente puede exportar la lista de asistencia a:
 * - PDF (formato original, implementa directamente ExportadorDocumento)
 * - Excel (formato nuevo, usa patrón Adapter)
 */
class ExportarAsistenciaView : AppCompatActivity() {
    
    companion object {
        private const val TAG = "ExportarAsistenciaView"
        const val EXTRA_LISTA_ID = "listaId"
    }
    
    // Componentes de la interfaz
    private lateinit var btnExportarPDF: Button
    private lateinit var btnExportarExcel: Button
    private lateinit var btnVolver: Button
    
    // Controlador
    private lateinit var controller: ExportarAsistenciaController
    
    // Diálogo de progreso
    private var progressDialog: ProgressDialog? = null
    
    // Datos
    private var listaId: Long = -1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exportar_asistencia)
        
        // Obtener listaId del intent
        listaId = intent.getLongExtra(EXTRA_LISTA_ID, -1)
        
        if (listaId == -1L) {
            Log.e(TAG, "ID de lista no válido")
            Toast.makeText(this, "Error: ID de lista inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        Log.d(TAG, "Iniciando con listaId: $listaId")
        
        // Inicializar controlador
        val asistenciaDAO = AsistenciaDAOFuncional()
        val exportarService = ExportarAsistenciaService(this, asistenciaDAO)
        controller = ExportarAsistenciaController(this, exportarService)
        
        // Inicializar vistas
        inicializarVistas()
        
        // Configurar botones
        configurarBotones()
    }
    
    /**
     * Inicializa las vistas de la actividad.
     */
    private fun inicializarVistas() {
        btnExportarPDF = findViewById(R.id.btnExportarPDF)
        btnExportarExcel = findViewById(R.id.btnExportarExcel)
        btnVolver = findViewById(R.id.btnVolver)
    }
    
    /**
     * Configura los listeners de los botones.
     */
    private fun configurarBotones() {
        // Botón Exportar a PDF
        btnExportarPDF.setOnClickListener {
            Log.d(TAG, "Click en Exportar a PDF")
            exportar(ExportarAsistenciaService.FORMATO_PDF)
        }
        
        // Botón Exportar a Excel
        btnExportarExcel.setOnClickListener {
            Log.d(TAG, "Click en Exportar a Excel")
            exportar(ExportarAsistenciaService.FORMATO_EXCEL)
        }
        
        // Botón Volver
        btnVolver.setOnClickListener {
            Log.d(TAG, "Click en Volver")
            finish()
        }
    }
    
    /**
     * Inicia el proceso de exportación en el formato especificado.
     * 
     * @param formato Formato de exportación (PDF o EXCEL)
     */
    private fun exportar(formato: String) {
        lifecycleScope.launch {
            controller.exportarAsistencia(listaId, formato)
        }
    }
    
    /**
     * Muestra un diálogo de progreso durante la exportación.
     * 
     * @param mensaje Mensaje a mostrar
     */
    fun mostrarCargando(mensaje: String) {
        progressDialog = ProgressDialog(this).apply {
            setMessage(mensaje)
            setCancelable(false)
            show()
        }
    }
    
    /**
     * Oculta el diálogo de progreso.
     */
    fun ocultarCargando() {
        progressDialog?.dismiss()
        progressDialog = null
    }
    
    /**
     * Muestra mensaje de éxito e inicia automáticamente la descarga/compartir del archivo.
     * 
     * @param mensaje Mensaje de éxito
     * @param rutaArchivo Ruta del archivo exportado
     */
    fun mostrarExito(mensaje: String, rutaArchivo: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        
        // Iniciar automáticamente el compartir (descarga) del archivo
        compartirArchivo(rutaArchivo)
    }
    
    /**
     * Muestra mensaje de error.
     * 
     * @param mensaje Mensaje de error
     */
    fun mostrarError(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(mensaje)
            .setPositiveButton("Aceptar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Comparte el archivo exportado usando un Intent de compartir.
     * Inicia automáticamente la descarga/compartir del archivo.
     * 
     * @param rutaArchivo Ruta del archivo a compartir
     */
    fun compartirArchivo(rutaArchivo: String) {
        try {
            val archivo = File(rutaArchivo)
            
            if (!archivo.exists()) {
                Log.e(TAG, "Archivo no encontrado en: $rutaArchivo")
                Toast.makeText(this, "Archivo no encontrado", Toast.LENGTH_SHORT).show()
                return
            }
            
            Log.d(TAG, "Compartiendo archivo: ${archivo.absolutePath}")
            Log.d(TAG, "Archivo existe: ${archivo.exists()}, tamaño: ${archivo.length()} bytes")
            
            // Usar FileProvider para compartir el archivo de manera segura
            // El nombre del provider debe coincidir con el definido en AndroidManifest.xml
            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                archivo
            )
            
            Log.d(TAG, "URI generada: $uri")
            
            // Determinar el tipo MIME según la extensión
            val mimeType = when {
                archivo.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                archivo.name.endsWith(".xlsx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                archivo.name.endsWith(".xls", ignoreCase = true) -> "application/vnd.ms-excel"
                else -> "application/octet-stream"
            }
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Reporte de Asistencia")
                putExtra(Intent.EXTRA_TEXT, "Reporte de asistencia exportado")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            // Iniciar el chooser para compartir/descargar
            startActivity(Intent.createChooser(shareIntent, "Compartir o guardar archivo"))
            
        } catch (e: IllegalArgumentException) {
            // Error específico de FileProvider
            Log.e(TAG, "Error de FileProvider: ${e.message}", e)
            Log.e(TAG, "Ruta del archivo: $rutaArchivo")
            Log.e(TAG, "Verificar que file_paths.xml tenga configurada la ruta 'exportaciones'")
            Toast.makeText(this, "Error: La ruta del archivo no está configurada en FileProvider. Verifica file_paths.xml", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e(TAG, "Error al compartir archivo: ${e.message}", e)
            Toast.makeText(this, "Error al compartir archivo: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        ocultarCargando()
    }
}

