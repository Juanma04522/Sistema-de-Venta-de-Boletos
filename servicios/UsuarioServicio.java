package org.example.boletosviajes.servicios;

import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.entidad.Usuario;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.repositorios.UsuarioRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServicio {
    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
    }


    public Usuario crearUsuario(Usuario usuario){

        // SOLO encriptamos si la contraseña viene con texto.
        // Si viene null o vacía, nos saltamos este paso y se guarda como NULL en la BD.
        if (usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty()) {
            String hashedPassword = passwordEncoder.encode(usuario.getPassword());
            usuario.setPassword(hashedPassword);
        } else {
            usuario.setPassword(null); // Aseguramos que sea null explícito
        }

        if (usuario.getRol() == null || usuario.getRol().isEmpty()) {
            usuario.setRol("ROLE_CLIENTE");
        }
        return usuarioRepositorio.save(usuario);
    }


    public List<Usuario> listarUsuarios(){
        return usuarioRepositorio.findAll();
    }

    public Usuario obtenerPorId(Long id){
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }


    public Usuario actualizarUsuario(Long id, Usuario usuarioActualizado) {
        Usuario usuarioExistente = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar datos básicos
        usuarioExistente.setNombre(usuarioActualizado.getNombre());
        usuarioExistente.setTelefono(usuarioActualizado.getTelefono());
        usuarioExistente.setCorreo(usuarioActualizado.getCorreo());

        // --- NUEVO: Actualizar el ROL ---
        if (usuarioActualizado.getRol() != null) {
            usuarioExistente.setRol(usuarioActualizado.getRol());
        }
        // --------------------------------

        // LÓGICA INTELIGENTE DE CONTRASEÑA
        if (usuarioActualizado.getPassword() != null && !usuarioActualizado.getPassword().isEmpty()) {
            usuarioExistente.setPassword(passwordEncoder.encode(usuarioActualizado.getPassword()));
        }

        return usuarioRepositorio.save(usuarioExistente);
    }

    public void eliminarUsuario(Long id){
        Usuario usuario = obtenerPorId(id);
        usuarioRepositorio.delete(usuario);
    }

    public Optional<Usuario> findByCorreo(String correo) {
        return usuarioRepositorio.findByCorreo(correo);
    }

    public Long getIdByCorreo(String correo) {
        Usuario usuario = usuarioRepositorio.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Error de seguridad: Usuario logueado no encontrado por correo."));


        return usuario.getId();
    }

}
