package Formularios;

import DAO.DaoProducto;
import configuracion.Conexion;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaAjusteStock extends JDialog {
    private JPanel contenedorFilas;
    private List<FilaAjuste> listaComponentes = new ArrayList<>();
    private final int[] ANCHOS = {120, 260, 80, 80, 80}; 

private List<Object[]> listaOriginal; 

public VentanaAjusteStock(List<Object[]> productos) {
    super((Frame) null, "Ajuste de Stock", true);
    this.listaOriginal = productos; 
  
        setSize(680, 500); 
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- ENCABEZADO ---
        JPanel panelHeader = new JPanel(new GridBagLayout());
        panelHeader.setBackground(new Color(230, 230, 230));
        panelHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        
        String[] titulos = {"CÓDIGO", "DESCRIPCIÓN", "SIST.", "REAL", "DIF."};
        for (int i = 0; i < titulos.length; i++) {
            panelHeader.add(crearCeldaHeader(titulos[i], ANCHOS[i], i));
        }
        add(panelHeader, BorderLayout.NORTH);

        // --- CONTENIDO ---
          contenedorFilas = new JPanel();
        contenedorFilas.setLayout(new BoxLayout(contenedorFilas, BoxLayout.Y_AXIS));
        
        // Creamos un panel "envolvedor" para forzar que las filas se peguen arriba
        JPanel pnlWrapper = new JPanel(new BorderLayout());
        pnlWrapper.add(contenedorFilas, BorderLayout.NORTH); // <--- Esto es la clave
        pnlWrapper.setBackground(Color.WHITE); // O el color de fondo que prefieras

        for (int i = 0; i < productos.size(); i++) {
            FilaAjuste fila = new FilaAjuste(productos.get(i), i % 2 == 0, i);
            listaComponentes.add(fila);
            contenedorFilas.add(fila);
        }

        JScrollPane scroll = new JScrollPane(pnlWrapper); // Pasamos el wrapper al scroll
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16); // Scroll más suave
        add(scroll, BorderLayout.CENTER);
        // --- BOTONES ---
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnGuardar = new JButton("Confirmar");
        btnGuardar.setPreferredSize(new Dimension(100, 30));
        btnGuardar.addActionListener(e -> guardarAjusteConKardex());
        
        panelBotones.add(new JButton("Cancelar") {{ addActionListener(e -> dispose()); }});
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);

        if (!listaComponentes.isEmpty()) {
            javax.swing.SwingUtilities.invokeLater(() -> listaComponentes.get(0).txtIngreso.requestFocus());
        }
    }
private int idHojaVinculada = -1;

