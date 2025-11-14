# Caso de Uso 13: Exportar Asistencia
## Plan de Implementación - Patrón Adapter

---

## 📋 Resumen Ejecutivo

Este documento describe el plan de implementación del **Caso de Uso 13: Exportar Asistencia**, donde un docente puede exportar una lista de asistencia a PDF (implementación existente) y a Excel (nueva implementación usando el patrón Adapter).

### ✨ Características Principales

- **Patrón de Diseño**: Adapter (aplicado en la capa Modelo)
- **Arquitectura**: MVC (Model-View-Controller)
- **Actor**: Docente (exclusivo)
- **Formato Existente**: PDF
- **Formato Nuevo**: Excel (requiere Adapter)

### 🎯 Objetivos

1. Implementar el caso de uso de exportación de asistencia siguiendo MVC
2. Aplicar el patrón Adapter para permitir exportar a múltiples formatos
3. Mantener compatibilidad con la exportación PDF existente
4. Extender la funcionalidad para soportar exportación a Excel

---

## 📐 Arquitectura MVC

### Estructura del Patrón MVC

```
┌─────────────────────────────────────────────────────────────┐
│                         VISTA (View)                         │
│                  ExportarAsistenciaView.kt                   │
│  - Activity de Android                                       │
│  - Componentes UI (botones, diálogos, progress)             │
│  - Referencia al controlador                                 │
└──────────────────────┬──────────────────────────────────────┘
                       │ usa
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                    CONTROLADOR (Controller)                  │
│              ExportarAsistenciaController.kt                 │
│  - Tiene instancia de la vista                              │
│  - Tiene instancia del modelo                               │
│  - Lógica de presentación                                   │
│  - Coordina vista y modelo                                  │
└──────────────────────┬──────────────────────────────────────┘
                       │ usa
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                      MODELO (Model)                          │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │         ExportarAsistenciaService.kt                │    │
│  │  - Lógica de negocio                                │    │
│  │  - Usa ExportadorDocumento (interfaz común)        │    │
│  └──────────────────┬─────────────────────────────────┘    │
│                     │ usa                                   │
│                     ▼                                       │
│  ┌────────────────────────────────────────────────────┐    │
│  │         <<interface>>                               │    │
│  │      ExportadorDocumento                            │    │
│  │  + exportar(lista, detalles): ResultadoExportacion │    │
│  └────┬──────────────────────────────┬─────────────────┘    │
│       │ implementa directamente      │ implementa            │
│       │ (YA EXISTE)                  │ (Adapter)             │
│       │                              │                       │
│       ▼                              ▼                       │
│  ┌──────────────┐          ┌──────────────────────┐        │
│  │ ExportadorPDF│          │ ExportadorExcel      │        │
│  │ Service      │          │ Adapter              │        │
│  │ (existente)  │          └──────────┬───────────┘        │
│  └──────────────┘                     │ envuelve            │
│                                       │                     │
│                                       ▼                     │
│                              ┌──────────────────────┐        │
│                              │ ExportadorExcel      │        │
│                              │ Service              │        │
│                              │ (nuevo-incompatible) │        │
│                              └──────────────────────┘        │
└──────────────────────────────────────────────────────────────┘
```

---

## 🏗️ Estructura de Componentes

### Capa Vista (View)

**Archivo**: `ExportarAsistenciaView.kt`
- **Ubicación**: `app/src/main/java/com/example/attendance_control_app/view/teacher/`
- **Tipo**: Activity de Android
- **Responsabilidades**:
  - Mostrar interfaz para seleccionar formato (PDF/Excel)
  - Mostrar diálogo de selección de formato
  - Mostrar diálogo de progreso durante exportación
  - Mostrar resultado de exportación (éxito/error)
  - Compartir archivo exportado

### Capa Controlador (Controller)

**Archivo**: `ExportarAsistenciaController.kt`
- **Ubicación**: `app/src/main/java/com/example/attendance_control_app/controller/`
- **Responsabilidades**:
  - Tiene instancia de la vista (`ExportarAsistenciaView`)
  - Tiene instancia del modelo (`ExportarAsistenciaService`)
  - Validar datos de entrada
  - Coordinar flujo de exportación
  - Manejar estados de UI (carga, éxito, error)
  - Transformar datos del modelo para la vista

