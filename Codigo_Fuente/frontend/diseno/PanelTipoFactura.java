
package frontend.diseno;

import backend.TipoFactura;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Permite seleccionar el tipo de factura y mostrar sus datos.
class PanelTipoFactura extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA_FACTURA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_HORA_FACTURA =
            DateTimeFormatter.ofPattern("HH:mm");

    PanelTipoFactura(TipoFactura tipoDeFacturaActual,
                     String numeroComprobanteFiscal,
                     LocalDateTime fechaHoraFactura,
                     Consumer<TipoFactura> accionAlCambiarTipo) {

        // Diseño del panel.
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        // Título del apartado.
        JLabel titulo = new JLabel("Tipo de factura");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(new Color(35, 59, 53));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(titulo);

        add(Box.createVerticalStrut(10));

        // Selector del tipo de factura.
        JPanel filaSeleccionTipoFactura = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaSeleccionTipoFactura.setBackground(Color.WHITE);
        filaSeleccionTipoFactura.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaSeleccionTipoFactura.add(new JLabel("Tipo de factura:"));

        JComboBox<TipoFactura> selectorTipoFactura =
                new JComboBox<>(TipoFactura.values());

        selectorTipoFactura.setSelectedItem(tipoDeFacturaActual);
        selectorTipoFactura.setBackground(Color.WHITE);
        selectorTipoFactura.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        selectorTipoFactura.setPreferredSize(new Dimension(280, 32));

        filaSeleccionTipoFactura.add(selectorTipoFactura);
        add(filaSeleccionTipoFactura);

        // Información del comprobante fiscal.
        JPanel filaIdentificacionFactura = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));

        filaIdentificacionFactura.setBackground(Color.WHITE);
        filaIdentificacionFactura.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaIdentificacionFactura.add(new JLabel("NCF de ejemplo:"));

        JTextField campoNumeroComprobante =
                new JTextField(numeroComprobanteFiscal, 12);

        campoNumeroComprobante.setEditable(false);
        campoNumeroComprobante.setBackground(new Color(247, 244, 236));
        campoNumeroComprobante.setPreferredSize(new Dimension(150, 30));

        filaIdentificacionFactura.add(campoNumeroComprobante);

        // Muestra la fecha y la hora de la factura.
        filaIdentificacionFactura.add(new JLabel(
                "Fecha: " + fechaHoraFactura.format(FORMATO_FECHA_FACTURA)));

        filaIdentificacionFactura.add(new JLabel(
                "Hora: " + fechaHoraFactura.format(FORMATO_HORA_FACTURA)));

        add(filaIdentificacionFactura);

        // Actualiza la factura cuando se cambia el tipo.
        selectorTipoFactura.addActionListener(eventoSeleccion -> {

            TipoFactura tipoDeFacturaElegido =
                    (TipoFactura) selectorTipoFactura.getSelectedItem();

            if (tipoDeFacturaElegido != tipoDeFacturaActual) {
                accionAlCambiarTipo.accept(tipoDeFacturaElegido);
            }
        });
    }
}
