-- El cargo EMPLEADO pasa a llamarse TRABAJADOR
ALTER TABLE empleado DROP CHECK empleado_chk_1;
UPDATE empleado SET cargo = 'TRABAJADOR' WHERE cargo = 'EMPLEADO';
ALTER TABLE empleado ADD CONSTRAINT empleado_cargo_chk
    CHECK (cargo IN ('GERENTE','TRABAJADOR','ENTRENADOR'));

CREATE TABLE paquete (
    id_paquete         INT AUTO_INCREMENT PRIMARY KEY,
    nombre             VARCHAR(100) NOT NULL,
    duracion           VARCHAR(10) NOT NULL CHECK (duracion IN ('SEMANAL','MENSUAL','ANUAL')),
    max_integrantes    INT NOT NULL DEFAULT 1,
    incluye_entrenador BOOLEAN NOT NULL DEFAULT FALSE,
    beneficios         VARCHAR(500)
);

CREATE TABLE paquete_sucursal (
    id_paquete_sucursal INT AUTO_INCREMENT PRIMARY KEY,
    id_paquete          INT NOT NULL,
    id_sucursal         INT NOT NULL,
    precio              DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    precio_estudiante   DECIMAL(10,2),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (id_paquete, id_sucursal),
    FOREIGN KEY (id_paquete) REFERENCES paquete(id_paquete),
    FOREIGN KEY (id_sucursal) REFERENCES sucursal(id_sucursal)
);

CREATE TABLE membresia (
    id_membresia            INT AUTO_INCREMENT PRIMARY KEY,
    id_titular              INT NOT NULL,
    id_paquete_sucursal     INT NOT NULL,
    precio_aplicado         DECIMAL(10,2) NOT NULL,
    fecha_inicio            DATE NOT NULL,
    fecha_fin               DATE NOT NULL,
    fecha_pausa             DATE,
    cobro_automatico        BOOLEAN NOT NULL DEFAULT FALSE,
    id_suscripcion_pasarela VARCHAR(80),
    estado                  VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    FOREIGN KEY (id_titular) REFERENCES cliente(id_persona),
    FOREIGN KEY (id_paquete_sucursal) REFERENCES paquete_sucursal(id_paquete_sucursal)
);

CREATE TABLE membresia_integrante (
    id_membresia INT NOT NULL,
    id_cliente   INT NOT NULL,
    parentesco   VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_membresia, id_cliente),
    FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia),
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_persona)
);

CREATE TABLE pago_cliente (
    id_pago           INT AUTO_INCREMENT PRIMARY KEY,
    id_membresia      INT NOT NULL,
    id_registrado_por INT,
    folio             VARCHAR(30) NOT NULL UNIQUE,
    monto             DECIMAL(10,2) NOT NULL,
    fecha             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metodo            VARCHAR(20) NOT NULL,
    estado            VARCHAR(20) NOT NULL DEFAULT 'COMPLETADO',
    FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia),
    FOREIGN KEY (id_registrado_por) REFERENCES empleado(id_empleado)
);
