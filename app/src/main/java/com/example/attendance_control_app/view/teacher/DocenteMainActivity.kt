package com.example.attendance_control_app.view.teacher

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.AuthController
import com.example.attendance_control_app.view.auth.LoginActivity

/**
 * Actividad principal para docentes
 * Implementa la interfaz de usuario para docentes siguiendo el patrón MVC
 */
class DocenteMainActivity : AppCompatActivity() {
    
    private lateinit var authController: AuthController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_docente_main)
        
        // Inicializar controlador
        authController = AuthController(this)
        
        // Verificar sesión
        if (!authController.estaLogueado() || !authController.validarSesionActual()) {
            redirigirAlLogin()
            return
        }
        
        // Verificar que sea docente
        if (authController.obtenerTipoUsuarioActual() != "DOCENTE") {
            Log.e("DocenteMainActivity", "Usuario no es docente")
            Toast.makeText(this, "Acceso no autorizado", Toast.LENGTH_SHORT).show()
            cerrarSesionYRedirigir()
            return
        }
        
        Log.d("DocenteMainActivity", "DocenteMainActivity iniciada correctamente")
        
        // Configurar interfaz
        configurarInterfaz()
    }
    
    override fun onStart() {
        super.onStart()
        Log.d("DocenteMainActivity", "DocenteMainActivity en onStart")
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // TODO: Implementar configuración de la interfaz
        Log.d("DocenteMainActivity", "Configurando interfaz para docente")
        
        val nombreUsuario = authController.obtenerNombreUsuarioActual()
        Toast.makeText(this, "¡Bienvenido $nombreUsuario!", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Redirige al login si la sesión no es válida
     */
    private fun redirigirAlLogin() {
        Log.d("DocenteMainActivity", "Redirigiendo al login")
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
        Log.d("DocenteMainActivity", "DocenteMainActivity destruida")
    }
}
