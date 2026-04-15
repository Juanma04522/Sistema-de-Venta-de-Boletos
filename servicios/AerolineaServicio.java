package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Aerolinea;
import org.example.boletosviajes.repositorios.AerolineaRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AerolineaServicio {
    private final AerolineaRepositorio aerolineaRepositorio;

    public AerolineaServicio(AerolineaRepositorio repositorio) {
        this.aerolineaRepositorio = repositorio;
    }

    public List<Aerolinea> listarAerolineas() {
        return this.aerolineaRepositorio.findAll();
    }

    public Aerolinea obtenerPorId(Long id) {
        return this.aerolineaRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Aerolinea no encontrada"));
    }

    public Aerolinea crearAerolinea(Aerolinea aerolinea) {
        return this.aerolineaRepositorio.save(aerolinea);
    }

    public Aerolinea actualicarAerolinea(Long id, Aerolinea datos){
        Aerolinea aerolinea = this.obtenerPorId(id);
        aerolinea.setNombre(datos.getNombre());
        aerolinea.setPais(datos.getPais());
        aerolinea.setCodigoIATA(datos.getCodigoIATA());
        return aerolineaRepositorio.save(aerolinea);
    }

    public void eliminarAerolinea(Long id){
        Aerolinea aerolinea = this.obtenerPorId(id);
        aerolineaRepositorio.delete(aerolinea);
    }
}
