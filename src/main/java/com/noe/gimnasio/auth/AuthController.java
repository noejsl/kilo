package com.noe.gimnasio.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthService.Respuesta registrar(@Valid @RequestBody RegistroRequest datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    public AuthService.Sesion login(@Valid @RequestBody LoginRequest datos) {
        return auth.iniciarSesion(datos);
    }

    // Solo responde si la petición trae un token válido
    @GetMapping("/yo")
    public AuthService.Perfil yo(@AuthenticationPrincipal Jwt jwt) {
        return auth.perfil(Integer.valueOf(jwt.getSubject()));
    }
}
