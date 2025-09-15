-- Seeder para la base de datos de Control de Asistencia
-- Ejecutar este script después de crear las tablas para poblar con datos de prueba

-- Limpiar tablas existentes (orden importante por las FK)
DELETE FROM Detalle_Lista;
DELETE FROM Lista_Asistencia;
DELETE FROM Grupo;
DELETE FROM Estudiante;
DELETE FROM Docente;
DELETE FROM Materia;
DELETE FROM Usuario;

-- Reiniciar secuencias de IDs
ALTER SEQUENCE usuario_id_seq RESTART WITH 1;
ALTER SEQUENCE materia_id_seq RESTART WITH 1;
ALTER SEQUENCE docente_id_seq RESTART WITH 1;
ALTER SEQUENCE estudiante_id_seq RESTART WITH 1;
ALTER SEQUENCE grupo_id_seq RESTART WITH 1;
ALTER SEQUENCE lista_asistencia_id_seq RESTART WITH 1;
ALTER SEQUENCE detalle_lista_id_seq RESTART WITH 1;

-- Insertar Usuarios (contraseñas en texto plano para pruebas)
INSERT INTO Usuario (contrasena, nombre, apellido, telefono, correo, descripcion) VALUES
-- Docentes
('password123', 'Carlos', 'González', '+591 70123456', 'carlos.gonzalez@ucb.edu.bo', 'Docente de Ingeniería de Software'),
('docente456', 'María', 'Rodríguez', '+591 71234567', 'maria.rodriguez@ucb.edu.bo', 'Docente de Arquitectura de Software'),
('profesor789', 'Luis', 'López', '+591 72345678', 'luis.lopez@ucb.edu.bo', 'Docente de Base de Datos'),

-- Estudiantes
('student123', 'Ana', 'Morales', '+591 73456789', 'ana.morales@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student456', 'Pedro', 'Vargas', '+591 74567890', 'pedro.vargas@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student789', 'Laura', 'Jiménez', '+591 75678901', 'laura.jimenez@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student101', 'Diego', 'Fernández', '+591 76789012', 'diego.fernandez@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student102', 'Sofía', 'Castro', '+591 77890123', 'sofia.castro@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student103', 'Andrés', 'Herrera', '+591 78901234', 'andres.herrera@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student104', 'Carmen', 'Peña', '+591 79012345', 'carmen.pena@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student105', 'Roberto', 'Gutiérrez', '+591 70987654', 'roberto.gutierrez@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student106', 'Valentina', 'Mendoza', '+591 71098765', 'valentina.mendoza@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student107', 'Alejandro', 'Ramos', '+591 72109876', 'alejandro.ramos@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas'),
('student108', 'Isabella', 'Cruz', '+591 73210987', 'isabella.cruz@estudiante.ucb.edu.bo', 'Estudiante de Ingeniería de Sistemas');

-- Insertar Materias
INSERT INTO Materia (sigla, nombre) VALUES
('INF552', 'Arquitectura de Software'),
('INF342', 'Ingeniería de Software II'),
('INF354', 'Base de Datos II'),
('INF270', 'Programación III'),
('INF280', 'Sistemas Operativos');

-- Insertar Docentes (referenciando los usuarios creados)
INSERT INTO Docente (codigo_docente, usuario_id) VALUES
('DOC001', 1),  -- Carlos González
('DOC002', 2),  -- María Rodríguez  
('DOC003', 3);  -- Luis López

-- Insertar Estudiantes (referenciando los usuarios creados)
INSERT INTO Estudiante (registro, usuario_id) VALUES
('222010029', 4),   -- Ana Morales
('222010030', 5),   -- Pedro Vargas
('222010031', 6),   -- Laura Jiménez
('222010032', 7),   -- Diego Fernández
('222010033', 8),   -- Sofía Castro
('222010034', 9),   -- Andrés Herrera
('222010035', 10),  -- Carmen Peña
('222010036', 11),  -- Roberto Gutiérrez
('222010037', 12),  -- Valentina Mendoza
('222010038', 13),  -- Alejandro Ramos
('222010039', 14);  -- Isabella Cruz

