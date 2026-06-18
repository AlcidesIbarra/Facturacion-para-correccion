package DAO;

import Controlador.Alerta;
import Controlador.ControladorAdministracion;
import Modelos.ItemSeleccionable;
import Modelos.Producto;
import configuracion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author ALCIDES
 */
import java.sql.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.Book;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import static java.awt.print.Printable.NO_SUCH_PAGE;
import static java.awt.print.Printable.PAGE_EXISTS;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaPrintableArea;
import javax.print.attribute.standard.OrientationRequested;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.DataFormatter;

public class DaoProducto {

    // Definimos colores para reutilizar
    private final Color COLOR_EXITO = new Color(40, 167, 69);
    private final Color COLOR_ERROR = new Color(220, 53, 69);

public boolean agregarProducto(Producto pro, int verifAux, JTable tab, JLabel menj, JInternalFrame internal) {
    boolean resultado = false;
    
    System.out.println("--- DAO RECIBE H2 ---");
    System.out.println("Modo (verifAux): " + verifAux);
    System.out.println("Producto a procesar en H2: ID=" + (pro != null ? pro.getId() : "NULL") + " | COD=" + (pro != null ? pro.getCodigoBarras() : "NULL"));

    // 1. Validaciones previas antes de tocar la base de datos H2
    if (pro == null) {
        System.err.println("❌ ERROR: El objeto Producto es NULL en agregarProducto.");
        if (menj != null) menj.setText("Error: Datos de producto nulos");
        return false;
    }

    // 2. Enrutamiento de la operación bajo entorno controlado try-catch
    try {
        if (verifAux == 1) {
            System.out.println("ℹ️ Ejecutando inserción (registrar) en H2...");
            resultado = registrar(pro, internal);
        } else if (verifAux == 2 || verifAux == 4) {
            System.out.println("ℹ️ Ejecutando modificación (modificar) en H2...");
            resultado = modificar(pro, internal);
        } else {
            System.err.println("⚠️ ERROR: Modo verifAux no reconocido para H2: " + verifAux);
            resultado = false;
        }
        
        // Si el método devuelve false sin lanzar excepción, lo notificamos como error lógico
        if (!resultado) {
            System.err.println("❌ ERROR: El método de persistencia (registrar/modificar) retornó FALSE. Revisa restricciones numéricas, claves foráneas de RUBRO/PROVEEDOR o duplicados de código de barras.");
        }

    } catch (Exception e) {
        System.err.println("💥 EXCEPCIÓN DETECTADA EN OPERACIÓN H2 💥");
        System.err.println("Mensaje de error: " + e.getMessage());
        System.err.println("Clase del error: " + e.getClass().getName());
        e.printStackTrace(); // Muestra la línea exacta del fallo en la consola de NetBeans
        resultado = false;
    }

    // 3. Sincronización de la interfaz gráfica tras la persistencia en H2
    if (resultado) {
        if (tab != null) {
            try {
                System.out.println("ℹ️ Actualizando JTable con el nuevo catálogo H2...");
                listarEnTabla(tab, internal);
            } catch (Exception eTab) {
                System.err.println("⚠️ Error al refrescar la tabla visual: " + eTab.getMessage());
            }
        }
        if (menj != null) {
            menj.setText("Operación exitosa en H2");
        }
    } else {
        if (menj != null) {
            menj.setText("Error en base de datos H2");
        }
    }

    return resultado;
}

 public Map<String, Object> obtenerOfertaVigente(String codigo) {
    Map<String, Object> oferta = null;
    // Agregamos o.id_oferta a la consulta para identificar combos grupales
    String sql = "SELECT o.id_oferta, o.tipo_oferta, o.valor_1, o.valor_2, o.nombre_oferta " +
                 "FROM ofertas o " +
                 "JOIN oferta_detalles od ON o.id_oferta = od.id_oferta " +
                 "WHERE od.codigo_barras = ? AND o.activo = 1 " +
                 "AND CURRENT_TIMESTAMP BETWEEN o.fecha_inicio AND o.fecha_fin" +
                 " LIMIT 1";

    Conexion objetoConexion = new Conexion();
    try (Connection con = objetoConexion.estableceConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setString(1, codigo);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            oferta = new HashMap<>();
            // Guardamos el ID para agrupar productos del mismo combo en la factura
            oferta.put("id", rs.getInt("id_oferta")); 
            oferta.put("tipo", rs.getString("tipo_oferta"));
            oferta.put("v1", rs.getDouble("valor_1"));
            oferta.put("v2", rs.getDouble("valor_2"));
            oferta.put("nombre", rs.getString("nombre_oferta"));
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener oferta vigente: " + e.getMessage());
    }
    return oferta;
}

public List<String> obtenerCodigosDelCombo(String codigoBarras) {
    List<String> codigos = new ArrayList<>();
    // Agregamos DISTINCT para evitar duplicados en la lista de integrantes
    String sql = "SELECT DISTINCT od2.codigo_barras FROM oferta_detalles od1 " +
                 "JOIN oferta_detalles od2 ON od1.id_oferta = od2.id_oferta " +
                 "WHERE od1.codigo_barras = ?";
    
    try (Connection con = new Conexion().estableceConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, codigoBarras);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) { 
            codigos.add(rs.getString("codigo_barras").trim()); 
        }
    } catch (Exception e) { 
        System.err.println("Error en obtenerCodigosDelCombo: " + e.getMessage()); 
    }
    return codigos;
}
public String obtenerNombrePorCodigo(String codigo) {
    String nombre = "Producto desconocido";
    String sql = "SELECT nombre FROM productos WHERE codigo_barras = ? LIMIT 1";
    
    Conexion objetoConexion = new Conexion();
    try (Connection con = objetoConexion.estableceConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setString(1, codigo);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            nombre = rs.getString("nombre");
        }
    } catch (Exception e) {
        System.err.println("Error al obtener nombre por código: " + e.getMessage());
    }
    return nombre;
}

    
    public void guardarOfertaMasiva(String tipo, String nom, double v1, double v2, List<String> productos, String fIn, String fFi) {
    Conexion objetoConexion = new Conexion();
    Connection con = objetoConexion.estableceConexion();
    String sqlO = "INSERT INTO ofertas (tipo_oferta, nombre_oferta, valor_1, valor_2, fecha_inicio, fecha_fin, activo) VALUES (?, ?, ?, ?, ?, ?, 1)";
    String sqlD = "INSERT INTO oferta_detalles (id_oferta, codigo_barras) VALUES (?, ?)";

    try {
        con.setAutoCommit(false);
        PreparedStatement psO = con.prepareStatement(sqlO, Statement.RETURN_GENERATED_KEYS);
        psO.setString(1, tipo); psO.setString(2, nom); psO.setDouble(3, v1);
        psO.setDouble(4, v2); psO.setString(5, fIn); psO.setString(6, fFi);
        psO.executeUpdate();

        ResultSet rs = psO.getGeneratedKeys();
        int idOferta = rs.next() ? rs.getInt(1) : 0;

        PreparedStatement psD = con.prepareStatement(sqlD);
        for (String cod : productos) {
            desactivarOfertaPorProducto(con, cod); 
            psD.setInt(1, idOferta); psD.setString(2, cod);
            psD.addBatch();
        }
        psD.executeBatch();
        con.commit();
    } catch (Exception e) {
        try { con.rollback(); } catch (SQLException ex) {}
    } finally {
        try { con.close(); } catch (SQLException e) {}
    }
}

