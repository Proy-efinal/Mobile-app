package frontend.diseno;

import backend.RegistroFacturas;
import basededatos.Cliente;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

class PanelClientes extends JPanel {

    private final RegistroFacturas registroFacturas;
    private final JTextField campoBusquedaClientes = new JTextField(20);

    // Modelo de la tabla de clientes.
    private final DefaultTableModel modeloTablaClientes = new DefaultTableModel(
            new String[]{"Nombre", "Teléfono", "RNC o cédula", "Nota"}, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tablaClientes = new JTable(modeloTablaClientes);
    private final TableRowSorter<DefaultTableModel> filtroTablaClientes =
            new TableRowSorter<>(modeloTablaClientes);

    private List<Cliente> clientesEnCatalogo = List.of();

    // Constructor de la pantalla de clientes.
    PanelClientes(RegistroFacturas registroFacturas) {
        super(new BorderLayout(0, 15));
        this.registroFacturas = registroFacturas;

        setBackground(new Color(247, 244, 236));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Encabezado de clientes.
        JPanel encabezado = new JPanel(new BorderLayout(0, 15));
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Clientes");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(35, 59, 53));
        encabezado.add(titulo, BorderLayout.NORTH);

        // Buscador y botón para agregar clientes.
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.setOpaque(false);

        JLabel etiquetaBuscar = new JLabel("Buscar:");
        etiquetaBuscar.setLabelFor(campoBusquedaClientes);
        campoBusquedaClientes.setPreferredSize(new Dimension(230, 35));

        JButton botonAgregar = new JButton("Agregar cliente");
        botonAgregar.setBackground(new Color(35, 59, 53));
        botonAgregar.setForeground(Color.WHITE);
        botonAgregar.setFocusPainted(false);
        botonAgregar.setBorderPainted(false);
        botonAgregar.setPreferredSize(new Dimension(160, 35));
        botonAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        controles.add(etiquetaBuscar);
        controles.add(campoBusquedaClientes);
        controles.add(botonAgregar);

        encabezado.add(controles, BorderLayout.SOUTH);
        add(encabezado, BorderLayout.NORTH);

        // Diseño de la tabla.
        tablaClientes.setRowSorter(filtroTablaClientes);
        tablaClientes.setRowHeight(30);
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaClientes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaClientes.getTableHeader().setBackground(new Color(35, 59, 53));
        tablaClientes.getTableHeader().setForeground(Color.WHITE);
        tablaClientes.setSelectionBackground(new Color(141, 169, 154));
        tablaClientes.setSelectionForeground(new Color(20, 36, 60));
        tablaClientes.setFillsViewportHeight(true);
        tablaClientes.setPreferredScrollableViewportSize(new Dimension(650, 180));

        JScrollPane desplazamiento = new JScrollPane(tablaClientes);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(	227, 222, 210)));
        add(desplazamiento, BorderLayout.CENTER);

        // Actualiza la búsqueda al escribir o borrar.
        campoBusquedaClientes.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarClientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarClientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarClientes();
            }
        });

        // Abre el formulario para agregar clientes.
        botonAgregar.addActionListener(e -> abrirFichaCliente(null));

        // Permite editar un cliente al seleccionarlo.
        tablaClientes.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaClientes.rowAtPoint(e.getPoint());

                if (fila >= 0 && e.getButton() == MouseEvent.BUTTON1) {
                    int filaReal = tablaClientes.convertRowIndexToModel(fila);
                    abrirFichaCliente(clientesEnCatalogo.get(filaReal));
                }
            }
        });

        actualizar();
    }

    // Busca clientes por nombre, teléfono, RNC o cédula.
    private void filtrarClientes() {
        String texto = campoBusquedaClientes.getText().trim();

        filtroTablaClientes.setRowFilter(texto.isEmpty() ? null
                : RowFilter.regexFilter("(?iu)" + Pattern.quote(texto), 0, 1, 2));
    }

    // Abre el formulario para agregar o editar clientes.
    private void abrirFichaCliente(Cliente clienteSeleccionado) {
        new FormularioCliente(this, registroFacturas, clienteSeleccionado,
                clienteGuardado -> actualizar(), this::actualizar).setVisible(true);
    }

    // Actualiza los clientes de la tabla.
    void actualizar() {
        clientesEnCatalogo = List.copyOf(registroFacturas.clientes());
        modeloTablaClientes.setRowCount(0);

        for (Cliente cliente : clientesEnCatalogo) {
            modeloTablaClientes.addRow(new Object[]{
                cliente.nombre(),
                cliente.telefono(),
                cliente.documento(),
                cliente.nota()
            });
        }
    }
}