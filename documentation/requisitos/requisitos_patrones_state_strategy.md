# Requisitos: Implementación de Patrones State y Strategy

## Información del Documento

- **Versión**: 1.0
- **Fecha**: 2024
- **Autor**: Sistema de Control de Asistencia
- **Estado**: En Desarrollo
- **Dependencias**: 
  - Documento de diseño: `patrones_diseño_state_strategy.md`
  - Migración de BD: `migracion_base_datos_state.md`
  - Implementación Fase 1: `implementacion_fase1_state_pattern.md`

---

## 1. Introducción

Este documento especifica los requisitos para la implementación completa de los patrones de diseño **State** y **Strategy** en el Sistema de Control de Asistencia. Estos patrones mejorarán la flexibilidad, mantenibilidad y extensibilidad del sistema.

### 1.1 Objetivo

Implementar una arquitectura robusta que permita:
- Gestionar estados de asistencia de forma flexible y extensible
- Encapsular diferentes estrategias de registro de asistencia
- Eliminar código duplicado
- Facilitar la adición de nuevas funcionalidades

### 1.2 Alcance

Este documento cubre:
- Requisitos funcionales para completar la implementación de ambos patrones
- Requisitos técnicos de integración
- Requisitos de calidad y mantenibilidad
- Requisitos de extensibilidad futura

---

## 2. Estado Actual de la Implementación

### 2.1 Patrón State - Estado Actual

#### ✅ Implementado

1. **Interfaz Base**
   - ✅ `EstadoAsistencia.kt` - Interfaz con métodos completos
   - ✅ `TipoEstadoAsistencia` - Enum con valores: PRESENTE, AUSENTE, TARDE, JUSTIFICADO
   - ✅ `ContextoAsistencia` - Data class con información de contexto
   - ✅ `ResultadoManejo` - Data class para resultados

2. **Implementaciones Concretas**
   - ✅ `EstadoPresente.kt` - Implementación completa
   - ✅ `EstadoAusente.kt` - Implementación completa
   - ✅ `EstadoTarde.kt` - Implementación completa
   - ✅ `EstadoJustificado.kt` - Implementación completa

3. **Integración con Entidades**
   - ✅ `DetalleLista.kt` - Usa `estadoAsistencia: String` en lugar de `presente: Boolean`
   - ✅ Método `obtenerEstado()` - Factory method implementado
   - ✅ Método `cambiarEstado()` - Método de actualización implementado
   - ✅ Método `estaPresente()` - Método de consulta implementado
   - ✅ Método `obtenerPuntaje()` - Método de cálculo implementado

4. **Base de Datos**
   - ✅ Migración de BD completada (campo `estado_asistencia` existe)
   - ✅ Constraint de validación en BD
   - ✅ Índices creados para optimización

#### ⚠️ Parcialmente Implementado

1. **Integración en Flujo de Registro**
   - ⚠️ El patrón State no se utiliza completamente en el flujo de registro de asistencia
   - ⚠️ `AsistenciaService.registrarAsistencia()` no usa el patrón State para determinar estados
   - ⚠️ La determinación de estado (Presente/Tarde) se hace fuera del patrón State

2. **Integración con UI**
   - ⚠️ Las vistas pueden mostrar estados pero no todas usan los colores del patrón
   - ⚠️ No hay validación de transiciones en la UI

### 2.2 Patrón Strategy - Estado Actual

#### ❌ No Implementado

1. **Interfaz Base**
   - ❌ `EstrategiaRegistroAsistencia.kt` - NO EXISTE
   - ❌ `TipoEstrategia` - NO EXISTE
   - ❌ `ResultadoValidacion` - NO EXISTE
   - ❌ `ResultadoRegistroEstrategia` - NO EXISTE

2. **Implementaciones Concretas**
   - ❌ `EstrategiaQR.kt` - NO EXISTE
   - ❌ `EstrategiaManual.kt` - NO EXISTE
   - ❌ `EstrategiaNFC.kt` - NO EXISTE (futuro)

3. **Servicio Coordinador**
   - ❌ `RegistroAsistenciaService.kt` - NO EXISTE
   - ❌ Integración con patrón State - NO EXISTE

