package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "aviones")
public class Avion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelo;
    private Integer capacidad;
    private String matricula;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aerolinea_id")
    @JsonIgnoreProperties({"aviones", "empleados", "handler", "hibernateLazyInitializer"})
    private Aerolinea aerolinea;

    private String configuracionAsientos; // "3-3", "2-2", etc.
    private int filasPremier;
    private int filasPlus;

    @OneToMany(mappedBy = "avion", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Asiento> asientos = new ArrayList<>();

    @OneToMany(mappedBy = "avion", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Viaje> viajes = new ArrayList<>();
}
