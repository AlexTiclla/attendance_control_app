package com.example.attendance_control_app.view.common

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.PerfilController
import kotlinx.coroutines.launch

/**
 * Actividad para actualización de información de perfil de usuario
 * Implementa la vista del patrón MVC para gestión de perfiles
 */
class PerfilActivity : AppCompatActivity() {
    
    // Componentes de la interfaz
    private lateinit var txtNombre: EditText
    private lateinit var txtApellido: EditText
    private lateinit var txtTelefono: EditText
    private lateinit var txtCorreo: EditText
    private lateinit var btnGuardar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var btnVolver: Button
    
    // Controlador
    private lateinit var perfilController: PerfilController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)
        
        Log.d("PerfilActivity", "Iniciando PerfilActivity")
        
        // Inicializar controlador
        perfilController = PerfilController(this)
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar eventos
        configurarEventos()
        
        // Cargar datos del usuario actual
        cargarDatosUsuario()
    }
    
    override fun onStart() {
        super.onStart()
        Log.d("PerfilActivity", "PerfilActivity iniciada")
    }
    
    /**
     * Inicializa los componentes de la interfaz de usuario
     */
    private fun inicializarComponentes() {
        try {
            txtNombre = findViewById(R.id.txtNombre)
            txtApellido = findViewById(R.id.txtApellido)
            txtTelefono = findViewById(R.id.txtTelefono)
            txtCorreo = findViewById(R.id.txtCorreo)
            btnGuardar = findViewById(R.id.btnGuardar)
            progressBar = findViewById(R.id.progressBar)
            btnVolver = findViewById(R.id.btnVolver)
            
            // Ocultar progress bar inicialmente
            progressBar.visibility = View.GONE
            
            Log.d("PerfilActivity", "Componentes inicializados correctamente")
        } catch (e: Exception) {
            Log.e("PerfilActivity", "Error al inicializar componentes: ${e.message}")
            mostrarError("Error al inicializar la interfaz")
        }
    }
    
    /**
     * Configura los eventos de la interfaz de usuario
     */
    private fun configurarEventos() {
        // Evento del botón guardar
        btnGuardar.setOnClickListener {
            actualizarPerfil()
        }
        
        // Evento del botón volver
        btnVolver.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Carga los datos del usuario actual en los campos del formulario
     */
    private fun cargarDatosUsuario() {
        Log.d("PerfilActivity", "Cargando datos del usuario")
        
        mostrarProgressBar(true)
        
        lifecycleScope.launch {
            try {
                val usuario = perfilController.obtenerPerfilUsuario()
                
                mostrarProgressBar(false)
                
                if (usuario != null) {
                    txtNombre.setText(usuario.nombre)
                    txtApellido.setText(usuario.apellido)
                    txtTelefono.setText(usuario.telefono ?: "")
                    txtCorreo.setText(usuario.correo ?: "")
                    
                    Log.d("PerfilActivity", "Datos del usuario cargados correctamente")
                } else {
                    mostrarError("No se pudieron cargar los datos del usuario")
                }
                
            } catch (e: Exception) {
                Log.e("PerfilActivity", "Error al cargar datos del usuario: ${e.message}", e)
                mostrarProgressBar(false)
                mostrarError("Error al cargar los datos del perfil")
            }
        }
    }
    
    /**
     * Actualiza el perfil del usuario con los datos del formulario
     */
    private fun actualizarPerfil() {
        Log.d("PerfilActivity", "Iniciando actualización de perfil")
        
        // Validar campos
        if (!validarCampos()) {
            return
        }
        
        // Mostrar loading
        mostrarProgressBar(true)
        
        // Crear mapa con los nuevos datos
        val nuevosDatos = mapOf(
            "nombre" to txtNombre.text.toString().trim(),
            "apellido" to txtApellido.text.toString().trim(),
            "telefono" to txtTelefono.text.toString().trim(),
            "correo" to txtCorreo.text.toString().trim()
        )
        
        // Realizar actualización de forma asíncrona
        lifecycleScope.launch {
            try {
                val resultado = perfilController.actualizarPerfil(nuevosDatos)
                
                // Ocultar loading
                mostrarProgressBar(false)
                
                if (resultado.exitoso) {
                    Log.i("PerfilActivity", "Perfil actualizado exitosamente")
                    mostrarExito("Perfil actualizado correctamente")
                    
                    // Opcional: volver a la actividad anterior después de un tiempo
                    // finish()
                } else {
                    Log.w("PerfilActivity", "Error al actualizar perfil: ${resultado.mensaje}")
                    mostrarError(resultado.mensaje ?: "Error al actualizar el perfil")
                }
                
            } catch (e: Exception) {
                Log.e("PerfilActivity", "Error durante la actualización: ${e.message}", e)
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
        val nombre = txtNombre.text.toString().trim()
        val apellido = txtApellido.text.toString().trim()
        val telefono = txtTelefono.text.toString().trim()
        val correo = txtCorreo.text.toString().trim()
        
        return when {
            nombre.isEmpty() -> {
                txtNombre.error = "El nombre es requerido"
                txtNombre.requestFocus()
                false
            }
            apellido.isEmpty() -> {
                txtApellido.error = "El apellido es requerido"
                txtApellido.requestFocus()
                false
            }
            nombre.length < 2 -> {
                txtNombre.error = "El nombre debe tener al menos 2 caracteres"
                txtNombre.requestFocus()
                false
            }
            apellido.length < 2 -> {
                txtApellido.error = "El apellido debe tener al menos 2 caracteres"
                txtApellido.requestFocus()
                false
            }
            telefono.isNotEmpty() && telefono.length < 7 -> {
                txtTelefono.error = "El teléfono debe tener al menos 7 dígitos"
                txtTelefono.requestFocus()
                false
            }
            correo.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> {
                txtCorreo.error = "Formato de correo electrónico inválido"
                txtCorreo.requestFocus()
                false
            }
            else -> {
                // Limpiar errores previos
                txtNombre.error = null
                txtApellido.error = null
                txtTelefono.error = null
                txtCorreo.error = null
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
            Log.e("PerfilActivity", "Error mostrado al usuario: $mensaje")
        }
    }
    
    /**
     * Muestra un mensaje de éxito al usuario
     */
    fun mostrarExito(mensaje: String) {
        runOnUiThread {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            Log.i("PerfilActivity", "Éxito mostrado al usuario: $mensaje")
        }
    }
    
    /**
     * Muestra u oculta el indicador de progreso
     * @param visible true para mostrar, false para ocultar
     */
    private fun mostrarProgressBar(visible: Boolean) {
        runOnUiThread {
            progressBar.visibility = if (visible) View.VISIBLE else View.GONE
            btnGuardar.isEnabled = !visible
            txtNombre.isEnabled = !visible
            txtApellido.isEnabled = !visible
            txtTelefono.isEnabled = !visible
            txtCorreo.isEnabled = !visible
            
            Log.d("PerfilActivity", "ProgressBar ${if (visible) "mostrado" else "ocultado"}")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("PerfilActivity", "PerfilActivity destruida")
    }
}
