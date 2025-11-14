# Migración de Base de Datos: Patrón State

## Índice
1. [Resumen Ejecutivo](#resumen-ejecutivo)
2. [Análisis del Esquema Actual](#análisis-del-esquema-actual)
3. [Diseño del Nuevo Esquema](#diseño-del-nuevo-esquema)
4. [Plan de Migración](#plan-de-migración)
5. [Scripts SQL](#scripts-sql)
6. [Migración de Datos](#migración-de-datos)
7. [Validación y Testing](#validación-y-testing)
8. [Rollback](#rollback)
9. [Actualización del Código](#actualización-del-código)
10. [Checklist de Implementación](#checklist-de-implementación)

---

## Resumen Ejecutivo

### Objetivo
Migrar la tabla `detalle_lista` de Supabase (PostgreSQL) para soportar el patrón de diseño State, reemplazando el campo booleano `presente` por un campo `estado_asistencia` que puede tener múltiples valores.

### Cambios Principales
- **Campo a eliminar**: `presente` (BOOLEAN)
- **Campo a agregar**: `estado_asistencia` (VARCHAR/TEXT)
- **Valores permitidos**: `'presente'`, `'ausente'`, `'tarde'`, `'justificado'`
- **Migración de datos**: `presente = true` → `'presente'`, `presente = false` → `'ausente'`

### Duración Estimada
- **Preparación**: 30 minutos
- **Ejecución de migración**: 10 minutos
- **Validación**: 20 minutos
- **Total**: ~1 hora

### Riesgo
**MEDIO** - Hay datos existentes que requieren migración, pero el proceso es reversible.

---

## Análisis del Esquema Actual

### Tabla: `detalle_lista`

#### Esquema Actual (Inferido)
```sql
CREATE TABLE IF NOT EXISTS detalle_lista (
    id BIGSERIAL PRIMARY KEY,
    presente BOOLEAN NOT NULL DEFAULT FALSE,
    lugar VARCHAR(255) NOT NULL,
    hora_escaneada TIMESTAMP NOT NULL,
    estudiante_id BIGINT NOT NULL,
    lista_asistencia_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),

    FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
    FOREIGN KEY (lista_asistencia_id) REFERENCES lista_asistencia(id)
);
```

#### Estructura en Código Kotlin
```kotlin
@Serializable
data class DetalleListaResponse(
    val id: Long,
    val presente: Boolean,  // <-- Campo actual
    val lugar: String,
    val hora_escaneada: String,
    val estudiante_id: Long,
    val lista_asistencia_id: Long
)
```

### Problemas Identificados

1. **Limitación de Estados**: Solo puede representar dos estados (presente/ausente)
2. **Sin Semántica Rica**: No diferencia entre "tarde", "justificado", etc.
3. **Difícil Extensión**: Agregar nuevos estados requiere cambios estructurales
4. **Sin Metadatos**: No hay información adicional sobre el tipo de asistencia

---

## Diseño del Nuevo Esquema

### Tabla: `detalle_lista` (Actualizada)

#### Nuevo Esquema
```sql
CREATE TABLE IF NOT EXISTS detalle_lista (
    id BIGSERIAL PRIMARY KEY,
    estado_asistencia VARCHAR(20) NOT NULL DEFAULT 'ausente',
    lugar VARCHAR(255) NOT NULL,
    hora_escaneada TIMESTAMP NOT NULL,
    estudiante_id BIGINT NOT NULL,
    lista_asistencia_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),

    -- Constraint para validar valores permitidos
    CONSTRAINT chk_estado_asistencia
        CHECK (estado_asistencia IN ('presente', 'ausente', 'tarde', 'justificado')),

    FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
    FOREIGN KEY (lista_asistencia_id) REFERENCES lista_asistencia(id)
);
```

#### Índices Recomendados
```sql
-- Índice para consultas por estado
CREATE INDEX IF NOT EXISTS idx_detalle_lista_estado
    ON detalle_lista(estado_asistencia);

-- Índice compuesto para consultas frecuentes
CREATE INDEX IF NOT EXISTS idx_detalle_lista_estudiante_estado
    ON detalle_lista(estudiante_id, estado_asistencia);

-- Índice para reportes por lista
CREATE INDEX IF NOT EXISTS idx_detalle_lista_lista_estado
    ON detalle_lista(lista_asistencia_id, estado_asistencia);
```

### Justificación del Diseño

1. **VARCHAR(20)**: Suficiente para los valores actuales y futuros
2. **NOT NULL**: Siempre debe tener un estado
3. **DEFAULT 'ausente'**: Estado inicial lógico
4. **CHECK Constraint**: Garantiza integridad de datos a nivel de BD
5. **updated_at**: Permite auditoría de cambios de estado

---

## Plan de Migración

### Estrategia: Migración con Columna Temporal

Esta estrategia minimiza el downtime y permite rollback seguro.

#### Fases de Migración

```
FASE 1: Preparación
├── Backup de datos
├── Análisis de datos existentes
└── Validación de conexiones

FASE 2: Adición de Nueva Columna
├── Agregar columna estado_asistencia
├── Mantener columna presente
└── Crear índices

FASE 3: Migración de Datos
├── Copiar datos de presente → estado_asistencia
├── Validar migración
└── Verificar integridad

FASE 4: Limpieza
├── Eliminar columna presente
├── Actualizar constraints
└── Optimizar tabla

FASE 5: Validación Final
├── Tests de integridad
├── Tests de rendimiento
└── Validación de aplicación
```

### Cronograma Detallado

| Fase | Actividad | Duración | Downtime |
|------|-----------|----------|----------|
| 1 | Backup completo | 5 min | No |
| 2 | Agregar columna nueva | 2 min | No |
| 2 | Crear índices | 3 min | No |
| 3 | Migrar datos | 5 min | No |
| 3 | Validar datos | 5 min | No |
| 4 | Eliminar columna antigua | 2 min | Sí (30s) |
| 5 | Validación final | 10 min | No |

**Downtime Total Estimado**: 30 segundos

---

## Scripts SQL

### Script 1: Backup y Análisis

```sql
-- ============================================
-- SCRIPT 1: BACKUP Y ANÁLISIS
-- ============================================

-- 1.1 Crear tabla de backup
CREATE TABLE IF NOT EXISTS detalle_lista_backup_20250104 AS
SELECT * FROM detalle_lista;

-- 1.2 Verificar backup
SELECT COUNT(*) as total_registros_backup
FROM detalle_lista_backup_20250104;

-- 1.3 Análisis de datos actuales
SELECT
    presente,
    COUNT(*) as cantidad,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (), 2) as porcentaje
FROM detalle_lista
GROUP BY presente
ORDER BY presente;

-- 1.4 Verificar integridad referencial
SELECT
    dl.id,
    dl.estudiante_id,
    dl.lista_asistencia_id,
    e.id IS NOT NULL as estudiante_existe,
    la.id IS NOT NULL as lista_existe
FROM detalle_lista dl
LEFT JOIN estudiante e ON dl.estudiante_id = e.id
LEFT JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
WHERE e.id IS NULL OR la.id IS NULL;

-- Si el resultado anterior muestra registros, hay problemas de integridad
```

### Script 2: Agregar Nueva Columna

```sql
-- ============================================
-- SCRIPT 2: AGREGAR NUEVA COLUMNA
-- ============================================

-- 2.1 Agregar columna estado_asistencia (nullable inicialmente)
ALTER TABLE detalle_lista
ADD COLUMN estado_asistencia VARCHAR(20);

-- 2.2 Verificar que la columna se agregó
SELECT
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'detalle_lista'
  AND column_name IN ('presente', 'estado_asistencia');

-- 2.3 Agregar columna updated_at si no existe
ALTER TABLE detalle_lista
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT NOW();

-- 2.4 Verificar estado de la tabla
SELECT COUNT(*) as total_registros FROM detalle_lista;
SELECT COUNT(*) as registros_con_estado_null
FROM detalle_lista
WHERE estado_asistencia IS NULL;
```

### Script 3: Migración de Datos

```sql
-- ============================================
-- SCRIPT 3: MIGRACIÓN DE DATOS
-- ============================================

-- 3.1 Migrar datos de presente → estado_asistencia
-- Usar transacción para seguridad
BEGIN;

-- Actualizar registros presentes
UPDATE detalle_lista
SET estado_asistencia = 'presente',
    updated_at = NOW()
WHERE presente = TRUE
  AND estado_asistencia IS NULL;

-- Verificar actualización de presentes
SELECT COUNT(*) as registros_actualizados_presente
FROM detalle_lista
WHERE estado_asistencia = 'presente';

-- Actualizar registros ausentes
UPDATE detalle_lista
SET estado_asistencia = 'ausente',
    updated_at = NOW()
WHERE presente = FALSE
  AND estado_asistencia IS NULL;

-- Verificar actualización de ausentes
SELECT COUNT(*) as registros_actualizados_ausente
FROM detalle_lista
WHERE estado_asistencia = 'ausente';

-- Verificar que no queden registros sin migrar
SELECT COUNT(*) as registros_sin_migrar
FROM detalle_lista
WHERE estado_asistencia IS NULL;

-- Si el conteo anterior es 0, hacer COMMIT
-- Si hay registros sin migrar, hacer ROLLBACK y revisar
COMMIT;

-- 3.2 Validación cruzada
SELECT
    presente,
    estado_asistencia,
    COUNT(*) as cantidad
FROM detalle_lista
GROUP BY presente, estado_asistencia
ORDER BY presente, estado_asistencia;

-- Resultado esperado:
-- presente | estado_asistencia | cantidad
-- ---------|-------------------|----------
-- FALSE    | ausente          | X
-- TRUE     | presente         | Y
```

### Script 4: Agregar Constraints e Índices

```sql
-- ============================================
-- SCRIPT 4: CONSTRAINTS E ÍNDICES
-- ============================================

-- 4.1 Hacer la columna NOT NULL
ALTER TABLE detalle_lista
ALTER COLUMN estado_asistencia SET NOT NULL;

-- 4.2 Establecer valor por defecto
ALTER TABLE detalle_lista
ALTER COLUMN estado_asistencia SET DEFAULT 'ausente';

-- 4.3 Agregar CHECK constraint
ALTER TABLE detalle_lista
ADD CONSTRAINT chk_estado_asistencia
CHECK (estado_asistencia IN ('presente', 'ausente', 'tarde', 'justificado'));

-- 4.4 Crear índices
CREATE INDEX IF NOT EXISTS idx_detalle_lista_estado
    ON detalle_lista(estado_asistencia);

CREATE INDEX IF NOT EXISTS idx_detalle_lista_estudiante_estado
    ON detalle_lista(estudiante_id, estado_asistencia);

CREATE INDEX IF NOT EXISTS idx_detalle_lista_lista_estado
    ON detalle_lista(lista_asistencia_id, estado_asistencia);

-- 4.5 Verificar índices creados
SELECT
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename = 'detalle_lista'
  AND indexname LIKE 'idx_detalle_lista_%';

-- 4.6 Verificar constraints
SELECT
    conname as constraint_name,
    contype as constraint_type,
    pg_get_constraintdef(oid) as definition
FROM pg_constraint
WHERE conrelid = 'detalle_lista'::regclass;
```

### Script 5: Eliminar Columna Antigua

```sql
-- ============================================
-- SCRIPT 5: ELIMINAR COLUMNA ANTIGUA
-- ============================================
-- ⚠️ ADVERTENCIA: Este paso es IRREVERSIBLE sin el backup
-- ⚠️ Asegúrate de haber validado la migración antes de ejecutar

-- 5.1 Última verificación antes de eliminar
SELECT
    COUNT(*) as total_registros,
    COUNT(CASE WHEN estado_asistencia = 'presente' THEN 1 END) as presentes,
    COUNT(CASE WHEN estado_asistencia = 'ausente' THEN 1 END) as ausentes,
    COUNT(CASE WHEN estado_asistencia = 'tarde' THEN 1 END) as tardes,
    COUNT(CASE WHEN estado_asistencia = 'justificado' THEN 1 END) as justificados
FROM detalle_lista;

-- 5.2 Comparar con backup
WITH backup_stats AS (
    SELECT
        COUNT(CASE WHEN presente = TRUE THEN 1 END) as presentes_backup,
        COUNT(CASE WHEN presente = FALSE THEN 1 END) as ausentes_backup
    FROM detalle_lista_backup_20250104
),
current_stats AS (
    SELECT
        COUNT(CASE WHEN estado_asistencia = 'presente' THEN 1 END) as presentes_actual,
        COUNT(CASE WHEN estado_asistencia = 'ausente' THEN 1 END) as ausentes_actual
    FROM detalle_lista
)
SELECT
    b.presentes_backup,
    c.presentes_actual,
    b.presentes_backup = c.presentes_actual as presentes_ok,
    b.ausentes_backup,
    c.ausentes_actual,
    b.ausentes_backup = c.ausentes_actual as ausentes_ok
FROM backup_stats b, current_stats c;

-- 5.3 Si todas las validaciones son correctas, eliminar columna
-- ⚠️ SOLO EJECUTAR SI LAS VALIDACIONES ANTERIORES SON CORRECTAS
ALTER TABLE detalle_lista
DROP COLUMN presente;

-- 5.4 Verificar que la columna fue eliminada
SELECT
    column_name,
    data_type
FROM information_schema.columns
WHERE table_name = 'detalle_lista'
ORDER BY ordinal_position;

-- 5.5 VACUUM para optimizar la tabla
VACUUM ANALYZE detalle_lista;
```

### Script 6: Validación Final

```sql
-- ============================================
-- SCRIPT 6: VALIDACIÓN FINAL
-- ============================================

-- 6.1 Verificar estructura final
SELECT
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'detalle_lista'
ORDER BY ordinal_position;

-- 6.2 Estadísticas de datos
SELECT
    estado_asistencia,
    COUNT(*) as cantidad,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (), 2) as porcentaje,
    MIN(hora_escaneada) as primera_asistencia,
    MAX(hora_escaneada) as ultima_asistencia
FROM detalle_lista
GROUP BY estado_asistencia
ORDER BY cantidad DESC;

-- 6.3 Verificar integridad referencial
SELECT
    COUNT(*) as registros_huerfanos
FROM detalle_lista dl
LEFT JOIN estudiante e ON dl.estudiante_id = e.id
LEFT JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
WHERE e.id IS NULL OR la.id IS NULL;

-- 6.4 Test de performance en índices
EXPLAIN ANALYZE
SELECT COUNT(*)
FROM detalle_lista
WHERE estado_asistencia = 'presente';

-- 6.5 Test de performance en consultas compuestas
EXPLAIN ANALYZE
SELECT
    e.nombre,
    e.apellido,
    dl.estado_asistencia,
    dl.hora_escaneada
FROM detalle_lista dl
JOIN estudiante e ON dl.estudiante_id = e.id
WHERE dl.estado_asistencia = 'presente'
  AND dl.lista_asistencia_id = 1
ORDER BY dl.hora_escaneada DESC;

-- 6.6 Tamaño de la tabla
SELECT
    pg_size_pretty(pg_total_relation_size('detalle_lista')) as tamano_total,
    pg_size_pretty(pg_relation_size('detalle_lista')) as tamano_tabla,
    pg_size_pretty(pg_indexes_size('detalle_lista')) as tamano_indices;
```

---

## Migración de Datos

### Reglas de Migración

| Valor Antiguo | Valor Nuevo | Justificación |
|---------------|-------------|---------------|
| `presente = TRUE` | `estado_asistencia = 'presente'` | Mapeo directo |
| `presente = FALSE` | `estado_asistencia = 'ausente'` | Mapeo directo |
| `NULL` (si existe) | `estado_asistencia = 'ausente'` | Por defecto |

### Casos Especiales

#### Caso 1: Registros con Hora Tardía
```sql
-- Opcional: Identificar registros que llegaron tarde
-- (después de 15 minutos del inicio de la clase)
SELECT
    dl.id,
    dl.hora_escaneada,
    la.hora_inicio,
    la.fecha,
    EXTRACT(EPOCH FROM (
        dl.hora_escaneada::timestamp -
        (la.fecha || ' ' || la.hora_inicio)::timestamp
    )) / 60 as minutos_retraso
FROM detalle_lista dl
JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
WHERE dl.presente = TRUE
  AND EXTRACT(EPOCH FROM (
      dl.hora_escaneada::timestamp -
      (la.fecha || ' ' || la.hora_inicio)::timestamp
  )) / 60 > 15;

-- Si se desea marcar como 'tarde' estos registros
-- (Ejecutar SOLO si se requiere esta lógica)
UPDATE detalle_lista dl
SET estado_asistencia = 'tarde'
FROM lista_asistencia la
WHERE dl.lista_asistencia_id = la.id
  AND dl.presente = TRUE
  AND EXTRACT(EPOCH FROM (
      dl.hora_escaneada::timestamp -
      (la.fecha || ' ' || la.hora_inicio)::timestamp
  )) / 60 > 15;
```

### Validación de Migración de Datos

#### Test 1: Conteo Total
```sql
-- Verificar que no se perdieron registros
SELECT
    (SELECT COUNT(*) FROM detalle_lista_backup_20250104) as backup_count,
    (SELECT COUNT(*) FROM detalle_lista) as current_count,
    (SELECT COUNT(*) FROM detalle_lista_backup_20250104) =
    (SELECT COUNT(*) FROM detalle_lista) as counts_match;
```

#### Test 2: Integridad de Mapeo
```sql
-- Verificar que todos los TRUE se convirtieron en 'presente'
SELECT
    COUNT(*) as discrepancias
FROM detalle_lista dl
JOIN detalle_lista_backup_20250104 dlb ON dl.id = dlb.id
WHERE dlb.presente = TRUE
  AND dl.estado_asistencia != 'presente';

-- Verificar que todos los FALSE se convirtieron en 'ausente'
SELECT
    COUNT(*) as discrepancias
FROM detalle_lista dl
JOIN detalle_lista_backup_20250104 dlb ON dl.id = dlb.id
WHERE dlb.presente = FALSE
  AND dl.estado_asistencia != 'ausente';
```

#### Test 3: Checksums
```sql
-- Generar checksum de datos críticos
SELECT
    MD5(string_agg(
        CONCAT(id, estudiante_id, lista_asistencia_id)::text,
        '|'
        ORDER BY id
    )) as checksum_backup
FROM detalle_lista_backup_20250104;

SELECT
    MD5(string_agg(
        CONCAT(id, estudiante_id, lista_asistencia_id)::text,
        '|'
        ORDER BY id
    )) as checksum_actual
FROM detalle_lista;

-- Los checksums deben ser iguales
```

---

## Validación y Testing

### Tests de Integridad

```sql
-- Test Suite de Integridad de Datos
-- Ejecutar todos estos tests y verificar que retornen 0 o TRUE

-- Test 1: No hay valores NULL en estado_asistencia
SELECT
    COUNT(*) as registros_null,
    CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM detalle_lista
WHERE estado_asistencia IS NULL;

-- Test 2: Solo valores permitidos
SELECT
    COUNT(*) as valores_invalidos,
    CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM detalle_lista
WHERE estado_asistencia NOT IN ('presente', 'ausente', 'tarde', 'justificado');

-- Test 3: Integridad referencial con estudiante
SELECT
    COUNT(*) as referencias_rotas,
    CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM detalle_lista dl
LEFT JOIN estudiante e ON dl.estudiante_id = e.id
WHERE e.id IS NULL;

-- Test 4: Integridad referencial con lista_asistencia
SELECT
    COUNT(*) as referencias_rotas,
    CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM detalle_lista dl
LEFT JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
WHERE la.id IS NULL;

-- Test 5: Timestamps válidos
SELECT
    COUNT(*) as timestamps_invalidos,
    CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM detalle_lista
WHERE hora_escaneada IS NULL
   OR created_at IS NULL
   OR updated_at IS NULL;

-- Test 6: Índices existen
SELECT
    COUNT(*) as indices_faltantes,
    CASE WHEN COUNT(*) = 3 THEN 'PASS' ELSE 'FAIL' END as resultado
FROM pg_indexes
WHERE tablename = 'detalle_lista'
  AND indexname LIKE 'idx_detalle_lista_%';
```

### Tests de Performance

```sql
-- Test de performance: Consulta por estado
EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)
SELECT COUNT(*)
FROM detalle_lista
WHERE estado_asistencia = 'presente';

-- Test de performance: Consulta compuesta
EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)
SELECT
    e.nombre,
    dl.estado_asistencia,
    COUNT(*) as total
FROM detalle_lista dl
JOIN estudiante e ON dl.estudiante_id = e.id
WHERE dl.lista_asistencia_id = 1
GROUP BY e.nombre, dl.estado_asistencia;

-- Verificar que los índices se están usando
-- Buscar "Index Scan" en el plan de ejecución
```

### Tests de Aplicación

Ejecutar estos tests desde la aplicación Kotlin:

```kotlin
// Test 1: Lectura de estados
suspend fun testLecturaEstados() {
    val detalles = asistenciaDAO.obtenerDetallesPorEstudiante(1L)
    assert(detalles.all { it.estadoAsistencia in listOf("presente", "ausente", "tarde", "justificado") })
}

// Test 2: Inserción con nuevo estado
suspend fun testInsercionNuevoEstado() {
    val detalle = DetalleLista(
        estadoAsistencia = "presente",
        lugar = "Aula 101",
        horaEscaneada = LocalDateTime.now().toString(),
        estudianteId = 1L,
        listaAsistenciaId = 1L
    )
    val id = asistenciaDAO.guardarDetalleLista(detalle)
    assert(id != null)
}

// Test 3: Actualización de contador
suspend fun testActualizacionContador() {
    asistenciaDAO.actualizarContadorAsistencia(1L)
    val lista = asistenciaDAO.buscarListaPorId(1L)
    assert(lista != null)
}
```

---

## Rollback

### Plan de Rollback

En caso de que la migración falle o se detecten problemas, seguir estos pasos:

#### Rollback Nivel 1: Antes de Eliminar Columna `presente`

```sql
-- Si la migración de datos falló pero la columna presente aún existe
BEGIN;

-- 1. Limpiar datos migrados erróneamente
UPDATE detalle_lista
SET estado_asistencia = NULL;

-- 2. Eliminar constraints
ALTER TABLE detalle_lista
DROP CONSTRAINT IF EXISTS chk_estado_asistencia;

-- 3. Eliminar índices
DROP INDEX IF EXISTS idx_detalle_lista_estado;
DROP INDEX IF EXISTS idx_detalle_lista_estudiante_estado;
DROP INDEX IF EXISTS idx_detalle_lista_lista_estado;

-- 4. Eliminar columna
ALTER TABLE detalle_lista
DROP COLUMN IF EXISTS estado_asistencia;

ALTER TABLE detalle_lista
DROP COLUMN IF EXISTS updated_at;

COMMIT;

-- 5. Verificar que se volvió al estado original
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'detalle_lista';
```

#### Rollback Nivel 2: Después de Eliminar Columna `presente`

```sql
-- Si ya se eliminó la columna presente, usar el backup
BEGIN;

-- 1. Eliminar tabla actual
DROP TABLE IF EXISTS detalle_lista;

-- 2. Renombrar backup a tabla original
ALTER TABLE detalle_lista_backup_20250104
RENAME TO detalle_lista;

-- 3. Recrear índices originales si es necesario
CREATE INDEX IF NOT EXISTS idx_detalle_lista_estudiante
    ON detalle_lista(estudiante_id);

CREATE INDEX IF NOT EXISTS idx_detalle_lista_lista
    ON detalle_lista(lista_asistencia_id);

-- 4. Verificar integridad
SELECT COUNT(*) FROM detalle_lista;

COMMIT;

-- 5. VACUUM
VACUUM ANALYZE detalle_lista;
```

#### Script de Rollback Completo

```sql
-- ============================================
-- SCRIPT DE ROLLBACK COMPLETO
-- ============================================
-- Usar solo en caso de emergencia

BEGIN;

-- Paso 1: Verificar que existe el backup
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_name = 'detalle_lista_backup_20250104'
    ) THEN
        RAISE EXCEPTION 'ERROR: No existe tabla de backup';
    END IF;
END $$;

-- Paso 2: Renombrar tabla actual (por si acaso)
ALTER TABLE detalle_lista RENAME TO detalle_lista_failed_migration;

-- Paso 3: Restaurar desde backup
CREATE TABLE detalle_lista AS
SELECT * FROM detalle_lista_backup_20250104;

-- Paso 4: Recrear constraints e índices originales
ALTER TABLE detalle_lista
ADD PRIMARY KEY (id);

ALTER TABLE detalle_lista
ADD CONSTRAINT fk_detalle_lista_estudiante
    FOREIGN KEY (estudiante_id) REFERENCES estudiante(id);

ALTER TABLE detalle_lista
ADD CONSTRAINT fk_detalle_lista_lista
    FOREIGN KEY (lista_asistencia_id) REFERENCES lista_asistencia(id);

CREATE INDEX idx_detalle_lista_estudiante
    ON detalle_lista(estudiante_id);

CREATE INDEX idx_detalle_lista_lista
    ON detalle_lista(lista_asistencia_id);

-- Paso 5: Verificar datos
SELECT
    (SELECT COUNT(*) FROM detalle_lista_backup_20250104) as backup_count,
    (SELECT COUNT(*) FROM detalle_lista) as restored_count,
    (SELECT COUNT(*) FROM detalle_lista_backup_20250104) =
    (SELECT COUNT(*) FROM detalle_lista) as match;

-- Si todo está bien, hacer COMMIT
COMMIT;

-- Paso 6: Limpiar
-- DROP TABLE detalle_lista_failed_migration;  -- Solo después de verificar
```

---

## Actualización del Código

### 1. Actualizar Entidad DetalleLista

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/entities/DetalleLista.kt`

```kotlin
package com.example.attendance_control_app.model.entities

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class DetalleLista(
    val id: Long? = null,

    // CAMBIO: Reemplazar campo presente por estado_asistencia
    @SerialName("estado_asistencia")
    val estadoAsistencia: String = "ausente",  // Valores: presente, ausente, tarde, justificado

    val lugar: String,
    @SerialName("hora_escaneada")
    val horaEscaneada: String,
    @SerialName("estudiante_id")
    val estudianteId: Long,
    @SerialName("lista_asistencia_id")
    val listaAsistenciaId: Long
)
```

### 2. Actualizar DetalleListaResponse en DAO

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/data/AsistenciaDAOFuncional.kt`

```kotlin
@Serializable
data class DetalleListaResponse(
    val id: Long,
    // CAMBIO: Reemplazar presente por estado_asistencia
    val estado_asistencia: String,  // Ya no es Boolean
    val lugar: String,
    val hora_escaneada: String,
    val estudiante_id: Long,
    val lista_asistencia_id: Long
)
```

### 3. Actualizar Método guardarDetalleLista

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/data/AsistenciaDAOFuncional.kt`

```kotlin
suspend fun guardarDetalleLista(detalle: DetalleLista): Long? {
    return withContext(Dispatchers.IO) {
        try {
            // CAMBIO: Usar estadoAsistencia en lugar de presente
            val response = supabase.postgrest[TABLA_DETALLE_LISTA]
                .insert(DetalleLista(
                    estadoAsistencia = detalle.estadoAsistencia,  // CAMBIO AQUÍ
                    lugar = detalle.lugar,
                    horaEscaneada = detalle.horaEscaneada,
                    estudianteId = detalle.estudianteId,
                    listaAsistenciaId = detalle.listaAsistenciaId
                ))
                .decodeSingle<DetalleLista>()

            response.id
        } catch (e: Exception) {
            Log.e(TAG, "Error al guardar detalle", e)
            null
        }
    }
}
```

### 4. Actualizar Método actualizarContadorAsistencia

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/data/AsistenciaDAOFuncional.kt`

```kotlin
suspend fun actualizarContadorAsistencia(idLista: Long) {
    withContext(Dispatchers.IO) {
        try {
            // Contar solo registros con estado "presente" o "tarde"
            val detalles = supabase.postgrest[TABLA_DETALLE_LISTA]
                .select()
                .decodeList<DetalleLista>()

            // CAMBIO: Filtrar por estadoAsistencia en lugar de presente
            val detallesFiltrados = detalles.filter {
                it.listaAsistenciaId == idLista &&
                it.estadoAsistencia in listOf("presente", "tarde")  // CAMBIO AQUÍ
            }

            val conteoResultado = detallesFiltrados.size

            val actualizacion = mapOf(
                "cantidad_asistencia" to conteoResultado
            )

            supabase.postgrest[TABLA_LISTA_ASISTENCIA]
                .update(actualizacion) {
                    filter("id", FilterOperator.EQ, idLista)
                }
                .decodeSingle<ListaAsistencia>()

        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar contador", e)
            throw e
        }
    }
}
```

### 5. Agregar Funciones de Utilidad

**Archivo**: `app/src/main/java/com/example/attendance_control_app/model/entities/EstadoAsistenciaUtil.kt` (NUEVO)

```kotlin
package com.example.attendance_control_app.model.entities

/**
 * Utilidades para trabajar con estados de asistencia
 */
object EstadoAsistenciaUtil {

    const val PRESENTE = "presente"
    const val AUSENTE = "ausente"
    const val TARDE = "tarde"
    const val JUSTIFICADO = "justificado"

    /**
     * Valida si un estado es válido
     */
    fun esEstadoValido(estado: String): Boolean {
        return estado in listOf(PRESENTE, AUSENTE, TARDE, JUSTIFICADO)
    }

    /**
     * Obtiene el color para UI según el estado
     */
    fun obtenerColor(estado: String): String {
        return when (estado) {
            PRESENTE -> "#4CAF50"      // Verde
            AUSENTE -> "#F44336"       // Rojo
            TARDE -> "#FF9800"         // Naranja
            JUSTIFICADO -> "#2196F3"   // Azul
            else -> "#9E9E9E"          // Gris
        }
    }

    /**
     * Obtiene el texto legible para el estado
     */
    fun obtenerTexto(estado: String): String {
        return when (estado) {
            PRESENTE -> "Presente"
            AUSENTE -> "Ausente"
            TARDE -> "Llegada Tarde"
            JUSTIFICADO -> "Justificado"
            else -> "Desconocido"
        }
    }

    /**
     * Calcula el puntaje del estado (para estadísticas)
     */
    fun calcularPuntaje(estado: String): Double {
        return when (estado) {
            PRESENTE -> 1.0
            TARDE -> 0.7
            JUSTIFICADO -> 0.5
            AUSENTE -> 0.0
            else -> 0.0
        }
    }
}
```

### 6. Actualizar Controladores

**Archivo**: `app/src/main/java/com/example/attendance_control_app/controller/AsistenciaController.kt`

Buscar todos los lugares donde se crea un `DetalleLista` y cambiar:

```kotlin
// ANTES:
val detalle = DetalleLista(
    presente = true,  // Campo antiguo
    lugar = "...",
    // ...
)

// DESPUÉS:
val detalle = DetalleLista(
    estadoAsistencia = EstadoAsistenciaUtil.PRESENTE,  // Campo nuevo
    lugar = "...",
    // ...
)
```

### 7. Actualizar Vistas (UI)

En los archivos de layout XML o Compose, actualizar:

```kotlin
// ANTES:
if (detalle.presente) {
    // Mostrar como presente
} else {
    // Mostrar como ausente
}

// DESPUÉS:
when (detalle.estadoAsistencia) {
    EstadoAsistenciaUtil.PRESENTE -> {
        // Mostrar como presente
        setBackgroundColor(Color.parseColor(EstadoAsistenciaUtil.obtenerColor(detalle.estadoAsistencia)))
    }
    EstadoAsistenciaUtil.TARDE -> {
        // Mostrar como tarde
    }
    EstadoAsistenciaUtil.JUSTIFICADO -> {
        // Mostrar como justificado
    }
    else -> {
        // Mostrar como ausente
    }
}
```

---

## Checklist de Implementación

### Pre-Migración

- [ ] **Backup de base de datos completo**
- [ ] Backup específico de tabla `detalle_lista`
- [ ] Verificar espacio en disco suficiente
- [ ] Notificar a usuarios sobre ventana de mantenimiento
- [ ] Tener plan de rollback listo
- [ ] Validar conexiones a Supabase
- [ ] Ejecutar Script 1: Backup y Análisis

### Migración de Base de Datos

- [ ] Ejecutar Script 2: Agregar Nueva Columna
- [ ] Verificar que columna fue agregada
- [ ] Ejecutar Script 3: Migración de Datos
- [ ] Validar migración de datos (Test 1, 2, 3)
- [ ] Ejecutar Script 4: Constraints e Índices
- [ ] Verificar constraints e índices
- [ ] Ejecutar Script 5: Eliminar Columna Antigua (⚠️ Punto de no retorno)
- [ ] Ejecutar Script 6: Validación Final
- [ ] Todos los tests de integridad pasan

### Actualización de Código

- [ ] Actualizar `DetalleLista.kt`
- [ ] Actualizar `DetalleListaResponse` en `AsistenciaDAOFuncional.kt`
- [ ] Actualizar método `guardarDetalleLista`
- [ ] Actualizar método `actualizarContadorAsistencia`
- [ ] Crear archivo `EstadoAsistenciaUtil.kt`
- [ ] Actualizar todos los controladores
- [ ] Actualizar vistas/UI
- [ ] Compilar proyecto sin errores

### Testing

- [ ] Tests unitarios de DAO
- [ ] Tests de integración con base de datos
- [ ] Tests de UI
- [ ] Tests de regresión
- [ ] Tests de performance
- [ ] Validar flujo completo de registro de asistencia
- [ ] Validar flujo de consulta de asistencia
- [ ] Validar flujo de reportes

### Post-Migración

- [ ] Monitorear logs de aplicación
- [ ] Verificar métricas de rendimiento
- [ ] Verificar que no hay errores en producción
- [ ] Eliminar tabla de backup después de 7 días (si todo está OK)
- [ ] Documentar lecciones aprendidas
- [ ] Actualizar documentación técnica

---

## Notas Importantes

### ⚠️ Advertencias

1. **Punto de No Retorno**: Después de ejecutar el Script 5 (eliminar columna `presente`), solo se puede hacer rollback usando el backup completo.

2. **Testing Obligatorio**: NO ejecutar en producción sin haber probado en ambiente de desarrollo/staging.

3. **Backup**: El backup es CRÍTICO. Verificar que se completó correctamente antes de continuar.

4. **Downtime**: Aunque la migración es mayormente sin downtime, el paso de eliminar la columna antigua requiere ~30 segundos de downtime.

5. **Validación**: Cada script tiene validaciones integradas. NO continuar si alguna validación falla.

### 💡 Recomendaciones

1. **Ejecutar en Horario de Baja Demanda**: Preferiblemente en madrugada o fin de semana.

2. **Monitoreo**: Tener herramientas de monitoreo activas durante la migración.

3. **Comunicación**: Informar al equipo y usuarios sobre la migración.

4. **Documentación**: Documentar cualquier desviación del plan.

5. **Paciencia**: No apresurarse. Cada paso debe validarse correctamente.

---

## Conclusión

Esta migración es un paso fundamental para implementar el patrón State en el sistema de control de asistencia. El plan detallado asegura que la migración sea:

- ✅ **Segura**: Con múltiples puntos de validación
- ✅ **Reversible**: Con plan de rollback completo
- ✅ **Probada**: Con suite de tests integrada
- ✅ **Documentada**: Con cada paso explicado
- ✅ **Mínimo Downtime**: Solo 30 segundos de interrupción

Una vez completada esta migración, el sistema estará listo para implementar las clases de estado (Fase 1 - Día 3).

---

## Referencias

- [PostgreSQL ALTER TABLE Documentation](https://www.postgresql.org/docs/current/sql-altertable.html)
- [Supabase Database Management](https://supabase.com/docs/guides/database)
- [PostgreSQL Indexes](https://www.postgresql.org/docs/current/indexes.html)
- [PostgreSQL Constraints](https://www.postgresql.org/docs/current/ddl-constraints.html)

---

**Versión**: 1.0
**Fecha**: 2025-01-04
**Autor**: Equipo de Desarrollo
**Estado**: Listo para Revisión
