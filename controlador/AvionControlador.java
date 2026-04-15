package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Avion;
import org.example.boletosviajes.servicios.AvionServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aviones")
@CrossOrigin(origins = "*")
public class AvionControlador {
    private final AvionServicio avionServicio;

    public AvionControlador(AvionServicio avionServicio) {
        this.avionServicio = avionServicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Avion> listarAviones() {
        return avionServicio.listarAviones();
    }

    @GetMapping("/{id}")
    public Avion obtenerAvionPorId(@PathVariable Long id) {
        return avionServicio.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Avion crearAvion(@RequestBody Avion avion, @RequestParam Long aerolineaId) {
        return avionServicio.crearAvion(avion, aerolineaId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Avion actualizarAvion(@PathVariable Long id, @RequestBody Avion avion,  @RequestParam Long aerolineaId) {
        return avionServicio.actualizarAvion(id, avion, aerolineaId);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarAvion(@PathVariable Long id) {
        avionServicio.eliminarAvion(id);
    }
}
