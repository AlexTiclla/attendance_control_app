# Implementación Fase 2: Autenticación y Gestión de Usuarios

## Descripción General

Esta fase implementa el sistema completo de autenticación y gestión de usuarios para la aplicación de Control de Asistencia, siguiendo estrictamente el patrón de arquitectura **Modelo-Vista-Controlador (MVC)** y las especificaciones definidas en la documentación del proyecto.

## Arquitectura Implementada

### Patrón MVC

La implementación sigue el patrón MVC donde:

- **Modelo**: Contiene las entidades de datos, servicios de negocio y acceso a datos
- **Vista**: Interfaces de usuario (Activities y Layouts)
- **Controlador**: Lógica de control que conecta vista y modelo

### Estructura de Paquetes

```
com.example.attendance_control_app/
├── model/
│   ├── entities/           # Entidades de datos (Usuario, Estudiante, Docente)
│   ├── services/           # Lógica de negocio (AuthService)
│   └── data/               # Acceso a datos (UsuarioDAO)
├── controller/
│   └── AuthController      # Controlador de autenticación
├── view/
│   ├── auth/               # LoginActivity
│   ├── student/            # EstudianteMainActivity
│   └── teacher/            # DocenteMainActivity
├── network/
│   └── SupabaseClient      # Cliente para conexión a Supabase
└── util/
    └── SharedPreferencesHelper # Gestión de preferencias locales
```

## Componentes Implementados

### 1. Modelo de Datos

#### Entidades Principales (`model/model.kt`)

```kotlin
@Serializable
data class Usuario(
    val id: Long? = null,
    val contrasena: String,
    val nombre: String,
    val apellido: String,
    val telefono: String? = null,
    val correo: String? = null,
    val descripcion: String? = null
)

@Serializable
data class Estudiante(
    val id: Long? = null,
    val registro: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)

@Serializable
data class Docente(
    val id: Long? = null,
    @SerialName("codigo_docente")
    val codigoDocente: String,
    @SerialName("usuario_id")
    val usuarioId: Long
)
```

#### DTOs de Autenticación

```kotlin
data class ResultadoAutenticacion(
    val exitoso: Boolean,
    val usuario: Usuario?,
    val tipoUsuario: String?, // "ESTUDIANTE" o "DOCENTE"
    val idTipoUsuario: Long?, // ID del estudiante o docente específico
    val mensaje: String?
)

data class Sesion(
    val idUsuario: Long,
    val nombreUsuario: String,
    val tipoUsuario: String,
    val idTipoUsuario: Long,
    val fechaInicio: String
)
```

### 2. Capa de Acceso a Datos

#### UsuarioDAO (`model/data/UsuarioDAO.kt`)

Implementa las operaciones de acceso a datos usando Supabase:

```kotlin
class UsuarioDAO {
    private val supabase = SupabaseClient.client
    
    suspend fun buscarUsuario(nombreUsuario: String): Usuario?
    suspend fun buscarUsuarioPorId(id: Long): Usuario?
    suspend fun buscarEstudiantePorRegistro(registro: String): Estudiante?
    suspend fun buscarDocentePorCodigo(codigoDocente: String): Docente?
    suspend fun obtenerTipoUsuario(nombreUsuario: String): Pair<String?, Long?>
    suspend fun actualizarUsuario(id: Long, nuevosDatos: Map<String, Any>): Int
}
```

**Funcionalidades Principales:**
- Búsqueda de usuarios por diferentes criterios
- Diferenciación automática entre estudiantes y docentes
- Manejo de errores y logging
- Operaciones asíncronas con corrutinas

### 3. Servicios de Negocio

#### AuthService (`model/services/AuthService.kt`)

Implementa la lógica de autenticación:

