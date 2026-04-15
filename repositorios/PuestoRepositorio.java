package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Puesto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuestoRepositorio extends JpaRepository<Puesto, Integer> {
    // Si algún día necesitas buscar por nombre (ej: "Gerente"), Spring lo crea automático:
    // Optional<Puesto> findByNombre(String nombre);
}