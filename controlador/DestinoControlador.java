package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Destino;
import org.example.boletosviajes.servicios.DestinoServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinos")
public class DestinoControlador {
    private final DestinoServicio destinoServicio;

    public DestinoControlador(DestinoServicio destinoServicio){
        this.destinoServicio = destinoServicio;
    }

    @GetMapping
    public List<Destino> listarDestinos(){
        return destinoServicio.listarDestinos();
    }

    @GetMapping("/buscar")
    public List<Destino> buscarDestinos(@RequestParam String termino) {
        return destinoServicio.buscarDestinosPorCiudad(termino);
    }

    @GetMapping("/{id}")
    public Destino obtenerDestino(@PathVariable Long id){
        return destinoServicio.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Destino crearDestino(@RequestBody Destino destino){
        return destinoServicio.crearDestino(destino);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Destino actualizarDestino(@PathVariable Long id, @RequestBody Destino destino){
        return destinoServicio.actualizarDestino(id, destino);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarDestino(@PathVariable Long id){
        destinoServicio.eliminarDestino(id);
    }
}
