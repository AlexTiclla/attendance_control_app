package com.example.attendance_control_app.view.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.AuthController
import com.example.attendance_control_app.view.student.EstudianteMainActivity
import com.example.attendance_control_app.view.teacher.DocenteMainActivity
import kotlinx.coroutines.launch

/**
 * Actividad de inicio de sesión que maneja la autenticación de usuarios
 * Implementa la vista del patrón MVC para el login
 */
class LoginActivity : AppCompatActivity() {
    
    // Componentes de la interfaz
    private lateinit var txtUsuario: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var chkRecordarUsuario: CheckBox
    private lateinit var lblTipoUsuario: TextView
    
    // Controlador
    private lateinit var authController: AuthController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        
        // Inicializar controlador
        authController = AuthController(this)
        
        // Verificar si ya hay una sesión activa
        if (authController.estaLogueado() && authController.validarSesionActual()) {
            redirigirSegunTipoUsuario(authController.obtenerTipoUsuarioActual())
            return
        }
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar eventos
        configurarEventos()
        
        // Cargar último usuario si está configurado para recordar
        cargarUltimoUsuario()
    }
    
    override fun onStart() {
        super.onStart()
        Log.d("LoginActivity", "LoginActivity iniciada")
    }
    
    /**
     * Inicializa los componentes de la interfaz de usuario
     */
    private fun inicializarComponentes() {
        try {
            txtUsuario = findViewById(R.id.txtUsuario)
            txtPassword = findViewById(R.id.txtPassword)
            btnLogin = findViewById(R.id.btnLogin)
            progressBar = findViewById(R.id.progressBar)
            chkRecordarUsuario = findViewById(R.id.chkRecordarUsuario)
            lblTipoUsuario = findViewById(R.id.lblTipoUsuario)
            
            // Ocultar progress bar inicialmente
            progressBar.visibility = View.GONE
            
            Log.d("LoginActivity", "Componentes inicializados correctamente")
        } catch (e: Exception) {
            Log.e("LoginActivity", "Error al inicializar componentes: ${e.message}")
            mostrarError("Error al inicializar la interfaz")
        }
    }
    
    /**
     * Configura los eventos de la interfaz de usuario
     */
    private fun configurarEventos() {
        // Evento del botón de login
        btnLogin.setOnClickListener {
            val usuario = txtUsuario.text.toString().trim()
            val password = txtPassword.text.toString().trim()
            val recordar = chkRecordarUsuario.isChecked
            
            introducirCredenciales(usuario, password, recordar)
        }
        
        // Evento para mostrar sugerencia de tipo de usuario
        txtUsuario.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                mostrarSugerenciaTipoUsuario()
            }
        }
        
        // Validación en tiempo real del formato de usuario
        txtUsuario.setOnTextChangedListener { text, _, _, _ ->
            actualizarSugerenciaTipoUsuario(text.toString())
        }
    }
    
    /**
     * Introduce las credenciales y realiza el proceso de autenticación
     * @param usuario El nombre de usuario
     * @param password La contraseña
     * @param recordarUsuario Si debe recordar al usuario
     */
    private fun introducirCredenciales(usuario: String, password: String, recordarUsuario: Boolean) {
        Log.d("LoginActivity", "Iniciando proceso de login para: $usuario")
        
        // Validar campos
        if (!validarCampos()) {
            return
        }
        
        // Mostrar loading
        mostrarProgressBar(true)
        
        // Realizar autenticación de forma asíncrona
        lifecycleScope.launch {
            try {
                val resultado = authController.validarLogin(usuario, password, recordarUsuario)
                
                // Ocultar loading
                mostrarProgressBar(false)
                
                if (resultado.exitoso) {
                    Log.i("LoginActivity", "Login exitoso para ${resultado.tipoUsuario}: $usuario")
                    Toast.makeText(this@LoginActivity, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                    redirigirSegunTipoUsuario(resultado.tipoUsuario)
                } else {
                    Log.w("LoginActivity", "Login fallido: ${resultado.mensaje}")
                    mostrarError(resultado.mensaje ?: "Error en la autenticación")
                }
                
            } catch (e: Exception) {
                Log.e("LoginActivity", "Error durante el login: ${e.message}", e)
                mostrarProgressBar(false)
                mostrarError("Error de conexión. Verifique su internet.")
            }
        }
    }
    
    /**
     * Valida que los campos requeridos no estén vacíos
     * @return true si los campos son válidos
     */
    private fun validarCampos(): Boolean {
        val usuario = txtUsuario.text.toString().trim()
        val password = txtPassword.text.toString().trim()
        
        return when {
            usuario.isEmpty() -> {
                txtUsuario.error = "El usuario es requerido"
                txtUsuario.requestFocus()
                false
            }
            password.isEmpty() -> {
                txtPassword.error = "La contraseña es requerida"
                txtPassword.requestFocus()
                false
            }
            usuario.length < 3 -> {
                txtUsuario.error = "El usuario debe tener al menos 3 caracteres"
                txtUsuario.requestFocus()
                false
            }
            password.length < 4 -> {
                txtPassword.error = "La contraseña debe tener al menos 4 caracteres"
                txtPassword.requestFocus()
                false
            }
            else -> {
                // Limpiar errores previos
                txtUsuario.error = null
                txtPassword.error = null
                true
            }
        }
    }
    
    /**
     * Muestra un mensaje de error al usuario
     * @param mensaje El mensaje de error a mostrar
     */
    fun mostrarError(mensaje: String) {
        runOnUiThread {
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            Log.e("LoginActivity", "Error mostrado al usuario: $mensaje")
        }
    }
    
    /**
     * Muestra un mensaje de éxito al usuario
     * @param mensaje El mensaje de éxito a mostrar
     */
    fun mostrarExito(mensaje: String) {
        runOnUiThread {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            Log.i("LoginActivity", "Éxito mostrado al usuario: $mensaje")
        }
    }
    
    /**
     * Muestra u oculta el indicador de progreso
     * @param visible true para mostrar, false para ocultar
     */
    private fun mostrarProgressBar(visible: Boolean) {
        runOnUiThread {
            progressBar.visibility = if (visible) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !visible
            txtUsuario.isEnabled = !visible
            txtPassword.isEnabled = !visible
            
            Log.d("LoginActivity", "ProgressBar ${if (visible) "mostrado" else "ocultado"}")
        }
    }
    
    /**
     * Redirige al usuario a la actividad correspondiente según su tipo
     * @param tipoUsuario El tipo de usuario ("ESTUDIANTE" o "DOCENTE")
     */
    fun redirigirSegunTipoUsuario(tipoUsuario: String?) {
        val intent = when (tipoUsuario) {
            "ESTUDIANTE" -> {
                Log.d("LoginActivity", "Redirigiendo a EstudianteMainActivity")
                Intent(this, EstudianteMainActivity::class.java)
            }
            "DOCENTE" -> {
                Log.d("LoginActivity", "Redirigiendo a DocenteMainActivity")
                Intent(this, DocenteMainActivity::class.java)
            }
            else -> {
                Log.e("LoginActivity", "Tipo de usuario no reconocido: $tipoUsuario")
                mostrarError("Error en el tipo de usuario")
                return
            }
        }
        
        // Limpiar el stack de actividades para evitar volver al login
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    /**
     * Carga el último usuario guardado si está configurado para recordar
     */
    private fun cargarUltimoUsuario() {
        try {
            if (authController.debeRecordarUsuario()) {
                val ultimoUsuario = authController.obtenerUltimoUsuario()
                if (!ultimoUsuario.isNullOrBlank()) {
                    txtUsuario.setText(ultimoUsuario)
                    chkRecordarUsuario.isChecked = true
                    txtPassword.requestFocus()
                    Log.d("LoginActivity", "Último usuario cargado: $ultimoUsuario")
                }
            }
        } catch (e: Exception) {
            Log.e("LoginActivity", "Error al cargar último usuario: ${e.message}")
        }
    }
    
    /**
     * Muestra sugerencia sobre el tipo de usuario
     */
    private fun mostrarSugerenciaTipoUsuario() {
        lblTipoUsuario.text = "Ingrese su número de registro (estudiante) o código de docente"
        lblTipoUsuario.visibility = View.VISIBLE
    }
    
    /**
     * Actualiza la sugerencia del tipo de usuario basado en la entrada
     * @param texto El texto ingresado
     */
    private fun actualizarSugerenciaTipoUsuario(texto: String) {
        val sugerencia = when {
            texto.isEmpty() -> "Ingrese su número de registro (estudiante) o código de docente"
            texto.all { it.isDigit() } && texto.length >= 8 -> "✓ Formato de registro de estudiante detectado"
            texto.matches(Regex("^[A-Za-z0-9]+$")) && texto.length >= 3 -> "✓ Formato de código de docente detectado"
            else -> "Formato inválido. Use solo números (estudiante) o letras/números (docente)"
        }
        
        lblTipoUsuario.text = sugerencia
        lblTipoUsuario.visibility = View.VISIBLE
    }
    
    /**
     * Extensión para agregar listener de cambio de texto
     */
    private fun EditText.setOnTextChangedListener(listener: (text: CharSequence, start: Int, before: Int, count: Int) -> Unit) {
        this.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                s?.let { listener(it, start, before, count) }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("LoginActivity", "LoginActivity destruida")
    }
}
