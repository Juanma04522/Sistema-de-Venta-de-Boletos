package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Boleto;
import org.example.boletosviajes.entidad.ServicioEquipaje;
import org.example.boletosviajes.repositorios.ServicioEquipajeRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ServicioEquipajeServicio {

    private final ServicioEquipajeRepositorio servicioEquipajeRepositorio;
    private final TarifaServicio tarifaServicio;

    private static final String TARIFA_BASE_EQUIPAJE = "EQUIPAJE_ADICIONAL_COSTO_BASE";

    @Transactional
    public ServicioEquipaje registrarEquipajeExtra(Boleto boleto, int cantidadPiezas) {
        if (cantidadPiezas <= 0) {
            // No se registra si no hay piezas, aunque el front debería validarlo
            return null;
        }

        BigDecimal costoUnitario = tarifaServicio.obtenerCostoTarifa(TARIFA_BASE_EQUIPAJE);
        BigDecimal costoTotal = costoUnitario.multiply(new BigDecimal(cantidadPiezas));

        ServicioEquipaje nuevoServicio = new ServicioEquipaje();
        nuevoServicio.setBoleto(boleto);
        nuevoServicio.setCantidadPiezas(cantidadPiezas);
        nuevoServicio.setCostoPorPieza(costoUnitario);
        nuevoServicio.setCostoTotal(costoTotal);

        // Guardar el registro. Esto dispara el TRIGGER de la DB para actualizar el Boleto.
        return servicioEquipajeRepositorio.save(nuevoServicio);
    }
}