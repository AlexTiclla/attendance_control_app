package com.example.attendance_control_app.model.services

import android.util.Log
import com.example.attendance_control_app.model.entities.*
import com.example.attendance_control_app.util.SharedPreferencesHelper
import com.example.attendance_control_app.view.adapters.EstudiantesAsistenciaAdapter
import com.example.attendance_control_app.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Servicio para el manejo de listas de asistencia
 * Implementa la lógica de negocio relacionada con la gestión de asistencias
 */
class ListaAsistenciaServiceModel {
    
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val supabase = SupabaseClient.client
    
    fun inicializar(preferencesHelper: SharedPreferencesHelper) {
        sharedPreferencesHelper = preferencesHelper
    }
    
    /**
     * Obtiene los grupos asignados a un docente específico
     */
    fun obtenerGruposPorDocente(docenteId: Long, callback: (List<Grupo>?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo grupos para docente ID: $docenteId")
                
                // Consultar grupos reales de Supabase
                val grupos = supabase.postgrest["grupo"]
                    .select()
                    .decodeList<Grupo>()
                    .filter { it.docenteId == docenteId }
                
                Log.d("ListaAsistenciaService", "Grupos encontrados: ${grupos.size}")
                
                withContext(Dispatchers.Main) {
                    callback(grupos)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener grupos: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene información de una materia por su ID
     */
    fun obtenerMateriaPorId(materiaId: Long, callback: (Materia?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo materia ID: $materiaId")
                
                // Consultar materia real de Supabase
                val materias = supabase.postgrest["materia"]
                    .select()
                    .decodeList<Materia>()
                
                val materia = materias.firstOrNull { it.id == materiaId }
                Log.d("ListaAsistenciaService", "Materia encontrada: ${materia?.nombre}")
                
                withContext(Dispatchers.Main) {
                    callback(materia)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener materia: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Crea una nueva lista de asistencia
     */
    fun crearListaAsistencia(grupo: Grupo, callback: (ListaAsistencia?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Creando lista para grupo: ${grupo.nombre}")
                
                // Generar datos para la nueva lista
                val fechaActual = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val codigoAsistencia = generarCodigoAsistencia()
                
                // Generar URL del QR que contenga JSON con información de la lista
                val urlQr = generarUrlQR(grupo.id!!, fechaActual)
                
                // Crear objeto serializable para insertar
                val nuevaLista = ListaAsistencia(
                    fecha = fechaActual,
                    horaInicio = grupo.horaInicio,
                    horaFin = grupo.horaFin,
                    cantidadAsistencia = 0,
                    urlQr = urlQr,
                    grupoId = grupo.id!!,
                    codigoAsistencia = codigoAsistencia,
                    estado = EstadoLista.PROGRESO
                )
                
                // Insertar en Supabase
                val listaInsertada = supabase.postgrest["lista_asistencia"]
                    .insert(nuevaLista)
                    .decodeSingle<ListaAsistencia>()
                
                Log.d("ListaAsistenciaService", "Lista creada con ID: ${listaInsertada.id}")
                
                // Actualizar la URL del QR con el ID real de la lista insertada
                val urlQrFinal = generarUrlQRFinal(listaInsertada.id!!, fechaActual, grupo.id!!)
                val listaActualizada = supabase.postgrest["lista_asistencia"]
                    .update(mapOf("url_qr" to urlQrFinal)) {
                        filter("id", FilterOperator.EQ, listaInsertada.id)
                    }
                
                Log.d("ListaAsistenciaService", "URL QR actualizada para lista: ${listaInsertada.id}")
                
                // Crear la lista final con la URL correcta
                val listaFinal = listaInsertada.copy(urlQr = urlQrFinal)
                
                withContext(Dispatchers.Main) {
                    callback(listaFinal)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al crear lista: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene una lista de asistencia por su ID
     */
    fun obtenerListaPorId(listaId: Long, callback: (ListaAsistencia?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo lista ID: $listaId")
                
                // Consultar lista real de Supabase
                val listas = supabase.postgrest["lista_asistencia"]
                    .select()
                    .decodeList<ListaAsistencia>()
                
                val lista = listas.firstOrNull { it.id == listaId }
                Log.d("ListaAsistenciaService", "Lista encontrada: ${lista != null}")
                
                withContext(Dispatchers.Main) {
                    callback(lista)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener lista: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene información de un grupo por su ID
     */
    fun obtenerGrupoPorId(grupoId: Long, callback: (Grupo?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo grupo ID: $grupoId")
                
                // Consultar grupo real de Supabase
                val grupos = supabase.postgrest["grupo"]
                    .select()
                    .decodeList<Grupo>()
                
                val grupo = grupos.firstOrNull { it.id == grupoId }
                Log.d("ListaAsistenciaService", "Grupo encontrado: ${grupo?.nombre}")
                
                withContext(Dispatchers.Main) {
                    callback(grupo)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener grupo: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene el contador de asistencias de una lista
     */
    fun obtenerContadorAsistencias(listaId: Long, callback: (Int) -> Unit) {
        scope.launch {
            try {
                // Contar asistencias reales de Supabase
                val detalles = supabase.postgrest["detalle_lista"]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.listaAsistenciaId == listaId && it.presente }
                
                val contador = detalles.size
                Log.d("ListaAsistenciaService", "Contador de asistencias: $contador")
                
                withContext(Dispatchers.Main) {
                    callback(contador)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener contador: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(0)
                }
            }
        }
    }
    
    /**
     * Finaliza una lista de asistencia
     */
    fun finalizarLista(listaId: Long, callback: (Boolean) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Finalizando lista ID: $listaId")
                
                // Actualizar estado en Supabase
                supabase.postgrest["lista_asistencia"]
                    .update(mapOf("estado" to "finalizado")) {
                        filter("id", FilterOperator.EQ, listaId)
                    }
                
                Log.d("ListaAsistenciaService", "Lista finalizada exitosamente")
                
                withContext(Dispatchers.Main) {
                    callback(true)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al finalizar lista: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(false)
                }
            }
        }
    }
    
    /**
     * Obtiene los estudiantes que asistieron a una lista específica
     */
    fun obtenerEstudiantesAsistencia(listaId: Long, callback: (List<EstudiantesAsistenciaAdapter.EstudianteAsistencia>?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo estudiantes para lista: $listaId")
                
                // Obtener detalles de asistencia reales
                val detalles = supabase.postgrest["detalle_lista"]
                    .select()
                    .decodeList<DetalleLista>()
                    .filter { it.listaAsistenciaId == listaId && it.presente }
                
                // Obtener información de estudiantes para cada detalle
                val todosEstudiantes = supabase.postgrest["estudiante"]
                    .select()
                    .decodeList<Estudiante>()
                
                val estudiantes = detalles.mapNotNull { detalle ->
                    val estudiante = todosEstudiantes.firstOrNull { it.id == detalle.estudianteId }
                    if (estudiante != null) {
                        EstudiantesAsistenciaAdapter.EstudianteAsistencia(
                            estudiante = estudiante,
                            detalle = detalle
                        )
                    } else null
                }
                
                Log.d("ListaAsistenciaService", "Estudiantes encontrados: ${estudiantes.size}")
                
                withContext(Dispatchers.Main) {
                    callback(estudiantes)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener estudiantes: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene el total de estudiantes de un grupo
     */
    fun obtenerTotalEstudiantesGrupo(grupoId: Long, callback: (Int) -> Unit) {
        scope.launch {
            try {
                // Simulación de total de estudiantes por grupo
                val total = when (grupoId) {
                    1L -> 30
                    2L -> 25
                    3L -> 28
                    else -> 20
                }
                
                withContext(Dispatchers.Main) {
                    callback(total)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener total estudiantes: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(0)
                }
            }
        }
    }
    
    /**
     * Obtiene el historial de listas de asistencia de un docente
     */
    fun obtenerHistorialListas(docenteId: Long, callback: (List<ListaAsistencia>?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo historial para docente: $docenteId")
                
                // Obtener grupos del docente primero
                val grupos = supabase.postgrest["grupo"]
                    .select()
                    .decodeList<Grupo>()
                    .filter { it.docenteId == docenteId }
                
                val grupoIds = grupos.map { it.id!! }
                
                // Obtener listas de asistencia de esos grupos
                val todasLasListas = supabase.postgrest["lista_asistencia"]
                    .select()
                    .decodeList<ListaAsistencia>()
                
                val listas = todasLasListas.filter { it.grupoId in grupoIds }
                Log.d("ListaAsistenciaService", "Historial encontrado: ${listas.size} listas")
                
                withContext(Dispatchers.Main) {
                    callback(listas)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener historial: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    /**
     * Obtiene información de un docente por su ID
     */
    fun obtenerDocentePorId(docenteId: Long, callback: (Docente?) -> Unit) {
        scope.launch {
            try {
                Log.d("ListaAsistenciaService", "Obteniendo docente ID: $docenteId")
                
                // Consultar docente real de Supabase
                val docentes = supabase.postgrest["docente"]
                    .select()
                    .decodeList<Docente>()
                
                val docente = docentes.firstOrNull { it.id == docenteId }
                Log.d("ListaAsistenciaService", "Docente encontrado: ${docente != null}")
                
                withContext(Dispatchers.Main) {
                    callback(docente)
                }
                
            } catch (e: Exception) {
                Log.e("ListaAsistenciaService", "Error al obtener docente: ${e.message}")
                withContext(Dispatchers.Main) {
                    callback(null)
                }
            }
        }
    }
    
    
    /**
     * Genera un código de asistencia único
     */
    private fun generarCodigoAsistencia(): String {
        val caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6)
            .map { caracteres.random() }
            .joinToString("")
    }
    
    /**
     * Genera la URL para el QR que será creada después de insertar la lista
     */
    private fun generarUrlQR(grupoId: Long, fecha: String): String {
        // Generar un placeholder que será reemplazado después con el ID real de la lista
        return "PLACEHOLDER_LISTA_ID_$grupoId"
    }
    
    /**
     * Genera la URL final del QR con el ID real de la lista
     */
    private fun generarUrlQRFinal(listaId: Long, fecha: String, grupoId: Long): String {
        // Generar contenido JSON para el QR
        val jsonString = """
            {
                "lista_id": $listaId,
                "fecha": "$fecha",
                "grupo_id": $grupoId,
                "timestamp": ${System.currentTimeMillis()}
            }
        """.trimIndent()
        
        return "ATTENDANCE_$jsonString"
    }
    
    /**
     * Limpia los recursos del servicio
     */
    fun limpiar() {
        scope.cancel()
    }
}
