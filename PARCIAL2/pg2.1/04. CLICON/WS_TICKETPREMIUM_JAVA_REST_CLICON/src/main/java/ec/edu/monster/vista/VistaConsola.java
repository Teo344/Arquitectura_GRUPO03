package ec.edu.monster.vista;

import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.modelo.PasoRutaModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.MonedaModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CobrosQRModelo;
import ec.edu.monster.modelo.AlternativaRutaModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.modelo.DetalleFacturaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.modelo.ReporteModelo;
import ec.edu.monster.modelo.ResumenVentaModelo;
import ec.edu.monster.modelo.SectorModelo;
import ec.edu.monster.util.EntradaUtil;
import java.io.PrintWriter;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/** Presentación y lectura de datos. El controlador coordina los servicios RESTful. */
public final class VistaConsola {

    private static final int ANCHO_RECUADRO = 96;
    private final EntradaUtil entrada;

    public VistaConsola() {
        this.entrada = new EntradaUtil();
    }

    public VistaConsola(Reader entrada, PrintWriter salida) {
        this.entrada = new EntradaUtil(entrada, salida);
    }

    public String texto(String etiqueta) {
        return entrada.texto(etiqueta);
    }

    public String obligatorio(String etiqueta) {
        return entrada.obligatorio(etiqueta);
    }

    /** Al editar: muestra el valor actual y Enter lo conserva. */
    public String obligatorio(String etiqueta, String actual) {
        return entrada.obligatorio(etiqueta, actual);
    }

    /** Dato opcional: Enter conserva el valor actual, si lo hay. */
    public String opcional(String etiqueta, String actual) {
        return actual == null || actual.isBlank() ? texto(etiqueta + " (opcional)") : obligatorio(etiqueta, actual);
    }

    public String clave(String etiqueta) {
        return entrada.clave(etiqueta);
    }

    public int entero(String etiqueta, int minimo, int maximo) {
        return entrada.entero(etiqueta, minimo, maximo);
    }

    public int entero(String etiqueta, int minimo, int maximo, Integer actual) {
        return entrada.entero(etiqueta, minimo, maximo, actual);
    }

    public BigDecimal decimal(String etiqueta, BigDecimal actual) {
        return entrada.decimal(etiqueta, actual);
    }

    public BigDecimal decimal(String etiqueta) {
        return entrada.decimal(etiqueta);
    }

    public BigDecimal coordenada(String etiqueta, int limite, boolean opcional) {
        return entrada.coordenada(etiqueta, limite, opcional, null);
    }

    public BigDecimal coordenada(String etiqueta, int limite, boolean opcional, BigDecimal actual) {
        return entrada.coordenada(etiqueta, limite, opcional, actual);
    }

    public boolean confirmar(String etiqueta) {
        return entrada.confirmar(etiqueta);
    }

    public String genero(String actual) {
        return actual != null && !confirmar("Género: " + actual + ". ¿Cambiarlo?") ? actual : genero();
    }

    public String genero() {
        return switch (menu("Género", "Masculino", "Femenino", "Otro")) {
            case 1 -> "MASCULINO";
            case 2 -> "FEMENINO";
            default -> "OTRO";
        };
    }

    /** Opciones desde 1; 0 vuelve al menú anterior o termina el programa. */
    public int menu(String titulo, String... opciones) {
        titulo(titulo);
        for (int i = 0; i < opciones.length; i++) {
            mensaje(String.format(Locale.ROOT, "  %2d. %s", i + 1, opciones[i]));
        }
        mensaje("   0. Volver / salir");
        mensaje("-".repeat(ANCHO_RECUADRO));
        return entero("Opción", 0, opciones.length);
    }

    public void mensaje(String mensaje) {
        entrada.mensaje(mensaje);
    }

