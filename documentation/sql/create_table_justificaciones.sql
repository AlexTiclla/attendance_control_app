

-- ============================================================================
-- Script de Migración: Tabla de Justificaciones de Asistencia
-- Versión: 1.0
-- Fecha: 2025-11-06
-- Descripción: Crea la tabla para almacenar justificaciones de asistencia
--              con foto y descripción enviadas por estudiantes
-- ============================================================================

-- Antes de ejecutar, hacer backup de la base de datos:
-- pg_dump -U postgres -d attendance_control > backup_pre_justificaciones.sql

BEGIN;

-- ============================================================================
-- 1. Crear tabla justificaciones
-- ============================================================================

CREATE TABLE IF NOT EXISTS justificaciones (
    -- Identificador único
    id SERIAL PRIMARY KEY,
    
    -- Relaciones
    estudiante_id INTEGER NOT NULL,
    detalle_lista_id INTEGER NOT NULL,
    
    -- Datos de la justificación
    foto_uri TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    
    -- Timestamps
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
    
    -- Restricciones de validación
    CONSTRAINT check_descripcion_min_length 
        CHECK (LENGTH(descripcion) >= 10),
    
    CONSTRAINT check_foto_uri_not_empty
        CHECK (LENGTH(foto_uri) > 0),
    
    -- Restricción de unicidad: solo una justificación por detalle de lista
    CONSTRAINT unique_justificacion_por_detalle 
        UNIQUE (detalle_lista_id)
);

-- ============================================================================
-- 2. Crear índices para optimización
-- ============================================================================

-- Índice para consultas por estudiante
CREATE INDEX IF NOT EXISTS idx_justificaciones_estudiante 
ON justificaciones(estudiante_id);

-- Índice para consultas por detalle de lista
CREATE INDEX IF NOT EXISTS idx_justificaciones_detalle 
ON justificaciones(detalle_lista_id);

-- Índice para consultas por rango de fechas
CREATE INDEX IF NOT EXISTS idx_justificaciones_fecha 
ON justificaciones(fecha_justificacion);

-- ============================================================================
-- 3. Agregar comentarios a la tabla y columnas
-- ============================================================================

COMMENT ON TABLE justificaciones IS 
'Almacena las justificaciones de asistencia enviadas por estudiantes con foto y descripción';

COMMENT ON COLUMN justificaciones.id IS 
'Identificador único autoincremental';

COMMENT ON COLUMN justificaciones.estudiante_id IS 
'ID del estudiante que envía la justificación (FK a estudiantes.id)';

COMMENT ON COLUMN justificaciones.detalle_lista_id IS 
'ID del detalle de lista al que corresponde la justificación (FK a detalle_lista.id)';

COMMENT ON COLUMN justificaciones.foto_uri IS 
'Ruta o URI de la foto/imagen de la justificación';

COMMENT ON COLUMN justificaciones.descripcion IS 
'Motivo o descripción de la justificación proporcionada por el estudiante (mínimo 10 caracteres)';

COMMENT ON COLUMN justificaciones.fecha_justificacion IS 
'Fecha y hora en que se envió la justificación';

COMMENT ON COLUMN justificaciones.fecha_creacion IS 
'Fecha y hora de creación del registro en la base de datos';

-- ============================================================================
-- 4. Verificar la creación
-- ============================================================================

-- Mostrar información de la tabla
SELECT 
    table_name,
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'justificaciones'
ORDER BY ordinal_position;

-- Mostrar restricciones
SELECT
    constraint_name,
    constraint_type
FROM information_schema.table_constraints
WHERE table_name = 'justificaciones';

-- Mostrar índices
SELECT
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename = 'justificaciones';

COMMIT;

-- ============================================================================
-- 5. Datos de prueba (opcional - comentado por defecto)
-- ============================================================================
/*
-- Insertar justificación de prueba
INSERT INTO justificaciones (
    estudiante_id,
    detalle_lista_id,
    foto_uri,
    descripcion,
    fecha_justificacion
) VALUES (
    1,
    1,
    '/uploads/justificaciones/justificacion_1_1_20251106.jpg',
    'No pude asistir a clases debido a una cita médica urgente. Adjunto certificado médico.',
    '2025-11-06 10:30:00'
);

-- Verificar inserción
SELECT * FROM justificaciones;
*/

-- ============================================================================
-- 6. Función para obtener justificación con información completa
-- ============================================================================

CREATE OR REPLACE FUNCTION obtener_justificacion_completa(p_detalle_lista_id INTEGER)
RETURNS TABLE (
    justificacion_id INTEGER,
    foto_uri TEXT,
    descripcion TEXT,
    fecha_justificacion TIMESTAMP,
    estudiante_id INTEGER,
    estudiante_registro VARCHAR,
    estudiante_nombre VARCHAR,
    detalle_lista_id INTEGER,
    hora_escaneada TIMESTAMP,
    fecha_lista DATE,
    grupo_nombre VARCHAR,
    materia_nombre VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        j.id AS justificacion_id,
        j.foto_uri,
        j.descripcion,
        j.fecha_justificacion,
        e.id AS estudiante_id,
        e.registro AS estudiante_registro,
        CAST(e.id AS VARCHAR) AS estudiante_nombre, -- Ajustar según columna real
        dl.id AS detalle_lista_id,
        CAST(dl.hora_escaneada AS TIMESTAMP) AS hora_escaneada,
        la.fecha AS fecha_lista,
        g.nombre AS grupo_nombre,
        m.nombre AS materia_nombre
    FROM justificaciones j
    INNER JOIN estudiantes e ON j.estudiante_id = e.id
    INNER JOIN detalle_lista dl ON j.detalle_lista_id = dl.id
    INNER JOIN lista_asistencia la ON dl.lista_asistencia_id = la.id
    INNER JOIN grupos g ON la.grupo_id = g.id
    INNER JOIN materias m ON la.materia_id = m.id
    WHERE j.detalle_lista_id = p_detalle_lista_id;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION obtener_justificacion_completa IS 
'Obtiene una justificación con toda su información relacionada (estudiante, lista, grupo, materia)';

-- ============================================================================
-- 7. Trigger para actualizar estado de asistencia (opcional)
-- ============================================================================
/*
-- Función que se ejecuta después de insertar una justificación
CREATE OR REPLACE FUNCTION actualizar_estado_justificado()
RETURNS TRIGGER AS $$
BEGIN
    -- Actualizar el estado de asistencia a 'justificado'
    UPDATE detalle_lista
    SET estado_asistencia = 'justificado'
    WHERE id = NEW.detalle_lista_id;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Crear el trigger
CREATE TRIGGER trigger_actualizar_estado_justificado
    AFTER INSERT ON justificaciones
    FOR EACH ROW
    EXECUTE FUNCTION actualizar_estado_justificado();

COMMENT ON TRIGGER trigger_actualizar_estado_justificado ON justificaciones IS
'Actualiza automáticamente el estado de asistencia a justificado cuando se inserta una justificación';
*/

-- ============================================================================
-- FIN DEL SCRIPT
-- ============================================================================

-- Para ejecutar este script:
-- psql -U postgres -d attendance_control -f create_table_justificaciones.sql

-- Para revertir los cambios (si es necesario):
-- DROP TABLE IF EXISTS justificaciones CASCADE;

