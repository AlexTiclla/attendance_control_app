# Caso de Uso 13: Exportar Asistencia
## Diagrama de Clases de Implementación - Patrón Adapter

---

## 📋 Resumen

Este documento muestra el diagrama de clases de implementación del **Caso de Uso 13: Exportar Asistencia** con el patrón Adapter integrado en la arquitectura MVC.

### ✨ Componentes Principales

- **Arquitectura**: MVC (Model-View-Controller)
- **Patrón de Diseño**: Adapter (en capa Modelo)
- **Actor**: Docente

---

## 📐 Diagrama de Clases - Implementación Completa

```mermaid
classDiagram
    %% ============================================
    %% CAPA VISTA (View)
    %% ============================================
    class ExportarAsistenciaView {
        <<Activity>>
        -btnExportar: Button
        -progressDialog: ProgressDialog
        -controller: ExportarAsistenciaController
        +onCreate()
        +inicializarVistas()
        +configurarBotones()
        +mostrarDialogoFormato()
        +mostrarCargando(mensaje)
        +ocultarCargando()
        +mostrarExito(mensaje, rutaArchivo)
        +mostrarError(mensaje)
        +compartirArchivo(rutaArchivo)
        +cerrarVista()
    }
    
    class DetalleListaView {
        <<Activity>>
        -btnExportar: Button
        +abrirExportarAsistencia(listaId)
    }
    
    %% ============================================
    %% CAPA CONTROLADOR (Controller)
    %% ============================================
    class ExportarAsistenciaController {
        -view: ExportarAsistenciaView
        -service: ExportarAsistenciaService
        +exportarAsistencia(listaId, formato)
        -validarEntrada(listaId, formato)
        -manejarExito(resultado)
        -manejarError(error)
    }
    
    %% ============================================
    %% CAPA MODELO (Model) - Servicios
    %% ============================================
    class ExportarAsistenciaService {
        -asistenciaDAO: AsistenciaDAOFuncional
        -listaAsistenciaDAO: ListaAsistenciaService
        +exportarListaAsistencia(listaId, formato)
        -obtenerDatosLista(listaId)
        -seleccionarExportador(formato)
    }
    
    %% ============================================
    %% CAPA MODELO - PATRÓN ADAPTER
    %% ============================================
    
    %% Client Interface
    class ExportadorDocumento {
        <<interface>>
        +exportar(listaAsistencia, detalles) ResultadoExportacion
    }
    
    %% Resultado
    class ResultadoExportacion {
        +exitoso: Boolean
        +mensaje: String
        +rutaArchivo: String?
    }
    
    %% Exportador PDF (Ya Existente - Sin Adapter)
    class ExportadorPDFService {
        <<existente>>
        -context: Context
        +exportar(listaAsistencia, detalles) ResultadoExportacion
        -generarContenidoPDF(lista, detalles) String
    }
    
    %% Adapter - Solo para Excel
    class ExportadorExcelAdapter {
        -exportadorExcelService: ExportadorExcelService
        +exportar(listaAsistencia, detalles) ResultadoExportacion
        -convertirATablaExcel(lista, detalles) TablaExcel
    }
    
    %% Service/Adaptee - Solo Excel (Interfaz Incompatible)
    class ExportadorExcelService {
        <<nuevo - incompatible>>
        -context: Context
        +generarExcel(tablaExcel) String
        -construirContenidoExcel(tablaExcel) String
    }
    
    %% DTOs
    class TablaExcel {
        +fecha: String
        +encabezados: List~String~
        +filas: List~List~String~~
    }
    
    %% ============================================
    %% ENTIDADES DEL DOMINIO
    %% ============================================
    class ListaAsistencia {
        +id: Long?
        +fecha: String
        +horaInicio: String
        +horaFin: String
        +cantidadAsistencia: Int
        +urlQr: String
        +grupoId: Long
        +codigoAsistencia: String?
        +estado: EstadoLista
    }
    
    class DetalleLista {
        +id: Long?
        +estadoAsistencia: String
        +lugar: String
        +horaEscaneada: String
        +estudianteId: Long
        +listaAsistenciaId: Long
    }
    
    %% ============================================
    %% RELACIONES - VISTA Y CONTROLADOR
    %% ============================================
    DetalleListaView --> ExportarAsistenciaView : navega a
    ExportarAsistenciaView --> ExportarAsistenciaController : usa
    ExportarAsistenciaController --> ExportarAsistenciaView : tiene instancia
    ExportarAsistenciaController --> ExportarAsistenciaService : usa
    
    %% ============================================
    %% RELACIONES - CONTROLADOR Y MODELO
    %% ============================================
    ExportarAsistenciaService --> ExportadorDocumento : usa (interfaz)
    ExportarAsistenciaService --> ListaAsistencia : obtiene
    ExportarAsistenciaService --> DetalleLista : obtiene
    
    %% ============================================
    %% RELACIONES - EXPORTADOR PDF (Ya Existente)
    %% ============================================
    ExportadorPDFService ..|> ExportadorDocumento : implementa directamente (existente)
    ExportadorPDFService --> ListaAsistencia : recibe
    ExportadorPDFService --> DetalleLista : recibe
    ExportadorPDFService --> ResultadoExportacion : retorna
    
    %% ============================================
    %% RELACIONES - PATRÓN ADAPTER (Solo Excel)
    %% ============================================
    ExportadorExcelAdapter ..|> ExportadorDocumento : implementa (adapter)
    ExportadorExcelAdapter --> ExportadorExcelService : envuelve (adaptee)
    
    ExportadorExcelAdapter --> TablaExcel : crea/usa
    ExportadorExcelService --> TablaExcel : usa
    
    ExportadorExcelAdapter --> ListaAsistencia : recibe
    ExportadorExcelAdapter --> DetalleLista : recibe
    ExportadorExcelAdapter --> ResultadoExportacion : retorna
```

