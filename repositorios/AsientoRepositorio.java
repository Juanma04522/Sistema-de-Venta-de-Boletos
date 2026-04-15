package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Asiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsientoRepositorio extends JpaRepository<Asiento,Long> {
    List<Asiento> findByViajeIdAndDisponibleTrue(Long viajeId);
}
