package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Avion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AvionRepositorio extends JpaRepository<Avion,Long> {
}
