package org.example.boletosviajes.controlador;

import lombok.Data;
import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.servicios.EmpleadoServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@CrossOrigin(origins = "*")
public class EmpleadosControlador {
    private final EmpleadoServicio empleadoServicio;

    public EmpleadosControlador(EmpleadoServicio empleadoServicio){
        this.empleadoServicio = empleadoServicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Empleado> listarEmpleados(){ return empleadoServicio.listarEmpleados(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Empleado obtenerEmpleado(@PathVariable Long id){ return empleadoServicio.obtenerPorId(id); }

    @PostMapping("/{aerolineaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Empleado crearEmpleado(@RequestBody EmpleadoRequest request, @PathVariable Long aerolineaId) {
        Empleado emp = new Empleado();
        emp.setNombre(request.getNombre());
        emp.setEmail(request.getEmail());
        emp.setNumeroEmpleado(request.getNumeroEmpleado());

        // Pasamos la contraseña (request.getPassword) al servicio
        return empleadoServicio.crearEmpleado(
                emp,
                aerolineaId,
                request.getPuestoId(),
                request.getTurnoId(),
                request.getPassword() // <--- ESTO FALTABA
        );
    }

    // Actualizar y Eliminar quedan igual...
    @PutMapping("/{id}/{aerolineaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Empleado actualizarEmpleado(@PathVariable Long id, @RequestBody EmpleadoRequest request, @PathVariable Long aerolineaId) {
        Empleado emp = new Empleado();
        emp.setNombre(request.getNombre());
        emp.setEmail(request.getEmail());
        emp.setNumeroEmpleado(request.getNumeroEmpleado());
        return empleadoServicio.actualizarEmpleado(id, emp, aerolineaId, request.getPuestoId(), request.getTurnoId());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarEmpleado(@PathVariable Long id){ empleadoServicio.eliminarEmpleado(id); }

    @Data
    static class EmpleadoRequest {
        private String nombre;
        private String email;
        private String numeroEmpleado;
        private String password; // <--- ESTE CAMPO ES VITAL
        private Integer puestoId;
        private Integer turnoId;
    }
}