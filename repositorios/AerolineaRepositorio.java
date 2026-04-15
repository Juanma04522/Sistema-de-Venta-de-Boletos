package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Aerolinea;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AerolineaRepositorio extends JpaRepository<Aerolinea,Long> {
}
