/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import java.sql.Connection;
import Formularios.FormVenta;
import Modelos.Mensaje;
import Modelos.ModeloProducto;
import configuracion.Conexion;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JDesktopPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ALCIDES
 */
public class ControladorProducto {

public void muestraProductos(JTable tablaTotalProductos, Integer num, String palabra, String activos) {

    DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            // 🔹 Solo permitimos editar la columna 0 (el CheckBox)
            return column == 0;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            // 🔹 Asignamos tipos para que el CheckBox y los números funcionen/ordenen bien
            switch (columnIndex) {
                case 0: return Boolean.class;   // CheckBox
                case 1: return String.class;    // 🔹 CORRECCIÓN: Cambiado de Integer a String ya que usas Codigo_barras
                case 3:                         // COMPRA
                case 4:                         // VENTA
                case 5: return Double.class;    // STOCK
                default: return String.class;
            }
        }
    };

    // Definición de Columnas (8 en total ahora)
    modelo.addColumn("SEL.");   // 0
    modelo.addColumn("COD.");    // 1
    modelo.addColumn("DESCRIPCION"); // 2
    modelo.addColumn("COMPRA");  // 3
    modelo.addColumn("VENTA");   // 4
    modelo.addColumn("STOCK");   // 5
    modelo.addColumn("PROVEEDOR");// 6
    modelo.addColumn("RUBRO");    // 7

    tablaTotalProductos.setModel(modelo);

    int activo = "INACTIVOS".equals(activos) ? 0 : 1;
    boolean esNumero = false;
    try { Integer.parseInt(palabra); esNumero = true; } catch (Exception ignored) {}

    String sql;
    // 🔹 CORRECCIÓN H2: Se cambió p.id_categoria por p.id_rubro para respetar el script unificado de la BD
    String baseSql = "SELECT p.*, prov.nombre AS nombre_prov, r.nombre AS nombre_rubro " +
                     "FROM PRODUCTOS p " +
                     "LEFT JOIN PROVEEDOR prov ON p.id_proveedor = prov.id_proveedor " +
                     "LEFT JOIN RUBRO r ON p.id_rubro = r.id_rubro " +
                     "WHERE p.activo = ? AND ";

    if (!esNumero) {
        sql = baseSql + "p.nombre LIKE ?";
    } else {
        // 🔹 CORRECCIÓN H2: Se cambió AS VARCHAR por AS VARCHAR que es la sintaxis nativa y estándar de H2
        sql = baseSql + "CAST(p.id_producto AS VARCHAR) LIKE ?";
    }

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, activo);
        ps.setString(2, "%" + palabra + "%");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            modelo.addRow(new Object[]{
                false, // 🔹 Columna 0: Iniciamos CheckBox desmarcado
                rs.getString("codigo_barras"), // H2 responde mejor con minúsculas o estándar si no está entrecomillado
                rs.getString("nombre"),
                rs.getDouble("precio_compra"), 
                rs.getDouble("precio_venta"),  
                rs.getDouble("stock"),
                rs.getString("nombre_prov") != null ? rs.getString("nombre_prov") : "S/P",
                rs.getString("nombre_rubro") != null ? rs.getString("nombre_rubro") : "S/R"
            });
        }

        // --- CONFIGURACIÓN DE RENDERERS ---

        // 1. Renderer de Moneda (Columnas 3 y 4)
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        DefaultTableCellRenderer monedaRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(formatoMoneda.format(((Number) value).doubleValue()));
                } else {
                    super.setValue(value);
                }
            }
        };
        monedaRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tablaTotalProductos.getColumnModel().getColumn(3).setCellRenderer(monedaRenderer);
        tablaTotalProductos.getColumnModel().getColumn(4).setCellRenderer(monedaRenderer);

        // 2. Renderer de Stock (Columna 5 - Quita decimales si es .0)
        DefaultTableCellRenderer stockRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Double) {
                    double d = (Double) value;
                    if (d == (long) d) {
                        setText(String.format("%d", (long) d));
                    } else {
                        setText(String.format("%.3f", d));
                    }
                } else {
                    super.setValue(value);
                }
            }
        };
        stockRenderer.setHorizontalAlignment(JLabel.CENTER);
        tablaTotalProductos.getColumnModel().getColumn(5).setCellRenderer(stockRenderer);

        // 3. Renderer de Cebra para el CheckBox (Columna 0)
        java.awt.Color verdeBorde = new java.awt.Color(129, 199, 132);
        Color verdeFondo = new Color(200, 230, 201); 
        Color grisCebra = new Color(242, 242, 242);  

        tablaTotalProductos.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer(verdeFondo, grisCebra, verdeBorde));

        // 4. Renderer para Centrar Código (Columna 1)
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tablaTotalProductos.getColumnModel().getColumn(1).setCellRenderer(center);

        // 5. Configuración de Anchos
        tablaTotalProductos.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tablaTotalProductos.getColumnModel().getColumn(0).setPreferredWidth(20);  // SEL
        tablaTotalProductos.getColumnModel().getColumn(1).setPreferredWidth(90);  // COD
        tablaTotalProductos.getColumnModel().getColumn(2).setPreferredWidth(250); // DESC
        tablaTotalProductos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        // Desactiva la selección de celdas individuales (selecciona la fila completa)
        tablaTotalProductos.setCellSelectionEnabled(false);
        tablaTotalProductos.setRowSelectionAllowed(true);
        tablaTotalProductos.setColumnSelectionAllowed(false);
        
        ajustarAparienciaTabla(tablaTotalProductos);
        
    } catch (Exception e) {
        e.printStackTrace(); // Muestra el detalle exacto en la consola por si falla otra cosa
        JOptionPane.showMessageDialog(null, "Error al listar productos en H2: " + e.getMessage());
    }
}

