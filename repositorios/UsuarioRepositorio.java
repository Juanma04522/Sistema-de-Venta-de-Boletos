package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario,Long> {
    Optional<Usuario> findByCorreo(String correo);
}