    public void error(ErrorServicioModelo error) {
        String codigo = error.getCodigo();
        mensaje("Error" + (codigo == null || codigo.isBlank() ? "" : " [" + codigo + "]")
                + ": " + mostrar(error.getMessage()));
        if (error.requiereNuevoLogin()) {
            mensaje("La sesión dejó de estar disponible. Inicie sesión nuevamente.");
        }
    }

    public void partidos(List<PartidoModelo> partidos) {
        titulo("PARTIDOS DISPONIBLES");
        if (vacio(partidos)) {
            mensaje("No hay partidos disponibles.");
            return;
        }
        int[] anchos = {9, 29, 16, 29};
        int numero = 0;
        for (PartidoModelo partido : partidos) {
            if (numero++ % 20 == 0) {
                encabezado(anchos, "Código", "Partido", "Fecha y hora", "Lugar");
            }
            fila(anchos, partido.getCodigo(), partido.getNombre(), fecha(partido.getFecha()), lugar(partido));
        }
        borde(anchos);
        mensaje("Partidos mostrados: " + partidos.size());
    }

    public void localidades(List<LocalidadModelo> localidades) {
        titulo("LOCALIDADES DISPONIBLES");
        if (vacio(localidades)) {
            mensaje("No hay localidades disponibles para este partido.");
            return;
        }
        int[] anchos = {20, 35, -12, -14};
        encabezado(anchos, "Código", "Localidad", "Disponibles", "Precio");
        for (LocalidadModelo localidad : localidades) {
            fila(anchos, localidad.getCodigo(), localidad.getDescripcion(),
                    mostrar(localidad.getDisponibilidad()), importe(localidad.getPrecio()));
        }
        borde(anchos);
    }

    /** Representación textual de los asientos; los estados los entrega el servidor. */
    public void plano(PlanoModelo plano) {
        plano(plano, false);
    }

    /** Representación textual de los asientos; si admin es true muestra la lista de ocupantes vendidos. */
    public void plano(PlanoModelo plano, boolean admin) {
        titulo("ASIENTOS DEL PARTIDO");
        if (plano.getPartido() != null) {
            mensaje(plano.getPartido().getNombre() + "  Fecha: " + fecha(plano.getPartido().getFecha()));
        }
        mensaje("L = libre; R = reservado; V = vendido; M = reservado por mí.");
        if (vacio(plano.getAsientos())) {
            mensaje("No hay asientos registrados para este partido.");
            return;
        }
        mensaje("");
        mensaje("                  +---------------------------------------+");
        mensaje("                  |                 |                     |");
        mensaje("                  |              .--|--.                  |");
        mensaje("                  |              |  O  |                  |");
        mensaje("                  |              '--|--'                  |");
        mensaje("                  |                 |                     |");
        mensaje("                  +---------------------------------------+");
        mensaje("                  CANCHA: referencia esquemática de fútbol");
        mensaje("Los sectores se listan a continuación; el esquema no indica su ubicación física.");
        mensaje("Libres: " + plano.getLibres() + "    Vendidos: " + plano.getVendidos()
                + "    Reservados por mí: " + plano.getMios().size());
        for (SectorModelo sector : plano.getSectores()) {
            titulo(mostrar(sector.getNombre()) + " (" + mostrar(sector.getCodLocalidad()) + ")");
            for (List<AsientoModelo> fila : sector.getFilas()) {
                StringJoiner posiciones = new StringJoiner(" ");
                int columna = 0;
                for (AsientoModelo asiento : fila) {
                    posiciones.add(String.format(Locale.ROOT, "[%-4s:%s]", asiento.getEtiqueta(), marca(asiento)));
                    if (++columna % 8 == 0) {
                        mensaje("  " + posiciones);
                        posiciones = new StringJoiner(" ");
                    }
                }
                if (posiciones.length() > 0) {
                    mensaje("  " + posiciones);
                }
            }
            int[] anchos = {10, 38, 14};
            encabezado(anchos, "Asiento", "Código para reservar", "Estado");
            for (List<AsientoModelo> fila : sector.getFilas()) {
                for (AsientoModelo asiento : fila) {
                    fila(anchos, asiento.getEtiqueta(), asiento.getCodigo(),
                            asiento.isReservadoPorMi() ? "MI RESERVA" : asiento.getEstado());
                    if (asiento.getNumFactura() != null || asiento.getCliente() != null
                            || asiento.getAsistente() != null) {
                        fila(anchos, "Factura", mostrar(asiento.getNumFactura()), "");
                        fila(anchos, "Cliente", mostrar(asiento.getCliente()), "");
                        fila(anchos, "Asistente", mostrar(asiento.getAsistente()) + " · "
                                + mostrar(asiento.getCedulaAsistente()), "");
                    }
                }
            }
            borde(anchos);
        }
        if (admin) {
            ocupantesVendidos(plano);
        }
    }

