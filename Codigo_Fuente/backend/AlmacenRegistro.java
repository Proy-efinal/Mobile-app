package backend;

import java.io.IOException;
import java.util.Properties;

// Contrato de cualquier almacenamiento (archivo, MySQL...): RegistroFacturas solo conoce estos dos métodos.
public interface AlmacenRegistro {
    // Devuelve todo lo guardado como pares clave=valor.
    Properties leer() throws IOException;

    // Guarda todo lo recibido; si falla lanza IOException y no debe quedar nada a medias.
    void guardar(Properties datosDelRegistro) throws IOException;
}
