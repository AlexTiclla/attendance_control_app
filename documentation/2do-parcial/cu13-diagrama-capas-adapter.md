# Caso de Uso 13: Exportar Asistencia
## Diagrama de Capas - Aplicación del Patrón Adapter

---

## 📋 Resumen

Este documento muestra la aplicación del patrón Adapter en las diferentes capas de la arquitectura MVC del sistema de control de asistencia.

### ✨ Componentes Clave

- **Arquitectura**: MVC (Model-View-Controller)
- **Patrón de Diseño**: Adapter
- **Capa de Aplicación**: Modelo (Model)

---

## 📐 Diagrama de Capas - Arquitectura MVC

```mermaid
graph TB
    subgraph "CAPA PRESENTACIÓN (Presentation Layer)"
        subgraph "VISTA (View)"
            V1[ExportarAsistenciaView<br/>Activity]
            V2[DetalleListaView<br/>Activity]
        end
        
        subgraph "CONTROLADOR (Controller)"
            C1[ExportarAsistenciaController]
        end
    end
    
    subgraph "CAPA DE NEGOCIO (Business Layer)"
        subgraph "MODELO - Servicios de Negocio"
            M1[ExportarAsistenciaService<br/>📌 Lógica de Negocio]
        end
    end
    
    subgraph "CAPA DE DOMINIO (Domain Layer)"
        subgraph "MODELO - Entidades"
            E1[ListaAsistencia<br/>Entity]
            E2[DetalleLista<br/>Entity]
        end
    end
    
    subgraph "CAPA DE INFRAESTRUCTURA (Infrastructure Layer)"
        subgraph "MODELO - Exportadores"
            direction TB
            
            subgraph "🔌 Client Interface"
                I1[ExportadorDocumento<br/>Interface]
            end
            
            subgraph "🔧 Adapters (Patrón Adapter)"
                A1[ExportadorPDFAdapter]
                A2[ExportadorExcelAdapter]
            end
            
            subgraph "⚙️ Services/Adaptees"
                S1[ExportadorPDFService]
                S2[ExportadorExcelService]
            end
        end
        
        subgraph "MODELO - Acceso a Datos"
            D1[AsistenciaDAOFuncional]
            D2[ListaAsistenciaService]
        end
    end
    
    %% Relaciones Vista-Controller
    V1 -->|usa| C1
    V2 -->|navega a| V1
    C1 -->|tiene instancia| V1
    
    %% Relaciones Controller-Modelo
    C1 -->|usa| M1
    
    %% Relaciones Modelo Negocio - Entidades
    M1 -->|obtiene| E1
    M1 -->|obtiene| E2
    M1 -->|obtiene datos| D1
    M1 -->|obtiene datos| D2
    
    %% Relaciones Modelo Negocio - Patrón Adapter
    M1 -->|usa interfaz común| I1
    
    %% Relaciones Patrón Adapter
    I1 -.->|implementa| A1
    I1 -.->|implementa| A2
    A1 -->|envuelve| S1
    A2 -->|envuelve| S2
    
    %% Estilos
    classDef viewStyle fill:#e1f5ff,stroke:#01579b,stroke-width:2px
    classDef controllerStyle fill:#fff3e0,stroke:#e65100,stroke-width:2px
    classDef serviceStyle fill:#f3e5f5,stroke:#4a148c,stroke-width:2px
    classDef entityStyle fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px
    classDef adapterStyle fill:#fff9c4,stroke:#f57f17,stroke-width:3px
    classDef interfaceStyle fill:#fce4ec,stroke:#880e4f,stroke-width:2px,stroke-dasharray: 5 5
    classDef adapteeStyle fill:#e0f2f1,stroke:#004d40,stroke-width:2px
    
    class V1,V2 viewStyle
    class C1 controllerStyle
    class M1 serviceStyle
    class E1,E2 entityStyle
    class A1,A2 adapterStyle
    class I1 interfaceStyle
    class S1,S2 adapteeStyle
    class D1,D2 serviceStyle
```

---

## 📊 Descripción de Capas

### 1. Capa de Presentación (Presentation Layer)

#### Vista (View)
- **Componentes**: `ExportarAsistenciaView`, `DetalleListaView`
- **Responsabilidad**: Interfaz de usuario y visualización
- **Tecnología**: Android Activities
- **Comunicación**: Usa el controlador, recibe eventos del usuario

#### Controlador (Controller)
- **Componente**: `ExportarAsistenciaController`
- **Responsabilidad**: 
  - Coordinación entre vista y modelo
  - Lógica de presentación
  - Validación de entrada
  - Manejo de estados de UI
- **Tiene instancia de**: Vista y Modelo
- **Comunicación**: 
  - Recibe llamadas de la vista
  - Llama al modelo
  - Actualiza la vista

**📍 El patrón Adapter NO se aplica en esta capa**

---

### 2. Capa de Negocio (Business Layer)

#### Servicios de Negocio
- **Componente**: `ExportarAsistenciaService`
- **Responsabilidad**: 
  - Lógica de negocio de exportación
  - Coordinación de flujo de exportación
  - Selección de exportador según formato
