package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpleadoRepositorio extends JpaRepository<Empleado,Long> {
    Optional<Empleado> findByEmail(String email);
}
