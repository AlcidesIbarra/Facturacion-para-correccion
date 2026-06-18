/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Formularios.FormVenta;
import Formularios.ModeloFactura;
import Modelos.Mensaje;
import Modelos.SesionUsuario;
import com.toedter.calendar.JDateChooser;
import configuracion.Conexion;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Panel;
import java.awt.TextField;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDesktopPane;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.PopupFactory;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 *
 * @author ALCIDES
 */
public class ControladorVenta {

    
 
    public void buscarNumeroFactura(JTextField factura, JTextField fechaField) {

        LocalDateTime hoy = LocalDateTime.now();
        ZoneId defalutZone = ZoneId.systemDefault();
        Instant instancia = hoy.atZone(defalutZone).toInstant();

        java.util.Date timeHoy = Date.from(instancia);

        Calendar calendario = Calendar.getInstance();
        calendario.setTime(timeHoy);

        int diaSemana = calendario.get(Calendar.DAY_OF_WEEK);
        String[] diaSe = {"Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "sabado"};
        String nombreDia = diaSe[diaSemana - 1];
        SimpleDateFormat formatoFecha = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy");
        String FechaFormateada = formatoFecha.format(timeHoy);
        fechaField.setText(FechaFormateada);

    Conexion objetoConexion = new Conexion();
        String consulta = "select MAX(codigo)as codigo from factura;";

        try {
            PreparedStatement ps = objetoConexion.estableceConexion().prepareStatement(consulta);

            ResultSet rs = ps.executeQuery();
            int facturaNumero = 0;

            while (rs.next()) {
                facturaNumero = (rs.getInt("codigo"));
                facturaNumero = facturaNumero + 1;
            }
            int longitud = 8;
            String resultado = String.format("%0" + longitud + "d", facturaNumero);
            factura.setText(resultado);

        } catch (Exception e) {
            ////tratar exepcionnnnnnnnnn
            //   JOptionPane.showMessageDialog(null, "no anda we" + e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }

    }

public boolean buscarProducto(JTextField datoBuscar, JTable listaSugerencias, JScrollPane contenedorTabla, String activos) {
    boolean retorno = false;
    Conexion objetoConexion = new Conexion();
    
    DefaultTableModel modelo = new DefaultTableModel(new Object[]{"descripcion", "id"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    
    String textoBusqueda = datoBuscar.getText().trim();
    int estadoActivo = activos.equalsIgnoreCase("ACTIVOS") ? 1 : 0;
    boolean esNumerico = textoBusqueda.matches("\\d+"); 

    // Usamos el bloque try-with-resources para asegurar el cierre de sockets de red en H2
    try (java.sql.Connection conectar = objetoConexion.estableceConexion()) {
        if (textoBusqueda.isEmpty()) {
            contenedorTabla.setVisible(false);
            return false;
        }

        String consulta;
        if (!esNumerico) {
            // CORRECCIÓN CRÍTICA H2: Se cambió 'LIKE' por 'ILIKE' para ignorar mayúsculas y minúsculas de forma nativa
            consulta = "SELECT id_producto, nombre, precio_compra, precio_venta, stock "
                     + "FROM productos WHERE nombre ILIKE ? AND activo = ? LIMIT 18;";
        } else {
            consulta = "SELECT id_producto, nombre, precio_compra, precio_venta, stock "
                     + "FROM productos WHERE CAST(codigo_barras AS VARCHAR) LIKE ? AND activo = ? LIMIT 18;";
        }

        try (java.sql.PreparedStatement ps = conectar.prepareStatement(consulta)) {
            // Pasamos el texto de búsqueda normal; ILIKE se encargará de emparejar "yogurt", "Yogurt" o "YOGURT"
            ps.setString(1, "%" + textoBusqueda + "%");
            ps.setInt(2, estadoActivo);
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                int contadorFilas = 0;
                while (rs.next()) {
                    retorno = true;
                    long id = rs.getLong("id_producto");
                    String nombre = rs.getString("nombre");
                    
                    modelo.addRow(new Object[]{nombre, id});
                    contadorFilas++;
                }

                if (retorno) {
                    listaSugerencias.setModel(modelo);
                    
                    int altoFila = listaSugerencias.getRowHeight();
                    if (altoFila <= 0) altoFila = 20; 

                    int nuevoAlto = (contadorFilas * altoFila) + 5;
                    
                    listaSugerencias.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 0));
                    
                    if (listaSugerencias.getColumnCount() > 1) {
                        listaSugerencias.getColumnModel().getColumn(1).setMinWidth(0);
                        listaSugerencias.getColumnModel().getColumn(1).setMaxWidth(0);
                        listaSugerencias.getColumnModel().getColumn(1).setPreferredWidth(0);
                    }

                    contenedorTabla.setSize(contenedorTabla.getWidth(), nuevoAlto);
                    contenedorTabla.setVisible(true);
                    contenedorTabla.revalidate();
                    contenedorTabla.repaint();
                } else {
                    contenedorTabla.setVisible(false);
                }
            }
        }
        
    } catch (Exception e) {
        new Alerta("Error SQL: " + e.getMessage(), new java.awt.Color(231, 76, 60), null);
        e.printStackTrace();
    }
    return retorno;
}


 public Mensaje SeleccionarProductosVentaFocusLost(JTable listaProducto, JTextField fieldCantidad,
            JTextField codigoProducto, JTextField txtBuscarProducto,
             JTextField prVenta, JTextField codCliente,
            JScrollPane contenedorTabla, JTextField texfieldStock,
            JLabel descripcionProd, int verificador) {

        DefaultTableModel modelo = new DefaultTableModel();
        Conexion objetoConexion = new Conexion();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

        // 🔹 CORRECCIÓN H2: Se cambió productos.ACTIVO != 0 por productos.activo != 0
        String consulta = "SELECT * FROM PRODUCTOS WHERE CODIGO_BARRAS = ? AND ACTIVO != 0";

        // Usamos try-with-resources para asegurar el cierre correcto de los canales SQL en H2
        try (Connection con = objetoConexion.estableceConexion();
             PreparedStatement ps = con.prepareStatement(consulta)) {
        
            ps.setString(1, txtBuscarProducto.getText());
            
            try (ResultSet rs = ps.executeQuery()) {
                Double diferido = null;
                String descripcion = null;
                Double Stock = null;
                String CodigoBarras = null;

                if (!rs.isBeforeFirst()) {
                    codigoProducto.setText("");
                    prVenta.setText("");
                    texfieldStock.setText("");
                    fieldCantidad.setText("");
                    descripcionProd.setText("");
                } else {
                    while (rs.next()) {
                        diferido = rs.getDouble("precio_venta");
                        CodigoBarras = rs.getString("codigo_barras");
                        descripcion = rs.getString("nombre");
                        Stock = rs.getDouble("stock");
                    }
                    
                    fieldCantidad.setText("1");
                    codigoProducto.setText(CodigoBarras);
                    prVenta.setText(formatoMoneda.format(diferido));
                    texfieldStock.setText(Stock != null ? Stock.toString() : "0");
                    descripcionProd.setText(descripcion);
                    txtBuscarProducto.setText(descripcion);
                    contenedorTabla.setVisible(false);
                }
            }
         
        } catch (Exception e) {
            e.printStackTrace(); // Muestra el rastro completo en la consola de NetBeans
            JOptionPane.showMessageDialog(null, "26 ERROR: CONTACTE AL ADMINISTRADOR: " + e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }
        return null;
    }


 public Mensaje SeleccionarProductosVenta(JTable listaProducto, JTextField fieldCantidad,
        JTextField codigoProducto, JTextField txtBuscarProducto,
       JTextField prVenta, JTextField codCliente,
        JScrollPane contenedorTabla, JTextField texfieldStock,
        JLabel descripcionProd, int verificador) {

 Conexion objetoConexion = new Conexion();
    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

    // CAMBIO CLAVE: Usamos Long para soportar 13 dígitos
    Long idSelected = 0L; 
    int fila = listaProducto.getSelectedRow();

    try {
        // --- DETERMINAR EL ID A BUSCAR ---
        if (verificador == 1) { // Desde el buscador de texto
            if (!txtBuscarProducto.getText().trim().isEmpty()) {
                try {
                    idSelected = Long.parseLong(txtBuscarProducto.getText().trim());
                    fila = 0; // Forzamos entrada al proceso
                } catch (NumberFormatException e) {
                    limpiarCampos(codigoProducto, prVenta, texfieldStock, txtBuscarProducto, fieldCantidad, descripcionProd);
                    return null;
                }
            }
        } else if (verificador == 2 || verificador == 4) { // Desde campo código directo
            idSelected = Long.parseLong(codigoProducto.getText().trim());
            fila = 0;
        } else { // Desde la tabla de sugerencias
            if (fila >= 0) {
                idSelected = Long.parseLong(listaProducto.getValueAt(fila, 1).toString());
            }
        }

        // --- PROCESO DE BÚSQUEDA EN BASE DE DATOS ---
        if (fila >= 0 && idSelected > 0) {
            // Consulta corregida (ajusta 'codigoproducto' o 'id_producto' según tu DB)
            String consulta = "SELECT * FROM productos WHERE id_producto = ? AND activo = 1";
            
            Connection conn = objetoConexion.estableceConexion();
            PreparedStatement ps = conn.prepareStatement(consulta);
            ps.setLong(1, idSelected); // USAR setLong
            
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Asignación de datos
                String barras=rs.getString("codigo_barras");
                double precioVenta = rs.getDouble("precio_venta");
                double precioCompra = rs.getDouble("precio_compra");
                String descripcion = rs.getString("nombre"); // Cambia a "nombre" si así está en tu DB
           
            

                // Llenado de interfaz
                codigoProducto.setText(String.valueOf(barras));
                descripcionProd.setText(descripcion);
                txtBuscarProducto.setText(descripcion);
    double stock = rs.getDouble("stock");
DecimalFormat df = new DecimalFormat("0.##"); 
texfieldStock.setText(df.format(stock));
             
                
                // Formato moneda
            
                prVenta.setText(formatoMoneda.format(precioVenta));

                contenedorTabla.setVisible(false);
                
           if (verificador != 1) {
    // 🔹 SOLO seteamos "1" si el usuario NO puso una cantidad manual (asterisco)
    if (fieldCantidad.getText().trim().isEmpty() || fieldCantidad.getText().equals("1")) {
        fieldCantidad.setText("1");
    }
    fieldCantidad.requestFocus();
}
            } else {
                limpiarCampos(codigoProducto, prVenta, texfieldStock, txtBuscarProducto, fieldCantidad, descripcionProd);
            }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error en Selección: " + e.getMessage());
    } finally {
        objetoConexion.cerrarConexion();
    }
    return null;
}

// Método auxiliar para evitar repetir código de limpieza
private void limpiarCampos(Object... componentes) {
    for (Object c : componentes) {
        if (c instanceof JTextField) {
            ((JTextField) c).setText("");
        } else if (c instanceof JLabel) {
            ((JLabel) c).setText("");
        }
    }
}

    public double versaldosCliente(JTextField codCliente) {
        Double saldo = 0d;
        if (!codCliente.getText().equals("1")) {
            if (codCliente.getText().equals("")) {
                return saldo;
            } else {
                int cliente = Integer.parseInt(codCliente.getText());

                LocalDateTime hoy = LocalDateTime.now();
                ZoneId defalutZone = ZoneId.systemDefault();
                Instant instancia = hoy.atZone(defalutZone).toInstant();

                java.util.Date timeHoy = Date.from(instancia);

             Conexion objetoConexion = new Conexion();
                Integer dias = 0;
String consultaHabilitado = "SELECT f.montototal, f.codigo, f.acuenta, f.fechaFactura, "
        + "c.codigocliente, c.nombre, c.diaspago, f.posteriores, "
        + "(f.montototal - f.adelanto) AS saldo FROM factura AS f " // CORREGIDO: Resta numérica limpia sin el booleano posteriores
        + "INNER JOIN cliente AS c ON f.cod_cliente = c.codigocliente "
        + "WHERE f.pagado = FALSE AND f.estado = 'ACTIVA' AND f.cod_cliente = ? "
        + "AND DATEADD('DAY', c.diaspago, PARSEDATETIME(f.fechaFactura, 'yyyy-MM-dd HH:mm:ss')) < CURRENT_DATE;"; // CORREGIDO: Suma de días nativa H2


                try {

                    PreparedStatement ps2 = objetoConexion.estableceConexion().prepareStatement(consultaHabilitado);

                    ps2.setInt(1, cliente);
                    ResultSet rs1 = ps2.executeQuery();

                    while (rs1.next()) {

                        saldo = saldo + rs1.getDouble("saldo");
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "28 ERROR: CONTACTE AL ADMINISTARDOR:" + e.toString());
                } finally {
                    objetoConexion.cerrarConexion();
                }

            }
        }
        return saldo;
    }

    public Mensaje pasarPreciosEditar(JTable tbResumenVenta, JTextField codigoProducto, JTextField descripcion,
            JTextField costo, JTextField venta, JTextField cantidad, JTextField fieldBuscador,
            JTextField Stock, JCheckBox negativo, JCheckBox saldo,
            JLabel deuda, JTextField limite, JLabel total,
            JTextField codCliente, JLabel labelDescripcion, JCheckBox cuentaVencida, JLabel kgBulto) {
        Double vencido = versaldosCliente(codCliente);
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

        //  versaldosCliente(Integer.parseInt(codCliente.getText()));
        DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
        String codProducto = codigoProducto.getText();

        Double cantidadnm = Double.parseDouble(cantidad.getText());
        Double stocknm = Double.parseDouble(Stock.getText());
        System.out.println(stocknm + "stock comparar");
        BigDecimal versifactura = new BigDecimal("0.0");
        BigDecimal totalFacturado;
        BigDecimal cantidadFacturar;
        BigDecimal prVentaver;
        BigDecimal saldoDisp;
        BigDecimal limiteDisp;
        boolean verificadorSsaldo = false;

        if (deuda.getText().equalsIgnoreCase("----")) {
            verificadorSsaldo = true;
        } else {

            //  try {
            try {

                totalFacturado = new BigDecimal(total.getText().substring(2).replace(".", "").replace(",", "."));
            } catch (Exception e) {
                totalFacturado = new BigDecimal("0.0");

            }

            cantidadFacturar = new BigDecimal(cantidad.getText());
            prVentaver = new BigDecimal(venta.getText().substring(2).replace(".", "").replace(",", "."));
            saldoDisp = new BigDecimal(deuda.getText().substring(2).replace(".", "").replace(",", "."));
            limiteDisp = new BigDecimal(limite.getText().substring(2).replace(".", "").replace(",", "."));

            versifactura = totalFacturado.add((cantidadFacturar.multiply(prVentaver)).add(saldoDisp));
            BigDecimal producto = cantidadFacturar.multiply(prVentaver);

            // versifactura = totalFacturado + (cantidadFacturar * prVentaver) + saldoDisp;    
            int numero = 0;
            numero = versifactura.compareTo(limiteDisp);

            if (numero < 0) {
                verificadorSsaldo = true;
            } else {
                verificadorSsaldo = false;
            }

            //  } catch (Exception e) {
            //    verificadorSsaldo = false;
            //    }
        }

        //||
        if (cuentaVencida.isSelected() || vencido <= 0) {

            if (verificadorSsaldo == true || saldo.isSelected()) {

                if (cantidadnm <= stocknm || negativo.isSelected()) {

                    String descripcionProd = labelDescripcion.getText();
                    //  Double prCosto = Double.parseDouble(costo.getText());
                    BigDecimal prCosto = new BigDecimal(costo.getText().substring(2).replace(".", "").replace(",", "."));
                    BigDecimal prVenta = new BigDecimal(venta.getText().substring(2).replace(".", "").replace(",", "."));

                    /// Double prVenta = Double.parseDouble(venta.getText());
                    //  Double diferencia = prVenta - prCosto;
                    BigDecimal diferencia = prVenta.subtract(prVenta);

                    BigDecimal cantidadComprada = new BigDecimal(cantidad.getText());

                    BigDecimal subtotal = cantidadComprada.multiply(prVenta);

                    limpiarCamposFacturacion(fieldBuscador, codigoProducto,
                           venta, cantidad, Stock, labelDescripcion);
                    /*
                    codigoProducto.setText("");
                    descripcion.setText("");
                    costo.setText("");
                    venta.setText("");
                    cantidad.setText("");
                    Stock.setText("");
                    labelDescripcion.setText("");
                     */
                    modelo.addRow(new Object[]{codProducto, descripcionProd,
                        formatoMoneda.format(prCosto), cantidadComprada,
                        formatoMoneda.format(prVenta), formatoMoneda.format(subtotal)});
                    fieldBuscador.requestFocus();
                    //la hace no editable
                    /*
                    for (int i = 0; i < tbResumenVenta.getColumnCount(); i++) {
                        Class<?> colClas = tbResumenVenta.getColumnClass(i);
                        tbResumenVenta.setDefaultEditor(colClas, null);
                    }
                     */
                    int fila = tbResumenVenta.getRowCount();
                    int columnas = tbResumenVenta.getColumnCount();
                    Object[][] matriz = new Object[fila][columnas];
                    for (int i = 0; i < fila; i++) {
                        for (int j = 0; j < columnas; j++) {
                            matriz[i][j] = tbResumenVenta.getValueAt(i, j);
                        }
                    }
                    String[] nColumnas = new String[columnas];
                    for (int j = 0; j < columnas; j++) {
                        nColumnas[j] = tbResumenVenta.getColumnName(j);
                    }

                    DefaultTableModel mimodelo = new DefaultTableModel(matriz, nColumnas) {
                        @Override
                        public boolean isCellEditable(int row, int col) {

                            return false;
                        }
                    };

                    tbResumenVenta.setModel(mimodelo);

                } else {
                    Mensaje mj = new Mensaje();
                    mj.setCodigo(3);
                    mj.setMensaje("No tienes stock sificiente de " + descripcion.getText() + " para facturar");
                    //   JOptionPane.showMessageDialog(null, "No tienes stock sificiente de " + descripcion.getText() + " para facturar");

                    ControladorAdministracion ca = new ControladorAdministracion();
                    Stock.setEditable(true);
                    Color color = ca.retornatexField();
                    System.out.println(color.getRed() + "color");
                    Stock.setBackground(ca.retornatexField());

                    return mj;
                }

            } else {
                //  JOptionPane.showMessageDialog(null, "El cliente superó el monto disponible para facturar");
                Mensaje mj = new Mensaje();
                mj.setCodigo(3);
                mj.setMensaje("El cliente superó el monto disponible para facturar");
                limite.setEditable(true);
                return mj;
            }

        } else {
            if (vencido > 0) {
                //  JOptionPane.showMessageDialog(null, "el cliente registra un saldo vencido de: " + vencido);
                Mensaje mj = new Mensaje();
                mj.setCodigo(3);
                mj.setMensaje("el cliente registra un saldo vencido de: " + vencido);

                return mj;
            }
        }
        return null;
    }


  public Mensaje pasarPreciosGuardar(JTable tabla, JTextField txtCodBarras, JLabel lblNombre, 
        JTextField txtPrecioCompra, JTextField txtPrecioVenta, JTextField txtCantPedida, 
        JTextField txtBuscador, JTextField txtStockActual, JCheckBox chkPermitirNegativo, 
        JCheckBox chkSobreSaldo, JLabel lblDeuda, JTextField txtLimite, JLabel lblTotalFactura, 
        JTextField txtCodCli, JCheckBox chkCtaVencida, int indiceEditar, String modoPago,Container parent) {
    
    try {
        NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        ControladorAdministracion ca = new ControladorAdministracion();
        DAO.DaoProducto dao = new DAO.DaoProducto();
        
        BigDecimal cantPedida = new BigDecimal(txtCantPedida.getText().replace(",", "."));
        BigDecimal stockDisponible = new BigDecimal(txtStockActual.getText().replace(".", "").replace(",", "."));
        BigDecimal precioVenta = limpiarPrecio(txtPrecioVenta.getText());
        String codigoNuevo = txtCodBarras.getText().trim();

        // 1. VALIDACIÓN DE STOCK
        if (cantPedida.compareTo(stockDisponible) > 0 && !chkPermitirNegativo.isSelected()) {
            txtStockActual.setEditable(true);
            txtStockActual.setBackground(ca.retornatexField());
            SwingUtilities.invokeLater(() -> { txtStockActual.requestFocusInWindow(); txtStockActual.selectAll(); });
            return new Mensaje(3, "Stock insuficiente");
        }

        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        
        // 2. BUSCAR SI EL PRODUCTO YA EXISTE (PARA SUMAR O EDITAR)
        int filaExistente = -1;
        if (indiceEditar == -1) {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (modelo.getValueAt(i, 0).toString().equals(codigoNuevo)) {
                    filaExistente = i;
                    break;
                }
            }
        }

        // 3. ACTUALIZAR O INSERTAR PRODUCTO (A precio lleno siempre)
        BigDecimal subtotal = cantPedida.multiply(precioVenta);
        
        if (indiceEditar != -1) {
            actualizarFila(modelo, indiceEditar, codigoNuevo, lblNombre.getText(), cantPedida, precioVenta, subtotal, moneda);
        } else if (filaExistente != -1) {
            BigDecimal cantAnterior = new BigDecimal(modelo.getValueAt(filaExistente, 2).toString());
            BigDecimal nuevaCant = cantAnterior.add(cantPedida);
            actualizarFila(modelo, filaExistente, codigoNuevo, lblNombre.getText(), nuevaCant, precioVenta, nuevaCant.multiply(precioVenta), moneda);
        } else {
            modelo.addRow(new Object[]{codigoNuevo, lblNombre.getText(), cantPedida, moneda.format(precioVenta), moneda.format(subtotal)});
        }

        // 4. EL SECRETO: RECALCULAR TODO EL DESCUENTO GLOBAL
        // Este método debe ser el que te pasé con la lógica de Map y Set para Combos
        actualizarFilaDescuentosGlobal(modelo, moneda,parent);

        // 5. RECALCULAR TOTAL GENERAL Y LIMPIAR
        recalcularTotalFactura(tabla, lblTotalFactura, moneda);
        limpiarCamposFacturacion(txtBuscador, txtCodBarras, txtPrecioVenta, txtCantPedida, txtStockActual, lblNombre);
        
        return null;

    } catch (Exception e) {
        e.printStackTrace(); // Esto te mostrará el error real en la consola
        return new Mensaje(3, "Error: " + e.getMessage());
    }
}

    
    private void recalcularTotalFactura(JTable tabla, JLabel lblTotal, NumberFormat moneda) {
    BigDecimal total = BigDecimal.ZERO;
    for (int i = 0; i < tabla.getRowCount(); i++) {
        // Limpiamos el formato moneda del subtotal de cada fila
        BigDecimal subtotalFila = limpiarPrecio(tabla.getValueAt(i, 4).toString());
        total = total.add(subtotalFila);
    }
    lblTotal.setText(moneda.format(total));
}

// Método auxiliar para actualizar las filas de productos
private void actualizarFila(DefaultTableModel modelo, int fila, String cod, String nom, BigDecimal cant, BigDecimal precio, BigDecimal sub, NumberFormat moneda) {
    modelo.setValueAt(cod, fila, 0);
    modelo.setValueAt(nom, fila, 1);
    modelo.setValueAt(cant, fila, 2);
    modelo.setValueAt(moneda.format(precio), fila, 3);
    modelo.setValueAt(moneda.format(sub), fila, 4);
}
private String ultimaAlertaEnviada = ""; // Variable a nivel de clase para no repetir alertas



private void actualizarFilaDescuentosGlobal(DefaultTableModel modelo, NumberFormat moneda,Container parent) {
    BigDecimal totalDescuento = BigDecimal.ZERO;
    DAO.DaoProducto dao = new DAO.DaoProducto();
    int filaDescuento = -1;
    Set<String> nombresAplicados = new HashSet<>();

    // 1. Limpiamos rastros anteriores del modelo para evitar cálculos sobre filas viejas
    Map<String, BigDecimal> productosEnTabla = new HashMap<>();
    for (int i = 0; i < modelo.getRowCount(); i++) {
        String cod = modelo.getValueAt(i, 0).toString().trim();
        if (cod.equals("DESC-OFERTA")) {
            filaDescuento = i;
            continue;
        }
        productosEnTabla.put(cod, new BigDecimal(modelo.getValueAt(i, 2).toString()));
    }

    // Usamos este Set para asegurarnos de que CADA ID de oferta se procese UNA SOLA VEZ por llamado
    Set<Integer> ofertasYaCalculadasEnEstaVuelta = new HashSet<>();

    // 2. Procesamos filas
    for (int i = 0; i < modelo.getRowCount(); i++) {
        String cod = modelo.getValueAt(i, 0).toString().trim();
        if (cod.equals("DESC-OFERTA")) continue;

        Map<String, Object> of = dao.obtenerOfertaVigente(cod);
        if (of == null) continue;

        String tipo = of.get("tipo").toString();
        Integer idOf = (Integer) of.get("id");
        
        // --- EVITAR DUPLICADOS ---
        // Si esta oferta (Promo o Combo) ya sumó descuento en esta vuelta, la saltamos
        if (ofertasYaCalculadasEnEstaVuelta.contains(idOf) && !tipo.equals("DESCUENTO")) {
            continue; 
        }

        String nombreOf = of.get("nombre").toString();
        BigDecimal v1 = new BigDecimal(of.get("v1").toString());
        BigDecimal v2 = new BigDecimal(of.get("v2").toString());
        BigDecimal cant = productosEnTabla.get(cod);
        BigDecimal precioU = limpiarPrecio(modelo.getValueAt(i, 3).toString());

        if (tipo.equals("PROMOCION")) {
            long grupos = cant.divideToIntegralValue(v1).longValue();
            BigDecimal d = BigDecimal.valueOf(grupos).multiply(v1.subtract(v2)).multiply(precioU);
            if (d.compareTo(BigDecimal.ZERO) > 0) {
                totalDescuento = totalDescuento.add(d);
                nombresAplicados.add("Promo " + nombreOf);
                ofertasYaCalculadasEnEstaVuelta.add(idOf);
            }
        } 
        else if (tipo.equals("DESCUENTO")) {
            BigDecimal d = precioU.multiply(cant).multiply(v1.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            if (d.compareTo(BigDecimal.ZERO) > 0) {
                totalDescuento = totalDescuento.add(d);
                nombresAplicados.add(nombreOf);
            }
        } 
        else if (tipo.equals("COMBO")) {
            List<String> integrantes = dao.obtenerCodigosDelCombo(cod);
            boolean comboCompleto = true;
            List<String> faltantes = new ArrayList<>();
            BigDecimal minCombos = cant;

            for (String it : integrantes) {
                if (!productosEnTabla.containsKey(it)) {
                    comboCompleto = false;
                    faltantes.add(dao.obtenerNombrePorCodigo(it));
                } else {
                    minCombos = minCombos.min(productosEnTabla.get(it));
                }
            }

            if (comboCompleto) {
                BigDecimal sumaPrecios = BigDecimal.ZERO;
                for (String it : integrantes) {
                    sumaPrecios = sumaPrecios.add(buscarPrecioEnTabla(modelo, it));
                }
                BigDecimal dCombo = (sumaPrecios.subtract(v2)).multiply(minCombos);
                totalDescuento = totalDescuento.add(dCombo);
                nombresAplicados.add("Combo " + nombreOf);
                
                // Marcamos el ID de oferta para no volver a sumar por los otros integrantes
                ofertasYaCalculadasEnEstaVuelta.add(idOf);
                
                if (!ultimaAlertaEnviada.equals("VERDE" + idOf)) {
                    new Alerta("¡COMBO ACTIVADO!: " + nombreOf, new java.awt.Color(46, 204, 113), parent);
                    ultimaAlertaEnviada = "VERDE" + idOf;
                }
            } else if (faltantes.size() == 1) {
                String msg = "SUGERENCIA: Agregá [" + faltantes.get(0) + "] para completar: " + nombreOf;
                if (!ultimaAlertaEnviada.equals(msg)) {
                    new Alerta(msg, new java.awt.Color(241, 196, 15), parent);
                    ultimaAlertaEnviada = msg;
                }
            }
        }
    }

    // 3. Actualizar la fila única de descuento
    if (totalDescuento.compareTo(BigDecimal.ZERO) > 0) {
        String detalle = String.join(" + ", nombresAplicados);
        Object[] fila = {"DESC-OFERTA", "✨ " + detalle, "-", "-", "-" + moneda.format(totalDescuento)};
        if (filaDescuento != -1) modelo.removeRow(filaDescuento);
        modelo.addRow(fila);
    } else if (filaDescuento != -1) {
        modelo.removeRow(filaDescuento);
        ultimaAlertaEnviada = ""; 
    }
}

// Método auxiliar para buscar el precio de un código ya cargado en la tabla
private BigDecimal buscarPrecioEnTabla(DefaultTableModel modelo, String codigo) {
    for (int i = 0; i < modelo.getRowCount(); i++) {
        if (modelo.getValueAt(i, 0).toString().equals(codigo)) {
            return limpiarPrecio(modelo.getValueAt(i, 3).toString());
        }
    }
    return BigDecimal.ZERO;
}


    
    
public BigDecimal limpiarPrecio(String t) {
    if (t == null || t.isEmpty() || t.contains("--")) return BigDecimal.ZERO;
    
    // Eliminamos TODO lo que no sea número, coma o guion
    // Esto borra el signo $, espacios normales y espacios invisibles (NBSP)
    String limpio = t.replaceAll("[^0-9,-]", "").replace(",", ".");
    
    try {
        if (limpio.isEmpty() || limpio.equals("-")) return BigDecimal.ZERO;
        return new BigDecimal(limpio);
    } catch (Exception e) {
        System.err.println("Error limpiando: '" + t + "' -> '" + limpio + "'");
        return BigDecimal.ZERO;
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


    

    public class paddingleft extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
            return this;
        }
    }

   public Mensaje eliminarProductoSeleccionado(JTable tbResumenVenta, Container parent) {
    DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
    int filaSeleccionada = tbResumenVenta.getSelectedRow();

    if (filaSeleccionada != -1) {
        // 1. VALIDACIÓN: Evitar que eliminen la fila de descuentos directamente
        String codigo = modelo.getValueAt(filaSeleccionada, 0).toString();
        
        if (codigo.equals("DESC-OFERTA")) {
            return new Mensaje(2, "No puedes eliminar los descuentos manualmente. "
                    + "Se eliminan solos al quitar los productos de la oferta.");
        }

        try {
            // 2. Proceso de eliminación normal
            modelo.removeRow(filaSeleccionada);
            
            // 3. ¡IMPORTANTE! Después de borrar un producto, 
            // hay que actualizar los descuentos globales por si se perdió una oferta.
            NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
            actualizarFilaDescuentosGlobal(modelo, moneda,parent);

            return null;
        } catch (Exception e) {
            return new Mensaje(3, "Error al eliminar: " + e.getMessage());
        }
    } else {
        return new Mensaje(2, "Seleccione una fila para eliminar");
    }
}


public Mensaje editarCantidadProducto(JTable tbResumenVenta,Container parent) {
    DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
    int filaSeleccionada = tbResumenVenta.getSelectedRow();

    if (filaSeleccionada != -1) {
        // Evitar editar la fila de descuentos
        if (modelo.getValueAt(filaSeleccionada, 0).toString().equals("DESC-OFERTA")) {
            return new Mensaje(2, "No se puede editar la fila de descuentos");
        }

        String codigoBarras = modelo.getValueAt(filaSeleccionada, 0).toString();
        String cantidadActual = modelo.getValueAt(filaSeleccionada, 2).toString();

        // --- CONFIGURACIÓN DEL CAMPO DE TEXTO ACORTADO ---
        JTextField txtNuevaCantidad = new JTextField(cantidadActual);
        txtNuevaCantidad.setHorizontalAlignment(JTextField.CENTER);
        // Forzamos un ancho pequeño (50 píxeles)
        txtNuevaCantidad.setPreferredSize(new java.awt.Dimension(60, 30));

        // Metemos el campo en un Panel para que el JOptionPane no lo estire
        JPanel panel = new JPanel();
        panel.add(new JLabel("Nueva cantidad:"));
        panel.add(txtNuevaCantidad);

        txtNuevaCantidad.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                txtNuevaCantidad.requestFocusInWindow();
                txtNuevaCantidad.selectAll();
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {}
            public void ancestorMoved(javax.swing.event.AncestorEvent e) {}
        });

        int opcion = JOptionPane.showConfirmDialog(null, panel, 
                "Editar Cantidad", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {
            String nuevaCantidadStr = txtNuevaCantidad.getText().trim();
            NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
            DecimalFormat df = new DecimalFormat("0.###");
            
            try {
                BigDecimal valorNuevo = new BigDecimal(nuevaCantidadStr.replace(",", "."));
                
                if (valorNuevo.compareTo(BigDecimal.ZERO) <= 0) {
                    return new Mensaje(2, "La cantidad debe ser mayor a cero");
                }

                // 1. VALIDACIÓN DE STOCK
                BigDecimal stockDisponible = BigDecimal.ZERO;
                String sql = "SELECT stock FROM productos WHERE codigo_barras = ?";
                try (Connection conn = Conexion.getConexion();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, codigoBarras);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            stockDisponible = rs.getBigDecimal("stock");
                        }
                    }
                }

                if (valorNuevo.compareTo(stockDisponible) > 0) {
                    if (stockDisponible.compareTo(BigDecimal.ZERO) <= 0) {
                        return new Mensaje(2, "No hay stock disponible.");
                    }
                    valorNuevo = stockDisponible; // Ajuste al máximo
                }

                // 2. RECALCULO DE FILA (Cantidad y Subtotal)
                // Usamos limpiarPrecio que ya maneja negativos y símbolos
                BigDecimal precioUnitario = limpiarPrecio(modelo.getValueAt(filaSeleccionada, 3).toString());
                BigDecimal nuevoSubtotal = precioUnitario.multiply(valorNuevo);

                modelo.setValueAt(df.format(valorNuevo), filaSeleccionada, 2);
                modelo.setValueAt(moneda.format(nuevoSubtotal), filaSeleccionada, 4);

                // 3. ACTUALIZAR DESCUENTOS GLOBALES
                // Esto asegura que si la nueva cantidad dispara una promo, se vea reflejado
                actualizarFilaDescuentosGlobal(modelo, moneda,parent);

                if (valorNuevo.equals(stockDisponible) && new BigDecimal(nuevaCantidadStr.replace(",", ".")).compareTo(stockDisponible) > 0) {
                    return new Mensaje(2, "Stock insuficiente. Se asignó el máximo: " + df.format(stockDisponible));
                }

                return null; 

            } catch (Exception e) {
                return new Mensaje(2, "Error de formato: Ingrese un número válido.");
            }
        }
        return null; 
    } else {
        return new Mensaje(2, "Seleccione una fila para editar");
    }
}




  public void calcularTotalAPagar(JTable tbResumenVenta, JLabel saldoDisponible, JLabel total,
        JTextField limiteCompra, JLabel deuda, String metodoPago) {
    
    DefaultTableModel modelo = (DefaultTableModel) tbResumenVenta.getModel();
    BigDecimal totalSubtotal = BigDecimal.ZERO;
    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

    // 1. Calcular el total sumando los subtotales de la tabla
    for (int i = 0; i < modelo.getRowCount(); i++) {
        Object valorCelda = modelo.getValueAt(i, 4);
        if (valorCelda != null) {
            // Usamos limpiarPrecio que maneja negativos, signos $ y espacios raros
            BigDecimal subtotalFila = limpiarPrecio(valorCelda.toString());
            totalSubtotal = totalSubtotal.add(subtotalFila);
        }
    }

    // 2. Actualizar el Label del Total
    total.setText(formatoMoneda.format(totalSubtotal));

    // 3. Lógica de Cuenta Corriente y Saldo Disponible
    if (metodoPago.equalsIgnoreCase("CUENTA CORRIENTE")) {
        try {
            BigDecimal limite = limpiarPrecio(limiteCompra.getText());
            BigDecimal saldoDeuda = limpiarPrecio(deuda.getText());
            
            BigDecimal disponible = limite.subtract(saldoDeuda.add(totalSubtotal));
            actualizarLabelSaldo(saldoDisponible, disponible, formatoMoneda);
            
        } catch (Exception e) {
            saldoDisponible.setText("Error Saldo");
        }
    }
}

