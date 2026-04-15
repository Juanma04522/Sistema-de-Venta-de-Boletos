package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Destino;
import org.example.boletosviajes.repositorios.DestinoRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DestinoServicio {
    private final DestinoRepositorio destinoRepositorio;

    public DestinoServicio(DestinoRepositorio destinoRepositorio) {
        this.destinoRepositorio = destinoRepositorio;
    }

    public List<Destino> listarDestinos(){
        return destinoRepositorio.findAll();
    }

    public List<Destino> buscarDestinosPorCiudad(String termino) {
        return destinoRepositorio.findByCiudadContainingIgnoreCase(termino);
    }

    public Destino obtenerPorId(Long id){
        return destinoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Destino no encontrado"));
    }

    public Destino crearDestino(Destino destino){
        return destinoRepositorio.save(destino);
    }

    public Destino actualizarDestino(Long id, Destino destino){
        Destino d = obtenerPorId(id);
        d.setCiudad(destino.getCiudad());
        d.setPais(destino.getPais());
        d.setAeropuerto(destino.getAeropuerto());
        return destinoRepositorio.save(d);
    }

    public void eliminarDestino(Long id){
        destinoRepositorio.delete(obtenerPorId(id));
    }
}
