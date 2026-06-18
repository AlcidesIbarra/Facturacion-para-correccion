/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package Formularios;

import Controlador.Alerta;
import Controlador.ControladorAdministracion;
import Controlador.ControladorCliente;
import Controlador.ControladorProducto;
import Controlador.ControladorVenta;
import DAO.DaoProducto;
import Controlador.VentanaFactura;

import java.awt.Color;

import java.awt.Dimension;

import java.awt.event.KeyEvent;

import javax.swing.JLabel;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import Modelos.ItemSeleccionable;
import Modelos.Producto;
import java.awt.Frame;
import java.awt.Window;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author ALCIDES
 */
public class FormAgregarProducto extends javax.swing.JInternalFrame {

    private String codigoBarrasOriginal = "";    
    private java.util.List<Modelos.ItemSeleccionable> listaRubros = new java.util.ArrayList<>();
    private java.util.List<Modelos.ItemSeleccionable> listaProveedores = new java.util.ArrayList<>();
    
    public FormAgregarProducto(Integer verificador1) {
        initComponents();
        ControladorAdministracion ca = new ControladorAdministracion();
        
        configurarRestriccionNumerica(costoProducto, 12);
        configurarRestriccionNumerica(VentaProducto, 12);

        // Stock: hasta 8 caracteres
        configurarRestriccionNumerica(stockProducto, 8);

        // verificador.setVisible(false);
        ca.cambiacolor(this);
        ca.BotonesCrisitalPrim(btnGuardarProducto, Color.green, Color.black, Color.black);
        ca.BotonesCrisitalPrim(jButton2, Color.RED, Color.black, Color.black);
        contenedorTabla.setVisible(false);// Esto oculta la barra vertical permanentemente
        contenedorTabla.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

// Si también quieres quitar la horizontal:
        contenedorTabla.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        
        txtBuscarProducto.setVisible(false);
        jLabel8.setHorizontalAlignment(SwingConstants.CENTER);
        
        DaoProducto dp = new DaoProducto();

// Proveedor salta a Rubro al dar Enter
        dp.cargarComboGenerico(cbxProveedor, 2, cbxRubro);

// Rubro salta al Botón Guardar al dar Enter
        dp.cargarComboGenerico(cbxRubro, 1, btnGuardarProducto);
        
        dp.verCodigoDisponible(codigoProducto);
        codigoProducto.selectAll();
        codigoProducto.requestFocusInWindow();
        
        if (verificador1 == 2 || verificador1 == 4) {
            verificador.setText(verificador1.toString());
            jLabel8.setText("EDITAR PRODUCTO");
            txtBuscarProducto.setVisible(true);
            codigoProducto.setVisible(false);
        } else {
        }
        verificador.setText(verificador1.toString());
        
        Dimension d = new Dimension(80, 26); // El tamaño que quieras
        jButton2.setPreferredSize(d);
        jButton2.setMinimumSize(d);
        jButton2.setMaximumSize(d);
        
        btnGuardarProducto.setPreferredSize(d);
        btnGuardarProducto.setMinimumSize(d);
        btnGuardarProducto.setMaximumSize(d);
        configurarSaltosDeEnter();
    }
    
    JTable tab = new JTable();
    JLabel menj = null;
    
