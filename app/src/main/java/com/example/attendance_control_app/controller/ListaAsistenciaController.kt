package com.example.attendance_control_app.controller

import com.example.attendance_control_app.model.entities.*
import com.example.attendance_control_app.model.services.AuthServiceModel
import com.example.attendance_control_app.model.services.ListaAsistenciaServiceModel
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
    private val authServiceModel = AuthServiceModel()
    private val listaAsistenciaServiceModel = ListaAsistenciaServiceModel()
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
        authServiceModel.inicializar(sharedPreferencesHelper)
        listaAsistenciaServiceModel.inicializar(sharedPreferencesHelper)
    }
    
    /**
     * Valida si el usuario actual es un docente con sesión válida
     */
    fun validarSesionDocente(): Boolean {
        return try {
            if (!authServiceModel.estaLogueado()) return false
            
            val tipoUsuario = authServiceModel.obtenerTipoUsuario()
            if (tipoUsuario != "DOCENTE") {
                return false
            }
            
            val userId = authServiceModel.obtenerUsuarioId()
            val tipoUsuarioId = authServiceModel.obtenerIdTipoUsuario()
            
            if (userId == -1L || tipoUsuarioId == -1L) {
                authServiceModel.invalidarSesion()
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
    fun obtenerNombreUsuarioActual(): String? = authServiceModel.obtenerNombreUsuario()
    
    /**
     * Obtiene los grupos asignados al docente actual
     */
    fun obtenerGruposDocente(callback: (List<Grupo>?) -> Unit) {
        
        val docenteId = authServiceModel.obtenerIdTipoUsuario()
        if (docenteId == -1L) {
            callback(null)
            return
        }
        
        listaAsistenciaServiceModel.obtenerGruposPorDocente(docenteId) { grupos ->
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
        listaAsistenciaServiceModel.obtenerMateriaPorId(materiaId) { materia ->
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
        
        listaAsistenciaServiceModel.crearListaAsistencia(grupo) { lista ->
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
        
        listaAsistenciaServiceModel.obtenerListaPorId(listaId) { lista ->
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
        listaAsistenciaServiceModel.obtenerGrupoPorId(grupoId) { grupo ->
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
        listaAsistenciaServiceModel.obtenerContadorAsistencias(listaId) { contador ->
            callback(contador)
        }
    }
    
    /**
     * Finaliza una lista de asistencia
     */
    fun finalizarLista(listaId: Long, callback: (Boolean) -> Unit) {
        
        listaAsistenciaServiceModel.finalizarLista(listaId) { exito ->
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
        
        listaAsistenciaServiceModel.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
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
        listaAsistenciaServiceModel.obtenerTotalEstudiantesGrupo(grupoId) { total ->

            callback(total)
        }
    }
    
    /**
     * Obtiene el historial de listas de asistencia del docente
     */
    fun obtenerHistorialListas(callback: (List<ListaAsistencia>?) -> Unit) {
        
        val docenteId = authServiceModel.obtenerIdTipoUsuario()
        if (docenteId == -1L) {

            callback(null)
            return
        }
        
        listaAsistenciaServiceModel.obtenerHistorialListas(docenteId) { listas ->
            if (listas != null) {
                callback(listas)
            } else {
                callback(null)
            }
        }
    }
}
