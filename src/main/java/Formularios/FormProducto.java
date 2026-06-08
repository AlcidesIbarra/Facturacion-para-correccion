/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package Formularios;

import Controlador.Alerta;
import Controlador.ControladorAdministracion;
import Controlador.ControladorProducto;
import Controlador.ControladorVenta;
import DAO.DaoProducto;
import Modelos.Mensaje;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ALCIDES
 */
public class FormProducto extends javax.swing.JInternalFrame {

    public DialogFiltroExcel filtroPersistente = null;
    public java.util.Set<String> seleccionGlobal = new java.util.HashSet<>();
public MenuDeslizable menuInferior; 
public FormProducto(Integer numero) {
    initComponents();
    Controlador.ControladorProducto cp = new Controlador.ControladorProducto();

    lblVerificador.setText(numero.toString());
    lblVerificador.setVisible(false);
    
    // Ocultamos el contenedor mientras carga para evitar parpadeos visuales
    contenedorTabla.setVisible(false);

    // 1. CARGA ASÍNCRONA: Buscamos los datos en segundo plano
    new javax.swing.SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() throws Exception {
            // La consulta SQL viaja por la red sin congelar el botón ni la pantalla
            cp.muestraProductos(jTable1, 1, txtBuscarProducto.getText(), activos.getSelectedItem().toString());
            return null;
        }

        @Override
        protected void done() {
            try {
                // 2. CONFIGURACIÓN ESTRUCTURAL DE LA TABLA (Ocurre estrictamente CUANDO YA HAY DATOS)
                ajustarAparienciaTabla(jTable1);
                
                contenedorTabla.setBorder(BorderFactory.createEmptyBorder());
                contenedorTabla.setViewportBorder(null);
                contenedorTabla.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
                contenedorTabla.getViewport().setScrollMode(JViewport.BACKINGSTORE_SCROLL_MODE);
                
                jTable1.setIntercellSpacing(new Dimension(0, 0));
                jTable1.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
                
                // Forzamos los anchos fijos de forma segura porque las columnas ya existen
                if (jTable1.getColumnCount() > 0) {
                    jTable1.getColumnModel().getColumn(0).setPreferredWidth(25);
                    jTable1.getColumnModel().getColumn(1).setMinWidth(110);
                    jTable1.getColumnModel().getColumn(1).setMaxWidth(110);
                    jTable1.getColumnModel().getColumn(2).setPreferredWidth(250);
                }

                // Hacemos visible la tabla completamente armada y estilizada
                contenedorTabla.setVisible(true);

            } catch (Exception ex) {
                System.err.println("Error al renderizar estructura de tabla: " + ex.getMessage());
            }
        }
    }.execute();

    // 3. ESTILOS GENERALES DEL FORMULARIO (Se ejecutan en paralelo de forma segura)
    ControladorAdministracion ca = new ControladorAdministracion();
    ca.cambiacolor(this);

    if (comboOrdenProductos.getItemCount() > 0) {
        comboOrdenProductos.setMaximumRowCount(comboOrdenProductos.getItemCount());
    }

    ca.BotonesCrisitalPrim(jButton1, Color.blue, Color.black, Color.black);

