# Listas Dinámicas y Validaciones de Asistencia

## Cambios Implementados (7 de noviembre de 2025)

### Problema Identificado

El sistema tenía las siguientes limitaciones:
1. **Listas estáticas**: Los horarios de las listas se tomaban automáticamente de la tabla `grupo`, sin posibilidad de personalización
2. **Doble marcado**: Un estudiante podía marcar asistencia y luego justificar, o viceversa
3. **Sin validación de estado**: No había restricción para cambiar entre estados una vez marcada la asistencia

### Solución Implementada

## 1. Listas de Asistencia Dinámicas

### Cambios en el Layout

**Archivo**: `app/src/main/res/layout/activity_nueva_lista_asistencia.xml`

Se habilitaron los campos de hora para que sean **editables** por el docente:

**Antes**:
```xml
<com.google.android.material.textfield.TextInputEditText
    android:id="@+id/etHoraInicio"
    android:enabled="false"  <!-- No editable -->
    .../>
```

**Después**:
```xml
<com.google.android.material.textfield.TextInputEditText
    android:id="@+id/etHoraInicio"
    android:inputType="text"  <!-- Editable -->
    android:hint="Hora Inicio (HH:mm:ss)"
    .../>
```

### Cambios en NuevaListaAsistenciaView

**Archivo**: `app/src/main/java/com/example/attendance_control_app/view/teacher/NuevaListaAsistenciaView.kt`

#### Validación de Formato de Hora

Se agregó validación para asegurar que las horas tengan formato `HH:mm:ss`:

```kotlin
private fun validarFormatoHora(hora: String): Boolean {
    return try {
        val regex = Regex("^([0-1][0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])$")
        regex.matches(hora)
    } catch (e: Exception) {
        false
    }
}
```

#### Actualización del Método crearListaAsistencia()

Se modificó para enviar las horas editadas al controller:

```kotlin
private fun crearListaAsistencia() {
    // Obtener horas de los campos (editables por el usuario)
    val horaInicio = etHoraInicio.text.toString().trim()
    val horaFin = etHoraFin.text.toString().trim()
    
    // Validar formato
    if (!validarFormatoHora(horaInicio) || !validarFormatoHora(horaFin)) {
        Toast.makeText(this, "Formato de hora inválido. Use HH:mm:ss", Toast.LENGTH_SHORT).show()
        return
    }
    
    // Crear lista con horas personalizadas
    listaAsistenciaController.crearListaAsistencia(grupoSeleccionado!!, horaInicio, horaFin) { ... }
}
```

### Cambios en ListaAsistenciaController

**Archivo**: `app/src/main/java/com/example/attendance_control_app/controller/ListaAsistenciaController.kt`

Se actualizó la firma del método para aceptar horas personalizadas:

**Antes**:
```kotlin
fun crearListaAsistencia(grupo: Grupo, callback: (ListaAsistencia?) -> Unit)
```

**Después**:
```kotlin
fun crearListaAsistencia(grupo: Grupo, horaInicio: String, horaFin: String, callback: (ListaAsistencia?) -> Unit)
```

### Cambios en ListaAsistenciaService

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/services/ListaAsistenciaService.kt`

Se modificó el método para usar las horas proporcionadas por el docente:

**Antes**:
```kotlin
val nuevaLista = ListaAsistencia(
    fecha = fechaActual,
    horaInicio = grupo.horaInicio,  // De la tabla grupo
    horaFin = grupo.horaFin,        // De la tabla grupo
    ...
)
```

**Después**:
```kotlin
val nuevaLista = ListaAsistencia(
    fecha = fechaActual,
    horaInicio = horaInicio,  // Personalizada por docente
    horaFin = horaFin,        // Personalizada por docente
    ...
)
```

## 2. Prevención de Doble Marcado

### Validación en AsistenciaService

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/services/AsistenciaService.kt`

Ya existía la validación (líneas 83-94):

