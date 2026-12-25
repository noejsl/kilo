package com.noe.gimnasio.empleados;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmpleadoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Email @Size(max = 150) String correo,
        @Size(max = 20) String telefono,
        @Size(min = 8, max = 72) String password, // no se usa con entrenadores
        @NotNull Integer idSucursal,
        @NotNull @Pattern(regexp = "GERENTE|TRABAJADOR|ENTRENADOR") String cargo,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal sueldo,
        @NotNull LocalDate fechaIngreso) {
}
