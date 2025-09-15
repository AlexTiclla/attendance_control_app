# Especificaciones del Sistema de Control de Asistencia

## 1. Descripción General

El Sistema de Control de Asistencia es una aplicación móvil desarrollada en Kotlin para Android que permite gestionar la asistencia de estudiantes a clases universitarias. La aplicación está diseñada para ser utilizada por un docente específico y sus estudiantes, facilitando el registro de asistencia mediante códigos QR y geolocalización.

## 2. Arquitectura del Sistema

La aplicación sigue el patrón de arquitectura Modelo-Vista-Controlador (MVC):

### 2.1 Estructura de Paquetes

```
com.example.attendance_control_app
  ├─ model
  │   ├─ entities          // Usuario, Estudiante, Docente, Materia, Grupo, Lista_Asistencia, Detalle_Lista
  │   ├─ services          // Lógica de negocio
  │   └─ data              // Repositorios, fuentes de datos (local/remoto)
  ├─ controller
  │   ├─ auth              // Controladores de autenticación
  │   ├─ attendance        // Controladores de asistencia
  │   ├─ profile           // Controladores de perfil
  │   └─ qr                // Controladores de generación/escaneo QR
  ├─ view
  │   ├─ auth              // Actividades/Fragmentos de login/logout
  │   ├─ student           // Interfaces para estudiantes
  │   ├─ teacher           // Interfaces para docentes
  │   └─ profile           // Interfaces de perfil
  └─ util                  // Utilidades, constantes, helpers
```

## 3. Modelo de Datos

El sistema utiliza una base de datos Supabase nube con las siguientes entidades:

- **Usuario**: Información básica de usuarios (docentes y estudiantes)
- **Docente**: Información específica de docentes
- **Estudiante**: Información específica de estudiantes
- **Materia**: Asignaturas académicas
- **Grupo**: Grupos de clase con horarios específicos
- **Lista_Asistencia**: Registro de sesiones de clase
- **Detalle_Lista**: Registro individual de asistencia de estudiantes

## 4. Casos de Uso

### 4.1 Comunes

#### CU7: Inicio de Sesión
- **Actores**: Docente, Estudiante
- **Descripción**: Permite a usuarios autenticarse en el sistema
- **Flujo principal**:
  1. Usuario ingresa credenciales (codigo_docente/registro y contraseña)
  2. Sistema valida credenciales
  3. Sistema redirige al usuario a su panel correspondiente

#### CU6: Cierre de Sesión
- **Actores**: Docente, Estudiante
- **Descripción**: Permite a usuarios cerrar su sesión actual
- **Flujo principal**:
  1. Usuario selecciona opción "Cerrar sesión"
  2. Sistema elimina tokens de autenticación
  3. Sistema redirige al usuario a la pantalla de inicio

#### CU3: Actualizar Información de Perfil
- **Actores**: Docente, Estudiante
- **Descripción**: Permite modificar datos personales
- **Flujo principal**:
  1. Usuario accede a sección de perfil
  2. Usuario modifica campos (nombre, apellido, teléfono, correo)
  3. Sistema valida y guarda cambios

### 4.2 Estudiantes

#### CU1: Acceder Permisos de Geolocalización
- **Actores**: Estudiante
- **Descripción**: Solicita y gestiona permisos de ubicación
- **Flujo principal**:
  1. Sistema solicita permisos de ubicación
  2. Estudiante acepta permisos
  3. Sistema registra consentimiento

#### CU4: Escanear Código QR
- **Actores**: Estudiante
- **Descripción**: Permite registrar asistencia mediante escaneo de QR
- **Flujo principal**:
  1. Estudiante accede a función de escaneo
  2. Estudiante escanea código QR generado por docente
  3. Sistema verifica ubicación del estudiante
  4. Sistema registra asistencia con marca de tiempo y ubicación

#### CU2: Registrar Asistencia con Código
- **Actores**: Estudiante
- **Descripción**: Alternativa al escaneo QR para registrar asistencia
- **Flujo principal**:
  1. Estudiante selecciona opción de registro manual
  2. Estudiante ingresa código proporcionado por docente
  3. Sistema verifica ubicación y código
  4. Sistema registra asistencia

#### CU5: Visualizar Historial de Asistencia Propio
- **Actores**: Estudiante
- **Descripción**: Permite consultar registro histórico de asistencias
- **Flujo principal**:
  1. Estudiante accede a sección de historial
  2. Sistema muestra lista de asistencias registradas por materia/grupo
  3. Estudiante puede filtrar por fecha o materia

### 4.3 Docentes

#### CU8: Generar QR
- **Actores**: Docente
- **Descripción**: Crea código QR para una sesión de clase
- **Flujo principal**:
  1. Docente crea nueva lista de asistencia (fecha, hora inicio/fin, grupo)
  2. Sistema genera código QR único con datos de la sesión
  3. Sistema muestra QR en pantalla

#### CU9: Descargar QR
- **Actores**: Docente
- **Descripción**: Permite guardar código QR generado
- **Flujo principal**:
  1. Docente selecciona opción de descarga
  2. Sistema guarda imagen QR en almacenamiento del dispositivo
  3. Sistema confirma descarga exitosa

#### CU10: Visualizar Asistencia en Tiempo Real
- **Actores**: Docente
- **Descripción**: Monitoreo en vivo del registro de asistencias
- **Flujo principal**:
  1. Docente accede a lista de asistencia activa
  2. Sistema muestra en tiempo real estudiantes que registran asistencia
  3. Sistema actualiza contador y porcentaje de asistencia

#### CU11: Visualizar Historial de Asistencia
- **Actores**: Docente
- **Descripción**: Consulta de registros históricos de asistencia
- **Flujo principal**:
  1. Docente accede a sección de historial
  2. Sistema muestra listas de asistencia anteriores
  3. Docente selecciona lista específica para ver detalles
  4. Sistema muestra información detallada de asistentes y ausentes

## 5. Requisitos Técnicos

### 5.1 Requisitos Funcionales

- RF1: Autenticación segura de usuarios
- RF2: Generación de códigos QR con información encriptada
- RF3: Validación de geolocalización para registro de asistencia
- RF4: Sincronización con base de datos Supabase en la nube
- RF5: Gestión de perfiles de usuario
- RF6: Visualización de estadísticas de asistencia
- RF7: Exportación de datos de asistencia

### 5.2 Requisitos No Funcionales

- RNF1: Interfaz intuitiva y responsive
- RNF2: Tiempo de respuesta menor a 2 segundos
- RNF3: Manejo de estados de conectividad y sincronización con Supabase
- RNF4: Seguridad en almacenamiento de credenciales
- RNF5: Bajo consumo de batería
- RNF6: Compatibilidad con Android 8.0+

## 6. Tecnologías Utilizadas

- **Lenguaje**: Kotlin
- **Plataforma**: Android
- **Base de datos nube**: Supabase (postgres)
- **Generación/Lectura QR**: ZXing (biblioteca)
- **Geolocalización**: Google Maps API
- **Persistencia**: SharedPreferences (datos de sesión), Supabase (datos principales)
- **Networking**: HttpURLConnection o bibliotecas como OkHttp (sin frameworks)
- **UI**: Componentes nativos de Android y bibliotecas de UI

## 7. Restricciones y Consideraciones

- La aplicación está diseñada para uso exclusivo del docente solicitante
- Se requiere conexión a internet para sincronización de datos
- La precisión de geolocalización depende del dispositivo del estudiante
- El sistema no reemplaza los registros oficiales de la institución
- La información de asistencia es confidencial y de uso académico