```kotlin
class AuthService {
    private val usuarioDAO = UsuarioDAO()
    
    suspend fun autenticar(nombreUsuario: String, password: String): ResultadoAutenticacion
    fun generarSesion(usuario: Usuario, tipoUsuario: String, idTipoUsuario: Long): Sesion
    fun invalidarSesion(): Boolean
    fun validarFormatoUsuario(nombreUsuario: String): Boolean
    fun validarFormatoPassword(password: String): Boolean
}
```

**Características:**
- Validación de formatos de entrada
- Autenticación segura (preparada para hashing de contraseñas)
- Generación de sesiones
- Manejo robusto de errores

### 4. Controladores

#### AuthController (`controller/AuthController.kt`)

Actúa como intermediario entre vista y modelo:

```kotlin
class AuthController(context: Context) {
    private val authService = AuthService()
    private val sharedPreferencesHelper = SharedPreferencesHelper(context)
    
    suspend fun validarLogin(usuario: String, password: String, recordarUsuario: Boolean): ResultadoAutenticacion
    fun cerrarSesion(): Boolean
    fun estaLogueado(): Boolean
    fun obtenerTipoUsuarioActual(): String?
    fun validarSesionActual(): Boolean
}
```

**Responsabilidades:**
- Orquestación del proceso de login
- Gestión de sesiones locales
- Validación de datos de entrada
- Comunicación con SharedPreferences

### 5. Gestión de Sesiones

#### SharedPreferencesHelper (`util/SharedPreferencesHelper.kt`)

Maneja el almacenamiento local de datos de sesión:

```kotlin
class SharedPreferencesHelper(context: Context) {
    fun guardarSesion(userId: Long, userName: String, userType: String, userTypeId: Long, sessionStart: String)
    fun estaLogueado(): Boolean
    fun obtenerUsuarioId(): Long
    fun obtenerTipoUsuario(): String?
    fun cerrarSesion()
    fun guardarRecordarUsuario(recordar: Boolean, username: String?)
}
```

**Funcionalidades:**
- Persistencia segura de datos de sesión
- Manejo de preferencias de "recordar usuario"
- Limpieza de datos al cerrar sesión
- Validación de integridad de sesión

### 6. Interfaces de Usuario

#### LoginActivity (`view/auth/LoginActivity.kt`)

Actividad principal de autenticación:

```kotlin
class LoginActivity : AppCompatActivity() {
    private lateinit var authController: AuthController
    
    private fun introducirCredenciales(usuario: String, password: String, recordarUsuario: Boolean)
    private fun validarCampos(): Boolean
    private fun redirigirSegunTipoUsuario(tipoUsuario: String?)
    private fun cargarUltimoUsuario()
}
```

**Características:**
- Validación en tiempo real de formatos
- Sugerencias de tipo de usuario
- Manejo de estados de carga
- Navegación automática según tipo de usuario

#### MainActivity (`MainActivity.kt`)

Punto de entrada que redirige según estado de sesión:

```kotlin
class MainActivity : AppCompatActivity() {
    private fun redirigirSegunEstadoSesion() {
        if (authController.estaLogueado() && authController.validarSesionActual()) {
            // Redirigir a actividad específica según tipo de usuario
        } else {
            // Ir al login
        }
    }
}
```

#### Actividades Principales de Usuario

- **EstudianteMainActivity**: Interfaz principal para estudiantes
- **DocenteMainActivity**: Interfaz principal para docentes

### 7. Cliente de Base de Datos

#### SupabaseClient (`network/SupabaseClient.kt`)

Configuración centralizada de Supabase:

```kotlin
object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://wrbolyhfgxmkpajwvnak.supabase.co",
        supabaseKey = "sb_publishable_q4AHLP-OadkZJnkVKnywYw_MwbFG9q8"
    ) {
        install(Postgrest)
    }
}
```

## Flujo de Autenticación

### 1. Login de Usuario

1. **Vista**: Usuario ingresa credenciales en `LoginActivity`
2. **Controlador**: `AuthController.validarLogin()` procesa la solicitud
3. **Servicio**: `AuthService.autenticar()` ejecuta lógica de negocio
4. **DAO**: `UsuarioDAO.buscarUsuario()` consulta la base de datos
5. **Sesión**: Se guarda sesión local si autenticación es exitosa
6. **Navegación**: Redirección a actividad correspondiente

