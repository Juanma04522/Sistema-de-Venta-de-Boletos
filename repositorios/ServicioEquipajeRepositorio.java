
package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.ServicioEquipaje;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioEquipajeRepositorio extends JpaRepository<ServicioEquipaje, Long> {
    // No se necesitan métodos personalizados aquí, JpaRepository es suficiente para guardar y buscar.
}