    // --- BLOQUE DEL MENÚ DESLIZABLE ---
    SwingUtilities.invokeLater(() -> {
        menuInferior = new MenuDeslizable(
            this, jTable1, lblVerificador, seleccionGlobal, activos
        );

        this.getLayeredPane().add(menuInferior, JLayeredPane.PALETTE_LAYER);
        this.setComponentZOrder(menuInferior, 0);

        if (menuInferior != null) {
            this.getLayeredPane().add(menuInferior); 
            this.getLayeredPane().setLayer(menuInferior, JLayeredPane.PALETTE_LAYER);
            this.getLayeredPane().setComponentZOrder(menuInferior, 0);
            menuInferior.ajustarPosicionManual();
        }
        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (menuInferior != null) menuInferior.ajustarPosicionManual();
            }
        });

        // Removido el Timer del sensorMouse para economizar CPU a menos que lo uses
        if (menuInferior != null) menuInferior.ajustarPosicionManual();
        this.revalidate();
        this.repaint();
    });

    // --- EVENTOS DE MOUSE Y TECLADO ---
    jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mousePressed(java.awt.event.MouseEvent evt) {
            int fila = jTable1.rowAtPoint(evt.getPoint());
            if (fila >= 0 && jTable1.getRowCount() > 0) {
                Object valorActual = jTable1.getValueAt(fila, 0);
                if (valorActual instanceof Boolean) {
                    jTable1.setValueAt(!(Boolean) valorActual, fila, 0);
                    sincronizarSeleccion();
                }
            }
            if (menuInferior != null) {
                SwingUtilities.invokeLater(() -> {
                    menuInferior.ajustarPosicionManual();
                    menuInferior.getParent().repaint();
                });
            }
        }
    });

    jTable1.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
        KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleCheck"
    );

    jTable1.getActionMap().put("toggleCheck", new AbstractAction() {
        @Override
        public void actionPerformed(ActionEvent e) {
            int fila = jTable1.getSelectedRow();
            if (fila >= 0 && jTable1.getRowCount() > 0) {
                Boolean valorActual = (Boolean) jTable1.getValueAt(fila, 0);
                jTable1.setValueAt(!valorActual, fila, 0);
                sincronizarSeleccion();
                if (menuInferior != null) {
                    menuInferior.ajustarPosicionManual();
                    menuInferior.getParent().repaint();
                }
            }
        }
    });
}

@Override
protected void paintChildren(Graphics g) {
    super.paintChildren(g);
    // En lugar de forzar el orden constantemente, solo validamos si es necesario
    if (menuInferior != null && getLayeredPane().getComponentZOrder(menuInferior) != 0) {
        getLayeredPane().setComponentZOrder(menuInferior, 0);
    }
}


    public void sincronizarSeleccion() {
        for (int i = 0; i < jTable1.getRowCount(); i++) {
            String codigo = jTable1.getValueAt(i, 1).toString();
            boolean estaMarcado = (boolean) jTable1.getValueAt(i, 0);
            if (estaMarcado) {
                seleccionGlobal.add(codigo);
            } else {
                seleccionGlobal.remove(codigo);
            }
        }
    }

    public void ajustarAparienciaTabla(javax.swing.JTable tabla) {
        // --- DEFINICIÓN DE COLORES ---
        java.awt.Color verdeFondo = new java.awt.Color(200, 230, 201); // Verde notable
        java.awt.Color verdeTexto = new java.awt.Color(27, 94, 32);    // Verde oscuro
        java.awt.Color verdeBorde = new java.awt.Color(129, 199, 132); // Borde verde
        java.awt.Color grisCebra = new java.awt.Color(242, 242, 242);  // Gris intercalado

        java.text.NumberFormat moneda = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "AR"));

        // 1. APLICAMOS EL RENDERER PERSONALIZADO AL CHECKBOX (COLUMNA 0)
        // Esto hace que el fondo del checkbox sea verde o gris según la fila