public VentanaAjusteStock(List<Object[]> productos, int idHoja) {
    this(productos); // Llama al constructor que ya tenés
    this.idHojaVinculada = idHoja;
    setTitle("Carga de Planilla #" + idHoja);
}
   private void guardarAjusteConKardex() {
    Conexion objetoConexion = new Conexion();
    Connection con = objetoConexion.estableceConexion();
    
    String sqlUpdate = "UPDATE productos SET stock = ? WHERE codigo_barras = ?";
    // El Kardex registra quién, cuándo y por qué cambió el stock
    String sqlKardex = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad_entrada, cantidad_salida, stock_anterior, stock_actual, observaciones) "
                     + "SELECT id_producto, ?, ?, ?, ?, ?, ? FROM productos WHERE codigo_barras = ?";

    try {
        con.setAutoCommit(false);
        PreparedStatement psUp = con.prepareStatement(sqlUpdate);
        PreparedStatement psKa = con.prepareStatement(sqlKardex);

        for (int i = 0; i < listaComponentes.size(); i++) {
            FilaAjuste f = listaComponentes.get(i);
            double real = f.getValorReal();
            double dif = real - f.stockSistema;

            if (dif != 0) {
                // 1. Actualizar Stock en Base de Datos
                psUp.setDouble(1, real);
                psUp.setString(2, f.codigo);
                psUp.executeUpdate();

                // 2. Registrar en el Kardex
                psKa.setString(1, "AJUSTE_MANUAL");
                psKa.setDouble(2, dif > 0 ? dif : 0); // Entrada si sumaste
                psKa.setDouble(3, dif < 0 ? Math.abs(dif) : 0); // Salida si restaste
                psKa.setDouble(4, f.stockSistema);
                psKa.setDouble(5, real);
                psKa.setString(6, "Ajuste manual desde inventario");
                psKa.setString(7, f.codigo);
                psKa.executeUpdate();

                // 3. ACTUALIZAR LA LISTA EN MEMORIA (Sincronización)
                // Usamos el índice [2] porque ahí es donde tu jButton8 guarda el stock
                listaOriginal.get(i)[2] = real; 
            }
        }
        
        con.commit();
        JOptionPane.showMessageDialog(this, "Stock actualizado y Kardex registrado.");
        if (idHojaVinculada != -1) {
    new DaoProducto().marcarHojaComoCompletada(idHojaVinculada);
}
        dispose(); // Al cerrar, el WindowListener de la tabla principal se activa solo
        
    } catch (Exception e) {
        try { con.rollback(); } catch (SQLException ex) {}
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    } finally {
        try { con.close(); } catch (SQLException e) {}
    }
}


    private JLabel crearCeldaHeader(String texto, int ancho, int pos) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setPreferredSize(new Dimension(ancho, 25));
        label.setHorizontalAlignment(pos < 2 ? SwingConstants.LEFT : SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        return label;
    }

    private class FilaAjuste extends JPanel {
        String codigo;
        double stockSistema;
        JTextField txtIngreso;
        JLabel lblDif;
        int indice;

        public FilaAjuste(Object[] data, boolean par, int index) {
            this.codigo = data[0].toString();
            this.stockSistema = Double.parseDouble(data[2].toString());
            this.indice = index;

            setLayout(new GridBagLayout());
            setBackground(par ? Color.WHITE : new Color(245, 245, 245));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));
            GridBagConstraints gbc = new GridBagConstraints();

            add(crearCelda(codigo, ANCHOS[0], SwingConstants.LEFT, false), gbc);
            add(crearCelda(data[1].toString(), ANCHOS[1], SwingConstants.LEFT, false), gbc);
            
            String sSis = (stockSistema % 1 == 0) ? String.format("%.0f", stockSistema) : String.format("%.2f", stockSistema);
            add(crearCelda(sSis, ANCHOS[2], SwingConstants.CENTER, false), gbc);

            txtIngreso = new JTextField(sSis);
            txtIngreso.setHorizontalAlignment(JTextField.CENTER);
            txtIngreso.setFont(new Font("SansSerif", Font.BOLD, 13));
            txtIngreso.setPreferredSize(new Dimension(55, 20));

            // --- NAVEGACIÓN POR TECLAS ---
            txtIngreso.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_DOWN) {
                        moverFoco(indice + 1);
                    } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                        moverFoco(indice - 1);
                    }
                }
            });

            JPanel pnlCentrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
            pnlCentrado.setOpaque(false);
            pnlCentrado.setPreferredSize(new Dimension(ANCHOS[3], 24));
            pnlCentrado.add(txtIngreso);
            add(pnlCentrado, gbc);

            lblDif = new JLabel("OK", SwingConstants.CENTER);
            lblDif.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblDif.setForeground(new Color(0, 150, 0));
            lblDif.setPreferredSize(new Dimension(ANCHOS[4], 24));
            add(lblDif, gbc);

            // DocumentListener para el cálculo... (igual al anterior)
            txtIngreso.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { calc(); }
                public void removeUpdate(DocumentEvent e) { calc(); }
                public void changedUpdate(DocumentEvent e) { calc(); }
                void calc() {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        try {
                            double real = Double.parseDouble(txtIngreso.getText());
                            double d = real - stockSistema;
                            if (d == 0) {
                                lblDif.setText("OK"); lblDif.setForeground(new Color(0, 150, 0));
                            } else {
                                String dStr = (d % 1 == 0) ? String.format("%.0f", d) : String.format("%.2f", d);
                                lblDif.setText((d > 0 ? "+" : "") + dStr);
                                lblDif.setForeground(d < 0 ? Color.RED : Color.BLUE);
                            }
                        } catch (Exception ex) { lblDif.setText("?"); }
                    });
                }
            });
            txtIngreso.addFocusListener(new FocusAdapter() { public void focusGained(FocusEvent e) { txtIngreso.selectAll(); }});
        }

        private JLabel crearCelda(String texto, int ancho, int alineacion, boolean bold) {
            JLabel lbl = new JLabel(texto);
            lbl.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 13));
            lbl.setPreferredSize(new Dimension(ancho, 24));
            lbl.setHorizontalAlignment(alineacion);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
            return lbl;
        }

        public double getValorReal() {
            try { return Double.parseDouble(txtIngreso.getText()); } catch (Exception e) { return stockSistema; }
        }
    }

    private void moverFoco(int nuevoIndice) {
        if (nuevoIndice >= 0 && nuevoIndice < listaComponentes.size()) {
            listaComponentes.get(nuevoIndice).txtIngreso.requestFocus();
        }
    }
}
