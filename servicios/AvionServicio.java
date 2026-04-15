package org.example.boletosviajes.servicios;

import jakarta.transaction.Transactional;
import org.example.boletosviajes.entidad.Avion;
import org.example.boletosviajes.repositorios.AerolineaRepositorio;
import org.example.boletosviajes.repositorios.AvionRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AvionServicio {
    private final AvionRepositorio avionRepositorio;
    private final AerolineaServicio aerolineaServicio;

    public AvionServicio(AvionRepositorio avionRepositorio, AerolineaServicio aerolineaServicio) {
        this.avionRepositorio = avionRepositorio;
        this.aerolineaServicio = aerolineaServicio;
    }

    public List<Avion> listarAviones(){
        return this.avionRepositorio.findAll();
    }

    public Avion obtenerPorId(Long id){
        return this.avionRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Avion no encontrado"));
    }

    @Transactional
    public Avion crearAvion(Avion avion, Long idAerolinea){
        avion.setAerolinea(aerolineaServicio.obtenerPorId(idAerolinea));
        return avionRepositorio.save(avion);
    }

    @Transactional
    public Avion actualizarAvion(Long id, Avion avion, Long idAerolinea){
        Avion a = obtenerPorId(id);
        a.setAerolinea(avion.getAerolinea());
        a.setCapacidad(avion.getCapacidad());
        a.setMatricula(avion.getMatricula());
        a.setAerolinea(aerolineaServicio.obtenerPorId(idAerolinea));
        return avionRepositorio.save(a);
    }

    @Transactional
    public void eliminarAvion(Long id){
        Avion a = obtenerPorId(id);
        avionRepositorio.delete(a);
    }
}
