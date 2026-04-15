package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name = "usuario_id")
    @JsonIgnoreProperties({"pagos", "password", "correoEncriptado", "handler", "hibernateLazyInitializer"})
    private Usuario usuario;

    private BigDecimal subtotal;
    private BigDecimal montoTotal;
    private BigDecimal impuestos;

    @ManyToOne
    @JoinColumn(name = "metodo_id")
    private MetodoPago metodoPago;

    @ManyToOne
    @JoinColumn(name = "empleado_id")
    @JsonIgnoreProperties({"pagos", "handler", "hibernateLazyInitializer"})
    private Empleado empleadoVendedor;

    private String estatus = "Pendiente";
    private OffsetDateTime fechaPago;

    // 🚨 CORRECCIÓN CLAVE: Al serializar Pago, ignoramos el objeto 'pago' DENTRO de cada Boleto.
    // Esto es lo que rompe el ciclo Pago -> Boleto -> Pago.
    @OneToMany(mappedBy="pago", cascade = CascadeType.ALL)
    @JsonIgnoreProperties({"pago", "usuario", "viaje", "asiento", "handler", "hibernateLazyInitializer"})
    private List<Boleto> boletos = new ArrayList<>();
}