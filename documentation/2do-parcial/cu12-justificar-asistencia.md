# Caso de Uso 12: Justificar Asistencia
## Diagrama de Clases de Implementación (Refactorizado con MVC)

---

## 📋 Resumen Ejecutivo

Este documento describe la implementación del **Caso de Uso 12: Justificar Asistencia**, donde un estudiante puede justificar su ausencia enviando una foto y descripción del motivo.

### ✨ Características Principales

- **Patrón de Diseño**: State Pattern (aplicado en la capa Modelo)
- **Arquitectura**: MVC (Model-View-Controller) con **Controller Separado**
- **Refactorización**: Se ha separado la lógica del controlador de la vista para mejorar la testabilidad y mantenibilidad

### 📁 Archivos Implementados

#### Nuevo (Refactorización)
1. `JustificacionController.kt` - Controlador con lógica de presentación

#### Existentes (Modelo)
2. `JustificacionService.kt` - Lógica de negocio de justificaciones
3. `JustificacionDAO.kt` - Acceso a datos de justificaciones
4. `EstadoAsistencia.kt` + Estados concretos - Patrón State

#### Refactorizado (Vista)
5. `JustificarAsistenciaView.kt` - Vista que solo maneja UI

### 🎯 Ventajas de la Arquitectura

- ✅ **Separación de responsabilidades** (Vista, Controlador, Modelo)
- ✅ **Alta testabilidad** (controlador testeable mockeando la vista)
- ✅ **Simplicidad** (sin interfaz innecesaria, referencia directa)
- ✅ **MVC Clásico** (controlador tiene la vista, vista tiene el controlador)
- ✅ **Pragmático** (menos archivos, arquitectura más simple y clara)

---

## Contexto del Patrón State

### Respuesta: ¿Cuál es la clase 'Context'?

**La clase Context es `DetalleLista`**

En el patrón State implementado:
- **Context**: `DetalleLista` - Mantiene una referencia al estado actual y delega el comportamiento
- **State**: `EstadoAsistencia` (interfaz) - Define la interfaz común para todos los estados
- **ConcreteStates**: `EstadoAusente`, `EstadoPresente`, `EstadoTarde`, `EstadoJustificado`

`DetalleLista` es el contexto porque:
- Almacena el estado actual en el campo `estadoAsistencia: String`
- Tiene el método `obtenerEstado(): EstadoAsistencia` que devuelve la instancia concreta del estado
- Tiene el método `cambiarEstado(nuevoEstado: EstadoAsistencia): DetalleLista` para cambiar de estado
- El comportamiento del registro de asistencia cambia según el estado actual

---

## Diagrama de Clases - Arquitectura MVC Refactorizada

