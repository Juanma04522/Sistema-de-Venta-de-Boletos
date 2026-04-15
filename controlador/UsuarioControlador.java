package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Usuario;
import org.example.boletosviajes.servicios.UsuarioServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    // Solo inyectamos el servicio
    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    // 1. Listar todos los usuarios (Solo Admin)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Usuario> listarUsuarios() {
        return usuarioServicio.listarUsuarios();
    }

    // 2. CREAR USUARIO (Corregido)
    // Este endpoint sirve si un ADMIN quiere crear un cliente manualmente
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearUsuario(@RequestBody Usuario usuario) {
        try {
            // Delegamos toda la lógica (encriptar pass, asignar rol) al servicio
            Usuario nuevoUsuario = usuarioServicio.crearUsuario(usuario);
            return ResponseEntity.ok(nuevoUsuario);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear usuario: " + e.getMessage());
        }
    }

    // 3. Obtener un usuario por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuario(@PathVariable Long id, Authentication authentication) {
        Usuario usuario = usuarioServicio.obtenerPorId(id);

        String emailLogueado = authentication.getName();
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!esAdmin && !usuario.getCorreo().equals(emailLogueado)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No tienes permiso.");
        }

        return ResponseEntity.ok(usuario);
    }

    // 4. Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario usuario, Authentication authentication) {
        String emailLogueado = authentication.getName();
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Usuario original = usuarioServicio.obtenerPorId(id);

        if (!esAdmin && !original.getCorreo().equals(emailLogueado)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No puedes editar este perfil.");
        }

        if (!esAdmin) {
            usuario.setRol(original.getRol());
        }

        try {
            Usuario actualizado = usuarioServicio.actualizarUsuario(id, usuario);
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar: " + e.getMessage());
        }
    }

    // 5. Eliminar usuario
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            usuarioServicio.eliminarUsuario(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("No se puede eliminar el usuario.");
        }
    }
}