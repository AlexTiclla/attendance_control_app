package com.example.attendance_control_app.view.teacher

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.ListaAsistenciaController
import com.example.attendance_control_app.model.entities.EstadoLista
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.view.adapters.HistorialAsistenciaAdapter

/**
 * Actividad para mostrar el historial de listas de asistencia
 * Implementa la interfaz de usuario siguiendo el patrón MVC
 */
class HistorialAsistenciaActivity : AppCompatActivity() {
    
    private lateinit var listaAsistenciaController: ListaAsistenciaController
    
    // Componentes de la interfaz
    private lateinit var actvEstado: AutoCompleteTextView
    private lateinit var actvGrupoFiltro: AutoCompleteTextView
    private lateinit var btnLimpiarFiltros: Button
    private lateinit var lblTotalListas: TextView
    private lateinit var lblListasActivas: TextView
    private lateinit var lblListasFinalizadas: TextView
    private lateinit var rvHistorial: RecyclerView
    private lateinit var layoutSinDatos: LinearLayout
    private lateinit var btnVolver: Button
    
    // Datos
    private lateinit var adapter: HistorialAsistenciaAdapter
    private var todasLasListas: List<ListaAsistencia> = emptyList()
    private var listasFiltradas: List<ListaAsistencia> = emptyList()
    private var gruposDocente: List<com.example.attendance_control_app.model.entities.Grupo> = emptyList()
    
