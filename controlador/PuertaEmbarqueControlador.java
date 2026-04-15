package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.PuertaEmbarque;
import org.example.boletosviajes.servicios.PuertaEmbaqueServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/puertas-embarque")
@CrossOrigin(origins = "*")
public class PuertaEmbarqueControlador {
    private final PuertaEmbaqueServicio puertaEmbarqueServicio;

    public PuertaEmbarqueControlador(PuertaEmbaqueServicio puertaEmbarqueServicio){
        this.puertaEmbarqueServicio = puertaEmbarqueServicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PuertaEmbarque> listarPuertas(){
        return puertaEmbarqueServicio.listarPuertasEmbarques();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PuertaEmbarque obtenerPuerta(@PathVariable Long id){
        return puertaEmbarqueServicio.obtenerPorId(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PuertaEmbarque crearPuerta(@RequestBody PuertaEmbarque puerta){
        return puertaEmbarqueServicio.crearPuertaEmbarque(puerta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PuertaEmbarque actualizarPuerta(@PathVariable Long id, @RequestBody PuertaEmbarque puerta){
        return puertaEmbarqueServicio.actualizarPuertaEmbarque(id, puerta);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarPuerta(@PathVariable Long id){
        puertaEmbarqueServicio.eliminarPuertaEmbarque(id);
    }
}

