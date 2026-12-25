package com.noe.gimnasio.auth;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Cliente {
    @Id
    Integer idPersona;
    Integer idSucursalPrincipal;
    String codigoQr;
    LocalDate fechaNacimiento;
    LocalDate estudianteHasta;
}
