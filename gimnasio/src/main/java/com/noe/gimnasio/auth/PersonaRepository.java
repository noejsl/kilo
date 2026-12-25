package com.noe.gimnasio.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    boolean existsByCorreo(String correo);

    Optional<Persona> findByCorreo(String correo);

    @Query(value = "SELECT cargo FROM empleado WHERE id_persona = :id", nativeQuery = true)
    Optional<String> buscarCargo(Integer id);
}
