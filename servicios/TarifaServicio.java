package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Tarifa;
import org.example.boletosviajes.repositorios.TarifaRepositorio;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TarifaServicio {

    private final TarifaRepositorio tarifaRepositorio;

    public BigDecimal obtenerCostoTarifa(String nombreTarifa) {
        Tarifa tarifa = tarifaRepositorio.findByNombre(nombreTarifa)
                .orElseThrow(() -> new NoSuchElementException("Tarifa no encontrada: " + nombreTarifa));

        return tarifa.getCostoFijo();
    }
}