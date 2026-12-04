package frontend.diseno;

import backend.Factura;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.text.DefaultFormatter;

class PanelTotales extends JPanel {

    // Colores del diseño.
    private final Color azul = new Color(37, 99, 235);
    private final Color azulClaro = new Color(219, 234, 254);
    private final Color texto = new Color(35, 59, 53);

    private final Factura facturaActual;
    private final Runnable accionAlActualizarFactura;

    private final JSpinner selectorPorcentajeDescuento =
            new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 1.0));

    private final JLabel etiquetaDescuentoEnPesos = new JLabel();
    private final JLabel etiquetaItbisEnPesos = new JLabel();
    private final JLabel etiquetaBalancePendiente = new JLabel();
    private final JLabel etiquetaCambio = new JLabel();
    private final JLabel etiquetaTotalFacturado = new JLabel();

    // Constructor del panel de totales.
    PanelTotales(Factura facturaActual, Runnable accionAlActualizarFactura) {

        this.facturaActual = facturaActual;
        this.accionAlActualizarFactura = accionAlActualizarFactura;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Título del apartado.
        JLabel titulo = new JLabel("Totales");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(texto);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(titulo);
        add(Box.createVerticalStrut(10));

        // Selector del descuento.
        selectorPorcentajeDescuento.setValue(
                facturaActual.descuento().doubleValue());

        agregarFilaDeTotal("Descuento (%):", selectorPorcentajeDescuento);

        JFormattedTextField campoEditableDescuento =
                ((JSpinner.NumberEditor)
                selectorPorcentajeDescuento.getEditor()).getTextField();

        ((DefaultFormatter) campoEditableDescuento.getFormatter())
                .setCommitsOnValidEdit(true);

        // Porcentaje del ITBIS.
        JTextField campoItbisFijo = new JTextField(
                facturaActual.porcentajeItbis().toPlainString() + "%", 6);

        campoItbisFijo.setEditable(false);

        agregarFilaDeTotal("ITBIS fijo:", campoItbisFijo);

        // Importes calculados.
        agregarFilaDeTotal("Descuento en pesos:", etiquetaDescuentoEnPesos);
        agregarFilaDeTotal("ITBIS en pesos:", etiquetaItbisEnPesos);
        agregarFilaDeTotal("Balance pendiente:", etiquetaBalancePendiente);
        agregarFilaDeTotal("Cambio (devuelta):", etiquetaCambio);

        add(Box.createVerticalStrut(12));

        // Recuadro del total facturado.
        JPanel panelTotal = new JPanel();
        panelTotal.setLayout(new BoxLayout(panelTotal, BoxLayout.Y_AXIS));
        panelTotal.setBackground(azulClaro);
        panelTotal.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelTotal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tituloTotal = new JLabel("TOTAL FACTURADO");
        tituloTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tituloTotal.setForeground(azul);

        etiquetaTotalFacturado.setFont(
                new Font("Segoe UI", Font.BOLD, 28));

        etiquetaTotalFacturado.setForeground(azul);

        panelTotal.add(tituloTotal);
        panelTotal.add(Box.createVerticalStrut(5));
        panelTotal.add(etiquetaTotalFacturado);

        add(panelTotal);

        // Actualiza los importes cuando cambia el descuento.
        selectorPorcentajeDescuento.addChangeListener(
                evento -> actualizarImportesDeFactura());

        actualizarImportesDeFactura();
    }

    // Organiza el nombre y el valor de cada importe.
    private void agregarFilaDeTotal(String nombre, Component valor) {

        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setBackground(Color.WHITE);
        fila.setBorder(
                BorderFactory.createEmptyBorder(5, 0, 5, 0));

        fila.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiqueta.setForeground(texto);

        fila.add(etiqueta, BorderLayout.WEST);
        fila.add(valor, BorderLayout.EAST);

        add(fila);
    }

    // Calcula y actualiza los importes de la factura.
    void actualizarImportesDeFactura() {

        BigDecimal porcentajeDescuento = BigDecimal.valueOf(
                ((Number) selectorPorcentajeDescuento.getValue()).doubleValue());

        facturaActual.setDescuento(porcentajeDescuento);

        Factura.Totales importesCalculados =
                facturaActual.calcularTotales(porcentajeDescuento);

        etiquetaDescuentoEnPesos.setText(
                Dinero.formatearPesosDominicanos(importesCalculados.descuento()));

        etiquetaItbisEnPesos.setText(
                Dinero.formatearPesosDominicanos(importesCalculados.itbis()));

        etiquetaBalancePendiente.setText(
                Dinero.formatearPesosDominicanos(importesCalculados.pendiente()));

        etiquetaCambio.setText(
                Dinero.formatearPesosDominicanos(facturaActual.cambio()));

        etiquetaTotalFacturado.setText(
                Dinero.formatearPesosDominicanos(importesCalculados.total()));

        accionAlActualizarFactura.run();
    }
}