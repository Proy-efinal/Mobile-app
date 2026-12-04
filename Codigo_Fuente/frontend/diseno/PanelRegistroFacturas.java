package frontend.diseno;

import backend.RegistroFacturas;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;

class PanelRegistroFacturas extends JPanel {

    // Colores del diseño.
    private final Color azul = new Color(35, 59, 53);
    private final Color azulOscuro = new Color(35, 59, 53);
    private final Color grisClaro = new Color(227, 222, 210);

    private final RegistroFacturas registroFacturas;
    private final JLabel etiquetaEstadoGuardado = new JLabel();

    // Constructor del panel de registro.
    PanelRegistroFacturas(RegistroFacturas registroFacturas,
            Path carpetaPdfsFacturas,
            Runnable accionAlNavegarFacturas) {

        super(new FlowLayout(FlowLayout.LEFT, 10, 10));

        this.registroFacturas = registroFacturas;

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Título del registro.
        JLabel titulo = new JLabel("Registro de facturas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titulo.setForeground(azulOscuro);

        add(titulo);

        // Creación de los botones.
        JButton botonFacturaAnterior = crearBoton("Anterior", grisClaro, azulOscuro);

        JButton botonFacturaSiguiente = crearBoton("Siguiente", grisClaro, azulOscuro);

        JButton botonGuardarFactura = crearBoton("Guardar", azul, Color.WHITE);

        JButton botonNuevaFactura = crearBoton("Nuevo", grisClaro, azul);

        JButton botonAbrirFacturaPdf = crearBoton("Abrir factura", azulOscuro, Color.WHITE);

        add(botonFacturaAnterior);
        add(botonFacturaSiguiente);
        add(botonGuardarFactura);
        add(botonNuevaFactura);
        add(botonAbrirFacturaPdf);

        etiquetaEstadoGuardado.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        add(etiquetaEstadoGuardado);

        // Habilita los botones de navegación.
        botonFacturaAnterior.setEnabled(registroFacturas.hayAnterior());
        botonFacturaSiguiente.setEnabled(registroFacturas.haySiguiente());

        // Acciones de los botones.
        botonFacturaAnterior.addActionListener(
                evento -> mostrarFacturaAnterior(accionAlNavegarFacturas));

        botonFacturaSiguiente.addActionListener(
                evento -> mostrarFacturaSiguiente(accionAlNavegarFacturas));

        botonGuardarFactura.addActionListener(
                evento -> guardarFacturaActual());

        botonNuevaFactura.addActionListener(
                evento -> mostrarNuevaFactura(accionAlNavegarFacturas));

        botonAbrirFacturaPdf.addActionListener(
                evento -> abrirFacturaComoPdf(carpetaPdfsFacturas));

        actualizarEstado();
    }

    // Crea los botones con el mismo estilo.
    private JButton crearBoton(String texto, Color fondo, Color colorTexto) {

        JButton boton = new JButton(texto);

        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setMargin(new Insets(8, 14, 8, 14));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }

    // Muestra la factura anterior.
    private void mostrarFacturaAnterior(Runnable accionAlNavegarFacturas) {
        registroFacturas.anterior();
        accionAlNavegarFacturas.run();
    }

    // Muestra la factura siguiente.
    private void mostrarFacturaSiguiente(Runnable accionAlNavegarFacturas) {
        registroFacturas.siguiente();
        accionAlNavegarFacturas.run();
    }

    // Guarda la factura actual.
    private void guardarFacturaActual() {
        try {
            registroFacturas.guardar();
            actualizarEstado();

        } catch (IOException errorAlGuardarFactura) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar la factura: "
                            + errorAlGuardarFactura.getMessage());
        }
    }

    // Crea una nueva factura.
    private void mostrarNuevaFactura(Runnable accionAlNavegarFacturas) {
        try {
            registroFacturas.nueva();
            accionAlNavegarFacturas.run();

        } catch (IllegalStateException errorAlCrearFactura) {
            JOptionPane.showMessageDialog(this,
                    errorAlCrearFactura.getMessage());
        }
    }

    // Genera y abre la factura en formato PDF.
    private void abrirFacturaComoPdf(Path carpetaPdfsFacturas) {

        Path archivoPdfFactura;

        try {
            RegistroFacturas.Configuracion configuracionEmpresa = registroFacturas.configuracion();

            String numeroComprobanteFiscal = registroFacturas.ncfActual();

            Files.createDirectories(carpetaPdfsFacturas);

            Path rutaDelPdf = carpetaPdfsFacturas.resolve(
                    numeroComprobanteFiscal + ".pdf");

            archivoPdfFactura = PdfFactura.generar(
                    rutaDelPdf,
                    numeroComprobanteFiscal,
                    registroFacturas.facturaActual(),
                    configuracionEmpresa.empresa(),
                    configuracionEmpresa.direccion(),
                    configuracionEmpresa.rnc());

        } catch (IOException errorAlGenerarPdf) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo generar el PDF: "
                            + errorAlGenerarPdf.getMessage());
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {

                throw new UnsupportedOperationException();
            }

            Desktop.getDesktop().open(archivoPdfFactura.toFile());

        } catch (IOException | UnsupportedOperationException errorAlAbrirVisor) {

            JOptionPane.showMessageDialog(this,
                    "El PDF quedó guardado en:\n"
                            + archivoPdfFactura.toAbsolutePath());
        }
    }

    // Actualiza el estado de guardado de la factura.
    void actualizarEstado() {

        if (registroFacturas.estaGuardada()) {
            etiquetaEstadoGuardado.setText("Guardada");
            etiquetaEstadoGuardado.setForeground(new Color(22, 163, 74));

        } else {
            etiquetaEstadoGuardado.setText("Sin guardar");
            etiquetaEstadoGuardado.setForeground(Color.GRAY);
        }
    }
}