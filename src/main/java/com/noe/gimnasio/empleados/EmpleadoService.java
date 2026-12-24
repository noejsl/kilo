package com.noe.gimnasio.empleados;

import com.noe.gimnasio.auth.Persona;
import com.noe.gimnasio.auth.PersonaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmpleadoService {
    private final PersonaRepository personas;
    private final EmpleadoRepository empleados;
    private final PasswordEncoder encoder;

    public EmpleadoService(PersonaRepository personas, EmpleadoRepository empleados, PasswordEncoder encoder) {
        this.personas = personas;
        this.empleados = empleados;
        this.encoder = encoder;
    }

    public record Respuesta(Integer idEmpleado, Integer idPersona, String cargo) {
    }

    @Transactional
    public Respuesta registrar(EmpleadoRequest datos) {
        String correo = datos.correo().toLowerCase();
        if (personas.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        if (empleados.contarSucursal(datos.idSucursal()) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La sucursal no existe");
        }

        // Los entrenadores no usan la app: se guardan sin contraseña
        String hash = null;
        if (!"ENTRENADOR".equals(datos.cargo())) {
            if (datos.password() == null || datos.password().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la contraseña");
            }
            hash = encoder.encode(datos.password());
        }

        Persona persona = personas.save(Persona.nueva(
                datos.nombre().trim(), correo, datos.telefono(), hash, "PERSONAL", "ACTIVO"));

        Empleado empleado = new Empleado();
        empleado.idPersona = persona.getIdPersona();
        empleado.idSucursal = datos.idSucursal();
        empleado.cargo = datos.cargo();
        empleado.sueldo = datos.sueldo();
        empleado.fechaIngreso = datos.fechaIngreso();
        empleados.save(empleado);

        return new Respuesta(empleado.idEmpleado, empleado.idPersona, empleado.cargo);
    }
}