### 2. Validación de Sesión

1. **Entrada**: `MainActivity` verifica sesión existente
2. **Controlador**: `AuthController.validarSesionActual()` valida datos
3. **Almacenamiento**: `SharedPreferencesHelper` verifica integridad
4. **Decisión**: Redirige a login o actividad principal según resultado

### 3. Cierre de Sesión

1. **Vista**: Usuario selecciona "Cerrar Sesión"
2. **Controlador**: `AuthController.cerrarSesion()` procesa solicitud
3. **Servicio**: `AuthService.invalidarSesion()` limpia datos de servicio
4. **Local**: `SharedPreferencesHelper.cerrarSesion()` limpia datos locales
5. **Navegación**: Redirección a `LoginActivity`

## Tipos de Usuario y Credenciales

### Estudiantes
- **Formato de usuario**: Número de registro (8+ dígitos)
- **Ejemplo**: `222010029`
- **Validación**: Solo números, mínimo 8 caracteres

### Docentes  
- **Formato de usuario**: Código de docente (alfanumérico)
- **Ejemplo**: `DOC001`
- **Validación**: Letras y números, mínimo 3 caracteres

### Contraseñas
- **Mínimo**: 4 caracteres
- **Formato actual**: Texto plano (para desarrollo)
- **Futuro**: Hash SHA-256 con salt

## Base de Datos y Seeder

### Estructura de Datos

La base de datos sigue el esquema definido en `attendance.sql`:

- **Usuario**: Datos básicos comunes
- **Estudiante**: Información específica de estudiantes (registro)
- **Docente**: Información específica de docentes (codigo_docente)
- **Materia**: Asignaturas académicas
- **Grupo**: Grupos de clase con horarios
- **Lista_Asistencia**: Sesiones de clase
- **Detalle_Lista**: Registros individuales de asistencia

### Datos de Prueba

El seeder (`documentation/seeder.sql`) crea:

- **3 docentes** con códigos DOC001, DOC002, DOC003
- **11 estudiantes** con registros 222010029-222010039  
- **5 materias** (INF552, INF342, INF354, INF270, INF280)
- **6 grupos** con horarios realistas
- **10 listas de asistencia** con datos históricos
- **29 registros de asistencia** con casos de presentes/ausentes

### Credenciales de Prueba

#### Docentes:
- `DOC001` / `password123` (Carlos González)
- `DOC002` / `docente456` (María Rodríguez)  
- `DOC003` / `profesor789` (Luis López)

#### Estudiantes:
- `222010029` / `student123` (Ana Morales)
- `222010030` / `student456` (Pedro Vargas)
- `222010031` / `student789` (Laura Jiménez)
- *(y más según seeder)*

## Manejo de Errores

### Niveles de Error

1. **Validación de Entrada**: Campos vacíos, formatos incorrectos
2. **Autenticación**: Usuario no encontrado, contraseña incorrecta
3. **Conexión**: Problemas de red, timeout de Supabase
4. **Sistema**: Errores internos, datos de sesión corruptos

### Estrategias de Manejo

- **Logging**: Registro detallado con diferentes niveles (DEBUG, INFO, WARNING, ERROR)
- **Mensajes de Usuario**: Mensajes amigables sin información técnica
- **Fallbacks**: Redirección al login en caso de errores críticos
- **Recuperación**: Limpieza automática de datos corruptos

## Configuración y Despliegue

### Prerequisitos

1. **Android Studio**: Versión Arctic Fox o superior
2. **SDK Android**: Mínimo API 24 (Android 7.0)
3. **Kotlin**: Versión 1.9.10
4. **Supabase**: Proyecto configurado con tablas creadas

### Dependencias Principales

