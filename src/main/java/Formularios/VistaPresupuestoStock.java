/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package Formularios;

/**
 *
 * @author ALCIDES
 */
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VistaPresupuestoStock extends JInternalFrame {

    // Componentes principales de la interfaz
    public JTextField txtBuscarProductoPresupuesto;
    public JTextField fieldCantidadPresupuesto;
    public JLabel lblImporteTotal;
    public JTable tbResumenPresupuesto;
    public JScrollPane scrollTabla;
    public JTextField txtDiasProyeccion;
    
    // Botones inferiores
    public JButton btnWhatsApp;
    public JButton btnEmail;
    public JButton btnCancelar;
    public JButton btnConfirmar;

    public VistaPresupuestoStock() {
        // Configuración básica del contenedor interno
        super("Análisis de Stock y Costos", true, true, true, true);
        this.setSize(900, 550);
        this.getContentPane().setBackground(new Color(210, 215, 223)); // Gris del fondo
        this.setLayout(new BorderLayout(10, 10));

        initComponentesSuperiores();
        initTablaCentral();
        initBotonesInferiores();
    }

    /**
     * PANEL SUPERIOR: Días de proyección e Importe Total
     */
    private void initComponentesSuperiores() {
        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(new Color(210, 215, 223));
        panelSuperior.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);

        // Etiqueta Días de Proyección
        JLabel lblDias = new JLabel("DÍAS DE PROYECCIÓN:");
        lblDias.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        panelSuperior.add(lblDias, gbc);

        // Input de Días (Cajita Amarilla de la imagen)
        txtDiasProyeccion = new JTextField("30", 4);
        txtDiasProyeccion.setFont(new Font("Arial", Font.BOLD, 14));
        txtDiasProyeccion.setHorizontalAlignment(JTextField.CENTER);
        txtDiasProyeccion.setBackground(new Color(254, 210, 71)); // Amarillo
        txtDiasProyeccion.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        gbc.gridx = 1; gbc.gridy = 0;
        panelSuperior.add(txtDiasProyeccion, gbc);

        // Espacio intermedio expandible
        gbc.gridx = 2; gbc.weightx = 1.0;
        panelSuperior.add(new JLabel(""), gbc);

        // Importe Total (Texto Verde)
        lblImporteTotal = new JLabel("IMPORTE TOTAL: $ 0,00");
        lblImporteTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblImporteTotal.setForeground(new Color(34, 112, 63)); // Verde oscuro
        gbc.gridx = 3; gbc.weightx = 0.0;
        panelSuperior.add(lblImporteTotal, gbc);

        this.add(panelSuperior, BorderLayout.NORTH);
    }

    /**
     * PANEL CENTRAL: JTable que emula las filas grises y naranjas de la captura
     */
    private void initTablaCentral() {
        // Nombres de las columnas exactas de tu diseño
        String[] columnas = {"CÓDIGO", "DESCRIPCIÓN", "VTA", "STK", "PEDIDO", "SUG"};

        // Modelo de tabla restringiendo la edición SÓLO a la columna PEDIDO (índice 4)
        DefaultTableModel modelo = new DefaultTableModel(null, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Sólo el pedido se edita
            }
        };

        tbResumenPresupuesto = new JTable(modelo);
        tbResumenPresupuesto.setRowHeight(30); // Filas altas como en tu imagen
        tbResumenPresupuesto.setFont(new Font("Arial", Font.PLAIN, 12));
        tbResumenPresupuesto.setBackground(new Color(235, 238, 242)); // Fondo gris claro de fila
        tbResumenPresupuesto.setSelectionBackground(new Color(180, 200, 220));

        // RENDERIZADOR PERSONALIZADO PARA LA COLUMNA NARANJA (PEDIDO)
        tbResumenPresupuesto.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(254, 192, 67)); // Color naranja idéntico a tu mockup
                c.setForeground(Color.BLACK);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Arial", Font.BOLD, 12));
                return c;
            }
        });

        // Alinear al centro las columnas numéricas de datos fijos (VTA, STK, SUG)
        DefaultTableCellRenderer renderCentrado = new DefaultTableCellRenderer();
        renderCentrado.setHorizontalAlignment(SwingConstants.CENTER);
        tbResumenPresupuesto.getColumnModel().getColumn(2).setCellRenderer(renderCentrado);
        tbResumenPresupuesto.getColumnModel().getColumn(3).setCellRenderer(renderCentrado);
        tbResumenPresupuesto.getColumnModel().getColumn(5).setCellRenderer(renderCentrado);

        // Ajuste de anchos de columna relativos
        tbResumenPresupuesto.getColumnModel().getColumn(0).setPreferredWidth(120); // Código
        tbResumenPresupuesto.getColumnModel().getColumn(1).setPreferredWidth(350); // Descripción
        tbResumenPresupuesto.getColumnModel().getColumn(4).setPreferredWidth(60);  // Pedido naranja

        scrollTabla = new JScrollPane(tbResumenPresupuesto);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        this.add(scrollTabla, BorderLayout.CENTER);
    }

    /**
     * PANEL INFERIOR: Botonera con diseño y colores idénticos a la imagen
     */
    private void initBotonesInferiores() {
        JPanel panelInferior = new JPanel();
        panelInferior.setBackground(new Color(210, 215, 223));
        panelInferior.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 15));

        // Botón WhatsApp (Verde brillante)
        btnWhatsApp = new JButton("WhatsApp");
        btnWhatsApp.setBackground(new Color(37, 211, 102));
        btnWhatsApp.setForeground(Color.WHITE);
        btnWhatsApp.setFont(new Font("Arial", Font.BOLD, 11));

        // Botón Email (Azul suave)
        btnEmail = new JButton("Email");
        btnEmail.setBackground(new Color(88, 144, 255));
        btnEmail.setForeground(Color.WHITE);
        btnEmail.setFont(new Font("Arial", Font.BOLD, 11));

        // Botón Cancelar (Gris tradicional)
        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("Arial", Font.PLAIN, 12));

        // Botón Confirmar (Verde pastel de cierre)
        btnConfirmar = new JButton("Confirmar");
        btnConfirmar.setBackground(new Color(163, 235, 163));
        btnConfirmar.setFont(new Font("Arial", Font.BOLD, 12));

        // Agregamos al flujo de la botonera derecha
        panelInferior.add(btnWhatsApp);
        panelInferior.add(btnEmail);
        panelInferior.add(btnCancelar);
        panelInferior.add(btnConfirmar);

        this.add(panelInferior, BorderLayout.SOUTH);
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
