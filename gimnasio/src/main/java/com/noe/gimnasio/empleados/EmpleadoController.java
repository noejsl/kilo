package com.noe.gimnasio.empleados;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/empleados")
public class EmpleadoController {
    private final EmpleadoService servicio;

    public EmpleadoController(EmpleadoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpleadoService.Respuesta registrar(@Valid @RequestBody EmpleadoRequest datos) {
        return servicio.registrar(datos);
    }
}