- **Comunicación**: 
  - Usa DAOs para obtener datos
  - Usa `ExportadorDocumento` (Client Interface del patrón Adapter)

**📍 El patrón Adapter NO se aplica directamente aquí, pero se usa a través de la interfaz**

---

### 3. Capa de Dominio (Domain Layer)

#### Entidades
- **Componentes**: `ListaAsistencia`, `DetalleLista`
- **Responsabilidad**: Representar conceptos del dominio
- **Características**: Entidades puras sin lógica de negocio

**📍 El patrón Adapter NO se aplica en esta capa**

---

### 4. Capa de Infraestructura (Infrastructure Layer)

#### 🔌 Client Interface (Interfaz del Cliente)

**Componente**: `ExportadorDocumento`
- **Tipo**: Interfaz
- **Ubicación en Patrón Adapter**: Client Interface
- **Propósito**: Define el protocolo común que todos los exportadores deben seguir
- **Método**: `exportar(listaAsistencia, detalles): ResultadoExportacion`

**📍 AQUÍ COMIENZA EL PATRÓN ADAPTER - Define el contrato común**

---

#### 🔧 Adapters (Adaptadores)

**Componentes**: 
- `ExportadorPDFAdapter`
- `ExportadorExcelAdapter`

- **Tipo**: Clases concretas
- **Ubicación en Patrón Adapter**: Adapter
- **Responsabilidades**:
  - Implementan `ExportadorDocumento` (Client Interface)
  - Envuelven Services/Adaptees
  - Traducen datos entre formatos incompatibles
  - Adaptan llamadas de método

**📍 AQUÍ SE APLICA EL PATRÓN ADAPTER - Implementación de adaptación**

**Lógica de Adaptación**:
```kotlin
// Cada adapter implementa la interfaz común
class ExportadorPDFAdapter : ExportadorDocumento {
    private val exportadorPDFService: ExportadorPDFService
    
    override fun exportar(lista, detalles): ResultadoExportacion {
        // 1. Convertir datos del formato común al específico
        val datosPDF = convertirADatosPDF(lista, detalles)
        
        // 2. Llamar al service con formato específico
        val ruta = exportadorPDFService.exportarAPDF(datosPDF)
        
        // 3. Retornar resultado en formato común
        return ResultadoExportacion(...)
    }
}
```

---

#### ⚙️ Services/Adaptees (Servicios Adaptados)

**Componentes**: 
- `ExportadorPDFService`
- `ExportadorExcelService`

- **Tipo**: Clases concretas
- **Ubicación en Patrón Adapter**: Service/Adaptee
- **Responsabilidades**:
  - Servicios con interfaces incompatibles
  - Generan archivos en formatos específicos
  - Usan bibliotecas externas (iText, Apache POI, etc.)

**📍 AQUÍ TERMINA EL PATRÓN ADAPTER - Servicios con interfaz incompatible**

**Características**:
- Interfaces incompatibles entre sí
- No implementan `ExportadorDocumento`
- Métodos específicos: `exportarAPDF()`, `generarExcel()`
- Estructuras de datos diferentes

---

#### Acceso a Datos (DAOs)

**Componentes**: 
- `AsistenciaDAOFuncional`
- `ListaAsistenciaService`

- **Responsabilidad**: Acceso a base de datos
- **Comunicación**: Usado por `ExportarAsistenciaService` para obtener datos

**📍 El patrón Adapter NO se aplica en esta capa**

---

## 🎯 Ubicación del Patrón Adapter

### Resumen: ¿Dónde se aplica el patrón Adapter?

```
┌─────────────────────────────────────────────────────────┐
│ CAPA DE INFRAESTRUCTURA (Infrastructure Layer)          │
│                                                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │   🔌 Client Interface                            │  │
│  │   ExportadorDocumento (Interfaz)                 │  │
│  └──────────────────────────────────────────────────┘  │
│                           ↑                              │
│                           │ implementa                   │
│  ┌──────────────────────────────────────────────────┐  │
│  │   🔧 Adapters (PATRÓN ADAPTER)                   │  │
│  │   - ExportadorPDFAdapter                         │  │
│  │   - ExportadorExcelAdapter                       │  │
│  └──────────────────────────────────────────────────┘  │
│                    ↓ envuelve                           │
│  ┌──────────────────────────────────────────────────┐  │
│  │   ⚙️ Services/Adaptees                          │  │
│  │   - ExportadorPDFService                         │  │
│  │   - ExportadorExcelService                       │  │
│  └──────────────────────────────────────────────────┘  │
│                                                          │
│  ✅ TODO EL PATRÓN ADAPTER ESTÁ EN LA CAPA MODELO      │
│  ✅ ESPECÍFICAMENTE EN LA SUBCAPA DE INFRAESTRUCTURA   │
└─────────────────────────────────────────────────────────┘
```

### Detalle por Capa