// Dentro de ajustarAparienciaTabla en tu Formulario
// 🔹 Actualizamos la llamada con los 3 parámetros
        tabla.getColumnModel().getColumn(0).setCellRenderer(new CheckBoxRenderer(verdeFondo, grisCebra, verdeBorde));

        // 2. RENDERER PARA LAS DEMÁS COLUMNAS (Empezamos desde i = 1)
        for (int i = 1; i < tabla.getColumnCount(); i++) {
            final int colIdx = i;

            tabla.getColumnModel().getColumn(i).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                        boolean isSel, boolean hasF, int row, int col) {

                    javax.swing.JLabel c = (javax.swing.JLabel) super.getTableCellRendererComponent(t, v, isSel, hasF, row, col);

                    // Leer estado del checkbox en la columna 0
                    boolean marcado = (boolean) t.getValueAt(row, 0);

                    // --- LÓGICA DE COLORES E INTERCALADO ---
                    if (isSel) {
                        c.setBackground(t.getSelectionBackground());
                        c.setForeground(t.getSelectionForeground());
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    } else if (marcado) {
                        c.setBackground(verdeFondo);
                        c.setForeground(verdeTexto);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                        c.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, verdeBorde));
                    } else {
                        c.setBackground(row % 2 == 0 ? java.awt.Color.WHITE : grisCebra);
                        c.setForeground(java.awt.Color.BLACK);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.PLAIN));
                        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 5, 0, 5));
                    }

                    // --- FORMATOS NUMÉRICOS ---
                    if (colIdx == 3 || colIdx == 4) { // Moneda
                        if (v instanceof Number) {
                            setText(moneda.format(((Number) v).doubleValue()));
                        }
                        setHorizontalAlignment(RIGHT);
                    } else if (colIdx == 1 || colIdx == 5) { // COD y STOCK
                        if (colIdx == 5 && v instanceof Number) {
                            double d = ((Number) v).doubleValue();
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

        // Configuración de anchos fijos
        tabla.getColumnModel().getColumn(1).setMinWidth(110);
        tabla.getColumnModel().getColumn(1).setMaxWidth(110);
    }

    class CheckBoxRenderer extends javax.swing.JCheckBox implements javax.swing.table.TableCellRenderer {

        public java.awt.Color verdeFondo, grisCebra, verdeBorde;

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

    public void configurarEventosTabla() {
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                int fila = jTable1.rowAtPoint(evt.getPoint());
                if (fila >= 0) {
                    // Invertimos el checkbox
                    boolean nuevoValor = !(Boolean) jTable1.getValueAt(fila, 0);
                    jTable1.setValueAt(nuevoValor, fila, 0);

                    // Sincronizamos con el SET global
                    sincronizarSeleccion();

                    // REPAINT es vital para que el Renderer aplique los cambios visuales
                    jTable1.repaint();
                }
            }
        });
    }

 
    public void abrirEditarProducto(int numer) {

        Controlador.ControladorProducto objetoProducto = new Controlador.ControladorProducto();
        Integer cliente = objetoProducto.editarProducto(jTable1);

        if (numer == 2 || numer == 4) {
            cliente = objetoProducto.editarProducto(jTable1);
        } else {
            cliente = 0;
        }
        if (cliente == -1) {
             new Alerta("Selecciona un producto para editar", new Color(154, 205, 50), this);
                if (menuInferior != null) {
        menuInferior.ajustarPosicionManual();
    }
        } else {

            FormAgregarProducto frameB = new FormAgregarProducto(numer);
            Dimension dpSize = this.getDesktopPane().getSize();
            Dimension frSize = frameB.getSize();
            this.getDesktopPane().add(frameB); // Añade al escritorio padre

            int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
            int y = dpSize.height / 2 - (frSize.height / 2);

            frameB.setLocation(x - 10, y);
            frameB.setVisible(true);
            frameB.toFront(); // Trae al frente la nueva ventana
            frameB.editarProducto(cliente, jTable1, jLabel2);
        }

    }
    
    private List<Object[]> ultimaSeleccionOfertas;

// Método que debe llamar tu MenuDeslizable antes de abrir la ventana
public void guardarSeleccionActual(List<Object[]> seleccion) {
    this.ultimaSeleccionOfertas = seleccion;
}

