# Migración de Base de Datos: Tabla de Justificaciones

## Resumen

Este documento describe los cambios necesarios en la base de datos para almacenar las justificaciones de asistencia con fotos y descripciones enviadas por los estudiantes.

**Fecha**: 2025-11-06
**Versión BD**: 2.0
**Estado**: Pendiente de Implementación

---

## Cambios Requeridos

### 1. Nueva Tabla: `justificaciones`

Se debe crear una nueva tabla para almacenar las justificaciones enviadas por los estudiantes.

#### Script SQL de Creación

```sql
CREATE TABLE justificaciones (
    id SERIAL PRIMARY KEY,
    estudiante_id INTEGER NOT NULL,
    detalle_lista_id INTEGER NOT NULL,
    foto_uri TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_justificacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Claves foráneas
    CONSTRAINT fk_justificacion_estudiante 
        FOREIGN KEY (estudiante_id) 
        REFERENCES estudiantes(id) 
        ON DELETE CASCADE,
    
    CONSTRAINT fk_justificacion_detalle 
        FOREIGN KEY (detalle_lista_id) 
        REFERENCES detalle_lista(id) 
        ON DELETE CASCADE,
    
    -- Restricciones
    CONSTRAINT check_descripcion_min_length 
        CHECK (LENGTH(descripcion) >= 10),
    
    -- Índices para mejorar el rendimiento
    CONSTRAINT unique_justificacion_por_detalle 
        UNIQUE (detalle_lista_id)
);

-- Índices adicionales
CREATE INDEX idx_justificaciones_estudiante ON justificaciones(estudiante_id);
CREATE INDEX idx_justificaciones_detalle ON justificaciones(detalle_lista_id);
CREATE INDEX idx_justificaciones_fecha ON justificaciones(fecha_justificacion);
```

---

## Estructura de la Tabla

### Campos de la Tabla `justificaciones`

| Campo | Tipo | Nulo | Descripción |
|-------|------|------|-------------|
| `id` | SERIAL | NO | Identificador único autoincremental |
| `estudiante_id` | INTEGER | NO | ID del estudiante (FK → estudiantes.id) |
| `detalle_lista_id` | INTEGER | NO | ID del detalle de lista (FK → detalle_lista.id) |
| `foto_uri` | TEXT | NO | URI o ruta de la foto/imagen de justificación |
| `descripcion` | TEXT | NO | Motivo/descripción de la justificación (mínimo 10 caracteres) |
| `fecha_justificacion` | TIMESTAMP | NO | Fecha y hora en que se envió la justificación |
| `fecha_creacion` | TIMESTAMP | NO | Fecha de creación del registro (auto) |

---

## Opciones de Almacenamiento de Imágenes

Existen varias estrategias para almacenar las imágenes de justificación:

### Opción 1: Almacenar Ruta del Archivo (Recomendado)

**Descripción**: Guardar solo la ruta/URI del archivo en la BD y almacenar las imágenes en el servidor de archivos.

**Ventajas**:
- Base de datos más ligera y rápida
- Fácil de hacer backups separados
- Mejor rendimiento en consultas
- Escalabilidad

**Desventajas**:
- Requiere gestión de archivos en el servidor
- Posible desincronización entre BD y archivos

**Implementación**:
```
- Carpeta del servidor: /uploads/justificaciones/
- Formato de nombre: justificacion_{estudiante_id}_{detalle_lista_id}_{timestamp}.jpg
- Guardar en BD: /uploads/justificaciones/justificacion_123_456_20251106153045.jpg
```

### Opción 2: Almacenar como BLOB/BYTEA

**Descripción**: Guardar la imagen directamente en la base de datos como datos binarios.

**Ventajas**:
- Todo centralizado en la BD
- Transacciones ACID para imágenes
- No hay problema de archivos perdidos

**Desventajas**:
- Base de datos más grande y lenta
- Backups más pesados
- Problemas de rendimiento con muchas imágenes

**Implementación**:
```sql
ALTER TABLE justificaciones 
ADD COLUMN foto_blob BYTEA;

-- Agregar tipo MIME para la imagen
ADD COLUMN foto_mime_type VARCHAR(50) DEFAULT 'image/jpeg';
```

### Opción 3: Almacenar en Servicio Cloud (S3, Firebase Storage)

**Descripción**: Subir imágenes a un servicio de almacenamiento en la nube y guardar solo la URL.

**Ventajas**:
- Infraestructura escalable
- CDN para carga rápida
- Gestión profesional de archivos

**Desventajas**:
- Costo adicional
- Dependencia de servicio externo
- Complejidad adicional

