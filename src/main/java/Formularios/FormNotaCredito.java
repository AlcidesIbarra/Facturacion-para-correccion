/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package Formularios;

import Controlador.ControladorFacturas;
import Modelos.DetalleFactura;
import configuracion.Conexion;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class FormNotaCredito extends JInternalFrame {

    private JPanel panelContenedor;
    private List<FilaComponentes> listaFilas;
    private boolean todosSeleccionados = false;
    private JButton btnSeleccionarTodo;
    private int numFactura; // Variable de clase para persistir el ID

    // Clase interna para rastrear componentes y datos
    private class FilaComponentes {
        JPanel panelFila;
        JCheckBox check;
        JLabel lblEan;
        JTextField txtDevolver;
        int maxCant;
        double precioVenta; // Para el cálculo de la nota de crédito

        FilaComponentes(JPanel p, JCheckBox chk, JLabel ean, JTextField dev, int max, double precio) {
            this.panelFila = p;
            this.check = chk;
            this.lblEan = ean;
            this.txtDevolver = dev;
            this.maxCant = max;
            this.precioVenta = precio;
        }

        void actualizarColor() {
            Color colorFondo = check.isSelected() ? new Color(225, 240, 255) : Color.WHITE;
            panelFila.setBackground(colorFondo);
            check.setBackground(colorFondo);
            for (Component c : panelFila.getComponents()) {
                if (!(c instanceof JTextField)) c.setBackground(colorFondo);
            }
        }
    }

    public FormNotaCredito(Integer numeroFactura) {
        super("Nota de Crédito #" + numeroFactura, true, true, true, true);
        this.numFactura = numeroFactura;
        setLayout(new BorderLayout());
        listaFilas = new ArrayList<>();

        // 1. Encabezado alineado
        JPanel panelEncabezado = crearFilaLayout(new JLabel("ST"), new JLabel("EAN"),
                new JLabel("Descripción"), new JLabel("Cant."), new JLabel("Devolver"));
        panelEncabezado.setBackground(new Color(240, 240, 240));
        add(panelEncabezado, BorderLayout.NORTH);

        // 2. Panel Central
        panelContenedor = new JPanel();
        panelContenedor.setLayout(new BoxLayout(panelContenedor, BoxLayout.Y_AXIS));
        panelContenedor.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(panelContenedor);
        scroll.setBorder(new EmptyBorder(5, 5, 5, 5));
        add(scroll, BorderLayout.CENTER);

        cargarDatos(numeroFactura);

        // 3. Panel de Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSeleccionarTodo = new JButton("Seleccionar Todo");
        JButton btnAceptar = new JButton("Procesar Nota");
        JButton btnCancelar = new JButton("Cancelar");

        btnSeleccionarTodo.addActionListener(e -> toggleTodos());
        btnAceptar.addActionListener(e -> procesarNota());
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnSeleccionarTodo);
        panelBotones.add(btnAceptar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        setSize(780, 500);
    }

    private void cargarDatos(Integer numFactura) {
        ControladorFacturas controlador = new ControladorFacturas();
        List<DetalleFactura> detalles = controlador.listarDetalle(numFactura);

        for (DetalleFactura d : detalles) {
            int cantMax = d.getCantidad().intValue();
         double precio = d.getPrecioVenta().doubleValue(); 
            
            JCheckBox chk = new JCheckBox();
            JTextField txtCant = new JTextField("0");
            txtCant.setPreferredSize(new Dimension(45, 22));
            txtCant.setHorizontalAlignment(JTextField.CENTER);
            txtCant.setBackground(new Color(255, 204, 51)); // Amarillo

            JLabel lblEan = new JLabel(String.valueOf(d.getIdProducto()));
            JLabel lblDesc = new JLabel(d.getDescripcionProducto());
            lblDesc.setHorizontalAlignment(SwingConstants.LEFT);
            JLabel lblCant = new JLabel(String.valueOf(cantMax));
            lblCant.setHorizontalAlignment(SwingConstants.CENTER);

            JPanel pFila = crearFilaLayout(chk, lblEan, lblDesc, lblCant, txtCant);
            FilaComponentes filaComp = new FilaComponentes(pFila, chk, lblEan, txtCant, cantMax, precio);

            // Eventos de interacción
            chk.addActionListener(e -> {
                txtCant.setText(chk.isSelected() ? String.valueOf(cantMax) : "0");
                filaComp.actualizarColor();
                verificarEstadoGlobal();
            });

            txtCant.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!chk.isSelected()) {
                        chk.setSelected(true);
                        txtCant.setText(String.valueOf(cantMax));
                        filaComp.actualizarColor();
                        verificarEstadoGlobal();
                    }
                }
            });

            listaFilas.add(filaComp);
            panelContenedor.add(pFila);
        }
    }

    private JPanel crearFilaLayout(Component c1, Component c2, Component c3, Component c4, Component c5) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 5, 2, 5);
        gbc.anchor = GridBagConstraints.WEST;

        c1.setPreferredSize(new Dimension(30, 25));
        gbc.gridx = 0; gbc.weightx = 0; p.add(c1, gbc);

        c2.setPreferredSize(new Dimension(100, 25));
        gbc.gridx = 1; p.add(c2, gbc);

        c3.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 2; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        p.add(c3, gbc);

        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        c4.setPreferredSize(new Dimension(60, 25));
        gbc.gridx = 3; gbc.weightx = 0; p.add(c4, gbc);

       c5.setPreferredSize(new Dimension(55, 25)); // <-- Reducido a 35px de ancho
