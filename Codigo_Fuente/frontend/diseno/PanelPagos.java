
package frontend.diseno;

import backend.Factura;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

// Permite registrar y eliminar los pagos de la factura.
class PanelPagos extends JPanel {

    private final JComboBox<String> selectorMetodoPago =
            new JComboBox<>(new String[] {
                "Efectivo", "Tarjeta", "Transferencia", "Cheque"
            });

    private final JTextField campoMontoPago = new JTextField(9);

    private final ModeloTabla modeloTablaPagos =
            new ModeloTabla("Seleccionar", "Método de pago", "Monto");

    private final Factura facturaActual;
    private Runnable accionAlCambiarPagos = () -> {};

    PanelPagos(Factura facturaActual) {

        this.facturaActual = facturaActual;

        // Diseño del panel.
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        // Título del apartado.
        JLabel titulo = new JLabel("Método de pago");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(new Color(35, 59, 53));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(titulo);

        add(Box.createVerticalStrut(10));

        // Selector del método de pago.
        JPanel filaMetodoPago = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaMetodoPago.setBackground(Color.WHITE);
        filaMetodoPago.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaMetodoPago.add(new JLabel("Método:"));

        selectorMetodoPago.setBackground(Color.WHITE);
        selectorMetodoPago.setPreferredSize(new Dimension(160, 30));

        filaMetodoPago.add(selectorMetodoPago);
        add(filaMetodoPago);

        // Campo para introducir el monto.
        JPanel filaMontoPago = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaMontoPago.setBackground(Color.WHITE);
        filaMontoPago.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaMontoPago.add(new JLabel("Monto (RD$):"));

        campoMontoPago.setPreferredSize(new Dimension(110, 30));
        filaMontoPago.add(campoMontoPago);

        // Botón para registrar el pago.
        JButton botonRegistrarPago = new JButton("Pagar");

        botonRegistrarPago.setBackground(new Color(35, 59, 53));
        botonRegistrarPago.setForeground(Color.WHITE);
        botonRegistrarPago.setFocusPainted(false);
        botonRegistrarPago.setPreferredSize(new Dimension(90, 30));

        filaMontoPago.add(botonRegistrarPago);
        add(filaMontoPago);

        // Diseño de la tabla de pagos.
        JTable tablaPagos = new JTable(modeloTablaPagos);

        tablaPagos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaPagos.setRowHeight(26);
        tablaPagos.setBackground(Color.WHITE);
        tablaPagos.setGridColor(new Color(227, 222, 210));
        tablaPagos.setShowVerticalLines(false);
        tablaPagos.setSelectionBackground(new Color(141, 169, 154));

        // Encabezados de la tabla.
        tablaPagos.getTableHeader().setBackground(
                new Color(35, 59, 53));

        tablaPagos.getTableHeader().setForeground(
                Color.WHITE);

        tablaPagos.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tablaPagos.getColumnModel().getColumn(0).setMaxWidth(90);

        // Carga los pagos registrados.
        facturaActual.pagos().forEach(this::mostrarPagoRegistrado);

        tablaPagos.getColumnModel().getColumn(2)
                .setCellRenderer(new FormatoMontoEnTabla());

        tablaPagos.setPreferredScrollableViewportSize(
                new Dimension(305, 78));

        JScrollPane desplazamiento = new JScrollPane(tablaPagos);

        desplazamiento.setBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)));

        desplazamiento.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(desplazamiento);

        // Botón para eliminar pagos.
        JPanel filaAccionesPagos = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaAccionesPagos.setBackground(Color.WHITE);
        filaAccionesPagos.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaAccionesPagos.add(new BotonEliminarFilas(
                "Eliminar pagos",
                modeloTablaPagos,
                facturaActual::eliminarPago,
                () -> accionAlCambiarPagos.run()));

        add(filaAccionesPagos);

        // Eventos para registrar el pago.
        botonRegistrarPago.addActionListener(
                evento -> registrarPagoDesdeLosCampos());

        campoMontoPago.addActionListener(
                evento -> registrarPagoDesdeLosCampos());
    }

    // Registra un pago en la factura.
    private void registrarPagoDesdeLosCampos() {

        Factura.Pago pagoRegistrado;

        try {
            String metodoPagoElegido =
                    (String) selectorMetodoPago.getSelectedItem();

            pagoRegistrado = facturaActual.agregarPago(
                    metodoPagoElegido,
                    campoMontoPago.getText());

        } catch (IllegalArgumentException errorDatosPago) {

            JOptionPane.showMessageDialog(
                    this, errorDatosPago.getMessage());

            return;
        }

        mostrarPagoRegistrado(pagoRegistrado);
        accionAlCambiarPagos.run();
        campoMontoPago.setText("");
    }

    // Muestra el pago registrado en la tabla.
    private void mostrarPagoRegistrado(Factura.Pago pagoRegistrado) {

        modeloTablaPagos.addRow(new Object[] {
            false,
            pagoRegistrado.metodo(),
            pagoRegistrado.monto()
        });
    }

    // Actualiza la pantalla cuando cambian los pagos.
    void definirAccionAlCambiarPagos(Runnable accionDeActualizacion) {
        accionAlCambiarPagos = accionDeActualizacion;
    }

    // Muestra los montos en pesos dominicanos.
    private static class FormatoMontoEnTabla
            extends DefaultTableCellRenderer {

        @Override
        protected void setValue(Object montoRegistrado) {

            super.setValue(montoRegistrado == null
                    ? ""
                    : Dinero.formatearPesosDominicanos(
                            (BigDecimal) montoRegistrado));
        }
    }
}