public boolean eliminarProductosMasivo(java.util.List<String> codigos) {
    // 1. Validación de seguridad
    if (codigos == null || codigos.isEmpty()) {
        return false;
    }

    // 2. Formateamos la lista para SQL: ('cod1', 'cod2', 'cod3')
    // Usamos streams para rodear cada código con comillas simples y escaparlas
    String listaFormateada = codigos.stream()
            .map(c -> "'" + c.replace("'", "''") + "'")
            .collect(java.util.stream.Collectors.joining(", ", "(", ")"));

    // 3. Consulta SQL (Borrado Lógico)
    // Es mejor poner activo = 0 que borrar físicamente para evitar errores irreversibles
    String sql = "UPDATE productos SET activo = 0 WHERE codigo_barras IN " + listaFormateada;

    // 4. Ejecución en la Base de Datos
    try (java.sql.Connection con = new Conexion().estableceConexion();
         java.sql.Statement st = con.createStatement()) {
        
        int filasAfectadas = st.executeUpdate(sql);
        
        // Retorna true si al menos un producto fue actualizado
        return filasAfectadas > 0;

    } catch (java.sql.SQLException e) {
        System.err.println("Error al eliminar productos masivamente: " + e.getMessage());
        return false;
    }
}


public void filtrarProductosExcel(JTable tabla, List<Integer> rubros, List<Integer> provs, List<Double> stocks, java.util.List<String> listaSeleccionada) {
    // 1. Definimos el modelo
    DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0; // Solo el checkbox es editable
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Boolean.class; 
                case 1: return String.class;  // COD
                case 3: case 4: case 5: return Double.class; // Precios y Stock
                default: return String.class;
            }
        }
    };

    modelo.addColumn("SEL.");        // 0
    modelo.addColumn("COD.");        // 1
    modelo.addColumn("DESCRIPCION"); // 2
    modelo.addColumn("COMPRA");      // 3
    modelo.addColumn("VENTA");       // 4
    modelo.addColumn("STOCK");       // 5
    modelo.addColumn("PROVEEDOR");   // 6
    modelo.addColumn("RUBRO");       // 7

    tabla.setModel(modelo);

    // 2. Construcción del SQL (Sin columnas inexistentes como nombre_img)
    StringBuilder sql = new StringBuilder(
        "SELECT p.codigo_barras, p.nombre, p.precio_compra, p.precio_venta, p.stock, " +
        "prov.nombre as nom_prov, r.nombre as nom_rubro " +
        "FROM productos p " +
        "LEFT JOIN proveedor prov ON p.id_proveedor = prov.id_proveedor " +
        "LEFT JOIN rubro r ON p.id_categoria = r.id_rubro " +
        "WHERE p.activo = 1 " 
    );

    if (rubros != null && !rubros.isEmpty()) {
        sql.append(" AND p.id_categoria IN ").append(rubros.toString().replace("[", "(").replace("]", ")"));
    }
    if (provs != null && !provs.isEmpty()) {
        sql.append(" AND p.id_proveedor IN ").append(provs.toString().replace("[", "(").replace("]", ")"));
    }
    if (stocks != null && !stocks.isEmpty()) {
        sql.append(" AND p.stock IN ").append(stocks.toString().replace("[", "(").replace("]", ")"));
    }

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql.toString());
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String codigoActual = rs.getString("codigo_barras");
            
            // 🔹 CORRECCIÓN AQUÍ: Usamos 'listaSeleccionada' que es el nombre del parámetro
            boolean marcado = listaSeleccionada != null && listaSeleccionada.contains(codigoActual);

            modelo.addRow(new Object[]{
                marcado, 
                codigoActual,
                rs.getString("nombre"),
                rs.getDouble("precio_compra"),
                rs.getDouble("precio_venta"),
                rs.getDouble("stock"),
                rs.getString("nom_prov") != null ? rs.getString("nom_prov") : "S/P",
                rs.getString("nom_rubro") != null ? rs.getString("nom_rubro") : "S/R"
            });
        }

        // 3. Aplicamos la apariencia (Asegúrate de que este método esté accesible)
        // Si ajustarAparienciaTabla está en el Formulario, llámalo desde allá después de este método.
        // ajustarAparienciaTabla(tabla); 
ajustarAparienciaTabla(tabla);
    } catch (Exception e) {
        System.err.println("Error al filtrar: " + e.getMessage());
        e.printStackTrace();
    }
}



public Mensaje eliminarProductoPorId(JTable tablaTotalProductos) {

    Mensaje mj = new Mensaje();

    int fila = tablaTotalProductos.getSelectedRow();
    if (fila == -1) {
        mj.setCodigo(2);
        mj.setMensaje("Seleccione un producto.");
        return mj;
    }

    int id = Integer.parseInt(tablaTotalProductos.getModel().getValueAt(fila, 8).toString());
    String descripcion = tablaTotalProductos.getModel().getValueAt(fila, 1).toString();

    int confirmar = JOptionPane.showConfirmDialog(null,
            "¿Eliminar: " + descripcion + "?", "Confirmar", JOptionPane.YES_NO_OPTION);

    if (confirmar != JOptionPane.YES_OPTION) return mj;

    String sql = "UPDATE stock_detalle SET estado='ELIMINADO' WHERE id=?";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, id);
        ps.executeUpdate();

        mj.setCodigo(1);
        mj.setMensaje("Eliminado correctamente");

    } catch (Exception e) {
        mj.setCodigo(4);
        mj.setMensaje("Error: " + e.getMessage());
    }

    return mj;
}
    
    
  public Mensaje editarKgSeleccionado(JTable tablaTotalProductos) {

    Mensaje mj = null;
    
    int fila = tablaTotalProductos.getSelectedRow();
    if (fila == -1) {
         mj = new Mensaje();
        mj.setCodigo(2);
        mj.setMensaje("Selecciondddde un producto.");
        return mj;
    }

  
    return mj;
}
    
    
    public class paddingRig extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
            return this;
        }
    }