```mermaid
classDiagram
    %% ============================================
    %% CAPA VISTA (View)
    %% ============================================
    class JustificarAsistenciaView {
        <<Activity>>
        -imgPreview: ImageView
        -txtDescripcion: TextInputEditText
        -btnEnviar: Button
        -spinnerListaAsistencia: Spinner
        -fotoUri: Uri?
        -fotoPath: String?
        -controller: JustificacionController
        -progressDialog: ProgressDialog?
        +onCreate()
        +inicializarVistas()
        +configurarBotones()
        +verificarPermisosYAbrirCamara()
        +abrirCamara()
        +abrirGaleria()
        +mostrarOpcionesFoto()
        +mostrarPreviewFoto(bitmap)
        +mostrarCargando(mensaje)
        +ocultarCargando()
        +mostrarExito(mensaje)
        +mostrarError(mensaje)
        +mostrarDialogoExito(mensaje)
        +cerrarVista()
        +configurarSpinner(items)
        +habilitarControles(habilitado)
        +mostrarErrorValidacion(campo, mensaje)
        -enviarJustificacion()
        -procesarEnvioJustificacion(descripcion, posicion)
        -getFileFromUri(uri): File?
        -guardarBitmapTemporal(bitmap): String?
        -obtenerEstudianteId(): Int
        -confirmarCancelacion()
    }
    
    %% ============================================
    %% CAPA CONTROLADOR (Controller)
    %% ============================================
    class JustificacionController {
        <<Controller>>
        -justificacionService: JustificacionService
        -asistenciaDAO: AsistenciaDAOFuncional
        -view: JustificarAsistenciaView
        -listasActivasConDetalles: List~Pair~
        -gruposMap: Map~Long, Grupo~
        -materiasMap: Map~Long, Materia~
        +cargarListasActivas(estudianteId)
        +validarEntradas(posicion, tieneFoto, descripcion): Boolean
        +obtenerListaAsistenciaSeleccionada(posicion): Long?
        +enviarJustificacion(estudianteId, listaId, fotoUri, descripcion)
        +cancelarJustificacion()
    }

    %% ============================================
    %% CAPA MODELO - SERVICIOS (Business Logic)
    %% ============================================
    class JustificacionService {
        <<Service>>
        -justificacionDAO: JustificacionDAO
        -asistenciaDAO: AsistenciaDAOFuncional
        +enviarJustificacionPorLista(estudianteId, listaAsistenciaId, fotoUri, descripcion): ResultadoJustificacion
        +obtenerJustificacion(detalleListaId): Justificacion?
        +obtenerJustificacionesPorEstudiante(estudianteId): List~Justificacion~
        -buscarOCrearDetalleLista(estudianteId, listaAsistenciaId): DetalleLista?
        -validarDatos(): ResultadoJustificacion
        -actualizarEstadoAsistencia(detalleListaId): Boolean
    }
    
    class ResultadoJustificacion {
        <<Data Class>>
        +exitoso: Boolean
        +mensaje: String
        +justificacion: Justificacion?
    }

    %% ============================================
    %% CAPA MODELO - DAO (Data Access)
    %% ============================================
    class JustificacionDAO {
        <<DAO>>
        -supabase: SupabaseClient
        +guardarJustificacion(justificacion): Boolean
        +obtenerJustificacionPorDetalleId(detalleListaId): Justificacion?
        +obtenerJustificacionesPorEstudiante(estudianteId): List~Justificacion~
        +existeJustificacion(detalleListaId): Boolean
        -convertirAResponse(response): Justificacion
    }
    
    class AsistenciaDAOFuncional {
        <<DAO>>
        -supabase: SupabaseClient
        +obtenerDetallesPorEstudiante(estudianteId): List~DetalleLista~
        +buscarDetalleListaPorId(id): DetalleLista?
        +guardarDetalleLista(detalle): Long?
        +actualizarDetalleLista(detalle): Boolean
        +obtenerListasActivasConDetalles(estudianteId): List~Pair~
        +obtenerGrupos(idsGrupos): List~Grupo~
        +obtenerMaterias(idsMaterias): List~Materia~
    }

    %% ============================================
    %% PATRON STATE - Context
    %% ============================================
    class DetalleLista {
        <<Entity - Context>>
        +id: Long?
        +estadoAsistencia: String
        +lugar: String
        +horaEscaneada: String
        +estudianteId: Long
        +listaAsistenciaId: Long
        +obtenerEstado(): EstadoAsistencia
        +cambiarEstado(nuevoEstado): DetalleLista
        +estaPresente(): Boolean
        +obtenerPuntaje(): Double
    }

    %% ============================================
    %% PATRON STATE - State Interface
    %% ============================================
    class EstadoAsistencia {
        <<Interface>>
        +manejarRegistro(contexto): ResultadoManejo
        +obtenerDescripcion(): String
        +obtenerColor(): String
        +puedeTransicionarA(nuevoEstado): Boolean
        +presentarseATiempo(contexto): ResultadoManejo
        +presentarseTarde(contexto): ResultadoManejo
        +justificarAsistencia(justificacion): ResultadoManejo
        +calcularPuntaje(): Double
        +obtenerTipo(): TipoEstadoAsistencia
    }

    %% ============================================
    %% PATRON STATE - Concrete States
    %% ============================================
    class EstadoAusente {
        <<ConcreteState>>
        +manejarRegistro(contexto): ResultadoManejo
        +obtenerDescripcion(): String
        +obtenerColor(): String
        +puedeTransicionarA(nuevoEstado): Boolean
        +presentarseATiempo(contexto): ResultadoManejo
        +presentarseTarde(contexto): ResultadoManejo
        +justificarAsistencia(justificacion): ResultadoManejo
        +calcularPuntaje(): Double
        +obtenerTipo(): TipoEstadoAsistencia
    }

    class EstadoPresente {
        <<ConcreteState>>
        +manejarRegistro(contexto): ResultadoManejo
        +obtenerDescripcion(): String
        +obtenerColor(): String
        +puedeTransicionarA(nuevoEstado): Boolean
        +presentarseATiempo(contexto): ResultadoManejo
        +presentarseTarde(contexto): ResultadoManejo
        +justificarAsistencia(justificacion): ResultadoManejo
        +calcularPuntaje(): Double
        +obtenerTipo(): TipoEstadoAsistencia
    }

    class EstadoTarde {
        <<ConcreteState>>
        +manejarRegistro(contexto): ResultadoManejo
        +obtenerDescripcion(): String
        +obtenerColor(): String
        +puedeTransicionarA(nuevoEstado): Boolean
        +presentarseATiempo(contexto): ResultadoManejo
        +presentarseTarde(contexto): ResultadoManejo
        +justificarAsistencia(justificacion): ResultadoManejo
        +calcularPuntaje(): Double
        +obtenerTipo(): TipoEstadoAsistencia
    }

    class EstadoJustificado {
        <<ConcreteState>>
        +manejarRegistro(contexto): ResultadoManejo
        +obtenerDescripcion(): String
        +obtenerColor(): String
        +puedeTransicionarA(nuevoEstado): Boolean
        +presentarseATiempo(contexto): ResultadoManejo
        +presentarseTarde(contexto): ResultadoManejo
        +justificarAsistencia(justificacion): ResultadoManejo
        +calcularPuntaje(): Double
        +obtenerTipo(): TipoEstadoAsistencia
    }

    %% ============================================
    %% ENTIDADES Y DATA CLASSES
    %% ============================================
    class Justificacion {
        <<Entity>>
        +id: Int
        +estudianteId: Int
        +detalleListaId: Int
        +fotoUri: String
        +descripcion: String
        +fechaJustificacion: LocalDateTime
    }

    class ContextoAsistencia {
        <<Data Class>>
        +horaRegistro: LocalDateTime
        +horaInicio: LocalDateTime
        +horaFin: LocalDateTime
        +margenTarde: Int
        +ubicacion: String
        +tipoRegistro: String
    }

    class ResultadoManejo {
        <<Data Class>>
        +exitoso: Boolean
        +mensaje: String
        +estadoResultante: EstadoAsistencia
    }

    class TipoEstadoAsistencia {
        <<Enum>>
        PRESENTE
        AUSENTE
        TARDE
        JUSTIFICADO
        +valor: String
        +fromValor(valor): TipoEstadoAsistencia
    }

    class ListaAsistencia {
        <<Entity>>
        +id: Long?
        +fecha: String
        +horaInicio: String
        +horaFin: String
        +grupoId: Long
        +activo: Boolean
    }

    %% ============================================
    %% RELACIONES - MVC
    %% ============================================
    JustificarAsistenciaView --> JustificacionController : usa
    JustificacionController --> JustificarAsistenciaView : controla
    JustificacionController --> JustificacionService : usa
    JustificacionController --> AsistenciaDAOFuncional : usa
    
    JustificacionService --> JustificacionDAO : usa
    JustificacionService --> AsistenciaDAOFuncional : usa
    JustificacionService ..> ResultadoJustificacion : retorna
    JustificacionService ..> Justificacion : manipula
    JustificacionService ..> DetalleLista : manipula
    
    JustificacionDAO ..> Justificacion : CRUD
    AsistenciaDAOFuncional ..> DetalleLista : CRUD
    AsistenciaDAOFuncional ..> ListaAsistencia : consulta
    
    %% ============================================
    %% RELACIONES - PATRON STATE
    %% ============================================
    DetalleLista o--> EstadoAsistencia : tiene estado actual
    EstadoAsistencia <|.. EstadoAusente : implementa
    EstadoAsistencia <|.. EstadoPresente : implementa
    EstadoAsistencia <|.. EstadoTarde : implementa
    EstadoAsistencia <|.. EstadoJustificado : implementa
    
    EstadoAsistencia ..> ResultadoManejo : retorna
    EstadoAsistencia ..> ContextoAsistencia : usa
    EstadoAsistencia ..> Justificacion : usa
    EstadoAsistencia ..> TipoEstadoAsistencia : usa
    
    DetalleLista ..> TipoEstadoAsistencia : usa
    
    %% ============================================
    %% RELACIONES - ENTIDADES
    %% ============================================
    Justificacion --> DetalleLista : referencia (FK)
    DetalleLista --> ListaAsistencia : pertenece a
    
    ResultadoJustificacion ..> Justificacion : contiene
```

