package org.example.boletosviajes.servicios;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import jakarta.transaction.Transactional;
import org.example.boletosviajes.entidad.*;
import org.example.boletosviajes.repositorios.BoletoRepositorio;
import org.example.boletosviajes.repositorios.EmpleadoRepositorio;
import org.example.boletosviajes.repositorios.PagoRepositorio;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional; // Necesario para findById

@Service
public class BoletoServicio {

    private final BoletoRepositorio boletoRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final ViajeServicio viajeServicio;
    private final AsientosServicio asientosServicio;
    private final PagoRepositorio pagoRepositorio;
    private final EmpleadoRepositorio empleadoRepositorio;

    // 👇 DEPENDENCIA DE SERVICIO DE EQUIPAJE
    private final ServicioEquipajeServicio servicioEquipajeServicio;

    public BoletoServicio(BoletoRepositorio boletoRepositorio,
                          UsuarioServicio usuarioServicio,
                          @Lazy ViajeServicio viajeServicio,
                          @Lazy AsientosServicio asientosServicio,
                          PagoRepositorio pagoRepositorio,
                          ServicioEquipajeServicio servicioEquipajeServicio,
                          EmpleadoRepositorio empleadoRepositorio) { // INYECTAR

        this.boletoRepositorio = boletoRepositorio;
        this.usuarioServicio = usuarioServicio;
        this.viajeServicio = viajeServicio;
        this.asientosServicio = asientosServicio;
        this.pagoRepositorio = pagoRepositorio;
        this.servicioEquipajeServicio = servicioEquipajeServicio; // ASIGNAR
        this.empleadoRepositorio = empleadoRepositorio;
    }

    // ----------------------------------------------------------------------
    //                         CRUD DE BOLETOS
    // ----------------------------------------------------------------------

    public List<Boleto> listarBoletos() {
        return boletoRepositorio.findAll();
    }

    public List<Boleto> listarBoletosPorUsuario(Long usuarioId) {
        return boletoRepositorio.findByUsuarioId(usuarioId);
    }