private void desactivarOfertaPorProducto(Connection con, String codigo) throws SQLException {
    String sql = "UPDATE ofertas SET activo = 0 WHERE id_oferta IN (SELECT id_oferta FROM oferta_detalles WHERE codigo_barras = ?)";
    PreparedStatement ps = con.prepareStatement(sql);
    ps.setString(1, codigo);
    ps.executeUpdate();
}

public void desactivarOfertas(List<String> productos) {
    Conexion objetoConexion = new Conexion();
    Connection con = objetoConexion.estableceConexion();
    
    // Consulta para saber qué tipo de oferta tiene el producto
    String sqlTipo = "SELECT o.id_oferta, o.tipo_oferta FROM ofertas o " +
                     "JOIN oferta_detalles od ON o.id_oferta = od.id_oferta " +
                     "WHERE od.codigo_barras = ? AND o.activo = 1";
    
    try {
        con.setAutoCommit(false);
        for (String cod : productos) {
            PreparedStatement psT = con.prepareStatement(sqlTipo);
            psT.setString(1, cod);
            ResultSet rs = psT.executeQuery();
            
            if (rs.next()) {
                int idO = rs.getInt("id_oferta");
                String tipo = rs.getString("tipo_oferta");

                if (tipo.equalsIgnoreCase("COMBO")) {
                    // Si es COMBO, desactivamos la oferta completa (para todos sus productos)
                    PreparedStatement psC = con.prepareStatement("UPDATE ofertas SET activo = 0 WHERE id_oferta = ?");
                    psC.setInt(1, idO);
                    psC.executeUpdate();
                } else {
                    // Si es PROMO o DESCUENTO, solo quitamos este producto de esa oferta
                    PreparedStatement psP = con.prepareStatement("DELETE FROM oferta_detalles WHERE id_oferta = ? AND codigo_barras = ?");
                    psP.setInt(1, idO);
                    psP.setString(2, cod);
                    psP.executeUpdate();
                    
                    // Opcional: si la oferta se quedó sin productos, la desactivamos
                    // (Lógica adicional según prefieras)
                }
            }
        }
        con.commit();
    } catch (Exception e) {
        try { con.rollback(); } catch (SQLException ex) {}
        System.err.println("Error desactivando: " + e.getMessage());
    } finally {
        try { con.close(); } catch (SQLException e) {}
    }
}
    
    public double obtenerPromedioVenta(String codigoBarras) {
        // Usamos f.fechaFactura >= date('now', '-30 days') para promediar el último mes
        String sql = "SELECT COALESCE(SUM(d.cantidad), 0) / 30.0 as promedio "
                + "FROM detalle d "
                + "JOIN factura f ON d.fkfactura = f.codigo "
                + "WHERE d.fkproducto = ? "
                + "AND f.fechaFactura >= date('now', '-30 days') "
                + "AND f.estado = 'ACTIVA'";

        try (Connection conn = Conexion.getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoBarras); // Aquí pasamos el código de barras de la columna 1
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("promedio");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public boolean existeCodigoEnOtros(String nuevoCod, int idActual) {
        // Consulta: ¿Existe este código en un producto que NO sea el mío?
        String sql = "SELECT COUNT(*) FROM productos WHERE codigo_barras = ? AND id_producto <> ?";
        Conexion conexion = new Conexion();

        try (Connection con = conexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoCod);
            ps.setInt(2, idActual);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // Si es mayor a 0, ya existe en otro lado
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // En DaoProducto.java
    public List<Object[]> obtenerFiltrosDisponibles(String columnaID, List<Integer> rubros, List<Integer> provs, List<Double> stocks) {
        List<Object[]> lista = new ArrayList<>();

        // Mapeo de nombres de columnas en la VISTA
        String columnaNombre = "";
        switch (columnaID) {
            case "id_categoria":
                columnaNombre = "nombre_categoria";
                break;
            case "id_proveedor":
                columnaNombre = "nombre_proveedor";
                break;
            case "stock":
                columnaNombre = "stock";
                break;
            default:
                return lista;
        }

        StringBuilder sql = new StringBuilder("SELECT DISTINCT " + columnaID + ", " + columnaNombre
                + " FROM vista_productos_filtros WHERE activo = 1 ");

        // Filtros de cascada
        if (rubros != null && !rubros.isEmpty()) {
            sql.append(" AND id_categoria IN ").append(rubros.toString().replace("[", "(").replace("]", ")"));
        }
        if (provs != null && !provs.isEmpty()) {
            sql.append(" AND id_proveedor IN ").append(provs.toString().replace("[", "(").replace("]", ")"));
        }
        if (stocks != null && !stocks.isEmpty()) {
            sql.append(" AND stock IN ").append(stocks.toString().replace("[", "(").replace("]", ")"));
        }

        sql.append(" ORDER BY ").append(columnaNombre).append(" ASC");

        try (Connection con = new Conexion().estableceConexion(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql.toString())) {

            while (rs.next()) {
                Object id = rs.getObject(1);
                String nombre = rs.getString(2);

                // 🔹 Solo agregamos si el ID no es nulo para evitar el NPE
                if (id != null) {
                    lista.add(new Object[]{id, (nombre != null ? nombre : "S/D")});
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Double> listarStocksExistentes() {
        List<Double> lista = new ArrayList<>();
        // Buscamos valores únicos de stock, ordenados de menor a mayor
        String sql = "SELECT DISTINCT stock FROM productos WHERE activo = 1 ORDER BY stock ASC";
        try (Connection con = new Conexion().estableceConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getDouble("stock"));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar stocks: " + e.getMessage());
        }
        return lista;
    }

   public boolean registrar(Producto pro, JInternalFrame internal) {

    if (existeCodigoBarras(pro.getCodigoBarras())) {
        System.err.println("❌ RECHAZADO: El código de barras '" + pro.getCodigoBarras() + "' ya existe en la base de datos H2.");
        new Alerta("El código de barras ya Existe", new Color(231, 76, 60), internal);
        return false;
    }

    // 🔹 CORRECCIÓN H2: Se cambió id_categoria por ID_RUBRO para que coincida con el script unificado
    String sql = "INSERT INTO PRODUCTOS (CODIGO_BARRAS, NOMBRE, PRECIO_VENTA, PRECIO_COMPRA, STOCK, ID_RUBRO, ID_PROVEEDOR) VALUES (?,?,?,?,?,?,?)";
    Conexion conexion = new Conexion();

    System.out.println("ℹ️ Intentando persistir en H2 con SQL: " + sql);
    System.out.println("ℹ️ Valores a insertar -> Cod: " + pro.getCodigoBarras() + " | Nom: " + pro.getNombre() + " | Rubro/Cat ID: " + pro.getIdCategoria() + " | Prov ID: " + pro.getIdProveedor());

    try (Connection con = conexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, pro.getCodigoBarras());
        ps.setString(2, pro.getNombre());
        
        // 🔹 ADAPTACIÓN H2: Mapeo correcto de tipos numéricos comerciales a DOUBLE
        ps.setDouble(3, pro.getPrecioVenta() != null ? pro.getPrecioVenta().doubleValue() : 0.0);
        ps.setDouble(4, pro.getPrecioCompra() != null ? pro.getPrecioCompra().doubleValue() : 0.0);
        ps.setDouble(5, pro.getStock() != null ? pro.getStock().doubleValue() : 0.0);
        
        ps.setInt(6, pro.getIdCategoria()); // Mapea al campo ID_RUBRO de la tabla
        ps.setInt(7, pro.getIdProveedor());

        ps.execute();
        System.out.println("✅ ÉXITO: ¡Producto insertado correctamente en H2 Database!");
        return true;
        
    } catch (SQLException e) {
        System.err.println("💥 EXCEPCIÓN CRÍTICA DENTRO DE REGISTRAR (H2) 💥");
        System.err.println("Mensaje de Error SQL: " + e.getMessage());
        System.err.println("Código de Error de Proveedor: " + e.getErrorCode());
        System.err.println("Estado SQL (SQLState): " + e.getSQLState());
        e.printStackTrace(); // Esto pintará en la consola la línea exacta si ocurre un error de constraints
        
        new Alerta("Error al registrar: " + e.getMessage(), new Color(231, 76, 60), internal);
        return false;
    }
}


// MÉTODO AUXILIAR PARA VALIDAR DUPLICADOS
    public boolean existeCodigoBarras(String codigo) {
        System.out.println("el codigo es: "+codigo);
        String sql = "SELECT COUNT(*) FROM productos WHERE codigo_barras = ?";
        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean modificar(Producto pro, JInternalFrame internal) {

        // IMPORTANTE: El WHERE debe ser por ID para poder cambiar el código de barras libremente
        String sql = "UPDATE productos SET codigo_barras=?, nombre=?, precio_venta=?, precio_compra=?, "
                + "stock=?, id_categoria=?, id_proveedor=? WHERE id_producto=?";
        System.out.println("--- EJECUTANDO UPDATE ---");
        System.out.println("SQL: " + sql);
        System.out.println("Seteando Param 1 (cod): " + pro.getCodigoBarras());
        System.out.println("Seteando Param 8 (id): " + pro.getId());

        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pro.getCodigoBarras()); // Nuevo código de barras
            ps.setString(2, pro.getNombre());
            ps.setBigDecimal(3, pro.getPrecioVenta());
            ps.setBigDecimal(4, pro.getPrecioCompra());
            ps.setBigDecimal(5, pro.getStock());
            ps.setInt(6, pro.getIdCategoria());
            ps.setInt(7, pro.getIdProveedor());
            ps.setInt(8, pro.getId()); // ID original que no cambia

            int res = ps.executeUpdate();
            if (res > 0) {
                new Alerta("¡Producto Actualizado!", COLOR_EXITO, internal);
                return true;
            } else {
                System.out.println("No se encontró el producto con ID: " + pro.getId());
                return false;
            }
        } catch (SQLException e) {
            new Alerta("Error al modificar: " + e.getMessage(), COLOR_ERROR, internal);
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void listarEnTabla(JTable tabla, JInternalFrame internal) {
        String sql = "SELECT * FROM productos ORDER BY id_producto DESC";
        Conexion conexion = new Conexion();
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0); // Limpiar tabla antes de cargar

        try (Connection con = conexion.estableceConexion(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            Object[] fila = new Object[8];
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    false, // 0: Boolean (SEL) - ¡AQUÍ ESTABA EL ERROR!
                    rs.getString("codigo_barras"),// 1: COD
                    rs.getString("nombre"), // 2: DESCRIPCIÓN
                    rs.getDouble("precio_compra"),// 3: COMPRA
                    rs.getDouble("precio_venta"), // 4: VENTA
                    rs.getDouble("stock"), // 5: STOCK
                    rs.getString("nom_prov"), // 6: PROVEEDOR
                    rs.getString("nom_rubro") // 7: RUBRO
                });
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
    }

    public boolean modificarProducto(Modelos.Producto pro, JTable tab, JLabel menj, JInternalFrame internal) {
        boolean resultado;

        // 1. Llamamos al método interno que hace el UPDATE SQL (el que usa el ID en el WHERE)
        resultado = modificar(pro, internal);

        // 2. Si la base de datos se actualizó correctamente
        if (resultado) {
            // Refrescamos la tabla si fue proporcionada
            if (tab != null) {
                // Aquí llamaríamos a tu método centralizador:
                // refrescarTablaActual(); o el método de listar que uses
                // Ejemplo:
                // muestraProductos(tab, 0, "", "ACTIVOS"); 
            }

            // Actualizamos el mensaje visual si existe el JLabel
            if (menj != null) {
                menj.setText("Producto actualizado con éxito");
                menj.setForeground(new java.awt.Color(0, 153, 51)); // Verde éxito
            }
        } else {
            // Si falló la actualización
            if (menj != null) {
                menj.setText("Error al actualizar en la base de datos");
                menj.setForeground(java.awt.Color.RED);
            }
        }

        return resultado;
    }

    public List<String> obtenerTodosLosRubros() {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT nombre FROM rubro";
        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(rs.getString("nombre"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return lista;
    }

    /**/
    public void cargarComboGenerico(javax.swing.JComboBox<Modelos.ItemSeleccionable> combo, int tipo, javax.swing.JComponent siguiente) {
        String sql = (tipo == 1) ? "SELECT id_rubro, nombre FROM rubro ORDER BY nombre ASC"
                : "SELECT id_proveedor, nombre FROM proveedor ORDER BY nombre ASC";
        String colId = (tipo == 1) ? "id_rubro" : "id_proveedor";

        final java.util.List<Modelos.ItemSeleccionable> listaLocal = new java.util.ArrayList<>();
        Conexion conexion = new Conexion();

        try (java.sql.Connection con = conexion.estableceConexion(); java.sql.Statement stmt = con.createStatement(); java.sql.ResultSet rs = stmt.executeQuery(sql)) {

            combo.removeAllItems();
            combo.addItem(new Modelos.ItemSeleccionable(0, "-- Seleccione --"));

            while (rs.next()) {
                Modelos.ItemSeleccionable item = new Modelos.ItemSeleccionable(rs.getInt(colId), rs.getString("nombre"));
                combo.addItem(item);
                listaLocal.add(item);
            }

            combo.setEditable(true);
            javax.swing.JTextField editor = (javax.swing.JTextField) combo.getEditor().getEditorComponent();

            // Limpiar listeners previos para no duplicar eventos al recargar
            for (java.awt.event.KeyListener kl : editor.getKeyListeners()) {
                editor.removeKeyListener(kl);
            }
            for (java.awt.event.FocusListener fl : editor.getFocusListeners()) {
                editor.removeFocusListener(fl);
            }

            // EVENTO FOCO: Selección visual completa
            editor.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        editor.selectAll();
                    });
                }
            });

            // EVENTO TECLADO: Solo filtrado y confirmación de ítem
            editor.addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(java.awt.event.KeyEvent evt) {
                    if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                        evt.consume();

                        if (combo.getSelectedIndex() != -1) {
                            Modelos.ItemSeleccionable seleccionado = (Modelos.ItemSeleccionable) combo.getSelectedItem();
                            combo.getEditor().setItem(seleccionado);
                            combo.setSelectedItem(seleccionado);
                        }
                        combo.hidePopup();

                        // 🔹 EL DAO YA NO MUEVE EL FOCO. 
                        // El salto se maneja en el formulario para evitar ciclos.
                    }
                }

                @Override
                public void keyReleased(java.awt.event.KeyEvent evt) {
                    if (evt.getKeyCode() != java.awt.event.KeyEvent.VK_ENTER) {
                        ejecutarFiltro(combo, editor, evt, listaLocal);
                    }
                }
            });
            combo.setLightWeightPopupEnabled(false);
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }

    private void ejecutarFiltro(javax.swing.JComboBox<Modelos.ItemSeleccionable> combo, javax.swing.JTextField editor, java.awt.event.KeyEvent evt, java.util.List<Modelos.ItemSeleccionable> listaOriginal) {
        String busqueda = editor.getText();

        // Ignorar flechas
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP || evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN
                || evt.getKeyCode() == java.awt.event.KeyEvent.VK_LEFT || evt.getKeyCode() == java.awt.event.KeyEvent.VK_RIGHT) {
            return;
        }

        javax.swing.DefaultComboBoxModel<Modelos.ItemSeleccionable> nuevoModelo = new javax.swing.DefaultComboBoxModel<>();

        if (busqueda.isEmpty()) {
            nuevoModelo.addElement(new Modelos.ItemSeleccionable(0, "-- Seleccione --"));
            for (Modelos.ItemSeleccionable item : listaOriginal) {
                nuevoModelo.addElement(item);
            }
        } else {
            for (Modelos.ItemSeleccionable item : listaOriginal) {
                if (item.getNombre().toLowerCase().contains(busqueda.toLowerCase())) {
                    nuevoModelo.addElement(item);
                }
            }
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            combo.setModel(nuevoModelo);
            editor.setText(busqueda);
            if (editor.isFocusOwner()) {
                editor.getCaret().setVisible(true);
                editor.setCaretPosition(busqueda.length());
            }
            if (nuevoModelo.getSize() > 0 && !busqueda.isEmpty()) {
                combo.setPopupVisible(false);
                combo.setPopupVisible(true);
            } else {
                if (busqueda.isEmpty()) {
                    combo.hidePopup();
                }
            }
        });
    }

    public boolean insertar(String tabla, int id, String nombre) throws SQLException {
        // Usamos el nombre de la tabla de forma dinámica
        String sql = "INSERT INTO " + tabla + " (id_" + tabla + ", nombre) VALUES (?, ?)";
        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, nombre.trim().toUpperCase());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean existeID(String tabla, int id) {
        String sql = "SELECT COUNT(*) FROM " + tabla + " WHERE id_" + tabla + " = ?";
        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0; // Si es mayor a 0, el ID ya existe
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar ID: " + e.getMessage());
        }
        return false;
    }

    public int obtenerSiguienteIDDisponible(String tabla) {
        String sql = "SELECT MAX(id_" + tabla + ") FROM " + tabla;
        Conexion conexion = new Conexion();
        try (Connection con = conexion.estableceConexion(); PreparedStatement pstmt = con.prepareStatement(sql)) {

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int maxId = rs.getInt(1);
                return maxId + 1; // Retorna el siguiente
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener ID sugerido: " + e.getMessage());
        }
        return 1; // Si la tabla está vacía, empieza en 1
    }

    public Integer verCodigoDisponible(JTextField tex) {
        Conexion objetoConexion = new Conexion();

        // Esta consulta verifica si el 1 existe; si no, lo devuelve. 
        // Si el 1 existe, busca el primer número faltante en la secuencia.
        String sql = "SELECT CASE "
                + "  WHEN (SELECT COUNT(*) FROM productos WHERE CAST(codigo_barras AS INTEGER) = 1) = 0 THEN 1 "
                + "  ELSE (SELECT CAST(t1.codigo_barras AS INTEGER) + 1 "
                + "        FROM productos AS t1 "
                + "        LEFT JOIN productos AS t2 ON CAST(t1.codigo_barras AS INTEGER) + 1 = CAST(t2.codigo_barras AS INTEGER) "
                + "        WHERE t2.codigo_barras IS NULL "
                + "        ORDER BY CAST(t1.codigo_barras AS INTEGER) ASC LIMIT 1) "
                + "END AS disponible";

        Integer disponible = 1;

        try (Connection con = objetoConexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                disponible = rs.getInt("disponible");
                if (disponible <= 0) {
                    disponible = 1;
                }

                if (tex != null) {
                    tex.setText(String.valueOf(disponible));
                }
            }
        } catch (Exception e) {
            new Alerta("Error al buscar Código disponible", new java.awt.Color(231, 76, 60), null);
            e.printStackTrace();
        }

        return disponible;
    }

    public void seleccionarItemPorId(JComboBox<ItemSeleccionable> combo, int idBuscado) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ItemSeleccionable item = combo.getItemAt(i);
            if (item.getId() == idBuscado) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    public Producto obtenerproducto(Integer codigo) {
        // 1. SQL para buscar por ID de producto (o codigo_barras si preferís)
        String sql = "SELECT id_producto, codigo_barras, nombre, precio_venta, precio_compra, stock, id_categoria, id_proveedor "
                + "FROM productos WHERE id_producto = ?";

        Producto pro = null;
        Conexion conexion = new Conexion();

        try (Connection con = conexion.estableceConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                pro=new Producto();
                // 2. Mapeo de la base de datos al objeto Producto
                pro.setId(rs.getInt("id_producto"));
                pro.setCodigoBarras(rs.getString("codigo_barras"));
                pro.setNombre(rs.getString("nombre"));
                pro.setPrecioVenta(rs.getBigDecimal("precio_venta"));
                pro.setPrecioCompra(rs.getBigDecimal("precio_compra"));
                pro.setStock(rs.getBigDecimal("stock"));

                // Estos IDs son la clave para que tus ComboBox se seleccionen solos
                pro.setIdCategoria(rs.getInt("id_categoria"));
                pro.setIdProveedor(rs.getInt("id_proveedor"));
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener producto: " + e.getMessage());
        }

        return pro;
    }