-- Insertar Grupos (horarios de clases)
INSERT INTO Grupo (nombre, hora_inicio, hora_fin, dia, docente_id, materia_id) VALUES
-- Grupos de Arquitectura de Software (Carlos González)
('INF552-SA', '08:00:00', '09:30:00', 'LUNES', 1, 1),
('INF552-SB', '10:00:00', '11:30:00', 'MIERCOLES', 1, 1),

-- Grupos de Ingeniería de Software II (María Rodríguez)
('INF342-SA', '14:00:00', '15:30:00', 'MARTES', 2, 2),
('INF342-SB', '16:00:00', '17:30:00', 'JUEVES', 2, 2),

-- Grupos de Base de Datos II (Luis López)
('INF354-SA', '08:00:00', '09:30:00', 'VIERNES', 3, 3),
('INF354-SB', '10:00:00', '11:30:00', 'VIERNES', 3, 3);

-- Insertar Listas de Asistencia (clases pasadas y futuras)
INSERT INTO Lista_Asistencia (fecha, hora_inicio, hora_fin, cantidad_asistencia, url_qr, grupo_id) VALUES
-- Clases pasadas
('2024-03-15', '08:00:00', '09:30:00', 8, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF552SA20240315', 1),
('2024-03-17', '10:00:00', '11:30:00', 7, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF552SB20240317', 2),
('2024-03-19', '14:00:00', '15:30:00', 9, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF342SA20240319', 3),
('2024-03-21', '16:00:00', '17:30:00', 6, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF342SB20240321', 4),
('2024-03-22', '08:00:00', '09:30:00', 10, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF354SA20240322', 5),

-- Clases de esta semana
('2024-03-25', '08:00:00', '09:30:00', 5, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF552SA20240325', 1),
('2024-03-26', '14:00:00', '15:30:00', 4, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF342SA20240326', 3),
('2024-03-27', '10:00:00', '11:30:00', 6, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF552SB20240327', 2),
('2024-03-28', '16:00:00', '17:30:00', 3, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF342SB20240328', 4),
('2024-03-29', '10:00:00', '11:30:00', 7, 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=INF354SB20240329', 6);

-- Insertar Detalles de Lista (asistencias de estudiantes)
-- Clase 1: INF552-SA (2024-03-15) - 8 asistentes
INSERT INTO Detalle_Lista (presente, lugar, hora_escaneada, estudiante_id, lista_asistencia_id) VALUES
(true, 'Aula 201, Bloque B', '2024-03-15T08:05:30', 1, 1),  -- Ana
(true, 'Aula 201, Bloque B', '2024-03-15T08:07:15', 2, 1),  -- Pedro
(true, 'Aula 201, Bloque B', '2024-03-15T08:03:45', 3, 1),  -- Laura
(false, '', '2024-03-15T08:00:00', 4, 1),                    -- Diego (ausente)
(true, 'Aula 201, Bloque B', '2024-03-15T08:12:20', 5, 1),  -- Sofía
(true, 'Aula 201, Bloque B', '2024-03-15T08:08:55', 6, 1),  -- Andrés
(true, 'Aula 201, Bloque B', '2024-03-15T08:15:10', 7, 1),  -- Carmen
(true, 'Aula 201, Bloque B', '2024-03-15T08:06:33', 8, 1),  -- Roberto
(true, 'Aula 201, Bloque B', '2024-03-15T08:04:28', 9, 1);  -- Valentina

-- Clase 2: INF552-SB (2024-03-17) - 7 asistentes
INSERT INTO Detalle_Lista (presente, lugar, hora_escaneada, estudiante_id, lista_asistencia_id) VALUES
(true, 'Aula 305, Bloque A', '2024-03-17T10:02:15', 3, 2),  -- Laura
(true, 'Aula 305, Bloque A', '2024-03-17T10:05:30', 4, 2),  -- Diego
(false, '', '2024-03-17T10:00:00', 5, 2),                    -- Sofía (ausente)
(true, 'Aula 305, Bloque A', '2024-03-17T10:08:45', 6, 2),  -- Andrés
(true, 'Aula 305, Bloque A', '2024-03-17T10:12:10', 7, 2),  -- Carmen
(true, 'Aula 305, Bloque A', '2024-03-17T10:03:25', 8, 2),  -- Roberto
(true, 'Aula 305, Bloque A', '2024-03-17T10:07:50', 9, 2),  -- Valentina
(true, 'Aula 305, Bloque A', '2024-03-17T10:11:15', 10, 2), -- Alejandro
(false, '', '2024-03-17T10:00:00', 11, 2);                   -- Isabella (ausente)

-- Clase 3: INF342-SA (2024-03-19) - 9 asistentes
INSERT INTO Detalle_Lista (presente, lugar, hora_escaneada, estudiante_id, lista_asistencia_id) VALUES
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:01:20', 1, 3),  -- Ana
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:03:45', 2, 3),  -- Pedro
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:02:15', 3, 3),  -- Laura
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:06:30', 4, 3),  -- Diego
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:04:55', 5, 3),  -- Sofía
(false, '', '2024-03-19T14:00:00', 6, 3),                        -- Andrés (ausente)
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:08:10', 7, 3),  -- Carmen
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:05:25', 8, 3),  -- Roberto
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:07:40', 9, 3),  -- Valentina
(true, 'Laboratorio 1, Bloque C', '2024-03-19T14:09:55', 10, 3), -- Alejandro
(false, '', '2024-03-19T14:00:00', 11, 3);                       -- Isabella (ausente)

-- Clase actual (2024-03-25) - 5 asistentes hasta ahora
INSERT INTO Detalle_Lista (presente, lugar, hora_escaneada, estudiante_id, lista_asistencia_id) VALUES
(true, 'Aula 201, Bloque B', '2024-03-25T08:02:10', 1, 6),  -- Ana
(true, 'Aula 201, Bloque B', '2024-03-25T08:04:25', 2, 6),  -- Pedro
(true, 'Aula 201, Bloque B', '2024-03-25T08:01:45', 3, 6),  -- Laura
(true, 'Aula 201, Bloque B', '2024-03-25T08:06:15', 8, 6),  -- Roberto
(true, 'Aula 201, Bloque B', '2024-03-25T08:03:30', 9, 6);  -- Valentina

-- Verificación de datos insertados
SELECT 'Usuarios creados:', COUNT(*) FROM Usuario;
SELECT 'Materias creadas:', COUNT(*) FROM Materia;
SELECT 'Docentes creados:', COUNT(*) FROM Docente;
SELECT 'Estudiantes creados:', COUNT(*) FROM Estudiante;
SELECT 'Grupos creados:', COUNT(*) FROM Grupo;
SELECT 'Listas de asistencia creadas:', COUNT(*) FROM Lista_Asistencia;
SELECT 'Detalles de asistencia creados:', COUNT(*) FROM Detalle_Lista;

-- Consultas de prueba para verificar la integridad
SELECT 'Docentes con sus usuarios:';
SELECT d.codigo_docente, u.nombre, u.apellido, u.correo 
FROM Docente d 
JOIN Usuario u ON d.usuario_id = u.id;

SELECT 'Estudiantes con sus usuarios:';
SELECT e.registro, u.nombre, u.apellido, u.correo 
FROM Estudiante e 
JOIN Usuario u ON e.usuario_id = u.id
LIMIT 5;

SELECT 'Grupos con materias y docentes:';
SELECT g.nombre as grupo, m.sigla, m.nombre as materia, u.nombre as docente
FROM Grupo g
JOIN Materia m ON g.materia_id = m.id
JOIN Docente d ON g.docente_id = d.id
JOIN Usuario u ON d.usuario_id = u.id;

SELECT 'Listas de asistencia recientes:';
SELECT la.fecha, g.nombre as grupo, la.cantidad_asistencia
FROM Lista_Asistencia la
JOIN Grupo g ON la.grupo_id = g.id
ORDER BY la.fecha DESC
LIMIT 5;
