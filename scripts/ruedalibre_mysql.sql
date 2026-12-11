DROP DATABASE IF EXISTS ruedalibre;
CREATE DATABASE ruedalibre CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE ruedalibre;

CREATE TABLE tipo_bicicleta (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_tipo),
    UNIQUE (descripcion)
);

CREATE TABLE cliente (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_cliente)
);

CREATE TABLE bicicleta (
    codigo VARCHAR(8) NOT NULL,
    id_tipo INT NOT NULL,
    id_cliente INT NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    talla VARCHAR(2) NOT NULL,
    precio_lista INT NOT NULL,
    estado VARCHAR(25) NOT NULL,
    tipo_suspension VARCHAR(20) NULL,
    rodado DECIMAL(4,1) NULL,
    velocidades INT NULL,
    material_cuadro VARCHAR(20) NULL,
    PRIMARY KEY (codigo),
    FOREIGN KEY (id_tipo) REFERENCES tipo_bicicleta (id_tipo),
    FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

INSERT INTO tipo_bicicleta (id_tipo, descripcion) VALUES (1, 'Montaña');
INSERT INTO tipo_bicicleta (id_tipo, descripcion) VALUES (2, 'Ruta');

INSERT INTO cliente (id_cliente, nombre_completo, telefono, correo)
VALUES (1, 'Camila Rojas Soto', '987654321', 'camila.rojas@correo.cl');

INSERT INTO cliente (id_cliente, nombre_completo, telefono, correo)
VALUES (2, 'Matías Contreras Díaz', '912345678', 'matias.c@correo.cl');

INSERT INTO bicicleta (codigo, id_tipo, id_cliente, marca, modelo, anio, talla, precio_lista, estado, tipo_suspension, rodado, velocidades, material_cuadro)
VALUES ('MON-0001', 1, 1, 'Trek', 'Marlin 7', 2024, 'M', 750000, 'Reservada', 'Doble', 29.0, NULL, NULL);

INSERT INTO bicicleta (codigo, id_tipo, id_cliente, marca, modelo, anio, talla, precio_lista, estado, tipo_suspension, rodado, velocidades, material_cuadro)
VALUES ('CAR-0001', 2, 2, 'Specialized', 'Allez Sprint', 2025, 'L', 1450000, 'En ensamblaje', NULL, NULL, 22, 'Carbono');
