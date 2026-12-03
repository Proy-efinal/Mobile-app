package basededatos;

import backend.TipoFactura;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

// Guarda y lee el registro en MySQL (base libreria) en lugar del archivo local.
// Mantiene el mismo contrato que ArchivoRegistro: leer() y guardar() intercambian un Properties.
public class RegistroMySQL extends ArchivoRegistro {
    private static final String URL = System.getenv().getOrDefault("LIBRERIA_DB_URL",
            "jdbc:mysql://127.0.0.1:3306/libreria?useUnicode=true&characterEncoding=UTF-8");
    private static final String USUARIO = System.getenv().getOrDefault("LIBRERIA_DB_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("LIBRERIA_DB_PASS", "");
    private static final Set<String> FORMAS_DE_PAGO = Set.of("EFECTIVO", "TARJETA", "TRANSFERENCIA", "CHEQUE");

    public RegistroMySQL() {
        super(null); // no usa archivo
    }

    // ---------------------------------------------------------------- LEER

    // Convierte las tablas en el mismo Properties que antes se leía del archivo.
    @Override
    public Properties leer() throws IOException {
        Properties datos = new Properties();
        try (Connection conexion = conectar()) {
            leerConfiguracion(conexion, datos);
            leerClientes(conexion, datos);
            leerInventario(conexion, datos);
            leerFacturas(conexion, datos);
        } catch (SQLException error) {
            throw new IOException("No se pudo leer de MySQL: " + error.getMessage(), error);
        }
        return datos;
    }

    private static void leerConfiguracion(Connection conexion, Properties datos) throws SQLException {
        try (Statement consulta = conexion.createStatement();
             ResultSet filas = consulta.executeQuery("SELECT clave, valor FROM configuracion")) {
            while (filas.next()) {
                datos.setProperty(filas.getString("clave"), filas.getString("valor"));
            }
        }
    }

    // Los clientes solo se leen si la app ya guardó su lista; si no, quedan los clientes de ejemplo.
    private static void leerClientes(Connection conexion, Properties datos) throws SQLException {
        if (!datos.containsKey("clientes.cantidad")) {
            return;
        }
        int posicion = 0;
        try (Statement consulta = conexion.createStatement();
             ResultSet filas = consulta.executeQuery("SELECT nombre, telefono, documento, nota FROM clientes "
                     + "WHERE documento IS NOT NULL ORDER BY id_cliente")) {
            while (filas.next()) {
                String prefijo = "clientes." + posicion++ + ".";
                datos.setProperty(prefijo + "nombre", filas.getString("nombre"));
                datos.setProperty(prefijo + "telefono", texto(filas.getString("telefono")));
                datos.setProperty(prefijo + "documento", filas.getString("documento"));
                datos.setProperty(prefijo + "nota", texto(filas.getString("nota")));
            }
        }
        datos.setProperty("clientes.cantidad", Integer.toString(posicion));
    }

    private static void leerInventario(Connection conexion, Properties datos) throws SQLException {
        try (Statement consulta = conexion.createStatement();
             ResultSet filas = consulta.executeQuery("SELECT codigo, titulo, precio, stock, eliminado FROM inventario "
                     + "WHERE codigo REGEXP '^[1-9][0-9]{3}$'")) {
            while (filas.next()) {
                String prefijo = "inventario." + filas.getString("codigo") + ".";
                if (filas.getBoolean("eliminado")) {
                    datos.setProperty(prefijo + "eliminado", "true");
                } else {
                    datos.setProperty(prefijo + "nombre", filas.getString("titulo"));
                    datos.setProperty(prefijo + "precio", filas.getBigDecimal("precio").toPlainString());
                    datos.setProperty(prefijo + "existencia", Integer.toString(filas.getInt("stock")));
                }
            }
        }
    }

    private static void leerFacturas(Connection conexion, Properties datos) throws SQLException {
        Map<TipoFactura, Set<Integer>> numerosPorTipo = new EnumMap<>(TipoFactura.class);
        try (Statement consulta = conexion.createStatement();
             ResultSet facturas = consulta.executeQuery("SELECT id_historial, ncf, fecha, descuento_pct, tasa_itbis, "
                     + "subtotal, descuento_monto, itbis_total, total, balance_pendiente, "
                     + "cliente_nombre, cliente_telefono, cliente_documento, cliente_nota "
                     + "FROM historial WHERE tipo = 'FACTURA' AND ncf IS NOT NULL ORDER BY ncf");
             PreparedStatement detalle = conexion.prepareStatement("SELECT codigo, nombre_articulo, unidades, "
                     + "itbis, precio_unitario FROM detalle_factura WHERE id_historial = ? ORDER BY id_detalle");
             PreparedStatement pagos = conexion.prepareStatement(
                     "SELECT metodo, monto FROM pago_factura WHERE id_historial = ? ORDER BY id_pago")) {
            while (facturas.next()) {
                String ncf = facturas.getString("ncf");
                TipoFactura tipo = tipoDelNcf(ncf);
                if (tipo == null || !ncf.substring(3).matches("[0-9]{8}")) {
                    continue; // comprobante que esta app no maneja
                }
                int numero = Integer.parseInt(ncf.substring(3));
                numerosPorTipo.computeIfAbsent(tipo, t -> new HashSet<>()).add(numero);
                String prefijo = tipo.name() + "." + numero + ".";
                datos.setProperty(prefijo + "fecha", facturas.getTimestamp("fecha").toLocalDateTime().toString());
                datos.setProperty(prefijo + "descuento", facturas.getBigDecimal("descuento_pct").toPlainString());
                datos.setProperty(prefijo + "itbis", facturas.getBigDecimal("tasa_itbis").toPlainString());
                datos.setProperty(prefijo + "subtotal", facturas.getBigDecimal("subtotal").toPlainString());
                datos.setProperty(prefijo + "montoDescuento", facturas.getBigDecimal("descuento_monto").toPlainString());
                datos.setProperty(prefijo + "montoItbis", facturas.getBigDecimal("itbis_total").toPlainString());
                datos.setProperty(prefijo + "total", facturas.getBigDecimal("total").toPlainString());
                datos.setProperty(prefijo + "pendiente", facturas.getBigDecimal("balance_pendiente").toPlainString());
                if (facturas.getString("cliente_nombre") != null) {
                    datos.setProperty(prefijo + "cliente.nombre", facturas.getString("cliente_nombre"));
                    datos.setProperty(prefijo + "cliente.telefono", texto(facturas.getString("cliente_telefono")));
                    datos.setProperty(prefijo + "cliente.documento", texto(facturas.getString("cliente_documento")));
                    datos.setProperty(prefijo + "cliente.nota", texto(facturas.getString("cliente_nota")));
                }

                detalle.setLong(1, facturas.getLong("id_historial"));
                int posicion = 0;
                try (ResultSet filas = detalle.executeQuery()) {
                    while (filas.next()) {
                        String fila = prefijo + "articulo." + posicion++ + ".";
                        datos.setProperty(fila + "codigo", texto(filas.getString("codigo")));
                        datos.setProperty(fila + "nombre", filas.getString("nombre_articulo"));
                        datos.setProperty(fila + "unidades", Integer.toString(filas.getInt("unidades")));
                        datos.setProperty(fila + "itbis", filas.getBigDecimal("itbis").toPlainString());
                        datos.setProperty(fila + "precio", filas.getBigDecimal("precio_unitario").toPlainString());
                    }
                }
                datos.setProperty(prefijo + "articulos", Integer.toString(posicion));

                pagos.setLong(1, facturas.getLong("id_historial"));
                posicion = 0;
                try (ResultSet filas = pagos.executeQuery()) {
                    while (filas.next()) {
                        String fila = prefijo + "pago." + posicion++ + ".";
                        datos.setProperty(fila + "metodo", filas.getString("metodo"));
                        datos.setProperty(fila + "monto", filas.getBigDecimal("monto").toPlainString());
                    }
                }
                datos.setProperty(prefijo + "pagos", Integer.toString(posicion));
            }
        }
        // La app numera sin saltos (1, 2, 3...): la cantidad es el último número consecutivo desde 1.
        for (TipoFactura tipo : TipoFactura.values()) {
            Set<Integer> numeros = numerosPorTipo.getOrDefault(tipo, Set.of());
            int cantidad = 0;
            while (numeros.contains(cantidad + 1)) {
                cantidad++;
            }
            datos.setProperty(tipo.name() + ".cantidad", Integer.toString(cantidad));
        }
    }

    // --------------------------------------------------------------- GUARDAR

    // Escribe todo en una sola transacción: o se guarda completo o no se guarda nada.
    @Override
    public void guardar(Properties datos) throws IOException {
        try (Connection conexion = conectar()) {
            conexion.setAutoCommit(false);
            try {
                guardarConfiguracion(conexion, datos);
                guardarClientes(conexion, datos);
                guardarInventario(conexion, datos);
                guardarFacturas(conexion, datos);
                conexion.commit();
            } catch (SQLException | RuntimeException error) {
                conexion.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new IOException("No se pudo guardar en MySQL: " + error.getMessage(), error);
        }
    }

    private static void guardarConfiguracion(Connection conexion, Properties datos) throws SQLException {
        try (PreparedStatement guardar = conexion.prepareStatement("REPLACE INTO configuracion(clave, valor) VALUES (?, ?)")) {
            for (String clave : datos.stringPropertyNames()) {
                if (clave.startsWith("config.") || clave.equals("clientes.cantidad")) {
                    guardar.setString(1, clave);
                    guardar.setString(2, datos.getProperty(clave));
                    guardar.executeUpdate();
                }
            }
        }
    }

    // Actualiza por documento (sin borrar y recrear) para no perder el vínculo con las facturas.
    private static void guardarClientes(Connection conexion, Properties datos) throws SQLException {
        if (!datos.containsKey("clientes.cantidad")) {
            return;
        }
        int cantidad = Integer.parseInt(datos.getProperty("clientes.cantidad"));
        List<String> documentos = new ArrayList<>();
        try (PreparedStatement guardar = conexion.prepareStatement("INSERT INTO clientes(nombre, documento, telefono, nota) "
                + "VALUES (?, ?, ?, ?) AS nuevo ON DUPLICATE KEY UPDATE nombre = nuevo.nombre, "
                + "telefono = nuevo.telefono, nota = nuevo.nota")) {
            for (int posicion = 0; posicion < cantidad; posicion++) {
                String prefijo = "clientes." + posicion + ".";
                guardar.setString(1, datos.getProperty(prefijo + "nombre"));
                guardar.setString(2, datos.getProperty(prefijo + "documento"));
                guardar.setString(3, datos.getProperty(prefijo + "telefono"));
                guardar.setString(4, datos.getProperty(prefijo + "nota"));
                guardar.executeUpdate();
                documentos.add(datos.getProperty(prefijo + "documento"));
            }
        }
        String sql = "DELETE FROM clientes WHERE documento IS NOT NULL";
        if (!documentos.isEmpty()) {
            sql += " AND documento NOT IN (" + "?,".repeat(documentos.size() - 1) + "?)";
        }
        try (PreparedStatement borrar = conexion.prepareStatement(sql)) {
            for (int posicion = 0; posicion < documentos.size(); posicion++) {
                borrar.setString(posicion + 1, documentos.get(posicion));
            }
            borrar.executeUpdate();
        }
    }

    private static void guardarInventario(Connection conexion, Properties datos) throws SQLException {
        Set<String> codigos = new TreeSet<>();
        for (String clave : datos.stringPropertyNames()) {
            if (clave.startsWith("inventario.")) {
                codigos.add(clave.split("\\.")[1]);
            }
        }
        try (PreparedStatement eliminar = conexion.prepareStatement("INSERT INTO inventario(codigo, titulo, eliminado) "
                + "VALUES (?, 'Artículo eliminado', 1) ON DUPLICATE KEY UPDATE eliminado = 1");
             PreparedStatement guardar = conexion.prepareStatement("INSERT INTO inventario(codigo, titulo, precio, stock, "
                     + "eliminado) VALUES (?, ?, ?, ?, 0) AS nuevo ON DUPLICATE KEY UPDATE titulo = nuevo.titulo, "
                     + "precio = nuevo.precio, stock = nuevo.stock, eliminado = 0")) {
            for (String codigo : codigos) {
                String prefijo = "inventario." + codigo + ".";
                if (datos.containsKey(prefijo + "eliminado")) {
                    eliminar.setString(1, codigo);
                    eliminar.executeUpdate();
                } else {
                    guardar.setString(1, codigo);
                    guardar.setString(2, datos.getProperty(prefijo + "nombre"));
                    guardar.setBigDecimal(3, new BigDecimal(datos.getProperty(prefijo + "precio")));
                    guardar.setInt(4, Integer.parseInt(datos.getProperty(prefijo + "existencia")));
                    guardar.executeUpdate();
                }
            }
        }
    }

    private static void guardarFacturas(Connection conexion, Properties datos) throws SQLException {
        Long idUsuario = buscarId(conexion, "SELECT id_usuario FROM usuario WHERE username = 'sistema'", null);
        if (idUsuario == null) {
            throw new SQLException("Falta el usuario 'sistema'. Ejecuta primero extra.sql.");
        }
        for (TipoFactura tipo : TipoFactura.values()) {
            int cantidad = Integer.parseInt(datos.getProperty(tipo.name() + ".cantidad", "0"));
            for (int numero = 1; numero <= cantidad; numero++) {
                guardarFactura(conexion, datos, tipo, numero, idUsuario);
            }
        }
    }

    // Guarda una factura en historial, y sus artículos y pagos en las tablas de detalle.
    private static void guardarFactura(Connection conexion, Properties datos, TipoFactura tipo, int numero,
                                       long idUsuario) throws SQLException {
        String prefijo = tipo.name() + "." + numero + ".";
        String ncf = tipo.ncf(numero);
        int filasDeArticulos = Integer.parseInt(datos.getProperty(prefijo + "articulos", "0"));
        int filasDePagos = Integer.parseInt(datos.getProperty(prefijo + "pagos", "0"));

        // Los totales ya vienen calculados por Factura (RegistroFacturas.escribirFactura): aquí solo se copian.
        BigDecimal subtotal = new BigDecimal(datos.getProperty(prefijo + "subtotal"));
        BigDecimal porcentajeDescuento = new BigDecimal(datos.getProperty(prefijo + "descuento"));
        BigDecimal tasaItbis = new BigDecimal(datos.getProperty(prefijo + "itbis", "18"));
        BigDecimal descuento = new BigDecimal(datos.getProperty(prefijo + "montoDescuento"));
        BigDecimal itbis = new BigDecimal(datos.getProperty(prefijo + "montoItbis"));
        BigDecimal total = new BigDecimal(datos.getProperty(prefijo + "total"));
        BigDecimal pendiente = new BigDecimal(datos.getProperty(prefijo + "pendiente"));
        BigDecimal pagado = BigDecimal.ZERO;
        for (int fila = 0; fila < filasDePagos; fila++) {
            pagado = pagado.add(new BigDecimal(datos.getProperty(prefijo + "pago." + fila + ".monto")));
        }
        String primerMetodo = filasDePagos == 0 ? "" : datos.getProperty(prefijo + "pago.0.metodo").toUpperCase();
        String documentoCliente = datos.getProperty(prefijo + "cliente.documento");

        String[] columnas = {"tipo", "id_usuario", "id_cliente", "descripcion", "fecha", "numero_factura",
            "tipo_comprobante", "ncf", "subtotal", "descuento_pct", "descuento_monto", "itbis_total", "total",
            "forma_pago", "monto_pagado", "balance_pendiente", "tasa_itbis", "cliente_nombre", "cliente_telefono",
            "cliente_documento", "cliente_nota"};
        Object[] valores = {"FACTURA", idUsuario,
            documentoCliente == null ? null : buscarId(conexion, "SELECT id_cliente FROM clientes WHERE documento = ?", documentoCliente),
            "Factura " + ncf, Timestamp.valueOf(LocalDateTime.parse(datos.getProperty(prefijo + "fecha"))), ncf,
            ncf.substring(0, 3), ncf, subtotal, porcentajeDescuento, descuento, itbis, total,
            FORMAS_DE_PAGO.contains(primerMetodo) ? primerMetodo : null, pagado.min(total), pendiente, // sin la devuelta
            tasaItbis, datos.getProperty(prefijo + "cliente.nombre"), datos.getProperty(prefijo + "cliente.telefono"),
            documentoCliente, datos.getProperty(prefijo + "cliente.nota")};

        Long idHistorial = buscarId(conexion, "SELECT id_historial FROM historial WHERE ncf = ?", ncf);
        if (idHistorial == null) {
            String sql = "INSERT INTO historial(" + String.join(",", columnas) + ") VALUES (" + "?,".repeat(columnas.length - 1) + "?)";
            try (PreparedStatement insertar = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                asignar(insertar, valores);
                insertar.executeUpdate();
                try (ResultSet clave = insertar.getGeneratedKeys()) {
                    clave.next();
                    idHistorial = clave.getLong(1);
                }
            }
        } else {
            String sql = "UPDATE historial SET " + String.join("=?,", columnas) + "=? WHERE id_historial = ?";
            try (PreparedStatement actualizar = conexion.prepareStatement(sql)) {
                asignar(actualizar, valores);
                actualizar.setLong(columnas.length + 1, idHistorial);
                actualizar.executeUpdate();
            }
        }

        ejecutar(conexion, "DELETE FROM detalle_factura WHERE id_historial = ?", idHistorial);
        ejecutar(conexion, "DELETE FROM pago_factura WHERE id_historial = ?", idHistorial);
        try (PreparedStatement articulo = conexion.prepareStatement("INSERT INTO detalle_factura(id_historial, "
                + "id_inventario, codigo, nombre_articulo, unidades, precio_unitario, itbis) VALUES (?,?,?,?,?,?,?)")) {
            for (int fila = 0; fila < filasDeArticulos; fila++) {
                String f = prefijo + "articulo." + fila + ".";
                String codigo = datos.getProperty(f + "codigo");
                articulo.setLong(1, idHistorial);
                articulo.setObject(2, buscarId(conexion, "SELECT id_inventario FROM inventario WHERE codigo = ?", codigo));
                articulo.setString(3, codigo);
                articulo.setString(4, datos.getProperty(f + "nombre"));
                articulo.setInt(5, Integer.parseInt(datos.getProperty(f + "unidades")));
                articulo.setBigDecimal(6, new BigDecimal(datos.getProperty(f + "precio")));
                articulo.setBigDecimal(7, new BigDecimal(datos.getProperty(f + "itbis")));
                articulo.executeUpdate();
            }
        }
        try (PreparedStatement pago = conexion.prepareStatement(
                "INSERT INTO pago_factura(id_historial, metodo, monto) VALUES (?,?,?)")) {
            for (int fila = 0; fila < filasDePagos; fila++) {
                String f = prefijo + "pago." + fila + ".";
                pago.setLong(1, idHistorial);
                pago.setString(2, datos.getProperty(f + "metodo"));
                pago.setBigDecimal(3, new BigDecimal(datos.getProperty(f + "monto")));
                pago.executeUpdate();
            }
        }
    }

    // --------------------------------------------------------------- AYUDAS

    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static TipoFactura tipoDelNcf(String ncf) {
        for (TipoFactura tipo : TipoFactura.values()) {
            if (ncf.startsWith(tipo.ncf(0).substring(0, 3))) {
                return tipo;
            }
        }
        return null;
    }

    private static void asignar(PreparedStatement consulta, Object[] valores) throws SQLException {
        for (int posicion = 0; posicion < valores.length; posicion++) {
            consulta.setObject(posicion + 1, valores[posicion]);
        }
    }

    // Devuelve el primer número de la consulta, o null si no hay resultado.
    private static Long buscarId(Connection conexion, String sql, String parametro) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            if (parametro != null) {
                consulta.setString(1, parametro);
            }
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next() ? resultado.getLong(1) : null;
            }
        }
    }

    private static void ejecutar(Connection conexion, String sql, long id) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setLong(1, id);
            consulta.executeUpdate();
        }
    }
}