public List<Object[]> getUltimaSeleccion() {
    return this.ultimaSeleccionOfertas;
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the paintEditor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        contenedorTabla = new javax.swing.JScrollPane();
        listaProducto = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        activos = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        comboOrdenProductos = new javax.swing.JComboBox<>();
        lblVerificador = new javax.swing.JLabel();
        btnFiltrarExcel = new javax.swing.JButton();

        setClosable(true);
        setIconifiable(true);
        setResizable(true);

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
        listaProducto.setRowMargin(0);
        listaProducto.setShowHorizontalLines(false);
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

        jPanel1.add(contenedorTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 30, 230, 20));

        jLabel2.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                jLabel2PropertyChange(evt);
            }
        });
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 110, 20));

        activos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ACTIVOS", "INACTIVOS" }));
        activos.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                activosItemStateChanged(evt);
            }
        });
        activos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                activosActionPerformed(evt);
            }
        });
        jPanel1.add(activos, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 10, 130, -1));

        jButton1.setText("Limpiar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, -1, -1));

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
        jPanel1.add(txtBuscarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, 230, -1));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 43, 890, 460));

        jLabel1.setText("Buscar:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, -1, -1));

        jLabel3.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel3.setText("LISTA PRODUCTOS");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 230, -1));

        comboOrdenProductos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Codigo", "Descripcion", "Mas Stock", "menos Stock", "Proveedor", "Rubro", "Mas Caro", "Mas Barato", "Seleccionados" }));
        comboOrdenProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboOrdenProductosActionPerformed(evt);
            }
        });
        jPanel1.add(comboOrdenProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 10, 100, -1));

        lblVerificador.setText("1");
        jPanel1.add(lblVerificador, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 20, -1));

        btnFiltrarExcel.setText("Filtrar");
        btnFiltrarExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrarExcelActionPerformed(evt);
            }
        });
        jPanel1.add(btnFiltrarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 10, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 547, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel2PropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_jLabel2PropertyChange
       
  if (!jLabel2.getText().equals("")) {
        new Alerta(jLabel2.getText(), new Color(154, 205, 50), this);
        
        Controlador.ControladorProducto cp = new Controlador.ControladorProducto();
        java.util.List<String> yaSeleccionados = new java.util.ArrayList<>(seleccionGlobal);

        // 1. Cargamos los productos (esto suele resetear el foco y el orden visual)
        cp.muestraProductosPersistente(jTable1, 1,
                txtBuscarProducto.getText(),
                activos.getSelectedItem().toString(),
                yaSeleccionados);

        // 2. RE-ESTABLECER EL MENÚ AL FRENTE
    if (menuInferior != null) {
    SwingUtilities.invokeLater(() -> {
        // 1. Forzamos al padre a "olvidar" la posición anterior del menú
        Container padre = menuInferior.getParent();
        if (padre != null) {
            // Recalcula el layout para evitar los fantasmas que se ven en la foto
            menuInferior.ajustarPosicionManual();
            
            // 2. Traer al frente absoluto (capa 0)
            padre.setComponentZOrder(menuInferior, 0);
            
            // 3. Limpieza visual profunda
            menuInferior.revalidate();
            menuInferior.repaint();
            padre.repaint(); 
        }
    });
}

        
        jLabel2.setText("");
    }
    }//GEN-LAST:event_jLabel2PropertyChange

    private void activosItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_activosItemStateChanged
     sincronizarSeleccion();
    ControladorProducto cp = new ControladorProducto();
    java.util.List<String> yaSeleccionados = new java.util.ArrayList<>(seleccionGlobal);

    cp.muestraProductosPersistente(jTable1, 1,
            txtBuscarProducto.getText(),
            activos.getSelectedItem().toString(),
            yaSeleccionados);

    // ... (Toda tu lógica actual de visibilidad de botones originales) ...

    // --- 🔹 NUEVO: REDIBUJAR EL MENÚ DESLIZABLE ---
    if (menuInferior != null) {
        menuInferior.actualizarBotonesCondicionales();
    }
    
    actualizarEstadoBotonSeleccion();

        if (menuInferior != null) {
        menuInferior.actualizarBotonesCondicionales();
    }
    }//GEN-LAST:event_activosItemStateChanged
private void actualizarEstadoBotonSeleccion() {
    boolean hayMarcadosEnVista = false;
    for (int i = 0; i < jTable1.getRowCount(); i++) {
        if ((Boolean) jTable1.getValueAt(i, 0)) {
            hayMarcadosEnVista = true;
            break; 
        }
    }
    // El menú ahora tiene un método público para esto
    menuInferior.actualizarEstiloSeleccion(hayMarcadosEnVista);
}
    private void listaProductoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_listaProductoFocusLost
