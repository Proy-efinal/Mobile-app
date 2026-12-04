
package frontend.diseno;

import backend.Factura;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Muestra los artículos de la factura.
class PanelArticulos extends JPanel {

    private final JTextField campoCodigoArticulo = new JTextField(9);
    private final JTextField campoCantidadUnidades = new JTextField(5);

    private final ModeloTabla modeloTablaArticulos = new ModeloTabla(
            "Seleccionar", "Código", "Nombre del artículo",
            "Unidades", "ITBIS", "Precio unitario");

    private final Factura facturaActual;
    private Runnable accionAlCambiarArticulos = () -> {};

    PanelArticulos(Factura facturaActual) {

        this.facturaActual = facturaActual;

        // Diseño del panel.
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        // Título del apartado.
        JLabel titulo = new JLabel("Artículos de la factura");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(new Color(35, 59, 53));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(titulo);

        add(Box.createVerticalStrut(10));

        // Campos para agregar artículos.
        JPanel filaEntradaArticulo = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaEntradaArticulo.setBackground(Color.WHITE);
        filaEntradaArticulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaEntradaArticulo.add(new JLabel("Código:"));
        filaEntradaArticulo.add(campoCodigoArticulo);

        filaEntradaArticulo.add(new JLabel("Cantidad:"));
        filaEntradaArticulo.add(campoCantidadUnidades);

        JButton botonAgregarArticulo = new JButton("Agregar");

        botonAgregarArticulo.setBackground(new Color(35, 59, 53));
        botonAgregarArticulo.setForeground(Color.WHITE);
        botonAgregarArticulo.setFocusPainted(false);
        botonAgregarArticulo.setPreferredSize(new Dimension(100, 32));

        filaEntradaArticulo.add(botonAgregarArticulo);
        add(filaEntradaArticulo);

        // Muestra los códigos disponibles.
        JPanel filaAyudaCodigos = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaAyudaCodigos.setBackground(Color.WHITE);
        filaAyudaCodigos.setAlignmentX(Component.LEFT_ALIGNMENT);

        String primerosCodigosDisponibles = String.join(", ",
                facturaActual.codigosDeArticulos()
                .stream().limit(3).toList());

        JLabel ayuda = new JLabel(primerosCodigosDisponibles.isEmpty()
                ? "Agrega artículos en Inventario."
                : "Códigos disponibles: " + primerosCodigosDisponibles);

        ayuda.setForeground(Color.GRAY);
        filaAyudaCodigos.add(ayuda);
        add(filaAyudaCodigos);

        // Diseño de la tabla.
        JTable tablaArticulos = new JTable(modeloTablaArticulos);

        tablaArticulos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaArticulos.setRowHeight(30);
        tablaArticulos.setBackground(Color.WHITE);
        tablaArticulos.setGridColor(new Color(227, 222, 210));
        tablaArticulos.setShowVerticalLines(false);

        tablaArticulos.setSelectionBackground(new Color(141, 169, 154));

        // Encabezados de la tabla.
        tablaArticulos.getTableHeader().setBackground(
                new Color(35, 59, 53));

        tablaArticulos.getTableHeader().setForeground(
        Color.WHITE);

        tablaArticulos.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        tablaArticulos.setPreferredScrollableViewportSize(
                new Dimension(650, 150));

        tablaArticulos.getColumnModel().getColumn(0).setMaxWidth(90);

        // Carga los artículos registrados.
        facturaActual.articulos().forEach(this::mostrarLineaDeArticulo);

        JScrollPane desplazamiento = new JScrollPane(tablaArticulos);

        desplazamiento.setBorder(
                BorderFactory.createLineBorder(new Color(227, 222, 210)));

        desplazamiento.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(desplazamiento);

        // Botón para eliminar artículos.
        JPanel filaAccionesArticulos = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        filaAccionesArticulos.setBackground(Color.WHITE);
        filaAccionesArticulos.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaAccionesArticulos.add(new BotonEliminarFilas(
                "Eliminar artículos",
                modeloTablaArticulos,
                facturaActual::eliminarArticulo,
                () -> accionAlCambiarArticulos.run()));

        add(filaAccionesArticulos);

        // Eventos para agregar artículos.
        botonAgregarArticulo.addActionListener(
                evento -> agregarArticuloDesdeLosCampos());

        campoCantidadUnidades.addActionListener(
                evento -> agregarArticuloDesdeLosCampos());
    }

    // Agrega un artículo a la factura.
    private void agregarArticuloDesdeLosCampos() {

        Factura.LineaArticulo lineaAgregada;

        try {
            lineaAgregada = facturaActual.agregarArticulo(
                    campoCodigoArticulo.getText(),
                    campoCantidadUnidades.getText());

        } catch (IllegalArgumentException errorDatosArticulo) {

            JOptionPane.showMessageDialog(
                    this, errorDatosArticulo.getMessage());

            return;
        }

        mostrarLineaDeArticulo(lineaAgregada);
        accionAlCambiarArticulos.run();

        campoCodigoArticulo.setText("");
        campoCantidadUnidades.setText("");
        campoCodigoArticulo.requestFocusInWindow();
    }

    // Muestra los datos del artículo en la tabla.
    private void mostrarLineaDeArticulo(
            Factura.LineaArticulo lineaArticuloFacturada) {

        modeloTablaArticulos.addRow(new Object[] {
            false,
            lineaArticuloFacturada.codigo(),
            lineaArticuloFacturada.nombre(),
            lineaArticuloFacturada.unidades(),
            Dinero.formatearPesosDominicanos(
                    lineaArticuloFacturada.itbis()),
            Dinero.formatearPesosDominicanos(
                    lineaArticuloFacturada.precioUnitario())
        });
    }

    // Actualiza la factura cuando cambian los artículos.
    void definirAccionAlCambiarArticulos(Runnable accionDeActualizacion) {
        accionAlCambiarArticulos = accionDeActualizacion;
    }
}