    public void editarProducto(Integer id, JTable tabla, JLabel mensaje) {
        this.tab = tabla;
        this.menj = mensaje;
        
        DaoProducto dp = new DaoProducto();
        Producto producto = dp.obtenerproducto(id);
//       System.out.println("muestro producto "+producto.toString()                               );
        if (producto != null) {
            // Guardamos el ID en el campo oculto
            txtId.setText(producto.getId().toString());

            // 🔹 GUARDAMOS EL CÓDIGO ORIGINAL EN LA VARIABLE DE CLASE
            this.codigoBarrasOriginal = producto.getCodigoBarras();

            // Mostramos el código en el campo que usas para editar (txtBuscarProducto)
            txtBuscarProducto.setText(this.codigoBarrasOriginal);
            
            descripcionProducto.setText(producto.getNombre());
            costoProducto.setText(producto.getPrecioCompra().toString());
            VentaProducto.setText(producto.getPrecioVenta().toString());
            stockProducto.setText(producto.getStock().toString());

            // Selección de Combos
            dp.seleccionarItemPorId(cbxRubro, producto.getIdCategoria());
            dp.seleccionarItemPorId(cbxProveedor, producto.getIdProveedor());
            
            contenedorTabla.setVisible(false);

            // Ponemos el foco en la descripción para empezar a editar
            descripcionProducto.requestFocus();
            descripcionProducto.selectAll();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPasswordField1 = new javax.swing.JPasswordField();
        jPanel1 = new javax.swing.JPanel();
        contenedorTabla = new javax.swing.JScrollPane();
        listaProducto = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        stockProducto = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        VentaProducto = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        costoProducto = new javax.swing.JTextField();
        descripcionProducto = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnGuardarProducto = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        codigoProducto = new javax.swing.JTextField();
        verificador = new javax.swing.JLabel();
        txtId = new javax.swing.JLabel();
        cbxProveedor = new javax.swing.JComboBox<>();
        cbxRubro = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();

        jPasswordField1.setText("jPasswordField1");

        setClosable(true);
        setIconifiable(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        listaProducto.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        listaProducto.setAutoscrolls(false);
        listaProducto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                listaProductoFocusLost(evt);
            }
        });
        listaProducto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                listaProductoMouseClicked(evt);
            }
        });
        listaProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                listaProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                listaProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                listaProductoKeyTyped(evt);
            }
        });
        contenedorTabla.setViewportView(listaProducto);

        jPanel1.add(contenedorTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 20, 270, 20));

        jLabel6.setText("Proveedor:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, -1, -1));

        jLabel7.setText("Rubro:");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, -1, -1));

        stockProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                stockProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                stockProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                stockProductoKeyTyped(evt);
            }
        });
        jPanel1.add(stockProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 120, 80, -1));

        jLabel5.setText("Stock:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 120, -1, -1));

        jLabel4.setText("precio Venta:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, -1, -1));

        VentaProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VentaProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                VentaProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                VentaProductoKeyTyped(evt);
            }
        });
        jPanel1.add(VentaProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 90, 80, -1));

        jLabel3.setText("Precio Costo:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, -1, -1));

        costoProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                costoProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                costoProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                costoProductoKeyTyped(evt);
            }
        });
        jPanel1.add(costoProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 60, 80, -1));

        descripcionProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                descripcionProductoKeyPressed(evt);
            }
        });
        jPanel1.add(descripcionProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 30, 270, -1));

        jLabel2.setText("Descripcion:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        jLabel1.setText("Codigo:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, -1, -1));

        btnGuardarProducto.setText("Guardar");
        btnGuardarProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarProductoActionPerformed(evt);
            }
        });
        btnGuardarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnGuardarProductoKeyPressed(evt);
            }
        });
        jPanel1.add(btnGuardarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 210, -1, -1));

        jButton2.setText("Limpiar");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, -1, -1));

        txtBuscarProducto.setAutoscrolls(false);
        txtBuscarProducto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtBuscarProductoFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtBuscarProductoFocusLost(evt);
            }
        });
        txtBuscarProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarProductoActionPerformed(evt);
            }
        });
        txtBuscarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyTyped(evt);
            }
        });
        jPanel1.add(txtBuscarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 0, 270, -1));

        codigoProducto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                codigoProductoFocusLost(evt);
            }
        });
        codigoProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                codigoProductoActionPerformed(evt);
            }
        });
        codigoProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                codigoProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                codigoProductoKeyReleased(evt);
            }
        });
        jPanel1.add(codigoProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 0, 170, -1));

        verificador.setText("1");
        jPanel1.add(verificador, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 0, -1, -1));
        jPanel1.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 70, 20, 20));

        cbxProveedor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cbxProveedorKeyPressed(evt);
            }
        });
        jPanel1.add(cbxProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 150, 150, -1));

        cbxRubro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cbxRubroKeyPressed(evt);
            }
        });
        jPanel1.add(cbxRubro, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, 150, -1));

        jButton1.setText("+");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 180, -1, -1));

        jButton3.setText("+");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 150, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, 410, 280));

        jLabel8.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel8.setText("AGREGAR PRODUCTO");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, 250, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void codigoProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_codigoProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_codigoProductoActionPerformed

    private void btnGuardarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarProductoActionPerformed
        ejecutarGuardadoDefinitivo();
    }//GEN-LAST:event_btnGuardarProductoActionPerformed
    
   private Modelos.Producto capturarDatosDesdeFormulario() {
    try {
        Modelos.Producto pro = new Modelos.Producto();

        System.out.println("--- DATOS DESDE EL FORMULARIO (H2 BLINDADO) ---");
        System.out.println("ID en txtId: " + txtId.getText());
        System.out.println("Código en campo texto: " + codigoProducto.getText());
        
        // 1. Captura segura del ID
        if (!txtId.getText().trim().isEmpty()) {
            try {
                pro.setId(Integer.parseInt(txtId.getText().trim()));
            } catch (NumberFormatException e) {
                System.err.println("Advertencia: ID no convertible a entero (Modo Creación).");
            }
        }
        
        // 2. Extracción y Limpieza del Código de Barras
        String codigoFinal = codigoProducto.getText().trim();
        if (codigoFinal.isEmpty()) {
            codigoFinal = txtBuscarProducto.getText().trim();
        }
        pro.setCodigoBarras(codigoFinal);

        // 3. Extracción de la Descripción
        pro.setNombre(descripcionProducto.getText().trim());
        if (pro.getNombre().isEmpty()) {
            new Alerta("Error: La descripción del producto no puede estar vacía.", new java.awt.Color(255, 152, 0), this);
            return null;
        }
        
        // 4. 🔹 BLINDAJE ULTRA: Reemplazo de comas por puntos antes de instanciar BigDecimal
        String textoCompra = costoProducto.getText().trim().replace(",", ".");
        String textoVenta = VentaProducto.getText().trim().replace(",", "."); // Verifica si va con 'V' o 'v' en tu NetBeans
        String textoStock = stockProducto.getText().trim().replace(",", ".");

        if (textoCompra.isEmpty() || textoVenta.isEmpty() || textoStock.isEmpty()) {
            new Alerta("Error: Los campos de Costo, Venta y Stock son obligatorios.", new java.awt.Color(255, 152, 0), this);
            return null;
        }

        pro.setPrecioCompra(new java.math.BigDecimal(textoCompra));
        pro.setPrecioVenta(new java.math.BigDecimal(textoVenta));
        pro.setStock(new java.math.BigDecimal(textoStock));

        // 5. Validación de Rubro (Categoría)
        ItemSeleccionable itemRubro = (ItemSeleccionable) cbxRubro.getSelectedItem();
        if (itemRubro != null && itemRubro.getId() > 0) {
            pro.setIdCategoria(itemRubro.getId());
        } else {
            new Alerta("Seleccione un Rubro", new java.awt.Color(255, 152, 0), this);
            return null;
        }

        // 6. Validación de Proveedor
        ItemSeleccionable itemProv = (ItemSeleccionable) cbxProveedor.getSelectedItem();
        if (itemProv != null && itemProv.getId() > 0) {
            pro.setIdProveedor(itemProv.getId());
        } else {
            new Alerta("Seleccione un Proveedor", new java.awt.Color(255, 152, 0), this);
            return null;
        }
        
        return pro;
    } catch (NumberFormatException e) {
        // Captura cualquier filtración matemática imprevista manteniendo la app viva
        new Alerta("Error: Verifique precios y stock. Formato inválido.", new java.awt.Color(220, 53, 69), this);
        return null;
    } catch (Exception e) {
        System.err.println("Error general en capturarDatosDesdeFormulario: " + e.getMessage());
        return null;
    }
}

    private void codigoProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_codigoProductoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            descripcionProducto.requestFocus();
        }      // TODO add your handling code here:
    }//GEN-LAST:event_codigoProductoKeyPressed

    private void descripcionProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_descripcionProductoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            costoProducto.requestFocus();
        }        // TODO add your handling code here:
    }//GEN-LAST:event_descripcionProductoKeyPressed

    private void costoProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_costoProductoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            VentaProducto.requestFocus();
        }
    }//GEN-LAST:event_costoProductoKeyPressed

    private void VentaProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VentaProductoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            stockProducto.requestFocus();
        }
    }//GEN-LAST:event_VentaProductoKeyPressed
