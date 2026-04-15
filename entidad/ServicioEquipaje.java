package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "servicio_equipaje")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ServicioEquipaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación ManyToOne con el Boleto al que pertenece este servicio
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boleto_id")
    @JsonIgnoreProperties({"costoServicios", "pago", "handler", "hibernateLazyInitializer"})
    private Boleto boleto;

    @Column(name = "cantidad_piezas")
    private Integer cantidadPiezas;

    @Column(name = "costo_por_pieza")
    private BigDecimal costoPorPieza;

    @Column(name = "costo_total")
    private BigDecimal costoTotal;
}