package com.example.attendance_control_app.controller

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
    private val AuthService = AuthService()
    private val ListaAsistenciaService = ListaAsistenciaService()
    private val sharedPreferencesHelper: SharedPreferencesHelper
    
    // Constructor para las diferentes vistas
    constructor(vistaParam: NuevaListaAsistenciaView) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: QRAsistenciaView) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: DetalleListaView) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    constructor(vistaParam: HistorialAsistenciaView) {
        vista = vistaParam
        sharedPreferencesHelper = SharedPreferencesHelper(vistaParam)
        inicializar()
    }
    
    private fun inicializar() {
        AuthService.inicializar(sharedPreferencesHelper)
        ListaAsistenciaService.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Valida si el usuario actual es un docente con sesión válida
     */
    fun validarSesionDocente(): Boolean {
        return try {
            if (!AuthService.estaLogueado()) return false
            
            val tipoUsuario = AuthService.obtenerTipoUsuario()
            if (tipoUsuario != "DOCENTE") {
                return false
            }
            
            val userId = AuthService.obtenerUsuarioId()
            val tipoUsuarioId = AuthService.obtenerIdTipoUsuario()
            
            if (userId == -1L || tipoUsuarioId == -1L) {
                AuthService.invalidarSesion()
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
    fun obtenerNombreUsuarioActual(): String? = AuthService.obtenerNombreUsuario()
    
    /**
     * Obtiene los grupos asignados al docente actual
     */
    fun obtenerGruposDocente(callback: (List<Grupo>?) -> Unit) {
        
        val docenteId = AuthService.obtenerIdTipoUsuario()
        if (docenteId == -1L) {
            callback(null)
            return
        }
        
        ListaAsistenciaService.obtenerGruposPorDocente(docenteId) { grupos ->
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
        ListaAsistenciaService.obtenerMateriaPorId(materiaId) { materia ->
            if (materia != null) {
                callback(materia)
            } else {
                callback(null)
            }
        }
    }
    
    /**
     * Crea una nueva lista de asistencia con horarios dinámicos
     */
    fun crearListaAsistencia(grupo: Grupo, horaInicio: String, horaFin: String, callback: (ListaAsistencia?) -> Unit) {
        
        ListaAsistenciaService.crearListaAsistencia(grupo, horaInicio, horaFin) { lista ->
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
        
        ListaAsistenciaService.obtenerListaPorId(listaId) { lista ->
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
        ListaAsistenciaService.obtenerGrupoPorId(grupoId) { grupo ->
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
        ListaAsistenciaService.obtenerContadorAsistencias(listaId) { contador ->
            callback(contador)
        }
    }
    
    /**
     * Finaliza una lista de asistencia
     */
    fun finalizarLista(listaId: Long, callback: (Boolean) -> Unit) {
        
        ListaAsistenciaService.finalizarLista(listaId) { exito ->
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
        
        ListaAsistenciaService.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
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
        ListaAsistenciaService.obtenerTotalEstudiantesGrupo(grupoId) { total ->

            callback(total)
        }
    }
    
    /**
     * Obtiene el historial de listas de asistencia del docente
     */
    fun obtenerHistorialListas(callback: (List<ListaAsistencia>?) -> Unit) {
        
        val docenteId = AuthService.obtenerIdTipoUsuario()
        if (docenteId == -1L) {

            callback(null)
            return
        }
        
        ListaAsistenciaService.obtenerHistorialListas(docenteId) { listas ->
            if (listas != null) {
                callback(listas)
            } else {
                callback(null)
            }
        }
    }
}