    /** Lista resumida de usuarios que ocupan cada asiento vendido del partido (solo administrador). */
    public void ocupantesVendidos(PlanoModelo plano) {
        titulo("¿QUIÉN ESTÁ SENTADO EN CADA ASIENTO VENDIDO? [SOLO ADMINISTRADOR]");
        List<AsientoModelo> vendidos = plano.getAsientosVendidos();
        if (vacio(vendidos)) {
            mensaje("Todavía no hay asientos vendidos en este partido.");
            return;
        }
        int[] anchos = {16, 7, 13, 22, 22};
        encabezado(anchos, "Localidad", "Asiento", "Factura", "Cliente", "Ocupante");
        for (AsientoModelo a : vendidos) {
            fila(anchos, mostrar(a.getLocalidad()), a.getEtiqueta(), mostrar(a.getNumFactura()),
                    persona(a.getCliente(), a.getCedulaCliente()),
                    persona(a.getAsistente(), a.getCedulaAsistente()));
        }
        borde(anchos);
        mensaje("Asientos vendidos: " + vendidos.size());
    }

    private static String persona(String nombre, String cedula) {
        boolean tieneNombre = nombre != null && !nombre.isBlank();
        boolean tieneCedula = cedula != null && !cedula.isBlank();
        if (tieneNombre && tieneCedula) {
            return nombre + " · " + cedula;
        }
        if (tieneNombre) {
            return nombre;
        }
        return tieneCedula ? cedula : "-";
    }

    public void carrito(List<ItemCarritoModelo> items) {
        titulo("CARRITO");
        if (vacio(items)) {
            mensaje("El carrito está vacío.");
            return;
        }
        int[] anchos = {30, 24, 20, -9};
        encabezado(anchos, "Código del asiento", "Partido", "Localidad / asiento", "Precio");
        for (ItemCarritoModelo item : items) {
            AsientoModelo asiento = item.getAsiento();
            fila(anchos, asiento.getCodigo(), item.getPartido(),
                    mostrar(asiento.getLocalidad()) + " / " + asiento.getEtiqueta(), importe(item.getPrecio()));
            fila(anchos, "Fecha: " + fecha(item.getFecha()), "Reservado hasta", fecha(item.getVenceEn()), "");
        }
        borde(anchos);
        mensaje("Asientos: " + items.size() + "    Subtotal: " + importe(items.stream().map(ItemCarritoModelo::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add)) + "    (sin IVA ni descuento)");
        items.stream().map(ItemCarritoModelo::getVenceEn).filter(v -> v != null).min(String::compareTo)
                .ifPresent(v -> mensaje("Completa la compra antes de: " + fecha(v)));
    }