public Integer verCodigoDisponlible(JTextField tex) {

    String sql = "SELECT (t1.id_producto + 1) AS disponible " +
                 "FROM productos t1 " +
                 "LEFT JOIN productos t2 ON t1.id_producto + 1 = t2.id_producto " +
                 "WHERE t2.id_producto IS NULL " +
                 "ORDER BY t1.id_producto LIMIT 1";

    Integer disponible = 1;

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            disponible = rs.getInt("disponible");
            if (tex != null) {
                tex.setText(String.valueOf(disponible));
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error código disponible: " + e.getMessage());
    }

    return disponible;
}

 public Mensaje agregarProducto(JTextField codigoProducto, JTextField descripcionProducto,
        JTextField costoProducto, JTextField ventaProducto, JTextField stockProducto,
        JTextField proveedorProducto, JTextField rubroProducto,
        Integer verificadorAux, JTable tabla, JLabel menj, JTextField kgBulto) {

    Mensaje mj = new Mensaje();

    if (descripcionProducto.getText().trim().isEmpty()) {
        mj.setCodigo(3);
        mj.setMensaje("El nombre no puede estar vacío");
        return mj;
    }

    ModeloProducto prodExistente = obtenerproducto(codigoProducto.getText());

    int verificador = (verificadorAux == 4) ? 2 : verificadorAux;

    try (Connection conn = Conexion.getConexion()) {

        // 🔹 FUNCION AUXILIAR PARA DOUBLE
        Double compra = parseDouble(costoProducto.getText());
        Double venta = parseDouble(ventaProducto.getText());
        Double stock = parseDouble(stockProducto.getText());
        Double kg = parseDouble(kgBulto.getText());

        if (verificador == 1) {
            // 👉 INSERT

            if (prodExistente != null) {
                int nuevo = verCodigoDisponlible(codigoProducto);
                mj.setCodigo(3);
                mj.setMensaje("Código ya existe, probá con: " + nuevo);
                return mj;
            }

            String sql = "INSERT INTO producto " +
                    "(id_producto, nombre, precio_compra, precio_venta, stock, proveedor, rubro, activo, kgbulto) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, Integer.parseInt(codigoProducto.getText()));
                ps.setString(2, descripcionProducto.getText());

                setDoubleOrNull(ps, 3, compra);
                setDoubleOrNull(ps, 4, venta);
                setDoubleOrNull(ps, 5, stock);

                ps.setString(6, proveedorProducto.getText());
                ps.setString(7, rubroProducto.getText());
                ps.setInt(8, 1); // SQLite usa 1/0

                setDoubleOrNull(ps, 9, kg);

                ps.executeUpdate();

                mj.setCodigo(1);
                mj.setMensaje("Producto agregado correctamente");
            }

        } else if (verificador == 2) {
            // 👉 UPDATE

            String sql = "UPDATE producto SET nombre=?, precio_compra=?, precio_venta=?, " +
                    "stock=?, proveedor=?, rubro=?, kgbulto=? WHERE id_producto=?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, descripcionProducto.getText());
                setDoubleOrNull(ps, 2, compra);
                setDoubleOrNull(ps, 3, venta);
                setDoubleOrNull(ps, 4, stock);

                ps.setString(5, proveedorProducto.getText());
                ps.setString(6, rubroProducto.getText());

                setDoubleOrNull(ps, 7, kg);

                ps.setInt(8, Integer.parseInt(codigoProducto.getText()));

                ps.executeUpdate();

                mj.setCodigo(1);
                mj.setMensaje("Producto actualizado correctamente");
            }

            if (verificadorAux == 4) {
                muestraProductos(tabla, 1, "", "ACTIVOS");
            }
        }

    } catch (Exception e) {
        mj.setCodigo(4);
        mj.setMensaje("Error: " + e.getMessage());
    }

    if (menj != null) {
        menj.setText(mj.getMensaje());
    }

    return mj;
}

 
 private Double parseDouble(String valor) {
    try {
        return Double.parseDouble(valor.replace(",", "."));
    } catch (Exception e) {
        return null;
    }
}

