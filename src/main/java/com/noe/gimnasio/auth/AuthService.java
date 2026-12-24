package com.noe.gimnasio.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final PersonaRepository personas;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(PersonaRepository personas, ClienteRepository clientes, PasswordEncoder encoder,
            TokenService tokens) {
        this.personas = personas;
        this.clientes = clientes;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public record Respuesta(Integer idPersona, String estado) {
    }

    public record Sesion(String token) {
    }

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

    // Si algo falla, no se guarda ni la persona ni el cliente
    @Transactional
    public Respuesta registrar(RegistroRequest datos) {
        String correo = datos.correo().toLowerCase();
        if (personas.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        if (clientes.contarSucursal(datos.idSucursal()) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sucursal no existe");
        }

        Persona persona = new Persona();
        persona.nombre = datos.nombre().trim();
        persona.correo = correo;
        persona.telefono = datos.telefono();
        persona.passwordHash = encoder.encode(datos.password());
        persona.rol = "USUARIO";
        persona.estado = "PENDIENTE";
        personas.save(persona);

        Cliente cliente = new Cliente();
        cliente.idPersona = persona.idPersona;
        cliente.idSucursalPrincipal = datos.idSucursal();
        cliente.fechaNacimiento = datos.fechaNacimiento();
        clientes.save(cliente);

        return new Respuesta(persona.idPersona, persona.estado);
    }
}
