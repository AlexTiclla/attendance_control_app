# Integración de Patrones de Diseño: State y Strategy

## Índice
1. [Introducción](#introducción)
2. [Análisis de la Implementación Actual](#análisis-de-la-implementación-actual)
3. [Patrón State](#patrón-state)
4. [Patrón Strategy](#patrón-strategy)
5. [Integración en el Proyecto](#integración-en-el-proyecto)
6. [Beneficios de la Implementación](#beneficios-de-la-implementación)
7. [Plan de Implementación](#plan-de-implementación)

---

## Introducción

Este documento detalla la integración de dos patrones de diseño fundamentales en el Sistema de Control de Asistencia:

- **State Pattern**: Para gestionar los diferentes estados de asistencia de un estudiante
- **Strategy Pattern**: Para encapsular las diferentes estrategias de registro de asistencia

Estos patrones mejorarán la flexibilidad, mantenibilidad y extensibilidad del sistema.

---

## Análisis de la Implementación Actual

### Estado Actual del Sistema

#### 1. Gestión de Estados de Asistencia
**Ubicación**: `model/entities/DetalleLista.kt:9`

```kotlin
data class DetalleLista(
    val id: Long? = null,
    val presente: Boolean,  // <-- Solo maneja presente/ausente
    val lugar: String,
    val horaEscaneada: String,
    val estudianteId: Long,
    val listaAsistenciaId: Long
)
```

**Problema identificado**:
- Solo existe un campo booleano `presente` que indica si el estudiante está presente o ausente
- No hay distinción entre "tarde", "justificado", "ausente sin justificar", etc.
- No hay comportamiento asociado a cada estado
- Dificulta la extensión del sistema para agregar nuevos estados

#### 2. Estrategias de Registro de Asistencia
**Ubicación**: `controller/AsistenciaController.kt`

El sistema actualmente tiene dos métodos para registrar asistencia:
- `registrarAsistenciaManual()` (línea 46) - Registro con código manual
- `registrarAsistenciaQR()` (línea 140) - Registro mediante escaneo QR

**Problema identificado**:
```kotlin
// Ambos métodos comparten código duplicado
fun registrarAsistenciaManual(...) {
    // Validación del código
    // Obtención del estudiante
    // Validación de ubicación
    // Registro de asistencia
}

fun registrarAsistenciaQR(...) {
    // Obtención del estudiante (DUPLICADO)
    // Validación de ubicación (DUPLICADO)
    // Registro de asistencia (DUPLICADO)
}
```

**Problemas**:
- Código duplicado en validaciones y lógica de negocio
- Dificulta agregar nuevas estrategias (NFC, biometría, reconocimiento facial, etc.)
- Violación del principio Open/Closed
- Alta acoplamiento entre controlador y lógica específica de cada método

---

## Patrón State

### Descripción

El **State Pattern** permite que un objeto altere su comportamiento cuando su estado interno cambia. El objeto parecerá cambiar de clase.

### Aplicación en el Sistema

Implementaremos el patrón State para gestionar los diferentes estados de asistencia de un estudiante.

### Diseño Propuesto

#### Diagrama de Estados

```
┌─────────────┐
│   INICIAL   │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│   AUSENTE   │◄───────────────┐
└──────┬──────┘                │
       │                       │
       │ (registro dentro      │
       │  del horario)         │
       ▼                       │
┌─────────────┐                │
│  PRESENTE   │                │
└─────────────┘                │
       │                       │
       │ (registro fuera       │
       │  del horario)         │
       ▼                       │
┌─────────────┐                │
│    TARDE    │                │
└─────────────┘                │
       │                       │
       │ (cambio manual        │
       │  por docente)         │
       ▼                       │
┌─────────────┐                │
│ JUSTIFICADO │────────────────┘
└─────────────┘
```

#### Estructura de Clases

```
┌──────────────────────────────┐
│   <<interface>>              │
│   EstadoAsistencia           │
├──────────────────────────────┤
│ + manejarRegistro()          │
│ + obtenerDescripcion()       │
│ + obtenerColor()             │
│ + puedeTransicionarA(Estado) │
│ + calcularPuntaje()          │
└──────────────┬───────────────┘
               │
               ├─────────────────────────────────┐
               │                                 │
               ▼                                 ▼
┌──────────────────────┐           ┌──────────────────────┐
│  EstadoPresente      │           │   EstadoAusente      │
├──────────────────────┤           ├──────────────────────┤
│ + manejarRegistro()  │           │ + manejarRegistro()  │
│ + obtenerDescripcion()│          │ + obtenerDescripcion()│
│ + obtenerColor()     │           │ + obtenerColor()     │
│ + calcularPuntaje()  │           │ + calcularPuntaje()  │
└──────────────────────┘           └──────────────────────┘
               ▲
               │
        ┌──────┴──────┐
        │             │
        ▼             ▼
┌────────────┐  ┌─────────────┐
│ EstadoTarde│  │ Justificado │
└────────────┘  └─────────────┘
```

### Implementación Propuesta

#### 1. Interfaz Base del Estado

**Ubicación**: `model/entities/EstadoAsistencia.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.entities

import java.time.LocalDateTime

/**
 * Interfaz que define el contrato para los estados de asistencia
 * Implementa el patrón State
 */
interface EstadoAsistencia {
    /**
     * Maneja el registro de asistencia según el estado actual
     * @param contexto Información del contexto de asistencia
     * @return Resultado del manejo del registro
     */
    fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo

    /**
     * Obtiene la descripción legible del estado
     */
    fun obtenerDescripcion(): String

    /**
     * Obtiene el color representativo del estado (para UI)
     */
    fun obtenerColor(): String

    /**
     * Verifica si se puede transicionar a otro estado
     */
    fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean

    /**
     * Calcula el puntaje de asistencia (para estadísticas)
     * Presente = 1.0, Tarde = 0.7, Justificado = 0.5, Ausente = 0.0
     */
    fun calcularPuntaje(): Double

    /**
     * Obtiene el tipo de estado como enum
     */
    fun obtenerTipo(): TipoEstadoAsistencia
}

/**
 * Enum que identifica los tipos de estado
 */
enum class TipoEstadoAsistencia(val valor: String) {
    PRESENTE("presente"),
    AUSENTE("ausente"),
    TARDE("tarde"),
    JUSTIFICADO("justificado")
}

/**
 * Contexto con información relevante para el manejo de estados
 */
data class ContextoAsistencia(
    val horaRegistro: LocalDateTime,
    val horaInicio: LocalDateTime,
    val horaFin: LocalDateTime,
    val margenTarde: Int = 15, // Minutos de tolerancia
    val ubicacion: String,
    val tipoRegistro: String // "QR" o "MANUAL"
)

/**
 * Resultado del manejo de un registro
 */
data class ResultadoManejo(
    val exitoso: Boolean,
    val mensaje: String,
    val estadoResultante: EstadoAsistencia
)
```

#### 2. Implementaciones Concretas de Estados

**Ubicación**: `model/entities/estados/` (NUEVO paquete)

##### EstadoPresente.kt

```kotlin
package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*
import java.time.LocalDateTime
import java.time.Duration

/**
 * Representa el estado cuando el estudiante llega a tiempo
 */
class EstadoPresente : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        val minutosRetraso = Duration.between(
            contexto.horaInicio,
            contexto.horaRegistro
        ).toMinutes()

        return when {
            minutosRetraso <= contexto.margenTarde -> {
                ResultadoManejo(
                    exitoso = true,
                    mensaje = "Asistencia registrada - Presente",
                    estadoResultante = this
                )
            }
            else -> {
                // Transición automática a TARDE
                ResultadoManejo(
                    exitoso = true,
                    mensaje = "Asistencia registrada - Llegada tarde",
                    estadoResultante = EstadoTarde()
                )
            }
        }
    }

    override fun obtenerDescripcion(): String = "Presente"

    override fun obtenerColor(): String = "#4CAF50" // Verde

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // Presente solo puede cambiar a Justificado (por corrección manual)
        return nuevoEstado is EstadoJustificado
    }

    override fun calcularPuntaje(): Double = 1.0

    override fun obtenerTipo(): TipoEstadoAsistencia =
        TipoEstadoAsistencia.PRESENTE
}
```

##### EstadoAusente.kt

```kotlin
package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando el estudiante no registra asistencia
 */
class EstadoAusente : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        // Si intenta registrar estando ausente, puede transicionar
        return EstadoPresente().manejarRegistro(contexto)
    }

    override fun obtenerDescripcion(): String = "Ausente"

    override fun obtenerColor(): String = "#F44336" // Rojo

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // Ausente puede cambiar a cualquier otro estado
        return true
    }

    override fun calcularPuntaje(): Double = 0.0

    override fun obtenerTipo(): TipoEstadoAsistencia =
        TipoEstadoAsistencia.AUSENTE
}
```

##### EstadoTarde.kt

```kotlin
package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando el estudiante llega tarde
 */
class EstadoTarde : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia registrada - Llegada tarde (después de ${contexto.margenTarde} min)",
            estadoResultante = this
        )
    }

    override fun obtenerDescripcion(): String = "Tarde"

    override fun obtenerColor(): String = "#FF9800" // Naranja

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // Tarde puede cambiar a Presente o Justificado (corrección manual)
        return nuevoEstado is EstadoPresente || nuevoEstado is EstadoJustificado
    }

    override fun calcularPuntaje(): Double = 0.7

    override fun obtenerTipo(): TipoEstadoAsistencia =
        TipoEstadoAsistencia.TARDE
}
```

##### EstadoJustificado.kt

```kotlin
package com.example.attendance_control_app.model.entities.estados

import com.example.attendance_control_app.model.entities.*

/**
 * Representa el estado cuando la ausencia/tardanza está justificada
 */
class EstadoJustificado : EstadoAsistencia {

    override fun manejarRegistro(contexto: ContextoAsistencia): ResultadoManejo {
        return ResultadoManejo(
            exitoso = true,
            mensaje = "Asistencia marcada como justificada",
            estadoResultante = this
        )
    }

    override fun obtenerDescripcion(): String = "Justificado"

    override fun obtenerColor(): String = "#2196F3" // Azul

    override fun puedeTransicionarA(nuevoEstado: EstadoAsistencia): Boolean {
        // Justificado puede cambiar a Presente o Ausente (corrección manual)
        return nuevoEstado is EstadoPresente || nuevoEstado is EstadoAusente
    }

    override fun calcularPuntaje(): Double = 0.5

    override fun obtenerTipo(): TipoEstadoAsistencia =
        TipoEstadoAsistencia.JUSTIFICADO
}
```

#### 3. Modificación de DetalleLista

**Ubicación**: `model/entities/DetalleLista.kt`

```kotlin
package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.example.attendance_control_app.model.entities.estados.*

@Serializable
data class DetalleLista(
    val id: Long? = null,

    // ANTES: val presente: Boolean,
    // AHORA: campo que almacena el tipo de estado
    @SerialName("estado_asistencia")
    val estadoAsistencia: String = TipoEstadoAsistencia.AUSENTE.valor,

    val lugar: String,
    @SerialName("hora_escaneada")
    val horaEscaneada: String, // YYYY-MM-DDTHH:mm:ss
    @SerialName("estudiante_id")
    val estudianteId: Long,
    @SerialName("lista_asistencia_id")
    val listaAsistenciaId: Long
) {
    /**
     * Obtiene el estado concreto según el tipo almacenado
     */
    fun obtenerEstado(): EstadoAsistencia {
        return when (estadoAsistencia) {
            TipoEstadoAsistencia.PRESENTE.valor -> EstadoPresente()
            TipoEstadoAsistencia.TARDE.valor -> EstadoTarde()
            TipoEstadoAsistencia.JUSTIFICADO.valor -> EstadoJustificado()
            else -> EstadoAusente()
        }
    }

    /**
     * Crea una copia con un nuevo estado
     */
    fun cambiarEstado(nuevoEstado: EstadoAsistencia): DetalleLista {
        return this.copy(estadoAsistencia = nuevoEstado.obtenerTipo().valor)
    }
}
```

---

## Patrón Strategy

### Descripción

El **Strategy Pattern** define una familia de algoritmos, encapsula cada uno de ellos y los hace intercambiables. Strategy permite que el algoritmo varíe independientemente de los clientes que lo usan.

### Aplicación en el Sistema

Implementaremos el patrón Strategy para encapsular las diferentes formas de registrar asistencia (QR, Manual, y futuras como NFC, Biometría, etc.).

### Diseño Propuesto

#### Diagrama de Estrategias

```
┌────────────────────────────────────┐
│     AsistenciaController           │
├────────────────────────────────────┤
│ - estrategiaRegistro              │
├────────────────────────────────────┤
│ + setEstrategiaRegistro()         │
│ + registrarAsistencia()           │
└──────────────┬─────────────────────┘
               │ usa
               ▼
┌──────────────────────────────────────┐
│   <<interface>>                      │
│   EstrategiaRegistroAsistencia       │
├──────────────────────────────────────┤
│ + validar(datos)                     │
│ + registrar(estudiante, lista, loc)  │
│ + obtenerNombre()                    │
└──────────────┬───────────────────────┘
               │
               ├────────────────────┬────────────────────┐
               │                    │                    │
               ▼                    ▼                    ▼
┌────────────────────┐  ┌────────────────────┐  ┌────────────────────┐
│  EstrategiaQR      │  │  EstrategiaManual  │  │  EstrategiaNFC     │
├────────────────────┤  ├────────────────────┤  ├────────────────────┤
│ + validar()        │  │ + validar()        │  │ + validar()        │
│ + registrar()      │  │ + registrar()      │  │ + registrar()      │
└────────────────────┘  └────────────────────┘  └────────────────────┘
```

### Implementación Propuesta

#### 1. Interfaz de Estrategia

**Ubicación**: `model/services/estrategias/EstrategiaRegistroAsistencia.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.services.estrategias

import android.location.Location
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante

/**
 * Interfaz que define el contrato para las estrategias de registro de asistencia
 * Implementa el patrón Strategy
 */
interface EstrategiaRegistroAsistencia {

    /**
     * Valida los datos de entrada específicos de cada estrategia
     * @param datos Datos a validar (puede ser código QR, código manual, etc.)
     * @return Resultado de la validación
     */
    suspend fun validar(datos: Any): ResultadoValidacion

    /**
     * Registra la asistencia usando la estrategia específica
     * @param estudiante Estudiante que registra asistencia
     * @param lista Lista de asistencia activa
     * @param ubicacion Ubicación actual del estudiante
     * @param datos Datos específicos del método (código, QR, etc.)
     * @return Resultado del registro
     */
    suspend fun registrar(
        estudiante: Estudiante,
        lista: ListaAsistencia,
        ubicacion: Location,
        datos: Any
    ): ResultadoRegistroEstrategia

    /**
     * Obtiene el nombre descriptivo de la estrategia
     */
    fun obtenerNombre(): String

    /**
     * Obtiene el tipo de estrategia
     */
    fun obtenerTipo(): TipoEstrategia
}

/**
 * Enum que identifica los tipos de estrategia
 */
enum class TipoEstrategia(val valor: String) {
    QR("qr"),
    MANUAL("manual"),
    NFC("nfc"),
    BIOMETRIA("biometria"),
    RECONOCIMIENTO_FACIAL("reconocimiento_facial")
}

/**
 * Resultado de validación de datos
 */
data class ResultadoValidacion(
    val valido: Boolean,
    val mensaje: String,
    val datosValidados: Any? = null
)

/**
 * Resultado del registro usando una estrategia
 */
data class ResultadoRegistroEstrategia(
    val exitoso: Boolean,
    val mensaje: String,
    val detalleId: Long? = null,
    val tipoRegistro: TipoEstrategia
)
```

#### 2. Implementaciones Concretas de Estrategias

##### EstrategiaQR.kt

**Ubicación**: `model/services/estrategias/EstrategiaQR.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.services.estrategias

import android.location.Location
import android.util.Log
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.services.QRServiceModel
import com.example.attendance_control_app.controller.AsistenciaController

/**
 * Estrategia para registrar asistencia mediante código QR
 */
class EstrategiaQR(private val qrService: QRServiceModel) : EstrategiaRegistroAsistencia {

    companion object {
        private const val TAG = "EstrategiaQR"
    }

    override suspend fun validar(datos: Any): ResultadoValidacion {
        if (datos !is String) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "Datos de QR inválidos"
            )
        }

        // Validar formato del QR
        if (datos.isBlank() || datos.length < 6) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "Formato de código QR inválido"
            )
        }

        // Decodificar QR
        val datosQR = qrService.decodificarQR(datos)
        if (datosQR == null) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "No se pudo decodificar el código QR"
            )
        }

        // Validar expiración
        if (!qrService.validarExpiracion(datosQR)) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "El código QR ha expirado"
            )
        }

        return ResultadoValidacion(
            valido = true,
            mensaje = "Código QR válido",
            datosValidados = datosQR
        )
    }

    override suspend fun registrar(
        estudiante: Estudiante,
        lista: ListaAsistencia,
        ubicacion: Location,
        datos: Any
    ): ResultadoRegistroEstrategia {
        Log.d(TAG, "Registrando asistencia con QR para estudiante ${estudiante.id}")

        return ResultadoRegistroEstrategia(
            exitoso = true,
            mensaje = "Asistencia registrada mediante código QR",
            tipoRegistro = TipoEstrategia.QR
        )
    }

    override fun obtenerNombre(): String = "Registro mediante Código QR"

    override fun obtenerTipo(): TipoEstrategia = TipoEstrategia.QR
}
```

##### EstrategiaManual.kt

**Ubicación**: `model/services/estrategias/EstrategiaManual.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.services.estrategias

import android.location.Location
import android.util.Log
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.model.services.AsistenciaServiceModel

/**
 * Estrategia para registrar asistencia mediante código manual
 */
class EstrategiaManual(
    private val asistenciaService: AsistenciaServiceModel
) : EstrategiaRegistroAsistencia {

    companion object {
        private const val TAG = "EstrategiaManual"
        private const val LONGITUD_MINIMA_CODIGO = 6
    }

    override suspend fun validar(datos: Any): ResultadoValidacion {
        if (datos !is String) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "Datos de código inválidos"
            )
        }

        // Validar formato del código
        val codigo = datos.trim()
        if (codigo.length < LONGITUD_MINIMA_CODIGO) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "El código debe tener al menos $LONGITUD_MINIMA_CODIGO caracteres"
            )
        }

        // Validar que el código existe y está activo
        val lista = asistenciaService.validarCodigo(codigo)
        if (lista == null) {
            return ResultadoValidacion(
                valido = false,
                mensaje = "Código inválido, expirado o la lista ya ha sido finalizada"
            )
        }

        return ResultadoValidacion(
            valido = true,
            mensaje = "Código válido",
            datosValidados = lista
        )
    }

    override suspend fun registrar(
        estudiante: Estudiante,
        lista: ListaAsistencia,
        ubicacion: Location,
        datos: Any
    ): ResultadoRegistroEstrategia {
        Log.d(TAG, "Registrando asistencia con código manual para estudiante ${estudiante.id}")

        return ResultadoRegistroEstrategia(
            exitoso = true,
            mensaje = "Asistencia registrada mediante código manual",
            tipoRegistro = TipoEstrategia.MANUAL
        )
    }

    override fun obtenerNombre(): String = "Registro mediante Código Manual"

    override fun obtenerTipo(): TipoEstrategia = TipoEstrategia.MANUAL
}
```

##### EstrategiaNFC.kt (Futura implementación)

**Ubicación**: `model/services/estrategias/EstrategiaNFC.kt` (NUEVO - Preparado para el futuro)

```kotlin
package com.example.attendance_control_app.model.services.estrategias

import android.location.Location
import com.example.attendance_control_app.model.entities.ListaAsistencia
import com.example.attendance_control_app.model.entities.Estudiante

/**
 * Estrategia para registrar asistencia mediante NFC
 * PENDIENTE DE IMPLEMENTACIÓN
 */
class EstrategiaNFC : EstrategiaRegistroAsistencia {

    override suspend fun validar(datos: Any): ResultadoValidacion {
        return ResultadoValidacion(
            valido = false,
            mensaje = "Estrategia NFC no implementada aún"
        )
    }

    override suspend fun registrar(
        estudiante: Estudiante,
        lista: ListaAsistencia,
        ubicacion: Location,
        datos: Any
    ): ResultadoRegistroEstrategia {
        return ResultadoRegistroEstrategia(
            exitoso = false,
            mensaje = "Estrategia NFC no implementada aún",
            tipoRegistro = TipoEstrategia.NFC
        )
    }

    override fun obtenerNombre(): String = "Registro mediante NFC"

    override fun obtenerTipo(): TipoEstrategia = TipoEstrategia.NFC
}
```

#### 3. Servicio Coordinador con Strategy

**Ubicación**: `model/services/RegistroAsistenciaServiceModel.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.services

import android.location.Location
import android.util.Log
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.model.entities.*
import com.example.attendance_control_app.model.entities.estados.*
import com.example.attendance_control_app.model.services.estrategias.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Servicio coordinador que usa el patrón Strategy para registro de asistencia
 */
class RegistroAsistenciaServiceModel(
    private val asistenciaDAO: AsistenciaDAOFuncional
) {
    companion object {
        private const val TAG = "RegistroAsistenciaService"
        private const val RADIO_PERMITIDO = 20.0f // 20 metros
        private const val MARGEN_TARDE_MINUTOS = 15 // 15 minutos de tolerancia
    }

    // Estrategia actual (se puede cambiar en tiempo de ejecución)
    private var estrategiaActual: EstrategiaRegistroAsistencia? = null

    /**
     * Establece la estrategia a utilizar
     */
    fun setEstrategia(estrategia: EstrategiaRegistroAsistencia) {
        Log.d(TAG, "Cambiando estrategia a: ${estrategia.obtenerNombre()}")
        this.estrategiaActual = estrategia
    }

    /**
     * Registra asistencia usando la estrategia configurada
     */
    suspend fun registrarAsistencia(
        estudiante: Estudiante,
        lista: ListaAsistencia,
        ubicacion: Location,
        datos: Any
    ): ResultadoRegistroCompleto {
        return withContext(Dispatchers.IO) {
            // Verificar que hay una estrategia configurada
            val estrategia = estrategiaActual
            if (estrategia == null) {
                return@withContext ResultadoRegistroCompleto(
                    exitoso = false,
                    mensaje = "No se ha configurado una estrategia de registro"
                )
            }

            try {
                // 1. Validar con la estrategia
                val validacion = estrategia.validar(datos)
                if (!validacion.valido) {
                    return@withContext ResultadoRegistroCompleto(
                        exitoso = false,
                        mensaje = validacion.mensaje
                    )
                }

                // 2. Verificar que no haya registrado antes
                val yaRegistro = asistenciaDAO.verificarAsistenciaExistente(
                    estudiante.id!!,
                    lista.id!!
                )
                if (yaRegistro) {
                    return@withContext ResultadoRegistroCompleto(
                        exitoso = false,
                        mensaje = "Ya registraste asistencia para esta clase"
                    )
                }

                // 3. Validar ubicación
                if (!validarUbicacion(ubicacion)) {
                    return@withContext ResultadoRegistroCompleto(
                        exitoso = false,
                        mensaje = "Debes estar dentro de ${RADIO_PERMITIDO}m del aula"
                    )
                }

                // 4. Determinar estado usando State Pattern
                val estado = determinarEstado(lista)

                // 5. Crear detalle con el estado determinado
                val detalle = DetalleLista(
                    estadoAsistencia = estado.obtenerTipo().valor,
                    lugar = "${ubicacion.latitude}, ${ubicacion.longitude}",
                    horaEscaneada = LocalDateTime.now()
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    estudianteId = estudiante.id,
                    listaAsistenciaId = lista.id
                )

                // 6. Guardar usando la estrategia
                val resultado = estrategia.registrar(estudiante, lista, ubicacion, datos)
                if (!resultado.exitoso) {
                    return@withContext ResultadoRegistroCompleto(
                        exitoso = false,
                        mensaje = resultado.mensaje
                    )
                }

                // 7. Persistir en base de datos
                val detalleId = asistenciaDAO.guardarDetalleLista(detalle)
                if (detalleId == null) {
                    return@withContext ResultadoRegistroCompleto(
                        exitoso = false,
                        mensaje = "Error al guardar el registro"
                    )
                }

                // 8. Actualizar contador
                asistenciaDAO.actualizarContadorAsistencia(lista.id)

                ResultadoRegistroCompleto(
                    exitoso = true,
                    mensaje = "${estado.obtenerDescripcion()}: ${resultado.mensaje}",
                    detalleId = detalleId,
                    estadoAsistencia = estado,
                    tipoRegistro = resultado.tipoRegistro
                )

            } catch (e: Exception) {
                Log.e(TAG, "Error al registrar asistencia", e)
                ResultadoRegistroCompleto(
                    exitoso = false,
                    mensaje = "Error interno: ${e.message}"
                )
            }
        }
    }

    /**
     * Determina el estado de asistencia basado en la hora de registro
     */
    private fun determinarEstado(lista: ListaAsistencia): EstadoAsistencia {
        val ahora = LocalDateTime.now()
        val horaInicio = LocalDateTime.parse(
            "${lista.fecha}T${lista.horaInicio}",
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
        )

        val contexto = ContextoAsistencia(
            horaRegistro = ahora,
            horaInicio = horaInicio,
            horaFin = LocalDateTime.parse(
                "${lista.fecha}T${lista.horaFin}",
                DateTimeFormatter.ISO_LOCAL_DATE_TIME
            ),
            margenTarde = MARGEN_TARDE_MINUTOS,
            ubicacion = "",
            tipoRegistro = estrategiaActual?.obtenerTipo()?.valor ?: "desconocido"
        )

        // Usar el patrón State para determinar el estado correcto
        val estadoInicial = EstadoPresente()
        val resultado = estadoInicial.manejarRegistro(contexto)

        return resultado.estadoResultante
    }

    /**
     * Valida que la ubicación esté en rango
     */
    private fun validarUbicacion(ubicacion: Location): Boolean {
        val ubicacionAula = Location("aula").apply {
            latitude = GeolocalizacionServiceModel.AULA_LATITUD
            longitude = GeolocalizacionServiceModel.AULA_LONGITUD
        }

        return ubicacion.distanceTo(ubicacionAula) <= RADIO_PERMITIDO
    }
}

/**
 * Resultado completo del registro (combina State y Strategy)
 */
data class ResultadoRegistroCompleto(
    val exitoso: Boolean,
    val mensaje: String,
    val detalleId: Long? = null,
    val estadoAsistencia: EstadoAsistencia? = null,
    val tipoRegistro: TipoEstrategia? = null
)
```

---

## Integración en el Proyecto

### Modificaciones en el Controlador

**Ubicación**: `controller/AsistenciaController.kt`

```kotlin
package com.example.attendance_control_app.controller

import android.app.Activity
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.attendance_control_app.model.services.*
import com.example.attendance_control_app.model.services.estrategias.*
import com.example.attendance_control_app.model.data.AsistenciaDAOFuncional
import com.example.attendance_control_app.util.SharedPreferencesHelper

/**
 * Controlador refactorizado usando patrones State y Strategy
 */
class AsistenciaController(vistaParam: Activity) {

    companion object {
        private const val TAG = "AsistenciaController"
    }

    private val vista: Activity = vistaParam
    private val registroService: RegistroAsistenciaServiceModel
    private val asistenciaServiceModel: AsistenciaServiceModel
    private val geolocalizacionServiceModel: GeolocalizacionServiceModel
    private val qrServiceModel: QRServiceModel
    private val sharedPreferencesHelper: SharedPreferencesHelper

    // Estrategias disponibles
    private val estrategiaQR: EstrategiaQR
    private val estrategiaManual: EstrategiaManual

    init {
        val asistenciaDAO = AsistenciaDAOFuncional()
        asistenciaServiceModel = AsistenciaServiceModel(asistenciaDAO)
        geolocalizacionServiceModel = GeolocalizacionServiceModel(vista)
        qrServiceModel = QRServiceModel(vista)
        sharedPreferencesHelper = SharedPreferencesHelper(vista)

        // Inicializar servicio de registro con patrón Strategy
        registroService = RegistroAsistenciaServiceModel(asistenciaDAO)

        // Crear estrategias
        estrategiaQR = EstrategiaQR(qrServiceModel)
        estrategiaManual = EstrategiaManual(asistenciaServiceModel)
    }

    /**
     * Registra asistencia usando código manual
     * Usa EstrategiaManual
     */
    fun registrarAsistenciaManual(
        codigo: String,
        onResult: (ResultadoAsistencia) -> Unit
    ) {
        if (vista is androidx.lifecycle.LifecycleOwner) {
            vista.lifecycleScope.launch {
                try {
                    // Configurar estrategia manual
                    registroService.setEstrategia(estrategiaManual)

                    // Obtener datos necesarios
                    val (estudiante, ubicacion) = obtenerDatosEstudiante() ?: run {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Error al obtener datos del estudiante"
                        ))
                        return@launch
                    }

                    // Validar y obtener lista
                    val validacion = estrategiaManual.validar(codigo)
                    if (!validacion.valido) {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = validacion.mensaje
                        ))
                        return@launch
                    }

                    val lista = validacion.datosValidados as? ListaAsistencia ?: run {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Error al validar lista"
                        ))
                        return@launch
                    }

                    // Registrar usando el servicio con Strategy
                    val resultado = registroService.registrarAsistencia(
                        estudiante, lista, ubicacion, codigo
                    )

                    onResult(ResultadoAsistencia(
                        exitoso = resultado.exitoso,
                        mensaje = resultado.mensaje,
                        detalleId = resultado.detalleId,
                        estadoAsistencia = resultado.estadoAsistencia?.obtenerDescripcion()
                    ))

                } catch (e: Exception) {
                    Log.e(TAG, "Error en registro manual", e)
                    onResult(ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error interno: ${e.message}"
                    ))
                }
            }
        }
    }

    /**
     * Registra asistencia usando código QR
     * Usa EstrategiaQR
     */
    fun registrarAsistenciaQR(
        datosQR: DatosQR,
        onResult: (ResultadoAsistencia) -> Unit
    ) {
        if (vista is androidx.lifecycle.LifecycleOwner) {
            vista.lifecycleScope.launch {
                try {
                    // Configurar estrategia QR
                    registroService.setEstrategia(estrategiaQR)

                    // Obtener datos necesarios
                    val (estudiante, ubicacion) = obtenerDatosEstudiante() ?: run {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Error al obtener datos del estudiante"
                        ))
                        return@launch
                    }

                    // Obtener lista
                    val asistenciaDAO = AsistenciaDAOFuncional()
                    val lista = asistenciaDAO.buscarListaPorId(datosQR.listaId) ?: run {
                        onResult(ResultadoAsistencia(
                            exitoso = false,
                            mensaje = "Lista de asistencia no válida"
                        ))
                        return@launch
                    }

                    // Registrar usando el servicio con Strategy
                    val resultado = registroService.registrarAsistencia(
                        estudiante, lista, ubicacion, datosQR
                    )

                    onResult(ResultadoAsistencia(
                        exitoso = resultado.exitoso,
                        mensaje = resultado.mensaje,
                        detalleId = resultado.detalleId,
                        estadoAsistencia = resultado.estadoAsistencia?.obtenerDescripcion()
                    ))

                } catch (e: Exception) {
                    Log.e(TAG, "Error en registro QR", e)
                    onResult(ResultadoAsistencia(
                        exitoso = false,
                        mensaje = "Error interno: ${e.message}"
                    ))
                }
            }
        }
    }

    /**
     * Método auxiliar para obtener datos del estudiante y ubicación
     */
    private suspend fun obtenerDatosEstudiante(): Pair<Estudiante, Location>? {
        val usuarioId = sharedPreferencesHelper.obtenerUsuarioId()
        if (usuarioId == -1L) return null

        val estudiante = asistenciaServiceModel.buscarEstudiantePorUsuarioId(usuarioId)
            ?: return null

        val ubicacion = geolocalizacionServiceModel.obtenerUbicacionActual()
            ?: return null

        return Pair(estudiante, ubicacion)
    }

    /**
     * Clase para representar el resultado
     */
    data class ResultadoAsistencia(
        val exitoso: Boolean,
        val mensaje: String,
        val detalleId: Long? = null,
        val estadoAsistencia: String? = null
    )

    data class DatosQR(
        val listaId: Long,
        val fecha: String,
        val grupoId: Long
    )
}
```

---

## Beneficios de la Implementación

### Patrón State

#### Ventajas
1. **Extensibilidad**: Fácil agregar nuevos estados (ej: "Permiso Médico", "Excusa Académica")
2. **Comportamiento Encapsulado**: Cada estado tiene su propia lógica
3. **Transiciones Controladas**: Validación de transiciones entre estados
4. **Código Limpio**: Elimina condicionales complejos (if/else/switch)
5. **Single Responsibility**: Cada clase de estado tiene una única responsabilidad

#### Ejemplo de Extensión
```kotlin
// Agregar nuevo estado sin modificar código existente
class EstadoPermisoMedico : EstadoAsistencia {
    override fun obtenerDescripcion() = "Permiso Médico"
    override fun calcularPuntaje() = 0.8
    // ... implementación
}
```

### Patrón Strategy

#### Ventajas
1. **Flexibilidad**: Cambiar algoritmos en tiempo de ejecución
2. **Eliminación de Código Duplicado**: Lógica común centralizada
3. **Open/Closed Principle**: Abierto a extensión, cerrado a modificación
4. **Testabilidad**: Cada estrategia se puede probar independientemente
5. **Futuro**: Preparado para nuevas tecnologías (NFC, biometría, etc.)

#### Ejemplo de Extensión
```kotlin
// Agregar nueva estrategia sin modificar código existente
class EstrategiaBiometria : EstrategiaRegistroAsistencia {
    override fun obtenerNombre() = "Huella Digital"
    // ... implementación
}

// Usar en el controlador
val estrategiaBiometria = EstrategiaBiometria()
registroService.setEstrategia(estrategiaBiometria)
```

### Beneficios Combinados

1. **Mantenibilidad**: Código más organizado y fácil de mantener
2. **Escalabilidad**: Sistema preparado para crecer
3. **Separación de Responsabilidades**: Clara división entre "qué" y "cómo"
4. **Reusabilidad**: Componentes reutilizables en otras partes del sistema
5. **Claridad**: Código autodocumentado y fácil de entender

---

## Plan de Implementación

### Fase 1: Implementación del Patrón State (2-3 días)

#### Día 1: Estructura Base
- [ ] Crear interfaz `EstadoAsistencia`
- [ ] Crear enum `TipoEstadoAsistencia`
- [ ] Implementar clases de estado: `EstadoPresente`, `EstadoAusente`, `EstadoTarde`, `EstadoJustificado`
- [ ] Crear tests unitarios para cada estado

#### Día 2: Integración con Entidades
- [ ] Modificar `DetalleLista` para usar estados
- [ ] Actualizar schema de base de datos (agregar campo `estado_asistencia`)
- [ ] Migrar datos existentes (presente=true → PRESENTE, presente=false → AUSENTE)
- [ ] Actualizar DAOs para manejar estados

#### Día 3: Integración con UI
- [ ] Actualizar vistas para mostrar estados con colores
- [ ] Agregar funcionalidad de cambio de estado (para docentes)
- [ ] Actualizar reportes y estadísticas para usar puntajes de estados
- [ ] Tests de integración

### Fase 2: Implementación del Patrón Strategy (2-3 días)

#### Día 1: Estructura Base
- [ ] Crear interfaz `EstrategiaRegistroAsistencia`
- [ ] Crear enum `TipoEstrategia`
- [ ] Implementar `EstrategiaQR`
- [ ] Implementar `EstrategiaManual`
- [ ] Tests unitarios de cada estrategia

#### Día 2: Servicio Coordinador
- [ ] Crear `RegistroAsistenciaServiceModel`
- [ ] Integrar con patrón State
- [ ] Refactorizar `AsistenciaServiceModel` para delegar a estrategias
- [ ] Tests de integración entre State y Strategy

#### Día 3: Refactorización del Controlador
- [ ] Modificar `AsistenciaController` para usar el nuevo servicio
- [ ] Eliminar código duplicado
- [ ] Actualizar controladores relacionados (`QRController`)
- [ ] Tests end-to-end

### Fase 3: Testing y Documentación (1 día)

#### Testing
- [ ] Tests de regresión completos
- [ ] Tests de rendimiento
- [ ] Tests de UI
- [ ] Tests de edge cases

#### Documentación
- [ ] Actualizar documentación técnica
- [ ] Crear diagramas UML actualizados
- [ ] Documentar API de nuevos servicios
- [ ] Manual de extensión para futuros desarrolladores

### Fase 4: Preparación para Futuro (Opcional)

#### Nuevas Estrategias (Stub)
- [ ] Crear `EstrategiaNFC` (stub)
- [ ] Crear `EstrategiaBiometria` (stub)
- [ ] Documentar cómo implementar nuevas estrategias

#### Nuevos Estados (Extensión)
- [ ] Documentar cómo agregar nuevos estados
- [ ] Crear ejemplos de estados personalizados

---

## Diagramas de Secuencia

### Registro con QR usando ambos patrones

```
Estudiante    →    Vista    →    Controller    →    RegistroService    →    EstrategiaQR    →    EstadoPresente
    |                |               |                     |                      |                   |
    | Escanea QR     |               |                     |                      |                   |
    |--------------->|               |                     |                      |                   |
    |                | registrarQR() |                     |                      |                   |
    |                |-------------->|                     |                      |                   |
    |                |               | setEstrategia(QR)   |                      |                   |
    |                |               |-------------------->|                      |                   |
    |                |               |                     |                      |                   |
    |                |               | registrarAsistencia()|                     |                   |
    |                |               |-------------------->|                      |                   |
    |                |               |                     | validar(datosQR)     |                   |
    |                |               |                     |--------------------->|                   |
    |                |               |                     |       [OK]           |                   |
    |                |               |                     |<---------------------|                   |
    |                |               |                     |                      |                   |
    |                |               |                     | determinarEstado()   |                   |
    |                |               |                     |------------------------------------->|  |
    |                |               |                     |          manejarRegistro()           |  |
    |                |               |                     |<-------------------------------------|  |
    |                |               |                     |    [EstadoPresente/EstadoTarde]      |  |
    |                |               |                     |                      |                   |
    |                |               |                     | registrar()          |                   |
    |                |               |                     |--------------------->|                   |
    |                |               |                     |       [OK]           |                   |
    |                |               |                     |<---------------------|                   |
    |                |               |    [Resultado]      |                      |                   |
    |                |               |<--------------------|                      |                   |
    |                |  [Resultado]  |                     |                      |                   |
    |                |<--------------|                     |                      |                   |
    |  Confirmación  |               |                     |                      |                   |
    |<---------------|               |                     |                      |                   |
```

---

## Conclusión

La integración de los patrones **State** y **Strategy** en el Sistema de Control de Asistencia proporciona:

1. **Arquitectura Robusta**: Sistema bien estructurado y mantenible
2. **Flexibilidad**: Fácil adaptación a nuevos requisitos
3. **Extensibilidad**: Agregar funcionalidades sin modificar código existente
4. **Calidad**: Código limpio, testeable y profesional
5. **Escalabilidad**: Preparado para crecer con nuevas tecnologías

Estos patrones demuestran un diseño de software profesional y son excelentes ejemplos para un proyecto académico de Arquitectura de Software.

---

## Referencias

- Gamma, E., et al. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*
- Freeman, E., & Freeman, E. (2004). *Head First Design Patterns*
- Martin, R. C. (2017). *Clean Architecture: A Craftsman's Guide to Software Structure and Design*
- Kotlin Design Patterns: https://kotlinlang.org/docs/design-patterns.html
