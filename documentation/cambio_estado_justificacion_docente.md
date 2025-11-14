# Cambio de Estado de Justificación por Docente

## Descripción
Se implementó la funcionalidad para que los docentes puedan revisar las justificaciones de asistencia y cambiar el estado desde "justificado" a "presente" o "ausente" según su criterio.

## Cambios Realizados

### 1. Layout del Diálogo (`dialog_ver_justificacion.xml`)
- Se agregaron dos botones: "✓ Presente" y "✗ Ausente"
- Se agregó un texto informativo indicando que el docente puede cambiar el estado
- Los botones tienen colores distintivos (verde para presente, rojo para ausente)
- Se mantiene el botón "Cerrar" para que el docente pueda también mantener el estado "justificado"

### 2. Vista de Detalle de Lista (`DetalleListaView.kt`)

#### Método `mostrarJustificacion()`
- Se agregaron referencias a los dos nuevos botones del diálogo
- Se configuraron los listeners para cada botón que invocan el método `cambiarEstadoAsistencia()`

#### Nuevo Método `cambiarEstadoAsistencia()`
Este método implementa la lógica completa para cambiar el estado:

1. **Validación**: Verifica que el detalle tenga un ID válido
2. **Actualización**: Crea una copia del detalle con el nuevo estado
3. **Persistencia**: 
   - Actualiza el estado en la base de datos usando `AsistenciaDAOFuncional.actualizarDetalleLista()`
   - Actualiza el contador de asistencia de la lista usando `actualizarContadorAsistencia()`
4. **Feedback**: 
   - Muestra un Toast informando el cambio exitoso
   - Cierra el diálogo automáticamente
   - Recarga la lista de estudiantes para reflejar los cambios en tiempo real
5. **Manejo de Errores**: Captura y muestra cualquier error que ocurra durante el proceso

## Flujo de Uso

1. El docente abre el "Detalle de Asistencia" de una lista
2. Hace clic en un estudiante con estado "justificado"
3. Se muestra el diálogo con:
   - Información del estudiante
   - Fecha de la justificación
   - Foto adjunta
   - Descripción/motivo
4. El docente puede:
   - **Aceptar la justificación**: Cambiar a "Presente" (el estudiante será contado como presente)
   - **Rechazar la justificación**: Cambiar a "Ausente" (el estudiante será marcado como ausente)
   - **Mantener "Justificado"**: Simplemente cerrar el diálogo sin cambiar el estado

## Impacto en el Sistema

- El cambio de estado actualiza automáticamente el contador de asistencia de la lista
- La vista se actualiza inmediatamente después del cambio
- El estado en la base de datos queda persistido correctamente
- Si el docente cambia de "justificado" a "presente", el contador de asistencia aumenta
- Si el docente cambia de "justificado" a "ausente", el contador de asistencia no se ve afectado (el estudiante ya no estaba contado)

## Consideraciones Técnicas

- Se utiliza `lifecycleScope.launch` para operaciones asíncronas
- Se usa `runOnUiThread` para actualizar la UI desde coroutines
- Se maneja correctamente el ciclo de vida del diálogo
- Los cambios se reflejan inmediatamente en la lista sin necesidad de recargar la actividad completa