---

## 📊 Descripción de Componentes

### Capa Vista (View)

#### ExportarAsistenciaView
- **Responsabilidad**: Interfaz de usuario para exportar asistencia
- **Componentes UI**:
  - Botón para iniciar exportación
  - Diálogo de selección de formato (PDF/Excel)
  - ProgressDialog para mostrar progreso
  - Diálogos de resultado (éxito/error)
- **Relaciones**:
  - Usa `ExportarAsistenciaController`
  - Referenciada por el controlador

#### DetalleListaView
- **Responsabilidad**: Vista que permite navegar a exportación
- **Acción**: Agrega botón "Exportar" que abre `ExportarAsistenciaView`

### Capa Controlador (Controller)

#### ExportarAsistenciaController
- **Responsabilidad**: Coordinar lógica de presentación
- **Propiedades**:
  - `view: ExportarAsistenciaView` - Instancia de la vista
  - `service: ExportarAsistenciaService` - Instancia del modelo
- **Métodos**:
  - `exportarAsistencia()` - Método principal que coordina la exportación
  - `validarEntrada()` - Valida parámetros de entrada
  - `manejarExito()` - Actualiza UI con resultado exitoso
  - `manejarError()` - Actualiza UI con error

### Capa Modelo (Model)

#### ExportarAsistenciaService
- **Responsabilidad**: Lógica de negocio de exportación
- **Métodos**:
  - `exportarListaAsistencia()` - Método principal que:
    1. Obtiene datos de lista y detalles
    2. Selecciona exportador según formato
    3. Llama al método `exportar()` de la interfaz común
    4. Retorna resultado

### Componentes de Exportación

#### Client Interface

**ExportadorDocumento** (Interfaz)
- **Propósito**: Define el protocolo común para todos los exportadores
- **Método**: `exportar(listaAsistencia: ListaAsistencia, detalles: List<DetalleLista>): ResultadoExportacion`
- **Rol en Adapter**: Client Interface según refactoring.guru

