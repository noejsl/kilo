package com.noe.gimnasio.auth;

import jakarta.persistence.*;

@Entity
public class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer idPersona;
    String nombre;
    String correo;
    String telefono;
    String passwordHash;
    String rol;
    String estado;

    // Permite crear personas desde otros paquetes, como "empleados"
    public static Persona nueva(String nombre, String correo, String telefono,
            String passwordHash, String rol, String estado) {
        Persona p = new Persona();
        p.nombre = nombre;
        p.correo = correo;
        p.telefono = telefono;
        p.passwordHash = passwordHash;
        p.rol = rol;
        p.estado = estado;
        return p;
    }

    public Integer getIdPersona() {
        return idPersona;
    }
}