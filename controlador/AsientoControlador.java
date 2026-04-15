package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Asiento;
import org.example.boletosviajes.servicios.AsientosServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asientos")
public class AsientoControlador {
    private final AsientosServicio asientosServicio;

    public AsientoControlador(AsientosServicio asientosServicio) {
        this.asientosServicio = asientosServicio;
    }

    @GetMapping
    public List<Asiento> listarAsientos() {
        return asientosServicio.listarAsientos();
    }

    @GetMapping("/{id}")
    public Asiento obtenerAsiento(@PathVariable Long id) {
        return asientosServicio.obtenerPorId(id);
    }

    // --- AQUÍ ESTÁ EL CAMBIO ---
    @PostMapping("/generar-masivo")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Asiento> generarAsientos(
            @RequestParam Long viajeId,
            @RequestParam(defaultValue = "1500.0") double precioPremier,
            @RequestParam(defaultValue = "600.0") double precioPlus,    // <--- NUEVO
            @RequestParam(defaultValue = "0.0") double precioTurista
    ) {
        // Pasamos los 3 precios al servicio
        return asientosServicio.generarAsientosAutomaticos(viajeId, precioPremier, precioPlus, precioTurista);
    }
    // ---------------------------

    @GetMapping("/viaje/{viajeId}/disponibles")
    @PreAuthorize("permitAll()")
    public List<Asiento> listarAsientosDisponiblesPorViaje(@PathVariable Long viajeId) {
        return asientosServicio.listarAsientosDisponiblesPorViaje(viajeId);
    }

    @PutMapping("/{id}/no-disponible")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    public Asiento marcarComoNoDisponible(@PathVariable Long id) {
        Asiento asiento = asientosServicio.obtenerPorId(id);
        asientosServicio.marcarComoNoDisponible(asiento);
        return asiento;
    }

    @PutMapping("/{id}/disponible")
    @PreAuthorize("hasRole('ADMIN')")
    public Asiento marcarComoDisponible(@PathVariable Long id) {
        Asiento asiento = asientosServicio.obtenerPorId(id);
        asientosServicio.marcarComoDisponible(asiento);
        return asiento;
    }
}