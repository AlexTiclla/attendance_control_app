package com.example.attendance_control_app.view.student

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.QRController
import com.example.attendance_control_app.controller.GeolocalizacionController
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.google.zxing.ResultPoint

/**
 * Actividad para escanear códigos QR de asistencia
 * Implementa el CU4: Escanear Código QR
 */
class ScanQRActivity : AppCompatActivity() {
    
    private lateinit var qrController: QRController
    private lateinit var geolocalizacionController: GeolocalizacionController
    
    // Vistas
    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var btnLinterna: Button
    private lateinit var btnCancelar: Button
    private lateinit var lblEstado: TextView
    private lateinit var progressBar: ProgressBar
    
    private var isProcessing = false
    private var isFlashOn = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_qr)
        
        // Inicializar controladores
        qrController = QRController(this)
        geolocalizacionController = GeolocalizacionController(this)
        
        // Inicializar vistas
        inicializarVistas()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Configurar escáner
        configurarEscanner()
        
        // Verificar permisos
        verificarPermisos()
    }
    
    /**
     * Inicializa las vistas
     */
    private fun inicializarVistas() {
        barcodeView = findViewById(R.id.zxing_barcode_scanner)
        btnLinterna = findViewById(R.id.btnLinterna)
        btnCancelar = findViewById(R.id.btnCancelar)
        lblEstado = findViewById(R.id.lblEstado)
        progressBar = findViewById(R.id.progressBar)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        btnLinterna.setOnClickListener {
            toggleFlash()
        }
        
        btnCancelar.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Configura el escáner de códigos de barras
     */
    private fun configurarEscanner() {
        barcodeView.decodeContinuous(barcodeCallback)
        barcodeView.setStatusText("Apunta hacia el código QR")
    }
    
    /**
     * Callback para procesar los códigos escaneados
     */
    private val barcodeCallback = object : BarcodeCallback {
        override fun barcodeResult(result: BarcodeResult?) {
            if (isProcessing || result == null) return
            
            procesarCodigoQR(result.text)
        }
        
        override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>?) {
            // No hacer nada con los puntos de resultado
        }
    }
    
    /**
     * Verifica los permisos necesarios
     */
    private fun verificarPermisos() {
        if (!geolocalizacionController.verificarPermisos()) {
            mostrarErrorPermisos()
        }
    }
    
    /**
     * Procesa un código QR escaneado
     */
    private fun procesarCodigoQR(codigoQR: String) {
        if (isProcessing) return
        
        isProcessing = true
        barcodeView.pause()
        
        // Mostrar progreso
        mostrarProgressBar(true)
        lblEstado.text = "Procesando código QR..."
        lblEstado.visibility = View.VISIBLE
        
        // Verificar ubicación antes de proceder
        val validacion = geolocalizacionController.validarUbicacionParaAsistencia()
        if (!validacion.valida) {
            mostrarErrorYReiniciar("${validacion.mensaje}\n\nNo se puede registrar asistencia.")
            return
        }
        
        // Procesar QR
        val datosQR = qrController.procesarQR(codigoQR)
        if (datosQR == null) {
            mostrarErrorYReiniciar("Código QR inválido o no reconocido")
            return
        }
        
        // Registrar asistencia
        qrController.registrarAsistenciaQR(datosQR) { resultado ->
            runOnUiThread {
                mostrarProgressBar(false)
                
                if (resultado.exitoso) {
                    mostrarExito(resultado.mensaje)
                } else {
                    mostrarErrorYReiniciar(resultado.mensaje)
                }
            }
        }
    }
    
    /**
     * Alterna el estado de la linterna
     */
    private fun toggleFlash() {
        if (isFlashOn) {
            barcodeView.setTorchOff()
            btnLinterna.text = "Linterna"
            isFlashOn = false
        } else {
            barcodeView.setTorchOn()
            btnLinterna.text = "Apagar"
            isFlashOn = true
        }
    }
    
    /**
     * Muestra u oculta la barra de progreso
     */
    private fun mostrarProgressBar(visible: Boolean) {
        progressBar.visibility = if (visible) View.VISIBLE else View.GONE
    }
    
    /**
     * Muestra un mensaje de error y reinicia el escaneo
     */
    private fun mostrarErrorYReiniciar(mensaje: String) {
        lblEstado.text = mensaje
        lblEstado.setTextColor(getColor(android.R.color.holo_red_dark))
        lblEstado.visibility = View.VISIBLE
        
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        
        // Reiniciar escaneo después de un breve delay
        lblEstado.postDelayed({
            reiniciarEscaneo()
        }, 2000)
    }
    
    /**
     * Muestra un mensaje de éxito
     */
    private fun mostrarExito(mensaje: String) {
        // Mostrar diálogo de confirmación
        AlertDialog.Builder(this)
            .setTitle("¡Asistencia Registrada!")
            .setMessage(mensaje)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
                finish() // Cerrar la actividad después del éxito
            }
            .setCancelable(false)
            .show()
    }
    
    /**
     * Muestra error de permisos
     */
    private fun mostrarErrorPermisos() {
        AlertDialog.Builder(this)
            .setTitle("Permisos Requeridos")
            .setMessage("Se necesitan permisos de ubicación para registrar asistencia mediante QR.")
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setCancelable(false)
            .show()
    }
    
    /**
     * Reinicia el proceso de escaneo
     */
    private fun reiniciarEscaneo() {
        isProcessing = false
        lblEstado.visibility = View.GONE
        barcodeView.resume()
    }
    
    override fun onResume() {
        super.onResume()
        barcodeView.resume()
    }
    
    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        barcodeView.pause()
        if (isFlashOn) {
            barcodeView.setTorchOff()
        }
    }
    
    override fun onBackPressed() {
        super.finish()
    }
}