4. **Refactorización del Controlador**
   - ❌ `AsistenciaController.kt` - Tiene código duplicado
   - ❌ Métodos `registrarAsistenciaManual()` y `registrarAsistenciaQR()` comparten lógica duplicada

---

## 3. Requisitos Funcionales

### 3.1 Requisitos del Patrón State

#### RF-ST-01: Completar Integración del Patrón State en Registro de Asistencia

**Prioridad**: ALTA

**Descripción**: El sistema debe usar el patrón State para determinar automáticamente el estado de asistencia (Presente/Tarde) basado en la hora de registro.

**Criterios de Aceptación**:
- [ ] Al registrar asistencia, se debe crear un `ContextoAsistencia` con la información necesaria
- [ ] Se debe usar `EstadoPresente().manejarRegistro(contexto)` para determinar el estado
- [ ] El estado resultante debe ser persistido en la base de datos
- [ ] Si el registro es dentro del margen de tolerancia (15 min), debe ser `EstadoPresente`
- [ ] Si el registro excede el margen, debe transicionar automáticamente a `EstadoTarde`

**Ubicación**: `model/services/AsistenciaService.kt`

**Dependencias**: RF-ST-02

---

#### RF-ST-02: Servicio de Determinación de Estado

**Prioridad**: ALTA

**Descripción**: Crear un método centralizado que determine el estado de asistencia usando el patrón State.

**Criterios de Aceptación**:
- [ ] Debe existir un método `determinarEstado(lista: ListaAsistencia): EstadoAsistencia`
- [ ] El método debe crear un `ContextoAsistencia` con:
  - Hora de registro actual
  - Hora de inicio de la clase
  - Hora de fin de la clase
  - Margen de tolerancia (15 minutos)
  - Ubicación
  - Tipo de registro
- [ ] Debe usar `EstadoPresente().manejarRegistro(contexto)` para obtener el estado
- [ ] Debe retornar el estado resultante

**Ubicación**: `model/services/AsistenciaService.kt` o nuevo servicio

---

#### RF-ST-03: Validación de Transiciones de Estado

**Prioridad**: MEDIA

**Descripción**: El sistema debe validar que las transiciones de estado sean permitidas antes de realizarlas.

**Criterios de Aceptación**:
- [ ] Antes de cambiar un estado, se debe verificar con `puedeTransicionarA(nuevoEstado)`
- [ ] Si la transición no es válida, se debe mostrar un mensaje de error
- [ ] Las transiciones válidas son:
  - AUSENTE → PRESENTE (registro a tiempo)
  - AUSENTE → TARDE (registro fuera de horario)
  - AUSENTE → JUSTIFICADO (justificación enviada)
  - PRESENTE → JUSTIFICADO (corrección manual por docente)
  - TARDE → PRESENTE (corrección manual por docente)
  - TARDE → JUSTIFICADO (corrección manual por docente)
  
**Ubicación**: `model/services/AsistenciaService.kt`

---

#### RF-ST-04: Integración de Estados en UI

**Prioridad**: MEDIA

**Descripción**: Las vistas deben usar los colores y descripciones definidos en los estados.

**Criterios de Aceptación**:
- [ ] Las vistas que muestran estados deben usar `estado.obtenerColor()` para colores
- [ ] Las vistas deben usar `estado.obtenerDescripcion()` para textos
- [ ] Los colores deben ser:
  - Presente: #4CAF50 (Verde)
  - Ausente: #F44336 (Rojo)
  - Tarde: #FF9800 (Naranja)
  - Justificado: #2196F3 (Azul)

**Ubicación**: Vistas en `view/teacher/` y `view/student/`

---

### 3.2 Requisitos del Patrón Strategy

#### RF-SP-01: Crear Interfaz de Estrategia

**Prioridad**: ALTA

**Descripción**: Crear la interfaz base que define el contrato para todas las estrategias de registro.

**Criterios de Aceptación**:
- [ ] Crear archivo `model/services/estrategias/EstrategiaRegistroAsistencia.kt`
- [ ] La interfaz debe tener los métodos:
  - `validar(datos: Any): ResultadoValidacion`
  - `registrar(estudiante, lista, ubicacion, datos): ResultadoRegistroEstrategia`
  - `obtenerNombre(): String`
  - `obtenerTipo(): TipoEstrategia`