---

## Descripción del Patrón State Implementado

### 1. Context (DetalleLista)

`DetalleLista` es el contexto que:
- **Mantiene el estado actual**: Campo `estadoAsistencia: String`
- **Delega comportamiento**: Método `obtenerEstado()` devuelve la instancia del estado concreto
- **Permite transiciones**: Método `cambiarEstado(nuevoEstado)` actualiza el estado
- **Encapsula lógica**: Métodos `estaPresente()` y `obtenerPuntaje()` usan el estado

### 2. State (EstadoAsistencia)

Interfaz que define el contrato común para todos los estados:
- `justificarAsistencia(justificacion)`: **Método clave del CU12**
- `presentarseATiempo(contexto)`: Transición a PRESENTE
- `presentarseTarde(contexto)`: Transición a TARDE
- `puedeTransicionarA(nuevoEstado)`: Valida transiciones permitidas

### 3. ConcreteStates

#### EstadoAusente
- **Permite todas las transiciones**
- `justificarAsistencia()` → Transición a JUSTIFICADO ✅
- Es el único estado desde el que se puede justificar

#### EstadoPresente, EstadoTarde, EstadoJustificado
- **No permiten transiciones**
- `justificarAsistencia()` → Retorna `exitoso = false` ❌
- Son estados finales

