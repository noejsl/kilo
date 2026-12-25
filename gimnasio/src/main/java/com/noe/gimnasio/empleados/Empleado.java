package com.noe.gimnasio.empleados;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Empleado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer idEmpleado;
    Integer idPersona;
    Integer idSucursal;
    String cargo;
    BigDecimal sueldo;
    LocalDate fechaIngreso;
}
