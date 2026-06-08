/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package Formularios;


import Controlador.ControladorCaja;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormCierreCaja extends javax.swing.JInternalFrame {

    // --- Declaración de Componentes de la Pestaña 1 ---
    public JTextField txtContadoSist, txtTarjetaSist, txtTransfSist, txtQrSist, txtCtaSist, txtTotalSist, txtEfectivoReal;
    public JButton btnConfirmarCierre;

    // --- Declaración de Componentes de la Pestaña 2 ---
    public JTextField txtFechaDesde, txtFechaHasta;
    public JButton btnFiltrarHistorial;
    public JTable tablaAuditoria;
    private JScrollPane scrollTabla;

    public FormCierreCaja() {
        super("Módulo Cierre de Caja", true, true, true, true);
        setSize(650, 480);
        setLayout(new BorderLayout());

        // Componente de pestañas principal
        JTabbedPane tabbedPane = new JTabbedPane();

        // 1. INICIALIZAR Y CONSTRUIR PESTAÑA 1 (Cierre Diario)
        JPanel panelCierre = new JPanel(new GridBagLayout());
        panelCierre.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        System.out.println("hola undo");
        // Inicializar campos como no editables
        txtContadoSist = crearTextFieldMoneda(false);
        txtTarjetaSist = crearTextFieldMoneda(false);
        txtTransfSist = crearTextFieldMoneda(false);
        txtQrSist = crearTextFieldMoneda(false);
        txtCtaSist = crearTextFieldMoneda(false);
        
        txtTotalSist = crearTextFieldMoneda(false);
        txtTotalSist.setFont(txtTotalSist.getFont().deriveFont(Font.BOLD, 14f));
        txtTotalSist.setForeground(new Color(27, 94, 32)); // Verde oscuro estético

        txtEfectivoReal = crearTextFieldMoneda(true);
        txtEfectivoReal.setFont(txtEfectivoReal.getFont().deriveFont(Font.BOLD, 14f));
        configurarSeleccionAlFoco(txtEfectivoReal);

      btnConfirmarCierre = new JButton("Confirmar Cierre Diario");
        btnConfirmarCierre.setFont(btnConfirmarCierre.getFont().deriveFont(Font.BOLD));

        // Añadir elementos al layout de la Pestaña 1
        colocarFila(panelCierre, gbc, 0, "💵 Contado (Efectivo Sistema):", txtContadoSist);
        colocarFila(panelCierre, gbc, 1, "💳 Tarjeta Crédito/Débito:", txtTarjetaSist);
        colocarFila(panelCierre, gbc, 2, "🏦 Transferencia Bancaria:", txtTransfSist);
        colocarFila(panelCierre, gbc, 3, "📱 Código QR / Virtual:", txtQrSist);
        colocarFila(panelCierre, gbc, 4, "📝 Cuenta Corriente (Fíado):", txtCtaSist);
        
        // Línea divisoria visual
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panelCierre.add(new JSeparator(JSeparator.HORIZONTAL), gbc);
        
        gbc.gridwidth = 1;
        colocarFila(panelCierre, gbc, 6, "📊 TOTAL NETO EN SISTEMA:", txtTotalSist);
        colocarFila(panelCierre, gbc, 7, "📥 EFECTIVO REAL EN CAJA:", txtEfectivoReal);

        // Botón de confirmación centrado abajo
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 0, 0, 0);
        panelCierre.add(btnConfirmarCierre, gbc);

        // 2. INICIALIZAR Y CONSTRUIR PESTAÑA 2 (Historial)
        JPanel panelHistorial = new JPanel(new BorderLayout());
        panelHistorial.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtFechaDesde = new JTextField(10);
        txtFechaHasta = new JTextField(10);
        btnFiltrarHistorial = new JButton("Filtrar Historial");

        panelFiltros.add(new JLabel("Desde (AAAA-MM-DD):"));
        panelFiltros.add(txtFechaDesde);
        panelFiltros.add(new JLabel("Hasta (AAAA-MM-DD):"));
        panelFiltros.add(txtFechaHasta);
        panelFiltros.add(btnFiltrarHistorial);

        tablaAuditoria = new JTable();
        scrollTabla = new JScrollPane(tablaAuditoria);

        panelHistorial.add(panelFiltros, BorderLayout.NORTH);
        panelHistorial.add(scrollTabla, BorderLayout.CENTER);

        // Agregar las dos pestañas al contenedor principal
        tabbedPane.addTab("Cierre de Caja Diario", panelCierre);
        tabbedPane.addTab("Historial y Auditoría", panelHistorial);
        add(tabbedPane, BorderLayout.CENTER);

        // 🔥 CORRECCIÓN CRÍTICA: Forzar el renderizado físico de los componentes
        this.revalidate();
        this.repaint();
               ejecutarCargaInicialAsincrona();
    } 

    // --- Métodos de Ayuda para simplificar el código ---
    private JTextField crearTextFieldMoneda(boolean editable) {
        JTextField tf = new JTextField("0.00");
        tf.setEditable(editable);
        tf.setHorizontalAlignment(JTextField.RIGHT);
        tf.setPreferredSize(new Dimension(150, 26));
        return tf;
    }

    private void colocarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JTextField campo) {
        gbc.gridy = fila;
        
        // Columna etiqueta
        gbc.gridx = 0; gbc.weightx = 0.3;
        gbc.anchor = GridBagConstraints.LINE_START;
        panel.add(new JLabel(etiqueta), gbc);
        
        // Columna Campo de entrada
        gbc.gridx = 1; gbc.weightx = 0.7;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(campo, gbc);
    }

    private void configurarSeleccionAlFoco(JTextField textField) {
        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
         javax.swing.SwingUtilities.invokeLater(() -> textField.selectAll());
            }
        });
    }
