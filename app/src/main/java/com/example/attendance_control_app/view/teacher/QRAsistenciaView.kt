package com.example.attendance_control_app.view.teacher

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.QRController
import com.example.attendance_control_app.controller.ListaAsistenciaController
import com.example.attendance_control_app.model.entities.EstadoLista

/**
 * Actividad para mostrar el QR y código de asistencia
 * Implementa la interfaz de usuario siguiendo el patrón MVC
 */
class QRAsistenciaView : AppCompatActivity() {
    
    private lateinit var qrController: QRController
    private lateinit var listaAsistenciaController: ListaAsistenciaController
    
    // Componentes de la interfaz
    private lateinit var lblEstado: TextView
    private lateinit var lblInfoGrupo: TextView
    private lateinit var lblInfoMateria: TextView
    private lateinit var lblInfoFecha: TextView
    private lateinit var lblInfoHorario: TextView
    private lateinit var lblCodigo: TextView
    private lateinit var imgQR: ImageView
    private lateinit var lblContadorAsistencias: TextView
    private lateinit var btnVerAsistencia: Button
    private lateinit var btnDescargarQR: Button
    private lateinit var btnFinalizarLista: Button
    private lateinit var btnVolver: Button
    
    // Datos de la lista
    private var listaId: Long = -1
    private var codigoAsistencia: String = ""
    private var urlQr: String = ""
    private var estadoActual = EstadoLista.PROGRESO
    
