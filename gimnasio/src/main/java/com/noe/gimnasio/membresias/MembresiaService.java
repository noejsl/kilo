package com.noe.gimnasio.membresias;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MembresiaService {
    private final JdbcClient jdbc;

    public MembresiaService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    private record Oferta(Integer idSucursal, String duracion, Integer maxIntegrantes,
            BigDecimal precio, BigDecimal precioEstudiante) {
    }

    public record Recibo(Integer idMembresia, String folio, BigDecimal monto, LocalDate fechaFin) {
    }

    // Todo o nada: si un paso falla, no se guarda ni se cobra nada
    @Transactional
    public Recibo contratar(Integer idPersona, Integer idPaqueteSucursal,
            LocalDate fechaNacimiento, boolean cobroAutomatico) {
        // Bloquea a la persona para que dos pagos simultáneos no dupliquen la membresía
        jdbc.sql("SELECT id_persona FROM persona WHERE id_persona = ? FOR UPDATE")
                .param(idPersona).query(Integer.class).single();

        Oferta oferta = jdbc.sql("""
                SELECT ps.id_sucursal, p.duracion, p.max_integrantes, ps.precio, ps.precio_estudiante
                FROM paquete_sucursal ps JOIN paquete p ON p.id_paquete = ps.id_paquete
                WHERE ps.id_paquete_sucursal = ? AND ps.activo""")
                .param(idPaqueteSucursal).query(Oferta.class).optional()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Paquete no disponible"));

        if (contar("""
                SELECT COUNT(*) FROM membresia
                WHERE id_titular = ? AND estado = 'ACTIVA' AND fecha_fin >= CURDATE()""", idPersona) > 0) {
            throw error(HttpStatus.CONFLICT, "Ya tienes una membresía activa");
        }

        if (contar("SELECT COUNT(*) FROM cliente WHERE id_persona = ?", idPersona) == 0) {
            if (fechaNacimiento == null) {
                throw error(HttpStatus.BAD_REQUEST, "Falta la fecha de nacimiento");
            }
            jdbc.sql("""
                    INSERT INTO cliente (id_persona, id_sucursal_principal, codigo_qr, fecha_nacimiento)
                    VALUES (?, ?, ?, ?)""")
                    .params(idPersona, oferta.idSucursal(), UUID.randomUUID().toString(), fechaNacimiento)
                    .update();
        }

        boolean estudiante = oferta.maxIntegrantes() == 1 && oferta.precioEstudiante() != null
                && contar("SELECT COUNT(*) FROM cliente WHERE id_persona = ? AND estudiante_hasta >= CURDATE()",
                        idPersona) > 0;
        BigDecimal monto = estudiante ? oferta.precioEstudiante() : oferta.precio();

        LocalDate inicio = LocalDate.now();
        LocalDate fin = switch (oferta.duracion()) {
            case "DIARIO" -> inicio.plusDays(1);
            case "SEMANAL" -> inicio.plusWeeks(1);
            case "MENSUAL" -> inicio.plusMonths(1);
            case "TRIMESTRAL" -> inicio.plusMonths(3);
            default -> inicio.plusYears(1);
        };
        fin = fin.minusDays(1);

        var llave = new GeneratedKeyHolder();
        // Guarda una copia de las condiciones: editar el paquete no afecta lo ya vendido
        jdbc.sql("""
                INSERT INTO membresia (id_titular, id_paquete_sucursal, precio_aplicado,
                                       fecha_inicio, fecha_fin, cobro_automatico,
                                       nombre_paquete, duracion, max_integrantes,
                                       incluye_entrenador, beneficios)
                SELECT ?, ps.id_paquete_sucursal, ?, ?, ?, ?,
                       p.nombre, p.duracion, p.max_integrantes, p.incluye_entrenador, p.beneficios
                FROM paquete_sucursal ps JOIN paquete p ON p.id_paquete = ps.id_paquete
                WHERE ps.id_paquete_sucursal = ?""")
                .params(idPersona, monto, inicio, fin,
                        cobroAutomatico && "MENSUAL".equals(oferta.duracion()), idPaqueteSucursal)
                .update(llave);
        int idMembresia = llave.getKey().intValue();

        jdbc.sql("INSERT INTO membresia_integrante VALUES (?, ?, 'TITULAR')")
                .params(idMembresia, idPersona).update();

        // Pago simulado: aquí irá después la pasarela real
        String folio = "CLI-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase();
        jdbc.sql("INSERT INTO pago_cliente (id_membresia, folio, monto, metodo) VALUES (?, ?, ?, 'SIMULADO')")
                .params(idMembresia, folio, monto).update();

        jdbc.sql("UPDATE persona SET rol = 'CLIENTE' WHERE id_persona = ?").param(idPersona).update();

        return new Recibo(idMembresia, folio, monto, fin);
    }

    private long contar(String sql, Integer idPersona) {
        return jdbc.sql(sql).param(idPersona).query(Long.class).single();
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}