public void importarConReporte(Component parent) {
    JFileChooser fc = new JFileChooser();
    fc.setDialogTitle("Seleccionar Excel de Productos");
    if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
        return;
    }

    StringBuilder logErrores = new StringBuilder();
    int exitos = 0;
    int errores = 0;

    Conexion conexion = new Conexion();

    // Abrimos todo en un solo bloque try-with-resources
    try (Connection con = conexion.estableceConexion(); 
         FileInputStream fis = new FileInputStream(fc.getSelectedFile()); 
         Workbook workbook = WorkbookFactory.create(fis)) {

        // --- MODO VELOCIDAD ACTIVADO ---
        con.setAutoCommit(false);

        Sheet hoja = workbook.getSheetAt(0);
        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i <= hoja.getLastRowNum(); i++) {
            Row fila = hoja.getRow(i);
            if (fila == null) {
                continue;
            }

            try {
                Modelos.Producto pro = new Modelos.Producto();

                String codigo = getCellValue(fila.getCell(0)).trim();
                String nombre = getCellValue(fila.getCell(1)).trim();

                if (codigo.isEmpty() || nombre.isEmpty()) {
                    throw new Exception("Código o Nombre vacíos");
                }

                pro.setCodigoBarras(codigo);
                pro.setNombre(nombre);

                // Manejo de comas y celdas vacías en números
                String pVenta = getCellValue(fila.getCell(2)).replace(",", ".");
                String pCompra = getCellValue(fila.getCell(3)).replace(",", ".");
                String stockVal = getCellValue(fila.getCell(4)).replace(",", ".");

                pro.setPrecioVenta(new BigDecimal(pVenta.isEmpty() ? "0" : pVenta));
                pro.setPrecioCompra(new BigDecimal(pCompra.isEmpty() ? "0" : pCompra));
                pro.setStock(new BigDecimal(stockVal.isEmpty() ? "0" : stockVal));

                // 🔹 BLOQUE BLINDADO: Extracción y normalización de cadenas de texto
                String rubroExcel = getCellValue(fila.getCell(5)).trim();
                String proveedorExcel = getCellValue(fila.getCell(6)).trim();

                // Si vienen vacíos en la planilla de Excel, les asignamos un valor genérico base
                if (rubroExcel.isEmpty()) {
                    rubroExcel = "General";
                }
                if (proveedorExcel.isEmpty()) {
                    proveedorExcel = "Proveedor General";
                }

                // Obtener IDs de Rubro y Proveedor (los crea dinámicamente en H2 si no existen)
                pro.setIdCategoria(obtenerIdOCrearConConexion(con, "rubro", rubroExcel));
                pro.setIdProveedor(obtenerIdOCrearConConexion(con, "proveedor", proveedorExcel));

                // Guardar o Actualizar
                if (registrarOActualizarConConexion(con, pro)) {
                    exitos++;
                }

            } catch (Exception ex) {
                errores++;
                logErrores.append("Fila ").append(i + 1).append(": ").append(ex.getMessage()).append("\n");
            }
        }

        // --- COMMIT: Guardamos todo de un solo golpe ---
        con.commit();

    
        String resumen = "<html><body style='text-align: center; font-family: sans-serif;'>"
               + "<b>Importación finalizada.</b><br>"
               + "Éxitos: " + exitos + " | Errores: " + errores
               + "</body></html>";
        
        Color colorFinal = (errores == 0) ? new Color(46, 204, 113) : new Color(255, 153, 51);

        new Alerta(resumen, colorFinal, (Container) parent);
        if (errores > 0) {
            mostrarReporteErrores(logErrores.toString(), parent);
        }

    } catch (Exception e) {
        new Alerta("Error crítico al procesar Excel", new Color(231, 76, 60), (Container) parent);
        e.printStackTrace();
    }
}

 private boolean registrarOActualizarConConexion(Connection con, Modelos.Producto pro) throws SQLException {
    // CORREGIDO: Cambiado ID_CATEGORIA por ID_RUBRO para sincronizar con la base de datos de producción
    String sql = "MERGE INTO PRODUCTOS (CODIGO_BARRAS, NOMBRE, PRECIO_VENTA, PRECIO_COMPRA, STOCK, ID_RUBRO, ID_PROVEEDOR) "
               + "KEY (CODIGO_BARRAS) "
               + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try (PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, pro.getCodigoBarras());
        ps.setString(2, pro.getNombre());
        ps.setBigDecimal(3, pro.getPrecioVenta());
        ps.setBigDecimal(4, pro.getPrecioCompra());
        ps.setBigDecimal(5, pro.getStock());
        
        // Manejo de valores de Rubro (Evita NullPointerException si viene en 0)
        if (pro.getIdCategoria() <= 0) {
            ps.setNull(6, java.sql.Types.INTEGER);
        } else {
            ps.setInt(6, pro.getIdCategoria()); // Aquí viaja el ID que salvamos de la interfaz
        }
        
        // Manejo de valores de Proveedor (Evita NullPointerException si viene en 0)
        if (pro.getIdProveedor() <= 0) {
            ps.setNull(7, java.sql.Types.INTEGER);
        } else {
            ps.setInt(7, pro.getIdProveedor());
        }
        
        return ps.executeUpdate() > 0;
    }
}

