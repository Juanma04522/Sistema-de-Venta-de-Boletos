package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Destino;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DestinoRepositorio extends JpaRepository<Destino,Long> {
    List<Destino> findByCiudadContainingIgnoreCase(String termino);
}
