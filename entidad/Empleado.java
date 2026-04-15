package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data // O @Getter @Setter
@Entity
@Table(name = "empleados")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String email;

    @Column(name = "numero_empleado")
    private String numeroEmpleado;

    @JsonIgnore // IMPORTANTE: No devolver el hash de la contraseña al front
    private String password;

    @ManyToOne
    @JoinColumn(name = "aerolinea_id")
    @JsonIgnoreProperties("empleados") // Evita ciclo infinito si Aerolinea tiene lista de empleados
    private Aerolinea aerolinea;

    // --- CAMBIOS NUEVOS AQUI ---

    // Relación con la tabla Puestos
    @ManyToOne(fetch = FetchType.EAGER) // EAGER para que cargue los datos al pedir el empleado
    @JoinColumn(name = "puesto_id")
    private Puesto puesto;

    // Relación con la tabla Turnos
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "turno_id")
    private Turno turno;

    // Si el puesto dice "Gerente", es Admin. Si no, es Vendedor.
    public String getRolDerivado() {
        if (puesto == null) return "ROLE_VENTA_FISICA";

        String nombrePuesto = puesto.getNombre().toLowerCase();

        if (nombrePuesto.contains("administrador") ||
                nombrePuesto.contains("gerente") ||
                nombrePuesto.contains("director")) {
            return "ROLE_ADMIN";
        }
        return "ROLE_VENTA_FISICA";
    }
}