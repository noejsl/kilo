ALTER TABLE membresia
    ADD COLUMN nombre_paquete     VARCHAR(100),
    ADD COLUMN duracion           VARCHAR(12),
    ADD COLUMN max_integrantes    INT,
    ADD COLUMN incluye_entrenador BOOLEAN,
    ADD COLUMN beneficios         VARCHAR(500);

-- A las membresías que ya existen se les copian las condiciones actuales
UPDATE membresia m
    JOIN paquete_sucursal ps ON ps.id_paquete_sucursal = m.id_paquete_sucursal
    JOIN paquete p ON p.id_paquete = ps.id_paquete
SET m.nombre_paquete = p.nombre,
    m.duracion = p.duracion,
    m.max_integrantes = p.max_integrantes,
    m.incluye_entrenador = p.incluye_entrenador,
    m.beneficios = p.beneficios;

ALTER TABLE membresia
    MODIFY nombre_paquete     VARCHAR(100) NOT NULL,
    MODIFY duracion           VARCHAR(12)  NOT NULL,
    MODIFY max_integrantes    INT          NOT NULL,
    MODIFY incluye_entrenador BOOLEAN      NOT NULL;
