package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Boleto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoletoRepositorio extends JpaRepository<Boleto,Long> {
    List<Boleto> findByPagoId(Long pagoId);
    List<Boleto> findByUsuarioId(Long usuarioId);

    @Query("SELECT b FROM Boleto b LEFT JOIN b.empleadoVendedor v WHERE b.usuario.id = :userId OR v.id = :userId")
    List<Boleto> buscarPorDueñoOVendedor(@Param("userId") Long userId);
}

