-- Las solicitudes serán solo de reembolso (tabla reembolso, más adelante)
DROP TABLE IF EXISTS solicitud;
-- Los datos de prueba sin pago dejan de ser clientes
DELETE FROM cliente;

ALTER TABLE persona DROP CHECK persona_chk_1;

UPDATE persona SET rol = 'GUEST', estado = 'ACTIVO' WHERE rol = 'USUARIO';

ALTER TABLE persona
    ADD CONSTRAINT persona_rol_chk CHECK (rol IN ('ADMIN','PERSONAL','GUEST','CLIENTE'));

ALTER TABLE persona ALTER COLUMN estado SET DEFAULT 'ACTIVO';