    public void cotizacion(CotizacionModelo cotizacion) {
        titulo("COTIZACIÓN DE COMPRA");
        carrito(cotizacion.getItems());
        mensaje("Cliente: " + mostrar(cotizacion.getCliente()) + "  Cédula: " + mostrar(cotizacion.getCedulaCliente()));
        mensaje("Forma de pago: " + mostrar(cotizacion.getFormaPago()));
        totales(cotizacion.getSubtotal(), cotizacion.getDescuento(), cotizacion.getIva(), cotizacion.getTotal());
        if (cotizacion.isCredito()) {
            mensaje("Plazo: " + mostrar(cotizacion.getNumCuotas()) + " meses");
            mensaje("Sujeto de crédito: " + (Boolean.TRUE.equals(cotizacion.getSujetoCredito()) ? "Sí" : "No"));
            if (cotizacion.getMontoMaximo() != null) {
                mensaje("Monto máximo aprobado: " + importe(cotizacion.getMontoMaximo()));
            }
            if (cotizacion.getMotivos() != null && !cotizacion.getMotivos().isBlank()) {
                mensaje("Motivos: " + cotizacion.getMotivos());
            }
            cuotas(cotizacion.getCuotas(), false);
        }
        if (cotizacion.isQr()) {
            mensaje("Al confirmar se apartan los asientos y se genera un código QR; tienes 15 minutos para pagarlo.");
        }
        equivalente(cotizacion.getConversion());
    }

    /** Total en la moneda elegida, si se pidió. */
    private void equivalente(ConversionModelo c) {
        if (c == null) {
            return;
        }
        if (c.getImporteConvertido() != null) {
            mensaje("Equivale a " + c.getImporteConvertido().toPlainString() + " " + c.getMonedaDestino() + "  (tasa de "
                    + mostrar(c.getFechaTasa()) + ", " + mostrar(c.getProveedor()) + ")");
        }
        if (c.getAdvertencia() != null && !c.getAdvertencia().isBlank()) {
            mensaje("Aviso: " + c.getAdvertencia());
        }
    }

    public void factura(FacturaModelo factura) {
        titulo("FACTURA " + factura.getNumero());
        mensaje("Fecha: " + fecha(factura.getFecha()));
        mensaje("Cliente: " + mostrar(factura.getCliente()) + "  Cédula: " + mostrar(factura.getCedula()));
        mensaje("Forma de pago: " + factura.getFormaPagoTexto() + "  Estado: " + factura.getEstadoTexto());
        if (factura.getCedulaVendedor() != null) {
            mensaje("Vendido por el administrador " + factura.getCedulaVendedor());
        }
        int[] anchos = {29, 23, 21, -10};
        encabezado(anchos, "Código del asiento", "Partido", "Localidad / asiento", "Precio");
        for (DetalleFacturaModelo detalle : lista(factura.getDetalles())) {
            fila(anchos, detalle.getCodAsiento(), detalle.getPartido(),
                    mostrar(detalle.getLocalidad()) + " / " + mostrar(detalle.getFila()) + detalle.getNumero(),
                    importe(detalle.getPrecioUnitario()));
            fila(anchos, "Asistente: " + mostrar(detalle.getAsistente()) + " · " + mostrar(detalle.getCedulaAsistente()),
                    "Fecha: " + fecha(detalle.getFechaPartido()), "", "");
        }
        borde(anchos);
        totales(factura.getSubtotal(), factura.getDescuento(), factura.getIva(), factura.getTotal());
        equivalente(factura.getConversion());
        if (factura.getAviso() != null && !factura.getAviso().isBlank()) {
            mensaje("Aviso: " + factura.getAviso());
        }
        if (factura.isPendiente()) {
            mensaje("Falta pagar el código QR; tienes hasta " + fecha(factura.getVenceQR()) + ".");
        }
        if (factura.getPagoQR() != null) {
            comprobanteQR(factura.getPagoQR());
        }
        if (factura.isConCredito()) {
            mensaje("Crédito: " + (factura.getCredito() == null ? "-" : factura.getCredito().getCodigo())
                    + "  Plazo: " + mostrar(factura.getNumCuotas()) + " meses");
            cuotas(factura.getCuotas(), true);
        }
    }