- [ ] Crear enum `TipoEstrategia` con valores: QR, MANUAL, NFC, BIOMETRIA, RECONOCIMIENTO_FACIAL
- [ ] Crear data class `ResultadoValidacion`
- [ ] Crear data class `ResultadoRegistroEstrategia`

**Ubicación**: `model/services/estrategias/EstrategiaRegistroAsistencia.kt`

**Dependencias**: Ninguna

---

#### RF-SP-02: Implementar Estrategia QR

**Prioridad**: ALTA

**Descripción**: Crear la estrategia concreta para registro mediante código QR.

**Criterios de Aceptación**:
- [ ] Crear archivo `model/services/estrategias/EstrategiaQR.kt`
- [ ] La clase debe implementar `EstrategiaRegistroAsistencia`
- [ ] El método `validar()` debe:
  - Validar que los datos sean String
  - Validar formato del QR (no vacío, longitud mínima 6)
  - Decodificar el QR usando `QRService`
  - Validar expiración del QR
  - Retornar `ResultadoValidacion` con datos validados
- [ ] El método `registrar()` debe:
  - Registrar la asistencia usando QR
  - Retornar `ResultadoRegistroEstrategia` con tipo QR
- [ ] Debe usar `QRService` para operaciones de QR

**Ubicación**: `model/services/estrategias/EstrategiaQR.kt`

**Dependencias**: RF-SP-01

---

#### RF-SP-03: Implementar Estrategia Manual

**Prioridad**: ALTA

**Descripción**: Crear la estrategia concreta para registro mediante código manual.

**Criterios de Aceptación**:
- [ ] Crear archivo `model/services/estrategias/EstrategiaManual.kt`
- [ ] La clase debe implementar `EstrategiaRegistroAsistencia`
- [ ] El método `validar()` debe:
  - Validar que los datos sean String
  - Validar formato del código (longitud mínima 6 caracteres)
  - Validar que el código existe y está activo usando `AsistenciaService.validarCodigo()`
  - Retornar `ResultadoValidacion` con la lista validada
- [ ] El método `registrar()` debe:
  - Registrar la asistencia usando código manual
  - Retornar `ResultadoRegistroEstrategia` con tipo MANUAL
- [ ] Debe usar `AsistenciaService` para validación de códigos

**Ubicación**: `model/services/estrategias/EstrategiaManual.kt`

**Dependencias**: RF-SP-01

---

#### RF-SP-04: Crear Servicio Coordinador con Strategy

**Prioridad**: ALTA

**Descripción**: Crear el servicio que coordina el uso de estrategias y se integra con el patrón State.

**Criterios de Aceptación**:
- [ ] Crear archivo `model/services/RegistroAsistenciaService.kt`
- [ ] El servicio debe tener:
  - Campo `estrategiaActual: EstrategiaRegistroAsistencia?`
  - Método `setEstrategia(estrategia: EstrategiaRegistroAsistencia)`
  - Método `registrarAsistencia(estudiante, lista, ubicacion, datos): ResultadoRegistroCompleto`
- [ ] El método `registrarAsistencia()` debe:
  1. Validar que hay una estrategia configurada
  2. Validar datos usando la estrategia
  3. Verificar que no haya registro previo
  4. Validar ubicación
  5. Determinar estado usando patrón State (RF-ST-02)
  6. Crear `DetalleLista` con el estado determinado
  7. Registrar usando la estrategia
  8. Persistir en base de datos
  9. Actualizar contador de asistencia
  10. Retornar `ResultadoRegistroCompleto`
- [ ] Debe integrar con `AsistenciaDAOFuncional`
- [ ] Debe usar el patrón State para determinar estados

**Ubicación**: `model/services/RegistroAsistenciaService.kt`

**Dependencias**: RF-SP-01, RF-SP-02, RF-SP-03, RF-ST-02

---

#### RF-SP-05: Refactorizar AsistenciaController

**Prioridad**: ALTA

**Descripción**: Refactorizar el controlador para usar el patrón Strategy y eliminar código duplicado.

**Criterios de Aceptación**:
- [ ] Modificar `AsistenciaController.kt`
- [ ] Agregar campos:
  - `registroService: RegistroAsistenciaService`
  - `estrategiaQR: EstrategiaQR`
  - `estrategiaManual: EstrategiaManual`