### Capa Modelo (Model)

#### Servicio de Negocio

**Archivo**: `ExportarAsistenciaService.kt`
- **Ubicación**: `app/src/main/java/com/example/attendance_control_app/model/services/`
- **Responsabilidades**:
  - Lógica de negocio de exportación
  - Obtener datos de lista de asistencia y detalles
  - Seleccionar exportador según formato solicitado
  - Usar interfaz común `ExportadorDocumento`

#### Patrón Adapter - Componentes

**Carpeta**: `app/src/main/java/com/example/attendance_control_app/model/exporters/`

##### 1. Client Interface

**Archivo**: `ExportadorDocumento.kt`
- **Tipo**: Interfaz
- **Propósito**: Define el protocolo común que todos los exportadores deben seguir
- **Método**: `exportar(listaAsistencia: ListaAsistencia, detalles: List<DetalleLista>): ResultadoExportacion`

**Archivo**: `ResultadoExportacion.kt`
- **Tipo**: Data class
- **Propósito**: DTO para resultado de exportación
- **Campos**:
  - `exitoso: Boolean`
  - `mensaje: String`
  - `rutaArchivo: String?`

##### 2. Exportador PDF (Ya Existente)

**Carpeta**: `pdf/`

**Archivo**: `ExportadorPDFService.kt`
- **Tipo**: Clase (YA EXISTE)
- **Propósito**: Servicio que exporta a PDF (ya implementa `ExportadorDocumento`)
- **Características**:
  - Ya existe y funciona directamente
  - Implementa `ExportadorDocumento` sin necesidad de adapter
  - Método: `exportar(listaAsistencia: ListaAsistencia, detalles: List<DetalleLista>): ResultadoExportacion`

##### 3. Patrón Adapter - Solo para Excel

**Carpeta**: `adapters/`

**Archivo**: `ExportadorExcelAdapter.kt`
- **Tipo**: Clase (NUEVO)
- **Propósito**: Adapta `ExportadorExcelService` a la interfaz `ExportadorDocumento`
- **Responsabilidades**:
  - Implementa `ExportadorDocumento` (Client Interface)
  - Envuelve `ExportadorExcelService` (Service/Adaptee)
  - Convierte datos del formato común al formato específico de Excel
- **Razón del Adapter**: `ExportadorExcelService` tiene una interfaz incompatible con `ExportadorDocumento`

**Carpeta**: `excel/`

**Archivo**: `ExportadorExcelService.kt`
- **Tipo**: Clase (NUEVO - Service/Adaptee)
- **Propósito**: Servicio con interfaz incompatible que exporta a Excel
- **Método**: `generarExcel(tablaExcel: TablaExcel): String` (interfaz incompatible)
- **Nota**: Este servicio NO implementa `ExportadorDocumento`, por eso necesita un adapter

**Archivo**: `TablaExcel.kt`
- **Tipo**: Data class
- **Propósito**: Estructura de datos específica para Excel

---

## 📝 Pasos de Implementación

### Fase 1: Preparación y Estructura Base

#### Paso 1.1: Crear estructura de carpetas
- [ ] Crear carpeta `model/exporters/`
- [ ] Crear carpeta `model/exporters/adapters/`
- [ ] Crear carpeta `model/exporters/pdf/`
- [ ] Crear carpeta `model/exporters/excel/`

#### Paso 1.2: Crear Client Interface
- [ ] Crear `ExportadorDocumento.kt` con interfaz común
- [ ] Crear `ResultadoExportacion.kt` como DTO

### Fase 2: Verificar Exportador PDF Existente

#### Paso 2.1: Verificar ExportadorPDFService
- [ ] Verificar que `ExportadorPDFService.kt` ya existe
- [ ] Confirmar que implementa `ExportadorDocumento` directamente
- [ ] Verificar que el método `exportar()` funciona correctamente
- [ ] Si no existe, implementarlo directamente sin adapter (ya que es el formato original)

### Fase 3: Implementar Exportador Excel con Adapter

