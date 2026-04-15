package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.PuertaEmbarque;
import org.example.boletosviajes.repositorios.PuertaEmbarqueRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PuertaEmbaqueServicio {
    private final PuertaEmbarqueRepositorio puertaEmbarqueRepositorio;

    public PuertaEmbaqueServicio(PuertaEmbarqueRepositorio p) {
        this.puertaEmbarqueRepositorio = p;
    }

    public List<PuertaEmbarque> listarPuertasEmbarques(){
        return puertaEmbarqueRepositorio.findAll();
    }

    public PuertaEmbarque obtenerPorId(Long id){
        return puertaEmbarqueRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("PuertaEmbarque no encontrado"));
    }

    public PuertaEmbarque crearPuertaEmbarque(PuertaEmbarque p){
        return puertaEmbarqueRepositorio.save(p);
    }

    public PuertaEmbarque actualizarPuertaEmbarque(Long id, PuertaEmbarque puertaEmbarque){
        PuertaEmbarque p = obtenerPorId(id);
        p.setTerminal(puertaEmbarque.getTerminal());
        p.setNumeroPuerta(puertaEmbarque.getNumeroPuerta());
        return puertaEmbarqueRepositorio.save(p);
    }

    public void eliminarPuertaEmbarque(Long id){
        puertaEmbarqueRepositorio.delete(obtenerPorId(id));
    }
}
