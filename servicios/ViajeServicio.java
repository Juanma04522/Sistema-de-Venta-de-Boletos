package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Viaje;
import org.example.boletosviajes.repositorios.ViajeRepositorio;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ViajeServicio {
    public final ViajeRepositorio viajeRepositorio;

    public ViajeServicio(ViajeRepositorio repositorio){
        this.viajeRepositorio = repositorio;
    }

    public List<Viaje> listarViajes(){
        return viajeRepositorio.findAll();
    }


    public List<Viaje> buscarVuelosDisponibles(Long origenId, Long destinoId, String fechaSalida) {
        LocalDate localDate = LocalDate.parse(fechaSalida, DateTimeFormatter.ISO_LOCAL_DATE);
        Date sqlDate = Date.valueOf(localDate);
        return viajeRepositorio.buscarPorOrigenDestinoEstadoYFecha(
                origenId,
                destinoId,
                "Programado",
                sqlDate
        );
    }

    public Viaje obtenerPorId(Long id){
        return viajeRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Viaje no encontrado"));
    }

    public Viaje crearViaje(Viaje viaje){
        return viajeRepositorio.save(viaje);
    }

    public Viaje actualizarViaje(Long id, Viaje v){
        Viaje viaje = obtenerPorId(id);
        viaje.setOrigen(v.getOrigen());
        viaje.setDestino(v.getDestino());
        viaje.setFechaSalida(v.getFechaSalida());
        viaje.setFechaLlegada(v.getFechaLlegada());
        viaje.setAvion(v.getAvion());
        viaje.setPrecioBase(v.getPrecioBase());
        viaje.setEstado(v.getEstado());
        viaje.setPuertaEmbarque(v.getPuertaEmbarque());
        return viajeRepositorio.save(viaje);
    }

    public void eliminarViaje(Long id){
        Viaje viaje = obtenerPorId(id);
        viajeRepositorio.delete(viaje);
    }
}