    public Boleto obtenerPorId(Long id) {
        return boletoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));
    }

    // ----------------------------------------------------------------------
    //                      CREAR BOLETOS (COMPRA)
    // ----------------------------------------------------------------------

    @Transactional
    public List<Boleto> crearBoletos(Long usuarioId, Long viajeId,
                                     List<Long> asientoIds, List<String> nombresPasajeros,
                                     List<String> tiposPasajeros, Double descuento,
                                     List<Integer> piezasEquipaje,
                                     Long vendedorId) { // <--- NUEVO PARÁMETRO

        Usuario usuario = usuarioServicio.obtenerPorId(usuarioId);
        Viaje viaje = viajeServicio.obtenerPorId(viajeId);
        BigDecimal precioBaseAdulto = BigDecimal.valueOf(viaje.getPrecioBase());

        Empleado empleado = null;
        if(vendedorId != null) {
            empleado = empleadoRepositorio.findById(vendedorId).orElse(null);
        }

        if (asientoIds.size() != nombresPasajeros.size()
                || asientoIds.size() != tiposPasajeros.size()
                || asientoIds.size() != piezasEquipaje.size()) { // VALIDACIÓN ADICIONAL
            throw new RuntimeException("Las listas no coinciden en tamaño.");
        }

        List<Boleto> boletosCreados = new ArrayList<>();
        double desc = (descuento != null && descuento > 0 && descuento < 1) ? descuento : 0.0;

        for (int i = 0; i < nombresPasajeros.size(); i++) {

            Asiento asiento = asientosServicio.obtenerPorId(asientoIds.get(i));
            if (!asiento.getDisponible())
                throw new RuntimeException("Asiento " + asiento.getNumeroAsiento() + " ocupado");

            // PRECIO POR TIPO
            BigDecimal precio = switch (tiposPasajeros.get(i).toLowerCase()) {
                case "adulto" -> precioBaseAdulto;
                case "nino" -> precioBaseAdulto.multiply(new BigDecimal("0.75"));
                case "bebe" -> precioBaseAdulto.multiply(new BigDecimal("0.10"));
                default -> throw new RuntimeException("Tipo de pasajero no reconocido");
            };

            precio = precio.setScale(2, RoundingMode.HALF_UP)
                    .add(BigDecimal.valueOf(asiento.getPrecioExtra()));

            if (desc > 0) precio = precio.multiply(BigDecimal.valueOf(1 - desc));

            precio = precio.setScale(2, RoundingMode.HALF_UP);

            // CREA BOLETO
            Boleto boleto = new Boleto();
            boleto.setUsuario(usuario);
            boleto.setEmpleadoVendedor(empleado);
            boleto.setViaje(viaje);
            boleto.setAsiento(asiento);
            boleto.setNombrePasajero(nombresPasajeros.get(i));
            boleto.setPrecio(precio.doubleValue());
            boleto.setDescuento(desc);
            boleto.setFechaCompra(OffsetDateTime.now());
            boleto.setEstatus("Reservado");
            // Nota: boleto.costoServicios es 0.0 por defecto.

            asientosServicio.marcarComoNoDisponible(asiento);
            Boleto boletoGuardado = boletoRepositorio.save(boleto);

            // --- REGISTRAR EQUIPAJE EXTRA (Activa el TRIGGER) ---
            Integer piezas = piezasEquipaje.get(i);
            if (piezas > 0) {
                // Esto inserta en servicio_equipaje y el TRIGGER modifica boleto.costo_servicios
                servicioEquipajeServicio.registrarEquipajeExtra(boletoGuardado, piezas);
            }
            // -----------------------------------------------------

            // 👇 SOLUCIÓN CLAVE: FORZAR RECARGA DEL BOLETO
            // Necesario para que la sesión de JPA/Hibernate lea el valor actualizado
            // del campo costo_servicios, que fue modificado por el TRIGGER de la DB.
            Boleto boletoFinal = boletoRepositorio.findById(boletoGuardado.getId())
                    .orElseThrow(() -> new RuntimeException("Error al recargar boleto para costos finales."));

            boletosCreados.add(boletoFinal);
        }

        return boletosCreados;
    }

    public List<Boleto> obtenerBoletosPorUsuario(Long usuarioId) {
        return boletoRepositorio.buscarPorDueñoOVendedor(usuarioId);
    }

    // ----------------------------------------------------------------------
    //                            CANCELAR BOLETO
    // ----------------------------------------------------------------------

    @Transactional
    public void cancelarBoleto(Long id) {

        Boleto boleto = boletoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Boleto no encontrado"));

        if ("Cancelado".equals(boleto.getEstatus())) return;

        boleto.setEstatus("Cancelado");
        boletoRepositorio.save(boleto);

        asientosServicio.marcarComoDisponible(boleto.getAsiento());

        // Manejo de pago
        if (boleto.getPago() != null) {
            Pago pago = boleto.getPago();
            long total = pago.getBoletos().size();
            long canc = pago.getBoletos().stream()
                    .filter(b -> "Cancelado".equals(b.getEstatus()))
                    .count();

            pago.setEstatus(canc == total ? "Reembolsado" : "Reembolso Parcial");
            pagoRepositorio.save(pago);
        }
    }

    // ----------------------------------------------------------------------
    //                         GENERAR PDF DEL BOLETO
    // ----------------------------------------------------------------------
    // Se deja sin cambios

    public byte[] generarBoletoPDF(Long boletoId) throws DocumentException, java.io.IOException {
        Boleto boleto = obtenerPorId(boletoId);
        if (boleto.getPago() == null || !"Pagado".equals(boleto.getEstatus()))
            throw new RuntimeException("El boleto debe estar pagado para generar PDF.");

        Viaje viaje = boleto.getViaje();

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, bos);

        document.open();

        // ------------------ FUENTES ------------------
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        // ------------------ TÍTULO ------------------
        Paragraph header = new Paragraph("SKYMEX AIRLINES\n\n", headerFont);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        // ------------------ DATOS GENERALES ------------------
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(10f);

        String numVuelo = "SKM-" + viaje.getId();

        infoTable.addCell(createCell("PASAJERO", boleto.getNombrePasajero(), titleFont, normalFont));
        infoTable.addCell(createCell("NÚMERO DE VUELO", numVuelo, titleFont, normalFont));

        infoTable.addCell(createCell("ORIGEN", viaje.getOrigen().getCiudad(), titleFont, normalFont));
        infoTable.addCell(createCell("DESTINO", viaje.getDestino().getCiudad(), titleFont, normalFont));

        infoTable.addCell(createCell("FECHA",
                viaje.getFechaSalida().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                titleFont, normalFont));

        infoTable.addCell(createCell("HORA",
                viaje.getFechaSalida().format(DateTimeFormatter.ofPattern("HH:mm")),
                titleFont, normalFont));

        document.add(infoTable);

        // ------------------ DATOS IMPORTANTES ------------------
        PdfPTable important = new PdfPTable(3);
        important.setWidthPercentage(100);
        BaseColor gray = new BaseColor(240, 240, 240);

        // 1. OBTENER PUERTA REAL Y TERMINAL
        String gateNumber = "N/A";
        String terminal = "";

        if (viaje.getPuertaEmbarque() != null) {
            gateNumber = viaje.getPuertaEmbarque().getNumeroPuerta();
            terminal = viaje.getPuertaEmbarque().getTerminal();
        }

        important.addCell(createBoldCell("ASIENTO", boleto.getAsiento().getNumeroAsiento(), gray));
        important.addCell(createBoldCell("CLASE", boleto.getAsiento().getClase().toUpperCase(), gray));
        important.addCell(createBoldCell("PUERTA / TERMINAL", gateNumber + " / " + terminal, gray));

        document.add(new Paragraph("\nDetalles del Abordaje:", titleFont));
        document.add(important);

        // ------------------ CÓDIGO DE BARRAS ------------------
        document.add(new Paragraph("\nEscanee para Abordar\n", normalFont));

        PdfContentByte cb = writer.getDirectContent();
        Barcode128 code = new Barcode128();
        code.setCode(numVuelo + boleto.getId());

        Image barcode = code.createImageWithBarcode(cb, BaseColor.BLACK, BaseColor.BLACK);

        barcode.setAlignment(Element.ALIGN_CENTER);
        document.add(barcode);

        document.close();
        return bos.toByteArray();
    }

    private PdfPCell createCell(String label, String value, Font labelFont, Font valueFont) {

        PdfPTable inner = new PdfPTable(1);
        inner.setWidthPercentage(100);

        // 1. Etiqueta (Label)
        PdfPCell l = new PdfPCell(new Phrase(label, labelFont));
        l.setBorder(Rectangle.NO_BORDER);
        inner.addCell(l);

        // 2. Valor
        PdfPCell v = new PdfPCell(new Phrase(value, valueFont));
        v.setBorder(Rectangle.NO_BORDER);
        v.setPaddingBottom(10);
        inner.addCell(v);

        PdfPCell main = new PdfPCell(inner);
        main.setBorder(Rectangle.BOTTOM);
        main.setPadding(5);
        return main;
    }

    private PdfPCell createBoldCell(String label, String value, BaseColor bg) {

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bg);
        cell.setPadding(10);

        Paragraph p1 = new Paragraph(label,
                FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, BaseColor.GRAY));
        p1.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(p1);

        Paragraph p2 = new Paragraph(value,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22));
        p2.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(p2);

        return cell;
    }

}