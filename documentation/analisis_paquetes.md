# Análisis de Arquitectura: Identificación de Paquetes Funcionales

## 1. Paquetes Funcionales Propuestos

Basado en los casos de uso del sistema de control de asistencia, se proponen los siguientes paquetes funcionales:

### 1.1 Autenticación
- **Descripción**: Gestiona el acceso seguro al sistema
- **Casos de uso**:
  - CU7: Inicio de sesión
  - CU6: Cierre de sesión

### 1.2 Gestión de Asistencia
- **Descripción**: Maneja el registro y control de asistencia
- **Casos de uso**:
  - CU2: Registrar asistencia con código
  - CU4: Escanear código QR
  - CU10: Visualizar asistencia en tiempo real

### 1.3 Gestión de Perfiles
- **Descripción**: Administra la información de usuarios
- **Casos de uso**:
  - CU3: Actualizar información de perfil

### 1.4 Gestión de QR
- **Descripción**: Genera y procesa códigos QR para asistencia
- **Casos de uso**:
  - CU8: Generar QR
  - CU9: Descargar QR

### 1.5 Historial y Reportes
- **Descripción**: Proporciona acceso a registros históricos
- **Casos de uso**:
  - CU5: Visualizar historial de asistencia propio (estudiante)
  - CU11: Visualizar historial de asistencia (docente)

### 1.6 Geolocalización
- **Descripción**: Gestiona la ubicación del estudiante
- **Casos de uso**:
  - CU1: Acceder permisos de geolocalización

## 2. Diagrama de Paquetes Funcionales

```
+---------------------------+       +---------------------------+
|      Autenticación        |------>|   Gestión de Perfiles     |
|                           |       |                           |
|  - Inicio de sesión       |       |  - Actualizar perfil      |
|  - Cierre de sesión       |       |                           |
+---------------------------+       +---------------------------+
          |                                     ^
          v                                     |
+---------------------------+       +---------------------------+
|   Gestión de Asistencia   |<------|    Gestión de QR         |
|                           |       |                           |
|  - Registrar con código   |       |  - Generar QR            |
|  - Escanear QR            |       |  - Descargar QR          |
|  - Monitoreo tiempo real  |       |                           |
+---------------------------+       +---------------------------+
          |                                     ^
          v                                     |
+---------------------------+       +---------------------------+
|  Historial y Reportes     |       |    Geolocalización       |
|                           |       |                           |
|  - Historial estudiante   |       |  - Gestión de permisos   |
|  - Historial docente      |       |  - Validación ubicación  |
+---------------------------+       +---------------------------+
```

## 3. Operaciones por Paquete Funcional

### 3.1 Autenticación
- **validarCredenciales**(usuario, contraseña): Boolean
- **iniciarSesion**(tipoUsuario): Session
- **cerrarSesion**(): void
- **recuperarContraseña**(correo): Boolean

### 3.2 Gestión de Asistencia
- **registrarAsistenciaManual**(codigo, estudiante, ubicacion): ResultadoAsistencia
- **registrarAsistenciaQR**(datosQR, estudiante, ubicacion): ResultadoAsistencia
- **verificarAsistencia**(estudiante, listaAsistencia): Boolean
- **contarAsistentes**(listaAsistencia): Integer
- **calcularPorcentajeAsistencia**(listaAsistencia): Float

### 3.3 Gestión de Perfiles
- **actualizarDatosUsuario**(usuario, nuevosDatos): ResultadoActualizacion
- **cambiarContraseña**(usuario, contraseñaActual, nuevaContraseña): Boolean
- **obtenerPerfilUsuario**(idUsuario): PerfilUsuario

### 3.4 Gestión de QR
- **generarCodigoQR**(datosLista): ImagenQR
- **descargarQR**(codigoQR): ResultadoDescarga
- **validarQR**(datosQR): ResultadoValidacion
- **encriptarDatosQR**(datos): DatosEncriptados
- **desencriptarDatosQR**(datosEncriptados): DatosOriginales

### 3.5 Historial y Reportes
- **obtenerHistorialEstudiante**(estudiante, filtros): ListaAsistencias
- **obtenerHistorialGrupo**(grupo, filtros): ListaAsistencias
- **generarReporteAsistencia**(grupo, periodo): Reporte
- **filtrarAsistenciasPorFecha**(fechaInicio, fechaFin): ListaAsistencias
- **filtrarAsistenciasPorMateria**(materia): ListaAsistencias

### 3.6 Geolocalización
- **solicitarPermisosUbicacion**(): ResultadoPermisos
- **obtenerUbicacionActual**(): Ubicacion
- **validarUbicacionEnRango**(ubicacionActual, ubicacionClase, radioPermitido): Boolean
- **calcularDistancia**(ubicacion1, ubicacion2): Float

## 4. Relación entre Paquetes Funcionales

| Paquete | Depende de |
|---------|------------|
| Autenticación | - |
| Gestión de Perfiles | Autenticación |
| Gestión de Asistencia | Autenticación, Geolocalización, Gestión de QR |
| Gestión de QR | - |
| Historial y Reportes | Gestión de Asistencia |
| Geolocalización | - |

## 5. Justificación de la División en Paquetes

### 5.1 Cohesión
Cada paquete agrupa funcionalidades relacionadas que comparten un propósito común, maximizando la cohesión interna.

### 5.2 Acoplamiento
Se minimiza la dependencia entre paquetes, facilitando el desarrollo y mantenimiento independiente.

### 5.3 Reusabilidad
Paquetes como Geolocalización y Gestión de QR están diseñados para ser potencialmente reutilizados en otras partes del sistema o en futuras aplicaciones.

### 5.4 Mantenibilidad
Los cambios en un paquete tienen un impacto limitado en otros, mejorando la capacidad de mantenimiento del sistema.

## 6. Consideraciones para la Implementación

Este análisis de paquetes funcionales es conceptual y sirve como base para la posterior fase de diseño. Durante el diseño técnico, estos paquetes se traducirán a una arquitectura MVC (Modelo-Vista-Controlador) donde:

- Los **paquetes funcionales** definen "qué hace" el sistema
- La **arquitectura técnica** (MVC) define "cómo lo hace"

La estructura de carpetas y clases en el código no necesariamente reflejará exactamente estos paquetes funcionales, sino que seguirá el patrón MVC con las capas de modelo, vista y controlador.
