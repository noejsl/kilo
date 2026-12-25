package com.noe.gimnasio.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final PersonaRepository personas;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(PersonaRepository personas, PasswordEncoder encoder, TokenService tokens) {
        this.personas = personas;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public record Respuesta(Integer idPersona, String rol) {
    }

    public record Sesion(String token) {
    }

    @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    public record Perfil(Integer idPersona, String nombre, String rol, String cargo, String estado) {
    }

    public Sesion iniciarSesion(LoginRequest datos) {
        Persona persona = personas.findByCorreo(datos.correo().trim().toLowerCase())
                .filter(p -> p.passwordHash != null && encoder.matches(datos.password(), p.passwordHash))
                .filter(p -> !"INACTIVO".equals(p.estado))
                // Mismo mensaje en todos los casos, para no revelar qué correos existen
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos"));
        String cargo = personas.buscarCargo(persona.idPersona).orElse(null);
        return new Sesion(tokens.crear(persona, cargo));
    }

    public Perfil perfil(Integer idPersona) {
        Persona p = personas.findById(idPersona)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String cargo = personas.buscarCargo(idPersona).orElse(null);
        return new Perfil(p.idPersona, p.nombre, p.rol, cargo, p.estado);
    }

    // Registrarse solo crea un guest; pasará a CLIENTE cuando pague
    @Transactional
    public Respuesta registrar(RegistroRequest datos) {
        String correo = datos.correo().toLowerCase();
        if (personas.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Persona persona = Persona.nueva(datos.nombre().trim(), correo, datos.telefono(),
                encoder.encode(datos.password()), "GUEST", "ACTIVO");
        personas.save(persona);

        return new Respuesta(persona.idPersona, persona.rol);
    }
}