#### Paso 3.1: Implementar ExportadorExcelService (Adaptee)
- [ ] Crear `ExportadorExcelService.kt` (Service/Adaptee con interfaz incompatible)
- [ ] Implementar método `generarExcel(tablaExcel: TablaExcel): String`
- [ ] Crear `TablaExcel.kt` con estructura de datos
- [ ] Implementar lógica de generación de Excel (usar biblioteca Apache POI o similar)
- [ ] **Nota**: Este service NO implementa `ExportadorDocumento` (interfaz incompatible)

#### Paso 3.2: Implementar ExportadorExcelAdapter
- [ ] Crear `ExportadorExcelAdapter.kt`
- [ ] Implementar `ExportadorDocumento`
- [ ] Envolver `ExportadorExcelService`
- [ ] Implementar método de conversión `convertirATablaExcel()`
- [ ] Implementar método `exportar()` que adapta la interfaz

### Fase 4: Implementar Servicio de Negocio

#### Paso 4.1: Crear ExportarAsistenciaService
- [ ] Crear `ExportarAsistenciaService.kt`
- [ ] Implementar método para obtener lista de asistencia y detalles
- [ ] Implementar método `exportarListaAsistencia()` que:
  - Recibe formato (PDF/Excel) y listaId
  - Selecciona el adaptador apropiado
  - Llama al método `exportar()` de la interfaz común
  - Retorna resultado

### Fase 5: Implementar Controlador

#### Paso 5.1: Crear ExportarAsistenciaController
- [ ] Crear `ExportarAsistenciaController.kt`
- [ ] Agregar referencia a vista (`ExportarAsistenciaView`)
- [ ] Agregar referencia a modelo (`ExportarAsistenciaService`)
- [ ] Implementar método `exportarAsistencia()`:
  - Validar entrada
  - Coordinar con servicio
  - Manejar estados de UI (carga, éxito, error)
- [ ] Implementar métodos auxiliares para manejo de UI

### Fase 6: Implementar Vista

#### Paso 6.1: Crear Layout XML
- [ ] Crear `activity_exportar_asistencia.xml`
- [ ] Agregar componentes:
  - Botón para exportar
  - Diálogo de selección de formato
  - ProgressDialog
  - Mensajes de resultado

#### Paso 6.2: Crear ExportarAsistenciaView
- [ ] Crear `ExportarAsistenciaView.kt`
- [ ] Inicializar controlador
- [ ] Configurar listeners de botones
- [ ] Implementar métodos de UI:
  - `mostrarDialogoFormato()`
  - `mostrarCargando()`
  - `ocultarCargando()`
  - `mostrarExito(mensaje, rutaArchivo)`
  - `mostrarError(mensaje)`
  - `compartirArchivo(rutaArchivo)`

### Fase 7: Integración y Navegación

#### Paso 7.1: Integrar con DetalleListaView
- [ ] Agregar botón "Exportar" en `DetalleListaView`
- [ ] Implementar navegación a `ExportarAsistenciaView`
- [ ] Pasar `listaId` mediante Intent

#### Paso 7.2: Configurar AndroidManifest
- [ ] Agregar actividad `ExportarAsistenciaView` en manifest
- [ ] Configurar permisos necesarios (almacenamiento)

### Fase 8: Dependencias y Permisos

#### Paso 8.1: Agregar Dependencias
- [ ] Agregar biblioteca de PDF (iText o similar) en `build.gradle.kts`
- [ ] Agregar biblioteca de Excel (Apache POI o similar) en `build.gradle.kts`
- [ ] Sincronizar proyecto

#### Paso 8.2: Configurar Permisos
- [ ] Verificar permisos de almacenamiento en `AndroidManifest.xml`
- [ ] Implementar solicitud de permisos en runtime si es necesario

### Fase 9: Pruebas

#### Paso 9.1: Pruebas Unitarias
- [ ] Probar `ExportadorPDFService` (ya existente)
- [ ] Probar `ExportadorExcelService` (nuevo adaptee)
- [ ] Probar `ExportadorExcelAdapter` (nuevo adapter)
- [ ] Probar `ExportarAsistenciaService`
- [ ] Probar `ExportarAsistenciaController` (mockeando vista)