---

## Flujo del Caso de Uso 12: Justificar Asistencia (Refactorizado con Controlador)

### Secuencia de Llamadas

```
[VISTA] JustificarAsistenciaView
    ↓ (usuario hace clic en "Enviar")
    ↓
    1. enviarJustificacion()
       ↓
       1.1. Obtener datos: descripcion, posicionSeleccionada, tieneFoto
    ↓
[CONTROLADOR] JustificacionController
    ↓
    2. controller.validarEntradas(posicion, tieneFoto, descripcion)
       ↓
       2.1. Validar lista seleccionada
       ↓
       2.2. Validar foto obligatoria
       ↓
       2.3. Validar descripción (longitud min 10)
       ↓
       2.4. Retornar Boolean (true/false)
    ↓
[VISTA] JustificarAsistenciaView
    ↓
    3. Mostrar diálogo de confirmación
    ↓ (usuario confirma)
    ↓
    4. procesarEnvioJustificacion(descripcion, posicionSeleccionada)
       ↓
       4.1. Subir foto a Supabase Storage
    ↓
[CONTROLADOR] JustificacionController
    ↓
    5. controller.enviarJustificacion(
           estudianteId, listaAsistenciaId, fotoUri, descripcion
       )
       ↓
       5.1. view.mostrarCargando("Enviando justificación...")
    ↓
[SERVICIO] JustificacionService
    ↓
    6. justificacionService.enviarJustificacionPorLista(...)
       ↓
       6.1. validarDatos() → ResultadoJustificacion
       ↓
       6.2. buscarOCrearDetalleLista() → DetalleLista
           ↓
           6.2.1. asistenciaDAO.obtenerDetallesPorEstudiante()
           ↓
           6.2.2. Si no existe: asistenciaDAO.guardarDetalleLista()
       ↓
       6.3. detalleLista.obtenerEstado() → EstadoAsistencia
       ↓
       6.4. Validar que estadoAsistencia != "presente" && != "tarde"
       ↓
       6.5. justificacionDAO.existeJustificacion() → Boolean
       ↓
       6.6. justificacionDAO.guardarJustificacion(justificacion)
       ↓
       6.7. actualizarEstadoAsistencia(detalleListaId)
           ↓
           6.7.1. asistenciaDAO.buscarDetalleListaPorId()
           ↓
           6.7.2. detalleLista.copy(estadoAsistencia = "justificado")
           ↓
           6.7.3. asistenciaDAO.actualizarDetalleLista()
       ↓
       6.8. Retornar ResultadoJustificacion(exitoso = true)
    ↓
[CONTROLADOR] JustificacionController
    ↓
    7. view.ocultarCargando()
    ↓
    8. Si exitoso: view.mostrarExito(mensaje)
    ↓
    9. view.mostrarDialogoExito(mensaje)
    ↓
[VISTA] JustificarAsistenciaView
    ↓
    10. Mostrar diálogo "Justificado"
    ↓
    11. finish() - Cerrar Activity
```