private int obtenerIdOCrearConConexion(Connection con, String tipoTabla, String valor) throws SQLException {
    if (valor == null || valor.trim().isEmpty()) {
        return 1; // Retorna el ID predeterminado por seguridad comercial
    }
    
    // Normalizamos quitando espacios en blanco en los extremos y forzando mayúsculas
    String nombreLimpio = valor.trim().toUpperCase();
    String tablaBD = "";
    String columnaID = "";
    
    if (tipoTabla.equalsIgnoreCase("rubro") || tipoTabla.equalsIgnoreCase("categorias")) {
        tablaBD = "RUBRO";
        columnaID = "ID_RUBRO";
    } else if (tipoTabla.equalsIgnoreCase("proveedor")) {
        tablaBD = "PROVEEDOR";
        columnaID = "ID_PROVEEDOR";
    } else {
        return 1;
    }

    // Usamos UPPER en la consulta para asegurar una comparación de texto exacta en H2 Engine
    String sqlBuscar = "SELECT " + columnaID + " FROM " + tablaBD + " WHERE UPPER(TRIM(NOMBRE)) = ?";
    String sqlInsertar = "INSERT INTO " + tablaBD + " (NOMBRE) VALUES (?)";

    // 1. Buscamos si ya existe el registro de forma segura
    try (PreparedStatement psBuscar = con.prepareStatement(sqlBuscar)) {
        psBuscar.setString(1, nombreLimpio);
        try (ResultSet rs = psBuscar.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(columnaID); // Encontrado. Retornamos el ID existente (Evita el Primary Key Violation)
            }
        }
    }

    // 2. Si realmente es un rubro/proveedor nuevo, se inserta dinámicamente
    try (PreparedStatement psInsertar = con.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
        psInsertar.setString(1, valor.trim()); // Guardamos con su formato estético original
        psInsertar.executeUpdate();
        
        try (ResultSet generatedKeys = psInsertar.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1); // Retornamos el nuevo ID autogenerado con éxito por H2
            }
        }
    }
    
    return 1;
}



    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private void mostrarReporteErrores(String reporte, Component parent) {
        JTextArea textArea = new JTextArea(reporte);
        textArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(450, 250));
        JOptionPane.showMessageDialog(parent, scroll, "Detalle de Errores", JOptionPane.WARNING_MESSAGE);
    }

 public String getVentasHoy() {
    // 🔹 CORRECCIÓN H2: Se incluyó el patrón completo de tiempo 'yyyy-MM-dd HH:mm:ss' y CAST a DATE
    String sql = "SELECT SUM(MONTOTOTAL) FROM FACTURA "
               + "WHERE CAST(PARSEDATETIME(FECHAFACTURA, 'yyyy-MM-dd HH:mm:ss') AS DATE) = CURRENT_DATE "
               + "AND ESTADO = 'ACTIVA'";

    // Bloque seguro Try-With-Resources para auto-cerrar los canales de la base de datos
    try (Connection conn = Conexion.getConexion()) {
        
        // Validación comercial: Evita el NullPointerException si la conexión se interrumpe
        if (conn == null) {
            System.err.println("[MÓDULO CAJA] Conexión nula devuelta en getVentasHoy.");
            return "$0.00";
        }
        
        try (Statement st = conn.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            
            if (rs.next()) {
                double total = rs.getDouble(1); // Si el resultado de SUM es NULL, devuelve 0.0 automáticamente
                return "$" + String.format("%.2f", total);
            }
        }
    } catch (Exception e) {
        // Registra el error en la consola comercial sin colapsar la interfaz visual del sistema
        System.err.println("Error controlado en getVentasHoy(): " + e.getMessage());
        e.printStackTrace();
    }
    return "$0.00";
}

