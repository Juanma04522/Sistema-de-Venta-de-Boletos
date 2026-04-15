package org.example.boletosviajes.repositorios;

import org.example.boletosviajes.entidad.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Date;
import java.util.List;

public interface ViajeRepositorio extends JpaRepository<Viaje,Long> {
    List<Viaje> findByOrigenIdAndDestinoIdAndEstado(Long origenId, Long destinoId, String estado);

    @Query("SELECT v FROM Viaje v WHERE v.origen.id = :origenId AND v.destino.id = :destinoId AND v.estado = :estado AND DATE(v.fechaSalida) = :fechaSalida")
    List<Viaje> buscarPorOrigenDestinoEstadoYFecha(
            @Param("origenId") Long origenId,
            @Param("destinoId") Long destinoId,
            @Param("estado") String estado,
            @Param("fechaSalida") Date fechaSalida // Formato "YYYY-MM-DD"
    );
}
