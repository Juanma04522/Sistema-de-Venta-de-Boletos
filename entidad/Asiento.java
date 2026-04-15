package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "asientos")
public class Asiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name = "viaje_id")
    @JsonIgnore
    private Viaje viaje;

    @ManyToOne(optional = false)
    @JoinColumn(name = "avion_id")
    @JsonIgnore
    private Avion avion;

    private String numeroAsiento;
    private String clase;
    private Boolean disponible = true;
    private double precioExtra;

    @OneToMany(mappedBy = "asiento")
    @JsonIgnore
    private List<Boleto> boletos;
}
