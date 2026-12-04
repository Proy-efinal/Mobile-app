
package frontend.diseno;

import backend.Factura;
import backend.RegistroFacturas;
import basededatos.Cliente;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

class PanelCliente extends JPanel {

    private final JComboBox<Object> selectorCliente = new JComboBox<>();
    private final JTextField campoNombreCliente = new JTextField(20);
    private final JTextField campoDocumentoCliente = new JTextField(15);
    private final Factura facturaActual;
    private final Runnable accionAlCambiarCliente;

    // Colores del diseño.
private final Color azul = new Color(35, 59, 53);
private final Color texto = new Color(35, 59, 53);
private final Color fondoCampo = new Color(247, 244, 236);
    
    

    PanelCliente(RegistroFacturas registroFacturas, Runnable accionAlCambiarCliente) {

        this.accionAlCambiarCliente = accionAlCambiarCliente;
        this.facturaActual = registroFacturas.facturaActual();

        // Diseño de la tarjeta.
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Título del apartado.
        JLabel titulo = new JLabel("Información del cliente");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(texto);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(titulo);
        add(Box.createVerticalStrut(10));

        // Buscador de clientes.
        JPanel filaBusquedaCliente = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filaBusquedaCliente.setBackground(Color.WHITE);
        filaBusquedaCliente.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaBusquedaCliente.add(new JLabel("Buscar cliente:"));

        selectorCliente.setEditable(true);
        selectorCliente.setPrototypeDisplayValue("Nombre de cliente de ejemplo");
        selectorCliente.setBackground(fondoCampo);
        selectorCliente.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        selectorCliente.setPreferredSize(new Dimension(280, 32));

        facturaActual.clientes().forEach(selectorCliente::addItem);
        selectorCliente.setSelectedIndex(-1);

        filaBusquedaCliente.add(selectorCliente);

        // Botón para registrar un cliente.
        JButton botonNuevoCliente = new JButton("Nuevo");
        botonNuevoCliente.setBackground(azul);
        botonNuevoCliente.setForeground(Color.WHITE);
        botonNuevoCliente.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botonNuevoCliente.setFocusPainted(false);
        botonNuevoCliente.setBorder(new EmptyBorder(8, 20, 8, 20));
        botonNuevoCliente.setCursor(new Cursor(Cursor.HAND_CURSOR));

        filaBusquedaCliente.add(botonNuevoCliente);
        add(filaBusquedaCliente);

        // Información del cliente seleccionado.
        JPanel filaDatosCliente = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filaDatosCliente.setBackground(Color.WHITE);
        filaDatosCliente.setAlignmentX(Component.LEFT_ALIGNMENT);

        filaDatosCliente.add(new JLabel("Nombre:"));
        personalizarCampo(campoNombreCliente);
        filaDatosCliente.add(campoNombreCliente);

        filaDatosCliente.add(new JLabel("RNC o cédula:"));
        personalizarCampo(campoDocumentoCliente);
        filaDatosCliente.add(campoDocumentoCliente);

        add(filaDatosCliente);

        // Funciones originales del selector y del botón.
        selectorCliente.setSelectedItem(facturaActual.cliente());
        aplicarSeleccionDeCliente();

        selectorCliente.addActionListener(evento -> aplicarSeleccionDeCliente());

        botonNuevoCliente.addActionListener(evento -> new FormularioCliente(
                this, registroFacturas, null,
                this::incorporarClienteNuevoAlSelector, null).setVisible(true));
    }

    // Aplica el mismo diseño a los campos de información.
    private void personalizarCampo(JTextField campo) {
        campo.setEditable(false);
        campo.setBackground(fondoCampo);
        campo.setForeground(texto);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(227, 222, 210)),
                new EmptyBorder(7, 10, 7, 10)));
    }

    // Busca o selecciona un cliente.
    private void aplicarSeleccionDeCliente() {

        Object opcionEscritaOElegida = selectorCliente.getSelectedItem();

        if (opcionEscritaOElegida instanceof Cliente clienteSeleccionado) {
            mostrarClienteSeleccionado(clienteSeleccionado);
            return;
        }

        facturaActual.setCliente(null);
        accionAlCambiarCliente.run();

        campoNombreCliente.setText("");
        campoDocumentoCliente.setText("");

        if (opcionEscritaOElegida == null ||
                opcionEscritaOElegida.toString().trim().isEmpty()) {
            return;
        }

        Cliente clienteEncontrado = facturaActual.buscarCliente(
                opcionEscritaOElegida.toString());

        if (clienteEncontrado != null) {
            selectorCliente.setSelectedItem(clienteEncontrado);
            mostrarClienteSeleccionado(clienteEncontrado);
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró el cliente.");
            selectorCliente.setSelectedIndex(-1);
        }
    }

    // Muestra los datos del cliente seleccionado.
    private void mostrarClienteSeleccionado(Cliente clienteSeleccionado) {
        facturaActual.setCliente(clienteSeleccionado);
        accionAlCambiarCliente.run();
        campoNombreCliente.setText(clienteSeleccionado.nombre());
        campoDocumentoCliente.setText(clienteSeleccionado.documento());
    }

    // Agrega un cliente nuevo al selector.
    private void incorporarClienteNuevoAlSelector(Cliente clienteNuevo) {
        selectorCliente.addItem(clienteNuevo);
        selectorCliente.setSelectedItem(clienteNuevo);
    }
}
