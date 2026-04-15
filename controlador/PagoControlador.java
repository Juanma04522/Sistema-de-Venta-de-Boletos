package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Pago;
import org.example.boletosviajes.repositorios.PagoRepositorio;
import org.example.boletosviajes.servicios.EmpleadoServicio;
import org.example.boletosviajes.servicios.PagoServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "*")
public class PagoControlador {
    private final PagoServicio pagoServicio;
    private final EmpleadoServicio empleadoServicio;

    public PagoControlador(PagoServicio pagoServicio, EmpleadoServicio empleadoServicio) {
        this.pagoServicio = pagoServicio;
        this.empleadoServicio = empleadoServicio;

    }

    @GetMapping("/mis-ventas")
    @PreAuthorize("hasAuthority('ROLE_VENTA_FISICA')")
    public List<Pago> listarMisVentas(Principal principal) {

        // Obtiene el email del empleado logueado desde el token
        String emailEmpleado = principal.getName();

        Long empleadoId;
        try {
            // Mapea el email a ID numérico del empleado
            empleadoId = empleadoServicio.obtenerIdPorEmail(emailEmpleado);
        } catch (RuntimeException e) {
            // Si el mapeo falla, lanzamos un error para detener la transacción.
            throw new RuntimeException("Error: No se pudo obtener el ID del empleado logueado para filtrar las ventas.");
        }

        // Llama al servicio que filtra los pagos por ese ID
        return pagoServicio.listarPagosPorEmpleadoId(empleadoId);
    }

    // Archivo: PagoControlador.java

    // Añadir este nuevo endpoint:
    @PostMapping("/pre-calcular")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_CLIENTE', 'ROLE_VENTA_FISICA')")
    public ResponseEntity<Map<String, Object>> preCalcularMonto(
            @RequestParam Long usuarioId,
            @RequestParam List<Long> boletoIds) {

        // Llama a la función de pre-cálculo del servicio:
        Map<String, Object> calculo = pagoServicio.preCalcularMontoTotal(usuarioId, boletoIds);

        return ResponseEntity.ok(calculo);
    }

    @GetMapping
    // CAMBIO: hasAnyAuthority con prefijos ROLE_ para listar (ADMIN y VENTA_FISICA)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_VENTA_FISICA')")
    public List<Pago> listarPagos(){
        return pagoServicio.listarPagos();
    }


    @GetMapping("/{id}")
    // CAMBIO: hasAnyAuthority con todos los roles
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_CLIENTE', 'ROLE_VENTA_FISICA')")
    public Pago obtenerPago(@PathVariable Long id){
        return pagoServicio.obtenerPorId(id);
    }

    // CAMBIO: hasAnyAuthority con todos los roles
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_CLIENTE', 'ROLE_VENTA_FISICA')")
    public Pago crearPago(Principal principal, // <<< AÑADIR PRINCIPAL AQUÍ
                          @RequestParam Long usuarioId,
                          @RequestParam List<Long> boletoIds,
                          @RequestParam String metodoPago,
                          @RequestParam(required = false) String stripeToken){

        // Inicializamos el ID del empleado como NULL.
        Long empleadoId = null;

        // 1. Obtener la información de autenticación del contexto
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 2. Verificar si el usuario tiene la autoridad de VENTA_FISICA
        boolean esVentaFisica = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_VENTA_FISICA"));

        // 3. Si es un vendedor, obtenemos su ID para asociarlo al pago.
        if (esVentaFisica) {
            String emailEmpleado = principal.getName();
            try {
                // Mapea el email a ID numérico del empleado
                empleadoId = empleadoServicio.obtenerIdPorEmail(emailEmpleado);
            } catch (RuntimeException e) {
                // Manejo de error si no se encuentra el ID del vendedor
                throw new RuntimeException("Error al obtener ID de Empleado para registrar la venta.", e);
            }
        }

        // 4. Llamar al servicio, ahora pasando el empleadoId (puede ser NULL si es un cliente)
        return pagoServicio.crearPago(usuarioId, boletoIds, metodoPago, stripeToken, empleadoId); // <<< CAMBIO AQUÍ
    }

    @PutMapping("/cancelar/{id}")
    // CAMBIO: hasAnyAuthority con todos los roles (Tu rol anterior 'ROLE_ADMINCLIENTE' era un error tipográfico)
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_CLIENTE', 'ROLE_VENTA_FISICA')")
    public Pago cancelarPago(@PathVariable Long id){
        return pagoServicio.cancelarPago(id);
    }

    @DeleteMapping("/{id}")
    // CAMBIO: hasAuthority con prefijo
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void eliminarPago(@PathVariable Long id){
        pagoServicio.eliminarPago(id);
    }
}