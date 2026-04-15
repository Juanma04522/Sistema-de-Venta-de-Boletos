package org.example.boletosviajes.entidad;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "MetodosPago")
public class MetodoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, length = 50)
    private String nombre;
}