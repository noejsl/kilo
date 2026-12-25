package com.noe.gimnasio.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Se ejecuta al arrancar: crea el primer administrador si todavía no existe
@Component
public class AdminInicial implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final PersonaRepository personas;
    private final PasswordEncoder encoder;
    private final String correo;
    private final String password;

    public AdminInicial(PersonaRepository personas, PasswordEncoder encoder,
            @Value("${ADMIN_EMAIL:}") String correo,
            @Value("${ADMIN_PASSWORD:}") String password) {
        this.personas = personas;
        this.encoder = encoder;
        this.correo = correo.trim().toLowerCase();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Sin variables de entorno no hace nada
        if (correo.isBlank() || password.isBlank()) {
            return;
        }
        if (password.length() < 8) {
            log.warn("No se creó el admin: la contraseña necesita al menos 8 caracteres");
            return;
        }
        if (personas.existsByCorreo(correo)) {
            log.info("No se creó el admin: ese correo ya está registrado");
            return;
        }

        Persona admin = new Persona();
        admin.nombre = "Administrador";
        admin.correo = correo;
        admin.passwordHash = encoder.encode(password);
        admin.rol = "ADMIN";
        admin.estado = "ACTIVO";
        personas.save(admin);
        log.info("Administrador creado");
    }
}
