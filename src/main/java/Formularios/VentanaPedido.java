/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Formularios;

/**
 *
 * @author ALCIDES
 */
import configuracion.Conexion;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class VentanaPedido extends JDialog {

    private JPanel contenedorFilas;
    private JTextField txtDiasProyeccion;
    private JLabel lblImporteTotal;
    private List<FilaPedido> listaComponentes = new ArrayList<>();

public VentanaPedido(List<Object[]> productosSeleccionados) {
    super((Frame) null, "Gestión de Pedido de Mercadería", true);
    
    setTitle("Configuración de Pedido");
    setSize(850, 650); 
    setLocationRelativeTo(null); 
    setLayout(new BorderLayout());

    // --- 1. PANEL SUPERIOR ---
    JPanel panelSuperior = new JPanel(new GridBagLayout());
    panelSuperior.setBorder(BorderFactory.createTitledBorder("Análisis de Stock y Costos"));
    GridBagConstraints gbcSup = new GridBagConstraints();
    gbcSup.insets = new Insets(10, 15, 10, 15);
    
    JLabel lblTituloSup = new JLabel("DÍAS DE PROYECCIÓN: ");
    lblTituloSup.setFont(new Font("SansSerif", Font.BOLD, 16));
    
    txtDiasProyeccion = new JTextField("30", 5);
    txtDiasProyeccion.setFont(new Font("SansSerif", Font.BOLD, 18));
    txtDiasProyeccion.setHorizontalAlignment(JTextField.CENTER);
    ((AbstractDocument) txtDiasProyeccion.getDocument()).setDocumentFilter(new FiltroNumerico(false)); 

    lblImporteTotal = new JLabel("IMPORTE TOTAL: $ 0.00");
    lblImporteTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
    lblImporteTotal.setForeground(new Color(20, 100, 20)); 

    panelSuperior.add(lblTituloSup, gbcSup);
    panelSuperior.add(txtDiasProyeccion, gbcSup);
    panelSuperior.add(Box.createHorizontalStrut(30), gbcSup); 
    panelSuperior.add(lblImporteTotal, gbcSup);
    
    txtDiasProyeccion.addKeyListener(new KeyAdapter() {
        @Override
        public void keyReleased(KeyEvent e) { actualizarTodo(); }
    });
    add(panelSuperior, BorderLayout.NORTH);

    // --- 2. CONTENEDOR DE FILAS ---
    contenedorFilas = new JPanel();
    contenedorFilas.setLayout(new BoxLayout(contenedorFilas, BoxLayout.Y_AXIS));
    
    // UNIFICADO: Un solo bucle para crear, agregar y dar funcionalidad
    for (int i = 0; i < productosSeleccionados.size(); i++) {
        FilaPedido fila = new FilaPedido(productosSeleccionados.get(i), i % 2 == 0);
        listaComponentes.add(fila);
        contenedorFilas.add(fila);

        // Lógica de navegación con flechas
        final int indexActual = i;
        fila.txtCantidad.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (indexActual + 1 < listaComponentes.size()) {
                        listaComponentes.get(indexActual + 1).txtCantidad.requestFocus();
                        listaComponentes.get(indexActual + 1).txtCantidad.selectAll();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    if (indexActual - 1 >= 0) {
                        listaComponentes.get(indexActual - 1).txtCantidad.requestFocus();
                        listaComponentes.get(indexActual - 1).txtCantidad.selectAll();
                    }
                }
            }
        });
    }

    configurarNavegacionEnter();

    JScrollPane scroll = new JScrollPane(contenedorFilas);
    scroll.getVerticalScrollBar().setUnitIncrement(20);
    add(scroll, BorderLayout.CENTER);

    // --- 3. PANEL INFERIOR ---
    JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
    
    JButton btnWsp = new JButton("WhatsApp");
    btnWsp.setBackground(new Color(37, 211, 102));
    btnWsp.setForeground(Color.WHITE);
    btnWsp.setFont(new Font("SansSerif", Font.BOLD, 11));
    btnWsp.addActionListener(e -> enviarWhatsApp(armarTextoPedido()));

    JButton btnEmail = new JButton("Email");
    btnEmail.setBackground(new Color(66, 133, 244));
    btnEmail.setForeground(Color.WHITE);
    btnEmail.setFont(new Font("SansSerif", Font.BOLD, 11));
    btnEmail.addActionListener(e -> enviarEmail(armarTextoPedido()));

    JButton btnCancelar = new JButton("Cancelar");
    JButton btnConfirmar = new JButton("Confirmar");
    btnConfirmar.setBackground(new Color(129, 199, 132));
    btnConfirmar.setFont(new Font("SansSerif", Font.BOLD, 11));
    
    btnCancelar.addActionListener(e -> dispose());
    btnConfirmar.addActionListener(e -> {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea confirmar y registrar este pedido en la Base de Datos?", "Confirmar Guardado", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            guardarPedidoEnBD();
        }
    });

    panelBotones.add(btnWsp);
    panelBotones.add(btnEmail);
    panelBotones.add(btnCancelar);
    panelBotones.add(btnConfirmar);
    add(panelBotones, BorderLayout.SOUTH);
    
    actualizarTodo();
    
    if (!listaComponentes.isEmpty()) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            listaComponentes.get(0).txtCantidad.requestFocus();
            listaComponentes.get(0).txtCantidad.selectAll();
        });
    }
}


    private void actualizarTodo() {
        double totalGlobal = 0;
        for (FilaPedido f : listaComponentes) {
            f.recalcular();
            totalGlobal += f.obtenerSubtotalCosto();
        }
        lblImporteTotal.setText(String.format("IMPORTE TOTAL: $ %.2f", totalGlobal));
    }
 private void enviarWhatsApp(String mensaje) {
    try {
        // 1. Instanciar preferencias para esta clase
        Preferences prefs = Preferences.userNodeForPackage(VentanaPedido.class);
        
        // 2. Recuperar el último número guardado (si no hay, devuelve vacío "")
        String ultimoNumero = prefs.get("ultimo_numero_wsp", "");

        // 3. Pedir el número al usuario, mostrando el anterior como sugerencia
        String inputNumero = JOptionPane.showInputDialog(this, 
                "Ingrese el número de WhatsApp (sin + ni espacios):\nEjemplo: 388504396", 
                ultimoNumero.isEmpty() ? "388504396" : ultimoNumero);

        if (inputNumero == null || inputNumero.trim().isEmpty()) return;

        // 4. Limpiar y asegurar el prefijo "54"
        String numeroLimpio = inputNumero.trim().replaceAll("\\s+", "");
        if (!numeroLimpio.startsWith("54")) {
            numeroLimpio = "54" + numeroLimpio;
        }

        // 5. GUARDAR el número para la próxima vez
        prefs.put("ultimo_numero_wsp", numeroLimpio);

        // 6. Construir y abrir la URL
        String dominio = "https://wa.me/";
        String mensajeCodificado = java.net.URLEncoder.encode(mensaje, "UTF-8");
        String urlFinal = dominio + numeroLimpio + "/?text=" + mensajeCodificado;

        Desktop.getDesktop().browse(new java.net.URI(urlFinal));
        
    } catch (Exception e) { 
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); 
    }
}
    private void enviarEmail(String mensaje) {
        try {
            String asunto = java.net.URLEncoder.encode("Pedido de Mercadería", "UTF-8");
            String cuerpo = java.net.URLEncoder.encode(mensaje, "UTF-8");
            Desktop.getDesktop().browse(new java.net.URI("mailto:?subject=" + asunto + "&body=" + cuerpo));
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error Email"); }
    }

    private String armarTextoPedido() {
        StringBuilder sb = new StringBuilder();
        sb.append("*SOLICITUD DE PEDIDO*\n\n");
        for (FilaPedido f : listaComponentes) {
            String cant = f.txtCantidad.getText();
            if (!cant.isEmpty() && Double.parseDouble(cant) > 0) {
                sb.append("✅ ").append(f.desc).append(" -> Cant: ").append(cant).append("\n");
            }
        }
        return sb.toString();
    }

    private void configurarNavegacionEnter() {
        for (int i = 0; i < listaComponentes.size(); i++) {
            final int indexActual = i;
            listaComponentes.get(i).txtCantidad.addActionListener(e -> {
                if (indexActual + 1 < listaComponentes.size()) {
                    listaComponentes.get(indexActual + 1).txtCantidad.requestFocus();
                } else {
                  //  procesarPedidoFinal();
                }
            });
        }
    }

    private class FilaPedido extends JPanel {
        JTextField txtCantidad;
        JLabel lblSugerido, lblVentaPeriodo;
        String cod, desc;
        double stockActual, promedioDiario, precioCosto;

        public FilaPedido(Object[] datos, boolean esPar) {
            this.cod = String.valueOf(datos[0]);
            this.desc = String.valueOf(datos[1]);
            this.stockActual = Double.parseDouble(String.valueOf(datos[2]));
            this.promedioDiario = Double.parseDouble(String.valueOf(datos[3]));
            this.precioCosto = Double.parseDouble(String.valueOf(datos[4]));

            setLayout(new GridBagLayout());
            setBackground(esPar ? new Color(245, 245, 245) : Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                new EmptyBorder(1, 5, 1, 5) // Margen vertical mínimo
            ));
            
            // FILAS MÁS CHATAS (30px)
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); 

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(0, 4, 0, 4);

            // LETRA REDUCIDA A 12px
            Font fBase = new Font("SansSerif", Font.PLAIN, 12);
            Font fBold = new Font("SansSerif", Font.BOLD, 12);

            // CÓDIGO
            gbc.gridx = 0; gbc.weightx = 0;
            JLabel lCod = new JLabel(cod);
            lCod.setFont(fBase); lCod.setPreferredSize(new Dimension(105, 22));
            add(lCod, gbc);

            // DESCRIPCIÓN
            gbc.gridx = 1; gbc.weightx = 1.0;
            JLabel lDesc = new JLabel(desc);
            lDesc.setFont(fBold); add(lDesc, gbc);

            // VENTA PERIODO
            gbc.gridx = 2; gbc.weightx = 0;
            lblVentaPeriodo = new JLabel("VTA: 0");
            lblVentaPeriodo.setFont(fBase); lblVentaPeriodo.setPreferredSize(new Dimension(80, 22));
            add(lblVentaPeriodo, gbc);

            // STOCK
            gbc.gridx = 3; gbc.weightx = 0;
            String stTxt = (stockActual == (long) stockActual) ? String.format("%d", (long) stockActual) : String.format("%.1f", stockActual);
            JLabel lStock = new JLabel("STK: " + stTxt);
            lStock.setFont(fBase); lStock.setPreferredSize(new Dimension(75, 22));
            lStock.setHorizontalAlignment(SwingConstants.RIGHT);
            add(lStock, gbc);

            // LABEL PEDIR
            gbc.gridx = 4; gbc.weightx = 0;
            JLabel pLabel = new JLabel("PED:");
            pLabel.setFont(fBase); add(pLabel, gbc);

            // TEXTFIELD MÁS CHATO (26px)
            gbc.gridx = 5; gbc.weightx = 0;
            txtCantidad = new JTextField(4);
            txtCantidad.setFont(fBold);
            ((AbstractDocument) txtCantidad.getDocument()).setDocumentFilter(new FiltroNumerico(true));
            txtCantidad.setPreferredSize(new Dimension(48, 26)); 
            add(txtCantidad, gbc);

            // SUGERIDO
            gbc.gridx = 6; gbc.weightx = 0;
            lblSugerido = new JLabel("SUG: 0");
            lblSugerido.setFont(fBold); lblSugerido.setPreferredSize(new Dimension(85, 22));
            lblSugerido.setForeground(new Color(0, 102, 204));
            lblSugerido.setHorizontalAlignment(SwingConstants.RIGHT);
            add(lblSugerido, gbc);

            txtCantidad.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) { actualizarTodo(); }
            });
        }

        public void recalcular() {
            try {
                int d = txtDiasProyeccion.getText().isEmpty() ? 0 : Integer.parseInt(txtDiasProyeccion.getText());
                double vtaP = promedioDiario * d;
                lblVentaPeriodo.setText("VTA: " + (long) Math.ceil(vtaP));
                lblSugerido.setText("SUG: " + (long) Math.ceil(Math.max(0, vtaP - stockActual)));
            } catch (Exception e) {}
        }

        public double obtenerSubtotalCosto() {
            try {
                if (txtCantidad.getText().isEmpty()) return 0;
                return Double.parseDouble(txtCantidad.getText()) * precioCosto;
            } catch (Exception e) { return 0; }
        }
    }
