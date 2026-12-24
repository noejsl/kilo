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
}
