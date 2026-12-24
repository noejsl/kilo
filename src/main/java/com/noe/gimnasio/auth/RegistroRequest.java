package com.noe.gimnasio.auth;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RegistroRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Email @Size(max = 150) String correo,
        @Size(max = 20) String telefono,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotNull Integer idSucursal) {
}