public void ejecutarCargaInicialAsincrona() {
    // Obtenemos la fecha de hoy en formato YYYY-MM-DD compatible con SQLite
    java.time.LocalDate fechaHoy = java.time.LocalDate.now();
    java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String hoy = fechaHoy.format(formato);
    
    // Cambiamos el cursor a modo espera de forma local en el frame
    this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

    // Usamos SwingWorker para que la consulta SQL viaje por la red sin congelar la visual
    new javax.swing.SwingWorker<Void, Void>() {
        private double cContado, cTarjeta, cTransf, cQr, cCtaCte, sistemaTotal;

        @Override
        protected Void doInBackground() throws Exception {
            Controlador.ControladorCaja controlador = new Controlador.ControladorCaja();
            
            // Consultamos los 5 métodos reales mapeados en tu base de datos
            cContado = controlador.calcularVentasPorMetodo("Contado", hoy);
            cTarjeta = controlador.calcularVentasPorMetodo("Tarjeta", hoy);
            cTransf = controlador.calcularVentasPorMetodo("Transferencia", hoy);
            cQr = controlador.calcularVentasPorMetodo("QR", hoy);
            cCtaCte = controlador.calcularVentasPorMetodo("Cuenta Corriente", hoy);
            
            sistemaTotal = cContado + cTarjeta + cTransf + cQr + cCtaCte;
            return null;
        }

        @Override
        protected void done() {
            try {
                // Inyectamos los montos recuperados directamente en tus JTextFields de código puro
                txtContadoSist.setText(String.format(java.util.Locale.US, "%.2f", cContado));
                txtTarjetaSist.setText(String.format(java.util.Locale.US, "%.2f", cTarjeta));
                txtTransfSist.setText(String.format(java.util.Locale.US, "%.2f", cTransf));
                txtQrSist.setText(String.format(java.util.Locale.US, "%.2f", cQr));
                txtCtaSist.setText(String.format(java.util.Locale.US, "%.2f", cCtaCte));
                txtTotalSist.setText(String.format(java.util.Locale.US, "%.2f", sistemaTotal));
                
                // Ponemos el foco directo en el campo donde el cajero debe tipear el dinero físico
                txtEfectivoReal.requestFocusInWindow();
                
            } catch (Exception e) {
                System.err.println("Error al renderizar montos de caja: " + e.getMessage());
            } finally {
                // Restauramos el cursor normal del frame
                FormCierreCaja.this.setCursor(java.awt.Cursor.getDefaultCursor());
            }
        }
    }.execute();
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