- [ ] El método `registrarAsistenciaManual()` debe:
  - Configurar estrategia manual: `registroService.setEstrategia(estrategiaManual)`
  - Obtener estudiante y ubicación
  - Validar código usando la estrategia
  - Registrar usando `registroService.registrarAsistencia()`
  - Retornar resultado
- [ ] El método `registrarAsistenciaQR()` debe:
  - Configurar estrategia QR: `registroService.setEstrategia(estrategiaQR)`
  - Obtener estudiante y ubicación
  - Obtener lista por ID
  - Registrar usando `registroService.registrarAsistencia()`
  - Retornar resultado
- [ ] Eliminar código duplicado de validación y registro
- [ ] Mantener compatibilidad con las vistas existentes

**Ubicación**: `controller/AsistenciaController.kt`

**Dependencias**: RF-SP-04

---

#### RF-SP-06: Crear Estrategia NFC (Stub para Futuro)

**Prioridad**: BAJA

**Descripción**: Crear un stub de la estrategia NFC para demostrar extensibilidad.

**Criterios de Aceptación**:
- [ ] Crear archivo `model/services/estrategias/EstrategiaNFC.kt`
- [ ] La clase debe implementar `EstrategiaRegistroAsistencia`
- [ ] Los métodos deben retornar errores indicando que no está implementado
- [ ] Debe retornar tipo NFC en `obtenerTipo()`

**Ubicación**: `model/services/estrategias/EstrategiaNFC.kt`

**Dependencias**: RF-SP-01

---

### 3.3 Requisitos de Integración

#### RF-IN-01: Integración State-Strategy

**Prioridad**: ALTA

**Descripción**: Los patrones State y Strategy deben trabajar juntos en el flujo de registro.

**Criterios de Aceptación**:
- [ ] El `RegistroAsistenciaService` debe usar el patrón State para determinar estados
- [ ] El tipo de estrategia debe incluirse en el `ContextoAsistencia`
- [ ] El resultado del registro debe incluir tanto el estado como el tipo de estrategia
- [ ] Los mensajes de resultado deben reflejar ambos patrones

**Ubicación**: `model/services/RegistroAsistenciaService.kt`

**Dependencias**: RF-SP-04, RF-ST-02

---

#### RF-IN-02: Actualizar ResultadoAsistencia

**Prioridad**: MEDIA

**Descripción**: El resultado de registro debe incluir información del estado de asistencia.

**Criterios de Aceptación**:
- [ ] `ResultadoAsistencia` debe incluir campo `estadoAsistencia: String?`
- [ ] El campo debe contener la descripción del estado (ej: "Presente", "Tarde")
- [ ] Las vistas deben poder mostrar el estado en los mensajes de confirmación

**Ubicación**: `controller/AsistenciaController.kt`

**Dependencias**: RF-SP-05

---

## 4. Requisitos No Funcionales

### 4.1 Rendimiento

#### RNF-01: Rendimiento de Registro

**Prioridad**: MEDIA

**Descripción**: El registro de asistencia usando los patrones no debe degradar el rendimiento.

**Criterios de Aceptación**:
- [ ] El tiempo de registro no debe aumentar más del 10% respecto a la implementación actual
- [ ] Las operaciones de validación deben completarse en menos de 2 segundos
- [ ] Las consultas a base de datos deben usar índices existentes

---

### 4.2 Mantenibilidad

#### RNF-02: Código Limpio

**Prioridad**: ALTA

**Descripción**: El código debe seguir principios SOLID y ser fácil de mantener.

**Criterios de Aceptación**:
- [ ] Cada clase debe tener una única responsabilidad
- [ ] No debe haber código duplicado entre estrategias
- [ ] Los métodos deben tener nombres descriptivos
- [ ] Debe haber documentación Javadoc/KDoc completa

---

#### RNF-03: Extensibilidad

**Prioridad**: ALTA

**Descripción**: El sistema debe ser fácil de extender con nuevas estrategias y estados.

**Criterios de Aceptación**:
- [ ] Agregar una nueva estrategia no debe requerir modificar código existente
- [ ] Agregar un nuevo estado debe requerir solo crear la clase y actualizar el enum
- [ ] Debe haber documentación sobre cómo extender el sistema

