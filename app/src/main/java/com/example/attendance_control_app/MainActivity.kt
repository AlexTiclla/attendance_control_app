package com.example.attendance_control_app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance_control_app.controller.AuthController
import com.example.attendance_control_app.view.auth.LoginActivity
import com.example.attendance_control_app.view.student.EstudianteMainActivity
import com.example.attendance_control_app.view.teacher.DocenteMainActivity

/**
 * Actividad principal que actúa como punto de entrada de la aplicación
 * Redirige al usuario según su estado de autenticación
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var authController: AuthController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Log.d("MainActivity", "Iniciando MainActivity")
        
        // Inicializar controlador de autenticación
        authController = AuthController(this)
        
        // Verificar el estado de la sesión y redirigir apropiadamente
        redirigirSegunEstadoSesion()
    }
    
    /**
     * Redirige al usuario según su estado de sesión actual
     */
    private fun redirigirSegunEstadoSesion() {
        try {
            if (authController.estaLogueado() && authController.validarSesionActual()) {
                // Usuario ya está logueado, redirigir según tipo
                val tipoUsuario = authController.obtenerTipoUsuarioActual()
                Log.d("MainActivity", "Usuario ya logueado como: $tipoUsuario")
                
                val intent = when (tipoUsuario) {
                    "ESTUDIANTE" -> Intent(this, EstudianteMainActivity::class.java)
                    "DOCENTE" -> Intent(this, DocenteMainActivity::class.java)
                    else -> {
                        Log.w("MainActivity", "Tipo de usuario no reconocido: $tipoUsuario")
                        // Si el tipo no es reconocido, cerrar sesión y ir al login
                        authController.cerrarSesion()
                        Intent(this, LoginActivity::class.java)
                    }
                }
                
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                
            } else {
                // No hay sesión válida, ir al login
                Log.d("MainActivity", "No hay sesión válida, redirigiendo al login")
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            
        } catch (e: Exception) {
            Log.e("MainActivity", "Error al verificar sesión: ${e.message}", e)
            // En caso de error, ir al login por seguridad
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        
        // Finalizar MainActivity ya que solo es un punto de entrada
        finish()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("MainActivity", "MainActivity destruida")
    }
}
