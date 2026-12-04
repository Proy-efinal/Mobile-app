package backend;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Base común de los comprobantes: guarda la fecha de emisión y obliga a cada tipo a calcular su total.
public abstract class Comprobante {
    private final LocalDateTime fechaYHoraEmision;

    protected Comprobante(LocalDateTime fechaYHoraEmision) {
        this.fechaYHoraEmision = fechaYHoraEmision;
    }

    // Encabezado: devuelve la fecha y hora que tendrá el comprobante.
    public LocalDateTime fecha() {
        return fechaYHoraEmision;
    }

    // Cada comprobante define cómo se calcula su total (las clases hijas lo implementan).
    public abstract BigDecimal total();
}