private void setDoubleOrNull(PreparedStatement ps, int index, Double value) throws SQLException {
    if (value != null) {
        ps.setDouble(index, value);
    } else {
        ps.setNull(index, java.sql.Types.DOUBLE);
    }
}
 
   public int eliminarProducto(JTable tbResumenVenta) {

    int filaSeleccionada = tbResumenVenta.getSelectedRow();

    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(null, "Seleccione una fila para eliminar");
        return -1;
    }

    DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
    int codigoProducto = Integer.parseInt(modelo.getValueAt(filaSeleccionada, 0).toString());

    String sql = "UPDATE producto SET activo = FALSE WHERE id_producto = ?";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, codigoProducto);
        ps.executeUpdate();

        // Refrescar tabla
        muestraProductos(tbResumenVenta, 1, "", "ACTIVOS");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error al eliminar: " + e.getMessage());
    }

    return filaSeleccionada;
}

  public Mensaje activarProductosSeleccionados(java.util.List<String> codigosSeleccionados) {
    Mensaje mj = new Mensaje();

    // 1. Validamos que haya algo para activar
    if (codigosSeleccionados == null || codigosSeleccionados.isEmpty()) {
        mj.setCodigo(2);
        mj.setMensaje("No hay productos seleccionados para activar");
        return mj;
    }

    // 2. Preparamos el SQL masivo
    String listaCodigos = codigosSeleccionados.stream()
            .map(c -> "'" + c.replace("'", "''") + "'")
            .collect(java.util.stream.Collectors.joining(", ", "(", ")"));

    String sql = "UPDATE productos SET activo = 1 WHERE codigo_barras IN " + listaCodigos;

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        int filas = ps.executeUpdate();

        if (filas > 0) {
            mj.setCodigo(1);
            mj.setMensaje("Se restauraron correctamente " + filas + " productos.");
        } else {
            mj.setCodigo(2);
            mj.setMensaje("No se pudo restaurar ningún producto.");
        }

    } catch (Exception e) {
        mj.setCodigo(4);
        mj.setMensaje("Error al activar: " + e.getMessage());
    }

    return mj;
}
  
  public Mensaje activarProductosMasivo(java.util.List<String> codigos) {
    Mensaje mj = new Mensaje();
    
    if (codigos == null || codigos.isEmpty()) {
        mj.setCodigo(2);
        mj.setMensaje("Seleccione productos para activar");
        return mj;
    }

    // Formateamos la lista para el WHERE IN ('cod1', 'cod2')
    String listaSql = codigos.stream()
            .map(c -> "'" + c.replace("'", "''") + "'")
            .collect(java.util.stream.Collectors.joining(", ", "(", ")"));

    String sql = "UPDATE productos SET activo = 1 WHERE codigo_barras IN " + listaSql;

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        int filasAfectadas = ps.executeUpdate();

        if (filasAfectadas > 0) {
            mj.setCodigo(1);
            mj.setMensaje("Se restauraron " + filasAfectadas + " productos con éxito.");
        } else {
            mj.setCodigo(2);
            mj.setMensaje("No se encontraron productos para restaurar.");
        }

    } catch (Exception e) {
        mj.setCodigo(4);
        mj.setMensaje("Error: " + e.getMessage());
    }
    return mj;
}
  public void SeleccionarProductosVenta(JTable listaProducto, JTextField fieldCantidad,
        JTextField codigoProducto, JTextField txtBuscarProducto,
        JTextField prCosto, JTextField prVenta, JTextField descProducto,
        JScrollPane contenedorTabla, JTextField texfieldStock,
        JTextField rubro, JTextField proveedor, String seleccionador) {

    int fila = listaProducto.getSelectedRow();

    if (fila < 0) return;

    int idSeleccionado = Integer.parseInt(listaProducto.getValueAt(fila, 1).toString());
    codigoProducto.setText(String.valueOf(idSeleccionado));

    String sql = "SELECT id_producto, nombre, precio_compra, precio_venta, stock, proveedor, rubro "
               +"FROM PRODUCTOS WHERE ID_PRODUCTO = ? AND ACTIVO = 1"
;

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, idSeleccionado);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                prCosto.setText(String.valueOf(rs.getDouble("precio_compra")));
                prVenta.setText(String.valueOf(rs.getDouble("precio_venta")));
                texfieldStock.setText(String.valueOf(rs.getDouble("stock")));
                descProducto.setText(rs.getString("nombre"));
                rubro.setText(rs.getString("rubro"));
                proveedor.setText(rs.getString("proveedor"));

                txtBuscarProducto.setText(rs.getString("nombre"));
                contenedorTabla.setVisible(false);

                // 🔹 Manejo de foco
                switch (seleccionador) {
                    case "factura":
                    case "stock":
                        texfieldStock.requestFocus();
                        texfieldStock.selectAll();
                        break;

                    case "precio":
                        prCosto.requestFocus();
                        prCosto.selectAll();
                        break;

                    default:
                        texfieldStock.requestFocus();
                        texfieldStock.selectAll();
                }
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }
}

    public void pasarPreciosGuardar(JTable tbResumenVenta, JTextField codigoProducto, JTextField descripcion,
            JTextField costo, JTextField venta, JTextField fieldBuscador,
            JTextField Stock, JLabel total) {

        DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
        String codProducto = codigoProducto.getText();
        boolean verificadorDuplicado = false;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            String idExistente = (String) modelo.getValueAt(i, 0);
            if (idExistente.equals(codProducto)) {
                JOptionPane.showMessageDialog(null, "el producto ya esta registrado");
                verificadorDuplicado = true;
                return;
            }
        }

        double stocknm = Double.parseDouble(Stock.getText());

        Double ingreso = 0d;
        Double subtotal = 0d;
        String descripcionProd = descripcion.getText();
        Double prCosto = Double.parseDouble(costo.getText());
        Double prVenta = Double.parseDouble(venta.getText());
        Double diferencia = prVenta - prCosto;

        modelo.addRow(new Object[]{codProducto, descripcion.getText(), prCosto, prVenta, Stock.getText(), ingreso, subtotal});
        fieldBuscador.requestFocus();

        codigoProducto.setText("");
        descripcion.setText("");
        costo.setText("");
        venta.setText("");
        //     cantidad.setText("");
        Stock.setText("");

    }

public Mensaje guardaAjustes(JTable tbResumenVenta) {

    Mensaje mj = new Mensaje();

    String sqlInsertDetalle = "INSERT INTO stock_detalle (producto_id, kg_individual, fecha) "
            + "VALUES (?, ?,CURRENT_TIMESTAMP)";

    String sqlUpdateMaestro = "UPDATE producto SET nombre=?, precio_compra=?, precio_venta=?, "
            + "proveedor=?, rubro=?, "
            + "stock = (SELECT IFNULL(SUM(kg_individual),0) FROM stock_detalle WHERE producto_id = ?) "
            + "WHERE id_producto = ?";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement psInsert = conn.prepareStatement(sqlInsertDetalle);
         PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateMaestro)) {

        conn.setAutoCommit(false);

        int filas = tbResumenVenta.getRowCount();

        for (int i = 0; i < filas; i++) {

            int idProd = Integer.parseInt(tbResumenVenta.getValueAt(i, 0).toString());

            double kgNuevo = parseDoubleSeguro(tbResumenVenta.getValueAt(i, 5));
            double compra = parseDoubleSeguro(tbResumenVenta.getValueAt(i, 2));
            double venta = parseDoubleSeguro(tbResumenVenta.getValueAt(i, 3));

            // 🔹 Insert solo si hay KG
            if (kgNuevo != 0) {
                psInsert.setInt(1, idProd);
                psInsert.setDouble(2, kgNuevo);
                psInsert.executeUpdate();
            }

            // 🔹 Update maestro
            psUpdate.setString(1, tbResumenVenta.getValueAt(i, 1).toString());
            psUpdate.setDouble(2, compra);
            psUpdate.setDouble(3, venta);
            psUpdate.setString(4, tbResumenVenta.getValueAt(i, 6).toString());
            psUpdate.setString(5, tbResumenVenta.getValueAt(i, 7).toString());
            psUpdate.setInt(6, idProd);
            psUpdate.setInt(7, idProd);

            psUpdate.executeUpdate();
        }

        conn.commit();

        mj.setCodigo(1);
        mj.setMensaje("Stock actualizado correctamente");

        ((DefaultTableModel) tbResumenVenta.getModel()).setRowCount(0);

    } catch (Exception e) {
        mj.setCodigo(4);
        mj.setMensaje("Error: " + e.getMessage());
    }

    return mj;
}




   public Integer editarProducto(JTable tbResumenVenta) {

    int fila = tbResumenVenta.getSelectedRow();

    if (fila == -1) return -1;

    try {
        
     String codigo= tbResumenVenta.getValueAt(fila, 1).toString();
      return   obtenerIdPorCodigoBarras(codigo);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        return -1;
    }
}

   
   public int obtenerIdPorCodigoBarras(String codigo) {
    // La consulta usa los nombres exactos de tu tabla
    String sql = "SELECT id_producto FROM productos WHERE codigo_barras = ? AND activo = 1";
    
    // Asumo que tienes una clase para manejar la conexión, por ejemplo 'Conexion.conectar()'
    try (Connection con = Conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setString(1, codigo);
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                // Retorna el id_producto encontrado
                return rs.getInt("id_producto");
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al buscar el producto por código de barras: " + e.getMessage());
    }
    
    // Si no lo encuentra o hay un error, devuelve -1
    return -1;
}
   
 public ModeloProducto obtenerproducto(String numero1) {

    ModeloProducto producto = null;

    int numero;
    try {
        numero = Integer.parseInt(numero1);
    } catch (Exception e) {
        return null;
    }

    String sql = "SELECT * FROM producto WHERE id_producto=? AND activo=TRUE";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, numero);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                producto = new ModeloProducto();
                producto.setCodigo(rs.getInt("id_producto"));
                producto.setDescripcion(rs.getString("nombre"));
                producto.setPrecioCompra(rs.getDouble("precio_compra"));
                producto.setPrecioVenta(rs.getDouble("precio_venta"));
                producto.setStock(rs.getDouble("stock"));
                producto.setProveedor(rs.getString("proveedor"));
                producto.setRubro(rs.getString("rubro"));
                producto.setKgbulto(rs.getDouble("kgbulto"));
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }

    return producto;
}

   public List<Object[]> obtenerProductosParaTabla() {

    List<Object[]> lista = new ArrayList<>();

    String sql = "SELECT * FROM producto WHERE activo = 1";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Object[] fila = new Object[9];

            fila[0] = false;
            fila[1] = rs.getInt("id_producto");
            fila[2] = rs.getString("nombre");

            double costo = redondear(rs.getDouble("precio_compra"));
            double venta = redondear(rs.getDouble("precio_venta"));

            fila[3] = costo; // respaldo
            fila[4] = costo; // editable
            fila[5] = venta; // editable
            fila[6] = rs.getString("proveedor");
            fila[7] = rs.getString("rubro");
            fila[8] = venta; // respaldo

            lista.add(fila);
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
    }

    return lista;
}
   
   
   private double parseDoubleSeguro(Object valor) {
    try {
        return Double.parseDouble(valor.toString().replace(",", "."));
    } catch (Exception e) {
        return 0.0;
    }
}

