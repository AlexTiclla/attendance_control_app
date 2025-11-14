package com.example.attendance_control_app.view.student

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.HistorialController
import com.example.attendance_control_app.model.services.AsistenciaService
import com.example.attendance_control_app.view.student.adapter.HistorialAdapter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Actividad para mostrar el historial de asistencias del estudiante
 * Implementa el CU5: Visualizar Historial de Asistencia Propio
 */
class HistorialEstudianteView : AppCompatActivity() {
    
    private lateinit var historialController: HistorialController
    private lateinit var historialAdapter: HistorialAdapter
    
    // Vistas
    private lateinit var recyclerHistorial: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var layoutVacio: View
    private lateinit var progressBar: ProgressBar
    
    // Datos
    private var historialCompleto: List<AsistenciaService.DetalleAsistenciaCompleto> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial_estudiante)
        
        // Configurar toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mi Historial"
        
        // Inicializar controlador
        historialController = HistorialController(this)
        
        // Inicializar vistas
        inicializarVistas()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Cargar datos iniciales
        cargarHistorial()
    }
    
    /**
     * Inicializa las vistas
     */
    private fun inicializarVistas() {
        recyclerHistorial = findViewById(R.id.recyclerHistorial)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        layoutVacio = findViewById(R.id.layoutVacio)
        progressBar = findViewById(R.id.progressBar)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // Configurar RecyclerView
        historialAdapter = HistorialAdapter(emptyList()) { item ->
            mostrarDetalleAsistencia(item)
        }
        
        recyclerHistorial.apply {
            layoutManager = LinearLayoutManager(this@HistorialEstudianteView)
            adapter = historialAdapter
        }
        
        // Configurar SwipeRefreshLayout
        swipeRefresh.setOnRefreshListener {
            cargarHistorial()
        }
        
        swipeRefresh.setColorSchemeResources(
            R.color.primary_color,
            android.R.color.holo_blue_bright
        )
    }
    
    /**
     * Carga el historial de asistencias
     */
    private fun cargarHistorial() {
        mostrarProgressBar(true)
        
        historialController.obtenerHistorialEstudiante(
            onResult = { historial ->
                runOnUiThread {
                    mostrarProgressBar(false)
                    swipeRefresh.isRefreshing = false
                    
                    historialCompleto = historial
                    actualizarVista(historial)
                }
            },
            onError = { error ->
                runOnUiThread {
                    mostrarProgressBar(false)
                    swipeRefresh.isRefreshing = false
                    
                    mostrarError(error)
                }
            }
        )
    }
    
    /**
     * Actualiza la vista con los datos del historial
     */
    private fun actualizarVista(historial: List<AsistenciaService.DetalleAsistenciaCompleto>) {
        if (historial.isEmpty()) {
            layoutVacio.visibility = View.VISIBLE
            recyclerHistorial.visibility = View.GONE
        } else {
            layoutVacio.visibility = View.GONE
            recyclerHistorial.visibility = View.VISIBLE
            historialAdapter.actualizarAsistencias(historial)
        }
    }
    
    /**
     * Muestra el detalle de una asistencia específica
     */
    private fun mostrarDetalleAsistencia(item: AsistenciaService.DetalleAsistenciaCompleto) {
        val detalle = item.detalle
        val lista = item.lista
        val grupo = item.grupo
        val materia = item.materia
        
        val mensaje = buildString {
            append("📅 Fecha: ${lista.fecha}\n")
            append("⏰ Hora: ${lista.horaInicio} - ${lista.horaFin}\n")
            append("📖 Materia: ${materia?.nombre ?: "No disponible"}\n")
            append("👥 Grupo: ${grupo?.nombre ?: "No disponible"}\n")
            append("🕐 Registrado: ${formatearFechaHora(detalle.horaEscaneada)}\n")
            append("📍 Ubicación: ${formatearCoordenadas(detalle.lugar)}\n")
            append("✅ Estado: ${com.example.attendance_control_app.util.EstadoAsistenciaUtil.obtenerTexto(detalle.estadoAsistencia)}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("Detalle de Asistencia")
            .setMessage(mensaje)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Formatea fecha y hora para mostrar
     */
    private fun formatearFechaHora(fechaHora: String): String {
        return try {
            val dateTime = LocalDateTime.parse(fechaHora)
            val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            dateTime.format(formato)
        } catch (e: Exception) {
            fechaHora
        }
    }
    
    /**
     * Formatea coordenadas para mostrar
     */
    private fun formatearCoordenadas(lugar: String): String {
        return try {
            val coordenadas = lugar.split(", ")
            if (coordenadas.size == 2) {
                val lat = coordenadas[0].toDouble()
                val lng = coordenadas[1].toDouble()
                "${String.format("%.4f", lat)}, ${String.format("%.4f", lng)}"
            } else {
                lugar
            }
        } catch (e: Exception) {
            lugar
        }
    }
    
    /**
     * Muestra u oculta la barra de progreso
     */
    private fun mostrarProgressBar(visible: Boolean) {
        progressBar.visibility = if (visible) View.VISIBLE else View.GONE
    }
    
    /**
     * Muestra un mensaje de error
     */
    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, "Error: $mensaje", Toast.LENGTH_LONG).show()
        
        // Si no hay datos, mostrar vista vacía
        if (historialCompleto.isEmpty()) {
            layoutVacio.visibility = View.VISIBLE
            recyclerHistorial.visibility = View.GONE
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    
    override fun onResume() {
        super.onResume()
        // Recargar datos al volver a la actividad
        if (historialCompleto.isNotEmpty()) {
            cargarHistorial()
        }
    }
}
