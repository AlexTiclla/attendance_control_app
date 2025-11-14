package com.example.attendance_control_app.view.student

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.GeolocalizacionController
import com.example.attendance_control_app.util.PermisosHelper

/**
 * Actividad para seleccionar el tipo de registro de asistencia
 * Permite al estudiante elegir entre escanear QR o ingresar código manual
 */
class SeleccionarTipoRegistroView : AppCompatActivity() {
    
    private lateinit var geolocalizacionController: GeolocalizacionController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seleccionar_tipo_registro)
        
        // Inicializar controlador
        geolocalizacionController = GeolocalizacionController(this)
        
        // Configurar toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Registrar Asistencia"
        
        configurarBotones()
    }
    
    /**
     * Configura los botones de la interfaz
     */
    private fun configurarBotones() {
        // Botón para escanear QR
        findViewById<Button>(R.id.button3).setOnClickListener {
            abrirEscaneoQR()
        }
        
        // Botón para ingresar código manual
        findViewById<Button>(R.id.button4).setOnClickListener {
            abrirRegistroManual()
        }
        
        // Botón para justificar asistencia
        findViewById<Button>(R.id.btnJustificarAsistencia).setOnClickListener {
            abrirJustificarAsistencia()
        }
    }
    
    /**
     * Abre la actividad para justificar asistencia
     */
    private fun abrirJustificarAsistencia() {
        val intent = Intent(this, JustificarAsistenciaView::class.java)
        startActivity(intent)
    }
    
    /**
     * Abre la actividad de escaneo de QR
     */
    private fun abrirEscaneoQR() {
        // Verificar permisos de cámara y ubicación
        if (!verificarPermisosNecesarios()) {
            return
        }
        
        // Verificar ubicación antes de permitir escaneo
        validarUbicacionYProceder { 
            val intent = Intent(this, ScanQRView::class.java)
            startActivity(intent)
        }
    }
    
    /**
     * Abre la actividad de registro manual
     */
    private fun abrirRegistroManual() {
        // Verificar permisos de ubicación
        if (!geolocalizacionController.verificarPermisos()) {
            mostrarDialogoPermisosUbicacion()
            return
        }
        
        // Verificar ubicación antes de permitir registro
        validarUbicacionYProceder {
            val intent = Intent(this, RegistroManualView::class.java)
            startActivity(intent)
        }
    }
    
    /**
     * Verifica que se tengan todos los permisos necesarios para escanear QR
     */
    private fun verificarPermisosNecesarios(): Boolean {
        val tienePermisosUbicacion = geolocalizacionController.verificarPermisos()
        val tienePermisosCamara = PermisosHelper.verificarPermisosCamara(this)
        
        when {
            !tienePermisosUbicacion && !tienePermisosCamara -> {
                mostrarDialogoTodosLosPermisos()
                return false
            }
            !tienePermisosUbicacion -> {
                mostrarDialogoPermisosUbicacion()
                return false
            }
            !tienePermisosCamara -> {
                mostrarDialogoPermisosCamara()
                return false
            }
            else -> return true
        }
    }
    
    /**
     * Valida la ubicación del usuario y ejecuta una acción si es válida
     */
    private fun validarUbicacionYProceder(accion: () -> Unit) {
        val resultado = geolocalizacionController.validarUbicacionParaAsistencia()
        
        if (resultado.valida) {
            accion()
        } else {
            mostrarErrorUbicacion(resultado.mensaje)
        }
    }
    
    /**
     * Muestra diálogo para todos los permisos
     */
    private fun mostrarDialogoTodosLosPermisos() {
        AlertDialog.Builder(this)
            .setTitle("Permisos Requeridos")
            .setMessage("Para escanear códigos QR necesitas conceder permisos de cámara y ubicación.")
            .setPositiveButton("Conceder Permisos") { _, _ ->
                PermisosHelper.solicitarTodosLosPermisos(this)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Muestra diálogo para permisos de ubicación
     */
    private fun mostrarDialogoPermisosUbicacion() {
        AlertDialog.Builder(this)
            .setTitle("Permisos de Ubicación Requeridos")
            .setMessage("Necesitas conceder permisos de ubicación para verificar que estés en el aula.")
            .setPositiveButton("Conceder Permisos") { _, _ ->
                geolocalizacionController.solicitarPermisos()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Muestra diálogo para permisos de cámara
     */
    private fun mostrarDialogoPermisosCamara() {
        AlertDialog.Builder(this)
            .setTitle("Permisos de Cámara Requeridos")
            .setMessage("Necesitas conceder permisos de cámara para escanear códigos QR.")
            .setPositiveButton("Conceder Permisos") { _, _ ->
                PermisosHelper.solicitarPermisosCamara(this)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Muestra error de ubicación
     */
    private fun mostrarErrorUbicacion(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("Ubicación No Válida")
            .setMessage(mensaje)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Maneja el resultado de solicitudes de permisos
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            PermisosHelper.REQUEST_CODE_LOCATION -> {
                if (geolocalizacionController.manejarResultadoPermisos(grantResults)) {
                    Toast.makeText(this, "Permisos de ubicación concedidos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Los permisos de ubicación son obligatorios", Toast.LENGTH_LONG).show()
                }
            }
            PermisosHelper.REQUEST_CODE_CAMERA -> {
                val resultado = PermisosHelper.manejarResultadoPermisos(requestCode, permissions, grantResults)
                if (resultado.todosOtorgados) {
                    Toast.makeText(this, "Permisos de cámara concedidos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Los permisos de cámara son necesarios para escanear QR", Toast.LENGTH_LONG).show()
                }
            }
            PermisosHelper.REQUEST_CODE_ALL_PERMISSIONS -> {
                val resultado = PermisosHelper.manejarResultadoPermisos(requestCode, permissions, grantResults)
                if (resultado.todosOtorgados) {
                    Toast.makeText(this, "Todos los permisos concedidos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Algunos permisos fueron denegados", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
