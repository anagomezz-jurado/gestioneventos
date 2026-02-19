DROP DATABASE IF EXISTS gestion_de_eventos;
CREATE DATABASE gestion_de_eventos;
USE gestion_de_eventos;

-- 1. Roles
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);
INSERT INTO roles (nombre) VALUES ('ADMIN'), ('USUARIO'), ('ASISTENTE');

-- 2. Eventos
CREATE TABLE eventos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    fecha DATETIME NOT NULL,
    lugar VARCHAR(150) NOT NULL,
    capacidad INT NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Usuarios
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol_id BIGINT NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    es_asistente BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
);

-- 4. Asistentes (nueva tabla)
CREATE TABLE asistentes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Inscripciones
-- Se puede inscribir un USUARIO o un ASISTENTE
CREATE TABLE inscripciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NULL,
    asistente_id BIGINT NULL,
    evento_id BIGINT NOT NULL,
    fecha_inscripcion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(50) DEFAULT 'ACTIVA',
    CONSTRAINT uq_usuario_evento UNIQUE (usuario_id, evento_id),
    CONSTRAINT uq_asistente_evento UNIQUE (asistente_id, evento_id),
    CONSTRAINT fk_inscripcion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_inscripcion_asistente FOREIGN KEY (asistente_id) REFERENCES asistentes(id) ON DELETE CASCADE,
    CONSTRAINT fk_inscripcion_evento FOREIGN KEY (evento_id) REFERENCES eventos(id) ON DELETE CASCADE
);

-- 6. Notificaciones
CREATE TABLE notificaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mensaje VARCHAR(255),
    fecha_envio DATETIME,
    evento_id BIGINT,
    FOREIGN KEY (evento_id) REFERENCES eventos(id)
);

-- 7. Datos de prueba
-- Evento
INSERT INTO eventos (nombre, descripcion, fecha, lugar, capacidad) 
VALUES ('Conferencia Java 2026', 'Aprende las novedades de Spring Boot', '2026-05-20 10:00:00', 'Aula Magna', 50);

-- Administrador por defecto
INSERT INTO usuarios (nombre, email, password, rol_id, es_asistente) 
VALUES ('Admin Sistema', 'admin@eventos.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.TVuHOnu', 1, FALSE);