---

## Aplicación del Patrón State en el CU12

### Validación de Transición

En `JustificacionService.enviarJustificacionPorLista()`:

```kotlin
// Líneas 74-88
if (detalleExistente.estadoAsistencia == "presente") {
    return ResultadoJustificacion(
        exitoso = false,
        mensaje = "Ya registraste asistencia como PRESENTE. No puedes justificar."
    )
}

if (detalleExistente.estadoAsistencia == "tarde") {
    return ResultadoJustificacion(
        exitoso = false,
        mensaje = "Ya registraste asistencia como TARDE. No puedes justificar."
    )
}
```

### Cambio de Estado

```kotlin
// Línea 421-423
val detalleActualizado = detalle.copy(
    estadoAsistencia = "justificado"
)
```

Esto utiliza el método `cambiarEstado()` implícitamente a través de `copy()`.

### Uso del Estado Concreto

Si se usara directamente el patrón State:

```kotlin
val estadoActual = detalleLista.obtenerEstado() // Obtiene EstadoAusente

val resultado = estadoActual.justificarAsistencia(
    Justificacion(
        estudianteId = estudianteId,
        detalleListaId = detalleListaId,
        fotoUri = fotoUri,
        descripcion = descripcion
    )
)

if (resultado.exitoso) {
    val nuevoDetalle = detalleLista.cambiarEstado(resultado.estadoResultante)
}
```

---

## Responsabilidades por Capa (MVC Refactorizado)

### Vista (View)

#### JustificarAsistenciaView
- **Responsabilidades de UI**:
  - Captura foto (cámara/galería)
  - Captura descripción del usuario
  - Manejo de permisos de cámara
  - Mostrar/ocultar elementos de UI
  - Navegación entre pantallas
  - Crear instancia del controlador pasándose a sí misma
  
- **Métodos Públicos (llamados por el Controlador)**:
  - `mostrarCargando()` / `ocultarCargando()`
  - `mostrarExito()` / `mostrarError()`
  - `configurarSpinner()`
  - `habilitarControles()`
  - `mostrarErrorValidacion()`
  - `cerrarVista()`

- **Relación con Controlador**:
  - La vista crea el controlador en `onCreate()`
  - La vista llama a métodos del controlador para validar y procesar
  - El controlador llama a métodos públicos de la vista para actualizar UI

- **NO hace**:
  - ❌ Validación de lógica de negocio
  - ❌ Llamadas directas a servicios
  - ❌ Transformación de datos del modelo

### Controlador (Controller)

#### JustificacionController
- **Responsabilidades**:
  - Validar entradas del usuario
  - Coordinar llamadas entre Vista y Modelo
  - Manejar estados de carga/éxito/error
  - Transformar datos del modelo para la vista
  - Cachear datos (listas activas, grupos, materias)
  - Gestionar flujo de navegación

- **Arquitectura MVC**:
  - Recibe una referencia a `JustificarAsistenciaView` en el constructor
  - **NO usa interfaz** - referencia directa a la clase concreta
  - Llama a métodos públicos de la vista para actualizar UI
  - La vista llama a métodos del controlador para procesar lógica

- **Métodos principales**:
  - `cargarListasActivas()` - Obtiene datos y actualiza spinner
  - `validarEntradas()` - Valida formulario
  - `obtenerListaAsistenciaSeleccionada()` - Obtiene ID de lista
  - `enviarJustificacion()` - Coordina envío completo
  - `cancelarJustificacion()` - Maneja cancelación

- **Ventajas**:
  - ✅ Separación de responsabilidades clara
  - ✅ Vista solo maneja UI
  - ✅ Testeable independientemente (se puede mockear la vista)
  - ✅ Sin overhead de interfaz innecesaria

### Modelo (Model)

