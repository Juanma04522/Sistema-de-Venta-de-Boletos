package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TarifaRepositorio extends JpaRepository<Tarifa, Long> {

    // Método necesario para buscar el costo de TUA o EQUIPAJE_ADICIONAL_COSTO_BASE
    Optional<Tarifa> findByNombre(String nombre);
}