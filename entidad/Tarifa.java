package org.example.boletosviajes.entidad;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tarifas")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;

    @Column(name = "costo_fijo")
    private BigDecimal costoFijo;
}