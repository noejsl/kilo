package com.noe.gimnasio.sucursales;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sucursales")
public class SucursalController {
    private final JdbcClient jdbc;

    public SucursalController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public record Sucursal(Integer idSucursal, String nombre) {
    }

    @GetMapping
    public List<Sucursal> listar() {
        return jdbc.sql("SELECT id_sucursal, nombre FROM sucursal WHERE estado = 'ACTIVA'")
                .query(Sucursal.class)
                .list();
    }
}