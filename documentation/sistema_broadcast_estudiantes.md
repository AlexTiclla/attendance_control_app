# Sistema Broadcast de Asistencia - Todos los Estudiantes Participan

## Modelo del Sistema

### Concepto Principal

El sistema está diseñado de manera simple para un **único docente** que controla la asistencia de **todos los estudiantes registrados** en el sistema.

### Características del Modelo

1. **Un solo docente**: El sistema está diseñado para ser usado por un único docente
2. **Estudiantes globales**: Todos los estudiantes registrados en la tabla `estudiante` pertenecen al docente
3. **Sin relación estudiante-grupo**: Los estudiantes no están vinculados a grupos específicos
4. **Sistema broadcast**: Cuando se crea una lista de asistencia, **TODOS** los estudiantes del sistema participan automáticamente

## Flujo de Asistencia

### 1. Creación de Lista de Asistencia

```
Docente crea lista → Broadcast a TODOS los estudiantes registrados
```

Cuando el docente crea una lista de asistencia:
- Todos los estudiantes del sistema son participantes automáticos
- No se crean registros en `detalle_lista` al inicio
- Los registros se crean solo cuando los estudiantes interactúan

### 2. Interacción del Estudiante

Un estudiante puede:

#### Opción A: Marcar Asistencia
- **Por QR**: Escanea el código QR de la lista
- **Por Código Manual**: Ingresa el código de 6 dígitos

Resultado:
- Se crea registro en `detalle_lista`
- Estado: "presente" o "tarde" (según hora de llegada)

#### Opción B: Justificar Ausencia/Tardanza
- Sube foto de justificación
- Proporciona descripción del motivo
- Se crea registro en `justificacion`
- Se crea/actualiza registro en `detalle_lista` con estado "justificado"

#### Opción C: No Interactuar
- No marca asistencia
- No justifica
- No tiene registro en `detalle_lista`

### 3. Finalización de Lista

Cuando el docente finaliza la lista:
- Estudiantes con registro → mantienen su estado actual
- Estudiantes sin registro → se consideran **ausentes**

## Visualización en Detalle de Asistencia

### Comportamiento Actual

Cuando el docente abre el **Detalle de Asistencia** (historial o tiempo real), el sistema:

1. **Obtiene TODOS los estudiantes del sistema** (tabla `estudiante`)
2. **Obtiene registros de la lista** (tabla `detalle_lista` para esa lista específica)
3. **Combina ambos conjuntos**:
   - Si estudiante tiene registro → muestra su estado real
   - Si estudiante NO tiene registro → muestra como "ausente"

### Resultado Visual

El docente siempre ve **TODOS los estudiantes registrados en el sistema**, por ejemplo:

```
Total de Estudiantes: 11
Presentes: 3    (estado "presente" + "tarde")

Lista:
1. Estudiante 222010029 - PRESENTE (Verde)
2. Estudiante 222010030 - TARDE (Naranja)
3. Estudiante 222010031 - JUSTIFICADO (Azul) 📝
4. Estudiante 222010032 - AUSENTE (Rojo)
5. Estudiante 222010033 - PRESENTE (Verde)
6. Estudiante 222010034 - AUSENTE (Rojo)
7. Estudiante 222010035 - AUSENTE (Rojo)
8. Estudiante 222010036 - AUSENTE (Rojo)
9. Estudiante 222010037 - AUSENTE (Rojo)
10. Estudiante 222010038 - AUSENTE (Rojo)
11. Estudiante 222010039 - AUSENTE (Rojo)
```

## Estadísticas

### Contador de "Presentes"
Cuenta solo estudiantes con estado:
- ✅ "presente"
- ✅ "tarde"

NO cuenta:
- ❌ "justificado" (no asistió físicamente)
- ❌ "ausente" (no asistió ni justificó)

### Contador de "Total"
Muestra el total de estudiantes registrados en el sistema (siempre el mismo número para todas las listas).

## Implementación Técnica

### Archivo: `ListaAsistenciaService.kt`

#### Método: `obtenerEstudiantesAsistencia()`

```kotlin
/**
 * Obtiene TODOS los estudiantes del sistema con su estado de asistencia 
 * para una lista específica.
 * Si un estudiante no tiene registro en detalle_lista, se muestra como "ausente".
 */
fun obtenerEstudiantesAsistencia(listaId: Long, callback: (...) -> Unit) {
    // 1. Obtener TODOS los estudiantes del sistema
    val todosEstudiantes = supabase.postgrest["estudiante"].select()...
    
    // 2. Obtener detalles de asistencia de esta lista específica
    val detalles = supabase.postgrest["detalle_lista"]
        .select()
        .filter { it.listaAsistenciaId == listaId }
    
    // 3. Crear mapa de detalles por estudiante_id
    val mapaDetalles = detalles.associateBy { it.estudianteId }
    
    // 4. Para cada estudiante del sistema, crear un registro
    val estudiantes = todosEstudiantes.map { estudiante ->
        val detalle = mapaDetalles[estudiante.id] ?: DetalleLista(
            id = -1L,  // ID temporal (no hay registro real)
            estadoAsistencia = "ausente",
            lugar = "Sin registro",
            horaEscaneada = "",
            estudianteId = estudiante.id!!,
            listaAsistenciaId = listaId
        )
        ...
    }
}
```

