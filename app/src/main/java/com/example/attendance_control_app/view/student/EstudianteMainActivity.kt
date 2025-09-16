package com.example.attendance_control_app.view.student

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.EstudianteController
import com.example.attendance_control_app.controller.GeolocalizacionController
import com.example.attendance_control_app.view.auth.LoginActivity
import android.widget.Button
import com.example.attendance_control_app.view.common.PerfilActivity
import com.example.attendance_control_app.util.PermisosHelper

/**
 * Actividad principal para estudiantes
 * Implementa la interfaz de usuario para estudiantes siguiendo el patrón MVC
 */
class EstudianteMainActivity : AppCompatActivity() {
    
    private lateinit var estudianteController: EstudianteController
    private lateinit var geolocalizacionController: GeolocalizacionController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estudiante_main)
        
        // Inicializar controladores
        estudianteController = EstudianteController(this)
        geolocalizacionController = GeolocalizacionController(this)
        
        // Verificar sesión
        if (!estudianteController.estaLogueado() || !estudianteController.validarSesionActual()) {
            redirigirAlLogin()
            return
        }
        
        // Verificar que sea estudiante
        if (estudianteController.obtenerTipoUsuarioActual() != "ESTUDIANTE") {
            Log.e("EstudianteMainActivity", "Usuario no es estudiante")
            Toast.makeText(this, "Acceso no autorizado", Toast.LENGTH_SHORT).show()
            cerrarSesionYRedirigir()
            return
        }
        
        Log.d("EstudianteMainActivity", "EstudianteMainActivity iniciada correctamente")
        
        // Configurar interfaz
        configurarInterfaz()
    }
    
    override fun onStart() {
        super.onStart()
        
        // Verificar permisos de geolocalización al iniciar
        verificarPermisos()
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // TODO: Implementar configuración de la interfaz
        Log.d("EstudianteMainActivity", "Configurando interfaz para estudiante")
        
        val nombreUsuario = estudianteController.obtenerNombreUsuarioActual()
        Toast.makeText(this, "¡Bienvenido $nombreUsuario!", Toast.LENGTH_SHORT).show()

        findViewById<Button>(R.id.btnPerfil).setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }
        
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            cerrarSesionYRedirigir()
        }
        
        // Botón para registrar asistencia
        findViewById<Button>(R.id.button2).setOnClickListener {
            if (geolocalizacionController.verificarPermisos()) {
                abrirPantallaRegistroAsistencia()
            } else {
                mostrarDialogoPermisos()
            }
        }
        
        // Botón para historial de asistencias
        findViewById<Button>(R.id.button).setOnClickListener {
            abrirHistorialAsistencias()
        }
    }
    
    /**
     * Verifica los permisos de geolocalización requeridos
     */
    private fun verificarPermisos() {
        Log.d("EstudianteMainActivity", "Verificando permisos de geolocalización")
        
        if (!geolocalizacionController.verificarPermisos()) {
            mostrarDialogoPermisos()
        }
    }
    
    /**
     * Muestra diálogo explicando la necesidad de permisos de ubicación
     */
    private fun mostrarDialogoPermisos() {
        AlertDialog.Builder(this)
            .setTitle("Permisos Requeridos")
            .setMessage("Esta aplicación necesita acceso a tu ubicación para verificar que estés en el aula al registrar asistencia.")
            .setPositiveButton("Conceder Permisos") { _, _ ->
                geolocalizacionController.solicitarPermisos()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "Los permisos de ubicación son obligatorios para registrar asistencia", Toast.LENGTH_LONG).show()
            }
            .setCancelable(false)
            .show()
    }
    
    /**
     * Abre la pantalla de registro de asistencia
     */
    private fun abrirPantallaRegistroAsistencia() {
        // Usar el layout existente que tiene los botones QR y Código
        val intent = Intent(this, SeleccionarTipoRegistroActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * Abre la pantalla de historial de asistencias
     */
    private fun abrirHistorialAsistencias() {
        val intent = Intent(this, HistorialEstudianteActivity::class.java)
        startActivity(intent)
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
                    Toast.makeText(this, "Los permisos de ubicación son obligatorios para registrar asistencia", Toast.LENGTH_LONG).show()
                }
            }
            PermisosHelper.REQUEST_CODE_CAMERA -> {
                val resultado = PermisosHelper.manejarResultadoPermisos(requestCode, permissions, grantResults)
                if (resultado.todosOtorgados) {
                    Toast.makeText(this, "Permisos de cámara concedidos", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Los permisos de cámara son necesarios para escanear códigos QR", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    /**
     * Redirige al login si la sesión no es válida
     */
    private fun redirigirAlLogin() {
        Log.d("EstudianteMainActivity", "Redirigiendo al login")
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    /**
     * Cierra sesión y redirige al login
     */
    private fun cerrarSesionYRedirigir() {
        estudianteController.cerrarSesion()
        redirigirAlLogin()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("EstudianteMainActivity", "EstudianteMainActivity destruida")
    }
}
