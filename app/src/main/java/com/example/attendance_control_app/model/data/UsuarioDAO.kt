package com.example.attendance_control_app.model.data

import android.util.Log
import com.example.attendance_control_app.model.entities.Usuario
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.entities.Docente
import com.example.attendance_control_app.network.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.jan.supabase.postgrest.query.FilterOperator


/**
 * DAO para el manejo de datos de usuarios en Supabase
 * Implementa las operaciones de acceso a datos siguiendo el patrón MVC
 */

class UsuarioDAO {
    
    private val supabase = SupabaseClient.client
    
    /**
     * Busca un usuario por su nombre de usuario (registro para estudiantes, codigo_docente para docentes)
     * @param nombreUsuario El nombre de usuario a buscar
     * @return Usuario si se encuentra, null en caso contrario
     */
    suspend fun buscarUsuario(nombreUsuario: String): Usuario? {
        return withContext(Dispatchers.IO) {
            try {
                // Primero buscar como estudiante
                val estudiante = buscarEstudiantePorRegistro(nombreUsuario)
                if (estudiante != null) {
                    return@withContext buscarUsuarioPorId(estudiante.usuarioId)
                }
                
                // Si no es estudiante, buscar como docente
                val docente = buscarDocentePorCodigo(nombreUsuario)
                if (docente != null) {
                    return@withContext buscarUsuarioPorId(docente.usuarioId)
                }
                
                null
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al buscar usuario: ${e.message}")
                null
            }
        }
    }
    
    /**
     * Busca un usuario por su ID
     * @param id El ID del usuario
     * @return Usuario si se encuentra, null en caso contrario
     */
    suspend fun buscarUsuarioPorId(id: Long): Usuario? {
        return withContext(Dispatchers.IO) {
            try {
                // Obtener todos los usuarios y filtrar manualmente
                val usuarios = supabase.postgrest["usuario"]
                    .select()
                    .decodeList<Usuario>()
                
                val usuario = usuarios.firstOrNull { it.id == id }
                Log.d("UsuarioDAO", "Usuario encontrado por ID $id: ${usuario?.nombre}")
                usuario
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al buscar usuario por ID: ${e.message}")
                null
            }
        }
    }
    
    /**
     * Busca un usuario por su correo electrónico
     * @param correo El correo electrónico del usuario
     * @return Usuario si se encuentra, null en caso contrario
     */
    suspend fun buscarUsuarioPorCorreo(correo: String): Usuario? {
        return withContext(Dispatchers.IO) {
            try {
                // Obtener todos los usuarios y filtrar manualmente
                val usuarios = supabase.postgrest["usuario"]
                    .select()
                    .decodeList<Usuario>()
                
                val usuario = usuarios.firstOrNull { it.correo == correo }
                Log.d("UsuarioDAO", "Usuario encontrado por correo $correo: ${usuario?.nombre}")
                usuario
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al buscar usuario por correo: ${e.message}")
                null
            }
        }
    }
    
    /**
     * Busca un estudiante por su número de registro
     * @param registro El número de registro del estudiante
     * @return Estudiante si se encuentra, null en caso contrario
     */
    suspend fun buscarEstudiantePorRegistro(registro: String): Estudiante? {
        return withContext(Dispatchers.IO) {
            try {
                // Obtener todos los estudiantes y filtrar manualmente
                val estudiantes = supabase.postgrest["estudiante"]
                    .select()
                    .decodeList<Estudiante>()
                
                val estudiante = estudiantes.firstOrNull { it.registro == registro }
                Log.d("UsuarioDAO", "Estudiante encontrado por registro $registro: ${estudiante?.id}")
                estudiante
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al buscar estudiante por registro: ${e.message}")
                null
            }
        }
    }
    
    /**
     * Busca un docente por su código de docente
     * @param codigoDocente El código del docente
     * @return Docente si se encuentra, null en caso contrario
     */
    suspend fun buscarDocentePorCodigo(codigoDocente: String): Docente? {
        return withContext(Dispatchers.IO) {
            try {
                // Obtener todos los docentes y filtrar manualmente
                val docentes = supabase.postgrest["docente"]
                    .select()
                    .decodeList<Docente>()
                
                val docente = docentes.firstOrNull { it.codigoDocente == codigoDocente }
                Log.d("UsuarioDAO", "Docente encontrado por código $codigoDocente: ${docente?.id}")
                docente
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al buscar docente por código: ${e.message}")
                null
            }
        }
    }
    
    /**
     * Actualiza los datos de un usuario
     * @param id El ID del usuario a actualizar
     * @param nuevosDatos Mapa con los nuevos datos del usuario (solo valores serializables)
     * @return Número de filas afectadas
     */
    suspend fun actualizarUsuario(id: Long, nuevosDatos: Map<String, String?>): Int {
        return withContext(Dispatchers.IO) {
            try {
                // Filtrar valores nulos y vacíos para evitar problemas de serialización
                val datosFiltrados = nuevosDatos.filterValues { it != null && it.isNotBlank() }
                
                if (datosFiltrados.isEmpty()) {
                    Log.w("UsuarioDAO", "No hay datos válidos para actualizar")
                    return@withContext 0
                }
                
                // Usar update con filtro WHERE por ID
                supabase.postgrest["usuario"]
                .update(datosFiltrados) {
                    filter(column = "id", operator = FilterOperator.EQ, value = id)
                }
                
                Log.d("UsuarioDAO", "Usuario $id actualizado exitosamente con datos: $datosFiltrados")
                1 // Supabase no retorna el número de filas afectadas directamente
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al actualizar usuario: ${e.message}")
                0
            }
        }
    }
    
    /**
     * Obtiene el tipo de usuario (ESTUDIANTE o DOCENTE) basado en el nombre de usuario
     * @param nombreUsuario El nombre de usuario a verificar
     * @return Pair con el tipo de usuario y el ID del tipo específico (estudiante_id o docente_id)
     */
    suspend fun obtenerTipoUsuario(nombreUsuario: String): Pair<String?, Long?> {
        return withContext(Dispatchers.IO) {
            try {
                // Verificar si es estudiante
                val estudiante = buscarEstudiantePorRegistro(nombreUsuario)
                if (estudiante != null) {
                    return@withContext Pair("ESTUDIANTE", estudiante.id)
                }
                
                // Verificar si es docente
                val docente = buscarDocentePorCodigo(nombreUsuario)
                if (docente != null) {
                    return@withContext Pair("DOCENTE", docente.id)
                }
                
                Pair(null, null)
            } catch (e: Exception) {
                Log.e("UsuarioDAO", "Error al obtener tipo de usuario: ${e.message}")
                Pair(null, null)
            }
        }
    }
}