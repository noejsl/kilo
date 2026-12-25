package com.noe.gimnasio.membresias;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/membresias")
public class MembresiaController {
    private final MembresiaService servicio;

    public MembresiaController(MembresiaService servicio) {
        this.servicio = servicio;
    }

    public record Compra(@NotNull Integer idPaqueteSucursal,
            @Past LocalDate fechaNacimiento, boolean cobroAutomatico) {
    }

    // Quién paga se toma del token, nunca del JSON
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembresiaService.Recibo contratar(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody Compra compra) {
        return servicio.contratar(Integer.valueOf(jwt.getSubject()), compra.idPaqueteSucursal(),
                compra.fechaNacimiento(), compra.cobroAutomatico());
    }
}