    public void creditos(List<CreditoModelo> creditos) {
        titulo("MIS CRÉDITOS");
        if (vacio(creditos)) {
            mensaje("No tienes créditos.");
            return;
        }
        int[] anchos = {-7, 12, -8, -12, -12, 10};
        encabezado(anchos, "Código", "Fecha", "Cuotas", "Valor cuota", "Monto", "Estado");
        for (CreditoModelo c : creditos) {
            fila(anchos, String.valueOf(c.getCodigo()), dia(c.getFechaAprobacion()), String.valueOf(c.getPlazoMeses()),
                    importe(c.getCuota()), importe(c.getMonto()), c.getEstado());
        }
        borde(anchos);
    }

    public void credito(CreditoModelo c) {
        titulo("CRÉDITO " + c.getCodigo() + " · " + (c.isActivo() ? "ACTIVO" : "CANCELADO"));
        mensaje("Monto: " + importe(c.getMonto()) + "  Tasa anual: " + c.getTasaAnual() + " %  Intereses: "
                + importe(c.getTotalIntereses()) + "  Total a pagar: " + importe(c.getTotalPagar()));
        mensaje("Cuotas pagadas: " + c.getCuotasPagadas() + " de " + c.getPlazoMeses() + "  Saldo pendiente: "
                + importe(c.getSaldoPendiente()));
        int[] anchos = {-5, 11, -11, -10, -10, -11, 10};
        encabezado(anchos, "Cuota", "Vence", "Valor", "Interés", "Capital", "Saldo", "Estado");
        for (CuotaModelo q : c.getCuotas()) {
            fila(anchos, String.valueOf(q.getNumero()), q.getFechaPago(), importe(q.getValorCuota()),
                    importe(q.getInteres()), importe(q.getCapital()), importe(q.getSaldo()),
                    q.isPagada() ? "Pagada" : "Pendiente");
        }
        borde(anchos);
    }

    public void facturas(List<FacturaModelo> facturas) {
        titulo("FACTURAS");
        if (vacio(facturas)) {
            mensaje("No hay facturas para mostrar.");
            return;
        }
        int[] anchos = {21, 16, 18, 8, 9, -10};
        encabezado(anchos, "Factura", "Fecha", "Cliente", "Pago", "Estado", "Total");
        for (FacturaModelo factura : facturas) {
            fila(anchos, mostrar(factura.getNumero()), fecha(factura.getFecha()), factura.getCliente(),
                    factura.getFormaPago(), factura.getEstadoTexto(), importe(factura.getTotal()));
        }
        borde(anchos);
    }

    public void reporte(ReporteModelo reporte) {
        titulo("RESUMEN DE VENTAS DE UN PARTIDO");
        if (reporte.getPartido() != null) {
            mensaje("Partido: " + reporte.getPartido().getNombre());
            mensaje("Fecha: " + fecha(reporte.getPartido().getFecha()) + "    Estadio: " + lugar(reporte.getPartido()));
        }
        if (vacio(reporte.getFilas())) {
            mensaje("No hay ventas registradas para este partido.");
        }
        int[] anchos = {32, -9, -9, -10, -17};
        encabezado(anchos, "Localidad", "Asientos", "Vendidos", "Reservados", "Total recaudado");
        for (ResumenVentaModelo fila : lista(reporte.getFilas())) {
            fila(anchos, fila.getLocalidad(), mostrar(fila.getAsientos()), mostrar(fila.getVendidos()),
                    mostrar(fila.getReservados()), importe(fila.getTotalRecaudado()));
        }
        borde(anchos);
        fila(anchos, "TOTAL", "", mostrar(reporte.getTotalBoletos()), "", importe(reporte.getTotalRecaudado()));
        borde(anchos);
    }

    // ---- Mashups: conversión de moneda, ruta al estadio y pagos con QR

