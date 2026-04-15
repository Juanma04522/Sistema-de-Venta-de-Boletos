package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "viajes")
public class Viaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name = "origen_id")
    private Destino origen;

    @ManyToOne(optional=false)
    @JoinColumn(name = "destino_id")
    private Destino destino;

    private OffsetDateTime fechaSalida;
    private OffsetDateTime fechaLlegada;

    @ManyToOne(optional=false)
    @JoinColumn(name = "avion_id")
    @JsonIgnoreProperties({"viajes", "asientos", "handler", "hibernateLazyInitializer"})
    private Avion avion;

    @ManyToOne
    @JoinColumn(name = "puerta_id")
    @JsonIgnoreProperties({"viajes", "handler", "hibernateLazyInitializer"})
    private PuertaEmbarque puertaEmbarque;

    private double precioBase;
    private String estado;

    @OneToMany(mappedBy="viaje")
    @JsonIgnore
    private List<Boleto> boletos = new ArrayList<>();

    @OneToMany(mappedBy="viaje")
    @JsonIgnore
    private List<Asiento> asientos = new ArrayList<>();
}
