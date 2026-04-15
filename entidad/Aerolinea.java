package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "aerolineas")
public class Aerolinea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String pais;
    private String codigoIATA;

    @OneToMany(mappedBy = "aerolinea", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Avion> aviones = new ArrayList<>();

    @OneToMany(mappedBy = "aerolinea", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Empleado> empleados = new ArrayList<>();
}
