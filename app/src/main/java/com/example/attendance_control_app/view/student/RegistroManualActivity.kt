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
import com.example.attendance_control_app.controller.AsistenciaController
import com.example.attendance_control_app.controller.GeolocalizacionController
import com.google.android.material.textfield.TextInputEditText

/**
 * Actividad para registro manual de asistencia mediante código
 * Implementa el CU2: Registrar Asistencia con Código
 */
class RegistroManualActivity : AppCompatActivity() {
    
    private lateinit var asistenciaController: AsistenciaController
    private lateinit var geolocalizacionController: GeolocalizacionController
    
    // Vistas
    private lateinit var txtCodigo: TextInputEditText
    private lateinit var btnRegistrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var lblEstado: TextView
    private lateinit var lblUbicacion: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_manual)
        
        // Configurar toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Registro Manual"
        
        // Inicializar controladores
        asistenciaController = AsistenciaController(this)
        geolocalizacionController = GeolocalizacionController(this)
        
        // Inicializar vistas
        inicializarVistas()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Verificar ubicación inicial
        verificarUbicacion()
    }
    
    /**
     * Inicializa las vistas
     */
    private fun inicializarVistas() {
        txtCodigo = findViewById(R.id.txtCodigo)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        progressBar = findViewById(R.id.progressBar)
        lblEstado = findViewById(R.id.lblEstado)
        lblUbicacion = findViewById(R.id.lblUbicacion)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        btnRegistrar.setOnClickListener {
            registrarAsistencia()
        }
        
        // Permitir registro con Enter
        txtCodigo.setOnEditorActionListener { _, _, _ ->
            registrarAsistencia()
            true
        }
    }
    
    /**
     * Verifica la ubicación actual del usuario
     */
    private fun verificarUbicacion() {
        if (!geolocalizacionController.verificarPermisos()) {
            lblUbicacion.text = "Permisos de ubicación requeridos"
            lblUbicacion.setTextColor(getColor(android.R.color.holo_red_dark))
            return
        }
        
        val validacion = geolocalizacionController.validarUbicacionParaAsistencia()
        if (validacion.valida) {
            lblUbicacion.text = "Ubicación válida para registro"
            lblUbicacion.setTextColor(getColor(android.R.color.holo_green_dark))
        } else {
            lblUbicacion.text = "Fuera del rango del aula (${validacion.distanciaAlAula?.let { String.format("%.1f", it) }}m)"
            lblUbicacion.setTextColor(getColor(android.R.color.holo_red_dark))
        }
    }
    
    /**
     * Procesa el registro de asistencia
     */
    private fun registrarAsistencia() {
        val codigo = txtCodigo.text.toString().trim()
        
        if (!validarCampos(codigo)) {
            return
        }
        
        // Verificar ubicación antes de proceder
        if (!geolocalizacionController.verificarPermisos()) {
            mostrarError("Se requieren permisos de ubicación para registrar asistencia")
            return
        }
        
        val validacion = geolocalizacionController.validarUbicacionParaAsistencia()
        if (!validacion.valida) {
            mostrarError(validacion.mensaje)
            return
        }
        
        // Mostrar progreso
        mostrarProgressBar(true)
        btnRegistrar.isEnabled = false
        
        // Procesar registro
        asistenciaController.registrarAsistenciaManual(codigo) { resultado ->
            runOnUiThread {
                mostrarProgressBar(false)
                btnRegistrar.isEnabled = true
                
                if (resultado.exitoso) {
                    mostrarExito(resultado.mensaje)
                    // Limpiar formulario
                    txtCodigo.setText("")
                    // Opcional: cerrar actividad después de éxito
                    finish()
                } else {
                    mostrarError(resultado.mensaje)
                }
            }
        }
    }
    
    /**
     * Valida los campos del formulario
     */
    private fun validarCampos(codigo: String): Boolean {
        if (codigo.isEmpty()) {
            txtCodigo.error = "El código es requerido"
            txtCodigo.requestFocus()
            return false
        }
        
        if (codigo.length < 6) {
            txtCodigo.error = "El código debe tener al menos 6 caracteres"
            txtCodigo.requestFocus()
            return false
        }
        
        return true
    }
    
    /**
     * Muestra u oculta la barra de progreso
     */
    private fun mostrarProgressBar(visible: Boolean) {
        progressBar.visibility = if (visible) View.VISIBLE else View.GONE
        btnRegistrar.visibility = if (visible) View.INVISIBLE else View.VISIBLE
    }
    
    /**
     * Muestra un mensaje de error
     */
    private fun mostrarError(mensaje: String) {
        lblEstado.text = mensaje
        lblEstado.setTextColor(getColor(android.R.color.holo_red_dark))
        lblEstado.visibility = View.VISIBLE
        
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
    
    /**
     * Muestra un mensaje de éxito
     */
    private fun mostrarExito(mensaje: String) {
        lblEstado.text = mensaje
        lblEstado.setTextColor(getColor(android.R.color.holo_green_dark))
        lblEstado.visibility = View.VISIBLE
        
        // Mostrar diálogo de confirmación
        AlertDialog.Builder(this)
            .setTitle("¡Asistencia Registrada!")
            .setMessage(mensaje)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
        
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
    
    override fun onResume() {
        super.onResume()
        // Verificar ubicación cuando regresa a la actividad
        verificarUbicacion()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
