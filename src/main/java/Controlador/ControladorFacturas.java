/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelos.DetalleFactura;
import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDateChooser;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import configuracion.Conexion;
import java.awt.Color;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ListSelectionModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

/**
 *
 * @author ALCIDES
 */
public class ControladorFacturas {

public void muestraFacturas(JTable tablaTotalProductos,
        String condicion, java.sql.Date desde, java.sql.Date hasta,
        Integer cliente, Integer factura, String usuario) {

    // 1. Definición del Modelo (Estructura Limpia)
    DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    modelo.addColumn("NUM");
    modelo.addColumn("CLIENTE");
    modelo.addColumn("FECHA / HORA");
    modelo.addColumn("IMPORTE");
    modelo.addColumn("PAGO");
    modelo.addColumn("VENDEDOR");
    modelo.addColumn("OBSERVACIONES");

    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // 2. Consulta SQL con Agrupamiento Seguro para H2 Database
    StringBuilder sql = new StringBuilder(
        "SELECT f.codigo, FORMATDATETIME(f.fechaFactura, 'dd-MM-yyyy HH:mm') AS fechaFactura, "
        + "f.metodopago, f.observaciones, f.montototal, "
        + "MAX(c.nombre) AS nombre_cliente, MAX(u.nombre) AS nombre_usuario " // Se usa función de agregación segura
        + "FROM factura f "
        + "INNER JOIN cliente c ON f.cod_cliente = c.codigocliente "
        + "LEFT JOIN usuario u ON f.id_usuario = u.id "
        + "WHERE f.estado = 'ACTIVA' "
    );

   if (desde != null) sql.append(" AND FORMATDATETIME(f.fechaFactura, 'yyyy-MM-dd') >= ? ");
    if (hasta != null) sql.append(" AND FORMATDATETIME(f.fechaFactura, 'yyyy-MM-dd') <= ? ");
    if (cliente != null && cliente > 0) sql.append(" AND f.cod_cliente = ? ");
// CORREGIDO: Transforma el código numérico a texto para poder usar LIKE (%número%)
if (factura != null && factura > 0) sql.append(" AND CAST(f.codigo AS VARCHAR) LIKE ? ");
    if (condicion != null && !condicion.equalsIgnoreCase("Todos")) sql.append(" AND f.metodopago = ? ");
    if (usuario != null && !usuario.isEmpty() && !usuario.equalsIgnoreCase("Todos")) {
        sql.append(" AND u.nombre LIKE ? ");
    }

    // El GROUP BY colapsa las relaciones duplicadas de forma obligatoria
    sql.append(" GROUP BY f.codigo, f.fechaFactura, f.metodopago, f.observaciones, f.montototal ");
    sql.append(" ORDER BY f.codigo DESC");


    System.out.println(sql.toString());
    
    Conexion objetoConexion = new Conexion();

    try (Connection conn = objetoConexion.estableceConexion(); 
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

         int i = 1;
        // CORRECCIÓN: Mandamos el string formateado 'yyyy-MM-dd' de forma directa al PreparedStatement
        if (desde != null) ps.setString(i++, sdf.format(desde));
        if (hasta != null) ps.setString(i++, sdf.format(hasta));
        if (cliente != null && cliente > 0) ps.setInt(i++, cliente);
      // CORREGIDO: Cambiado de setInt a setString para inyectar los comodines de búsqueda parcial
if (factura != null && factura > 0) ps.setString(i++, "%" + factura + "%");

        if (condicion != null && !condicion.equalsIgnoreCase("Todos")) ps.setString(i++, condicion);
        if (usuario != null && !usuario.isEmpty() && !usuario.equalsIgnoreCase("Todos")) {
            ps.setString(i++, "%" + usuario + "%");
        }

        // Se usa try-with-resources para cerrar el ResultSet de forma automática y segura
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("codigo"),
                    rs.getString("nombre_cliente"),
                    rs.getString("fechaFactura"),
                    formatoMoneda.format(rs.getDouble("montototal")),
                    rs.getString("metodopago"),
                    rs.getString("nombre_usuario"),
                    rs.getString("observaciones")
                });
            }
        }

        // Asignación limpia del modelo al componente gráfico de Swing
        tablaTotalProductos.setModel(modelo);
        tablaTotalProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 3. DISEÑO DE COLUMNAS (Ajuste automático)
        tablaTotalProductos.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        int[] anchosFijos = {55, 135, 110, 110, 105, 90}; 

        for (int col = 0; col < anchosFijos.length; col++) {
            TableColumn columna = tablaTotalProductos.getColumnModel().getColumn(col);
            columna.setPreferredWidth(anchosFijos[col]);
            columna.setMinWidth(anchosFijos[col]);
            columna.setMaxWidth(anchosFijos[col]); 
        }
        
        tablaTotalProductos.getColumnModel().getColumn(6).setMinWidth(50);

        // 4. DISEÑO DEL ENCABEZADO
        JTableHeader header = tablaTotalProductos.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 25));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(new Color(51, 102, 255));
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 12));
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.WHITE));
                return this;
            }
        });

        // 5. DISEÑO DE FILAS (Pintado intercalado y alineación)
        tablaTotalProductos.setRowHeight(25);
        tablaTotalProductos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setBackground(row % 2 == 0 ? new Color(242, 242, 242) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                // Alineación de datos según la columna
                if (column == 0 || column == 2 || column == 4 || column == 5) {
                    setHorizontalAlignment(JLabel.CENTER);
                } else if (column == 3) {
                    setHorizontalAlignment(JLabel.RIGHT);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                }
                return c;
            }
        });

        // Refresco del renderizador visual
        tablaTotalProductos.revalidate();
        tablaTotalProductos.repaint();

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error al cargar facturas H2: " + e.getMessage());
    }
}


