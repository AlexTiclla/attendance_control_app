package com.example.attendance_control_app.view.student

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.attendance_control_app.R
import com.example.attendance_control_app.util.SupabaseHelper
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.model.data.JustificacionDAO
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.services.JustificacionService
import com.example.attendance_control_app.controller.JustificacionController
import com.google.android.material.textfield.TextInputEditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.upload
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.io.FileInputStream
import kotlin.time.Duration.Companion.seconds

/** 
 * Vista para que el estudiante justifique su asistencia con foto y descripción del motivo.
 * 
 * Arquitectura MVC:
 * - Esta vista es controlada por JustificacionController
 * - El controlador tiene una referencia a esta vista (sin interfaz de por medio)
 * - La vista expone métodos públicos que el controlador puede llamar
 */
class JustificarAsistenciaView : AppCompatActivity() {

    // Componentes de UI
    private lateinit var imgPreview: ImageView
    private lateinit var lblClickFoto: TextView
    private lateinit var txtDescripcion: TextInputEditText
    private lateinit var btnEnviar: Button
    private lateinit var btnCancelar: Button
    private lateinit var btnTomarFoto: Button
    private lateinit var btnSeleccionarGaleria: Button
    private lateinit var spinnerListaAsistencia: Spinner

    // Estado de la foto
    private var fotoUri: Uri? = null
    private var fotoPath: String? = null
    
    // Controlador MVC
    private lateinit var controller: JustificacionController
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    
    // Progress dialog para mostrar carga
    private var progressDialog: android.app.ProgressDialog? = null

    // Launcher para tomar foto con cámara
    private val tomarFotoLauncher =
            registerForActivityResult(ActivityResultContracts.TakePicturePreview()) {
                    bitmap: Bitmap? ->
                if (bitmap != null) {
                    mostrarPreviewFoto(bitmap)
                }
            }