gbc.gridx = 4;
gbc.weightx = 0; // <-- Cambia esto a 0 para que la columna no intente crecer
gbc.fill = GridBagConstraints.NONE; // <-- Cambia esto a NONE para que respete el PreferredSize
p.add(c5, gbc);
        return p;
    }

  private void procesarNota() {
    Connection conn = null;
    try {
        conn = Conexion.getConexion();
        conn.setAutoCommit(false); // Transacción para asegurar que todo se guarde o nada

        double totalDevolver = 0;
        List<FilaComponentes> seleccionados = new ArrayList<>();

        // 1. Recolectar datos de la interfaz
        for (FilaComponentes f : listaFilas) {
            if (f.check.isSelected()) {
                try {
                    int cant = Integer.parseInt(f.txtDevolver.getText());
                    if (cant > 0) {
                        seleccionados.add(f);
                        totalDevolver += (cant * f.precioVenta);
                    }
                } catch (NumberFormatException e) {
                    // Ignorar filas con texto inválido en cantidad
                }
            }
        }

        if (seleccionados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar al menos un producto con cantidad válida.");
            return;
        }

        // 2. Registrar en la tabla PAGOS (Importe Negativo)
        String sqlPagos = "INSERT INTO pagos (fecha, importe, idcliente, facturaafectada, tipo, metodo) "
                + "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?)";
        PreparedStatement psPago = conn.prepareStatement(sqlPagos);
        psPago.setDouble(1, totalDevolver * -1); // Resta del balance
        psPago.setInt(2, 1); // ID Cliente (puedes parametrizarlo luego)
        psPago.setString(3, "[" + numFactura + "]");
        psPago.setString(4, "DEVOLUCION NOTA CREDITO");
        psPago.setString(5, "Contado");
        psPago.executeUpdate();

        // 3. Actualizar STOCK usando CODIGO_BARRAS
        // Cambiamos id_producto por codigo_barras en el WHERE
        String sqlStock = "UPDATE productos SET stock = stock + ? WHERE codigo_barras = ?";
        PreparedStatement psStock = conn.prepareStatement(sqlStock);
        
        for (FilaComponentes f : seleccionados) {
            int cantDevolver = Integer.parseInt(f.txtDevolver.getText());
            String codigoEan = f.lblEan.getText(); // El texto que muestra el EAN

            psStock.setInt(1, cantDevolver);
            psStock.setString(2, codigoEan); // Se envía como String porque es VARCHAR en la DB
            psStock.addBatch();
        }
        psStock.executeBatch();

        conn.commit(); // Confirmar cambios en la DB
        JOptionPane.showMessageDialog(this, "Nota de crédito procesada con éxito.\nInventario y Caja actualizados.");
        this.dispose();

    } catch (Exception e) {
        if (conn != null) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
        JOptionPane.showMessageDialog(this, "Error al procesar la nota: " + e.getMessage());
        e.printStackTrace();
    }
}


    private void toggleTodos() {
        todosSeleccionados = !todosSeleccionados;
        for (FilaComponentes f : listaFilas) {
            f.check.setSelected(todosSeleccionados);
            f.txtDevolver.setText(todosSeleccionados ? String.valueOf(f.maxCant) : "0");
            f.actualizarColor();
        }
        btnSeleccionarTodo.setText(todosSeleccionados ? "Deseleccionar Todo" : "Seleccionar Todo");
    }

    private void verificarEstadoGlobal() {
        boolean todos = true;
        for (FilaComponentes f : listaFilas) {
            if (!f.check.isSelected()) { todos = false; break; }
        }
        todosSeleccionados = todos;
        btnSeleccionarTodo.setText(todosSeleccionados ? "Deseleccionar Todo" : "Seleccionar Todo");
    }



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 394, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 274, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
