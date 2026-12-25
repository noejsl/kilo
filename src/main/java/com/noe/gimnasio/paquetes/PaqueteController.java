package com.noe.gimnasio.paquetes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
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
            @NotNull @Pattern(regexp = "SEMANAL|MENSUAL|ANUAL") String duracion,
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

    @PostMapping("/{idPaquete}/sucursales")
    @ResponseStatus(HttpStatus.CREATED)
    public Creado ofrecer(@PathVariable Integer idPaquete, @Valid @RequestBody NuevoPrecio p) {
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
}