contenedorTabla.setVisible(false);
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
        ControladorProducto cp = new ControladorProducto();

        contenedorTabla.setVisible(false);
        txtBuscarProducto.setText(listaProducto.getValueAt(listaProducto.getSelectedRow(), 0).toString());
        txtBuscarProducto.transferFocus();

        cp.muestraProductos(jTable1, 1,
                txtBuscarProducto.getText(), activos.getSelectedItem().toString());


    }//GEN-LAST:event_listaProductoMouseClicked

    private void listaProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyPressed

        if (evt.getKeyCode() == KeyEvent.VK_ENTER && !txtBuscarProducto.getText().equals("")) {

            ControladorProducto cp = new ControladorProducto();
            contenedorTabla.setVisible(false);
            txtBuscarProducto.setText(listaProducto.getValueAt(listaProducto.getSelectedRow(), 0).toString());
            txtBuscarProducto.transferFocus();

            cp.muestraProductos(jTable1, 1,
                    txtBuscarProducto.getText(), activos.getSelectedItem().toString());

        }

        System.out.println("    aqui piertde ");
    }//GEN-LAST:event_listaProductoKeyPressed

    private void listaProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_listaProductoKeyReleased

    private void listaProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_listaProductoKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_listaProductoKeyTyped

    private void txtBuscarProductoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtBuscarProductoFocusGained
        // fucuseadoprod = true;
        txtBuscarProducto.selectAll();
    }//GEN-LAST:event_txtBuscarProductoFocusGained

    private void txtBuscarProductoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtBuscarProductoFocusLost
        /*
        if (txtBuscarProducto.getText().equals("")) {
            codigoProducto.setText("");
            prCosto.setText("");
            prVenta.setText("");
            texfieldStock.setText("");
            descripcionProd.setText("");
            fieldCantidad.setText("");

            contenedorTabla.setVisible(false);
        }

        if (!listaProducto.isColumnSelected(0)) {
            contenedorTabla.setVisible(false);
            if (!txtBuscarProducto.getText().equals("")) {

                Controlador.ControladorVenta objetoVenta = new ControladorVenta();

                Mensaje mj = objetoVenta.SeleccionarProductosVentaFocusLost(listaProducto, fieldCantidad,
                    codigoProducto, txtBuscarProducto, prCosto, prVenta,
                    buscaCliente, contenedorTabla, texfieldStock, descripcionProd, 1);
                if (mj != null) {
                    mostrarAlerta(mj.getMensaje(), mj.getCodigo());
                }

            } else {
                codigoProducto.setText("");
                prCosto.setText("");
                prVenta.setText("");
                texfieldStock.setText("");
                descripcionProd.setText("");
                fieldCantidad.setText("");
            }

            if (txtBuscarProducto.getText().equals("")) {
                contenedorTabla.setVisible(false);
            }
        }
         */
    }//GEN-LAST:event_txtBuscarProductoFocusLost

    private void txtBuscarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductoActionPerformed

    }//GEN-LAST:event_txtBuscarProductoActionPerformed

    private void txtBuscarProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyPressed

    }//GEN-LAST:event_txtBuscarProductoKeyPressed

    private void txtBuscarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyReleased
        jPanel1.setComponentZOrder(contenedorTabla, 0);
        jPanel1.repaint();
        Controlador.ControladorVenta objetoVenta = new ControladorVenta();
        boolean returno = objetoVenta.buscarProducto(txtBuscarProducto, listaProducto, contenedorTabla, activos.getSelectedItem().toString());
        ControladorProducto cp = new ControladorProducto();

        cp.muestraProductos(jTable1, 1,
                txtBuscarProducto.getText(), activos.getSelectedItem().toString());

        if (evt.getKeyCode() == KeyEvent.VK_ENTER && !txtBuscarProducto.getText().equals("")) {
            //    fucuseadoprod = false;
            listaProducto.changeSelection(0, 0, false, false);
            listaProducto.requestFocus();

            if (returno == false) {
                contenedorTabla.setVisible(false);
          new Alerta("No se encontraron coincidencias.", new Color(154, 205, 50), this);
          
                txtBuscarProducto.requestFocus();
                txtBuscarProducto.selectAll();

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

    private void comboOrdenProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboOrdenProductosActionPerformed
        String sel = comboOrdenProductos.getSelectedItem().toString();
        ControladorProducto cp = new ControladorProducto();

        switch (sel) {
            case "Seleccionados":

                cp.ordenarTablaProductos(jTable1, 0, true); // true para que los marcados suban

                break;
            case "Codigo":
                cp.ordenarTablaProductos(jTable1, 1, false); // Columna 1 (ID)
                break;
            case "Descripcion":
                cp.ordenarTablaProductos(jTable1, 2, false); // Columna 2 (Texto)
                break;
            case "Mas Caro":
                cp.ordenarTablaProductos(jTable1, 4, true);  // Columna 4 (Venta) - Mayor arriba
                break;
            case "Mas Barato":
                cp.ordenarTablaProductos(jTable1, 4, false); // Columna 4 (Venta) - Menor arriba
                break;
            case "Mas Stock":
                cp.ordenarTablaProductos(jTable1, 5, true);  // Columna 5 (Stock) - Mayor arriba
                break;
            case "menos Stock":
                cp.ordenarTablaProductos(jTable1, 5, false); // Columna 5 (Stock) - Menor arriba
                break;
            case "Proveedor":
                cp.ordenarTablaProductos(jTable1, 6, false); // Columna 6 (Texto)
                break;
            case "Rubro":
                cp.ordenarTablaProductos(jTable1, 7, false); // Columna 7 (Texto)
                break;
        }

    }//GEN-LAST:event_comboOrdenProductosActionPerformed

    private void btnFiltrarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarExcelActionPerformed

        sincronizarSeleccion(); // 🔹 Guardamos lo marcado antes de que la tabla cambie

        if (filtroPersistente == null) {
            java.awt.Window parent = javax.swing.SwingUtilities.getWindowAncestor(this);
            filtroPersistente = new DialogFiltroExcel(parent);
        }

        filtroPersistente.setVisible(true);

        if (filtroPersistente.isConfirmado()) {
            // Pasamos la lista global convertida a List
            java.util.List<String> yaSeleccionados = new java.util.ArrayList<>(seleccionGlobal);

            new Controlador.ControladorProducto().filtrarProductosExcel(
                    jTable1,
                    filtroPersistente.getIdsRubros(),
                    filtroPersistente.getIdsProvs(),
                    filtroPersistente.getStocksSeleccionados(),
                    yaSeleccionados
            );
        }

    }//GEN-LAST:event_btnFiltrarExcelActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        if (jTable1.getSelectedColumn() == 0) {
            sincronizarSeleccion();
        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void activosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_activosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_activosActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
   txtBuscarProducto.setText("");
   refrescarTablaActual();
    }//GEN-LAST:event_jButton1ActionPerformed
