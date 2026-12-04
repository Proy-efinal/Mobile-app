package frontend.diseno;

import backend.RegistroFacturas;
import basededatos.CatalogoClientesYArticulos;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

class PanelInventario extends JPanel {

    private final RegistroFacturas registroFacturas;
    private final JTextField campoBusquedaArticulos = new JTextField(20);

    // Modelo de la tabla de inventario.
    private final DefaultTableModel modeloTablaArticulos = new DefaultTableModel(
            new String[]{"Código", "Nombre del artículo", "Precio", "Existencia"}, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tablaArticulos = new JTable(modeloTablaArticulos);
    private final TableRowSorter<DefaultTableModel> filtroTablaArticulos =
            new TableRowSorter<>(modeloTablaArticulos);

    // Constructor de la pantalla de inventario.
    PanelInventario(RegistroFacturas registroFacturas) {
        super(new BorderLayout(0, 15));
        this.registroFacturas = registroFacturas;

        setBackground(new Color(247, 244, 236));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Encabezado de inventario.
        JPanel encabezado = new JPanel(new BorderLayout(0, 15));
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Inventario");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(35, 59, 53));
        encabezado.add(titulo, BorderLayout.NORTH);

        // Buscador y botón para agregar artículos.
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.setOpaque(false);

        JLabel etiquetaBuscar = new JLabel("Buscar:");
        etiquetaBuscar.setLabelFor(campoBusquedaArticulos);
        campoBusquedaArticulos.setPreferredSize(new Dimension(230, 35));

        JButton botonAgregar = new JButton("Agregar artículo");
        botonAgregar.setBackground(new Color(35, 59, 53));
        botonAgregar.setForeground(Color.WHITE);
        botonAgregar.setFocusPainted(false);
        botonAgregar.setBorderPainted(false);
        botonAgregar.setPreferredSize(new Dimension(160, 35));
        botonAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        controles.add(etiquetaBuscar);
        controles.add(campoBusquedaArticulos);
        controles.add(botonAgregar);

        encabezado.add(controles, BorderLayout.SOUTH);
        add(encabezado, BorderLayout.NORTH);

        // Diseño de la tabla.
        tablaArticulos.setRowSorter(filtroTablaArticulos);
        tablaArticulos.setRowHeight(30);
        tablaArticulos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaArticulos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaArticulos.getTableHeader().setBackground(new Color(35, 59, 53));
        tablaArticulos.getTableHeader().setForeground(Color.WHITE);
        tablaArticulos.setSelectionBackground(new Color(141, 169, 154));
        tablaArticulos.setSelectionForeground(new Color(20, 36, 60));
        tablaArticulos.setFillsViewportHeight(true);
        tablaArticulos.setPreferredScrollableViewportSize(new Dimension(650, 180));

        JScrollPane desplazamiento = new JScrollPane(tablaArticulos);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(227, 222, 210)));
        add(desplazamiento, BorderLayout.CENTER);

        // Actualiza la búsqueda al escribir o borrar.
        campoBusquedaArticulos.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarArticulos();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarArticulos();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarArticulos();
            }
        });

        // Abre el formulario para agregar artículos.
        botonAgregar.addActionListener(e -> abrirFichaArticulo(null));

        // Permite editar un artículo al seleccionarlo.
        tablaArticulos.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaArticulos.rowAtPoint(e.getPoint());

                if (fila >= 0 && e.getButton() == MouseEvent.BUTTON1) {
                    int filaReal = tablaArticulos.convertRowIndexToModel(fila);
                    String codigo = (String) modeloTablaArticulos.getValueAt(filaReal, 0);
                    abrirFichaArticulo(codigo);
                }
            }
        });

        actualizar();
    }

    // Busca artículos por código o nombre.
    private void filtrarArticulos() {
        String texto = campoBusquedaArticulos.getText().trim();

        filtroTablaArticulos.setRowFilter(texto.isEmpty() ? null
                : RowFilter.regexFilter("(?iu)" + Pattern.quote(texto), 0, 1));
    }

    // Abre el formulario para agregar o editar.
    private void abrirFichaArticulo(String codigoArticulo) {
        try {
            new FormularioArticulo(this, registroFacturas,
                    codigoArticulo, this::actualizar).setVisible(true);

        } catch (IllegalStateException error) {
            JOptionPane.showMessageDialog(this, error.getMessage());
        }
    }

    // Actualiza los artículos de la tabla.
    void actualizar() {
        modeloTablaArticulos.setRowCount(0);

        for (String codigo : registroFacturas.codigosInventario()) {
            CatalogoClientesYArticulos.Articulo articulo =
                    registroFacturas.articulo(codigo);

            modeloTablaArticulos.addRow(new Object[]{
                codigo,
                articulo.nombre(),
                Dinero.formatearPesosDominicanos(articulo.precio()),
                articulo.existencia()
            });
        }
    }
}