/*
    private void procesarPedidoFinal() {
        int confirm = JOptionPane.showConfirmDialog(this, "¿Guardar pedido?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
*/
    class FiltroNumerico extends DocumentFilter {
        private boolean decimal;
        public FiltroNumerico(boolean decimal) { this.decimal = decimal; }
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String res = actual.substring(0, offset) + text + actual.substring(offset + length);
            if (res.isEmpty() || (decimal ? res.matches("\\d*\\.?\\d*") : res.matches("\\d*"))) super.replace(fb, offset, length, text, attrs);
        }
    }
    
    private void guardarPedidoEnBD() {
    java.sql.Connection conn = null;
    try {
        conn = Conexion.getConexion(); // Asegurate que esta clase y método existan
        conn.setAutoCommit(false); // Iniciamos transacción para seguridad

        // 1. Insertar el encabezado del pedido
        String sqlPedido = "INSERT INTO pedido_stock (dias_proyeccion, monto_estimado) VALUES (?, ?)";
        java.sql.PreparedStatement psPedido = conn.prepareStatement(sqlPedido, java.sql.Statement.RETURN_GENERATED_KEYS);
        
        int dias = txtDiasProyeccion.getText().isEmpty() ? 0 : Integer.parseInt(txtDiasProyeccion.getText());
        psPedido.setInt(1, dias);
        
        // Calculamos el monto total recorriendo las filas
        double totalGlobal = 0;
        for (FilaPedido f : listaComponentes) {
            totalGlobal += f.obtenerSubtotalCosto();
        }
        psPedido.setDouble(2, totalGlobal);
        psPedido.executeUpdate();

        // Obtenemos el ID del pedido recién creado
        java.sql.ResultSet rs = psPedido.getGeneratedKeys();
        int idPedido = 0;
        if (rs.next()) idPedido = rs.getInt(1);

        // 2. Insertar los productos en el detalle
        String sqlDetalle = "INSERT INTO detalle_pedido_stock (fk_pedido, fk_producto, cantidad_pedida, stock_al_momento, venta_promedio_diaria) VALUES (?, ?, ?, ?, ?)";
        java.sql.PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);

        for (FilaPedido f : listaComponentes) {
            String cantTxt = f.txtCantidad.getText();
            if (!cantTxt.isEmpty() && Double.parseDouble(cantTxt) > 0) {
                psDetalle.setInt(1, idPedido);
                psDetalle.setString(2, f.cod); // Código de barras
                psDetalle.setDouble(3, Double.parseDouble(cantTxt));
                psDetalle.setDouble(4, f.stockActual);
                psDetalle.setDouble(5, f.promedioDiario);
                psDetalle.addBatch(); // Agregamos al lote para rapidez
            }
        }
        
        psDetalle.executeBatch();
        conn.commit(); // Guardamos todo definitivamente
        JOptionPane.showMessageDialog(this, "✅ Pedido guardado correctamente en la Base de Datos.");
        dispose(); // Cerramos la ventana al terminar

    } catch (Exception e) {
        if (conn != null) {
            try { conn.rollback(); } catch (java.sql.SQLException ex) { ex.printStackTrace(); }
        }
        JOptionPane.showMessageDialog(this, "❌ Error al guardar en BD: " + e.getMessage());
    }
}
}
