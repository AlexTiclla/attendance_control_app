package com.example.attendance_control_app.view.teacher

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.ListaAsistenciaController
import com.example.attendance_control_app.model.entities.EstadoLista
import com.example.attendance_control_app.view.adapters.EstudiantesAsistenciaAdapter

/**
 * Actividad para mostrar el detalle de una lista de asistencia
 * Muestra información de la lista y estudiantes que asistieron
 * Implementa la interfaz de usuario siguiendo el patrón MVC
 */
class DetalleListaActivity : AppCompatActivity() {
    
    private lateinit var listaAsistenciaController: ListaAsistenciaController
    
    // Componentes de la interfaz
    private lateinit var lblTitulo: TextView
    private lateinit var lblInfoGrupo: TextView
    private lateinit var lblInfoMateria: TextView
    private lateinit var lblInfoFecha: TextView
    private lateinit var lblInfoHorario: TextView
    private lateinit var lblEstado: TextView
    private lateinit var lblTotalPresentes: TextView
    private lateinit var lblTotalEstudiantes: TextView
    private lateinit var layoutTiempoReal: LinearLayout
    private lateinit var indicadorTiempoReal: View
    private lateinit var rvEstudiantes: RecyclerView
    private lateinit var btnVolver: Button
    
    // Datos
    private var listaId: Long = -1
    private var modoTiempoReal: Boolean = false
    private lateinit var adapter: EstudiantesAsistenciaAdapter
    