#### Paso 9.2: Pruebas de Integración
- [ ] Probar flujo completo de exportación a PDF
- [ ] Probar flujo completo de exportación a Excel
- [ ] Probar manejo de errores
- [ ] Probar compartición de archivos

### Fase 10: Documentación

#### Paso 10.1: Documentar Código
- [ ] Agregar comentarios Javadoc en todas las clases
- [ ] Documentar el patrón Adapter aplicado
- [ ] Documentar responsabilidades de cada componente

#### Paso 10.2: Actualizar Documentación
- [ ] Crear diagrama de secuencia del caso de uso
- [ ] Actualizar documentación de casos de uso

---

## 🔍 Detalles de Implementación

### Flujo de Exportación

```
1. Usuario (Docente) selecciona "Exportar" en DetalleListaView
   ↓
2. Se abre ExportarAsistenciaView con listaId
   ↓
3. Usuario selecciona formato (PDF o Excel)
   ↓
4. ExportarAsistenciaView llama a ExportarAsistenciaController.exportarAsistencia()
   ↓
5. Controller valida entrada y llama a ExportarAsistenciaService
   ↓
6. Service obtiene datos de lista y detalles
   ↓
7. Service selecciona exportador según formato:
   - PDF → ExportadorPDFService (ya existe, implementa directamente)
   - Excel → ExportadorExcelAdapter (nuevo, usa adapter)
   ↓
8. Service llama a exportador.exportar() (interfaz común):
   - PDF: ExportadorPDFService.exportar() (directo)
   - Excel: ExportadorExcelAdapter.exportar() (a través del adapter)
   ↓
9. Para Excel, el adapter convierte datos y llama al Service:
   - ExportadorExcelAdapter → convierte a TablaExcel
   - ExportadorExcelAdapter → ExportadorExcelService.generarExcel(tablaExcel)
   ↓
10. Service específico genera archivo y retorna ruta
   ↓
11. Resultado vuelve a través del adaptador al service
   ↓
12. Service retorna resultado al controller
   ↓
13. Controller actualiza UI (éxito/error)
   ↓
14. Vista muestra resultado y opción de compartir archivo
```

### Conversión de Datos - Solo Excel Usa Adapter

#### ExportadorPDFService (Ya Existente - Sin Adapter)
```kotlin
// Ya implementa ExportadorDocumento directamente
ExportadorPDFService.exportar(
    listaAsistencia: ListaAsistencia,
    detalles: List<DetalleLista>
): ResultadoExportacion

// No necesita conversión, trabaja directamente con los datos comunes
```

#### ExportadorExcelAdapter (Nuevo - Con Adapter)
```kotlin
ListaAsistencia + List<DetalleLista>
    ↓ convertirATablaExcel()
TablaExcel {
    fecha: String
    encabezados: List<String>
    filas: List<List<String>>
}
```

---

## ✅ Criterios de Aceptación

### Funcionales

1. ✅ El docente puede exportar una lista de asistencia a PDF
2. ✅ El docente puede exportar una lista de asistencia a Excel
3. ✅ El docente puede seleccionar el formato de exportación
4. ✅ El sistema muestra progreso durante la exportación
5. ✅ El sistema muestra mensaje de éxito al completar
6. ✅ El sistema muestra mensaje de error si falla
7. ✅ El docente puede compartir el archivo exportado
8. ✅ El archivo exportado contiene información correcta

### No Funcionales

1. ✅ La exportación se completa en menos de 5 segundos
2. ✅ El código sigue el patrón MVC
3. ✅ El patrón Adapter está correctamente implementado
4. ✅ El código está documentado
5. ✅ Se manejan errores apropiadamente

---

## 📚 Referencias

- [Patrón Adapter - Refactoring.Guru](https://refactoring.guru/es/design-patterns/adapter)
- Documentación de caso de uso 12 (justificar asistencia)
- Arquitectura MVC del proyecto

---

## 🎯 Próximos Pasos

1. Revisar y aprobar este plan
2. Iniciar Fase 1 (Estructura Base)
3. Seguir las fases secuencialmente
4. Realizar pruebas en cada fase
5. Documentar resultados

