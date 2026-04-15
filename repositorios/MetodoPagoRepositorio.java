package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetodoPagoRepositorio extends JpaRepository<MetodoPago, Integer> {

    // Método para buscar por el nombre exacto (útil para lógica de negocio)
    Optional<MetodoPago> findByNombre(String nombre);
}