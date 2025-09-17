CREATE TABLE Usuario (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    contrasena TEXT NOT NULL,
    nombre TEXT NOT NULL,
    apellido TEXT NOT NULL,
    telefono TEXT,
    correo TEXT,
    descripcion TEXT
);

CREATE TABLE Materia (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    sigla TEXT NOT NULL,
    nombre TEXT NOT NULL
);

CREATE TABLE Docente (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    codigo_docente TEXT NOT NULL,
    usuario_id BIGINT REFERENCES Usuario(id)
);

CREATE TABLE Grupo (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    nombre TEXT NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    dia TEXT NOT NULL,
    docente_id BIGINT REFERENCES Docente(id),
    materia_id BIGINT REFERENCES Materia(id)
);

CREATE TABLE Lista_Asistencia (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    cantidad_asistencia INT NOT NULL,
    url_qr TEXT NOT NULL,
    codigo_asistencia TEXT NOT NULL,
    estado TEXT NOT NULL,
    grupo_id BIGINT REFERENCES Grupo(id)
);

CREATE TABLE Estudiante (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    registro TEXT NOT NULL,
    usuario_id BIGINT REFERENCES Usuario(id)
);

CREATE TABLE Detalle_Lista (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    presente BOOLEAN NOT NULL,
    lugar TEXT NOT NULL,
    hora_escaneada TIMESTAMP NOT NULL,
    estudiante_id BIGINT REFERENCES Estudiante(id),
    lista_asistencia_id BIGINT REFERENCES Lista_Asistencia(id)
);