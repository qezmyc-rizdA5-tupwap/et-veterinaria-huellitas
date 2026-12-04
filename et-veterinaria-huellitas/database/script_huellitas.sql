CREATE DATABASE IF NOT EXISTS huellitas_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE huellitas_db;

CREATE TABLE mascota (
                         codigo_mascota VARCHAR(20) PRIMARY KEY,
                         nombre VARCHAR(60) NOT NULL,
                         especie VARCHAR(10) NOT NULL,
                         edad INT NOT NULL,
                         nombre_responsable VARCHAR(80) NOT NULL,
                         telefono VARCHAR(9) NOT NULL
);

CREATE TABLE atencion_veterinaria (
                                      codigo_atencion VARCHAR(12) PRIMARY KEY,
                                      fecha_hora DATETIME NOT NULL,
                                      profesional VARCHAR(80) NOT NULL,
                                      estado VARCHAR(20) NOT NULL,
                                      tipo_atencion VARCHAR(20) NOT NULL,
                                      codigo_mascota VARCHAR(20) NOT NULL,
                                      motivo_consulta VARCHAR(120) NULL,
                                      duracion_minutos INT NULL,
                                      nombre_vacuna VARCHAR(40) NULL,
                                      dosis_ml DECIMAL(3,1) NULL,
                                      costo_calculado DECIMAL(10,2) NOT NULL,
                                      CONSTRAINT fk_atencion_mascota FOREIGN KEY (codigo_mascota) REFERENCES mascota(codigo_mascota)
);

INSERT INTO mascota VALUES
                        ('MASC-001', 'Luna', 'Gato', 3, 'Camila Soto', '912345678'),
                        ('MASC-002', 'Max', 'Perro', 5, 'Diego Rojas', '987654321');