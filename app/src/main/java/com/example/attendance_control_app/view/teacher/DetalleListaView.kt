package com.example.attendance_control_app.view.teacher

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.controller.ListaAsistenciaController
import com.example.attendance_control_app.model.entities.EstadoLista
import com.example.attendance_control_app.model.data.JustificacionDAO
import com.example.attendance_control_app.model.services.JustificacionService
import com.example.attendance_control_app.view.adapters.EstudiantesAsistenciaAdapter
import com.example.attendance_control_app.util.SupabaseHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import coil.load
import coil.transform.RoundedCornersTransformation
import io.github.jan.supabase.storage.storage
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

/**
 * Actividad para mostrar el detalle de una lista de asistencia Muestra información de la lista y
 * estudiantes que asistieron Implementa la interfaz de usuario siguiendo el patrón MVC
 */
class DetalleListaView : AppCompatActivity() {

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
    private lateinit var btnExportar: Button
    private lateinit var btnVolver: Button

    // Datos
    private var listaId: Long = -1
    private var modoTiempoReal: Boolean = false
    private lateinit var adapter: EstudiantesAsistenciaAdapter
    
    // Servicios
    private lateinit var justificacionService: JustificacionService
    
    // Handler para actualización automática
    private val handler = Handler(Looper.getMainLooper())
    private var actualizacionRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.detalle_lista)

        // Inicializar controlador
        listaAsistenciaController = ListaAsistenciaController(this)
        
        // Inicializar servicio de justificaciones
        val justificacionDAO = JustificacionDAO()
        val asistenciaDAO = com.example.attendance_control_app.model.data.AsistenciaDAOFuncional()
        justificacionService = JustificacionService(justificacionDAO, asistenciaDAO)
        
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

        Log.d(
                "DetalleListaActivity",
                "Actividad iniciada con lista ID: $listaId, tiempo real: $modoTiempoReal"
        )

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

    /** Obtiene los datos pasados por el intent */
    private fun obtenerDatosIntent() {
        listaId = intent.getLongExtra("lista_id", -1)
        modoTiempoReal = intent.getBooleanExtra("modo_tiempo_real", false)
    }

    /** Inicializa los componentes de la interfaz */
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
        btnExportar = findViewById(R.id.btnExportar)
        btnVolver = findViewById(R.id.btnVolver)
    }

    /** Configura la interfaz de usuario */
    private fun configurarInterfaz() {
        // Configurar título según el modo
        lblTitulo.text =
                if (modoTiempoReal) "Asistencia en Tiempo Real" else "Detalle de Asistencia"

        // Mostrar indicador de tiempo real si corresponde
        if (modoTiempoReal) {
            layoutTiempoReal.visibility = View.VISIBLE
            iniciarAnimacionIndicador()
        }

        // Configurar RecyclerView con listener para justificaciones
        adapter = EstudiantesAsistenciaAdapter { estudianteAsistencia ->
            mostrarJustificacion(estudianteAsistencia)
        }
        rvEstudiantes.layoutManager = LinearLayoutManager(this)
        rvEstudiantes.adapter = adapter

        // Configurar listener del botón exportar
        btnExportar.setOnClickListener {
            abrirExportarAsistencia()
        }

        // Configurar listener del botón volver
        btnVolver.setOnClickListener { finish() }
    }

    private fun mostrarJustificacion(
            estudianteAsistencia: EstudiantesAsistenciaAdapter.EstudianteAsistencia
    ) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_ver_justificacion, null)

        val lblNombreEstudiante = dialogView.findViewById<TextView>(R.id.lblNombreEstudiante)
        val lblFechaJustificacion = dialogView.findViewById<TextView>(R.id.lblFechaJustificacion)
        val imgFotoJustificacion = dialogView.findViewById<ImageView>(R.id.imgFotoJustificacion)
        val txtDescripcionJustificacion =
                dialogView.findViewById<TextView>(R.id.txtDescripcionJustificacion)
        val btnCerrar = dialogView.findViewById<Button>(R.id.btnCerrarJustificacion)
        val btnCambiarPresente = dialogView.findViewById<Button>(R.id.btnCambiarPresente)
        val btnCambiarAusente = dialogView.findViewById<Button>(R.id.btnCambiarAusente)

        // Cargar justificación desde BD
        lifecycleScope.launch {
            try {
                // Obtener el ID del detalle de lista
                val detalleListaId = estudianteAsistencia.detalle.id?.toInt()
                if (detalleListaId == null || detalleListaId == -1) {
                    lblNombreEstudiante.text = "Estudiante: ${estudianteAsistencia.estudiante.id}"
                    txtDescripcionJustificacion.text = "Error: No se pudo obtener el ID del registro de asistencia"
                    return@launch
                }
                
                // Obtener justificación desde el servicio
                val justificacion = justificacionService.obtenerJustificacion(detalleListaId)
                
                if (justificacion != null) {
                    // Mostrar información de la justificación
                    lblNombreEstudiante.text = "Estudiante: ${estudianteAsistencia.estudiante.id} - ${estudianteAsistencia.estudiante.registro}"
                    
                    // Formatear fecha de justificación
                    val formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.getDefault())
                    val fechaFormateada = justificacion.fechaJustificacion.format(formatter)
                    lblFechaJustificacion.text = "Fecha: $fechaFormateada"
                    
                    // Mostrar descripción
                    txtDescripcionJustificacion.text = justificacion.descripcion
                    
                    // Generar nueva URL firmada desde el path almacenado
                    // Esto soluciona el problema de URLs expiradas
                    try {
                        // Obtener cliente de Supabase en el hilo principal (requerido)
                        val supabase = SupabaseHelper.getClient()
                        val fotoPath = justificacion.fotoUri // Puede ser path o URL completa
                        
                        Log.d("DetalleListaView", "Foto path/URI almacenado: $fotoPath")
                        
                        // Si ya es una URL completa (contiene http:// o https://), usarla directamente
                        // Si es un path (ej: "justificaciones/archivo.jpg"), generar URL firmada
                        val fotoUrl = if (fotoPath.startsWith("http://") || fotoPath.startsWith("https://")) {
                            Log.d("DetalleListaView", "Es una URL completa, usando directamente: $fotoPath")
                            fotoPath
                        } else {
                            Log.d("DetalleListaView", "Es un path, generando URL firmada para: $fotoPath")
                            
                            try {
                                // Generar URL firmada válida por 1 hora (operación de red en IO)
                                val signedUrlPath = withContext(Dispatchers.IO) {
                                    supabase.storage
                                        .from("images")
                                        .createSignedUrl(
                                            path = fotoPath,
                                            expiresIn = 1.hours
                                        )
                                }
                                Log.d("DetalleListaView", "URL firmada generada (path relativo): $signedUrlPath")
                                
                                // Construir URL completa: el path relativo necesita la base URL de Supabase
                                val supabaseUrl = com.example.attendance_control_app.BuildConfig.SUPABASE_URL
                                val fullUrl = if (signedUrlPath.startsWith("http://") || signedUrlPath.startsWith("https://")) {
                                    signedUrlPath
                                } else {
                                    // Construir URL completa: {BASE_URL}/storage/v1/{signedPath}
                                    "$supabaseUrl/storage/v1/$signedUrlPath"
                                }
                                Log.d("DetalleListaView", "URL completa construida: $fullUrl")
                                fullUrl
                            } catch (e: Exception) {
                                Log.e("DetalleListaView", "Error al generar URL firmada: ${e.message}", e)
                                e.printStackTrace()
                                throw e
                            }
                        }
                        
                        Log.d("DetalleListaView", "URL final para cargar imagen: $fotoUrl")
                        
                        // Cargar imagen desde URL usando Coil
                        imgFotoJustificacion.load(fotoUrl) {
                            crossfade(true)
                            placeholder(android.R.drawable.ic_menu_gallery)
                            error(android.R.drawable.stat_notify_error)
                            transformations(RoundedCornersTransformation(16f))
                            listener(
                                onSuccess = { _, _ ->
                                    Log.d("DetalleListaView", "Imagen cargada exitosamente desde: $fotoUrl")
                                },
                                onError = { _, result ->
                                    Log.e("DetalleListaView", "Error al cargar imagen con Coil: ${result.throwable.message}")
                                    Log.e("DetalleListaView", "URL que falló: $fotoUrl")
                                    result.throwable.printStackTrace()
                                }
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DetalleListaView", "Error al generar/cargar imagen: ${e.message}", e)
                        e.printStackTrace()
                        // Mostrar error en la imagen
                        imgFotoJustificacion.setImageResource(android.R.drawable.stat_notify_error)
                        Toast.makeText(
                            this@DetalleListaView,
                            "Error al cargar la imagen: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    
                    imgFotoJustificacion.contentDescription = "Foto de justificación del estudiante"
                } else {
                    lblNombreEstudiante.text = "Estudiante: ${estudianteAsistencia.estudiante.id}"
                    lblFechaJustificacion.text = "Fecha: No disponible"
                    txtDescripcionJustificacion.text = "No se encontró la justificación en la base de datos."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                lblNombreEstudiante.text = "Estudiante: ${estudianteAsistencia.estudiante.id}"
                txtDescripcionJustificacion.text = "Error al cargar la justificación: ${e.message}"
            }
        }

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this).setView(dialogView).create()

        // Listener para cambiar estado a "presente"
        btnCambiarPresente.setOnClickListener {
            cambiarEstadoAsistencia(estudianteAsistencia, "presente", dialog)
        }

        // Listener para cambiar estado a "ausente"
        btnCambiarAusente.setOnClickListener {
            cambiarEstadoAsistencia(estudianteAsistencia, "ausente", dialog)
        }

        btnCerrar.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
    
    /**
     * Cambia el estado de asistencia de un estudiante
     */
    private fun cambiarEstadoAsistencia(
            estudianteAsistencia: EstudiantesAsistenciaAdapter.EstudianteAsistencia,
            nuevoEstado: String,
            dialog: androidx.appcompat.app.AlertDialog
    ) {
        lifecycleScope.launch {
            try {
                // Obtener el detalle actual
                val detalleActual = estudianteAsistencia.detalle
                
                // Verificar que tenga ID
                if (detalleActual.id == null) {
                    Toast.makeText(
                        this@DetalleListaView,
                        "Error: No se puede cambiar el estado sin un ID válido",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                
                // Crear detalle actualizado con el nuevo estado
                val detalleActualizado = detalleActual.copy(estadoAsistencia = nuevoEstado)
                
                // Actualizar en la base de datos
                val asistenciaDAO = com.example.attendance_control_app.model.data.AsistenciaDAOFuncional()
                val exitoso = asistenciaDAO.actualizarDetalleLista(detalleActualizado)
                
                if (exitoso) {
                    // Actualizar contador de asistencia de la lista
                    asistenciaDAO.actualizarContadorAsistencia(detalleActual.listaAsistenciaId)
                    
                    // Mostrar mensaje de éxito
                    runOnUiThread {
                        val estadoTexto = when (nuevoEstado) {
                            "presente" -> "Presente"
                            "ausente" -> "Ausente"
                            else -> nuevoEstado
                        }
                        Toast.makeText(
                            this@DetalleListaView,
                            "Estado cambiado a: $estadoTexto",
                            Toast.LENGTH_SHORT
                        ).show()
                        
                        // Cerrar el diálogo
                        dialog.dismiss()
                        
                        // Recargar la lista de estudiantes para reflejar los cambios
                        cargarEstudiantes()
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(
                            this@DetalleListaView,
                            "Error al actualizar el estado de asistencia",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("DetalleListaActivity", "Error al cambiar estado", e)
                runOnUiThread {
                    Toast.makeText(
                        this@DetalleListaView,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    /** Inicia la animación del indicador de tiempo real */
    private fun iniciarAnimacionIndicador() {
        val animator = ObjectAnimator.ofFloat(indicadorTiempoReal, "alpha", 1f, 0.3f)
        animator.duration = 1000
        animator.repeatCount = ObjectAnimator.INFINITE
        animator.repeatMode = ObjectAnimator.REVERSE
        animator.start()
    }

    /** Carga los datos de la lista */
    private fun cargarDatos() {
        Log.d("DetalleListaActivity", "Cargando datos de la lista")

        listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
            runOnUiThread {
                if (lista != null) {
                    actualizarInformacionLista(lista)
                    cargarEstudiantes()
                } else {
                    Log.e("DetalleListaActivity", "Error al cargar datos de la lista")
                    Toast.makeText(
                                    this,
                                    "Error al cargar los datos de la lista",
                                    Toast.LENGTH_SHORT
                            )
                            .show()
                    finish()
                }
            }
        }
    }

    /** Actualiza la información de la lista en la interfaz */
    private fun actualizarInformacionLista(
            lista: com.example.attendance_control_app.model.entities.ListaAsistencia
    ) {
        // Actualizar información básica
        lblInfoFecha.text = "Fecha: ${lista.fecha}"
        lblInfoHorario.text = "Horario: ${lista.horaInicio} - ${lista.horaFin}"

        // Actualizar estado
        lblEstado.text =
                when (lista.estado) {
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
                                lblInfoMateria.text =
                                        "Materia: ${materia.sigla} - ${materia.nombre}"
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

    /** Carga la lista de estudiantes */
    private fun cargarEstudiantes() {
        Log.d("DetalleListaActivity", "Cargando estudiantes")

        listaAsistenciaController.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
            runOnUiThread {
                if (estudiantes != null) {
                    adapter.actualizarEstudiantes(estudiantes)
                    
                    // Contar solo estudiantes que realmente asistieron (presente o tarde)
                    val totalPresentes = estudiantes.count { it.detalle.estaPresente() }
                    actualizarEstadisticas(totalPresentes)
                    
                    Log.d("DetalleListaActivity", "Estudiantes totales: ${estudiantes.size}, Presentes: $totalPresentes")
                } else {
                    Log.e("DetalleListaActivity", "Error al cargar estudiantes")
                    // No mostrar error para evitar spam en modo tiempo real
                }
            }
        }

        // Obtener total de estudiantes del sistema (grupo no importa ahora)
        listaAsistenciaController.obtenerListaPorId(listaId) { lista ->
            if (lista != null) {
                listaAsistenciaController.obtenerTotalEstudiantesGrupo(lista.grupoId) { total ->
                    runOnUiThread { lblTotalEstudiantes.text = total.toString() }
                }
            }
        }
    }

    /** Actualiza las estadísticas mostradas */
    private fun actualizarEstadisticas(totalPresentes: Int) {
        lblTotalPresentes.text = totalPresentes.toString()
    }

    /** Inicia la actualización automática en tiempo real */
    private fun iniciarActualizacionTiempoReal() {
        actualizacionRunnable =
                object : Runnable {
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

    /** Detiene la actualización automática */
    private fun detenerActualizacionTiempoReal() {
        actualizacionRunnable?.let { runnable -> handler.removeCallbacks(runnable) }
        modoTiempoReal = false
    }

    /**
     * Abre la actividad para exportar la lista de asistencia.
     * Pasa el ID de la lista actual a la nueva actividad.
     */
    private fun abrirExportarAsistencia() {
        Log.d("DetalleListaActivity", "Abriendo exportación para lista $listaId")
        val intent = Intent(this, ExportarAsistenciaView::class.java)
        intent.putExtra(ExportarAsistenciaView.EXTRA_LISTA_ID, listaId)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        detenerActualizacionTiempoReal()
        Log.d("DetalleListaActivity", "Actividad destruida")
    }
}
