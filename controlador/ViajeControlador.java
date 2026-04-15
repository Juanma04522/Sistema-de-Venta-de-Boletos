package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Viaje;
import org.example.boletosviajes.servicios.ViajeServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/viajes")
public class ViajeControlador {
    private final ViajeServicio viajeServicio;

    public ViajeControlador(ViajeServicio viajeServicio) {
        this.viajeServicio = viajeServicio;
    }

    @GetMapping
    public List<Viaje> listarViajes() {
        return viajeServicio.listarViajes();
    }

    @GetMapping("/buscar")
    @PreAuthorize("permitAll()")
    public List<Viaje> buscarVuelos(
            @RequestParam Long origenId,
            @RequestParam Long destinoId,
            @RequestParam String fecha
    ) {
        return viajeServicio.buscarVuelosDisponibles(origenId, destinoId, fecha);
    }

    @GetMapping("/{id}")
    public Viaje obtenerViaje(@PathVariable Long id) {
        return viajeServicio.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Viaje crearViaje(@RequestBody Viaje viaje) {
        return viajeServicio.crearViaje(viaje);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Viaje actualizarViaje(@PathVariable Long id, @RequestBody Viaje viaje) {
        return viajeServicio.actualizarViaje(id, viaje);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarViaje(@PathVariable Long id) {
        viajeServicio.eliminarViaje(id);
    }
}
