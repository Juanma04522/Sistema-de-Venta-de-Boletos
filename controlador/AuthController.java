package org.example.boletosviajes.controlador;

import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.entidad.Usuario;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.repositorios.UsuarioRepositorio;
import org.example.boletosviajes.seguridad.AuthRequest;
import org.example.boletosviajes.seguridad.AuthResponse;
import org.example.boletosviajes.seguridad.JwtService;
import org.example.boletosviajes.servicios.UsuarioServicio;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Importante para evitar bloqueos CORS
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioServicio usuarioServicio;

    // NUEVAS INYECCIONES PARA BUSCAR EN AMBAS TABLAS
    private final UsuarioRepositorio usuarioRepositorio;
    private final EmpleadoRepositorio empleadoRepositorio;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioServicio usuarioServicio,
                          UsuarioRepositorio usuarioRepositorio,
                          EmpleadoRepositorio empleadoRepositorio) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioServicio = usuarioServicio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.empleadoRepositorio = empleadoRepositorio;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {

        // 1. Verificar credenciales (Esto usa MiUserDetailsService que ya configuramos)
        // Si la contraseña o usuario están mal, esto lanza una excepción y se detiene aquí.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. Determinar QUIÉN hizo login para devolver sus datos (ID, Nombre, Rol)
        String email = request.getEmail();
        Long id = null;
        String nombre = "";
        String rol = "";

        // A. Buscamos en CLIENTES
        Optional<Usuario> usuarioOpt = usuarioRepositorio.findByCorreo(email);

        if (usuarioOpt.isPresent()) {
            // ES UN CLIENTE
            Usuario u = usuarioOpt.get();
            id = u.getId();
            nombre = u.getNombre();
            rol = "ROLE_CLIENTE";
        } else {
            // B. Buscamos en EMPLEADOS (Staff)
            Optional<Empleado> empleadoOpt = empleadoRepositorio.findByEmail(email);

            if (empleadoOpt.isPresent()) {
                // ES STAFF (Admin o Venta)
                Empleado e = empleadoOpt.get();
                id = e.getId();
                nombre = e.getNombre();
                // El rol se calcula dinámicamente según el puesto (método que agregamos a la entidad)
                rol = e.getRolDerivado();
            } else {
                // Esto no debería pasar si authenticationManager pasó, pero por seguridad:
                throw new RuntimeException("Error de integridad: Usuario autenticado no encontrado en BD.");
            }
        }

        // 3. Generar Token
        // Nota: Asegúrate de que tu jwtService.generateToken acepte (email, rol) o (userDetails).
        // Si tu método pide UserDetails, puedes obtenerlo del contexto o pasar los strings si lo modificaste.
        // Asumiremos que tu JwtService puede generar token con usuario/rol o que tienes un método para ello.
        // Si usas el estándar:
        String token = jwtService.generateToken(email, rol);

        // 4. Devolver respuesta unificada
        return new AuthResponse(token, id, nombre, rol);
    }

    @PostMapping("/register")
    public Usuario register(@RequestBody Usuario nuevoUsuario) {
        // El registro sigue siendo solo para CLIENTES finales
        return usuarioServicio.crearUsuario(nuevoUsuario);
    }
}