private double redondear(double valor) {
    return Math.round(valor * 100.0) / 100.0;
}
    
   public Mensaje guardarCambiosMasivos(List<Object[]> listaDatos) {

    Mensaje mj = new Mensaje();

    String sql = "UPDATE producto SET precio_compra = ?, precio_venta = ? WHERE id_producto = ?";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        conn.setAutoCommit(false);

        int contador = 0;

        for (Object[] fila : listaDatos) {

            // ✔ Validación segura del checkbox
            boolean seleccionado = fila[0] != null && Boolean.TRUE.equals(fila[0]);

            if (seleccionado) {

                double costo = parseDoubleSeguro(fila[4]);
                double precio = parseDoubleSeguro(fila[5]);
                int codigo = Integer.parseInt(fila[1].toString());

                ps.setDouble(1, costo);
                ps.setDouble(2, precio);
                ps.setInt(3, codigo);

                ps.addBatch();
                contador++;
            }
        }

        if (contador > 0) {

            ps.executeBatch();
            conn.commit();

            mj.setCodigo(1);
            mj.setMensaje("¡Éxito! Se actualizaron " + contador + " productos.");

        } else {

            mj.setCodigo(3);
            mj.setMensaje("No hay productos seleccionados para guardar.");
        }

    } catch (Exception e) {

        mj.setCodigo(4);
        mj.setMensaje("Error al guardar: " + e.getMessage());
    }

    return mj;
}
public void ordenarTablaProductos(javax.swing.JTable tabla, int indiceColumna, boolean deMayorAMenor) {
    javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabla.getModel();
    int filas = modelo.getRowCount();
    if (filas <= 1) return;

    java.util.List<Object[]> listaTemporal = new java.util.ArrayList<>();
    int columnas = modelo.getColumnCount();

    for (int i = 0; i < filas; i++) {
        Object[] fila = new Object[columnas];
        for (int j = 0; j < columnas; j++) {
            fila[j] = modelo.getValueAt(i, j);
        }
        listaTemporal.add(fila);
    }

    listaTemporal.sort((o1, o2) -> {
        Object v1Obj = o1[indiceColumna];
        Object v2Obj = o2[indiceColumna];
        
        if (v1Obj == v2Obj) return 0;
        if (v1Obj == null) return 1;
        if (v2Obj == null) return -1;

        int resultado;

        // 1. 🔹 LÓGICA PARA BOOLEANOS (Columna 0 - Seleccionados)
        if (v1Obj instanceof Boolean && v2Obj instanceof Boolean) {
            resultado = Boolean.compare((Boolean) v1Obj, (Boolean) v2Obj);
        } 
        // 2. 🔹 LÓGICA PARA NÚMEROS (Precios y Stock: Columnas 3, 4 y 5)
        else if (indiceColumna == 3 || indiceColumna == 4 || indiceColumna == 5) {
            double n1 = limpiarNumeroEspecial(v1Obj.toString());
            double n2 = limpiarNumeroEspecial(v2Obj.toString());
            resultado = Double.compare(n1, n2);
        }
        // 3. 🔹 LÓGICA PARA TEXTO (Código, Descripción, Proveedor, Rubro)
        else {
            String s1 = v1Obj.toString().trim();
            String s2 = v2Obj.toString().trim();
            resultado = s1.compareToIgnoreCase(s2);
        }

        return deMayorAMenor ? -resultado : resultado;
    });

    modelo.setRowCount(0);
    for (Object[] fila : listaTemporal) {
        modelo.addRow(fila);
    }
}

/**
 * Método ultra-robusto para limpiar formatos de moneda argentina ($ 1.500,00)
 */