#### Servicios (Lógica de Negocio)
- **JustificacionService**
  - Validación de datos de negocio
  - Orquestación de operaciones
  - Verificación de reglas (no puede justificar si ya está presente/tarde)
  - Creación automática de DetalleLista si no existe
  - Actualización de estado de asistencia
  - Coordinación entre múltiples DAOs

#### DAO (Acceso a Datos)
- **JustificacionDAO**
  - CRUD de justificaciones
  - Verificación de existencia
  - Conversión de datos Supabase ↔ Entidades

- **AsistenciaDAOFuncional**
  - CRUD de DetalleLista
  - Consulta de listas activas
  - Operaciones con grupos y materias

#### Entidades y Estados (Patrón State)
- **DetalleLista** (Context)
  - Almacena estado actual
  - Métodos para obtener y cambiar estado
  - Factory method `obtenerEstado()`

- **EstadoAsistencia** y ConcreteStates
  - Implementan comportamiento por estado
  - Validan transiciones permitidas
  - Calculan puntajes de asistencia

- **Justificacion**
  - Modelo de datos de justificación
  - Contiene foto URI y descripción

---

## Diagrama de Transición de Estados para CU12

```mermaid
stateDiagram-v2
    [*] --> AUSENTE
    
    AUSENTE --> PRESENTE: presentarseATiempo()
    AUSENTE --> TARDE: presentarseTarde()
    AUSENTE --> JUSTIFICADO: justificarAsistencia() ⭐
    
    PRESENTE --> [*]: Estado Final
    TARDE --> [*]: Estado Final
    JUSTIFICADO --> [*]: Estado Final
    
    note right of AUSENTE
        Solo desde AUSENTE
        se puede justificar
    end note
    
    note right of JUSTIFICADO
        CU12: Justificar Asistencia
        Requiere:
        - Foto (fotoUri)
        - Descripción (min 10 chars)
        - DetalleLista en estado AUSENTE
    end note
```

---

## Reglas de Negocio Implementadas

### RN-01: Solo se puede justificar desde AUSENTE
- ✅ Validado en `JustificacionService.enviarJustificacionPorLista()` líneas 74-88
- ❌ Si estado = "presente" → Error
- ❌ Si estado = "tarde" → Error
- ✅ Si estado = "ausente" → Permitido

### RN-02: No puede haber justificaciones duplicadas
- ✅ Validado en `JustificacionService` línea 91
- Usa `justificacionDAO.existeJustificacion()`
- Constraint `UNIQUE (detalle_lista_id)` en BD

### RN-03: Datos obligatorios
- ✅ Foto obligatoria (validado en Vista y Servicio)
- ✅ Descripción obligatoria con mínimo 10 caracteres
- ✅ Validado en `validarDatos()` líneas 358-405

### RN-04: Creación automática de DetalleLista
- ✅ Si el estudiante nunca registró asistencia, se crea automáticamente
- Se crea con estado "ausente"
- Método `buscarOCrearDetalleLista()` líneas 150-190

---

## Componentes de Persistencia

### Tabla: justificaciones
```sql
id SERIAL PRIMARY KEY
estudiante_id INTEGER NOT NULL (FK → estudiantes)
detalle_lista_id INTEGER NOT NULL (FK → detalle_lista)
foto_uri TEXT NOT NULL
descripcion TEXT NOT NULL
fecha_justificacion TIMESTAMP NOT NULL
```

### Tabla: detalle_lista
```sql
id SERIAL PRIMARY KEY
estado_asistencia VARCHAR(20) -- 'presente'|'ausente'|'tarde'|'justificado'
lugar VARCHAR(255)
hora_escaneada TIMESTAMP
estudiante_id INTEGER (FK → estudiantes)
lista_asistencia_id INTEGER (FK → lista_asistencia)
```

---

## Ventajas del Patrón State en este CU

### 1. Extensibilidad
Si se agregan nuevos estados (ej: "Justificado Aprobado", "Justificado Rechazado"):
- Solo crear nueva clase `EstadoJustificadoAprobado`
- Implementar `EstadoAsistencia`
- Sin modificar código existente (Open-Closed Principle)

