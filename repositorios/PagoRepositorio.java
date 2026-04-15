package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepositorio extends JpaRepository<Pago,Long> {
    List<Pago> findByEmpleadoVendedorId(Long empleadoId);
}