private double limpiarNumeroEspecial(String texto) {
    if (texto == null || texto.isEmpty()) return 0.0;
    try {
        // 1. Quitamos el signo $, espacios y puntos de MILES
        // Importante: No podemos quitar el punto si es decimal, pero en AR el punto es MILES.
        String limpio = texto.replace("$", "").replace(" ", "");
        
        // 2. Si el número tiene coma y punto (ej: 1.500,00)
        if (limpio.contains(",") && limpio.contains(".")) {
            limpio = limpio.replace(".", "").replace(",", ".");
        } 
        // 3. Si solo tiene coma (ej: 1500,00)
        else if (limpio.contains(",")) {
            limpio = limpio.replace(",", ".");
        }
        // 4. Si por alguna razón tiene puntos que no son decimales (miles)
        // Solo lo tratamos como decimal si no hay coma.
        
        return Double.parseDouble(limpio);
    } catch (Exception e) {
        return 0.0;
    }
}

class CheckBoxRenderer extends javax.swing.JCheckBox implements javax.swing.table.TableCellRenderer {
    private java.awt.Color verdeFondo, grisCebra, verdeBorde;

    public CheckBoxRenderer(java.awt.Color vFondo, java.awt.Color gCebra, java.awt.Color vBorde) {
        this.verdeFondo = vFondo;
        this.grisCebra = gCebra;
        this.verdeBorde = vBorde; // Pasamos el color del borde
        setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        setOpaque(true); 
    }

    @Override
    public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        boolean marcado = (value != null && (boolean) value);
        setSelected(marcado);
        
        // 1. LÓGICA DE COLORES
        if (isSelected) {
            setBackground(table.getSelectionBackground());
        } else if (marcado) {
            setBackground(verdeFondo);
        } else {
            // Efecto Cebra: Blanco / Gris
            setBackground(row % 2 == 0 ? java.awt.Color.WHITE : grisCebra);
        }

        // 2. 🔹 LÓGICA DE BORDES (Para que coincida con el resto de la fila)
        if (marcado && !isSelected) {
            // Aplicamos el mismo borde inferior que a las otras celdas
            setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, verdeBorde));
            setBorderPainted(true); // ¡Importante! Sin esto el JCheckBox no dibuja el borde
        } else {
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 5, 0, 5));
            setBorderPainted(false);
        }
        
        return this;
    }
}


public void refrescarPorIds(JTable tabla, java.util.List<Integer> ids) {
    if (ids.isEmpty()) return;

    // Construimos la consulta basada solo en los IDs presentes
    String sql = "SELECT p.*, prov.nombre AS nombre_prov, r.nombre AS nombre_rubro " +
                 "FROM productos p " +
                 "LEFT JOIN proveedor prov ON p.id_proveedor = prov.id_proveedor " +
                 "LEFT JOIN rubro r ON p.id_categoria = r.id_rubro " +
                 "WHERE p.id_producto IN " + ids.toString().replace("[", "(").replace("]", ")");

    // 1. Usamos el mismo código de siempre para llenar el modelo
    // (Asegúrate de llamar a tus métodos de Renderers al final para mantener el formato moneda)
    this.ejecutarConsultaYLLenarTabla(tabla, sql); 
}
    public void ejecutarConsultaYLLenarTabla(JTable tabla, String sql) {
        
        // 1. DEFINICIÓN DEL MODELO CON CHECKBOX
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Solo la columna 0 (el CheckBox) se puede editar
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0: return Boolean.class; // CheckBox
                    case 1: return Integer.class; // COD (ID)
                    case 3: // COMPRA
                    case 4: // VENTA
                    case 5: return Double.class;  // STOCK
                    default: return String.class;
                }
            }
        };

        // 2. AGREGAR COLUMNAS (Total 8)
        modelo.addColumn("SEL.");   // 0
        modelo.addColumn("COD.");   // 1
        modelo.addColumn("DESCRIPCION"); // 2
        modelo.addColumn("COMPRA"); // 3
        modelo.addColumn("VENTA");  // 4
        modelo.addColumn("STOCK");  // 5
        modelo.addColumn("PROVEEDOR"); // 6
        modelo.addColumn("RUBRO");     // 7

        tabla.setModel(modelo);

        // 3. EJECUCIÓN DEL SQL
        try (Connection conn = new Conexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    false, // 🔹 Columna 0: El CheckBox inicia desmarcado
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getDouble("stock"),
                    rs.getString("nombre_prov") != null ? rs.getString("nombre_prov") : "S/P",
                    rs.getString("nombre_rubro") != null ? rs.getString("nombre_rubro") : "S/R"
                });
            }

            // 4. APLICAR APARIENCIA (Renderers y Anchos)
            aplicarAparienciaTabla(tabla);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al llenar tabla: " + e.getMessage());
        }
    }
