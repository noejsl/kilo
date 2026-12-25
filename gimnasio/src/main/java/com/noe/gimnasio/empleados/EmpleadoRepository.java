package com.noe.gimnasio.empleados;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    @Query(value = "SELECT COUNT(*) FROM sucursal WHERE id_sucursal = :id", nativeQuery = true)
    long contarSucursal(Integer id);
}