    // Filtros
    private var filtroEstado: EstadoLista? = null
    private var filtroGrupoId: Long? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial_asistencia)
        
        // Inicializar controlador
        listaAsistenciaController = ListaAsistenciaController(this)
        
        // Verificar autorización
        if (!listaAsistenciaController.validarSesionDocente()) {
            finish()
            return
        }
        
        Log.d("HistorialAsistenciaActivity", "Actividad iniciada correctamente")
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Cargar datos
        cargarDatos()
    }
    
    /**
     * Inicializa los componentes de la interfaz
     */
    private fun inicializarComponentes() {
        actvEstado = findViewById(R.id.actvEstado)
        actvGrupoFiltro = findViewById(R.id.actvGrupoFiltro)
        btnLimpiarFiltros = findViewById(R.id.btnLimpiarFiltros)
        lblTotalListas = findViewById(R.id.lblTotalListas)
        lblListasActivas = findViewById(R.id.lblListasActivas)
        lblListasFinalizadas = findViewById(R.id.lblListasFinalizadas)
        rvHistorial = findViewById(R.id.rvHistorial)
        layoutSinDatos = findViewById(R.id.layoutSinDatos)
        btnVolver = findViewById(R.id.btnVolver)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // Configurar RecyclerView
        adapter = HistorialAsistenciaAdapter { lista ->
            // Callback para cuando se hace clic en una lista
            verDetalleLista(lista)
        }
        rvHistorial.layoutManager = LinearLayoutManager(this)
        rvHistorial.adapter = adapter
        
        // Configurar filtros
        configurarFiltros()
        
        // Configurar listeners
        configurarListeners()
    }
    
    /**
     * Configura los filtros de búsqueda
     */
    private fun configurarFiltros() {
        // Filtro de estado
        val estados = listOf("Todos", "En Progreso", "Finalizadas")
        val adapterEstado = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estados)
        actvEstado.setAdapter(adapterEstado)
        actvEstado.setText("Todos", false)
    }
    
    /**
     * Configura los listeners de los componentes
     */
    private fun configurarListeners() {
        // Listener para filtro de estado
        actvEstado.setOnItemClickListener { _, _, position, _ ->
            filtroEstado = when (position) {
                1 -> EstadoLista.PROGRESO
                2 -> EstadoLista.FINALIZADO
                else -> null
            }
            aplicarFiltros()
        }
        
        // Listener para filtro de grupo
        actvGrupoFiltro.setOnItemClickListener { _, _, position, _ ->
            filtroGrupoId = if (position == 0) null else gruposDocente[position - 1].id
            aplicarFiltros()
        }
        
        // Listener para limpiar filtros
        btnLimpiarFiltros.setOnClickListener {
            limpiarFiltros()
        }
        
        // Listener para volver
        btnVolver.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Carga los datos iniciales
     */
    private fun cargarDatos() {
        Log.d("HistorialAsistenciaActivity", "Cargando datos del historial")
        
        // Cargar grupos del docente para filtros
        listaAsistenciaController.obtenerGruposDocente { grupos ->
            if (grupos != null) {
                gruposDocente = grupos
                configurarFiltroGrupos()
            }
        }
        
        // Cargar historial de listas
        listaAsistenciaController.obtenerHistorialListas { listas ->
            runOnUiThread {
                if (listas != null) {
                    todasLasListas = listas.sortedByDescending { it.fecha }
                    listasFiltradas = todasLasListas
                    adapter.actualizarListas(listasFiltradas)
                    actualizarEstadisticas()
                    actualizarVisibilidadSinDatos()
                    Log.d("HistorialAsistenciaActivity", "Listas cargadas: ${listas.size}")
                } else {
                    Log.e("HistorialAsistenciaActivity", "Error al cargar el historial")
                    Toast.makeText(this, "Error al cargar el historial", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * Configura el filtro de grupos
     */
    private fun configurarFiltroGrupos() {
        val nombreGrupos = mutableListOf("Todos")
        nombreGrupos.addAll(gruposDocente.map { "${it.nombre} - ${it.dia}" })
        
        val adapterGrupo = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, nombreGrupos)
        actvGrupoFiltro.setAdapter(adapterGrupo)
        actvGrupoFiltro.setText("Todos", false)
    }
    
    /**
     * Aplica los filtros seleccionados
     */
    private fun aplicarFiltros() {
        listasFiltradas = todasLasListas.filter { lista ->
            val cumpleFiltroEstado = filtroEstado?.let { lista.estado == it } ?: true
            val cumpleFiltroGrupo = filtroGrupoId?.let { lista.grupoId == it } ?: true
            
            cumpleFiltroEstado && cumpleFiltroGrupo
        }
        
        adapter.actualizarListas(listasFiltradas)
        actualizarEstadisticas()
        actualizarVisibilidadSinDatos()
        
        Log.d("HistorialAsistenciaActivity", "Filtros aplicados. Resultados: ${listasFiltradas.size}")
    }
    
    /**
     * Limpia todos los filtros
     */
    private fun limpiarFiltros() {
        filtroEstado = null
        filtroGrupoId = null
        
        actvEstado.setText("Todos", false)
        actvGrupoFiltro.setText("Todos", false)
        
        listasFiltradas = todasLasListas
        adapter.actualizarListas(listasFiltradas)
        actualizarEstadisticas()
        actualizarVisibilidadSinDatos()
        
        Log.d("HistorialAsistenciaActivity", "Filtros limpiados")
    }
    
    /**
     * Actualiza las estadísticas mostradas
     */
    private fun actualizarEstadisticas() {
        val totalListas = listasFiltradas.size
        val listasActivas = listasFiltradas.count { it.estado == EstadoLista.PROGRESO }
        val listasFinalizadas = listasFiltradas.count { it.estado == EstadoLista.FINALIZADO }
        
        lblTotalListas.text = totalListas.toString()
        lblListasActivas.text = listasActivas.toString()
        lblListasFinalizadas.text = listasFinalizadas.toString()
    }
    
    /**
     * Actualiza la visibilidad del mensaje de sin datos
     */
    private fun actualizarVisibilidadSinDatos() {
        if (listasFiltradas.isEmpty()) {
            rvHistorial.visibility = View.GONE
            layoutSinDatos.visibility = View.VISIBLE
        } else {
            rvHistorial.visibility = View.VISIBLE
            layoutSinDatos.visibility = View.GONE
        }
    }
    
    /**
     * Navega al detalle de una lista específica
     */
    private fun verDetalleLista(lista: ListaAsistencia) {
        Log.d("HistorialAsistenciaActivity", "Navegando al detalle de lista: ${lista.id}")
        
        val intent = Intent(this, DetalleListaActivity::class.java)
        intent.putExtra("lista_id", lista.id)
        intent.putExtra("modo_tiempo_real", false)
        startActivity(intent)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("HistorialAsistenciaActivity", "Actividad destruida")
    }
}