    public void monedas(List<MonedaModelo> monedas) {
        titulo("MONEDAS DISPONIBLES (" + lista(monedas).size() + ")");
        int[] anchos = {6, 40, 8};
        encabezado(anchos, "Código", "Moneda", "Símbolo");
        for (MonedaModelo m : lista(monedas)) {
            fila(anchos, m.getCodigo(), m.getNombre(), mostrar(m.getSimbolo()));
        }
        borde(anchos);
    }

    public void conversion(ConversionModelo c) {
        titulo("CONVERSIÓN DE MONEDA");
        mensaje(c.getImporte().toPlainString() + " " + c.getMonedaOrigen() + " = "
                + c.getImporteConvertido().toPlainString() + " " + c.getMonedaDestino());
        mensaje("Tasa: 1 " + c.getMonedaOrigen() + " = " + mostrar(c.getTasa()) + " " + c.getMonedaDestino()
                + "  Fecha de la tasa: " + mostrar(c.getFechaTasa()));
        mensaje("Fuente: " + mostrar(c.getProveedor()) );
        if (c.getAdvertencia() != null && !c.getAdvertencia().isBlank()) {
            mensaje("Aviso: " + c.getAdvertencia());
        }
    }

    public void estadiosMapa(List<EstadioModelo> estadios) {
        titulo("ESTADIOS DEL MUNDIAL");
        int[] anchos = {8, 30, 22, 22, 26};
        encabezado(anchos, "Código", "Estadio", "Ciudad", "Coordenadas", "Punto de partida");
        for (EstadioModelo e : lista(estadios)) {
            fila(anchos, e.getCodigo(), e.getNombre(), mostrar(e.getCiudad()),
                    mostrar(e.getLatitud()) + ", " + mostrar(e.getLongitud()), mostrar(e.getPuntoPartida()));
        }
        borde(anchos);
    }

    public void ruta(RutaModelo r) {
        titulo("CÓMO LLEGAR A " + (r.getEstadio() == null ? "EL ESTADIO" : r.getEstadio().getNombre().toUpperCase()));
        mensaje("Desde: " + mostrar(r.getLatitudOrigen()) + ", " + mostrar(r.getLongitudOrigen())
                + "  Fuente: " + mostrar(r.getProveedor()));
        int[] anchos = {-4, -12, -12, 22};
        encabezado(anchos, "Ruta", "Distancia", "Duración", "Etiqueta");
        for (int i = 0; i < r.getAlternativas().size(); i++) {
            AlternativaRutaModelo a = r.getAlternativas().get(i);
            String etiqueta = (i == r.getIndiceMasRapida() ? "Más rápida " : "") + (i == r.getIndiceMasCorta()
                    ? "Más corta" : "");
            fila(anchos, String.valueOf(i + 1), distancia(a.getDistanciaMetros()), duracion(a.getDuracionSegundos()),
                    etiqueta.trim());
        }
        borde(anchos);
    }

    public void pasosRuta(RutaModelo r, int indice) {
        AlternativaRutaModelo a = r.getAlternativas().get(indice);
        titulo("PASOS DE LA RUTA " + (indice + 1) + " · " + distancia(a.getDistanciaMetros()) + " · "
                + duracion(a.getDuracionSegundos()));
        int numero = 1;
        for (PasoRutaModelo p : a.getPasos()) {
            mensaje(numero++ + ". " + p.getInstruccion()
                    + (p.getDistanciaMetros() > 0 ? " (" + distancia(p.getDistanciaMetros()) + ")" : ""));
        }
    }

    public void cobroQR(CobroQRModelo c) {
        titulo("COBRO CON QR · " + mostrar(c.getEstado()));
        mensaje("Paga a: " + mostrar(c.getBeneficiario()) + "  Importe: " + importe(c.getImporte()));
        mensaje("Factura: " + mostrar(c.getFactura()) + "  Cliente: " + mostrar(c.getCliente()));
        mensaje("Concepto: " + mostrar(c.getConcepto()));
        if (c.isPendiente()) {
            mensaje("Paga antes de: " + fecha(c.getFechaVencimiento()) + "  Contenido del código:");
            mensaje("  " + mostrar(c.getContenido()));
        }
    }