public void muestraPresupuestos(JTable tablaTotalProductos,
        String condicion, java.sql.Date desde, java.sql.Date hasta,
        Integer cliente, Integer factura, String usuario) {

    // 1. Definición del Modelo (Celdas no editables)
    DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Adaptamos las cabeceras al contexto del presupuesto
    modelo.addColumn("N° PRES.");
    modelo.addColumn("CLIENTE");
    modelo.addColumn("FECHA / HORA");
    modelo.addColumn("IMPORTE");
    modelo.addColumn("PAGO");
    modelo.addColumn("VENDEDOR");
    modelo.addColumn("OBSERVACIONES");

    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    // 2. Consulta SQL adaptada a H2 Database con agregaciones anti-duplicados
    StringBuilder sql = new StringBuilder(
        "SELECT f.codigo, FORMATDATETIME(f.fechaPresupuesto, 'dd-MM-yyyy HH:mm') AS fechaPresupuesto, "
        + "f.metodopago, f.observaciones, f.montototal, "
        + "MAX(c.nombre) AS nombre_cliente, MAX(u.nombre) AS nombre_usuario " // Agregación de seguridad
        + "FROM presupuesto f " 
        + "INNER JOIN cliente c ON f.cod_cliente = c.codigocliente "
        + "LEFT JOIN usuario u ON f.id_usuario = u.id "
        + "WHERE f.estado = 'ACTIVA' "
    );

    // CORRECCIÓN CRÍTICA H2: Se usó CAST para evitar que la función DATE() rompa la app
    if (desde != null) sql.append(" AND CAST(f.fechaPresupuesto AS DATE) >= CAST(? AS DATE) ");
    if (hasta != null) sql.append(" AND CAST(f.fechaPresupuesto AS DATE) <= CAST(? AS DATE) ");
    if (cliente != null && cliente > 0) sql.append(" AND f.cod_cliente = ? ");
    if (factura != null && factura > 0) sql.append(" AND f.codigo = ? ");
    if (condicion != null && !condicion.equalsIgnoreCase("Todos")) sql.append(" AND f.metodopago = ? ");
    if (usuario != null && !usuario.isEmpty() && !usuario.equalsIgnoreCase("Todos")) {
        sql.append(" AND u.nombre LIKE ? ");
    }

    // El GROUP BY colapsa las uniones y asegura un solo registro por presupuesto en red
    sql.append(" GROUP BY f.codigo, f.fechaPresupuesto, f.metodopago, f.observaciones, f.montototal ");
    sql.append(" ORDER BY f.codigo DESC");

    System.out.println(sql.toString());
    
    Conexion objetoConexion = new Conexion();
    
    try (Connection conn = objetoConexion.estableceConexion(); 
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

        int i = 1;
        if (desde != null) ps.setString(i++, sdf.format(desde));
        if (hasta != null) ps.setString(i++, sdf.format(hasta));
        if (cliente != null && cliente > 0) ps.setInt(i++, cliente);
        if (factura != null && factura > 0) ps.setInt(i++, factura);
        if (condicion != null && !condicion.equalsIgnoreCase("Todos")) ps.setString(i++, condicion);
        if (usuario != null && !usuario.isEmpty() && !usuario.equalsIgnoreCase("Todos")) {
            ps.setString(i++, "%" + usuario + "%");
        }

        // Se usa try-with-resources para cerrar el ResultSet automáticamente en red
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("codigo"),
                    rs.getString("nombre_cliente"),
                    rs.getString("fechaPresupuesto"),
                    formatoMoneda.format(rs.getDouble("montototal")),
                    rs.getString("metodopago"),
                    rs.getString("nombre_usuario"),
                    rs.getString("observaciones")
                });
            }
        }

        // Inyección del modelo limpio a la JTable de Swing
        tablaTotalProductos.setModel(modelo);
        tablaTotalProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 3. DISEÑO DE COLUMNAS (Ajuste automático de la última columna)
        tablaTotalProductos.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        // Anchos proporcionales para: N° PRES.(0), CLIENTE(1), FECHA(2), IMPORTE(3), PAGO(4), VENDEDOR(5)
        int[] anchosFijos = {65, 135, 110, 110, 105, 90}; 

        for (int col = 0; col < anchosFijos.length; col++) {
            TableColumn columna = tablaTotalProductos.getColumnModel().getColumn(col);
            columna.setPreferredWidth(anchosFijos[col]);
            columna.setMinWidth(anchosFijos[col]);
            columna.setMaxWidth(anchosFijos[col]); 
        }
        
        // La columna 6 (OBSERVACIONES) hereda el espacio remanente de la pantalla automáticamente
        tablaTotalProductos.getColumnModel().getColumn(6).setMinWidth(50);

        // 4. DISEÑO DEL ENCABEZADO (Azul corporativo con texto blanco en negrita)
        JTableHeader header = tablaTotalProductos.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 25));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(new Color(51, 102, 255));
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 12));
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.WHITE));
                return this;
            }
        });

        // 5. DISEÑO DE FILAS (Efecto cebra e inserción de sangrías de alineación)
        tablaTotalProductos.setRowHeight(25);
        tablaTotalProductos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else {
                    c.setBackground(row % 2 == 0 ? new Color(242, 242, 242) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }

                // Ajustes de alineación de texto por columna
                if (column == 0 || column == 2 || column == 4 || column == 5) {
                    setHorizontalAlignment(JLabel.CENTER);
                } else if (column == 3) {
                    setHorizontalAlignment(JLabel.RIGHT); // Importes a la derecha
                } else {
                    setHorizontalAlignment(JLabel.LEFT);  // Textos y nombres a la izquierda
                }
                return c;
            }
        });

        // Fuerza al renderizador visual a redibujar la grilla limpia
        tablaTotalProductos.revalidate();
        tablaTotalProductos.repaint();

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error al cargar presupuestos H2: " + e.getMessage());
    }
}
public List<DetalleFactura> listarDetalle(Integer numeroFactura) {
    List<DetalleFactura> lista = new ArrayList<>();
    // Ajustamos la consulta para traer el nombre desde la tabla productos
    String sql = "SELECT d.fkfactura, p.codigo_barras, p.nombre, d.cantidad, d.precioventa, d.preciocompra " +
                 "FROM detalle d " +
                 "INNER JOIN productos p ON d.fkproducto = p.id_producto " +
                 "WHERE d.fkfactura = ?";

    try (Connection con = Conexion.getConexion(); // Cambia por tu clase de conexión
         PreparedStatement pst = con.prepareStatement(sql)) {
        
        pst.setInt(1, numeroFactura);
        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            DetalleFactura detalle = new DetalleFactura();
            
            detalle.setFkFactura(rs.getInt("fkfactura"));
            detalle.setIdProducto(rs.getString("codigo_barras"));
            detalle.setDescripcionProducto(rs.getString("nombre")); // Viene de la tabla productos
            detalle.setCantidad(rs.getBigDecimal("cantidad"));
            detalle.setPrecioVenta(rs.getBigDecimal("precioventa"));
            detalle.setPrecioCompra(rs.getDouble("preciocompra"));

            lista.add(detalle);
        }
    } catch (SQLException e) {
        System.err.println("Error al listar detalle: " + e.getMessage());
        JOptionPane.showMessageDialog(null, "Error al cargar el detalle de la factura");
    }
    return lista;
}