---

### 4.3 Testabilidad

#### RNF-04: Cobertura de Tests

**Prioridad**: MEDIA

**Descripción**: Debe haber tests unitarios para los componentes principales.

**Criterios de Aceptación**:
- [ ] Tests unitarios para cada estado (EstadoPresente, EstadoAusente, etc.)
- [ ] Tests unitarios para cada estrategia (EstrategiaQR, EstrategiaManual)
- [ ] Tests de integración para el flujo completo de registro
- [ ] Cobertura mínima del 70% en código nuevo

---

### 4.4 Compatibilidad

#### RNF-05: Compatibilidad con Código Existente

**Prioridad**: ALTA

**Descripción**: La implementación no debe romper funcionalidad existente.

**Criterios de Aceptación**:
- [ ] Todas las vistas existentes deben seguir funcionando
- [ ] Los datos existentes en BD deben seguir siendo válidos
- [ ] No debe haber cambios breaking en APIs públicas

---

## 5. Requisitos Técnicos

### 5.1 Estructura de Archivos

#### RT-01: Organización de Código

**Prioridad**: ALTA

**Descripción**: El código debe estar organizado según la estructura propuesta.

**Estructura Requerida**:
```
app/src/main/java/com/example/attendance_control_app/
├── model/
│   ├── entities/
│   │   ├── EstadoAsistencia.kt (✅ existe)
│   │   ├── DetalleLista.kt (✅ existe)
│   │   └── estados/
│   │       ├── EstadoPresente.kt (✅ existe)
│   │       ├── EstadoAusente.kt (✅ existe)
│   │       ├── EstadoTarde.kt (✅ existe)
│   │       └── EstadoJustificado.kt (✅ existe)
│   └── services/
│       ├── estrategias/ (❌ crear)
│       │   ├── EstrategiaRegistroAsistencia.kt (❌ crear)
│       │   ├── EstrategiaQR.kt (❌ crear)
│       │   ├── EstrategiaManual.kt (❌ crear)
│       │   └── EstrategiaNFC.kt (❌ crear - stub)
│       ├── RegistroAsistenciaService.kt (❌ crear)
│       └── AsistenciaService.kt (⚠️ modificar)
└── controller/
    └── AsistenciaController.kt (⚠️ refactorizar)
```

---

### 5.2 Dependencias

#### RT-02: Gestión de Dependencias

**Prioridad**: MEDIA

**Descripción**: No se requieren nuevas dependencias externas.

**Criterios de Aceptación**:
- [ ] Usar solo dependencias ya existentes en el proyecto
- [ ] No agregar nuevas librerías externas

---

### 5.3 Base de Datos

#### RT-03: Compatibilidad con BD

**Prioridad**: ALTA

**Descripción**: La implementación debe ser compatible con el esquema de BD actual.

**Criterios de Aceptación**:
- [ ] Usar el campo `estado_asistencia` existente en `detalle_lista`
- [ ] Los valores deben ser: "presente", "ausente", "tarde", "justificado"
- [ ] No se requieren cambios en el esquema de BD

---

## 6. Requisitos de Documentación

### 6.1 Documentación Técnica

#### RD-01: Documentación de Código

**Prioridad**: MEDIA

**Descripción**: Todo el código nuevo debe estar documentado.

**Criterios de Aceptación**:
- [ ] Cada clase debe tener documentación KDoc
- [ ] Cada método público debe tener documentación
- [ ] Los parámetros y valores de retorno deben estar documentados
- [ ] Debe haber ejemplos de uso en la documentación

---

#### RD-02: Documentación de Extensión

**Prioridad**: MEDIA

**Descripción**: Debe haber documentación sobre cómo extender el sistema.

**Criterios de Aceptación**:
- [ ] Guía para agregar nuevas estrategias
- [ ] Guía para agregar nuevos estados
- [ ] Ejemplos de código para extensiones

---

## 7. Plan de Implementación

### 7.1 Fase 1: Completar Patrón State (2-3 días)

**Objetivo**: Integrar completamente el patrón State en el flujo de registro.