    public void cuentas(List<CuentaBancoModelo> cuentas) {
        titulo("TUS CUENTAS EN EL BANCO");
        int[] anchos = {-3, 14, -15};
        encabezado(anchos, "N.º", "Cuenta", "Saldo");
        for (int i = 0; i < lista(cuentas).size(); i++) {
            fila(anchos, String.valueOf(i + 1), cuentas.get(i).getNumCuenta(), importe(cuentas.get(i).getSaldo()));
        }
        borde(anchos);
    }

    public void comprobanteQR(PagoQRModelo p) {
        titulo("COMPROBANTE ELECTRÓNICO · FACTURA " + mostrar(p.getFactura()));
        mensaje("Referencia: " + mostrar(p.getReferencia()));
        mensaje("Fecha: " + fecha(p.getFecha()) + "  Estado: " + p.getEstadoTexto());
        if (p.getCliente() != null) {
            mensaje("Cliente: " + p.getCliente() + "  Cédula: " + mostrar(p.getCedula()));
        }
        mensaje("Cuenta debitada: " + mostrar(p.getCuentaOrigen()) + "  Importe: " + importe(p.getImporte()));
        if (p.getSaldoCuenta() != null) {
            mensaje("Saldo de la cuenta: " + importe(p.getSaldoCuenta()));
        }
    }

    public void pagosQR(List<PagoQRModelo> pagos, boolean conCliente) {
        titulo(conCliente ? "COBROS RECIBIDOS CON QR" : "MIS PAGOS CON QR");
        if (vacio(pagos)) {
            mensaje("No hay pagos con QR para mostrar.");
            return;
        }
        int[] anchos = {-3, 22, 19, 17, 11, -9};
        encabezado(anchos, "N.º", "Factura", "Fecha", "Cliente", "Estado", "Importe");
        int numero = 1;
        for (PagoQRModelo p : pagos) {
            fila(anchos, String.valueOf(numero++), p.getFactura(), fecha(p.getFecha()), p.getCliente(), p.getEstadoTexto(),
                    importe(p.getImporte()));
            if (conCliente) {
                fila(anchos, "", "Ref. " + p.getReferencia(), "", mostrar(p.getCedula()), "", "");
            }
        }
        borde(anchos);
    }

    public void cobrosQR(CobrosQRModelo c) {
        titulo("DASHBOARD DE COBROS CON QR");
        mensaje("Cobros recibidos: " + c.getCantidad() + "  Pendientes: " + c.getPendientes() + "  Total cobrado: "
                + importe(c.getTotal()));
        pagosQR(c.getPagos(), true);
    }

    private static String distancia(double metros) {
        return metros >= 1000 ? String.format(java.util.Locale.US, "%.1f km", metros / 1000)
                : String.format(java.util.Locale.US, "%.0f m", metros);
    }

    private static String duracion(double segundos) {
        long minutos = Math.round(segundos / 60);
        return minutos >= 60 ? (minutos / 60) + " h " + (minutos % 60) + " min" : minutos + " min";
    }

    public void filas(String encabezado, List<String> filas) {
        titulo(encabezado);
        if (vacio(filas)) {
            mensaje("No hay registros para mostrar.");
            return;
        }
        for (String fila : filas) {
            mensaje(fila);
        }
    }

    private void totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {
        int[] anchos = {25, -18};
        borde(anchos);
        fila(anchos, "Subtotal", importe(subtotal));
        fila(anchos, "Descuento", importe(descuento));
        fila(anchos, "IVA", importe(iva));
        borde(anchos);
        fila(anchos, "TOTAL", importe(total));
        borde(anchos);
    }