private void aplicarAparienciaTabla(JTable tabla) {
    // 1. Colores y Formatos
    java.awt.Color verdeBorde = new java.awt.Color(129, 199, 132);
    Color verdeFondo = new Color(200, 230, 201); // Verde más oscuro y notable
    Color verdeTexto = new Color(27, 94, 32);    // Verde bosque para el texto
    Color grisCebra = new Color(242, 242, 242);  // Gris intercalado
    java.text.NumberFormat moneda = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "AR"));

    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

    // 2. Aplicamos el Renderer al Checkbox para que también se pinte
    tabla.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer(verdeFondo, grisCebra,verdeBorde));

    // 3. Renderer Maestro para el resto de las columnas
    for (int i = 1; i < tabla.getColumnCount(); i++) {
        final int colIdx = i;
        tabla.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasF, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, isSel, hasF, row, col);
                
                boolean marcado = (boolean) t.getValueAt(row, 0);

                // --- LÓGICA DE COLORES, NEGRITA Y CEBRA ---
                if (isSel) {
                    c.setBackground(t.getSelectionBackground());
                } else if (marcado) {
                    c.setBackground(verdeFondo);
                    c.setForeground(verdeTexto);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : grisCebra);
                    c.setForeground(Color.BLACK);
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }

                // --- FORMATOS ESPECÍFICOS ---
                if (colIdx == 3 || colIdx == 4) { // Moneda
                    if (v instanceof Number) setText(moneda.format(((Number) v).doubleValue()));
                    setHorizontalAlignment(JLabel.RIGHT);
                } else if (colIdx == 5) { // Stock
                    if (v instanceof Number) {
                        double d = ((Number) v).doubleValue();
                        setText(d == (long) d ? String.format("%d", (long) d) : String.format("%.3f", d));
                    }
                    setHorizontalAlignment(JLabel.CENTER);
                } else if (colIdx == 1) { // COD
                    setHorizontalAlignment(JLabel.CENTER);
                }

                return c;
            }
        });
    }

    // 4. Bloqueo de Anchos
    tabla.getColumnModel().getColumn(1).setMinWidth(90);
    tabla.getColumnModel().getColumn(1).setMaxWidth(90);
    tabla.getColumnModel().getColumn(2).setPreferredWidth(250);
}


    public boolean actualizarMasivoPorCodigo(List<String> codigos, Map<String, Double> cambios) {
        // Validaciones iniciales
        if (codigos == null || codigos.isEmpty() || cambios == null || cambios.isEmpty()) {
            return false;
        }

        StringBuilder sql = new StringBuilder("UPDATE productos SET ");

        // 1. Lógica para PRECIO DE COMPRA (Costo)
        if (cambios.containsKey("porcCosto")) {
            // Incremento porcentual: precio * (1 + 0.10) para un 10%
            double factor = 1 + (cambios.get("porcCosto") / 100);
            sql.append("precio_compra = precio_compra * ").append(factor).append(", ");
        } else if (cambios.containsKey("fijoCosto")) {
            // Valor fijo
            sql.append("precio_compra = ").append(cambios.get("fijoCosto")).append(", ");
        }

        // 2. Lógica para PRECIO DE VENTA
        if (cambios.containsKey("porcVenta")) {
            double factor = 1 + (cambios.get("porcVenta") / 100);
            sql.append("precio_venta = precio_venta * ").append(factor).append(", ");
        } else if (cambios.containsKey("fijoVenta")) {
            sql.append("precio_venta = ").append(cambios.get("fijoVenta")).append(", ");
        }

        // 3. Lógica para STOCK
        if (cambios.containsKey("stock")) {
            sql.append("stock = ").append(cambios.get("stock")).append(", ");
        }

        // Limpieza: quitamos la última coma y espacio sobrante ", "
        if (sql.toString().endsWith(", ")) {
            sql.setLength(sql.length() - 2);
        }

        // 4. Lógica para el WHERE con Strings (codigo_barras)
        // Transformamos la lista a formato SQL: ('cod1', 'cod2', 'cod3')
        String listaCodigosSql = codigos.stream()
                .map(c -> "'" + c.replace("'", "''") + "'") // Escapamos comillas simples por seguridad
                .collect(Collectors.joining(", ", "(", ")"));
        
        sql.append(" WHERE codigo_barras IN ").append(listaCodigosSql);

        // Ejecución en la base de datos
        // Asegúrate de que 'Conexion' y 'estableceConexion()' coincidan con tu clase de conexión
        try (Connection con = new Conexion().estableceConexion();
             Statement st = con.createStatement()) {
            
            int filasAfectadas = st.executeUpdate(sql.toString());
            System.out.println("SQL Ejecutado: " + sql.toString()); // Log para depuración
            
            return filasAfectadas > 0;

        } catch (Exception e) {
            System.err.println("Error en actualización masiva: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
public void refrescarPorCodigos(javax.swing.JTable tabla, java.util.List<String> codigos) {
    // 1. Preparar el modelo
    javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabla.getModel();
    modelo.setRowCount(0);

    // 2. Crear el SQL con JOINs para traer nombres de Proveedor y Rubro
    String idsFormateados = codigos.stream()
            .map(c -> "'" + c.replace("'", "''") + "'")
            .collect(java.util.stream.Collectors.joining(", ", "(", ")"));

    // Usamos la misma lógica de JOIN que en tu método muestraProductos
    String sql = "SELECT p.*, prov.nombre AS nombre_prov, r.nombre AS nombre_rubro " +
                 "FROM productos p " +
                 "LEFT JOIN proveedor prov ON p.id_proveedor = prov.id_proveedor " +
                 "LEFT JOIN rubro r ON p.id_categoria = r.id_rubro " +
                 "WHERE p.codigo_barras IN " + idsFormateados + " AND p.activo = 1";

    try (java.sql.Connection con = new Conexion().estableceConexion();
         java.sql.Statement st = con.createStatement();
         java.sql.ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            // 3. Agregamos las 8 columnas para que coincida con el diseño
            modelo.addRow(new Object[]{
                false,                                 // 0: SEL
                rs.getString("codigo_barras"),          // 1: COD
                rs.getString("nombre"),                 // 2: DESCRIPCION
                rs.getDouble("precio_compra"),          // 3: COMPRA
                rs.getDouble("precio_venta"),           // 4: VENTA
                rs.getDouble("stock"),                  // 5: STOCK
                rs.getString("nombre_prov") != null ? rs.getString("nombre_prov") : "S/P", // 6: PROVEEDOR
                rs.getString("nombre_rubro") != null ? rs.getString("nombre_rubro") : "S/R" // 7: RUBRO
            });
        }

    } catch (java.sql.SQLException e) {
        System.err.println("Error al refrescar tabla: " + e.getMessage());
    }
}

public void muestraProductosPersistente(javax.swing.JTable tabla, int num, String palabra, String estado, java.util.List<String> seleccionada) {
    // 1. Definición del Modelo con tipos de datos correctos
    javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 0; // Solo el CheckBox es editable
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Boolean.class;   // CheckBox
                case 1: return String.class;    // COD
                case 3: case 4: case 5: return Double.class; // COMPRA, VENTA, STOCK
                default: return String.class;
            }
        }
    };

    // Agregar las 8 columnas
    modelo.addColumn("SEL.");   // 0
    modelo.addColumn("COD.");    // 1
    modelo.addColumn("DESCRIPCION"); // 2
    modelo.addColumn("COMPRA");  // 3
    modelo.addColumn("VENTA");   // 4
    modelo.addColumn("STOCK");   // 5
    modelo.addColumn("PROVEEDOR");// 6
    modelo.addColumn("RUBRO");    // 7

    tabla.setModel(modelo);

    // 2. Lógica de Filtro de Activos y Búsqueda
    int activo = "INACTIVOS".equals(estado) ? 0 : 1;
    boolean esNumero = palabra.matches("\\d+"); // Verifica si la búsqueda es numérica

    String sql = "SELECT p.*, prov.nombre AS nombre_prov, r.nombre AS nombre_rubro " +
                 "FROM productos p " +
                 "LEFT JOIN proveedor prov ON p.id_proveedor = prov.id_proveedor " +
                 "LEFT JOIN rubro r ON p.id_categoria = r.id_rubro " +
                 "WHERE p.activo = ? AND ";

    if (!esNumero) {
        sql += "p.nombre LIKE ?";
    } else {
        // Buscamos por código de barras o ID si es número
        sql += "(p.codigo_barras LIKE ? OR CAST(p.id_producto AS VARCHAR) LIKE ?)";
    }

    try (java.sql.Connection conn = Conexion.getConexion();
         java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, activo);
        ps.setString(2, "%" + palabra + "%");
        if (esNumero) ps.setString(3, "%" + palabra + "%");

        java.sql.ResultSet rs = ps.executeQuery();

        while (rs.next()) {
         
         String codActual = rs.getString("codigo_barras");
boolean marcado = seleccionada != null && seleccionada.contains(codActual);

modelo.addRow(new Object[]{
    marcado,            // 0: SIEMPRE DEBE SER BOOLEAN (SEL)
    codActual,          // 1: COD
    rs.getString("nombre"),
    rs.getDouble("precio_compra"),
    rs.getDouble("precio_venta"),
    rs.getDouble("stock"),
    rs.getString("nombre_prov"),
    rs.getString("nombre_rubro")
});
        }
