ALTER TABLE paquete DROP CHECK paquete_chk_1;
ALTER TABLE paquete ADD CONSTRAINT paquete_duracion_chk
    CHECK (duracion IN ('DIARIO','SEMANAL','MENSUAL','TRIMESTRAL','ANUAL'));