    private void cuotas(List<CuotaModelo> cuotas, boolean conEstado) {
        if (vacio(cuotas)) {
            return;
        }
        titulo("TABLA DE AMORTIZACIÓN");
        int[] anchos = {-7, -14, -13, -15, -15, 11};
        encabezado(anchos, "Cuota", "Valor cuota", "Interés", "Capital pagado", "Saldo", "Estado");
        for (CuotaModelo cuota : cuotas) {
            fila(anchos, mostrar(cuota.getNumero()), importe(cuota.getValorCuota()), importe(cuota.getInteres()),
                    importe(cuota.getCapital()), importe(cuota.getSaldo()),
                    !conEstado ? "-" : cuota.isPagada() ? "Pagada" : "Pendiente");
        }
        borde(anchos);
    }

    /** Recuadro de título siguiendo el formato de consola de los trabajos del grupo. */
    private void titulo(String texto) {
        mensaje("");
        int[] ancho = {ANCHO_RECUADRO - 4};
        borde(ancho);
        fila(ancho, texto);
        borde(ancho);
    }

    private void encabezado(int[] anchos, String... columnas) {
        borde(anchos);
        fila(anchos, columnas);
        borde(anchos);
    }

    private void borde(int[] anchos) {
        StringBuilder linea = new StringBuilder("+");
        for (int ancho : anchos) {
            linea.append("-".repeat(Math.abs(ancho) + 2)).append('+');
        }
        mensaje(linea.toString());
    }

    /** Anchos negativos alinean a la derecha. Los valores largos se envuelven sin perder datos. */
    private void fila(int[] anchos, String... columnas) {
        String[] valores = new String[anchos.length];
        int renglones = 1;
        for (int i = 0; i < anchos.length; i++) {
            valores[i] = mostrar(i < columnas.length ? columnas[i] : "")
                    .replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
            int ancho = Math.abs(anchos[i]);
            renglones = Math.max(renglones, (valores[i].length() + ancho - 1) / ancho);
        }
        for (int renglon = 0; renglon < renglones; renglon++) {
            StringBuilder linea = new StringBuilder("|");
            for (int i = 0; i < anchos.length; i++) {
                int ancho = Math.abs(anchos[i]);
                int inicio = Math.min(renglon * ancho, valores[i].length());
                int fin = Math.min(inicio + ancho, valores[i].length());
                String fragmento = valores[i].substring(inicio, fin);
                String formato = anchos[i] < 0 ? "%" + ancho + "s" : "%-" + ancho + "s";
                linea.append(' ').append(String.format(Locale.ROOT, formato, fragmento)).append(" |");
            }
            mensaje(linea.toString());
        }
    }

    private static String marca(AsientoModelo asiento) {
        if (asiento.isVendido()) {
            return "V";
        }
        if (asiento.isReservadoPorMi()) {
            return "M";
        }
        if (asiento.isLibre()) {
            return "L";
        }
        return AsientoModelo.RESERVADO.equals(asiento.getEstado()) ? "R" : mostrar(asiento.getEstado());
    }

    private static String lugar(PartidoModelo partido) {
        if (partido.getLugar() != null && !partido.getLugar().isBlank()) {
            return partido.getLugar();
        }
        return mostrar(partido.getEstadio()) + "  " + mostrar(partido.getCiudad());
    }

    /** 2027-06-11T13:00:05 → 2027-06-11 13:00 */
    private static String fecha(String iso) {
        return iso == null || iso.length() < 16 ? mostrar(iso) : iso.substring(0, 16).replace('T', ' ');
    }

    private static String dia(String iso) {
        return iso == null || iso.length() < 10 ? mostrar(iso) : iso.substring(0, 10);
    }

    private static String importe(BigDecimal valor) {
        return valor == null ? "-" : valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String mostrar(Object valor) {
        return valor == null ? "-" : valor.toString();
    }

    private static boolean vacio(List<?> valores) {
        return valores == null || valores.isEmpty();
    }

    private static <T> List<T> lista(List<T> valores) {
        return valores == null ? List.of() : valores;
    }
}
