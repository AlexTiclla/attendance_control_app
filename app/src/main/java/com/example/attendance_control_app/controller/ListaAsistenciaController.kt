package com.example.attendance_control_app.controller

import android.util.Log
import com.example.attendance_control_app.model.entities.*
import com.example.attendance_control_app.model.services.AuthService
import com.example.attendance_control_app.model.services.ListaAsistenciaService
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.teacher.*
import com.example.attendance_control_app.view.adapters.EstudiantesAsistenciaAdapter

/**
 * Controlador para las funcionalidades de lista de asistencia siguiendo el patrón MVC
 */
class ListaAsistenciaController {
    
    // === VISTA (View) ===
    // La vista con la que interactúa este controlador (puede ser cualquiera de las vistas de docente)
    private val vista: Any
    
    // === MODELO (Model) ===
    // Los servicios que representan el modelo de datos y lógica de negocio
    private val authService = AuthService()
    private val listaAsistenciaService = ListaAsistenciaService()
    private val sharedPreferencesHelper: SharedPreferencesHelper
    
    // Constructor para las diferentes vistas
    constructor(vistaParam: NuevaListaAsistenciaActivity) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: VistaQRAsistenciaActivity) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: DetalleListaActivity) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: HistorialAsistenciaActivity) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    private fun inicializar() {
        authService.inicializar(sharedPreferencesHelper)
        listaAsistenciaService.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Valida si el usuario actual es un docente con sesión válida
     */
    fun validarSesionDocente(): Boolean {
        return try {
            if (!authService.estaLogueado()) return false
            
            val tipoUsuario = authService.obtenerTipoUsuario()
            if (tipoUsuario != "DOCENTE") {
                return false
            }
            
            val userId = authService.obtenerUsuarioId()
            val tipoUsuarioId = authService.obtenerIdTipoUsuario()
            
            if (userId == -1L || tipoUsuarioId == -1L) {
                authService.invalidarSesion()
                return false
            }
            
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Obtiene el nombre del usuario actual
     */
    fun obtenerNombreUsuarioActual(): String? = authService.obtenerNombreUsuario()
    
    /**
     * Obtiene los grupos asignados al docente actual
     */
    fun obtenerGruposDocente(callback: (List<Grupo>?) -> Unit) {
        
        val docenteId = authService.obtenerIdTipoUsuario()
        if (docenteId == -1L) {
            callback(null)
            return
        }
        
        listaAsistenciaService.obtenerGruposPorDocente(docenteId) { grupos ->
            if (grupos != null) {
                callback(grupos)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Obtiene información de una materia por su ID
     */
    fun obtenerMateriaPorId(materiaId: Long, callback: (Materia?) -> Unit) {
        listaAsistenciaService.obtenerMateriaPorId(materiaId) { materia ->
            if (materia != null) {
                callback(materia)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Crea una nueva lista de asistencia
     */
    fun crearListaAsistencia(grupo: Grupo, callback: (ListaAsistencia?) -> Unit) {
        
        listaAsistenciaService.crearListaAsistencia(grupo) { lista ->
            if (lista != null) {
                callback(lista)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Obtiene una lista de asistencia por su ID
     */
    fun obtenerListaPorId(listaId: Long, callback: (ListaAsistencia?) -> Unit) {
        
        listaAsistenciaService.obtenerListaPorId(listaId) { lista ->
            if (lista != null) {
                callback(lista)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Obtiene información de un grupo por su ID
     */
    fun obtenerGrupoPorId(grupoId: Long, callback: (Grupo?) -> Unit) {
        listaAsistenciaService.obtenerGrupoPorId(grupoId) { grupo ->
            if (grupo != null) {
                callback(grupo)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Obtiene el contador de asistencias de una lista
     */
    fun obtenerContadorAsistencias(listaId: Long, callback: (Int) -> Unit) {
        listaAsistenciaService.obtenerContadorAsistencias(listaId) { contador ->
            callback(contador)
        }
    }
    
    /**
     * Finaliza una lista de asistencia
     */
    fun finalizarLista(listaId: Long, callback: (Boolean) -> Unit) {
        
        listaAsistenciaService.finalizarLista(listaId) { exito ->
            if (exito) {
                callback(true)
            } else {
                callback(false)
            }
        }
    }
    
    /**
     * Obtiene los estudiantes que asistieron a una lista específica
     */
    fun obtenerEstudiantesAsistencia(listaId: Long, callback: (List<EstudiantesAsistenciaAdapter.EstudianteAsistencia>?) -> Unit) {
        
        listaAsistenciaService.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
            if (estudiantes != null) {

                callback(estudiantes)
            } else {

                callback(null)
            }
        }
    }
    
    /**
     * Obtiene el total de estudiantes de un grupo
     */
    fun obtenerTotalEstudiantesGrupo(grupoId: Long, callback: (Int) -> Unit) {
        listaAsistenciaService.obtenerTotalEstudiantesGrupo(grupoId) { total ->

            callback(total)
        }
    }
    
    /**
     * Obtiene el historial de listas de asistencia del docente
     */
    fun obtenerHistorialListas(callback: (List<ListaAsistencia>?) -> Unit) {
        
        val docenteId = authService.obtenerIdTipoUsuario()
        if (docenteId == -1L) {

            callback(null)
            return
        }
        
        listaAsistenciaService.obtenerHistorialListas(docenteId) { listas ->
            if (listas != null) {
                callback(listas)
            } else {
                callback(null)
            }
        }
    }
}
