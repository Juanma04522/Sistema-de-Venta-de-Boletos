package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.entidad.Puesto;
import org.example.boletosviajes.entidad.Turno;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.repositorios.PuestoRepositorio;
import org.example.boletosviajes.repositorios.TurnoRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder; // Importar
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpleadoServicio {
    private final EmpleadoRepositorio empleadoRepositorio;
    private final AerolineaServicio aerolineaServicio;
    private final PuestoRepositorio puestoRepositorio;
    private final TurnoRepositorio turnoRepositorio;
    private final PasswordEncoder passwordEncoder; // 1. Inyectar Encoder

    public EmpleadoServicio(EmpleadoRepositorio empleadoRepositorio,
                            AerolineaServicio aerolineaServicio,
                            PuestoRepositorio puestoRepositorio,
                            TurnoRepositorio turnoRepositorio,
                            PasswordEncoder passwordEncoder) { // 2. Agregar al constructor
        this.empleadoRepositorio = empleadoRepositorio;
        this.aerolineaServicio = aerolineaServicio;
        this.puestoRepositorio = puestoRepositorio;
        this.turnoRepositorio = turnoRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    // ... listar y obtener quedan igual ...
    public List<Empleado> listarEmpleados(){ return empleadoRepositorio.findAll(); }
    public Empleado obtenerPorId(Long id){ return empleadoRepositorio.findById(id).orElseThrow(() -> new RuntimeException("No encontrado")); }

    public Long obtenerIdPorEmail(String email) {
        Empleado empleado = empleadoRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Empleado logueado no encontrado por email."));
        return empleado.getId();
    }

    // 3. Método crear actualizado con PASSWORD
    public Empleado crearEmpleado(Empleado empleado, Long aerolineaId, Integer puestoId, Integer turnoId, String rawPassword){

        empleado.setAerolinea(aerolineaServicio.obtenerPorId(aerolineaId));

        if (puestoId != null) {
            Puesto puesto = puestoRepositorio.findById(puestoId).orElseThrow();
            empleado.setPuesto(puesto);
        }
        if (turnoId != null) {
            Turno turno = turnoRepositorio.findById(turnoId).orElseThrow();
            empleado.setTurno(turno);
        }

        // --- ENCRIPTAR PASSWORD ---
        if (rawPassword != null && !rawPassword.isEmpty()) {
            empleado.setPassword(passwordEncoder.encode(rawPassword));
        } else {
            // Contraseña por defecto si se les olvida ponerla
            empleado.setPassword(passwordEncoder.encode("empleado123"));
        }

        return empleadoRepositorio.save(empleado);
    }

    // Actualizar también necesita recibir password si se desea cambiar
    public Empleado actualizarEmpleado(Long id, Empleado datos, Long aerolineaId, Integer puestoId, Integer turnoId){
        Empleado e = obtenerPorId(id);
        e.setNombre(datos.getNombre());
        e.setEmail(datos.getEmail());
        e.setNumeroEmpleado(datos.getNumeroEmpleado());
        e.setAerolinea(aerolineaServicio.obtenerPorId(aerolineaId));

        if (puestoId != null) e.setPuesto(puestoRepositorio.findById(puestoId).orElseThrow());
        if (turnoId != null) e.setTurno(turnoRepositorio.findById(turnoId).orElseThrow());

        return empleadoRepositorio.save(e);
    }

    public void eliminarEmpleado(Long id){ empleadoRepositorio.deleteById(id); }
}