```kotlin
suspend fun registrarAsistencia(...): ResultadoAsistencia {
    // Verificar si ya registró asistencia
    val yaRegistro = asistenciaDAO.verificarAsistenciaExistente(
        estudianteId, 
        listaAsistencia.id!!
    )
    
    // Un estudiante no puede registrar asistencia más de una vez
    if (yaRegistro) { 
        return@withContext ResultadoAsistencia(
            exitoso = false,
            mensaje = "Ya registraste asistencia para esta clase"
        )
    }
    ...
}
```

✅ **Validación ya activa**: No permite marcar asistencia dos veces

### Validación en JustificacionService

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/services/JustificacionService.kt`

Se agregaron validaciones adicionales (líneas 72-98):

```kotlin
suspend fun enviarJustificacionPorLista(...): ResultadoJustificacion {
    // 3. Validar que no haya marcado asistencia previamente
    // Si ya marcó presente o tarde, NO puede justificar
    if (detalleExistente.estadoAsistencia == "presente") {
        return@withContext ResultadoJustificacion(
            exitoso = false,
            mensaje = "Ya registraste asistencia como PRESENTE. No puedes justificar."
        )
    }
    
    if (detalleExistente.estadoAsistencia == "tarde") {
        return@withContext ResultadoJustificacion(
            exitoso = false,
            mensaje = "Ya registraste asistencia como TARDE. No puedes justificar."
        )
    }
    
    // 4. Verificar que no existe ya una justificación
    val existeJustificacion = justificacionDAO.existeJustificacion(detalleListaId)
    if (existeJustificacion) {
        return@withContext ResultadoJustificacion(
            exitoso = false,
            mensaje = "Ya enviaste una justificación para esta lista"
        )
    }
    ...
}
```

✅ **Nuevas validaciones**:
- No permite justificar si ya marcó presente
- No permite justificar si ya marcó tarde
- No permite enviar dos justificaciones

## 3. Estados de Asistencia y Transiciones

### Estados Disponibles

| Estado | Cómo se Obtiene | ¿Puede Cambiar? |
|--------|----------------|-----------------|
| **Ausente** | Por defecto (no interactúa) | Sí → presente, tarde, justificado |
| **Presente** | Marca asistencia dentro de 15 min | ❌ **NO** |
| **Tarde** | Marca asistencia después de 15 min | ❌ **NO** |
| **Justificado** | Envía justificación | ❌ **NO** |

### Lógica de Determinación de Estado

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/services/AsistenciaService.kt` (líneas 272-295)

```kotlin
private fun determinarEstadoAsistencia(lista: ListaAsistencia): String {
    val horaActual = LocalTime.now()
    val horaInicio = LocalTime.parse(lista.horaInicio, DateTimeFormatter.ofPattern("HH:mm:ss"))
    
    // Calcular minutos transcurridos desde el inicio
    val minutosTranscurridos = java.time.Duration.between(horaInicio, horaActual).toMinutes()
    
    // Margen de tolerancia: 15 minutos
    return if (minutosTranscurridos <= 15) {
        "presente"
    } else {
        "tarde"
    }
}
```

### Prueba de Estados

Para probar los diferentes estados:

#### 1. Probar Estado "Presente"
- Crear lista con `horaInicio` = hora actual
- Marcar asistencia inmediatamente
- Resultado: Estado "presente" ✅

#### 2. Probar Estado "Tarde"
- Crear lista con `horaInicio` = hace 20 minutos (ej: si son las 10:00, usar 09:40:00)
- Marcar asistencia ahora
- Resultado: Estado "tarde" (porque pasaron más de 15 minutos) ✅

#### 3. Probar Estado "Justificado"
- No marcar asistencia
- Ir a "Justificar Asistencia"
- Enviar justificación
- Resultado: Estado "justificado" ✅

#### 4. Probar Estado "Ausente"
- No marcar asistencia
- No justificar
- Finalizar lista
- Resultado: Estado "ausente" (por defecto) ✅

