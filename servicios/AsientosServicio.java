package org.example.boletosviajes.servicios;

import jakarta.transaction.Transactional;
import org.example.boletosviajes.entidad.Asiento;
import org.example.boletosviajes.entidad.Avion;
import org.example.boletosviajes.entidad.Viaje;
import org.example.boletosviajes.repositorios.AsientoRepositorio;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AsientosServicio {
    private final AsientoRepositorio asientoRepositorio;
    private final ViajeServicio viajeServicio;

    public AsientosServicio(AsientoRepositorio asientoRepositorio, ViajeServicio viajeServicio) {
        this.asientoRepositorio = asientoRepositorio;
        this.viajeServicio = viajeServicio;
    }

    public List<Asiento> listarAsientos(){
        return asientoRepositorio.findAll();
    }

    @Transactional
    public List<Asiento> listarAsientosDisponiblesPorViaje(Long viajeId) {
        return asientoRepositorio.findByViajeIdAndDisponibleTrue(viajeId);
    }

    // --- AQUÍ ESTÁ LA LÓGICA DE LAS 3 CLASES ---
    @Transactional
    public List<Asiento> generarAsientosAutomaticos(Long viajeId, double pPremier, double pPlus, double pTurista) {

        Viaje viaje = viajeServicio.obtenerPorId(viajeId);
        Avion avion = viaje.getAvion();

        int capacidadTotal = avion.getCapacidad();
        String config = avion.getConfiguracionAsientos();
        if (config == null) config = "3-3"; // Valor por defecto

        // 1. OBTENER DATOS DE FILAS DEL PROPIO AVIÓN
        int limitePremier = avion.getFilasPremier();
        int limitePlus = limitePremier + avion.getFilasPlus();

        // 2. DEFINIR LETRAS SEGÚN MODELO DE AVIÓN
        char[] letras;
        switch (config) {
            case "2-2": // Embraer (Regional): A, C | D, F
                letras = new char[]{'A', 'C', 'D', 'F'};
                break;
            case "2-3-2": // Boeing 767: A,C | D,E,F | H,K
                letras = new char[]{'A', 'C', 'D', 'E', 'F', 'H', 'K'};
                break;
            case "3-3-3": // Dreamliner: A,B,C | D,E,F | H,J,K
                letras = new char[]{'A', 'B', 'C', 'D', 'E', 'F', 'H', 'J', 'K'};
                break;
            case "3-4-3": // Jumbo: A,B,C | D,E,F,G | H,J,K
                letras = new char[]{'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K'};
                break;
            case "3-3": // Estándar
            default:
                letras = new char[]{'A', 'B', 'C', 'D', 'E', 'F'};
                break;
        }

        List<Asiento> asientosNuevos = new ArrayList<>();
        int asientosCreados = 0;
        int numeroFila = 1;

        // 3. GENERAR HASTA LLENAR LA CAPACIDAD
        while (asientosCreados < capacidadTotal) {
            for (char letra : letras) {
                if (asientosCreados >= capacidadTotal) break;

                Asiento asiento = new Asiento();
                asiento.setViaje(viaje);
                asiento.setAvion(avion);
                asiento.setNumeroAsiento(numeroFila + String.valueOf(letra));
                asiento.setDisponible(true);

                // 4. ASIGNAR CLASE SEGÚN LA ESTRUCTURA DEL AVIÓN
                if (numeroFila <= limitePremier) {
                    asiento.setClase("Premier");
                    asiento.setPrecioExtra(pPremier);
                } else if (numeroFila <= limitePlus) {
                    asiento.setClase("Turista Plus");
                    asiento.setPrecioExtra(pPlus);
                } else {
                    asiento.setClase("Económica");
                    asiento.setPrecioExtra(pTurista);
                }

                asientosNuevos.add(asiento);
                asientosCreados++;
            }
            numeroFila++;
        }
        return asientoRepositorio.saveAll(asientosNuevos);
    }

    public Asiento obtenerPorId(Long id){
        return asientoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Asiento no encontrado"));
    }

    public void marcarComoNoDisponible(Asiento asiento){
        asiento.setDisponible(false);
        asientoRepositorio.save(asiento);
    }

    public void marcarComoDisponible(Asiento asiento){
        asiento.setDisponible(true);
        asientoRepositorio.save(asiento);
    }
}