ajustarAparienciaTabla(tabla);
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(null, "Error al cargar productos: " + e.getMessage());
    }
}
/**
 * Método auxiliar para aplicar los formatos que ya definimos antes
 */
public void ajustarAparienciaTabla(javax.swing.JTable tabla) {
    // --- DEFINICIÓN DE COLORES OSCUROS Y CEBRA ---
    java.awt.Color verdeFondo = new java.awt.Color(200, 230, 201); 
    java.awt.Color verdeTexto = new java.awt.Color(27, 94, 32);    
    java.awt.Color verdeBorde = new java.awt.Color(129, 199, 132); 
    java.awt.Color grisCebra = new java.awt.Color(242, 242, 242);  
    
    java.text.NumberFormat formatoMoneda = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "AR"));

    // Configuraciones estructurales corregidas (Sin el conflicto de CellSelection)
    tabla.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
    tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    tabla.setRowSelectionAllowed(true);
    tabla.setColumnSelectionAllowed(false);
    
    // Forzamos a la tabla a renderizar sus líneas de división nativas
tabla.setShowGrid(false); // Desactiva la grilla global automática
tabla.setShowHorizontalLines(true); // Activa estrictamente las horizontales
tabla.setShowVerticalLines(false);  // Oculta por completo las verticales
tabla.setGridColor(new java.awt.Color(225, 225, 225)); // Un gris muy suave para 
    // APLICAMOS EL RENDERER AL CHECKBOX (Columna 0)
    tabla.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer(verdeFondo, grisCebra, verdeBorde));

    // Margen interno de 5 píxeles para las celdas de texto
    javax.swing.border.Border margenInterno = javax.swing.BorderFactory.createEmptyBorder(0, 5, 0, 5);

    for (int i = 1; i < tabla.getColumnCount(); i++) { 
        final int colIdx = i;

        tabla.getColumnModel().getColumn(i).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                javax.swing.JLabel c = (javax.swing.JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Validación segura por si el valor en la columna 0 llega a ser null
                Object valorCheck = table.getValueAt(row, 0);
                boolean marcado = (valorCheck instanceof Boolean) ? (boolean) valorCheck : false;

                // Guardamos el borde por defecto que calcula Swing para la celda
                javax.swing.border.Border bordeOriginal = c.getBorder();

                // --- LÓGICA DE COLORES, NEGRITA Y CEBRA ---
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    // En selección dejamos el borde original intacto para que dibuje el foco correctamente
                } else if (marcado) {
                    c.setBackground(verdeFondo);
                    c.setForeground(verdeTexto); 
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD)); 
                    
                    // Combinamos un borde inferior verde con el margen interno
                    javax.swing.border.Border bordeLineaVerde = javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, verdeBorde);
                    c.setBorder(javax.swing.BorderFactory.createCompoundBorder(bordeLineaVerde, margenInterno));
                } else {
                    // EFECTO CEBRA ORIGINAL
                    c.setBackground(row % 2 == 0 ? java.awt.Color.WHITE : grisCebra);
                    c.setForeground(java.awt.Color.BLACK);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                    
                    // CORRECCIÓN CRÍTICA: Combinamos el borde de la grilla con tu margen de 5px
                    c.setBorder(javax.swing.BorderFactory.createCompoundBorder(bordeOriginal, margenInterno));
                }

                // --- FORMATOS DE TEXTO Y ALINEACIÓN ---
                if (colIdx == 3 || colIdx == 4) { // Moneda
                    if (value instanceof Number) setText(formatoMoneda.format(((Number) value).doubleValue()));
                    setHorizontalAlignment(RIGHT);
                } else if (colIdx == 1 || colIdx == 5) { // COD y STOCK
                    if (colIdx == 5 && value instanceof Number) {
                        double d = ((Number) value).doubleValue();
                        setText(d == (long) d ? String.format("%d", (long) d) : String.format("%.3f", d));
                    }
                    setHorizontalAlignment(CENTER);
                } else {
                    setHorizontalAlignment(LEFT);
                }

                return c;
            }
        });
    }

    // Anchos configurados
    tabla.getColumnModel().getColumn(0).setPreferredWidth(25);
    tabla.getColumnModel().getColumn(1).setMinWidth(110);
    tabla.getColumnModel().getColumn(1).setMaxWidth(110);
    tabla.getColumnModel().getColumn(2).setPreferredWidth(250);
}

}