| Capa | Componentes | ¿Aplica Adapter? | Razón |
|------|-------------|------------------|-------|
| **Vista** | `ExportarAsistenciaView` | ❌ NO | Solo UI, no conoce adapters |
| **Controlador** | `ExportarAsistenciaController` | ❌ NO | Coordina, pero no implementa adapter |
| **Negocio** | `ExportarAsistenciaService` | ⚠️ USA | Usa la interfaz, no implementa |
| **Dominio** | `ListaAsistencia`, `DetalleLista` | ❌ NO | Entidades puras |
| **Infraestructura** | | | |
| └─ Client Interface | `ExportadorDocumento` | ✅ SÍ | Parte del patrón |
| └─ Adapters | `ExportadorPDFAdapter`, `ExportadorExcelAdapter` | ✅ SÍ | Implementación del patrón |
| └─ Adaptees | `ExportadorPDFService`, `ExportadorExcelService` | ✅ SÍ | Parte del patrón |
| └─ DAOs | `AsistenciaDAOFuncional` | ❌ NO | Acceso a datos |

---

## 🔄 Flujo entre Capas con Patrón Adapter

```mermaid
sequenceDiagram
    participant V as Vista<br/>(View)
    participant C as Controller
    participant BS as Business Service<br/>(ExportarAsistenciaService)
    participant CI as Client Interface<br/>(ExportadorDocumento)
    participant A as Adapter<br/>(ExportadorExcelAdapter)
    participant S as Service/Adaptee<br/>(ExportadorExcelService)
    
    V->>C: exportarAsistencia(listaId, "EXCEL")
    C->>BS: exportarListaAsistencia(listaId, "EXCEL")
    
    BS->>BS: obtenerDatosLista(listaId)
    BS->>BS: seleccionarExportador("EXCEL")
    Note over BS: Crea instancia de<br/>ExportadorExcelAdapter
    
    BS->>CI: exportar(listaAsistencia, detalles)
    Note over CI: Llamada a interfaz común
    CI->>A: exportar(listaAsistencia, detalles)
    
    A->>A: convertirATablaExcel(lista, detalles)
    Note over A: Traducción de datos
    A->>S: generarExcel(tablaExcel)
    Note over S: Interfaz incompatible
    S-->>A: rutaArchivo
    
    A->>A: crear ResultadoExportacion
    A-->>CI: ResultadoExportacion
    CI-->>BS: ResultadoExportacion
    BS-->>C: ResultadoExportacion
    C->>V: mostrarExito(resultado)
```

---

## 📐 Diagrama de Responsabilidades por Capa

```mermaid
mindmap
  root((Patrón Adapter<br/>CU13))
    Vista
      UI y eventos
      No conoce adapters
      Usa controller
    Controller
      Coordina flujo
      Valida entrada
      Maneja UI
      No implementa adapter
    Business Service
      Lógica negocio
      Selecciona adapter
      Usa interfaz común
      No implementa adapter
    Infrastructure Layer
      Client Interface
        Define contrato
        Interfaz común
        Método exportar()
      Adapters
        Implementan interfaz
        Traducen datos
        Envuelven services
        PATRÓN AQUÍ
      Adaptees
        Interfaces incompatibles
        Lógica específica
        Bibliotecas externas
```

---

## ✅ Principios de Diseño Aplicados

### Separación de Responsabilidades

- ✅ **Vista**: Solo UI
- ✅ **Controller**: Coordinación y presentación
- ✅ **Business Service**: Lógica de negocio
- ✅ **Adapters**: Adaptación de interfaces
- ✅ **Adaptees**: Lógica específica de exportación

### Inversión de Dependencias

- ✅ El **Business Service** depende de la **abstracción** (`ExportadorDocumento`)
- ✅ NO depende de implementaciones concretas
- ✅ Los **Adapters** implementan la abstracción

### Abierto/Cerrado (Open/Closed)

- ✅ Abierto para extensión: Agregar nuevo formato = nuevo Adapter
- ✅ Cerrado para modificación: No se modifica código existente

### Principio de Sustitución de Liskov

- ✅ Cualquier Adapter puede sustituir a `ExportadorDocumento`
- ✅ El comportamiento es consistente entre adapters

---

## 🎯 Conclusión

### Ubicación del Patrón Adapter

**✅ El patrón Adapter se aplica COMPLETAMENTE en la CAPA DE INFRAESTRUCTURA dentro del MODELO**

Específicamente:
1. **Client Interface** (`ExportadorDocumento`): Define el contrato común
2. **Adapters** (`ExportadorPDFAdapter`, `ExportadorExcelAdapter`): Implementan la adaptación
3. **Adaptees** (`ExportadorPDFService`, `ExportadorExcelService`): Servicios con interfaces incompatibles

### Ventajas de esta Ubicación

- ✅ **Separación clara**: El patrón está encapsulado en infraestructura
- ✅ **Testabilidad**: Fácil mockear la interfaz en tests
- ✅ **Extensibilidad**: Agregar formatos no afecta otras capas
- ✅ **Reutilización**: Los services pueden usarse independientemente

---

## 📚 Referencias

- [Patrón Adapter - Refactoring.Guru](https://refactoring.guru/es/design-patterns/adapter)
- Arquitectura MVC del proyecto
- Documentación del Caso de Uso 12

