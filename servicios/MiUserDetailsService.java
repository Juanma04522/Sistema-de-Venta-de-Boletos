package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.entidad.Usuario;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.repositorios.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.Optional;

@Service
public class MiUserDetailsService implements UserDetailsService {

    @Autowired private UsuarioRepositorio usuarioRepositorio;
    @Autowired private EmpleadoRepositorio empleadoRepositorio;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {

        // 1. BUSCAR EN CLIENTES
        // 1. BUSCAR EN CLIENTES
        Optional<Usuario> usuarioOpt = usuarioRepositorio.findByCorreo(correo);
        if (usuarioOpt.isPresent()) {
            Usuario u = usuarioOpt.get();

            // VALIDACIÓN NUEVA: Si el usuario es de "mostrador" (password null), no puede entrar
            if (u.getPassword() == null) {
                throw new UsernameNotFoundException("Esta cuenta es de mostrador y no tiene contraseña web activa.");
            }

            return new User(u.getCorreo(), u.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_CLIENTE")));
        }

        // 2. BUSCAR EN EMPLEADOS (Staff)
        Optional<Empleado> empleadoOpt = empleadoRepositorio.findByEmail(correo);
        if (empleadoOpt.isPresent()) {
            Empleado e = empleadoOpt.get();

            // Seguridad: Si el empleado no tiene pass configurada en BD, no entra
            if (e.getPassword() == null || e.getPassword().isEmpty()) {
                throw new UsernameNotFoundException("Empleado sin credenciales de acceso");
            }

            // Calculamos el rol dinámicamente según su Puesto
            String rol = e.getRolDerivado();

            return new User(e.getEmail(), e.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority(rol)));
        }

        throw new UsernameNotFoundException("Credenciales incorrectas");
    }
}