package frontend.diseno;

import backend.Factura;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JPanel;

// En Facturación, reúne los pagos a la izquierda y los totales a la derecha.
class PanelCierre extends JPanel {

    // En el cierre, coloca los dos paneles y hace que los totales se refresquen al
    // cambiar artículos o pagos.
    PanelCierre(Factura facturaActual, PanelArticulos panelArticulos, Runnable accionAlCambiarFactura) {
        super(new GridLayout(1, 2, 15, 0));

        PanelPagos panelPagos = new PanelPagos(facturaActual);
        add(panelPagos);

        PanelTotales panelTotales = new PanelTotales(facturaActual, accionAlCambiarFactura);
        add(panelTotales);

        // Adapta los paneles al tamaño disponible.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                GridLayout diseño = (GridLayout) getLayout();

                diseño.setRows(getWidth() < 700 ? 2 : 1);
                diseño.setColumns(getWidth() < 700 ? 1 : 2);

                revalidate();
            }
        });

        panelArticulos.definirAccionAlCambiarArticulos(panelTotales::actualizarImportesDeFactura);
        panelPagos.definirAccionAlCambiarPagos(panelTotales::actualizarImportesDeFactura);
    }
}