    // Launcher para seleccionar de galería
    private val seleccionarGaleriaLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
                if (uri != null) {
                    fotoUri = uri
                    imgPreview.setImageURI(uri)
                    lblClickFoto.visibility = TextView.GONE
                }
            }

    // Launcher para permisos de cámara
    private val permisosCamaraLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) {
                    abrirCamara()
                } else {
                    Toast.makeText(
                                    this,
                                    "Se necesita permiso de cámara para tomar la foto",
                                    Toast.LENGTH_LONG
                            )
                            .show()
                }
            }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_justificar_asistencia)

        // Configurar toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Justificar Asistencia"

        // Inicializar controlador (MVC)
        sharedPreferencesHelper = SharedPreferencesHelper(this)
        val justificacionDAO = JustificacionDAO()
        val asistenciaDAO = AsistenciaDAOFuncional()
        val justificacionService = JustificacionService(justificacionDAO, asistenciaDAO)
        controller = JustificacionController(justificacionService, asistenciaDAO, this)

        inicializarVistas()
        configurarBotones()
        
        // Cargar listas activas a través del controlador
        val estudianteId = obtenerEstudianteId().toLong()
        lifecycleScope.launch {
            controller.cargarListasActivas(estudianteId)
        }
    }

    private fun inicializarVistas() {
        imgPreview = findViewById(R.id.imgPreview)
        lblClickFoto = findViewById(R.id.lblClickFoto)
        txtDescripcion = findViewById(R.id.txtDescripcionJustificacion)
        btnEnviar = findViewById(R.id.btnEnviarJustificacion)
        btnCancelar = findViewById(R.id.btnCancelar)
        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnSeleccionarGaleria = findViewById(R.id.btnSeleccionarGaleria)
        spinnerListaAsistencia = findViewById(R.id.spinnerListaAsistencia)
    }

    private fun configurarBotones() {
        // Tomar foto
        btnTomarFoto.setOnClickListener { verificarPermisosYAbrirCamara() }

        // Seleccionar de galería
        btnSeleccionarGaleria.setOnClickListener { abrirGaleria() }

        // Enviar justificación - delegado al controlador
        btnEnviar.setOnClickListener { enviarJustificacion() }

        // Cancelar - delegado al controlador
        btnCancelar.setOnClickListener { confirmarCancelacion() }

        // Click en la imagen para cambiar foto
        imgPreview.setOnClickListener { mostrarOpcionesFoto() }
    }

    private fun verificarPermisosYAbrirCamara() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED -> {
                abrirCamara()
            }
            else -> {
                permisosCamaraLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun abrirCamara() {
        tomarFotoLauncher.launch(null)
    }

    private fun abrirGaleria() {
        seleccionarGaleriaLauncher.launch("image/*")
    }

    private fun mostrarOpcionesFoto() {
        val opciones = arrayOf("Tomar Foto", "Seleccionar de Galería")
        AlertDialog.Builder(this)
                .setTitle("Seleccionar foto")
                .setItems(opciones) { _, which ->
                    when (which) {
                        0 -> verificarPermisosYAbrirCamara()
                        1 -> abrirGaleria()
                    }
                }
                .show()
    }

    private fun mostrarPreviewFoto(bitmap: Bitmap) {
        // Guardar bitmap temporalmente y mostrar preview
        fotoPath = guardarBitmapTemporal(bitmap)
        imgPreview.setImageBitmap(bitmap)
        lblClickFoto.visibility = TextView.GONE
    }

    private fun guardarBitmapTemporal(bitmap: Bitmap): String? {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "JUSTIF_$timeStamp.jpg"
            val storageDir = getExternalFilesDir("justificaciones")

            if (storageDir != null && !storageDir.exists()) {
                storageDir.mkdirs()
            }

            val imageFile = File(storageDir, fileName)
            val fos = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.close()

            fotoUri = Uri.fromFile(imageFile)
            return imageFile.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    private fun enviarJustificacion() {
        val descripcion = txtDescripcion.text?.toString()?.trim() ?: ""
        val posicionSeleccionada = spinnerListaAsistencia.selectedItemPosition
        val tieneFoto = fotoUri != null || fotoPath != null
        
        // Validar entradas a través del controlador
        if (!controller.validarEntradas(posicionSeleccionada, tieneFoto, descripcion)) {
            return
        }

        // Mostrar diálogo de confirmación
        AlertDialog.Builder(this)
                .setTitle("Confirmar Justificación")
                .setMessage(
                        "¿Estás seguro de enviar esta justificación?\n\nNo podrás modificarla después."
                )
                .setPositiveButton("Enviar") { _, _ -> procesarEnvioJustificacion(descripcion, posicionSeleccionada) }
                .setNegativeButton("Cancelar", null)
                .show()
    }

    private fun procesarEnvioJustificacion(descripcion: String, posicionSeleccionada: Int) {
        // Validar que tenemos una foto
        val fotoFile =
                if (fotoPath != null) {
                    File(fotoPath)
                } else if (fotoUri != null) {
                    // Convertir URI a File (requiere manejo adicional)
                    getFileFromUri(fotoUri!!)
                } else {
                    null
                }

        if (fotoFile == null || !fotoFile.exists()) {
            mostrarError("No se pudo acceder a la foto")
            return
        }

        // Subir imagen y enviar justificación en background
        lifecycleScope.launch {
            try {
                // 1. Generar nombre único para el archivo
                val timeStamp =
                        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val estudianteId = obtenerEstudianteId()
                val listaAsistenciaId = controller.obtenerListaAsistenciaSeleccionada(posicionSeleccionada)
                        ?: return@launch
                
                val fileName = "justificacion_${estudianteId}_${listaAsistenciaId}_${timeStamp}.jpg"

                // 2. Subir imagen a Supabase Storage
                val supabase = SupabaseHelper.getClient()
                val fileBytes = FileInputStream(fotoFile).readBytes()

                supabase.storage
                        .from("images")
                        .upload(
                                path = "justificaciones/$fileName",
                                data = fileBytes,
                                upsert = false // No sobrescribir si existe
                        )

                // 3. Obtener URL pública de la imagen
                val publicUrl =
                        supabase.storage
                                .from("images")
                                .createSignedUrl(
                                        "justificaciones/$fileName",
                                        expiresIn = 3600.seconds
                                ) // URL válida por 1 hora

                // 4. Guardar justificación a través del controlador
                controller.enviarJustificacion(
                    estudianteId = estudianteId,
                    listaAsistenciaId = listaAsistenciaId,
                    fotoUri = publicUrl,
                    descripcion = descripcion
                )

            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    ocultarCargando()
                    mostrarError("Error al subir la foto: ${e.message}")
                }
            }
        }
    }
    // Función auxiliar para obtener File desde URI
    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "temp_justificacion_$timeStamp.jpg"
            val file = File(cacheDir, fileName)

            inputStream?.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Obtiene el ID del estudiante desde la sesión actual
     */
    private fun obtenerEstudianteId(): Int {
        val estudianteId = sharedPreferencesHelper.obtenerIdTipoUsuario()
        if (estudianteId == -1L) {
            mostrarError("No se pudo identificar al estudiante. Por favor, inicia sesión nuevamente.")
            finish()
        }
        return estudianteId.toInt()
    }
    
    // ===========================================
    // Métodos Públicos llamados por el Controlador
    // ===========================================
    
    fun mostrarCargando(mensaje: String = "Subiendo justificación...") {
        @Suppress("DEPRECATION")
        progressDialog = android.app.ProgressDialog(this).apply {
            setMessage(mensaje)
            setCancelable(false)
            show()
        }
    }
    
    fun ocultarCargando() {
        progressDialog?.dismiss()
        progressDialog = null
    }
    
    fun mostrarExito(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
    
    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
    
    fun mostrarDialogoExito(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("Justificado")
            .setMessage(mensaje)
            .setPositiveButton("Aceptar") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
    
    fun cerrarVista() {
        finish()
    }
    
    fun configurarSpinner(items: List<String>) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerListaAsistencia.adapter = adapter
    }
    
    fun habilitarControles(habilitado: Boolean) {
        btnEnviar.isEnabled = habilitado
        spinnerListaAsistencia.isEnabled = habilitado
        btnTomarFoto.isEnabled = habilitado
        btnSeleccionarGaleria.isEnabled = habilitado
    }
    
    fun mostrarErrorValidacion(campo: String, mensaje: String) {
        when (campo) {
            "foto" -> mostrarError(mensaje)
            "descripcion" -> {
                txtDescripcion.error = mensaje
                mostrarError(mensaje)
            }
            "lista" -> mostrarError(mensaje)
            else -> mostrarError(mensaje)
        }
    }

    private fun confirmarCancelacion() {
        AlertDialog.Builder(this)
                .setTitle("Cancelar Justificación")
                .setMessage("¿Estás seguro de cancelar? Se perderán los datos ingresados.")
                .setPositiveButton("Sí, cancelar") { _, _ -> controller.cancelarJustificacion() }
                .setNegativeButton("No", null)
                .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        confirmarCancelacion()
        return true
    }

    override fun onBackPressed() {
        confirmarCancelacion()
    }
}