public void cargarComboUsuarios(JComboBox comboBox) {
    // 1. Limpiamos el combo por si tiene datos previos
    comboBox.removeAllItems();
    
    // 2. Añadimos la opción por defecto para los filtros
    comboBox.addItem("Todos");

    // 3. Consulta SQL para obtener los nombres
    String sql = "SELECT nombre FROM usuario ORDER BY nombre ASC";

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String nombre = rs.getString("nombre");
            // Evitamos agregar nombres nulos o vacíos
            if (nombre != null && !nombre.trim().isEmpty()) {
                comboBox.addItem(nombre);
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Error al cargar usuarios: " + e.getMessage());
        e.printStackTrace();
    }
}

    public class paddingRig extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            return this;
        }
    }

    public Integer verDetalle(JTable tbResumenVenta) {

        DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();

        int numero = 0;
        try {
            int indiceSelleccionado = tbResumenVenta.getSelectedRow();
            if (indiceSelleccionado != -1) {

                numero = Integer.parseInt(tbResumenVenta.getValueAt(indiceSelleccionado, 0).toString());

            } else {
                //   JOptionPane.showMessageDialog(null, "seleccione una fila para ver");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "error a seleccionar " + e.toString());
        }
        return numero;
    }

    public void ponerMaxFecha(JDateChooser calendar) {
        Calendar maxcalendar = Calendar.getInstance();
        maxcalendar.set(Calendar.HOUR_OF_DAY, 0);
        maxcalendar.set(Calendar.MINUTE, 0);
        maxcalendar.set(Calendar.SECOND, 0);
        maxcalendar.set(Calendar.MILLISECOND, 0);
        // Date hoy=maxcalendar.getTime();
        calendar.setMaxSelectableDate(maxcalendar.getTime());
    }

    public void ponerMinFecha(JDateChooser desde, JDateChooser hasta) {

        Calendar maxcalendar = desde.getCalendar();
        maxcalendar.set(Calendar.HOUR_OF_DAY, 0);
        maxcalendar.set(Calendar.MINUTE, 0);
        maxcalendar.set(Calendar.SECOND, 0);
        maxcalendar.set(Calendar.MILLISECOND, 0);
        // Date hoy=maxcalendar.getTime();
        hasta.setMinSelectableDate(maxcalendar.getTime());

    }

    public void ponerMaximaFecha(JDateChooser desde, JDateChooser hasta) {
        System.out.println(hasta.getCalendar().toString());
        if (hasta != null) {
            Calendar maxcalendar = hasta.getCalendar();
            maxcalendar.set(Calendar.HOUR_OF_DAY, 0);
            maxcalendar.set(Calendar.MINUTE, 0);
            maxcalendar.set(Calendar.SECOND, 0);
            maxcalendar.set(Calendar.MILLISECOND, 0);
            // Date hoy=maxcalendar.getTime();
            desde.setMaxSelectableDate(maxcalendar.getTime());
        }
    }
}

