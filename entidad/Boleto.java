package org.example.boletosviajes.entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "boletos")
public class Boleto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false)
    @JoinColumn(name = "usuario_id")
    @JsonIgnore // Ignoramos completamente al Usuario para evitar ciclos complejos.
    private Usuario usuario;

    @ManyToOne(optional=false)
    @JoinColumn(name = "viaje_id")
    @JsonIgnoreProperties({"boletos", "asientos", "handler", "hibernateLazyInitializer"})
    private Viaje viaje;

    @ManyToOne
    @JoinColumn(name = "asiento_id")
    @JsonIgnoreProperties({"boleto", "viaje", "avion", "handler", "hibernateLazyInitializer"})
    private Asiento asiento;

    // 🚨 CORRECCIÓN CLAVE: Al serializar Boleto, solo nos interesa el ID del pago.
    // Ignoramos la colección 'boletos' de la clase Pago para romper el ciclo.
    // Boleto.java
    @ManyToOne(fetch = FetchType.LAZY) // Usar LAZY es ideal aquí
    @JoinColumn(name = "pago_id")
    @JsonIgnoreProperties({"boletos", "usuario", "handler", "hibernateLazyInitializer"})
    private Pago pago;

    @ManyToOne
    @JoinColumn(name = "empleado_vendedor_id")
    @JsonIgnoreProperties({"boletos", "password", "aerolinea"})
    private Empleado empleadoVendedor; // El que lo vendió (Staff)

    @Column(name = "costo_servicios")
    private BigDecimal costoServicios = BigDecimal.ZERO;

    private String nombrePasajero;
    private double descuento;
    private double  precio;
    private OffsetDateTime fechaCompra;
    private String estatus;
}