**ResultadoExportacion** (DTO)
- **Propósito**: Estructura de datos para resultado de exportación
- **Campos**:
  - `exitoso: Boolean` - Indica si la operación fue exitosa
  - `mensaje: String` - Mensaje descriptivo
  - `rutaArchivo: String?` - Ruta del archivo generado (opcional)

#### Exportador PDF (Ya Existente - Sin Adapter)

**ExportadorPDFService** (Clase)
- **Estado**: YA EXISTE
- **Características**:
  - Implementa `ExportadorDocumento` directamente
  - NO necesita adapter porque ya está integrado con la interfaz común
  - Funciona directamente con el formato común
- **Métodos**:
  - `exportar(listaAsistencia, detalles): ResultadoExportacion` - Implementa la interfaz común directamente

#### Patrón Adapter - Solo para Excel

**ExportadorExcelAdapter** (Clase - NUEVO)
- **Rol en Adapter**: Adapter según refactoring.guru
- **Propósito**: Adapta `ExportadorExcelService` (interfaz incompatible) a `ExportadorDocumento`
- **Responsabilidades**:
  - Implementa `ExportadorDocumento` (Client Interface)
  - Envuelve `ExportadorExcelService` (Service/Adaptee)
  - Convierte datos del formato común al formato específico de Excel
- **Métodos**:
  - `exportar()` - Implementa la interfaz común, adapta llamada
  - `convertirATablaExcel()` - Traduce datos para el servicio Excel

**ExportadorExcelService** (Clase - NUEVO - Service/Adaptee)
- **Rol en Adapter**: Service/Adaptee según refactoring.guru
- **Estado**: NUEVO - Interfaz incompatible
- **Responsabilidades**:
  - Servicio con interfaz incompatible que exporta a Excel
  - Genera archivos Excel usando biblioteca específica (Apache POI)
  - NO implementa `ExportadorDocumento` (por eso necesita adapter)
- **Métodos**:
  - `generarExcel(tablaExcel: TablaExcel): String` - Método con interfaz incompatible
  - `construirContenidoExcel()` - Lógica interna de generación

#### DTOs

**TablaExcel** (Data Class)
- **Propósito**: Estructura de datos específica para Excel
- **Uso**: Formato esperado por `ExportadorExcelService` (interfaz incompatible)

---

## 🔄 Flujo de Datos - Patrón Adapter

### Ejemplo: Exportar a Excel

```
1. ExportarAsistenciaService
   ↓ llama
2. ExportadorExcelAdapter.exportar(listaAsistencia, detalles)
   ↓ convierte datos
3. ExportadorExcelAdapter.convertirATablaExcel()
   ↓ crea TablaExcel
4. ExportadorExcelService.generarExcel(tablaExcel)
   ↓ genera archivo
5. Retorna ruta del archivo
   ↓ a través del adaptador
6. ExportadorExcelAdapter retorna ResultadoExportacion
   ↓ al service
7. ExportarAsistenciaService retorna resultado
   ↓ al controller
8. ExportarAsistenciaController actualiza UI
```

### Traducción de Datos - Solo Excel Usa Adapter

**ExportadorPDFService** (Ya Existente - Sin Conversión):
```
Entrada (Formato Común):
  - ListaAsistencia
  - List<DetalleLista>

Procesamiento:
  - ExportadorPDFService.exportar(lista, detalles)
  - Trabaja directamente con el formato común
  - NO necesita conversión porque ya implementa ExportadorDocumento

Salida:
  - ResultadoExportacion (ruta del PDF generado)
```

**ExportadorExcelAdapter** (Nuevo - Con Conversión):
```
Entrada (Formato Común):
  - ListaAsistencia
  - List<DetalleLista>

Conversión:
  convertirATablaExcel() transforma a:
  - TablaExcel {
      fecha, encabezados, filas
    }

Salida al Service:
  - ExportadorExcelService.generarExcel(TablaExcel)
```

---

## 📐 Mapeo con Patrón Adapter Genérico