    // Handler para actualización automática
    private val handler = Handler(Looper.getMainLooper())
    private var actualizacionRunnable: Runnable? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.detalle_lista)
        
        // Inicializar controlador
        listaAsistenciaController = ListaAsistenciaController(this)
        
        // Verificar autorización
        if (!listaAsistenciaController.validarSesionDocente()) {
            finish()
            return
        }
        
        // Obtener datos del intent
        obtenerDatosIntent()
        
        if (listaId == -1L) {
            Log.e("DetalleListaActivity", "ID de lista no válido")
            finish()
            return
        }
        
        Log.d("DetalleListaActivity", "Actividad iniciada con lista ID: $listaId, tiempo real: $modoTiempoReal")
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Cargar datos
        cargarDatos()
        
        // Configurar actualización automática si está en modo tiempo real
        if (modoTiempoReal) {
            iniciarActualizacionTiempoReal()
        }
    }
    
    /**
     * Obtiene los datos pasados por el intent
     */
    private fun obtenerDatosIntent() {
        listaId = intent.getLongExtra("lista_id", -1)
        modoTiempoReal = intent.getBooleanExtra("modo_tiempo_real", false)
    }
    
    /**
     * Inicializa los componentes de la interfaz
     */
    private fun inicializarComponentes() {
        lblTitulo = findViewById(R.id.lblTitulo)
        lblInfoGrupo = findViewById(R.id.lblInfoGrupo)
        lblInfoMateria = findViewById(R.id.lblInfoMateria)
        lblInfoFecha = findViewById(R.id.lblInfoFecha)
        lblInfoHorario = findViewById(R.id.lblInfoHorario)
        lblEstado = findViewById(R.id.lblEstado)
        lblTotalPresentes = findViewById(R.id.lblTotalPresentes)
        lblTotalEstudiantes = findViewById(R.id.lblTotalEstudiantes)
        layoutTiempoReal = findViewById(R.id.layoutTiempoReal)
        indicadorTiempoReal = findViewById(R.id.indicadorTiempoReal)
        rvEstudiantes = findViewById(R.id.rvEstudiantes)
        btnVolver = findViewById(R.id.btnVolver)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // Configurar título según el modo
        lblTitulo.text = if (modoTiempoReal) "Asistencia en Tiempo Real" else "Detalle de Asistencia"
        
        // Mostrar indicador de tiempo real si corresponde
        if (modoTiempoReal) {
            layoutTiempoReal.visibility = View.VISIBLE
            iniciarAnimacionIndicador()
        }
        
        // Configurar RecyclerView
        adapter = EstudiantesAsistenciaAdapter()
        rvEstudiantes.layoutManager = LinearLayoutManager(this)
        rvEstudiantes.adapter = adapter
        
        // Configurar listener del botón volver
        btnVolver.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Inicia la animación del indicador de tiempo real
     */
    private fun iniciarAnimacionIndicador() {
        val animator = ObjectAnimator.ofFloat(indicadorTiempoReal, "alpha", 1f, 0.3f)
        animator.duration = 1000
        animator.repeatCount = ObjectAnimator.INFINITE
        animator.repeatMode = ObjectAnimator.REVERSE
        animator.start()
    }
    
    /**
     * Carga los datos de la lista
     */
    private fun cargarDatos() {
        Log.d("DetalleListaActivity", "Cargando datos de la lista")
        
        listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
            runOnUiThread {
                if (lista != null) {
                    actualizarInformacionLista(lista)
                    cargarEstudiantes()
                } else {
                    Log.e("DetalleListaActivity", "Error al cargar datos de la lista")
                    Toast.makeText(this, "Error al cargar los datos de la lista", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
    
    /**
     * Actualiza la información de la lista en la interfaz
     */
    private fun actualizarInformacionLista(lista: com.example.attendance_control_app.model.entities.ListaAsistencia) {
        // Actualizar información básica
        lblInfoFecha.text = "Fecha: ${lista.fecha}"
        lblInfoHorario.text = "Horario: ${lista.horaInicio} - ${lista.horaFin}"
        
        // Actualizar estado
        lblEstado.text = when (lista.estado) {
            EstadoLista.PROGRESO -> "EN PROGRESO"
            EstadoLista.FINALIZADO -> "FINALIZADA"
        }
        
        lblEstado.setTextColor(
            getColor(
                when (lista.estado) {
                    EstadoLista.PROGRESO -> android.R.color.holo_green_dark
                    EstadoLista.FINALIZADO -> android.R.color.holo_red_dark
                }
            )
        )
        
        // Cargar información del grupo
        listaAsistenciaController.obtenerGrupoPorId(lista.grupoId) { grupo ->
            runOnUiThread {
                if (grupo != null) {
                    lblInfoGrupo.text = "Grupo: ${grupo.nombre}"
                    
                    // Cargar información de la materia
                    listaAsistenciaController.obtenerMateriaPorId(grupo.materiaId) { materia ->
                        runOnUiThread {
                            if (materia != null) {
                                lblInfoMateria.text = "Materia: ${materia.sigla} - ${materia.nombre}"
                            }
                        }
                    }
                }
            }
        }
        
        // Si la lista está finalizada y está en modo tiempo real, detener actualización
        if (lista.estado == EstadoLista.FINALIZADO && modoTiempoReal) {
            detenerActualizacionTiempoReal()
            layoutTiempoReal.visibility = View.GONE
        }
    }
    
    /**
     * Carga la lista de estudiantes
     */
    private fun cargarEstudiantes() {
        Log.d("DetalleListaActivity", "Cargando estudiantes")
        
        listaAsistenciaController.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
            runOnUiThread {
                if (estudiantes != null) {
                    adapter.actualizarEstudiantes(estudiantes)
                    actualizarEstadisticas(estudiantes.size)
                    Log.d("DetalleListaActivity", "Estudiantes cargados: ${estudiantes.size}")
                } else {
                    Log.e("DetalleListaActivity", "Error al cargar estudiantes")
                    // No mostrar error para evitar spam en modo tiempo real
                }
            }
        }
        
        // Obtener total de estudiantes del grupo
        listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
            if (lista != null) {
                listaAsistenciaController.obtenerTotalEstudiantesGrupo(lista.grupoId) { total ->
                    runOnUiThread {
                        lblTotalEstudiantes.text = total.toString()
                    }
                }
            }
        }
    }
    
    /**
     * Actualiza las estadísticas mostradas
     */
    private fun actualizarEstadisticas(totalPresentes: Int) {
        lblTotalPresentes.text = totalPresentes.toString()
    }
    
    /**
     * Inicia la actualización automática en tiempo real
     */
    private fun iniciarActualizacionTiempoReal() {
        actualizacionRunnable = object : Runnable {
            override fun run() {
                cargarEstudiantes()
                
                // Verificar si la lista sigue en progreso
                listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
                    if (lista != null && lista.estado == EstadoLista.PROGRESO) {
                        handler.postDelayed(this, 3000) // Actualizar cada 3 segundos
                    } else {
                        runOnUiThread {
                            detenerActualizacionTiempoReal()
                            layoutTiempoReal.visibility = View.GONE
                            if (lista != null) {
                                actualizarInformacionLista(lista)
                            }
                        }
                    }
                }
            }
        }
        handler.post(actualizacionRunnable!!)
    }
    
    /**
     * Detiene la actualización automática
     */
    private fun detenerActualizacionTiempoReal() {
        actualizacionRunnable?.let { runnable ->
            handler.removeCallbacks(runnable)
        }
        modoTiempoReal = false
    }
    
    override fun onDestroy() {
        super.onDestroy()
        detenerActualizacionTiempoReal()
        Log.d("DetalleListaActivity", "Actividad destruida")
    }
}