**Implementación**:
```
- Subir a AWS S3 / Firebase Storage
- Guardar URL en BD: https://bucket.s3.amazonaws.com/justificaciones/archivo.jpg
```

---

## Recomendación: Opción 1 (Almacenar Ruta)

Para esta aplicación, se recomienda **Opción 1** por ser la más equilibrada:

1. **Crear directorio en el servidor**:
```bash
mkdir -p /var/www/attendance_control/uploads/justificaciones
chmod 755 /var/www/attendance_control/uploads/justificaciones
```

2. **Configurar permisos en Android**:
```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.CAMERA" />
```

3. **API para subir imagen** (Backend):
```kotlin
// Endpoint: POST /api/justificaciones/upload
// Content-Type: multipart/form-data
// Body: foto (file), estudiante_id, detalle_lista_id, descripcion

fun uploadJustificacion(
    foto: MultipartFile,
    estudianteId: Int,
    detalleListaId: Int,
    descripcion: String
): JustificacionResponse {
    // 1. Validar imagen
    // 2. Generar nombre único
    // 3. Guardar archivo en /uploads/justificaciones/
    // 4. Insertar registro en BD con ruta
    // 5. Actualizar estado_asistencia a 'justificado'
}
```

---

## Relación con Otras Tablas

### Diagrama de Relaciones

```
┌─────────────────┐
│   estudiantes   │
└────────┬────────┘
         │ 1
         │
         │ N
┌────────▼──────────────┐
│   justificaciones     │
└────────┬──────────────┘
         │ 1
         │
         │ 1
┌────────▼────────┐
│  detalle_lista  │
└────────┬────────┘
         │ N
         │
         │ 1
┌────────▼────────┐
│ lista_asistencia│
└─────────────────┘
```

### Consulta para Obtener Justificaciones con Info Completa

```sql
SELECT 
    j.id,
    j.foto_uri,
    j.descripcion,
    j.fecha_justificacion,
    e.id AS estudiante_id,
    e.registro AS estudiante_registro,
    e.nombre AS estudiante_nombre,
    dl.id AS detalle_lista_id,
    dl.hora_escaneada,
    la.fecha AS fecha_lista,
    g.nombre AS grupo_nombre,
    m.nombre AS materia_nombre
FROM justificaciones j
INNER JOIN estudiantes e ON j.estudiante_id = e.id
INNER JOIN detalle_lista dl ON j.detalle_lista_id = dl.id
INNER JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
INNER JOIN grupos g ON la.grupo_id = g.id
INNER JOIN materias m ON la.materia_id = m.id
WHERE j.id = ?;
```

---

## Proceso de Migración

### Paso 1: Backup de la Base de Datos

```bash
pg_dump -U postgres -d attendance_control > backup_pre_justificaciones.sql
```

### Paso 2: Crear la Tabla

```bash
psql -U postgres -d attendance_control -f migration_justificaciones.sql
```

### Paso 3: Verificar la Creación

```sql
-- Verificar que la tabla existe
SELECT table_name 
FROM information_schema.tables 
WHERE table_name = 'justificaciones';

-- Verificar estructura
\d justificaciones

-- Verificar índices
SELECT indexname, indexdef 
FROM pg_indexes 
WHERE tablename = 'justificaciones';
```

### Paso 4: Pruebas

```sql
-- Insertar justificación de prueba
INSERT INTO justificaciones (
    estudiante_id, 
    detalle_lista_id, 
    foto_uri, 
    descripcion
) VALUES (
    1, 
    1, 
    '/uploads/justificaciones/test.jpg', 
    'Certificado médico por enfermedad'
);

-- Verificar inserción
SELECT * FROM justificaciones;

-- Verificar constraint de longitud mínima (debería fallar)
INSERT INTO justificaciones (
    estudiante_id, 
    detalle_lista_id, 
    foto_uri, 
    descripcion
) VALUES (1, 2, '/test.jpg', 'Corto'); -- Error esperado

-- Limpiar prueba
DELETE FROM justificaciones WHERE foto_uri LIKE '%test%';
```

---

## Integración con la Aplicación

### Modelo de Datos (Kotlin)

Ya creado en: `app/src/main/java/com/example/attendance_control_app/model/entities/EstadoAsistencia.kt`

```kotlin
data class Justificacion(
    val id: Int = 0,
    val estudianteId: Int,
    val detalleListaId: Int,
    val fotoUri: String,
    val descripcion: String,
    val fechaJustificacion: LocalDateTime = LocalDateTime.now()
)
```

### DAO (Data Access Object)

Crear: `app/src/main/java/com/example/attendance_control_app/model/data/JustificacionDAO.kt`