public String getStockBajo() {
    // 🔹 CORRECCIÓN H2: Se estandarizaron los nombres a MAYÚSCULAS para coincidir estrictamente con el esquema
    String sql = "SELECT COUNT(*) FROM PRODUCTOS WHERE STOCK <= 5 AND ACTIVO = 1";
    try (Connection conn = Conexion.getConexion(); 
         Statement st = conn.createStatement(); 
         ResultSet rs = st.executeQuery(sql)) {
         
        if (rs.next()) {
            return rs.getInt(1) + " Items";
        }
    } catch (Exception e) {
        System.err.println("Error en getStockBajo(): " + e.getMessage());
        e.printStackTrace();
    }
    return "0 Items";
}


// Método para marcar la hoja como terminada
    public void marcarHojaComoCompletada(int idHoja) {
        String sql = "UPDATE inventarios_hojas SET estado = 'COMPLETADO' WHERE id_hoja = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHoja);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

   
public void generarHojaInventario(List<Object[]> productosSeleccionados, String responsable) {
    // 1. Instanciamos tu clase de configuración
    configuracion.Conexion objetoConexion = new configuracion.Conexion();
    
    String sqlCabecera = "INSERT INTO inventarios_hojas (responsable, estado) VALUES (?, 'PENDIENTE')";
    String sqlDetalle = "INSERT INTO inventarios_hojas_detalle (fk_hoja, id_producto, orden, stock_sistema) "
                      + "VALUES (?, (SELECT id_producto FROM productos WHERE codigo_barras=?), ?, ?)";

    // 2. Abrimos la conexión real usando el método de tu clase
    try (Connection con = objetoConexion.estableceConexion()) {
        con.setAutoCommit(false);
        
        // --- GUARDAR CABECERA ---
        PreparedStatement psCab = con.prepareStatement(sqlCabecera, Statement.RETURN_GENERATED_KEYS);
        psCab.setString(1, responsable);
        psCab.executeUpdate();
        
        ResultSet rs = psCab.getGeneratedKeys();
        int idHoja = rs.next() ? rs.getInt(1) : 0;

        // --- GUARDAR DETALLE ---
        PreparedStatement psDet = con.prepareStatement(sqlDetalle);
        for (int i = 0; i < productosSeleccionados.size(); i++) {
            Object[] p = productosSeleccionados.get(i);
            psDet.setInt(1, idHoja);
            psDet.setString(2, p[0].toString()); // codigo_barras
            psDet.setInt(3, i);                  // orden
            psDet.setDouble(4, (double)p[2]);    // stock_sistema
            psDet.addBatch();
        }
        psDet.executeBatch();
        con.commit();

        // 3. DISPARAR LA IMPRESIÓN (Asegurate de tener el método imprimirHoja en la misma clase)
        imprimirHoja(productosSeleccionados, idHoja, responsable);
        
        JOptionPane.showMessageDialog(null, "¡Planilla #" + idHoja + " generada e impresa!");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error al generar hoja: " + e.getMessage());
        e.printStackTrace();
    }
}
/*LISTA DE AUDITORÍA COMERCIAL (Orden de Trabajo para el próximo Prompt)Aquí tienes el mapa completo de los módulos que debemos purgar y blindar uno por uno para dejar tu software 100% comercial y libre de errores:Módulo de Carga de Artículos (FormAgregarProducto.java):Blindar las cajas de texto de Precio Compra, Precio Venta y Stock para que destruyan letras al instante (evt.consume()) y evitar crasheos de formato matemático (NumberFormatException) [INDEX].Módulo de Caja Diaria / Cierre (FormCierreCaja.java o similar):Revisar los bucles e hilos de cálculo del total del día [INDEX].Purgar cualquier consulta de sumatorias que contenga la función antigua de fechas date('now') de SQLite [INDEX].Módulo de Clientes y Cuentas Corrientes (FormClientes.java):Verificar que el buscador y el listado de saldos acumulados no dupliquen filas visuales mediante la inyección de GROUP BY [INDEX].Limpieza de Código Muerto en Controladores:Escanear las clases del paquete Controlador para eliminar funciones huérfanas, métodos obsoletos de conexión a archivos .db locales y herencias inactivas del driver de SQLite [INDEX].Centralización Estética en Formularios Secundarios:Escanear y unificar todas las llamadas duplicadas de setUI(new BasicLabelUI()) y setDefaultRenderer(new DefaultTableCellRenderer()) en variables estáticas para optimizar el uso de memoria RAM [INDEX].*/

public void imprimirHoja(List<Object[]> productos, int idHoja, String responsable) {
    String[] columnas = {"CÓDIGO", "DESCRIPCIÓN", "CONTEO REAL (Llenar)"};
    DefaultTableModel modelo = new DefaultTableModel(columnas, 0);

    for (Object[] p : productos) {
        // Usamos p[0] y p[1] para obtener los datos del array
        modelo.addRow(new Object[]{
            p[0].toString(), 
            p[1].toString(), 
            "__________________________" // Un poco más largo ayuda al ancho
        });
    }

    JTable tablaInvisible = new JTable(modelo);
    tablaInvisible.setFont(new Font("Arial", Font.PLAIN, 14)); 
    
    // 2. IMPORTANTE: Si aumentás la letra, debés aumentar el alto de las filas
    // para que el texto no se corte al imprimir
    tablaInvisible.setRowHeight(25); 

    // --- EL TRUCO PARA QUE FIT_WIDTH NO LA ENCOJA ---
    // 1. Desactivamos el auto-ajuste para que respete nuestros anchos manuales
    tablaInvisible.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    // 2. Definimos anchos de columna GRANDES. 
    // Como ImprimirTabla usa FIT_WIDTH, estos valores actuarán como "proporciones".
    // 100 + 500 + 200 = 800 (Esto ocupará todo el ancho disponible)
    tablaInvisible.getColumnModel().getColumn(0).setPreferredWidth(140); // Código
    tablaInvisible.getColumnModel().getColumn(1).setPreferredWidth(460); // Descripción (Gran espacio)
    tablaInvisible.getColumnModel().getColumn(2).setPreferredWidth(200); // Raya para llenar

    // 3. Forzamos a que la tabla crea que su ancho total es grande
    tablaInvisible.setPreferredScrollableViewportSize(new Dimension(800, 600));
    tablaInvisible.setSize(800, (productos.size() * 25) + 100);
    tablaInvisible.doLayout(); 

    String titulo1 = "PLANILLA DE INVENTARIO #" + idHoja;
    String titulo2 = "Responsable: " + responsable;

    ControladorAdministracion ca = new ControladorAdministracion();
    ca.ImprimirTabla(titulo1, titulo2, tablaInvisible);
}




// MÉTODO 3: Obtener las hojas pendientes para el diálogo de selección
public List<String> obtenerHojasPendientesDeBD() {
    List<String> lista = new ArrayList<>();
    String sql = "SELECT id_hoja, responsable, fecha_creacion FROM inventarios_hojas WHERE estado = 'PENDIENTE' ORDER BY id_hoja DESC";
    
    // 1. Instanciamos tu clase de conexión
    Conexion objetoConexion = new Conexion();
    
    // 2. Abrimos la conexión real de SQL
    try (Connection con = objetoConexion.estableceConexion(); 
         PreparedStatement ps = con.prepareStatement(sql); 
         ResultSet rs = ps.executeQuery()) {
        
        while (rs.next()) {
            // Guardamos el ID y el Nombre para que el usuario pueda elegir
            lista.add("ID: " + rs.getInt("id_hoja") + " - " + rs.getString("responsable"));
        }
    } catch (SQLException e) { 
        JOptionPane.showMessageDialog(null, "Error al consultar hojas: " + e.getMessage());
        e.printStackTrace(); 
    }
    return lista;
}
public List<Object[]> obtenerDetalleHoja(int idHoja) {
    List<Object[]> lista = new ArrayList<>();
    String sql = "SELECT p.codigo_barras, p.nombre, d.stock_sistema " +
                 "FROM inventarios_hojas_detalle d " +
                 "JOIN productos p ON d.id_producto = p.id_producto " +
                 "WHERE d.fk_hoja = ? ORDER BY d.orden ASC";
    
    Conexion objetoConexion = new Conexion();
    try (Connection con = objetoConexion.estableceConexion(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setInt(1, idHoja);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            lista.add(new Object[]{
                rs.getString(1), // [0] codigo_barras
                rs.getString(2), // [1] nombre
                rs.getDouble(3)  // [2] stock_sistema
            });
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return lista;
}

}
