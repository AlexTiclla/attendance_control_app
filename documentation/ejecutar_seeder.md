# Cómo Ejecutar el Seeder de la Base de Datos

Este documento explica cómo poblar la base de datos con datos de prueba para facilitar el desarrollo y testing de la aplicación de Control de Asistencia.

## Prerequisitos

1. Tener acceso a la consola de Supabase
2. Las tablas deben estar creadas según el esquema `attendance.sql`
3. Tener permisos de escritura en la base de datos

## Pasos para Ejecutar el Seeder

### Opción 1: Desde la Consola Web de Supabase

1. **Acceder a Supabase:**
   - Ir a [https://supabase.com](https://supabase.com)
   - Iniciar sesión en tu cuenta
   - Seleccionar el proyecto de Control de Asistencia

2. **Abrir el Editor SQL:**
   - En el panel lateral, hacer clic en "SQL Editor"
   - Crear una nueva consulta

3. **Ejecutar el Seeder:**
   - Copiar todo el contenido del archivo `documentation/seeder.sql`
   - Pegar el contenido en el editor SQL
   - Hacer clic en "Run" para ejecutar el script

4. **Verificar la Ejecución:**
   - Al final del script se ejecutan consultas de verificación
   - Revisar que los conteos de registros sean correctos:
     - Usuarios: 14 (3 docentes + 11 estudiantes)
     - Materias: 5
     - Docentes: 3
     - Estudiantes: 11
     - Grupos: 6
     - Listas de Asistencia: 10
     - Detalles de Asistencia: 29

### Opción 2: Desde CLI de Supabase (si está configurado)

```bash
# Navegar al directorio del proyecto
cd attendance_control

# Ejecutar el seeder
supabase db reset --db-url "postgresql://postgres:[PASSWORD]@[HOST]:5432/postgres"

# O ejecutar directamente el archivo
psql "postgresql://postgres:[PASSWORD]@[HOST]:5432/postgres" -f documentation/seeder.sql
```

## Datos de Prueba Creados

### Credenciales para Pruebas

#### Docentes:
- **Usuario:** `DOC001` **Contraseña:** `password123` (Carlos González)
- **Usuario:** `DOC002` **Contraseña:** `docente456` (María Rodríguez)
- **Usuario:** `DOC003` **Contraseña:** `profesor789` (Luis López)

#### Estudiantes:
- **Usuario:** `222010029` **Contraseña:** `student123` (Ana Morales)
- **Usuario:** `222010030` **Contraseña:** `student456` (Pedro Vargas)
- **Usuario:** `222010031` **Contraseña:** `student789` (Laura Jiménez)
- **Usuario:** `222010032` **Contraseña:** `student101` (Diego Fernández)
- **Usuario:** `222010033` **Contraseña:** `student102` (Sofía Castro)
- **Usuario:** `222010034` **Contraseña:** `student103` (Andrés Herrera)
- **Usuario:** `222010035` **Contraseña:** `student104` (Carmen Peña)
- **Usuario:** `222010036` **Contraseña:** `student105` (Roberto Gutiérrez)
- **Usuario:** `222010037` **Contraseña:** `student106` (Valentina Mendoza)
- **Usuario:** `222010038` **Contraseña:** `student107` (Alejandro Ramos)
- **Usuario:** `222010039` **Contraseña:** `student108` (Isabella Cruz)

### Materias Creadas:
- INF552 - Arquitectura de Software
- INF342 - Ingeniería de Software II  
- INF354 - Base de Datos II
- INF270 - Programación III
- INF280 - Sistemas Operativos

### Grupos de Clase:
- INF552-SA (Lunes 08:00-09:30)
- INF552-SB (Miércoles 10:00-11:30)
- INF342-SA (Martes 14:00-15:30)
- INF342-SB (Jueves 16:00-17:30)
- INF354-SA (Viernes 08:00-09:30)
- INF354-SB (Viernes 10:00-11:30)

### Historial de Asistencias:
- Se han creado 10 listas de asistencia con fechas pasadas y actuales
- Cada lista incluye detalles de asistencia de varios estudiantes
- Algunos estudiantes marcados como ausentes para simular casos reales

## Verificaciones Post-Ejecución

Después de ejecutar el seeder, puedes verificar que los datos se insertaron correctamente:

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

-- Verificar grupos con sus materias
SELECT g.nombre, m.sigla, m.nombre as materia
FROM Grupo g
JOIN Materia m ON g.materia_id = m.id;

-- Verificar asistencias recientes
SELECT la.fecha, g.nombre, la.cantidad_asistencia
FROM Lista_Asistencia la
JOIN Grupo g ON la.grupo_id = g.id
ORDER BY la.fecha DESC;
```

## Limpiar Datos (Si es necesario)

Si necesitas limpiar los datos y empezar de nuevo:

```sql
-- CUIDADO: Esto eliminará TODOS los datos
DELETE FROM Detalle_Lista;
DELETE FROM Lista_Asistencia;
DELETE FROM Grupo;
DELETE FROM Estudiante;
DELETE FROM Docente;
DELETE FROM Materia;
DELETE FROM Usuario;

-- Reiniciar las secuencias
ALTER SEQUENCE usuario_id_seq RESTART WITH 1;
ALTER SEQUENCE materia_id_seq RESTART WITH 1;
ALTER SEQUENCE docente_id_seq RESTART WITH 1;
ALTER SEQUENCE estudiante_id_seq RESTART WITH 1;
ALTER SEQUENCE grupo_id_seq RESTART WITH 1;
ALTER SEQUENCE lista_asistencia_id_seq RESTART WITH 1;
ALTER SEQUENCE detalle_lista_id_seq RESTART WITH 1;
```

## Notas Importantes

1. **Contraseñas:** Las contraseñas están en texto plano para facilitar las pruebas. En producción, deben estar hasheadas.

2. **Fechas:** Las fechas en el seeder están configuradas para marzo 2024. Puedes ajustarlas según necesites.

3. **Ubicaciones:** Los lugares de las aulas están ficticios pero representan ubicaciones realistas.

4. **QR URLs:** Las URLs de QR apuntan a un servicio público de generación de códigos QR para pruebas.

5. **Registro de Estudiantes:** Los números de registro siguen el formato real de la UCB (222010XXX).

## Troubleshooting

### Error: "relation does not exist"
- Asegúrate de que las tablas estén creadas primero con `attendance.sql`

### Error: "permission denied"
- Verifica que tengas permisos de escritura en la base de datos
- Usa una cuenta con privilegios de administrador

### Error: "duplicate key value"
- Los datos ya existen. Ejecuta primero las queries de limpieza o usa `ON CONFLICT` clauses

### Error de conexión
- Verifica la URL de conexión a la base de datos
- Asegúrate de que Supabase esté funcionando correctamente

## Siguiente Paso

Una vez ejecutado el seeder, puedes:
1. Probar el login con cualquiera de las credenciales proporcionadas
2. Verificar que la aplicación Android se conecte correctamente
3. Desarrollar las siguientes fases del proyecto con datos realistas
4. Realizar pruebas de autenticación y navegación
