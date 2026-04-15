package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Boleto;
import org.example.boletosviajes.entidad.Usuario;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.servicios.BoletoServicio;
import org.example.boletosviajes.servicios.UsuarioServicio;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.itextpdf.text.DocumentException;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/boletos")
@CrossOrigin(origins = "*")
public class BoletoControlador {
    private final BoletoServicio boletoServicio;
    private final UsuarioServicio usuarioServicio;
    private final EmpleadoRepositorio empleadoRepositorio;

    public BoletoControlador(BoletoServicio boletoServicio, UsuarioServicio usuarioServicio, EmpleadoRepositorio empleadoRepositorio) {
        this.boletoServicio = boletoServicio;
        this.usuarioServicio = usuarioServicio;
        this.empleadoRepositorio = empleadoRepositorio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Boleto> listarBoletos(){
        return boletoServicio.listarBoletos();
    }

    @GetMapping("/mis-boletos")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE', 'ROLE_VENTA_FISICA')")
    public List<Boleto> listarMisBoletos(Authentication authentication) {
        String correo = authentication.getName();
        Long idBusqueda = null;

        // 1. Intentar buscar como Cliente
        try {
            idBusqueda = usuarioServicio.getIdByCorreo(correo);
        } catch (Exception e) {
            // 2. Si no es cliente, buscar como Empleado
            var emp = empleadoRepositorio.findByEmail(correo).orElse(null);
            if (emp != null) idBusqueda = emp.getId();
        }

        if (idBusqueda != null) {
            return boletoServicio.obtenerBoletosPorUsuario(idBusqueda);
        }
        return Collections.emptyList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE', 'ROLE_VENTA_FISICA')")
    public Boleto obtenerBoleto(@PathVariable Long id){
        return boletoServicio.obtenerPorId(id);
    }

    @PostMapping("/reservar-multiples")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE', 'ROLE_VENTA_FISICA')")
    public ResponseEntity<?> crearVariosBoletos(
            @RequestParam Long viajeId,
            @RequestParam(required = false) Long usuarioId, // ID de quien está logueado
            @RequestParam(required = false) String correoComprador,
            @RequestParam(required = false) Double descuento,
            @RequestParam List<Long> asientoIds,
            @RequestParam List<String> nombresPasajeros,
            @RequestParam List<String> tiposPasajeros,
            @RequestParam List<Integer> piezasEquipaje) {

        try {
            Long idClienteFinal = usuarioId;
            Long idVendedor = null; // Variable para el empleado

            // DETECTAR SI ES VENTA FÍSICA
            // Si mandan un correo diferente (el del cliente) Y hay un usuarioId logueado
            if (correoComprador != null && !correoComprador.trim().isEmpty()) {

                // El usuarioId que llegó es del EMPLEADO, lo guardamos como vendedor
                idVendedor = usuarioId;

                // Ahora buscamos/creamos al CLIENTE real
                Usuario usuarioExistente = usuarioServicio.findByCorreo(correoComprador).orElse(null);
                if (usuarioExistente == null) {
                    Usuario nuevoUsuario = new Usuario();
                    nuevoUsuario.setCorreo(correoComprador);
                    nuevoUsuario.setNombre(nombresPasajeros.isEmpty() ? "Cliente Taquilla" : nombresPasajeros.get(0));
                    nuevoUsuario.setTelefono("Sin teléfono");
                    nuevoUsuario.setRol("ROLE_CLIENTE");
                    nuevoUsuario.setPassword(null);
                    usuarioExistente = usuarioServicio.crearUsuario(nuevoUsuario);
                }
                idClienteFinal = usuarioExistente.getId();
            }

            if (idClienteFinal == null) return ResponseEntity.badRequest().body("Error: Usuario no identificado.");

            List<Boleto> boletos = boletoServicio.crearBoletos(
                    idClienteFinal,
                    viajeId,
                    asientoIds,
                    nombresPasajeros,
                    tiposPasajeros,
                    descuento,
                    piezasEquipaje,
                    idVendedor // <--- PASAMOS EL ID DEL EMPLEADO AQUÍ
            );

            return ResponseEntity.ok(boletos);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE', 'ROLE_VENTA_FISICA')")
    public void cancelarBoleto(@PathVariable Long id){
        boletoServicio.cancelarBoleto(id);
    }

    // ============ ENDPOINT PARA DESCARGAR PDF ================
    @GetMapping("/boleto/pdf/{id}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<byte[]> descargarBoletoPDF(
            @PathVariable Long id,
            @RequestParam(value = "token", required = true) String tokenManual)
    {
        try {
            byte[] pdfBytes = boletoServicio.generarBoletoPDF(id);
            String filename = "Pase_Abordar_" + id + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(("Error: Boleto no encontrado o " + e.getMessage()).getBytes());
        } catch (DocumentException | IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error al generar el PDF: " + e.getMessage()).getBytes());
        }
    }
}