Según [refactoring.guru/es/design-patterns/adapter](https://refactoring.guru/es/design-patterns/adapter):

| Componente Genérico | Implementación en CU13 |
|---------------------|------------------------|
| **Client** | `ExportarAsistenciaService` |
| **Client Interface** | `ExportadorDocumento` (interfaz) |
| **Implementación Directa** | `ExportadorPDFService` (ya existe, sin adapter) |
| **Adapter** | `ExportadorExcelAdapter` (solo para Excel) |
| **Service** (Adaptee) | `ExportadorExcelService` (nuevo, interfaz incompatible) |

### Relaciones del Patrón

1. **Client** (`ExportarAsistenciaService`) usa **Client Interface** (`ExportadorDocumento`)
2. **ExportadorPDFService** implementa directamente **Client Interface** (ya existe, sin adapter)
3. **ExportadorExcelAdapter** implementa **Client Interface** (adapter para Excel)
4. **ExportadorExcelAdapter** envuelve **ExportadorExcelService** (adaptee con interfaz incompatible)
5. **ExportadorExcelAdapter** traduce llamadas y datos entre interfaces incompatibles

### Nota Importante

- **PDF**: `ExportadorPDFService` ya existe y funciona directamente sin adapter
- **Excel**: Solo `ExportadorExcelService` necesita adapter porque tiene una interfaz incompatible

---

## ✅ Ventajas del Diseño

### Separación de Responsabilidades (MVC)

- ✅ **Vista**: Solo maneja UI y eventos
- ✅ **Controlador**: Coordina vista y modelo, lógica de presentación
- ✅ **Modelo**: Lógica de negocio y acceso a datos

### Extensibilidad (Adapter)

- ✅ **Agregar nuevos formatos**: Solo crear nuevo Adapter (ej: Word, CSV)
- ✅ **No modificar código existente**: Los adapters son independientes
- ✅ **Reutilización**: Los Services pueden usarse directamente si es necesario

### Testabilidad

- ✅ **Mocks**: Fácil mockear `ExportadorDocumento` para tests
- ✅ **Aislamiento**: Cada componente se puede testear independientemente
- ✅ **Controller testeable**: Mockeando vista y service

### Mantenibilidad

- ✅ **Clara separación**: Cada componente tiene responsabilidad única
- ✅ **Fácil depuración**: Flujo de datos claro y trazeable
- ✅ **Documentación implícita**: El diagrama muestra relaciones claras

---

## 🔍 Notas de Implementación

### Orden de Implementación Recomendado

1. **Client Interface y DTOs**: `ExportadorDocumento`, `ResultadoExportacion`
2. **Verificar PDF**: Confirmar que `ExportadorPDFService` ya existe e implementa `ExportadorDocumento`
3. **Service/Adaptee Excel**: `ExportadorExcelService` (interfaz incompatible)
4. **Adapter Excel**: `ExportadorExcelAdapter` (adaptador solo para Excel)
5. **Service de Negocio**: `ExportarAsistenciaService`
6. **Controller**: `ExportarAsistenciaController`
7. **Vista**: `ExportarAsistenciaView`

### Consideraciones Técnicas

- **PDF no necesita adapter**: `ExportadorPDFService` ya existe y funciona directamente
- Solo **Excel necesita adapter**: `ExportadorExcelService` tiene interfaz incompatible
- El **Adapter** debe manejar conversión de datos y errores
- El **Service/Adaptee** debe ser independiente y reutilizable
- El **Service de Negocio** selecciona el exportador según formato:
  - PDF: Usa `ExportadorPDFService` directamente
  - Excel: Usa `ExportadorExcelAdapter` (que envuelve `ExportadorExcelService`)
- El **Controller** maneja estados de UI de forma reactiva

---

## 📚 Referencias

- [Patrón Adapter - Refactoring.Guru](https://refactoring.guru/es/design-patterns/adapter)
- Documentación del Caso de Uso 12 (Justificar Asistencia)
- Arquitectura MVC del proyecto