// Dentro del botón "Filtrar" de tu ventana de productos

 public void refrescarTablaActual() {
    // 1. Sincronizar (en este caso estará vacía si vienes de un clear())
    sincronizarSeleccion();
    
    // 2. Cargar DATOS (El controlador limpia la tabla y pone filas nuevas)
    Controlador.ControladorProducto cp = new Controlador.ControladorProducto();
    cp.muestraProductosPersistente(
        jTable1, 
        1, 
        txtBuscarProducto.getText(), 
        activos.getSelectedItem().toString(), 
        new java.util.ArrayList<>(seleccionGlobal)
    );

    // 3. REAPLICAR ESTILO Y ANCHOS (Fundamental para que no se desacomode)
   cp. ajustarAparienciaTabla(jTable1);
    
    // 4. Actualizar el botón maestro
    actualizarEstadoBotonSeleccion();
}
public class SidebarAnimado extends JPanel {
    public final int ANCHO_MIN = 50;  // Solo iconos
    public final int ANCHO_MAX = 200; // Iconos + Texto
    public Timer timer;
    public int anchoActual = ANCHO_MIN;

    public SidebarAnimado() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 15));
        setBackground(new Color(33, 37, 41)); // Gris oscuro moderno
        setPreferredSize(new Dimension(ANCHO_MIN, 0));

        // Animación de suavizado
        timer = new Timer(5, e -> {
            if (getMousePosition() != null) { // Mouse adentro: Expandir
                if (anchoActual < ANCHO_MAX) {
                    anchoActual += 10;
                    actualizar();
                }
            } else { // Mouse afuera: Contraer
                if (anchoActual > ANCHO_MIN) {
                    anchoActual -= 10;
                    actualizar();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { timer.start(); }
            @Override
            public void mouseExited(MouseEvent e) { timer.start(); }
        });
    }

    public void actualizar() {
        setPreferredSize(new Dimension(anchoActual, 0));
        revalidate();
        repaint();
    }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> activos;
    private javax.swing.JButton btnFiltrarExcel;
    private javax.swing.JComboBox<String> comboOrdenProductos;
    private javax.swing.JScrollPane contenedorTabla;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblVerificador;
    private javax.swing.JTable listaProducto;
    private javax.swing.JTextField txtBuscarProducto;
    // End of variables declaration//GEN-END:variables
}