    // Handler para actualización automática
    private val handler = Handler(Looper.getMainLooper())
    private var actualizacionRunnable: Runnable? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vista_qr_asistencia)
        
        // Inicializar controladores
        qrController = QRController(this)
        listaAsistenciaController = ListaAsistenciaController(this)
        
        // Verificar autorización
        if (!listaAsistenciaController.validarSesionDocente()) {
            finish()
            return
        }
        
        // Obtener datos del intent
        obtenerDatosIntent()
        
        if (listaId == -1L) {
            Log.e("VistaQRAsistenciaActivity", "ID de lista no válido")
            finish()
            return
        }
        
        Log.d("VistaQRAsistenciaActivity", "Actividad iniciada con lista ID: $listaId")
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Cargar datos de la lista
        cargarDatosLista()
        
        // Iniciar actualización automática
        iniciarActualizacionAutomatica()
    }
    
    /**
     * Obtiene los datos pasados por el intent
     */
    private fun obtenerDatosIntent() {
        listaId = intent.getLongExtra("lista_id", -1)
        codigoAsistencia = intent.getStringExtra("codigo_asistencia") ?: ""
        urlQr = intent.getStringExtra("url_qr") ?: ""
    }
    
    /**
     * Inicializa los componentes de la interfaz
     */
    private fun inicializarComponentes() {
        lblEstado = findViewById(R.id.lblEstado)
        lblInfoGrupo = findViewById(R.id.lblInfoGrupo)
        lblInfoMateria = findViewById(R.id.lblInfoMateria)
        lblInfoFecha = findViewById(R.id.lblInfoFecha)
        lblInfoHorario = findViewById(R.id.lblInfoHorario)
        lblCodigo = findViewById(R.id.lblCodigo)
        imgQR = findViewById(R.id.imgQR)
        lblContadorAsistencias = findViewById(R.id.lblContadorAsistencias)
        btnVerAsistencia = findViewById(R.id.btnVerAsistencia)
        btnDescargarQR = findViewById(R.id.btnDescargarQR)
        btnFinalizarLista = findViewById(R.id.btnFinalizarLista)
        btnVolver = findViewById(R.id.btnVolver)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // Mostrar código de asistencia
        lblCodigo.text = codigoAsistencia
        
        // Generar y mostrar QR
        generarQR()
        
        // Configurar listeners
        configurarListeners()
    }
    
    /**
     * Genera y muestra el código QR
     */
    private fun generarQR() {
        qrController.generarQR(urlQr) { bitmap ->
            runOnUiThread {
                if (bitmap != null) {
                    imgQR.setImageBitmap(bitmap)
                    Log.d("VistaQRAsistenciaActivity", "QR generado exitosamente")
                } else {
                    Log.e("VistaQRAsistenciaActivity", "Error al generar QR")
                    Toast.makeText(this, "Error al generar el código QR", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * Configura los listeners de los componentes
     */
    private fun configurarListeners() {
        btnVerAsistencia.setOnClickListener {
            verAsistenciaEnTiempoReal()
        }
        
        btnDescargarQR.setOnClickListener {
            descargarQR()
        }
        
        btnFinalizarLista.setOnClickListener {
            mostrarConfirmacionFinalizar()
        }
        
        btnVolver.setOnClickListener {
            bloquearNavigacion()
        }
    }
    
    /**
     * Bloquea la navegación hasta que se finalice la lista
     */
    private fun bloquearNavigacion() {
        if (estadoActual == EstadoLista.PROGRESO) {
            AlertDialog.Builder(this)
                .setTitle("Lista en Progreso")
                .setMessage("Debe finalizar la lista de asistencia antes de salir. ¿Desea finalizarla ahora?")
                .setPositiveButton("Finalizar Lista") { _, _ ->
                    finalizarLista()
                }
                .setNegativeButton("Continuar con Lista", null)
                .setCancelable(false)
                .show()
        } else {
            // La lista ya está finalizada, permitir salir
            finish()
        }
    }
    
    /**
     * Carga los datos completos de la lista
     */
    private fun cargarDatosLista() {
        listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
            runOnUiThread {
                if (lista != null) {
                    actualizarInformacionLista(lista)
                } else {
                    Log.e("VistaQRAsistenciaActivity", "Error al cargar datos de la lista")
                    Toast.makeText(this, "Error al cargar los datos de la lista", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * Actualiza la información mostrada de la lista
     */
    private fun actualizarInformacionLista(lista: com.example.attendance_control_app.model.entities.ListaAsistencia) {
        // Actualizar estado
        estadoActual = lista.estado
        lblEstado.text = when (lista.estado) {
            EstadoLista.PROGRESO -> "EN PROGRESO"
            EstadoLista.FINALIZADO -> "FINALIZADA"
        }
        
        // Actualizar información básica
        lblInfoFecha.text = "Fecha: ${lista.fecha}"
        lblInfoHorario.text = "Horario: ${lista.horaInicio} - ${lista.horaFin}"
        
        // Actualizar contador
        lblContadorAsistencias.text = lista.cantidadAsistencia.toString()
        
        // Cargar información del grupo
        listaAsistenciaController.obtenerGrupoPorId(lista.grupoId) { grupo ->
            runOnUiThread {
                if (grupo != null) {
                    lblInfoGrupo.text = "Grupo: ${grupo.nombre}"
                    
                    // Cargar información de la materia
                    listaAsistenciaController.obtenerMateriaPorId(grupo.materiaId) { materia ->
                        runOnUiThread {
                            if (materia != null) {
                                lblInfoMateria.text = "Materia: ${materia.sigla} - ${materia.nombre}"
                            }
                        }
                    }
                }
            }
        }
        
        // Deshabilitar funciones si la lista está finalizada
        if (lista.estado == EstadoLista.FINALIZADO) {
            btnFinalizarLista.isEnabled = false
            btnFinalizarLista.text = "Lista Finalizada"
            lblEstado.setTextColor(getColor(android.R.color.holo_red_dark))
        }
    }
    
    /**
     * Navega a la vista de asistencia en tiempo real
     */
    private fun verAsistenciaEnTiempoReal() {
        val intent = Intent(this, DetalleListaView::class.java)
        intent.putExtra("lista_id", listaId)
        intent.putExtra("modo_tiempo_real", true)
        startActivity(intent)
    }
    
    /**
     * Descarga y comparte el código QR
     */
    private fun descargarQR() {
        qrController.descargarYCompartirQR(urlQr, codigoAsistencia) { exito ->
            runOnUiThread {
                if (exito) {
                    Toast.makeText(this, "QR procesado exitosamente", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error al procesar el QR", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * Muestra confirmación para finalizar la lista
     */
    private fun mostrarConfirmacionFinalizar() {
        AlertDialog.Builder(this)
            .setTitle("Finalizar Lista de Asistencia")
            .setMessage("¿Está seguro de finalizar la lista de asistencia? Esta acción no se puede deshacer.")
            .setPositiveButton("Finalizar") { _, _ ->
                finalizarLista()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    /**
     * Finaliza la lista de asistencia
     */
    private fun finalizarLista() {
        btnFinalizarLista.isEnabled = false
        btnFinalizarLista.text = "Finalizando..."
        
        listaAsistenciaController.finalizarLista(listaId) { exito ->
            runOnUiThread {
                if (exito) {
                    Log.d("VistaQRAsistenciaActivity", "Lista finalizada exitosamente")
                    Toast.makeText(this, "Lista finalizada exitosamente", Toast.LENGTH_SHORT).show()
                    
                    // Actualizar estado en la interfaz
                    estadoActual = EstadoLista.FINALIZADO
                    lblEstado.text = "FINALIZADA"
                    lblEstado.setTextColor(getColor(android.R.color.holo_red_dark))
                    btnFinalizarLista.text = "Lista Finalizada"
                    
                    // Detener actualización automática
                    detenerActualizacionAutomatica()
                } else {
                    Log.e("VistaQRAsistenciaActivity", "Error al finalizar la lista")
                    Toast.makeText(this, "Error al finalizar la lista", Toast.LENGTH_SHORT).show()
                    btnFinalizarLista.isEnabled = true
                    btnFinalizarLista.text = "Finalizar Lista de Asistencia"
                }
            }
        }
    }
    
    /**
     * Inicia la actualización automática del contador
     */
    private fun iniciarActualizacionAutomatica() {
        actualizacionRunnable = object : Runnable {
            override fun run() {
                if (estadoActual == EstadoLista.PROGRESO) {
                    actualizarContadorAsistencias()
                    handler.postDelayed(this, 5000) // Actualizar cada 5 segundos
                }
            }
        }
        handler.post(actualizacionRunnable!!)
    }
    
    /**
     * Actualiza el contador de asistencias
     */
    private fun actualizarContadorAsistencias() {
        listaAsistenciaController.obtenerContadorAsistencias(listaId) { cantidad ->
            runOnUiThread {
                lblContadorAsistencias.text = cantidad.toString()
            }
        }
    }
    
    /**
     * Detiene la actualización automática
     */
    private fun detenerActualizacionAutomatica() {
        actualizacionRunnable?.let { runnable ->
            handler.removeCallbacks(runnable)
        }
    }
    
    override fun onBackPressed() {
        bloquearNavigacion()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        detenerActualizacionAutomatica()
        Log.d("VistaQRAsistenciaActivity", "Actividad destruida")
    }
}