### 2. Validación Centralizada
Las reglas de transición están en cada estado:
```kotlin
// EstadoPresente.kt - línea 68-76
override fun justificarAsistencia(justificacion: Justificacion): ResultadoManejo {
    return ResultadoManejo(
        exitoso = false,
        mensaje = "No puedes justificar cuando ya estás presente",
        estadoResultante = this
    )
}
```

### 3. Comportamiento Dinámico
El comportamiento de `DetalleLista` cambia según su estado actual:
- En AUSENTE: Permite justificar
- En PRESENTE/TARDE: Rechaza justificación

### 4. Mantenibilidad
Cada estado es una clase independiente:
- Fácil de probar
- Fácil de modificar
- Responsabilidad única

---

## Diagrama de Despliegue de Componentes

```
┌─────────────────────────────────────────────────┐
│           DISPOSITIVO ANDROID                    │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │        CAPA VISTA                          │ │
│  │  • JustificarAsistenciaView                │ │
│  │    (Activity)                              │ │
│  └────────────────┬───────────────────────────┘ │
│                   │ usa                          │
│                   ↓                              │
│  ┌────────────────────────────────────────────┐ │
│  │        CAPA CONTROLADOR                    │ │
│  │  • JustificacionController                 │ │
│  │    (Lógica de Presentación)                │ │
│  └────────────────┬───────────────────────────┘ │
│                   │ coordina                     │
│                   ↓                              │
│  ┌────────────────────────────────────────────┐ │
│  │        CAPA MODELO - SERVICIO              │ │
│  │  • JustificacionService                    │ │
│  │    (Lógica de Negocio)                     │ │
│  └────────────────┬───────────────────────────┘ │
│                   │                              │
│  ┌────────────────▼───────────────────────────┐ │
│  │        CAPA MODELO - DAO                   │ │
│  │  • JustificacionDAO                        │ │
│  │  • AsistenciaDAOFuncional                  │ │
│  └────────────────┬───────────────────────────┘ │
│                   │                              │
│  ┌────────────────▼───────────────────────────┐ │
│  │        CAPA MODELO - ENTIDADES             │ │
│  │  • DetalleLista (Context) ◄───┐           │ │
│  │  • Justificacion               │           │ │
│  │  • EstadoAsistencia (State) ◄──┤           │ │
│  │    - EstadoAusente             │           │ │
│  │    - EstadoPresente            │           │ │
│  │    - EstadoTarde               │           │ │
│  │    - EstadoJustificado         │           │ │
│  └────────────────────────────────┴───────────┘ │
└───────────────────┬─────────────────────────────┘
                    │ HTTP/REST
                    │ (Supabase SDK)
┌───────────────────▼─────────────────────────────┐
│           SERVIDOR SUPABASE                      │
│  ┌────────────────────────────────────────────┐ │
│  │     BASE DE DATOS POSTGRESQL               │ │
│  │  • Tabla: justificaciones                  │ │
│  │  • Tabla: detalle_lista                    │ │
│  │  • Tabla: lista_asistencia                 │ │
│  │  • Tabla: estudiantes                      │ │
│  └────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────┐ │
│  │     STORAGE                                │ │
│  │  • Bucket: images/justificaciones/         │ │
│  └────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────┘
```

---

## Resumen

### Clase Context del Patrón State
**`DetalleLista`** es la clase Context porque:
1. Mantiene el estado actual (`estadoAsistencia: String`)
2. Delega comportamiento a los estados concretos (`obtenerEstado()`)
3. Permite cambiar de estado (`cambiarEstado()`)
4. Su comportamiento varía según el estado actual

### Arquitectura Implementada (MVC Refactorizado)
- **Patrón Arquitectónico**: MVC con Controlador Separado
- **Patrón de Diseño**: State (en capa Modelo)
- **Capa Vista**: `JustificarAsistenciaView`
  - Solo maneja UI y eventos
  - Expone métodos públicos (sin interfaz)
  - Crea el controlador pasándose a sí misma
- **Capa Controlador**: `JustificacionController`
  - Recibe referencia directa a la vista (sin interfaz)
  - Valida entradas y coordina Vista ↔ Modelo
  - Transforma datos para la vista
- **Capa Modelo**: 
  - Servicios: `JustificacionService`
  - DAO: `JustificacionDAO`, `AsistenciaDAOFuncional`
  - Entidades: `DetalleLista` (Context), `Justificacion`
  - Estados: `EstadoAsistencia` (State) + 4 ConcreteStates

