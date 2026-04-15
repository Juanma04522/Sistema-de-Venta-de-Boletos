package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.MetodoPago;
import org.example.boletosviajes.entidad.Puesto;
import org.example.boletosviajes.entidad.Turno;
import org.example.boletosviajes.repositorios.MetodoPagoRepositorio;
import org.example.boletosviajes.repositorios.PuestoRepositorio;
import org.example.boletosviajes.repositorios.TurnoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
@CrossOrigin(origins = "*")
public class CatalogoControlador {

    @Autowired
    private PuestoRepositorio puestoRepo;

    @Autowired
    private TurnoRepositorio turnoRepo;

    @Autowired
    private MetodoPagoRepositorio metodoRepo;

    @GetMapping("/puestos")
    public List<Puesto> listarPuestos() {
        return puestoRepo.findAll();
    }

    @GetMapping("/turnos")
    public List<Turno> listarTurnos() {
        return turnoRepo.findAll();
    }

    @GetMapping("/metodos-pago")
    public List<MetodoPago> listarMetodos() {
        return metodoRepo.findAll();
    }
}