```kotlin
// Core Android
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")

// Lifecycle
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

// Supabase
implementation("io.github.jan-tennert.supabase:postgrest-kt:1.4.7")
implementation("io.github.jan-tennert.supabase:gotrue-kt:1.4.7")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Serialization
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
```

### Configuración de Supabase

1. **URL**: `https://wrbolyhfgxmkpajwvnak.supabase.co`
2. **API Key**: Configurada en `SupabaseClient.kt`
3. **Tablas**: Creadas según `attendance.sql`
4. **Datos**: Poblados con `seeder.sql`

## Ejecución del Seeder

### Pasos para Ejecutar

1. **Acceder a Supabase**: Ir a la consola web del proyecto
2. **SQL Editor**: Abrir el editor SQL
3. **Ejecutar Seeder**: Copiar y ejecutar contenido de `seeder.sql`
4. **Verificar**: Confirmar que se crearon todos los registros

### Verificación de Datos

```sql
-- Verificar usuarios por tipo
SELECT 
    CASE 
        WHEN d.id IS NOT NULL THEN 'DOCENTE'
        WHEN e.id IS NOT NULL THEN 'ESTUDIANTE'
        ELSE 'SIN_TIPO'
    END as tipo_usuario,
    COUNT(*) as cantidad
FROM Usuario u
LEFT JOIN Docente d ON u.id = d.usuario_id
LEFT JOIN Estudiante e ON u.id = e.usuario_id
GROUP BY tipo_usuario;
```

## Próximos Pasos

### Fase 3: Gestión de Perfiles
- Implementar CU3: Actualizar Información de Perfil
- Crear `PerfilActivity` y `PerfilController`
- Validaciones de datos de perfil

### Fase 4: Registro de Asistencia (Estudiantes)
- Implementar CU1: Acceder Permisos de Geolocalización
- Implementar CU2: Registrar Asistencia con Código
- Implementar CU4: Escanear Código QR
- Implementar CU5: Visualizar Historial de Asistencia Propio

### Fase 5: Gestión de Asistencia (Docentes)
- Implementar CU8: Generar QR
- Implementar CU9: Descargar QR
- Implementar CU10: Visualizar Asistencia en Tiempo Real
- Implementar CU11: Visualizar Historial de Asistencia

## Consideraciones de Seguridad

### Implementadas
- Validación de formatos de entrada
- Almacenamiento seguro en SharedPreferences
- Logging sin exposición de contraseñas
- Validación de sesiones

### Por Implementar
- Hash de contraseñas con salt
- Tokens de autenticación con expiración
- Cifrado de datos sensibles
- Validación del lado del servidor

## Testing

### Casos de Prueba Básicos

1. **Login Exitoso**: Con cada tipo de usuario
2. **Login Fallido**: Credenciales incorrectas
3. **Validación de Formatos**: Diferentes tipos de entrada inválida
4. **Gestión de Sesiones**: Persistencia entre cierres de app
5. **Navegación**: Redirección correcta según tipo de usuario

### Datos de Prueba Disponibles

El seeder proporciona datos completos para testing:
- Múltiples usuarios de cada tipo
- Historiales de asistencia realistas
- Diferentes escenarios de presencia/ausencia
- Materias y grupos variados

## Documentación Técnica

### Archivos de Documentación

- `especificaciones.md`: Requisitos y casos de uso
- `diseño-de-clases-de-implementacion.md`: Diagramas de clases
- `attendance.sql`: Esquema de base de datos
- `seeder.sql`: Datos de prueba
- `ejecutar_seeder.md`: Instructions para poblar BD
- `implementacion_fase2_auth.md`: Este documento

### Diagramas

Los diagramas de clases de implementación están disponibles en `documentation/diagramas-clases-implementacion/` y muestran la estructura detallada de cada caso de uso.

---

*Implementación completada el 15 de septiembre de 2025*  
*Siguiendo las especificaciones del proyecto de Control de Asistencia UCB*
