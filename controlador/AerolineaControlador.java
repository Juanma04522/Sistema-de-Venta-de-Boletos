package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Aerolinea;
import org.example.boletosviajes.servicios.AerolineaServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aerolineas")
public class AerolineaControlador {
    private final AerolineaServicio aerolineaServicio;

    public AerolineaControlador(AerolineaServicio aerolineaServicio) {
        this.aerolineaServicio = aerolineaServicio;
    }

    @GetMapping
    public List<Aerolinea> listarAerolineas(){
        return aerolineaServicio.listarAerolineas();
    }

    @GetMapping("/{id}")
    public Aerolinea obtenerAerolinea(@PathVariable Long id){
        return aerolineaServicio.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Aerolinea crearAerolinea(@RequestBody Aerolinea aerolinea){
        return aerolineaServicio.crearAerolinea(aerolinea);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Aerolinea actualizarAerolinea(@PathVariable Long id, @RequestBody Aerolinea aerolinea){
        return aerolineaServicio.actualicarAerolinea(id, aerolinea);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarAerolinea(@PathVariable Long id){
        aerolineaServicio.eliminarAerolinea(id);
    }
}
