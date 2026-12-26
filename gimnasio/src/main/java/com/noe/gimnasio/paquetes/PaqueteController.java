package com.noe.gimnasio.paquetes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/paquetes")
public class PaqueteController {
    private final JdbcClient jdbc;

    public PaqueteController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public record NuevoPaquete(@NotBlank @Size(max = 100) String nombre,
            @NotNull @Pattern(regexp = "DIARIO|SEMANAL|MENSUAL|TRIMESTRAL|ANUAL") String duracion,
            @NotNull @Min(1) Integer maxIntegrantes,
            boolean incluyeEntrenador, @Size(max = 500) String beneficios) {
    }

    public record NuevoPrecio(@NotNull Integer idSucursal,
            @NotNull @Positive BigDecimal precio, @Positive BigDecimal precioEstudiante) {
    }

    public record Creado(Integer id) {
    }

    public record Vista(Integer idPaqueteSucursal, String nombre, String duracion,
            Integer maxIntegrantes, Boolean incluyeEntrenador, String beneficios,
            BigDecimal precio, BigDecimal precioEstudiante) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Creado crear(@Valid @RequestBody NuevoPaquete p) {
        var llave = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO paquete (nombre, duracion, max_integrantes, incluye_entrenador, beneficios)
                VALUES (?, ?, ?, ?, ?)""")
                .params(p.nombre(), p.duracion(), p.maxIntegrantes(), p.incluyeEntrenador())
                .param(p.beneficios())
                .update(llave);
        return new Creado(llave.getKey().intValue());
    }

    // Si antes se quitó de la sucursal, se reactiva con los precios nuevos
    @PostMapping("/{idPaquete}/sucursales")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Creado ofrecer(@PathVariable Integer idPaquete, @Valid @RequestBody NuevoPrecio p) {
        int reactivado = jdbc.sql("""
                UPDATE paquete_sucursal SET activo = TRUE, precio = ?, precio_estudiante = ?
                WHERE id_paquete = ? AND id_sucursal = ? AND NOT activo""")
                .param(p.precio()).param(p.precioEstudiante()).param(idPaquete).param(p.idSucursal())
                .update();
        if (reactivado == 1) {
            return new Creado(jdbc.sql("""
                    SELECT id_paquete_sucursal FROM paquete_sucursal
                    WHERE id_paquete = ? AND id_sucursal = ?""")
                    .params(idPaquete, p.idSucursal()).query(Integer.class).single());
        }
        var llave = new GeneratedKeyHolder();
        try {
            jdbc.sql("""
                    INSERT INTO paquete_sucursal (id_paquete, id_sucursal, precio, precio_estudiante)
                    VALUES (?, ?, ?, ?)""")
                    .param(idPaquete).param(p.idSucursal()).param(p.precio())
                    .param(p.precioEstudiante())
                    .update(llave);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya se ofrece ahí, o no existe el paquete o la sucursal");
        }
        return new Creado(llave.getKey().intValue());
    }

    @GetMapping
    public List<Vista> listar(@RequestParam Integer idSucursal) {
        return jdbc.sql("""
                SELECT ps.id_paquete_sucursal, p.nombre, p.duracion, p.max_integrantes,
                       p.incluye_entrenador, p.beneficios, ps.precio, ps.precio_estudiante
                FROM paquete_sucursal ps JOIN paquete p ON p.id_paquete = ps.id_paquete
                WHERE ps.id_sucursal = ? AND ps.activo""")
                .param(idSucursal)
                .query(Vista.class)
                .list();
    }

    public record Resumen(Integer idPaquete, String nombre, String duracion,
            Integer maxIntegrantes, Boolean incluyeEntrenador, String beneficios) {
    }

    public record Precios(@NotNull @Positive BigDecimal precio, @Positive BigDecimal precioEstudiante) {
    }

    @GetMapping("/catalogo")
    public List<Resumen> catalogo() {
        return jdbc.sql("""
                SELECT id_paquete, nombre, duracion, max_integrantes, incluye_entrenador, beneficios
                FROM paquete WHERE activo""")
                .query(Resumen.class)
                .list();
    }

    @PutMapping("/{idPaquete}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void editar(@PathVariable Integer idPaquete, @Valid @RequestBody NuevoPaquete p) {
        jdbc.sql("""
                UPDATE paquete SET nombre = ?, duracion = ?, max_integrantes = ?,
                       incluye_entrenador = ?, beneficios = ?
                WHERE id_paquete = ? AND activo""")
                .params(p.nombre(), p.duracion(), p.maxIntegrantes(), p.incluyeEntrenador())
                .param(p.beneficios()).param(idPaquete)
                .update();
    }

    // Con ventas solo se desactiva, para conservar el historial
    @DeleteMapping("/{idPaquete}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@PathVariable Integer idPaquete) {
        if (ventas(idPaquete) > 0) {
            jdbc.sql("UPDATE paquete SET activo = FALSE WHERE id_paquete = ?").param(idPaquete).update();
            jdbc.sql("UPDATE paquete_sucursal SET activo = FALSE WHERE id_paquete = ?").param(idPaquete).update();
        } else {
            jdbc.sql("DELETE FROM paquete_sucursal WHERE id_paquete = ?").param(idPaquete).update();
            jdbc.sql("DELETE FROM paquete WHERE id_paquete = ?").param(idPaquete).update();
        }
    }

    @PutMapping("/sucursales/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPrecio(@PathVariable Integer id, @Valid @RequestBody Precios p) {
        jdbc.sql("UPDATE paquete_sucursal SET precio = ?, precio_estudiante = ? WHERE id_paquete_sucursal = ?")
                .param(p.precio()).param(p.precioEstudiante()).param(id)
                .update();
    }

    @DeleteMapping("/sucursales/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void quitar(@PathVariable Integer id) {
        long vendidas = jdbc.sql("SELECT COUNT(*) FROM membresia WHERE id_paquete_sucursal = ?")
                .param(id).query(Long.class).single();
        String sql = vendidas > 0
                ? "UPDATE paquete_sucursal SET activo = FALSE WHERE id_paquete_sucursal = ?"
                : "DELETE FROM paquete_sucursal WHERE id_paquete_sucursal = ?";
        jdbc.sql(sql).param(id).update();
    }

    // Envía el mensaje del error para mostrarlo en React
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail fallo(ResponseStatusException e) {
        return e.getBody();
    }

    private long ventas(Integer idPaquete) {
        return jdbc.sql("""
                SELECT COUNT(*) FROM membresia m
                JOIN paquete_sucursal ps ON ps.id_paquete_sucursal = m.id_paquete_sucursal
                WHERE ps.id_paquete = ?""")
                .param(idPaquete).query(Long.class).single();
    }
}