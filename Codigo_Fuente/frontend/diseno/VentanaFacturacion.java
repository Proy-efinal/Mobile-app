
package frontend.diseno;

import backend.Factura;
import backend.RegistroFacturas;
import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;

public class VentanaFacturacion extends JFrame {

    // Colores del diseño.
    private final Color azulOscuro = new Color(35, 59, 53);
    private final Color azulClaro = new Color(141, 169, 154);
    private final Color fondo = new Color(247, 244, 236);

    private final RegistroFacturas registroDeFacturas;
    private final Path carpetaDeFacturasPdf;

    private final CardLayout selectorDePantallas = new CardLayout();
    private final JPanel contenedorDePantallas = new JPanel(selectorDePantallas);
    private final JPanel pantallaDeFacturacion = new JPanel(new BorderLayout());

    private JButton botonSeleccionado;

    // Constructor de la ventana principal.
    public VentanaFacturacion(RegistroFacturas registroDeFacturas, Path carpetaDeFacturasPdf) {

        super("Sistema de Facturación");

        this.registroDeFacturas = registroDeFacturas;
        this.carpetaDeFacturasPdf = carpetaDeFacturasPdf;

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Crea las pantallas de la aplicación.
        PanelInventario inventario = new PanelInventario(registroDeFacturas);
        PanelClientes clientes = new PanelClientes(registroDeFacturas);

        contenedorDePantallas.add(pantallaDeFacturacion, "Facturación");
        contenedorDePantallas.add(inventario, "Inventario");
        contenedorDePantallas.add(clientes, "Clientes");
        contenedorDePantallas.add(new PanelConfiguracion(registroDeFacturas), "Configuración");

        // Organiza el menú y las pantallas.
        JPanel panelPrincipal = new JPanel(new BorderLayout());

        panelPrincipal.add(crearMenuLateral(inventario, clientes), BorderLayout.WEST);
        panelPrincipal.add(contenedorDePantallas, BorderLayout.CENTER);

        setContentPane(panelPrincipal);

        mostrarFacturaActual();

        pack();
        setMinimumSize(new Dimension(800, 500));
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    // Crea el menú lateral.
    private JPanel crearMenuLateral(PanelInventario inventario, PanelClientes clientes) {

        JPanel menu = new JPanel();

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(azulOscuro);
        menu.setPreferredSize(new Dimension(220, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel titulo = new JLabel("FACTURACIÓN");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Sistema administrativo");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(Color.LIGHT_GRAY);

        menu.add(titulo);
        menu.add(Box.createVerticalStrut(5));
        menu.add(subtitulo);
        menu.add(Box.createVerticalStrut(35));

        JButton botonFactura = crearBoton("Facturación");
        JButton botonInventario = crearBoton("Inventario");
        JButton botonClientes = crearBoton("Clientes");
        JButton botonConfiguracion = crearBoton("Configuración");

        // Acciones de cada botón.
        botonFactura.addActionListener(e -> {
            seleccionarBoton(botonFactura);
            mostrarFacturaActual();
        });

        botonInventario.addActionListener(e -> {
            seleccionarBoton(botonInventario);
            inventario.actualizar();
            selectorDePantallas.show(contenedorDePantallas, "Inventario");
        });

        botonClientes.addActionListener(e -> {
            seleccionarBoton(botonClientes);
            clientes.actualizar();
            selectorDePantallas.show(contenedorDePantallas, "Clientes");
        });

        botonConfiguracion.addActionListener(e -> {
            seleccionarBoton(botonConfiguracion);
            selectorDePantallas.show(contenedorDePantallas, "Configuración");
        });

        // Agrega los botones al menú.
        menu.add(botonFactura);
        menu.add(Box.createVerticalStrut(10));
        menu.add(botonInventario);
        menu.add(Box.createVerticalStrut(10));
        menu.add(botonClientes);
        menu.add(Box.createVerticalStrut(10));
        menu.add(botonConfiguracion);

        seleccionarBoton(botonFactura);

        return menu;
    }

    // Define la apariencia de los botones.
    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(azulOscuro);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setMaximumSize(new Dimension(190, 45));
        boton.setPreferredSize(new Dimension(190, 45));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // Resalta la sección seleccionada.
    private void seleccionarBoton(JButton boton) {

        if (botonSeleccionado != null) {
            botonSeleccionado.setBackground(azulOscuro);
        }

        boton.setBackground(azulClaro);
        botonSeleccionado = boton;
    }

    // Organiza los apartados de facturación.
    private void mostrarFacturaActual() {

        Factura facturaActiva = registroDeFacturas.facturaActual();

        PanelRegistroFacturas controlesDelRegistro = new PanelRegistroFacturas(
                registroDeFacturas, carpetaDeFacturasPdf, this::mostrarFacturaActual);

        JPanel apartados = new JPanel();

        apartados.setLayout(new BoxLayout(apartados, BoxLayout.Y_AXIS));
        apartados.setBackground(fondo);
        apartados.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Encabezado de la pantalla.
        JLabel titulo = new JLabel("Nueva factura");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(azulOscuro);

        JLabel subtitulo = new JLabel("Gestiona tus ventas");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitulo.setForeground(Color.GRAY);

        apartados.add(titulo);
        apartados.add(subtitulo);
        apartados.add(Box.createVerticalStrut(20));

        // Tipo de factura.
        apartados.add(new PanelTipoFactura(
                registroDeFacturas.tipoActual(),
                registroDeFacturas.ncfActual(),
                facturaActiva.fecha(),
                tipoElegido -> {
                    registroDeFacturas.seleccionarTipo(tipoElegido);
                    mostrarFacturaActual();
                }));

        apartados.add(Box.createVerticalStrut(18));

        // Información del cliente.
        apartados.add(new PanelCliente(
                registroDeFacturas, controlesDelRegistro::actualizarEstado));

        apartados.add(Box.createVerticalStrut(18));

        // Tabla de artículos.
        PanelArticulos tablaDeArticulos = new PanelArticulos(facturaActiva);

        apartados.add(tablaDeArticulos);
        apartados.add(Box.createVerticalStrut(18));

        // Métodos de pago y totales.
        apartados.add(new PanelCierre(
                facturaActiva, tablaDeArticulos, controlesDelRegistro::actualizarEstado));
        // Alinea todos los apartados hacia la izquierda.
        for (Component componente : apartados.getComponents()) {
            if (componente instanceof JComponent) {
                ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        pantallaDeFacturacion.removeAll();

        pantallaDeFacturacion.add(new JScrollPane(apartados), BorderLayout.CENTER);
        pantallaDeFacturacion.add(new JScrollPane(controlesDelRegistro), BorderLayout.SOUTH);

        pantallaDeFacturacion.revalidate();
        pantallaDeFacturacion.repaint();

        selectorDePantallas.show(contenedorDePantallas, "Facturación");
    }
}