```kotlin
interface JustificacionDAO {
    fun guardarJustificacion(justificacion: Justificacion): Boolean
    fun obtenerJustificacionPorDetalleId(detalleListaId: Int): Justificacion?
    fun obtenerJustificacionesPorEstudiante(estudianteId: Int): List<Justificacion>
}
```

### Servicio

Crear: `app/src/main/java/com/example/attendance_control_app/model/services/JustificacionService.kt`

```kotlin
class JustificacionService(private val dao: JustificacionDAO) {
    
    fun enviarJustificacion(
        estudianteId: Int,
        detalleListaId: Int,
        fotoUri: String,
        descripcion: String
    ): ResultadoJustificacion {
        // 1. Validar datos
        // 2. Crear justificación
        // 3. Guardar en BD
        // 4. Actualizar estado de asistencia a 'justificado'
        // 5. Retornar resultado
    }
    
    fun obtenerJustificacion(detalleListaId: Int): Justificacion? {
        return dao.obtenerJustificacionPorDetalleId(detalleListaId)
    }
}
```

---

## Consideraciones de Seguridad

### 1. Validación de Archivos

```kotlin
fun validarImagen(uri: Uri): Boolean {
    // Validar tipo MIME
    val mimeType = contentResolver.getType(uri)
    if (mimeType !in listOf("image/jpeg", "image/png", "image/jpg")) {
        return false
    }
    
    // Validar tamaño (máximo 5MB)
    val fileSize = getFileSize(uri)
    if (fileSize > 5 * 1024 * 1024) {
        return false
    }
    
    return true
}
```

### 2. Sanitización de Nombres de Archivo

```kotlin
fun sanitizeFilename(originalName: String): String {
    return originalName
        .replace(Regex("[^a-zA-Z0-9._-]"), "_")
        .take(255)
}
```

### 3. Permisos de Acceso

- Solo el estudiante propietario puede crear justificaciones
- Solo docentes pueden ver justificaciones de sus grupos
- Implementar CORS en el servidor para imágenes

---

## Estimación de Almacenamiento

### Cálculo de Espacio

Asumiendo:
- Promedio de imagen: 2 MB
- Promedio de descripción: 200 caracteres = 200 bytes
- 100 estudiantes por semestre
- 30% de justificaciones por semestre
- 2 semestres por año

**Cálculo**:
```
Justificaciones por año = 100 estudiantes × 0.30 × 2 semestres = 60 justificaciones/año

Espacio de imágenes = 60 × 2 MB = 120 MB/año
Espacio en BD = 60 × (200 bytes + overhead) ≈ 50 KB/año

Total ≈ 120 MB/año
```

**Recomendación**: Planificar almacenamiento de al menos 500 MB para 3-4 años de datos.

---

## Mantenimiento y Limpieza

### Script de Limpieza Automática

```sql
-- Eliminar justificaciones de listas de más de 2 años
DELETE FROM justificaciones 
WHERE detalle_lista_id IN (
    SELECT dl.id 
    FROM detalle_lista dl
    INNER JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
    WHERE la.fecha < CURRENT_DATE - INTERVAL '2 years'
);

-- Opcional: Archivar antes de eliminar
INSERT INTO justificaciones_archivo 
SELECT * FROM justificaciones 
WHERE fecha_justificacion < CURRENT_DATE - INTERVAL '2 years';
```

---

## Testing

### Casos de Prueba

1. **Crear justificación válida** ✅
2. **Crear justificación con descripción corta** ❌ (debe fallar)
3. **Crear justificación duplicada para mismo detalle** ❌ (debe fallar)
4. **Obtener justificación existente** ✅
5. **Obtener justificación inexistente** ✅ (debe retornar null)
6. **Actualizar estado de asistencia al justificar** ✅
7. **Cargar foto en diálogo del docente** ✅

---

## Conclusión

La implementación de la tabla de justificaciones con almacenamiento de imágenes en el servidor (Opción 1) proporciona:

- ✅ Gestión eficiente de justificaciones
- ✅ Integridad referencial con estudiantes y detalles de lista
- ✅ Almacenamiento escalable de imágenes
- ✅ Consultas optimizadas con índices
- ✅ Restricciones de integridad adecuadas
- ✅ Fácil mantenimiento y limpieza

**Próximos Pasos**:
1. Ejecutar el script de migración en el servidor
2. Configurar el directorio de uploads
3. Implementar JustificacionDAO y JustificacionService
4. Conectar JustificarAsistenciaView con el servicio
5. Actualizar DetalleListaView para cargar justificaciones reales
6. Realizar pruebas end-to-end

---

**Versión**: 1.0  
**Autor**: Equipo de Desarrollo  
**Fecha**: 2025-11-06  
**Estado**: ✅ Documentado - Pendiente de Implementación

