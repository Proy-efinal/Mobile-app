package frontend.diseno;

import backend.RegistroFacturas;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// Pantalla de configuración de la empresa.
class PanelConfiguracion extends JPanel {
    private final RegistroFacturas registroFacturas;
    private final JTextField campoNombreEmpresa = new JTextField(30);
    private final JTextField campoDireccionEmpresa = new JTextField(30);
    private final JTextField campoRncEmpresa = new JTextField(16);
    private final JTextField campoPorcentajeItbis = new JTextField(8);
    private final JLabel mensajeEstadoConfiguracion = new JLabel();

    // Constructor de la pantalla de configuración.
    PanelConfiguracion(RegistroFacturas registroFacturas) {
        super(new BorderLayout());
        this.registroFacturas = registroFacturas;

        setBackground(new Color(247, 244, 236));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel contenidoConfiguracion = new JPanel();
        contenidoConfiguracion.setLayout(new BoxLayout(contenidoConfiguracion, BoxLayout.Y_AXIS));
        contenidoConfiguracion.setOpaque(false);

        // Título principal.
        JLabel titulo = new JLabel("Configuración");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(35, 59, 53));
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        contenidoConfiguracion.add(titulo);
        contenidoConfiguracion.add(Box.createVerticalStrut(20));

        // Datos de la empresa.
        contenidoConfiguracion.add(new TituloApartado("Datos de la empresa"));
        contenidoConfiguracion.add(crearFilaCampo("Nombre:", campoNombreEmpresa));
        contenidoConfiguracion.add(crearFilaCampo("Dirección:", campoDireccionEmpresa));
        contenidoConfiguracion.add(crearFilaCampo("RNC:", campoRncEmpresa));
        contenidoConfiguracion.add(Box.createVerticalStrut(18));

        // Configuración del ITBIS.
        contenidoConfiguracion.add(new TituloApartado("Facturación"));
        contenidoConfiguracion.add(crearFilaCampo("ITBIS fijo (%):", campoPorcentajeItbis));

        // Botón para guardar la configuración.
        JPanel panelBotonesConfiguracion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotonesConfiguracion.setOpaque(false);
        panelBotonesConfiguracion.setAlignmentX(LEFT_ALIGNMENT);

        JButton botonGuardarConfiguracion = new JButton("Guardar configuración");
        botonGuardarConfiguracion.setBackground(new Color(35, 59, 53));
        botonGuardarConfiguracion.setForeground(Color.WHITE);
        botonGuardarConfiguracion.setFocusPainted(false);
        botonGuardarConfiguracion.setBorderPainted(false);
        botonGuardarConfiguracion.setPreferredSize(new Dimension(200, 35));

        botonGuardarConfiguracion.addActionListener(eventoGuardar -> guardarConfiguracion());
        mensajeEstadoConfiguracion.setForeground(new Color(22, 163, 74));

        panelBotonesConfiguracion.add(botonGuardarConfiguracion);
        panelBotonesConfiguracion.add(mensajeEstadoConfiguracion);
        contenidoConfiguracion.add(panelBotonesConfiguracion);
        add(contenidoConfiguracion, BorderLayout.NORTH);

        cargarConfiguracionGuardada();

        // Borra la confirmación cuando se modifica un campo.
        DocumentListener detectarEdicionConfiguracion = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent eventoDeEdicion) {
                mensajeEstadoConfiguracion.setText("");
            }

            @Override
            public void removeUpdate(DocumentEvent eventoDeEdicion) {
                mensajeEstadoConfiguracion.setText("");
            }

            @Override
            public void changedUpdate(DocumentEvent eventoDeEdicion) {
                mensajeEstadoConfiguracion.setText("");
            }
        };

        for (JTextField campoEditable : new JTextField[]{
                campoNombreEmpresa, campoDireccionEmpresa,
                campoRncEmpresa, campoPorcentajeItbis}) {
            campoEditable.getDocument().addDocumentListener(detectarEdicionConfiguracion);
        }
    }

    // Organiza las etiquetas y los campos.
    private JPanel crearFilaCampo(String textoEtiqueta, JTextField campoEditable) {
        JPanel filaConfiguracion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaConfiguracion.setOpaque(false);
        filaConfiguracion.setAlignmentX(LEFT_ALIGNMENT);

        JLabel etiquetaDelCampo = new JLabel(textoEtiqueta);
        etiquetaDelCampo.setLabelFor(campoEditable);
        etiquetaDelCampo.setPreferredSize(new Dimension(120, 35));
        campoEditable.setPreferredSize(new Dimension(320, 35));

        filaConfiguracion.add(etiquetaDelCampo);
        filaConfiguracion.add(campoEditable);
        return filaConfiguracion;
    }

    // Carga los datos guardados.
    private void cargarConfiguracionGuardada() {
        RegistroFacturas.Configuracion configuracionGuardada = registroFacturas.configuracion();
        campoNombreEmpresa.setText(configuracionGuardada.empresa());
        campoDireccionEmpresa.setText(configuracionGuardada.direccion());
        campoRncEmpresa.setText(configuracionGuardada.rnc());
        campoPorcentajeItbis.setText(configuracionGuardada.porcentajeItbis().stripTrailingZeros().toPlainString());
    }

    // Guarda la configuración.
    private void guardarConfiguracion() {
        try {
            registroFacturas.guardarConfiguracion(campoNombreEmpresa.getText(), campoDireccionEmpresa.getText(),
                    campoRncEmpresa.getText(), campoPorcentajeItbis.getText());
            cargarConfiguracionGuardada();
            mensajeEstadoConfiguracion.setText("Configuración guardada");

        } catch (IllegalArgumentException errorDeValidacion) {
            JOptionPane.showMessageDialog(this, errorDeValidacion.getMessage());

        } catch (IOException errorAlGuardar) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la configuración: " + errorAlGuardar.getMessage());
        }
    }
}