#### Método: `obtenerTotalEstudiantesGrupo()`

```kotlin
/**
 * Obtiene el total de estudiantes del sistema.
 * Nota: El parámetro grupoId se mantiene por compatibilidad pero no se usa.
 */
fun obtenerTotalEstudiantesGrupo(grupoId: Long, callback: (Int) -> Unit) {
    // Obtener total real de estudiantes del sistema
    val todosEstudiantes = supabase.postgrest["estudiante"].select()...
    callback(todosEstudiantes.size)
}
```

### Archivo: `EstudiantesAsistenciaAdapter.kt`

#### Método: `formatearHora()`

```kotlin
private fun formatearHora(horaEscaneada: String): String {
    // Si no hay hora (estudiante ausente sin registro)
    if (horaEscaneada.isEmpty() || horaEscaneada.isBlank()) {
        return "Hora: --:--"
    }
    // ... formato normal
}
```

### Archivo: `DetalleListaView.kt`

#### Método: `cargarEstudiantes()`

```kotlin
private fun cargarEstudiantes() {
    listaAsistenciaController.obtenerEstudiantesAsistencia(listaId) { estudiantes ->
        if (estudiantes != null) {
            adapter.actualizarEstudiantes(estudiantes)
            
            // Contar solo estudiantes que realmente asistieron
            val totalPresentes = estudiantes.count { it.detalle.estaPresente() }
            actualizarEstadisticas(totalPresentes)
            
            Log.d("...", "Totales: ${estudiantes.size}, Presentes: $totalPresentes")
        }
    }
}
```

## Estados de Asistencia

| Estado | Código | Color | Descripción | Cuenta como Asistencia |
|--------|--------|-------|-------------|------------------------|
| Presente | `presente` | 🟢 Verde | Registró a tiempo | ✅ Sí |
| Tarde | `tarde` | 🟠 Naranja | Llegó tarde | ✅ Sí |
| Justificado | `justificado` | 🔵 Azul | Justificó ausencia | ❌ No |
| Ausente | `ausente` | 🔴 Rojo | No registró | ❌ No |

## Ventajas del Sistema Broadcast

1. **Simplicidad**: No hay necesidad de gestionar grupos o inscripciones
2. **Flexibilidad**: Cualquier estudiante puede marcar asistencia en cualquier lista
3. **Visibilidad total**: El docente siempre ve a todos los estudiantes
4. **Control completo**: El docente puede identificar fácilmente quién faltó
5. **Justificaciones transparentes**: Fácil acceso a las justificaciones de ausencias

## Casos de Uso

### Caso 1: Lista en Tiempo Real
```
1. Docente crea lista → se abre vista en tiempo real
2. Estudiante marca asistencia → aparece inmediatamente
3. Estudiante justifica → aparece con estado "justificado"
4. Estudiantes que no interactúan → aparecen como "ausente"
5. Docente ve lista completa de 11 estudiantes con estados actualizados
```

### Caso 2: Lista Finalizada en Historial
```
1. Docente accede a Historial de Asistencia
2. Selecciona una lista finalizada
3. Ve detalle con todos los 11 estudiantes
4. Puede ver justificaciones haciendo click en estudiantes justificados
5. Puede analizar estadísticas (presentes vs. total)
```

## Estructura de Datos

### Tabla: `estudiante`
```
id | registro   | usuario_id
---|------------|------------
1  | 222010029  | 4
2  | 222010030  | 5
...
11 | 222010039  | 14
```

### Tabla: `lista_asistencia`
```
id | fecha      | grupo_id | estado     | codigo_asistencia
---|------------|----------|------------|------------------
1  | 2025-11-07 | 1        | progreso   | ABC123
```

### Tabla: `detalle_lista` (solo registros creados por interacción)
```
id | lista_asistencia_id | estudiante_id | estado_asistencia | hora_escaneada
---|---------------------|---------------|-------------------|---------------
1  | 1                   | 1             | presente          | 2025-11-07T08:30:00
2  | 1                   | 2             | tarde             | 2025-11-07T09:15:00
3  | 1                   | 5             | justificado       | 2025-11-07T10:00:00
```

### Tabla: `justificacion` (solo para estudiantes que justificaron)
```
id | detalle_lista_id | descripcion     | foto_uri         | fecha_justificacion
---|------------------|-----------------|------------------|--------------------
1  | 3                | Cita médica...  | https://...      | 2025-11-07T10:00:00
```

## Archivos Modificados

1. `app/src/main/java/com/example/attendance_control_app/model/services/ListaAsistenciaService.kt`
   - `obtenerEstudiantesAsistencia()`: Ahora obtiene todos los estudiantes
   - `obtenerTotalEstudiantesGrupo()`: Devuelve total real del sistema

2. `app/src/main/java/com/example/attendance_control_app/view/adapters/EstudiantesAsistenciaAdapter.kt`
   - `formatearHora()`: Maneja hora vacía para estudiantes sin registro

3. `app/src/main/java/com/example/attendance_control_app/view/teacher/DetalleListaView.kt`
   - `cargarEstudiantes()`: Calcula correctamente el contador de presentes

## Fecha de Implementación

7 de noviembre de 2025

---

**Nota**: Este modelo es ideal para salones de clase pequeños o medianos donde un docente necesita control total de la asistencia de todos sus estudiantes sin la complejidad de grupos múltiples.