private void validarSoloDigitos(java.awt.event.KeyEvent evt) {
    char c = evt.getKeyChar();
    // Si no es un número y no es la tecla de borrar, destruye el carácter
    if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
        evt.consume(); 
    }
}
private void validarFormatoDecimal(java.awt.event.KeyEvent evt, javax.swing.JTextField txtCampo) {
    char c = evt.getKeyChar();
    
    // Si es un número o la tecla de borrar, se aprueba de inmediato
    if (Character.isDigit(c) || c == java.awt.event.KeyEvent.VK_BACK_SPACE) {
        return;
    }
    
    // Control estricto del separador de decimales
    if (c == '.' || c == ',') {
        // Si la caja de texto ya contiene un punto o una coma, destruye el segundo intento
        if (txtCampo.getText().contains(".") || txtCampo.getText().contains(",")) {
            evt.consume();
        }
    } else {
        // Bloquea letras, espacios o cualquier símbolo especial
        evt.consume();
    }
}
    private void stockProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_stockProductoKeyPressed
       
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
        evt.consume(); // Evita que el evento "Enter" se propague o active otros componentes

        // VALIDACIÓN COMERCIAL: Evita que el usuario avance si el stock está vacío o es inválido
        String stockTexto = stockProducto.getText().trim();
        if (stockTexto.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "El campo de Stock no puede estar vacío.", "Dato Requerido", 
                javax.swing.JOptionPane.WARNING_MESSAGE);
            stockProducto.requestFocusInWindow();
            return;
        }

        try {
            // Validamos que sea un número analizable antes de mover el foco
            Double.parseDouble(stockTexto.replace(",", "."));
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "El valor ingresado en Stock no es un número válido.", "Error de Formato", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
            stockProducto.selectAll();
            stockProducto.requestFocusInWindow();
            return;
        }

        // 1. Desplazar el foco de forma segura al editor de texto del JComboBox
        javax.swing.JTextField editor = (javax.swing.JTextField) cbxProveedor.getEditor().getEditorComponent();
        editor.requestFocusInWindow();

        // 2. Temporizador asíncrono para asegurar la apertura del menú desplegable
        new javax.swing.Timer(50, e -> {
            ((javax.swing.Timer) e.getSource()).stop(); // Auto-destrucción del timer para liberar RAM
            
            if (cbxProveedor.isShowing()) {
                cbxProveedor.setPopupVisible(true); // Despliega visualmente el menú de proveedores
                editor.selectAll(); // Selecciona el texto interno para facilitar la búsqueda rápida
            }
        }).start();
    }
    }//GEN-LAST:event_stockProductoKeyPressed

    private void btnGuardarProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnGuardarProductoKeyPressed
        
    }//GEN-LAST:event_btnGuardarProductoKeyPressed
    boolean fucuseadoprod = false;
    private void txtBuscarProductoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtBuscarProductoFocusGained
        fucuseadoprod = true;
        txtBuscarProducto.selectAll();

    }//GEN-LAST:event_txtBuscarProductoFocusGained
    boolean abreSlide = false;
    private void txtBuscarProductoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtBuscarProductoFocusLost
   if(Integer.parseInt(verificador.getText())!=4){
        // 1. Verificamos si la búsqueda está habilitada
        if (abreSlide) {

            // 2. Validamos que el campo no esté vacío para evitar procesar nulos
            String textoBusqueda = txtBuscarProducto.getText().trim();
            if (textoBusqueda.isEmpty()) {
                return;                
            }

            // 3. Intentamos parsear el código
            Integer cod = null;
            try {
                cod = Integer.parseInt(textoBusqueda);
            } catch (NumberFormatException e) {
                // Si no es un número (ej: es un código de barras String), 
                // aquí podrías llamar a un método "buscarPorCodigoBarras"
                System.out.println("El texto no es un ID numérico válido");
                return;
            }

            // 4. Verificamos que 'cod' no sea null antes de llamar a editar
            if (cod != null) {
                // Verificamos si no se está interactuando con la lista
                if (!listaProducto.isColumnSelected(0)) {

                    // IMPORTANTE: editarProducto debe tener un check interno 
                    // por si el producto no existe en la base de datos
                    editarProducto(cod, null, menj);
                    
                    contenedorTabla.setVisible(false);
                }
            }
        }
   }

    }//GEN-LAST:event_txtBuscarProductoFocusLost

    private void txtBuscarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductoActionPerformed

    }//GEN-LAST:event_txtBuscarProductoActionPerformed

    private void txtBuscarProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyPressed

    }//GEN-LAST:event_txtBuscarProductoKeyPressed

    private void txtBuscarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyReleased
        Controlador.ControladorVenta objetoVenta = new ControladorVenta();
        abreSlide = true;
             boolean returno=false;
        if(Integer.parseInt(verificador.getText())!=4){
    returno = objetoVenta.buscarProducto(txtBuscarProducto, listaProducto, contenedorTabla, "ACTIVOS");
        }
        
        
        if (evt.getKeyCode() == KeyEvent.VK_ENTER && !txtBuscarProducto.getText().equals("")) {
            fucuseadoprod = false;
            listaProducto.changeSelection(0, 0, false, false);
            listaProducto.requestFocus();
            
            if (returno == false) {
                contenedorTabla.setVisible(false);
                new Alerta("No se encontraron coincidencias.", new java.awt.Color(255, 153, 51), null);
                txtBuscarProducto.requestFocus();
                txtBuscarProducto.selectAll();
                limpiarCampos();
                
            }
            if (txtBuscarProducto.getText().equals("")) {
                txtBuscarProducto.requestFocus();
            } else {
                listaProducto.changeSelection(0, 0, false, false);
                listaProducto.requestFocus();
            }
            
        }
        
        if (txtBuscarProducto.getText().equals("")) {
            contenedorTabla.setVisible(false);
        }
    }//GEN-LAST:event_txtBuscarProductoKeyReleased

    private void txtBuscarProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyTyped

    }//GEN-LAST:event_txtBuscarProductoKeyTyped

    private void listaProductoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_listaProductoFocusLost
        /*
        if (fucuseadoprod == false) {

            contenedorTabla.setVisible(false);
            Controlador.ControladorVenta objetoVenta = new ControladorVenta();
            Mensaje mj = objetoVenta.SeleccionarProductosVenta(listaProducto, fieldCantidad,
                codigoProducto, txtBuscarProducto, prCosto, prVenta,
                buscaCliente, contenedorTabla, texfieldStock, descripcionProd, 2);
            if (mj != null) {
                mostrarAlerta(mj.getMensaje(), mj.getCodigo());
            }

        }
        fucuseadoprod = false;
         */
    }//GEN-LAST:event_listaProductoFocusLost

    private void listaProductoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_listaProductoMouseClicked
        
        int fila = listaProducto.getSelectedRow();
        editarProducto(Integer.parseInt(listaProducto.getValueAt(fila, 1).toString()), null, menj);

    }//GEN-LAST:event_listaProductoMouseClicked

    private void listaProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyPressed
        
        if (evt.getKeyCode() == KeyEvent.VK_ENTER && !txtBuscarProducto.getText().equals("")) {
            
            Controlador.ControladorVenta objetoVenta = new ControladorVenta();
            int fila = listaProducto.getSelectedRow();
            editarProducto(Integer.parseInt(listaProducto.getValueAt(fila, 1).toString()), null, menj);
            
        }
        
        System.out.println("    aqui piertde ");
    }//GEN-LAST:event_listaProductoKeyPressed

    private void listaProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_listaProductoKeyReleased

    private void listaProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_listaProductoKeyTyped

    private void costoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_costoProductoKeyReleased

    }//GEN-LAST:event_costoProductoKeyReleased

    private void VentaProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VentaProductoKeyReleased

    }//GEN-LAST:event_VentaProductoKeyReleased

    private void stockProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_stockProductoKeyReleased

    }//GEN-LAST:event_stockProductoKeyReleased

    private void codigoProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_codigoProductoKeyReleased
    }//GEN-LAST:event_codigoProductoKeyReleased

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        
        Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        Frame framePrincipal = (window instanceof Frame) ? (Frame) window : null;

        // 1. Abrimos la ventana para registrar un "rubro"
        VentanaFactura diag = new VentanaFactura(framePrincipal, true, this, "rubro");
        diag.setVisible(true);

        // 2. Si el guardado fue exitoso
        if (diag.isAceptado()) {
            // RECARGAMOS el combo de RUBROS (tipo 1) y el foco salta al botón Guardar
            DaoProducto dp = new DaoProducto();
            dp.cargarComboGenerico(cbxRubro, 1, btnGuardarProducto);

            // 3. OBTENEMOS EL NOMBRE que el usuario acaba de registrar
            String nombreNuevo = diag.getNombreGuardado();

            // 4. SELECCIÓN AUTOMÁTICA
            for (int i = 0; i < cbxRubro.getItemCount(); i++) {
                Modelos.ItemSeleccionable item = cbxRubro.getItemAt(i);

                // Comparamos el nombre guardado con los que están en el combo recién cargado
                if (item != null && item.getNombre().equalsIgnoreCase(nombreNuevo)) {
                    cbxRubro.setSelectedIndex(i); // Selecciona el índice internamente
                    cbxRubro.getEditor().setItem(item); // Muestra el texto en la caja editable
                    break;
                }
            }
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        
        Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        Frame framePrincipal = (window instanceof Frame) ? (Frame) window : null;

        // 1. Abrimos la ventana
        VentanaFactura diag = new VentanaFactura(framePrincipal, true, this, "proveedor");
        diag.setVisible(true);

        // 2. Si el guardado fue exitoso
        if (diag.isAceptado()) {
            // RECARGAMOS el combo con los datos nuevos de la BD
            DaoProducto dp = new DaoProducto();
            dp.cargarComboGenerico(cbxProveedor, 2, cbxRubro);

            // 3. OBTENEMOS EL NOMBRE que el usuario acaba de escribir
            String nombreNuevo = diag.getNombreGuardado();

            // 4. SELECCIÓN AUTOMÁTICA: Recorremos el combo para encontrarlo
            for (int i = 0; i < cbxProveedor.getItemCount(); i++) {
                Modelos.ItemSeleccionable item = cbxProveedor.getItemAt(i);

                // Comparamos el nombre (ignorando mayúsculas/minúsculas)
                if (item != null && item.getNombre().equalsIgnoreCase(nombreNuevo)) {
                    cbxProveedor.setSelectedIndex(i); // Lo selecciona visualmente

                    // IMPORTANTE: Como es un combo editable, hay que forzar el texto en la caja
                    cbxProveedor.getEditor().setItem(item);
                    break;
                }
            }
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void cbxProveedorKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cbxProveedorKeyPressed
        if (bloqueadorDeEventos) {
            return; // 🔹 Evita el ciclo si se está procesando
        }
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            evt.consume();
            cbxRubro.requestFocusInWindow();
            javax.swing.SwingUtilities.invokeLater(() -> cbxRubro.setPopupVisible(true));
        }
    }//GEN-LAST:event_cbxProveedorKeyPressed

    private void cbxRubroKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cbxRubroKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            evt.consume(); // 🔹 MUY IMPORTANTE: Mata el evento aquí
            ejecutarGuardadoDefinitivo();
        }
    }//GEN-LAST:event_cbxRubroKeyPressed
    private boolean bloqueadorDeEventos = false;
    private void codigoProductoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_codigoProductoFocusLost
        DaoProducto dp = new DaoProducto();
        if (dp.existeCodigoBarras(codigoProducto.getText())) {
            
            new Alerta("El código de barras ya Existe", new Color(231, 76, 60), this);
            codigoProducto.requestFocusInWindow();
            codigoProducto.selectAll();
        }
    }//GEN-LAST:event_codigoProductoFocusLost

    private void stockProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_stockProductoKeyTyped
 validarSoloDigitos(evt);        // TODO add your handling code here:
    }//GEN-LAST:event_stockProductoKeyTyped

    private void costoProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_costoProductoKeyTyped
    validarFormatoDecimal(evt, costoProducto);       // TODO add your handling code here:
    }//GEN-LAST:event_costoProductoKeyTyped

    private void VentaProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VentaProductoKeyTyped
   validarFormatoDecimal(evt, VentaProducto);      // TODO add your handling code here:
    }//GEN-LAST:event_VentaProductoKeyTyped
  private void ejecutarGuardadoDefinitivo() {
    if (bloqueadorDeEventos) {
        return;
    }

    // Inicializamos variables de control numérico seguras
    int vAux = 0;
    int idActual = 0;

    try {
        // Blindamos la conversión del campo verificador
        String verificadorTexto = verificador.getText().trim();
        vAux = verificadorTexto.isEmpty() ? 0 : Integer.parseInt(verificadorTexto);
    } catch (NumberFormatException e) {
        new Alerta("Error: El código de verificación interna es inválido.", Color.RED, this);
        return;
    }

    // 1. Capturamos los datos actuales
    String idStr = txtId.getText().trim();
    String nuevoCodigo = txtBuscarProducto.getText().trim();

    // 2. VALIDACIÓN DE CÓDIGO DUPLICADO (Solo si estamos editando: 2 o 4)
    if (vAux == 2 || vAux == 4) {
        if (!idStr.isEmpty()) {
            try {
                // Blindamos la conversión del ID ante cualquier anomalía de texto
                idActual = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
                new Alerta("Error: El identificador numérico del producto es inválido.", Color.RED, this);
                return;
            }

            DaoProducto dao = new DaoProducto();

            // Si el código cambió y ya existe en otro producto...
            if (dao.existeCodigoEnOtros(nuevoCodigo, idActual)) {
                new Alerta("Error: El código '" + nuevoCodigo + "' ya pertenece a otro producto.", Color.RED, this);

                // 🔹 RESETEAMOS AL CÓDIGO ORIGINAL
                txtBuscarProducto.setText(codigoBarrasOriginal);
                txtBuscarProducto.requestFocus();
                txtBuscarProducto.selectAll();
                return; // Cortamos el proceso aquí, no guarda.
            }
        }
    }

    // 3. Si pasó la validación o es un producto nuevo, procedemos
    bloqueadorDeEventos = true;
    try {
        // El método interno captura el precio, costo y stock (Deberá auditarse en el siguiente paso)
        Modelos.Producto pro = capturarDatosDesdeFormulario();
        if (pro == null) {
            bloqueadorDeEventos = false;
            return;
        }

        // Aseguramos que el objeto lleve el código que está en el campo de texto
        if (nuevoCodigo.equals("")) {
            pro.setCodigoBarras(codigoProducto.getText());
        } else {
            pro.setCodigoBarras(nuevoCodigo);
        }

        DaoProducto dao = new DaoProducto();

        if (dao.agregarProducto(pro, (vAux == 4 || vAux == 2) ? 2 : 1, tab, menj, this)) {
            if (vAux == 3 || vAux == 4) {
                this.dispose();
            } else {
                limpiarCampos();
                new Alerta("Producto guardado correctamente", new Color(0, 150, 136), this);
            }
        } else {
            bloqueadorDeEventos = false;
        }
    } catch (Exception e) {
        System.err.println("Error general en el proceso de guardado H2: " + e.getMessage());
        bloqueadorDeEventos = false;
    }
}

    
    private void limpiarCampos() {
        bloqueadorDeEventos = true;
        
        try {
            // 1. Limpiar campos básicos
            txtId.setText("");
            descripcionProducto.setText("");
            costoProducto.setText("");
            VentaProducto.setText("");
            stockProducto.setText("");
            txtBuscarProducto.setText("");
            this.codigoBarrasOriginal = "";
            // 2. Lógica del Código de Barras
            DaoProducto dao = new DaoProducto();
            int vAux = 0;
            try {
                vAux = Integer.parseInt(verificador.getText());
            } catch (Exception e) {
            }
            
            if (vAux == 2 || vAux == 4) {
                codigoProducto.setText(""); // Si venía de editar, vaciamos
            } else {
                dao.verCodigoDisponible(codigoProducto); // Si es nuevo, sugerimos
            }

            // 3. Reiniciar Combos de forma atómica
            cbxRubro.removeAllItems();
            cbxProveedor.removeAllItems();
            dao.cargarComboGenerico(cbxProveedor, 2, null);
            dao.cargarComboGenerico(cbxRubro, 1, null);

            // 4. Reconectar la navegación de ENTER (Fundamental tras recargar combos)
            configurarSaltosDeEnter();

            // 5. Devolver foco al inicio con desbloqueo diferido
            javax.swing.SwingUtilities.invokeLater(() -> {
                codigoProducto.requestFocusInWindow();
                codigoProducto.selectAll();
                
                new javax.swing.Timer(300, e -> {
                    bloqueadorDeEventos = false;
                    ((javax.swing.Timer) e.getSource()).stop();
                }).start();
            });
            
        } catch (Exception e) {
            bloqueadorDeEventos = false;
        }
    }

    private void configurarSaltosDeEnter() {
        // A. STOCK -> PROVEEDOR (Despliegue automático)
        for (java.awt.event.KeyListener kl : stockProducto.getKeyListeners()) {
            stockProducto.removeKeyListener(kl);
        }
        stockProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    e.consume();
                    javax.swing.JTextField editor = (javax.swing.JTextField) cbxProveedor.getEditor().getEditorComponent();
                    editor.requestFocusInWindow();
                    new javax.swing.Timer(50, ev -> {
                        ((javax.swing.Timer) ev.getSource()).stop();
                        cbxProveedor.setPopupVisible(true);
                        editor.selectAll();
                    }).start();
                }
            }
        });

        // B. PROVEEDOR -> RUBRO (Despliegue automático)
        javax.swing.JTextField edProv = (javax.swing.JTextField) cbxProveedor.getEditor().getEditorComponent();
        for (java.awt.event.KeyListener kl : edProv.getKeyListeners()) {
            edProv.removeKeyListener(kl);
        }
        edProv.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    e.consume();
                    javax.swing.JTextField editor = (javax.swing.JTextField) cbxRubro.getEditor().getEditorComponent();
                    editor.requestFocusInWindow();
                    new javax.swing.Timer(50, ev -> {
                        ((javax.swing.Timer) ev.getSource()).stop();
                        cbxRubro.setPopupVisible(true);
                        editor.selectAll();
                    }).start();
                }
            }
        });

        // C. RUBRO -> GUARDADO FINAL
        javax.swing.JTextField edRubro = (javax.swing.JTextField) cbxRubro.getEditor().getEditorComponent();
        for (java.awt.event.KeyListener kl : edRubro.getKeyListeners()) {
            edRubro.removeKeyListener(kl);
        }
        edRubro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    e.consume();
                    cbxRubro.setPopupVisible(false);
                    ejecutarGuardadoDefinitivo();
                }
            }
        });
    }

    private void configurarRestriccionNumerica(JTextField campo, int limiteCaracteres) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                // 1. Calculamos cómo quedaría el texto final si aceptamos el cambio
                String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                String nextText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

                // 2. VALIDACIONES:
                // a) Que no supere el límite de caracteres
                // b) Que cumpla el formato numérico (Dígitos y opcionalmente UN solo punto)
                if (nextText.length() <= limiteCaracteres && nextText.matches("\\d*\\.?\\d*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    // Si falla por longitud
                    if (nextText.length() > limiteCaracteres) {
                        new Alerta("Límite de " + limiteCaracteres + " caracteres alcanzado", new Color(241, 196, 15), null);
                    } else {
                        // Si falla por tipo de caracter (letras o segundo punto)
                        new Alerta("Solo números y un punto decimal (.)", new Color(231, 76, 60), null);
                    }
                }
            }
            
            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                super.remove(fb, offset, length);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField VentaProducto;
    private javax.swing.JButton btnGuardarProducto;
    private javax.swing.JComboBox<Modelos.ItemSeleccionable> cbxProveedor;
    private javax.swing.JComboBox<Modelos.ItemSeleccionable> cbxRubro;
    private javax.swing.JTextField codigoProducto;
    private javax.swing.JScrollPane contenedorTabla;
    private javax.swing.JTextField costoProducto;
    private javax.swing.JTextField descripcionProducto;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTable listaProducto;
    private javax.swing.JTextField stockProducto;
    private javax.swing.JTextField txtBuscarProducto;
    private javax.swing.JLabel txtId;
    private javax.swing.JLabel verificador;
    // End of variables declaration//GEN-END:variables
}
