package com.example.attendance_control_app.view.student

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.AuthController
import com.example.attendance_control_app.view.auth.LoginActivity

/**
 * Actividad principal para estudiantes
 * Implementa la interfaz de usuario para estudiantes siguiendo el patrón MVC
 */
class EstudianteMainActivity : AppCompatActivity() {
    
    private lateinit var authController: AuthController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estudiante_main)
        
        // Inicializar controlador
        authController = AuthController(this)
        
        // Verificar sesión
        if (!authController.estaLogueado() || !authController.validarSesionActual()) {
            redirigirAlLogin()
            return
        }
        
        // Verificar que sea estudiante
        if (authController.obtenerTipoUsuarioActual() != "ESTUDIANTE") {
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
        
        val nombreUsuario = authController.obtenerNombreUsuarioActual()
        Toast.makeText(this, "¡Bienvenido $nombreUsuario!", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Verifica los permisos de geolocalización requeridos
     */
    private fun verificarPermisos() {
        // TODO: Implementar verificación de permisos de geolocalización (CU1)
        Log.d("EstudianteMainActivity", "Verificando permisos de geolocalización")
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
        authController.cerrarSesion()
        redirigirAlLogin()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("EstudianteMainActivity", "EstudianteMainActivity destruida")
    }
}