## 4. Reglas de Negocio

### ✅ Lo que SÍ se puede hacer

1. **Marcar asistencia una vez** (presente o tarde según hora)
2. **Justificar una vez** (solo si no se marcó asistencia antes)
3. **Editar horas de la lista** al crearla
4. **Ver justificaciones** en el detalle de lista

### ❌ Lo que NO se puede hacer

1. ❌ Marcar asistencia dos veces
2. ❌ Justificar después de marcar presente
3. ❌ Justificar después de marcar tarde
4. ❌ Enviar dos justificaciones
5. ❌ Cambiar de estado una vez registrado

## 5. Flujo Completo

### Caso 1: Estudiante Marca Asistencia a Tiempo

```
1. Docente crea lista con hora_inicio = 08:00:00
2. Estudiante marca asistencia a las 08:05
3. Sistema calcula: 5 minutos ≤ 15 minutos
4. Estado asignado: "presente" ✅
5. Estudiante intenta justificar → ❌ Rechazado: "Ya registraste asistencia como PRESENTE"
```

### Caso 2: Estudiante Llega Tarde

```
1. Docente crea lista con hora_inicio = 08:00:00
2. Estudiante marca asistencia a las 08:20
3. Sistema calcula: 20 minutos > 15 minutos
4. Estado asignado: "tarde" ✅
5. Estudiante intenta justificar → ❌ Rechazado: "Ya registraste asistencia como TARDE"
```

### Caso 3: Estudiante Justifica Ausencia

```
1. Docente crea lista con hora_inicio = 08:00:00
2. Estudiante NO marca asistencia
3. Estudiante va a "Justificar Asistencia"
4. Sube foto y descripción
5. Sistema crea detalle_lista con estado "justificado" ✅
6. Estudiante intenta marcar asistencia → ❌ Rechazado: "Ya registraste asistencia"
```

### Caso 4: Estudiante Ausente

```
1. Docente crea lista con hora_inicio = 08:00:00
2. Estudiante NO marca asistencia
3. Estudiante NO justifica
4. Docente finaliza lista
5. Sistema muestra estudiante con estado "ausente" ✅
```

## 6. Mensajes de Error

### Para Estudiante

- ✅ "Ya registraste asistencia para esta clase" (intenta marcar dos veces)
- ✅ "Ya registraste asistencia como PRESENTE. No puedes justificar." (intenta justificar tras marcar)
- ✅ "Ya registraste asistencia como TARDE. No puedes justificar." (intenta justificar tras llegar tarde)
- ✅ "Ya enviaste una justificación para esta lista" (intenta justificar dos veces)
- ✅ "Formato de hora inválido. Use HH:mm:ss" (docente ingresa hora mal formateada)

## Archivos Modificados

1. `app/src/main/res/layout/activity_nueva_lista_asistencia.xml` - Habilitar edición de horas
2. `app/src/main/java/com/example/attendance_control_app/view/teacher/NuevaListaAsistenciaView.kt` - Validación y envío de horas
3. `app/src/main/java/com/example/attendance_control_app/controller/ListaAsistenciaController.kt` - Firma actualizada
4. `app/src/main/java/com/example/attendance_control_app/model/services/ListaAsistenciaService.kt` - Usar horas personalizadas
5. `app/src/main/java/com/example/attendance_control_app/model/services/JustificacionService.kt` - Validaciones adicionales

## Beneficios

1. ✅ **Flexibilidad**: Docente puede crear listas con cualquier horario
2. ✅ **Integridad de datos**: No se puede marcar asistencia dos veces
3. ✅ **Lógica consistente**: Estados bien definidos y sin transiciones inválidas
4. ✅ **Pruebas fáciles**: Se pueden probar todos los estados ajustando las horas
5. ✅ **Mensajes claros**: El estudiante entiende por qué no puede realizar una acción

## Fecha de Implementación

7 de noviembre de 2025