// Método auxiliar para no repetir código de colores del Label
private void actualizarLabelSaldo(JLabel label, BigDecimal disponible, NumberFormat moneda) {
    if (disponible.compareTo(BigDecimal.ZERO) <= 0) {
        label.setText("SIN SALDO");
        label.setForeground(Color.white);
        label.setBackground(Color.red);
        label.setOpaque(true);
        label.setFont(new Font("serif", Font.BOLD, 14));
        label.setHorizontalAlignment(JLabel.CENTER);
    } else {
        label.setText(moneda.format(disponible));
        label.setForeground(null);
        label.setBackground(null);
        label.setOpaque(false);
        label.setFont(null);
        label.setHorizontalAlignment(JLabel.LEFT);
    }
}


public void guardarDatosConfirmar(String metodoPago, Double DineroPagado, Double importeFactura, String observaciones, Double SaldoCliente, Integer codigoCliente, JTable tbResumenVenta, JDesktopPane contenedor, JLabel mensajeador) {
    int idUsuarioActivo = SesionUsuario.getInstancia().getIdUsuario();
    if (SaldoCliente == null) SaldoCliente = 0d;
    
    // ==========================================================
    // 🔬 AUDITORÍA 1: VERIFICAR ESTADO EN LA GRILLA VISUAL (PANTALLA)
    // ==========================================================
    int totalFilasEnGrilla = tbResumenVenta.getRowCount();
    System.out.println("\n[DEBUG-1] === 🚨 INICIANDO TRANSACCIÓN DE VENTA 🚨 ===");
    System.out.println("[DEBUG-1] Hilo de ejecución activo: " + Thread.currentThread().getName());
    System.out.println("[DEBUG-1] Cantidad de filas leídas de JTable (tbResumenVenta): " + totalFilasEnGrilla);
    
    for (int x = 0; x < totalFilasEnGrilla; x++) {
        Object colCodigo = tbResumenVenta.getValueAt(x, 0);
        Object colDetalle = tbResumenVenta.getValueAt(x, 1);
        Object colCant = tbResumenVenta.getValueAt(x, 2);
        System.out.println("[DEBUG-1] -> Fila [" + x + "] | Código en Celda: " + colCodigo + " | Producto: " + colDetalle + " | Cantidad: " + colCant);
    }
    System.out.println("[DEBUG-1] =======================================================\n");

    Conexion objetoConexion = new Conexion();
    LocalDateTime hoy = LocalDateTime.now();
    DateTimeFormatter formater = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String fecha = hoy.format(formater);

    String sqlConsumidor = "INSERT INTO cliente (codigocliente, nombre, telefono, cuit, activo, limite_compra, saldo_acumulado, direccion, metodopago) " +
                           "SELECT 1, 'CONSUMIDOR FINAL', '0', '0', 1, 0.0, 0.0, 'CIUDAD', 'Contado' " +
                           "WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE codigocliente = 1)";

    String consultaFactura = "INSERT INTO factura (CODIGO, fechaFactura, cod_cliente, metodopago, observaciones, montototal, adelanto, pagado, posteriores, acuenta, estado, id_usuario) VALUES (NEXT VALUE FOR SEC_FACTURA, ?,?,?,?,?,?,?,?,?,?,?)";
    String consultaDetalle = "INSERT INTO detalle (fkfactura, fkproducto, cantidad, precioventa, preciocompra) VALUES (?,?,?,?,?)";
    String consultaStockGen = "UPDATE productos SET stock = ? WHERE id_producto = ?";
    String consultaActualizaCliente = "UPDATE cliente SET saldo_acumulado = ? WHERE codigocliente = ?";
    String consultaRegistrarPago = "INSERT INTO pagos (fecha, importe, idcliente, facturaafectada, tipo, metodo) VALUES (?,?,?,?,?,?)";
    String consultaDatosProd = "SELECT id_producto, precio_compra, stock FROM productos WHERE codigo_barras = ?";
    String consultaKardex = "INSERT INTO movimientos_inventario (id_producto, fecha_hora, tipo_movimiento, referencia_id, cantidad_entrada, cantidad_salida, stock_anterior, stock_actual, observaciones) VALUES (?,?,?,?,?,?,?,?,?)";

    Connection con = null;

    try {
        con = objetoConexion.estableceConexion();
        con.setAutoCommit(false); // Transacción limpia

        // A. ASEGURAR CONSUMIDOR FINAL 
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sqlConsumidor);
        }

        // B. CREAR ENCABEZADO DE FACTURA
        int facturaNumero = 0;
        try (PreparedStatement psFactura = con.prepareStatement(consultaFactura, Statement.RETURN_GENERATED_KEYS)) { 
            
            psFactura.setString(1, fecha);
            psFactura.setInt(2, codigoCliente);
            psFactura.setString(3, metodoPago);
            psFactura.setString(4, observaciones);
            psFactura.setDouble(5, importeFactura);
            psFactura.setDouble(6, DineroPagado);

            if (metodoPago.equalsIgnoreCase("Cuenta Corriente")) {
                double aCuenta = importeFactura - DineroPagado;
                psFactura.setBoolean(7, (aCuenta <= 0));
                psFactura.setDouble(8, 0);
                psFactura.setDouble(9, aCuenta);

                try (PreparedStatement psClie = con.prepareStatement(consultaActualizaCliente)) {
                    psClie.setDouble(1, SaldoCliente + aCuenta);
                    psClie.setInt(2, codigoCliente);
                    psClie.executeUpdate();
                }
            } else {
                psFactura.setBoolean(7, true); 
                psFactura.setDouble(8, 0);
                psFactura.setDouble(9, 0);
            }
            psFactura.setString(10, "ACTIVA");
            psFactura.setInt(11, idUsuarioActivo);
            psFactura.executeUpdate();

            try (ResultSet rsId = psFactura.getGeneratedKeys()) {
                if (rsId.next()) {
                    facturaNumero = rsId.getInt(1);
                }
            }
        }

        // ==========================================================
        // 🔬 AUDITORÍA 2: VALIDAR ID DE FACTURA GENERADO POR H2
        // ==========================================================
        System.out.println("[DEBUG-2] Factura registrada exitosamente en H2.");
        System.out.println("[DEBUG-2] ID de Factura asignado (facturaNumero): " + facturaNumero);
        if (facturaNumero == 0) {
            throw new SQLException("Error crítico de consistencia: H2 no retornó un ID válido.");
        }
        System.out.println("[DEBUG-2] Entrando de manera inminente al bucle de inserción física...\n");

        // 3. DETALLES, STOCK Y KARDEX (Inserción directa paso a paso auditada)
        try (PreparedStatement psDetalle = con.prepareStatement(consultaDetalle);
             PreparedStatement psStock = con.prepareStatement(consultaStockGen);
             PreparedStatement psGetProd = con.prepareStatement(consultaDatosProd);
             PreparedStatement psKardex = con.prepareStatement(consultaKardex)) {

            int filas = tbResumenVenta.getRowCount();
            
            // ==========================================================
            // 🔬 AUDITORÍA 3: EVALUACIÓN DE VUELTAS DEL BUCLE
            // ==========================================================
            System.out.println("[DEBUG-3] === 🔄 INICIANDO DETALLES DE VENTA (FACTURA: " + facturaNumero + ") ===");
            System.out.println("[DEBUG-3] El bucle FOR procesará estrictamente: " + filas + " iteraciones.");

            int contadorRenglonesInsertados = 0;

            for (int i = 0; i < filas; i++) {
                if (tbResumenVenta.getValueAt(i, 0) == null) {
                    System.out.println("[DEBUG-3] -> Fila [" + i + "] OMITIDA: Celda de código de barras está vacía (NULL).");
                    continue;
                }
                String codigoBarras = tbResumenVenta.getValueAt(i, 0).toString().trim();
                System.out.println("[DEBUG-3] -> Procesando iteración [" + i + "] | Código leído: " + codigoBarras);

                // --- MANEJO DE FILA DE DESCUENTO ---
                if (codigoBarras.equals("DESC-OFERTA")) {
                    double montoDescuento = limpiarPrecio(tbResumenVenta.getValueAt(i, 4).toString()).doubleValue();
                    
                    psDetalle.setInt(1, facturaNumero);
                    psDetalle.setLong(2, 0); 
                    psDetalle.setDouble(3, 1); 
                    psDetalle.setDouble(4, montoDescuento); 
                    psDetalle.setDouble(5, 0); 
                    psDetalle.executeUpdate(); 
                    
                    contadorRenglonesInsertados++;
                    System.out.println("[DEBUG-3] -> [OK] Fila de DESCUENTO insertada físicamente.");
                    continue; 
                }

                // --- MANEJO DE PRODUCTOS NORMALES ---
                double cantidadVendida = Double.parseDouble(tbResumenVenta.getValueAt(i, 2).toString().replace(",", "."));
                double precioVenta = limpiarPrecio(tbResumenVenta.getValueAt(i, 3).toString()).doubleValue();

                psGetProd.setString(1, codigoBarras);
                try (ResultSet rsP = psGetProd.executeQuery()) {
                    if (rsP.next()) {
                        long idRealProducto = rsP.getLong("id_producto");
                        double precioCompra = rsP.getDouble("precio_compra");
                        double stockAnterior = rsP.getDouble("stock");
                        double stockNuevo = stockAnterior - cantidadVendida;

                        // Insertar Detalle
                        psDetalle.setInt(1, facturaNumero);
                        psDetalle.setLong(2, idRealProducto);
                        psDetalle.setDouble(3, cantidadVendida);
                        psDetalle.setDouble(4, precioVenta);
                        psDetalle.setDouble(5, precioCompra);
                        psDetalle.executeUpdate(); 

                        // Actualizar Stock
                        psStock.setDouble(1, stockNuevo);
                        psStock.setLong(2, idRealProducto);
                        psStock.executeUpdate(); 

                        // Insertar Kardex
                        psKardex.setLong(1, idRealProducto);
                        psKardex.setString(2, fecha);
                        psKardex.setString(3, "VENTA");
                        psKardex.setInt(4, facturaNumero);
                        psKardex.setDouble(5, 0); 
                        psKardex.setDouble(6, cantidadVendida); 
                        psKardex.setDouble(7, stockAnterior);
                        psKardex.setDouble(8, stockNuevo);
                        psKardex.setString(9, "Venta Factura N° " + facturaNumero);
                        psKardex.executeUpdate(); 

                        contadorRenglonesInsertados++;
                        System.out.println("[DEBUG-3] -> [OK] Producto ID [" + idRealProducto + "] grabado. Stock ant: " + stockAnterior + " | Nuevo: " + stockNuevo);
                    } else {
                        System.out.println("[DEBUG-3] -> [⚠️ ADVERTENCIA] Código [" + codigoBarras + "] no existe en la tabla de productos.");
                    }
                }
            }
            System.out.println("[DEBUG-3] === FIN DEL BUCLE. Total renglones físicos enviados a H2: " + contadorRenglonesInsertados + " ===\n");
        }

        // 4. REGISTRAR PAGO (Si aplica)
        if (DineroPagado > 0) {
            try (PreparedStatement psPago = con.prepareStatement(consultaRegistrarPago)) {
                psPago.setString(1, fecha);
                psPago.setDouble(2, DineroPagado);
                psPago.setInt(3, codigoCliente);
                psPago.setString(4, "[" + facturaNumero + "]");
                psPago.setString(5, "PAGA FACTURA DEL DIA");
                psPago.setString(6, metodoPago);
                psPago.executeUpdate();
                System.out.println("[DEBUG-4] Pago registrado en la tabla pagos por un valor de: $" + DineroPagado);
            }
        }
        
        // ==========================================================
        // 🔬 AUDITORÍA 4: COMMIT Y RENDERIZADO VISUAL
        // ==========================================================
        System.out.println("[DEBUG-4] Enviando orden de COMMIT final a H2...");
        con.commit(); 
        System.out.println("[DEBUG-4] !!! COMMIT EXITOSO !!! Los datos están salvados físicamente en el disco.");

        // Limpieza de interfaz y respuesta visual
        ((javax.swing.table.DefaultTableModel) tbResumenVenta.getModel()).setRowCount(0);
        mensajeador.setText("Venta realizada!!! - Factura Nº: " + facturaNumero);
        
        System.out.println("[DEBUG-4] Abriendo ventana visual de la factura número: " + facturaNumero);
        FormVenta fv = new FormVenta(null);
        fv.abrirvistaFactura(facturaNumero, contenedor, 0);
        System.out.println("[DEBUG-4] === 🏁 MÉTODO FINALIZADO DE FORMA IMPECABLE 🏁 ===\n");

    } catch (Exception e) {
        System.out.println("[DEBUG-ERROR] ❌ Se produjo una excepción catastrófica durante el guardado.");
        if (con != null) {
            try {
                System.out.println("[DEBUG-ERROR] Ejecutando ROLLBACK de emergencia para proteger la base de datos...");
                con.rollback();
                System.out.println("[DEBUG-ERROR] Rollback finalizado. Ningún dato corrupto fue guardado.");
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
        }
        JOptionPane.showMessageDialog(null, "Error al Guardar Venta: " + e.getMessage());
        e.printStackTrace();
    } finally {
        if (con != null) {
            try {
                con.close();
                System.out.println("[DEBUG-FINALLY] Conexión física cerrada de forma exitosa. H2 liberado para otros hilos/DBeaver.");
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }
}


public void guardarDatosPresupuesto(String metodoPago, Double importeFactura,
        String observaciones, Integer codigoCliente, JTable tbResumenVenta,
        JDesktopPane contenedor, JLabel mensajeador) {
    int idUsuarioActivo = SesionUsuario.getInstancia().getIdUsuario();
    
    Conexion objetoConexion = new Conexion();
    LocalDateTime hoy = LocalDateTime.now();
    DateTimeFormatter formater = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String fecha = hoy.format(formater);

    // 💡 VALIDACIÓN CRÍTICA: Si el cliente es null o 0, se fuerza a CONSUMIDOR FINAL (ID 1)
    if (codigoCliente == null || codigoCliente == 0) {
        codigoCliente = 1;
    }

    // CORRECCIÓN H2: Se eliminó el MERGE que rompía los índices por el insert universal condicional
    String sqlConsumidor = "INSERT INTO cliente (codigocliente, nombre, telefono, cuit, activo, limite_compra, saldo_acumulado, direccion, metodopago) " +
                           "SELECT 1, 'CONSUMIDOR FINAL', '0', '0', 1, 0.0, 0.0, 'CIUDAD', 'Contado' " +
                           "WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE codigocliente = 1)";

    // CORRECCIÓN SECUENCIA H2: Se añade NEXT VALUE FOR para asegurar el autoincremental real de presupuestos en red
    String consultaPresupuesto = "INSERT INTO presupuesto (codigo, fechaPresupuesto, cod_cliente, metodopago, observaciones, montototal, estado, id_usuario) VALUES (NEXT VALUE FOR SEC_PRESUPUESTO, ?,?,?,?,?,?,?)";
    String consultaDetallePres = "INSERT INTO detalle_presupuesto (fkpresupuesto, fkproducto, cantidad, precioventa, preciocompra) VALUES (?,?,?,?,?)";
    String consultaDatosProd = "SELECT id_producto, precio_compra FROM productos WHERE codigo_barras = ?";

    Connection con = null;

    try {
        con = objetoConexion.estableceConexion();
        con.setAutoCommit(false); // Iniciamos transacción atómica
               
        // ==========================================================
        // 🔬 BLOQUE ESPÍA PROFESIONAL: AUDITORÍA DE GRILLA POR CONSOLA
        // ==========================================================
        int totalFilasGrilla = tbResumenVenta.getRowCount();
        System.out.println("====== 🚨 INICIANDO VERIFICACIÓN DE PRESUPUESTO 🚨 ======");
        System.out.println("Cantidad de filas detectadas en la JTable: " + totalFilasGrilla);
        
        for (int x = 0; x < totalFilasGrilla; x++) {
            Object colCodigo = tbResumenVenta.getValueAt(x, 0);
            Object colDetalle = tbResumenVenta.getValueAt(x, 1);
            Object colCant = tbResumenVenta.getValueAt(x, 2);
            System.out.println("Fila [" + x + "] -> Código: " + colCodigo + " | Producto: " + colDetalle + " | Cantidad: " + colCant);
        }
        System.out.println("====================================================");
        // ==========================================================
        
        // 1. ASEGURAR CONSUMIDOR FINAL (Limpio en H2)
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sqlConsumidor);
        } 

        // 2. GUARDAR CABECERA DEL PRESUPUESTO 
        int presupuestoNumero = 0;
        try (PreparedStatement psPresupuesto = con.prepareStatement(consultaPresupuesto, Statement.RETURN_GENERATED_KEYS)) {
            
            psPresupuesto.setString(1, fecha);
            psPresupuesto.setInt(2, codigoCliente); 
            psPresupuesto.setString(3, metodoPago);
            psPresupuesto.setString(4, observaciones);
            psPresupuesto.setDouble(5, importeFactura); 
            psPresupuesto.setString(6, "ACTIVA");
            psPresupuesto.setInt(7, idUsuarioActivo);
            psPresupuesto.executeUpdate();

            // Extracción segura del ID generado por la secuencia externa en H2
            try (ResultSet rsId = psPresupuesto.getGeneratedKeys()) {
                if (rsId.next()) {
                    presupuestoNumero = rsId.getInt(1);
                }
            }
        }

        // Validación para asegurar que capturamos el consecutivo real
        if (presupuestoNumero == 0) {
            throw new SQLException("Error crítico: H2 no retornó un ID válido para el presupuesto.");
        }

        // 3. GUARDAR DETALLES (Se removió el batch por inserción directa instantánea anti-duplicados)
        try (PreparedStatement psDetalle = con.prepareStatement(consultaDetallePres);
             PreparedStatement psGetProd = con.prepareStatement(consultaDatosProd)) {

            int filas = tbResumenVenta.getRowCount();
            for (int i = 0; i < filas; i++) {
                if (tbResumenVenta.getValueAt(i, 0) == null) continue;
                String codigoBarras = tbResumenVenta.getValueAt(i, 0).toString().trim();

                // --- MANEJO DE FILA DE DESCUENTO ---
                if (codigoBarras.equals("DESC-OFERTA")) {
                    double montoDescuento = limpiarPrecio(tbResumenVenta.getValueAt(i, 4).toString()).doubleValue();
                    
                    psDetalle.setInt(1, presupuestoNumero);
                    psDetalle.setLong(2, 0); 
                    psDetalle.setDouble(3, 1); 
                    psDetalle.setDouble(4, montoDescuento); 
                    psDetalle.setDouble(5, 0); 
                    psDetalle.executeUpdate(); // <--- Inserción limpia instantánea
                    continue; 
                }

                // --- MANEJO DE PRODUCTOS NORMALES ---
                double cantidadCotizada = Double.parseDouble(tbResumenVenta.getValueAt(i, 2).toString().replace(",", "."));
                double precioVenta = limpiarPrecio(tbResumenVenta.getValueAt(i, 3).toString()).doubleValue();

                psGetProd.setString(1, codigoBarras);
                try (ResultSet rsP = psGetProd.executeQuery()) {
                    if (rsP.next()) {
                        long idRealProducto = rsP.getLong("id_producto");
                        double precioCompra = rsP.getDouble("precio_compra");

                        psDetalle.setInt(1, presupuestoNumero);
                        psDetalle.setLong(2, idRealProducto);
                        psDetalle.setDouble(3, cantidadCotizada);
                        psDetalle.setDouble(4, precioVenta);
                        psDetalle.setDouble(5, precioCompra); 
                        psDetalle.executeUpdate(); // <--- Inserción limpia instantánea
                    }
                }
            }
        }

        // Confirmar físicamente la transacción completa de forma segura
        con.commit(); 

        // Limpieza de interfaz y respuesta visual
        ((javax.swing.table.DefaultTableModel) tbResumenVenta.getModel()).setRowCount(0);
        mensajeador.setText("Presupuesto guardado!!! - N°: " + presupuestoNumero);

    } catch (Exception e) {
        if (con != null) {
            try {
                con.rollback(); // Cancelación de cambios parciales ante fallos
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
        }
        JOptionPane.showMessageDialog(null, "Error al Guardar Presupuesto: " + e.getMessage());
        e.printStackTrace();
    } finally {
        if (con != null) {
            try {
                con.close(); // Liberación de bloqueo del archivo físico de H2
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }
}

//CREATE SEQUENCE IF NOT EXISTS SEC_PRESUPUESTO START WITH (SELECT COALESCE(MAX(codigo), 0) + 1 FROM presupuesto);

public void obtenerSiguienteNumeroPresupuesto(JTextField factura, JTextField fechaField) {

        LocalDateTime hoy = LocalDateTime.now();
        ZoneId defalutZone = ZoneId.systemDefault();
        Instant instancia = hoy.atZone(defalutZone).toInstant();

        java.util.Date timeHoy = Date.from(instancia);

        Calendar calendario = Calendar.getInstance();
        calendario.setTime(timeHoy);

        int diaSemana = calendario.get(Calendar.DAY_OF_WEEK);
        String[] diaSe = {"Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "sabado"};
        String nombreDia = diaSe[diaSemana - 1];
        SimpleDateFormat formatoFecha = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy");
        String FechaFormateada = formatoFecha.format(timeHoy);
        fechaField.setText(FechaFormateada);

    Conexion objetoConexion = new Conexion();
        String consulta = "select MAX(codigo)as codigo from presupuesto;";

        try {
            PreparedStatement ps = objetoConexion.estableceConexion().prepareStatement(consulta);

            ResultSet rs = ps.executeQuery();
            int facturaNumero = 0;

            while (rs.next()) {
                facturaNumero = (rs.getInt("codigo"));
                facturaNumero = facturaNumero + 1;
            }
            int longitud = 8;
            String resultado = String.format("%0" + longitud + "d", facturaNumero);
            factura.setText(resultado);

        } catch (Exception e) {
            ////tratar exepcionnnnnnnnnn
            //   JOptionPane.showMessageDialog(null, "no anda we" + e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }

    }

 public void bloquearEdicionPrecios(int num, 
            JTextField textFieldStock, JTextField prVenta, JTextField limiteCompra) {
        Boolean editar = true;
        if (num == 1) {
            editar = false;
        }
        //  limiteCompra.setEditable(editar);
     
        textFieldStock.setEditable(editar);
        prVenta.setEditable(editar);

    }

    public void limpiarCamposFacturacion(JTextField fieldBuscador, JTextField codigoProducto, JTextField venta, JTextField cantidad,
            JTextField Stock, JLabel labelDescripcion ) {
        fieldBuscador.setText("");;
        codigoProducto.setText("");
        labelDescripcion.setText("");
     
        venta.setText("");
        cantidad.setText("");
        Stock.setText("");
        labelDescripcion.setText("");
     
    }

    public Mensaje actualizarTabla(JTable tbResumenVenta, JLabel saldoDisponible, JLabel total,
            JTextField limiteCompra, JLabel deuda) {
        Mensaje mj = new Mensaje();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

        int fila = tbResumenVenta.getRowCount();
        int columnas = tbResumenVenta.getColumnCount();
        Object[][] matriz = new Object[fila][columnas];
        for (int i = 0; i < fila; i++) {
            for (int j = 0; j < columnas; j++) {
                if (j == 4) {

                    String texto = tbResumenVenta.getValueAt(i, 5).toString();
                    //(Object) formatoMoneda.format(tbResumenVenta.getValueAt(i, 4).
                    //     toString().substring(2).replace(".", "").replace(",", "."))

                    matriz[i][j] = (Object) formatoMoneda.format(texto);
                } else {
                    matriz[i][j] = tbResumenVenta.getValueAt(i, j);
                }
            }
        }

        String[] nColumnas = new String[columnas];
        for (int j = 0; j < columnas; j++) {
            nColumnas[j] = tbResumenVenta.getColumnName(j);
        }

        DefaultTableModel mimodelo = new DefaultTableModel(matriz, nColumnas);

        tbResumenVenta.setModel(mimodelo);

        /*tbResumenVenta.setCellSelectionEnabled(true);
            tbResumenVenta.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            tbResumenVenta.changeSelection(indiceSelleccionado, 3, false, false);
            tbResumenVenta.changeSelection(indiceSelleccionado, 4, false, true);
             mj.setCodigo(1);
            mj.setMensaje("Haz doble click en el precio o cantidad a editar, al finalizar presiona ENTER");
         */
        return mj;
    }

    public Mensaje actualizarTablaCliente(JTable tbProductos, Integer codCliente, JTextField prVenta) {

     Conexion objetoConexion = new Conexion();
        DefaultTableModel modelo = (DefaultTableModel) tbProductos.getModel();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        String preciosActualizados = "";
        Mensaje mj = null;
        int contador = 0;

        try {

            for (int i = 0; i < modelo.getRowCount(); i++) {
                int idSelecte = Integer.parseInt(modelo.getValueAt(i, 0).toString());

                String consulta = "select producto.codigoproducto, producto.descripcion, producto.precio_compra,"
                        + " producto.precio_venta, producto.stock, "
                        + " producto.proveedor, producto.rubro, preciocliente.diferido, preciocliente.costoanterior from preciocliente inner join  producto "
                        + " where preciocliente.fkcliente = ? and producto.codigoproducto=? and preciocliente.fkProducto=? and  producto.activo!=FALSE";

                PreparedStatement ps = objetoConexion.estableceConexion().prepareStatement(consulta);

                ps.setInt(1, codCliente);

                ps.setInt(2, idSelecte);

                ps.setInt(3, idSelecte);

                ResultSet rs = ps.executeQuery();
                Double diferido = null;
                Double prCostoVar = null;
                String descripcion = null;
                Double cantidad = Double.parseDouble(modelo.getValueAt(i, 4).toString());

                if (rs.next()) {

                    prCostoVar = rs.getDouble("precio_compra");
                    descripcion = rs.getString("descripcion");
                    Double precioverificar = rs.getDouble("costoanterior");
                    diferido = rs.getDouble("diferido");

                    //verifico que no hayan subas
//   limiteCompra.setText(formatoMoneda.format(rs.getDouble("limite_compra")));
                    modelo.setValueAt((Object) formatoMoneda.format(diferido), i, 5);

                    if (!precioverificar.equals(prCostoVar)) {
                        mj = new Mensaje();
                        mj.setCodigo(3);
                        contador++;
                        preciosActualizados = preciosActualizados + descripcion + ", ";
                        //  mj.setMensaje("Hubo una suba, por favor verifica tus costos, Precio anterior: ";
                    }
                } else {
                    String consulta1 = "select producto.codigoproducto, producto.descripcion, producto.precio_compra,"
                            + " producto.precio_venta, producto.stock, "
                            + " producto.proveedor, producto.rubro from producto "
                            + " where codigoproducto=? and  producto.activo!=FALSE";
                    ps = objetoConexion.estableceConexion().prepareStatement(consulta1);

                    ps.setInt(1, idSelecte);
                    rs = ps.executeQuery();

                    while (rs.next()) {
                        diferido = rs.getDouble("precio_venta");
                    }

                }
                mj = new Mensaje();
                mj.setCodigo(1);
                mj.setMensaje("Se actualizaron los precios");
                modelo.setValueAt((Object) formatoMoneda.format(diferido), i, 5);
                modelo.setValueAt((Object) formatoMoneda.format(diferido * cantidad), i, 6);
            }

            if (contador > 0) {
                if (contador == 1) {
                    if (codCliente != 1) {
                        mj.setCodigo(3);
                        preciosActualizados = "Hubo una modificacion en: " + preciosActualizados + " Por favor revisa tus costos";
                        mj.setMensaje(preciosActualizados);
                        prVenta.setEditable(true);
                        //   prVenta.requestFocus();
                        ControladorAdministracion ca = new ControladorAdministracion();
                        prVenta.setBackground(ca.retornatexField());
                    }
                }
            }

        } catch (Exception e) {
            mj = new Mensaje();
            mj.setCodigo(4);
            mj.setMensaje("Error al actualizar tabla, contacta al administrador: " + e.toString());
            // JOptionPane.showMessageDialog(null, "Error al actualizar tabla, contacta al administrador: " + e.toString());
        } finally {
            objetoConexion.cerrarConexion();

        }
        return mj;
    }

    public Mensaje actualizarTablaClientePrim(JTable tbProductos, Integer codCliente) {

     Conexion objetoConexion = new Conexion();
        DefaultTableModel modelo = (DefaultTableModel) tbProductos.getModel();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));
        String preciosActualizados = "";
        Mensaje mj = null;
        int contador = 0;
        try {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                int idSelecte = Integer.parseInt(modelo.getValueAt(i, 0).toString());

                String consulta = "select producto.codigoproducto, producto.descripcion, producto.precio_compra,"
                        + " producto.precio_venta, producto.stock, "
                        + " producto.proveedor, producto.rubro, preciocliente.diferido, preciocliente.costoanterior from preciocliente inner join  producto "
                        + " where preciocliente.fkcliente = ? and producto.codigoproducto=? and preciocliente.fkProducto=? and  producto.activo!=FALSE";

                PreparedStatement ps = objetoConexion.estableceConexion().prepareStatement(consulta);

                ps.setInt(1, codCliente);

                ps.setInt(2, idSelecte);

                ps.setInt(3, idSelecte);

                ResultSet rs = ps.executeQuery();
                Double diferido = null;
                Double prCostoVar = null;
                String descripcion = null;
                Double cantidad = Double.parseDouble(modelo.getValueAt(i, 4).toString());

                if (rs.next()) {

                    prCostoVar = rs.getDouble("precio_compra");
                    descripcion = rs.getString("descripcion");
                    Double precioverificar = rs.getDouble("costoanterior");
                    diferido = rs.getDouble("diferido");
                    modelo.setValueAt((Object) formatoMoneda.format(diferido), i, 5);
                    if (!precioverificar.equals(prCostoVar)) {
                        mj = new Mensaje();
                        mj.setCodigo(3);
                        contador++;
                        preciosActualizados = preciosActualizados + descripcion + ", ";
                        //  mj.setMensaje("Hubo una suba, por favor verifica tus costos, Precio anterior: ";
                    }
                } else {
                    String consulta1 = "select producto.codigoproducto, producto.descripcion, producto.precio_compra,"
                            + " producto.precio_venta, producto.stock, "
                            + " producto.proveedor, producto.rubro from producto "
                            + " where codigoproducto=? and  producto.activo!=FALSE";
                    ps = objetoConexion.estableceConexion().prepareStatement(consulta1);

                    ps.setInt(1, idSelecte);
                    rs = ps.executeQuery();

                    while (rs.next()) {
                        diferido = rs.getDouble("precio_venta");
                    }

                }
                mj = new Mensaje();
                mj.setCodigo(1);
                mj.setMensaje("Se actualizaron los precios");
                modelo.setValueAt((Object) formatoMoneda.format(diferido), i, 5);
                modelo.setValueAt((Object) formatoMoneda.format(diferido * cantidad), i, 6);
            }

            if (contador > 0) {
                if (codCliente != 1) {
                    if (contador == 1) {
                        mj.setCodigo(3);
                        preciosActualizados = "Hubo una modificacion en: " + preciosActualizados + " Por favor revisa tus costos";
                        mj.setMensaje(preciosActualizados);
                    }
                }
            }

        } catch (Exception e) {
            mj = new Mensaje();
            mj.setCodigo(4);
            mj.setMensaje("Error al actualizar tabla, contacta al administrador: " + e.toString());
        } finally {
            objetoConexion.cerrarConexion();

        }
        return mj;
    }

    public Mensaje anularFactura(int facturaId) {
        Mensaje mj = new Mensaje();
     Conexion objetoConexion = new Conexion();
        Connection con = objetoConexion.estableceConexion();

        try {
            con.setAutoCommit(false); // Iniciar transacción

            // 1. Obtener datos de la factura antes de anular
            String sqlDatos = "SELECT cod_cliente, metodopago, montototal, adelanto, estado FROM factura WHERE codigo = ?";
            PreparedStatement psDatos = con.prepareStatement(sqlDatos);
            psDatos.setInt(1, facturaId);
            ResultSet rsF = psDatos.executeQuery();

            if (!rsF.next() || rsF.getString("estado").equals("INACTIVA")) {
                //  JOptionPane.showMessageDialog(null, "La factura no existe o ya está anulada.");
                mj.setCodigo(3);
                mj.setMensaje("La factura no existe o ya está anulada.");
                return mj;
            }

            int idCliente = rsF.getInt("cod_cliente");
            double montoTotal = rsF.getDouble("montototal");
            double adelanto = rsF.getDouble("adelanto");
            String metodo = rsF.getString("metodopago");

            // 2. Restablecer Stock y Estado de Pesos Individuales (Stock Detalle)
            String sqlDetalle = "SELECT fkproducto, cantidad, fk_stock_detalle FROM detalle WHERE fkfactura = ?";
            PreparedStatement psDet = con.prepareStatement(sqlDetalle);
            psDet.setInt(1, facturaId);
            ResultSet rsD = psDet.executeQuery();

            while (rsD.next()) {
                int idProd = rsD.getInt("fkproducto");
                double cant = rsD.getDouble("cantidad");
                int idPeso = rsD.getInt("fk_stock_detalle");

                // Devolver stock general
                String upStock = "UPDATE producto SET stock = stock + ? WHERE codigoproducto = ?";
                PreparedStatement psUpS = con.prepareStatement(upStock);
                psUpS.setDouble(1, cant);
                psUpS.setInt(2, idProd);
                psUpS.executeUpdate();

                // Si tenía un peso individual, volver a ponerlo DISPONIBLE
                if (idPeso > 0) {
                    String upPeso = "UPDATE stock_detalle SET estado = 'DISPONIBLE' WHERE id = ?";
                    PreparedStatement psUpP = con.prepareStatement(upPeso);
                    psUpP.setInt(1, idPeso);
                    psUpP.executeUpdate();
                }
            }

            // 3. Revertir Saldo del Cliente si fue Cuenta Corriente
            if (metodo.equalsIgnoreCase("Cuenta Corriente")) {
                double deudaGenerada = montoTotal - adelanto;
                String upSaldo = "UPDATE cliente SET saldo_acumulado = saldo_acumulado - ? WHERE codigocliente = ?";
                PreparedStatement psSal = con.prepareStatement(upSaldo);
                psSal.setDouble(1, deudaGenerada);
                psSal.setInt(2, idCliente);
                psSal.executeUpdate();
            }

            // 4. Marcar Factura como INACTIVA
            String sqlAnular = "UPDATE factura SET estado = 'INACTIVA' WHERE codigo = ?";
            PreparedStatement psAnu = con.prepareStatement(sqlAnular);
            psAnu.setInt(1, facturaId);
            psAnu.executeUpdate();

            // 5. (Opcional) Eliminar o marcar como anulado el pago registrado
            String sqlAnuPago = "DELETE FROM pagos WHERE facturaafectada = ?";
            PreparedStatement psAnuP = con.prepareStatement(sqlAnuPago);
            psAnuP.setString(1, "[" + facturaId + "]");
            psAnuP.executeUpdate();

            con.commit();
            // JOptionPane.showMessageDialog(null, "Factura Nº " + facturaId + " anulada con éxito. Stock y saldos restablecidos.");

            mj.setCodigo(1);
            mj.setMensaje("Factura Nº " + facturaId + " anulada con éxito. Stock y saldos restablecidos.");

        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ex) {
            }
            mj.setCodigo(4);
            mj.setMensaje("Error al anular: " + e.toString());
            //   JOptionPane.showMessageDialog(null, "Error al anular: " + e.toString());
        } finally {
            try {
                con.close();
            } catch (Exception e) {
            }
        }
        return mj;
    }

public void cargarPresupuestoEnTablaFactura(int numPresupuesto, JTable tbResumenVenta, 
        JLabel total, JLabel saldoDisponible, JTextField limiteCompra, JLabel deuda, 
        JComboBox<String> metodoPago, JTextField buscaCliente, JScrollPane contenedorClientes, 
        JTable listaClientes, JTextField fieldNombre, JTextField fieldDni, JTextField fieldDireccion, 
        JTextField fieldTelefono, JTextField txtBuscarProducto, JTextField texfieldStock, 
        JTextField prVenta, JLabel labelCodCliente, JTextField codigoProducto, 
        JScrollPane contenedorTabla, JLabel descripcionProd, JCheckBox editaFacturar, 
        JTextField dias, java.awt.Container parentContext) {
        
    // 1. Usamos estructuras locales (Clases contenedoras DTO) en memoria RAM
    class ItemPresupuesto {
        String codigoBarras, nombre;
        double cantidad, precioVenta;
        int codCliente;
        
        ItemPresupuesto(String cb, String nom, double cant, double pv, int cc) {
            this.codigoBarras = cb; this.nombre = nom;
            this.cantidad = cant; this.precioVenta = pv; this.codCliente = cc;
        }
    }
    
    java.util.List<ItemPresupuesto> listaMemoria = new java.util.ArrayList<>();
    
    // Consulta optimizada nativa en mayúsculas estricta para H2 Engine
    String sql = "SELECT DP.CANTIDAD, DP.PRECIOVENTA, P.CODIGO_BARRAS, P.NOMBRE, P.ID_PRODUCTO, F.COD_CLIENTE " +
                 "FROM DETALLE_PRESUPUESTO DP " +
                 "INNER JOIN PRESUPUESTO F ON DP.FKPRESUPUESTO = F.CODIGO " + 
                 "INNER JOIN PRODUCTOS P ON DP.FKPRODUCTO = P.ID_PRODUCTO " +
                 "WHERE DP.FKPRESUPUESTO = ?";

    javax.swing.table.DefaultTableModel modeloVenta = (javax.swing.table.DefaultTableModel) tbResumenVenta.getModel();
    modeloVenta.setRowCount(0);

    java.text.NumberFormat formatoMoneda = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "AR"));

    // STEP 1: Extracción instantánea desde H2 Database
    try {
        Connection con = configuracion.Conexion.getConexion();
        if (con == null) return;
        
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numPresupuesto);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Volcamos el registro en la memoria RAM volátil inmediatamente
                    listaMemoria.add(new ItemPresupuesto(
                        rs.getString("CODIGO_BARRAS"),
                        rs.getString("NOMBRE"),
                        rs.getDouble("CANTIDAD"),
                        rs.getDouble("PRECIOVENTA"),
                        rs.getInt("COD_CLIENTE")
                    ));
                }
            }
        }
    } catch (SQLException e) {
        System.err.println("Fallo crítico de lectura en H2 para Presupuestos: " + e.getMessage());
        e.printStackTrace();
    }

    // STEP 2: Renderizado y auto-completado seguro (Fuera del ResultSet - ¡Inmune a cierres!)
    if (listaMemoria.isEmpty()) {
        JOptionPane.showMessageDialog(null, "El presupuesto N° " + numPresupuesto + " no contiene artículos o no existe.");
        return;
    }

    try {
        boolean clienteAsignado = false;

        for (ItemPresupuesto item : listaMemoria) {
            
            // 🔹 1. AUTO-COMPLETADO DEL CLIENTE (Ejecutado de forma segura)
            if (!clienteAsignado) {
                int idCliente = item.codCliente;
                buscaCliente.setText(String.valueOf(idCliente));
                
                Controlador.ControladorCliente objetoCliente = new Controlador.ControladorCliente();
                objetoCliente.buscarCliente(buscaCliente, listaClientes, contenedorClientes);
                
                if (listaClientes.getRowCount() > 0) {
                    listaClientes.setRowSelectionInterval(0, 0);
                    
                    // Invocamos tu método de 29 parámetros sin riesgo de congelamiento
                    objetoCliente.SeleccionarCliente(
                        listaClientes, fieldNombre, fieldDni, fieldDireccion, fieldTelefono, 
                        buscaCliente, contenedorClientes, limiteCompra, deuda, txtBuscarProducto, 
                        metodoPago, dias, null, texfieldStock, prVenta, saldoDisponible, 
                        0, tbResumenVenta, total, labelCodCliente, codigoProducto, 
                        codigoProducto, contenedorTabla, descripcionProd, editaFacturar, 
                        null, null, null, parentContext
                    );
                }
                
                if (contenedorClientes.isVisible()) {
                    contenedorClientes.setVisible(false);
                }
                clienteAsignado = true;
            }
            
            // 🔹 2. INYECCIÓN DIRECTA DE ARTÍCULOS EN LA GRILLA JTABLE
            double subtotal = item.cantidad * item.precioVenta;
            modeloVenta.addRow(new Object[]{
                item.codigoBarras,
                item.nombre,
                item.cantidad,
                formatoMoneda.format(item.precioVenta),
                formatoMoneda.format(subtotal)
            });
        }

        // 🔹 3. RECALCULAR TOTAL GENERAL DE LA VENTA EN UN SOLO IMPACTO EN PESOS
        ControladorVenta cv = new ControladorVenta();
        cv.calcularTotalAPagar(tbResumenVenta, saldoDisponible, total, limiteCompra, deuda, metodoPago.getSelectedItem().toString());
        
        txtBuscarProducto.requestFocusInWindow();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error en procesamiento visual de la grilla: " + e.getMessage());
        e.printStackTrace();
    }
}

}