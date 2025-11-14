# Diagrama de Flujo: Cambio de Estado de Justificación por Docente

## Flujo Visual

```
┌─────────────────────────────────────────────────────────────┐
│  DOCENTE: Detalle de Asistencia                            │
│  - Lista de estudiantes con sus estados                    │
│  - Estudiantes "justificados" son clickeables              │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      │ Click en estudiante "justificado"
                      ▼
┌─────────────────────────────────────────────────────────────┐
│  DIÁLOGO: Ver Justificación                                │
│  ┌───────────────────────────────────────────────────┐     │
│  │ Información del Estudiante                        │     │
│  │ - Nombre y registro                               │     │
│  │ - Fecha de justificación                          │     │
│  ├───────────────────────────────────────────────────┤     │
│  │ Evidencia                                         │     │
│  │ - [FOTO DE JUSTIFICACIÓN]                         │     │
│  ├───────────────────────────────────────────────────┤     │
│  │ Motivo/Descripción                                │     │
│  │ - Texto ingresado por el estudiante               │     │
│  ├───────────────────────────────────────────────────┤     │
│  │ El docente puede cambiar el estado:               │     │
│  │                                                    │     │
│  │  [✓ Presente]  [✗ Ausente]                        │     │
│  │                                                    │     │
│  │  [Cerrar]                                          │     │
│  └───────────────────────────────────────────────────┘     │
└─────────────┬──────────────┬──────────────┬─────────────────┘
              │              │              │
              │              │              │ Click "Cerrar"
              │              │              └──────────────┐
              │              │                             │
    Click     │              │ Click                       │
  "Presente"  │              │ "Ausente"                   │
              │              │                             │
              ▼              ▼                             │
   ┌──────────────────────────────────┐                   │
   │  cambiarEstadoAsistencia()       │                   │
   │  1. Validar ID del detalle       │                   │
   │  2. Crear copia con nuevo estado │                   │
   │  3. Actualizar en BD             │                   │
   │  4. Actualizar contador          │                   │
   │  5. Mostrar Toast de éxito       │                   │
   │  6. Cerrar diálogo               │                   │
   │  7. Recargar lista de estudiantes│                   │
   └──────────────┬───────────────────┘                   │
                  │                                       │
                  ▼                                       │
   ┌──────────────────────────────────┐                  │
   │  Base de Datos Actualizada       │                  │
   │  - detalle_lista.estado_asistencia│                 │
   │  - lista_asistencia.cantidad_...  │                 │
   └──────────────┬───────────────────┘                  │
                  │                                       │
                  ▼                                       │
   ┌──────────────────────────────────┐                  │
   │  UI Actualizada                  │ ◄────────────────┘
   │  - Lista se recarga              │   (mantiene estado
   │  - Estudiante muestra nuevo estado│    "justificado")
   │  - Contador actualizado          │
   └──────────────────────────────────┘
```

## Opciones del Docente

### 1. Aceptar Justificación (Presente)
```
Estado inicial: "justificado"
                    ↓
         Click "✓ Presente"
                    ↓
Actualización BD: estado_asistencia = "presente"
                    ↓
Contador: cantidad_asistencia += 1
                    ↓
Estado final: "presente" (verde)
```

### 2. Rechazar Justificación (Ausente)
```
Estado inicial: "justificado"
                    ↓
         Click "✗ Ausente"
                    ↓
Actualización BD: estado_asistencia = "ausente"
                    ↓
Contador: cantidad_asistencia (sin cambios)
                    ↓
Estado final: "ausente" (rojo)
```

### 3. Mantener Justificado
```
Estado inicial: "justificado"
                    ↓
           Click "Cerrar"
                    ↓
       No hay cambios en BD
                    ↓
Estado final: "justificado" (amarillo)
```

## Código Relevante

### Actualización en Base de Datos
```kotlin
// AsistenciaDAOFuncional.kt
suspend fun actualizarDetalleLista(detalle: DetalleLista): Boolean {
    // Actualiza el campo estado_asistencia en la tabla detalle_lista
    val datosActualizacion = mapOf(
        "estado_asistencia" to detalle.estadoAsistencia
    )
    supabase.postgrest[TABLA_DETALLE_LISTA]
        .update(datosActualizacion) {
            filter(column = "id", operator = FilterOperator.EQ, value = detalle.id)
        }
}
```

### Actualización de Contador
```kotlin
// AsistenciaDAOFuncional.kt
suspend fun actualizarContadorAsistencia(idLista: Long) {
    // Cuenta solo estados "presente" y "tarde"
    val conteo = detalles.filter { 
        it.listaAsistenciaId == idLista && it.estaPresente() 
    }.size
    
    // Actualiza cantidad_asistencia en lista_asistencia
    supabase.postgrest[TABLA_LISTA_ASISTENCIA]
        .update(mapOf("cantidad_asistencia" to conteo)) {
            filter("id", FilterOperator.EQ, idLista)
        }
}
```

## Estados de Asistencia

| Estado | Color | Cuenta como Asistencia | Descripción |
|--------|-------|----------------------|-------------|
| **presente** | Verde | ✓ Sí | Estudiante asistió a tiempo |
| **tarde** | Naranja | ✓ Sí | Estudiante llegó tarde |
| **justificado** | Amarillo | ✗ No | Estudiante envió justificación (pendiente de revisión) |
| **ausente** | Rojo | ✗ No | Estudiante no asistió |

## Permisos y Restricciones

- ✅ Solo el docente puede cambiar estados desde el diálogo
- ✅ Solo estudiantes con estado "justificado" pueden ser clickeados
- ✅ El cambio es permanente en la base de datos
- ✅ El contador se recalcula automáticamente
- ✅ La UI se actualiza inmediatamente

