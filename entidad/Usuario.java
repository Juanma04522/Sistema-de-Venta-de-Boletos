package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String correo;
    private String telefono;

    @Column(nullable = true) // O simplemente borra la parte de nullable, ya que true es el default
    private String password;
    private String rol;

    @Column(name = "correo_encriptado")
    private byte[] correoEncriptado;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("usuario") // Evita bucles infinitos
    private List<Pago> pagos = new ArrayList<>();

}