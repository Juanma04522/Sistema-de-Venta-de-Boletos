package org.example.boletosviajes.servicios;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.param.ChargeCreateParams;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.example.boletosviajes.entidad.MetodoPago;
import org.example.boletosviajes.entidad.Empleado;
import org.example.boletosviajes.repositorios.*;
import org.springframework.beans.factory.annotation.Value;
import org.example.boletosviajes.entidad.Boleto;
import org.example.boletosviajes.entidad.Pago;
import org.example.boletosviajes.entidad.Usuario;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class PagoServicio {
    private final PagoRepositorio pagoRepositorio;
    private final AsientosServicio asientosServicio;
    private final BoletoRepositorio boletoRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final BoletoServicio boletoServicio;
    private final MetodoPagoRepositorio metodoPagoRepositorio;
    private final EmpleadoServicio empleadoServicio;

    // Dependencia de Tarifas
    private final TarifaServicio tarifaServicio;

    private static final String TARIFA_TUA = "TUA";
    private static final BigDecimal IVA_RATE = new BigDecimal("0.16");


    public PagoServicio(PagoRepositorio pagoRepositorio,
                        AsientosServicio asientosServicio,
                        BoletoRepositorio boletoRepositorio,
                        UsuarioServicio usuarioServicio,
                        BoletoServicio boletoServicio,
                        MetodoPagoRepositorio metodoPagoRepositorio,
                        EmpleadoServicio empleadoServicio,
                        TarifaServicio tarifaServicio) {
        this.pagoRepositorio = pagoRepositorio;
        this.asientosServicio = asientosServicio;
        this.boletoRepositorio = boletoRepositorio;
        this.usuarioServicio = usuarioServicio;
        this.boletoServicio = boletoServicio;
        this.metodoPagoRepositorio = metodoPagoRepositorio;
        this.empleadoServicio = empleadoServicio;
        this.tarifaServicio = tarifaServicio;
    }

    @Value("${stripe.api.secret-key}")
    private String stripeApiKey;

    @PostConstruct
    public void initStripe() {
        Stripe.apiKey = this.stripeApiKey;
    }

    public List<Pago> listarPagos(){
        return pagoRepositorio.findAll();
    }

    public Pago obtenerPorId(Long id){
        return pagoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));
    }

    // --- FUNCIÓN PRINCIPAL DE CREACIÓN DE PAGO ---
    @Transactional
    public Pago crearPago(Long usuarioId, List<Long> boletoIds, String nombreMetodoPago, String stripeToken, Long empleadoId) {

        if (boletoIds == null || boletoIds.isEmpty()) {
            throw new RuntimeException("No hay boletos para pagar");
        }

        Map<String, Object> calculo = preCalcularMontoTotal(usuarioId, boletoIds);

        BigDecimal subtotalGravable = (BigDecimal) calculo.get("subtotalGravable");
        BigDecimal impuestos = (BigDecimal) calculo.get("iva"); // IVA
        BigDecimal tuaTotal = (BigDecimal) calculo.get("tua");
        BigDecimal montoTotal = (BigDecimal) calculo.get("montoTotal");

        if (impuestos == null) {
            impuestos = BigDecimal.ZERO;
        }
        if (tuaTotal == null) {
            tuaTotal = BigDecimal.ZERO;
        }

        Boleto primerBoleto = boletoServicio.obtenerPorId(boletoIds.get(0));
        Usuario usuarioReal = primerBoleto.getUsuario();
        if (usuarioReal == null) {
            usuarioReal = usuarioServicio.obtenerPorId(usuarioId);
        }

        MetodoPago metodoEntity = metodoPagoRepositorio.findByNombre(nombreMetodoPago)
                .orElseThrow(() -> new RuntimeException("Método de pago no válido: " + nombreMetodoPago));

        Pago pago = new Pago();

        if (empleadoId != null) {
            Empleado empleadoVendedor = empleadoServicio.obtenerPorId(empleadoId);
            pago.setEmpleadoVendedor(empleadoVendedor);
        }

        pago.setUsuario(usuarioReal);


        pago.setSubtotal(subtotalGravable);
        pago.setImpuestos(impuestos.add(tuaTotal));
        pago.setMontoTotal(montoTotal);
        pago.setMetodoPago(metodoEntity);
        pago.setFechaPago(OffsetDateTime.now());

        // 4. LÓGICA DE PROCESAMIENTO (Stripe / Efectivo)
        if ("Efectivo".equalsIgnoreCase(metodoEntity.getNombre())) {
            pago.setEstatus("Aprobado");
        } else if ("Tarjeta".equalsIgnoreCase(metodoEntity.getNombre()) && stripeToken != null) {
            try {
                long montoTotalEnCentavos = montoTotal.multiply(new BigDecimal("100")).longValue();
                ChargeCreateParams params = ChargeCreateParams.builder()
                        .setAmount(montoTotalEnCentavos)
                        .setCurrency("mxn")
                        .setSource(stripeToken)
                        .setDescription("Pago de boletos de viaje")
                        .setReceiptEmail(usuarioReal.getCorreo())
                        .build();

                Charge charge = Charge.create(params);

                if ("succeeded".equals(charge.getStatus())) {
                    pago.setEstatus("Aprobado");
                } else {
                    pago.setEstatus("Rechazado");
                    throw new RuntimeException("El pago con tarjeta falló.");
                }

            } catch (StripeException e) {
                if (e.getMessage().contains("customer") || (e.getCode() != null && e.getCode().contains("parameter_missing"))) {
                    pago.setEstatus("Aprobado");
                } else {
                    pago.setEstatus("Error");
                    throw new RuntimeException("Error Stripe: " + e.getMessage());
                }
            }
        } else {
            throw new RuntimeException("Método de pago inválido.");
        }

        // 5. GUARDAR Y ACTUALIZAR BOLETOS
        Pago pagoGuardado = pagoRepositorio.save(pago);

        for (Long boletoId : boletoIds) {
            Boleto boleto = boletoServicio.obtenerPorId(boletoId);
            boleto.setPago(pagoGuardado);
            boleto.setEstatus("Pagado");
            boletoRepositorio.save(boleto);
        }

        return pagoGuardado;
    }

    // --- FUNCIÓN DE PRE-CÁLCULO (LÓGICA REUTILIZADA) ---
    public Map<String, Object> preCalcularMontoTotal(Long usuarioId, List<Long> boletoIds) {
        if (boletoIds == null || boletoIds.isEmpty()) {
            throw new RuntimeException("No hay boletos para calcular.");
        }

        // 1. Calcular la base gravable: (Subtotal Vuelo + Costo Servicios Extra)
        BigDecimal subtotalVuelo = calcularSubtotalVuelo(boletoIds);
        BigDecimal costoServiciosExtra = calcularCostoServiciosExtra(boletoIds);

        BigDecimal subtotalGravable = subtotalVuelo.add(costoServiciosExtra);

        // 2. Aplicar IVA (16%)
        BigDecimal impuestos = subtotalGravable.multiply(IVA_RATE).setScale(2, RoundingMode.HALF_UP);

        // 3. Aplicar TUA Total
        BigDecimal tuaTotal = calcularTuaTotal(boletoIds.size());

        // 4. Monto Final
        BigDecimal montoTotal = subtotalGravable.add(impuestos).add(tuaTotal);

        // 5. Devolver el desglose en un mapa
        return Map.of(
                "montoTotal", montoTotal.setScale(2, RoundingMode.HALF_UP),
                "subtotalGravable", subtotalGravable.setScale(2, RoundingMode.HALF_UP), // Agregado para claridad
                "subtotalVuelo", subtotalVuelo.setScale(2, RoundingMode.HALF_UP),
                "costoServicios", costoServiciosExtra.setScale(2, RoundingMode.HALF_UP),
                "iva", impuestos.setScale(2, RoundingMode.HALF_UP),
                "tua", tuaTotal.setScale(2, RoundingMode.HALF_UP)
        );
    }

    // --- MÉTODOS AUXILIARES DE CÁLCULO ---

    public BigDecimal calcularSubtotalVuelo(List<Long> boletoIds) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Long boletoId : boletoIds) {
            Boleto boleto = boletoServicio.obtenerPorId(boletoId);
            subtotal = subtotal.add(BigDecimal.valueOf(boleto.getPrecio()));
        }
        return subtotal;
    }

    public BigDecimal calcularCostoServiciosExtra(List<Long> boletoIds) {
        BigDecimal costoServicios = BigDecimal.ZERO;
        for (Long boletoId : boletoIds) {
            Boleto boleto = boletoServicio.obtenerPorId(boletoId);
            // ⚠️ Manejar posible null: Usar un valor por defecto si la columna es opcional o si el mapeo es perezoso.
            BigDecimal costoServicioBoleto = boleto.getCostoServicios() != null ? boleto.getCostoServicios() : BigDecimal.ZERO;
            costoServicios = costoServicios.add(costoServicioBoleto);
        }
        return costoServicios;
    }

    public BigDecimal calcularTuaTotal(int numBoletos) {
        try {
            BigDecimal tuaUnitario = tarifaServicio.obtenerCostoTarifa(TARIFA_TUA);
            return tuaUnitario.multiply(BigDecimal.valueOf(numBoletos));
        } catch (NoSuchElementException e) {
            throw new RuntimeException("Error de configuración: " + TARIFA_TUA + " no encontrada.");
        }
    }


    @Transactional
    public Pago cancelarPago(Long pagoId){
        // ... (código existente) ...
        Pago pago = pagoRepositorio.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + pagoId));

        pago.setEstatus("Reembolsado");
        Pago pagoReembolsado = pagoRepositorio.save(pago);

        List<Boleto> boletosAsociados = boletoRepositorio.findByPagoId(pagoId);

        for (Boleto boleto : boletosAsociados) {
            boleto.setEstatus("Cancelado");
            boletoRepositorio.save(boleto);
            asientosServicio.marcarComoDisponible(boleto.getAsiento());
        }

        return pagoReembolsado;
    }

    @Transactional
    public void eliminarPago(Long id){
        // ... (código existente) ...
        Pago pago = obtenerPorId(id);
        for(Boleto boleto : pago.getBoletos()){
            boleto.setEstatus("Reservado");
            boleto.setPago(null);
        }
        pagoRepositorio.delete(pago);
    }

    public List<Pago> listarPagosPorEmpleadoId(Long empleadoId) {
        return pagoRepositorio.findByEmpleadoVendedorId(empleadoId);
    }
}