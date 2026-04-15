package org.example.boletosviajes.entidad;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Puestos")
public class Puesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(length = 200)
    private String descripcion;
}