### Flujo Principal del CU12
1. Vista captura foto y descripción
2. Vista llama a `controller.validarEntradas()`
3. Controlador valida y llama a `controller.enviarJustificacion()`
4. Controlador coordina con `JustificacionService.enviarJustificacionPorLista()`
5. Servicio valida que el estado sea AUSENTE
6. Servicio guarda justificación en BD y actualiza estado a "justificado"
7. Controlador actualiza la vista con el resultado
8. Vista muestra confirmación al usuario

---

---

## Refactorización: Activity como Controller vs Controller Separado

### Antes (Activity como Controller)
```
JustificarAsistenciaView
├── Responsabilidad: Vista + Controlador
├── Maneja UI
├── Valida datos
├── Llama directamente a servicios
├── Maneja estados de carga
└── Transforma datos

Problema: Acoplamiento alto, difícil de testear
```

### Después (Controller Separado - IMPLEMENTADO)
```
JustificarAsistenciaView
├── Maneja UI
├── Crea el controlador (pasándose a sí misma)
├── Llama a métodos del controlador
└── Expone métodos públicos para el controlador

        ↕ (Referencia bidireccional directa)

JustificacionController
├── Recibe referencia a la vista (sin interfaz)
├── Valida datos
├── Coordina Vista ↔ Modelo
├── Maneja estados
└── Transforma datos

JustificacionService
└── Lógica de negocio

Ventaja: Separación clara, testeable, sin overhead de interfaz
```

### Archivos Creados en la Refactorización

1. **JustificacionController.kt** (Nuevo)
   - Controlador con lógica de presentación
   - Referencia directa a `JustificarAsistenciaView` (sin interfaz)
   - 5 métodos públicos
   - ~200 líneas de código

2. **JustificarAsistenciaView.kt** (Refactorizado)
   - Eliminadas responsabilidades de controlador
   - Expone métodos públicos (sin implementar interfaz)
   - Crea el controlador en `onCreate()` pasándose a sí misma
   - Usa `controller` para toda la lógica de presentación

### Beneficios de la Refactorización

#### 1. Separación de Responsabilidades (SRP)
- Vista: Solo UI
- Controlador: Solo coordinación
- Modelo: Solo lógica de negocio

#### 2. Testabilidad
```kotlin
// Antes: Difícil de testear (requiere Activity)
class JustificarAsistenciaViewTest {
    // Requiere instrumentación de Android
    @Test fun testEnviarJustificacion() { ... }
}

// Después: Fácil de testear (mock de vista)
class JustificacionControllerTest {
    @Test fun testValidarEntradas() {
        // Mockear la vista directamente
        val mockView = mock<JustificarAsistenciaView>()
        val mockService = mock<JustificacionService>()
        val mockDAO = mock<AsistenciaDAOFuncional>()
        
        val controller = JustificacionController(mockService, mockDAO, mockView)
        
        val resultado = controller.validarEntradas(0, false, "")
        
        assertFalse(resultado)
        verify(mockView).mostrarErrorValidacion("foto", "...")
    }
}
```

#### 3. Simplicidad Arquitectónica
- **Sin interfaz innecesaria**: Referencia directa reduce complejidad
- **Menos archivos**: Solo una clase vista (no interfaz + implementación)
- **Más pragmático**: MVC clásico sin abstracciones extra
- **Fácil de entender**: Relación directa y clara entre Vista y Controlador

#### 4. Mantenibilidad
Cambios en UI no afectan la lógica del controlador y viceversa.

#### 5. Cumplimiento de SOLID
- **S**ingle Responsibility ✅
- **O**pen/Closed ✅
- **L**iskov Substitution ✅
- **I**nterface Segregation ✅
- **D**ependency Inversion ✅

---

**Fecha de Creación**: 12 de noviembre de 2025  
**Última Actualización**: 12 de noviembre de 2025 (Refactorización MVC sin interfaz)  
**Caso de Uso**: CU12 - Justificar Asistencia  
**Patrón de Diseño**: State Pattern (en Modelo)  
**Arquitectura**: MVC (Model-View-Controller) con Controller Separado
**Característica Clave**: Controlador con referencia directa a la vista (sin interfaz)