/*
    JTable tabla = new JTable(modelo){
        @Override
        public TableCellEditor getCellEditor(int row,int column){
            if(column==4){
            String []items =opcionesporfila.get(row);
            if(items!=null){
                return new DefaultCellEditor(new JComboBox<>(items));
            }
            }
            return super.getCellEditor(row,column);
        }
        };
        
        
        
        
        
        
        
            int contadorFilas=0;
            while (rs.next()) {
                String nombre = rs.getString("nombre");
                String fecha = rs.getString("fecha");
                Double importe = rs.getDouble("importe");
                String metodo = rs.getString("tipo");
                String factura = rs.getString("facturaafectada");
factura=factura.substring(1, factura.length()-1);
                String[] array=factura.split(",\\s*");
                for (int i = 0; i < array.length; i++) {
                    System.out.println("a"+array[i]+"a");
                }
                
                
                
                JComboBox<String> combo= new  JComboBox<>(array);
                
                modelo.addRow(new Object[]{nombre, fecha, formatoMoneda.format(importe), metodo,array[0]});
             opcionesporfila.put(contadorFilas, array);
            }
            tablaTotalProductos.setModel(modelo);
tablaTotalProductos.getColumnModel().getColumn(4).setCellEditor(new ComboPorFilaEditor(opcionesporfila));
 */
