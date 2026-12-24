package com.noe.gimnasio.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    @Query(value = "SELECT COUNT(*) FROM sucursal WHERE id_sucursal = :id", nativeQuery = true)
    long contarSucursal(Integer id);
}