**Tareas**:
1. Implementar RF-ST-02: Servicio de Determinación de Estado
2. Implementar RF-ST-01: Integración en Registro de Asistencia
3. Implementar RF-ST-03: Validación de Transiciones
4. Implementar RF-ST-04: Integración en UI
5. Tests unitarios de estados
6. Tests de integración

**Entregables**:
- Servicio de determinación de estado funcionando
- Registro de asistencia usando patrón State
- UI mostrando estados con colores correctos

---

### 7.2 Fase 2: Implementar Patrón Strategy (3-4 días)

**Objetivo**: Implementar completamente el patrón Strategy.

**Tareas**:
1. Implementar RF-SP-01: Crear Interfaz de Estrategia
2. Implementar RF-SP-02: Implementar Estrategia QR
3. Implementar RF-SP-03: Implementar Estrategia Manual
4. Implementar RF-SP-04: Crear Servicio Coordinador
5. Implementar RF-SP-05: Refactorizar AsistenciaController
6. Implementar RF-SP-06: Crear Estrategia NFC (stub)
7. Tests unitarios de estrategias
8. Tests de integración

**Entregables**:
- Interfaz y estrategias implementadas
- Servicio coordinador funcionando
- Controlador refactorizado sin código duplicado

---

### 7.3 Fase 3: Integración y Testing (2 días)

**Objetivo**: Integrar ambos patrones y completar testing.

**Tareas**:
1. Implementar RF-IN-01: Integración State-Strategy
2. Implementar RF-IN-02: Actualizar ResultadoAsistencia
3. Tests end-to-end completos
4. Tests de regresión
5. Validación de requisitos no funcionales

**Entregables**:
- Sistema completamente integrado
- Tests completos y documentación

---

## 8. Criterios de Aceptación Globales

### 8.1 Funcionalidad

- [ ] El sistema puede registrar asistencia usando código manual
- [ ] El sistema puede registrar asistencia usando código QR
- [ ] El sistema determina automáticamente si el estudiante está "Presente" o "Tarde"
- [ ] El sistema permite justificar asistencias
- [ ] No hay código duplicado entre métodos de registro
- [ ] Las vistas muestran estados con colores correctos

### 8.2 Calidad

- [ ] Código sigue principios SOLID
- [ ] No hay código duplicado
- [ ] Tests unitarios con cobertura > 70%
- [ ] Documentación completa
- [ ] Compatibilidad con código existente

### 8.3 Extensibilidad

- [ ] Se puede agregar nueva estrategia sin modificar código existente
- [ ] Se puede agregar nuevo estado sin modificar código existente
- [ ] Hay documentación sobre cómo extender

---

## 9. Riesgos y Mitigaciones

### 9.1 Riesgos Identificados

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|--------------|---------|------------|
| Cambios rompen funcionalidad existente | Media | Alto | Tests de regresión exhaustivos |
| Degradación de rendimiento | Baja | Medio | Optimización de consultas, uso de índices |
| Complejidad de integración | Media | Medio | Implementación por fases, testing continuo |
| Falta de tiempo | Alta | Alto | Priorización de requisitos, implementación incremental |

---

## 10. Glosario

- **Estado de Asistencia**: Representa el estado actual de un registro de asistencia (Presente, Ausente, Tarde, Justificado)
- **Estrategia de Registro**: Método utilizado para registrar asistencia (QR, Manual, NFC, etc.)
- **Contexto de Asistencia**: Información necesaria para determinar el estado de asistencia
- **Transición de Estado**: Cambio de un estado a otro siguiendo reglas definidas
- **Patrón State**: Patrón de diseño que permite que un objeto altere su comportamiento según su estado
- **Patrón Strategy**: Patrón de diseño que encapsula algoritmos intercambiables

---

## 11. Referencias

- Documento de diseño: `documentation/patrones_diseño_state_strategy.md`
- Migración de BD: `documentation/migracion_base_datos_state.md`
- Implementación Fase 1: `documentation/implementacion_fase1_state_pattern.md`
- Gamma, E., et al. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*
- Martin, R. C. (2017). *Clean Architecture: A Craftsman's Guide to Software Structure and Design*

---

## 12. Historial de Cambios

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | 2024 | Sistema | Creación inicial del documento de requisitos |

---

**Fin del Documento**


