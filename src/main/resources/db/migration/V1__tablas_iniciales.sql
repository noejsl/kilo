CREATE TABLE persona (
    id_persona    INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(120) NOT NULL,
    correo        VARCHAR(150) NOT NULL UNIQUE,
    telefono      VARCHAR(20),
    password_hash VARCHAR(100),
    rol           VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN','PERSONAL','USUARIO')),
    estado        VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
);

CREATE TABLE sucursal (
    id_sucursal     INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    direccion       VARCHAR(200) NOT NULL,
    contacto        VARCHAR(100),
    estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
    limite_externos INT NOT NULL DEFAULT 0
);

CREATE TABLE cliente (
    id_persona            INT PRIMARY KEY,
    id_sucursal_principal INT NOT NULL,
    codigo_qr             VARCHAR(64) UNIQUE,
    fecha_nacimiento      DATE NOT NULL,
    estudiante_hasta      DATE,
    FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
    FOREIGN KEY (id_sucursal_principal) REFERENCES sucursal(id_sucursal)
);

CREATE TABLE empleado (
    id_empleado   INT AUTO_INCREMENT PRIMARY KEY,
    id_persona    INT NOT NULL UNIQUE,
    id_sucursal   INT NOT NULL,
    cargo         VARCHAR(20) NOT NULL CHECK (cargo IN ('GERENTE','EMPLEADO','ENTRENADOR')),
    sueldo        DECIMAL(10,2) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    FOREIGN KEY (id_persona) REFERENCES persona(id_persona),
    FOREIGN KEY (id_sucursal) REFERENCES sucursal(id_sucursal)
);

CREATE TABLE solicitud (
    id_solicitud  INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente    INT NOT NULL,
    id_revisor    INT,
    tipo          VARCHAR(20) NOT NULL CHECK (tipo IN ('REGISTRO','ESTUDIANTE')),
    documento_url VARCHAR(255),
    estado        VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_persona),
    FOREIGN KEY (id_revisor) REFERENCES empleado(id_empleado)
);

INSERT INTO sucursal (nombre, direccion, limite_externos) VALUES
    ('Centro', 'Dirección de prueba 1', 3),
    ('Norte',  'Dirección de prueba 2', 3);