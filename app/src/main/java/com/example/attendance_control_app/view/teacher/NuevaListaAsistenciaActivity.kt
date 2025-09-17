package com.example.attendance_control_app.view.teacher

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.ListaAsistenciaController
import com.example.attendance_control_app.model.entities.Grupo
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

/**
 * Actividad para crear una nueva lista de asistencia
 * Implementa la interfaz de usuario siguiendo el patrón MVC
 */
class NuevaListaAsistenciaActivity : AppCompatActivity() {
    
    private lateinit var listaAsistenciaController: ListaAsistenciaController
    
    // Componentes de la interfaz
    private lateinit var actvGrupo: AutoCompleteTextView
    private lateinit var etMateria: TextInputEditText
    private lateinit var etDocente: TextInputEditText
    private lateinit var etDia: TextInputEditText
    private lateinit var etHoraInicio: TextInputEditText
    private lateinit var etHoraFin: TextInputEditText
    private lateinit var etFecha: TextInputEditText
    private lateinit var btnCrearLista: Button
    private lateinit var btnCancelar: Button
    
    // Datos
    private var gruposDocente: List<Grupo> = emptyList()
    private var grupoSeleccionado: Grupo? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_lista_asistencia)
        
        // Inicializar controlador
        listaAsistenciaController = ListaAsistenciaController(this)
        
        // Verificar autorización
        if (!listaAsistenciaController.validarSesionDocente()) {
            finish()
            return
        }
        
        Log.d("NuevaListaAsistenciaActivity", "Actividad iniciada correctamente")
        
        // Inicializar componentes
        inicializarComponentes()
        
        // Configurar interfaz
        configurarInterfaz()
        
        // Cargar datos iniciales
        cargarDatosIniciales()
    }
    
    /**
     * Inicializa los componentes de la interfaz
     */
    private fun inicializarComponentes() {
        actvGrupo = findViewById(R.id.actvGrupo)
        etMateria = findViewById(R.id.etMateria)
        etDocente = findViewById(R.id.etDocente)
        etDia = findViewById(R.id.etDia)
        etHoraInicio = findViewById(R.id.etHoraInicio)
        etHoraFin = findViewById(R.id.etHoraFin)
        etFecha = findViewById(R.id.etFecha)
        btnCrearLista = findViewById(R.id.btnCrearLista)
        btnCancelar = findViewById(R.id.btnCancelar)
    }
    
    /**
     * Configura la interfaz de usuario
     */
    private fun configurarInterfaz() {
        // Configurar fecha actual
        val fechaActual = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        etFecha.setText(fechaActual)
        
        // Configurar nombre del docente actual
        val nombreDocente = listaAsistenciaController.obtenerNombreUsuarioActual()
        etDocente.setText(nombreDocente)
        
        // Configurar listeners
        configurarListeners()
    }
    
    /**
     * Configura los listeners de los componentes
     */
    private fun configurarListeners() {
        // Listener para selección de grupo
        actvGrupo.setOnItemClickListener { _, _, position, _ ->
            if (position < gruposDocente.size) {
                grupoSeleccionado = gruposDocente[position]
                autocompletarCampos(grupoSeleccionado!!)
            }
        }
        
        // Listener para crear lista
        btnCrearLista.setOnClickListener {
            crearListaAsistencia()
        }
        
        // Listener para cancelar
        btnCancelar.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Carga los datos iniciales
     */
    private fun cargarDatosIniciales() {
        Log.d("NuevaListaAsistenciaActivity", "Cargando grupos del docente")
        
        listaAsistenciaController.obtenerGruposDocente { grupos ->
            if (grupos != null) {
                gruposDocente = grupos
                configurarAdapterGrupos()
                Log.d("NuevaListaAsistenciaActivity", "Grupos cargados: ${grupos.size}")
            } else {
                Log.e("NuevaListaAsistenciaActivity", "Error al cargar grupos")
                Toast.makeText(this, "Error al cargar los grupos", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * Configura el adapter para la selección de grupos
     */
    private fun configurarAdapterGrupos() {
        val nombreGrupos = gruposDocente.map { "${it.nombre}" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, nombreGrupos)
        actvGrupo.setAdapter(adapter)
    }
    
    /**
     * Autocompleta los campos cuando se selecciona un grupo
     */
    private fun autocompletarCampos(grupo: Grupo) {
        Log.d("NuevaListaAsistenciaActivity", "Autocompletando campos para grupo: ${grupo.nombre}")
        
        // Obtener información de la materia
        listaAsistenciaController.obtenerMateriaPorId(grupo.materiaId) { materia ->
            if (materia != null) {
                etMateria.setText("${materia.sigla} - ${materia.nombre}")
            }
        }
        
        // Autocompletar otros campos
        etDia.setText(grupo.dia)
        etHoraInicio.setText(grupo.horaInicio)
        etHoraFin.setText(grupo.horaFin)
        
        // Habilitar botón de crear
        btnCrearLista.isEnabled = true
    }
    
    /**
     * Crea la lista de asistencia
     */
    private fun crearListaAsistencia() {
        if (grupoSeleccionado == null) {
            Toast.makeText(this, "Debe seleccionar un grupo", Toast.LENGTH_SHORT).show()
            return
        }
        
        Log.d("NuevaListaAsistenciaActivity", "Creando lista de asistencia para grupo: ${grupoSeleccionado!!.nombre}")
        
        btnCrearLista.isEnabled = false
        btnCrearLista.text = "Creando..."
        
        listaAsistenciaController.crearListaAsistencia(grupoSeleccionado!!) { listaCreada ->
            runOnUiThread {
                btnCrearLista.isEnabled = true
                btnCrearLista.text = "Crear Lista de Asistencia"
                
                if (listaCreada != null) {
                    Log.d("NuevaListaAsistenciaActivity", "Lista creada exitosamente con ID: ${listaCreada.id}")
                    Toast.makeText(this, "Lista de asistencia creada exitosamente", Toast.LENGTH_SHORT).show()
                    
                    // Navegar a la vista del QR
                    val intent = Intent(this, VistaQRAsistenciaActivity::class.java)
                    intent.putExtra("lista_id", listaCreada.id)
                    intent.putExtra("codigo_asistencia", listaCreada.codigoAsistencia)
                    intent.putExtra("url_qr", listaCreada.urlQr)
                    startActivity(intent)
                    finish()
                } else {
                    Log.e("NuevaListaAsistenciaActivity", "Error al crear la lista")
                    Toast.makeText(this, "Error al crear la lista de asistencia", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d("NuevaListaAsistenciaActivity", "Actividad destruida")
    }
}
