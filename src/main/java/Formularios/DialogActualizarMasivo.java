/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Formularios;

/**
 *
 * @author ALCIDES
 */
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
public class DialogActualizarMasivo extends JDialog {

    private JTextField txtPorcSetCosto, txtPorcSetVenta, txtCostoFijo, txtVentaFijo, txtStock;
    private JCheckBox chkPorcCosto, chkPorcVenta, chkCostoFijo, chkVentaFijo, chkStock;
    private boolean confirmado = false;

    public DialogActualizarMasivo(Window parent) {
        super(parent, "Edición Rápida", ModalityType.APPLICATION_MODAL);
        setSize(260, 220); 
        
        // Posicionamiento (se mantiene igual)
        if (parent != null) {
            try {
                Point loc = parent.getLocationOnScreen();
                int x = loc.x + (parent.getWidth() - this.getWidth()) / 2;
                int y = loc.y + 80;
                this.setLocation(x, y);
            } catch (Exception e) { setLocationRelativeTo(parent); }
        } else { setLocationRelativeTo(null); }

        setLayout(new BorderLayout());

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 3, 3, 3);

        // FILA 1: % COSTO
        chkPorcCosto = new JCheckBox("% Costo");
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1;
        centro.add(chkPorcCosto, gbc);
        txtPorcSetCosto = new JTextField("0"); txtPorcSetCosto.setEnabled(false);
        gbc.gridx = 1; gbc.weightx = 0.9;
        centro.add(txtPorcSetCosto, gbc);

        // FILA 2: % VENTA
        chkPorcVenta = new JCheckBox("% Venta");
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        centro.add(chkPorcVenta, gbc);
        txtPorcSetVenta = new JTextField("0"); txtPorcSetVenta.setEnabled(false);
        gbc.gridx = 1;
        centro.add(txtPorcSetVenta, gbc);

        // FILA 3: COSTO FIJO
        chkCostoFijo = new JCheckBox("$ Costo");
        gbc.gridx = 0; gbc.gridy = 2;
        centro.add(chkCostoFijo, gbc);
        txtCostoFijo = new JTextField("0.00"); txtCostoFijo.setEnabled(false);
        gbc.gridx = 1;
        centro.add(txtCostoFijo, gbc);

        // FILA 4: VENTA FIJA
        chkVentaFijo = new JCheckBox("$ Venta");
        gbc.gridx = 0; gbc.gridy = 3;
        centro.add(chkVentaFijo, gbc);
        txtVentaFijo = new JTextField("0.00"); txtVentaFijo.setEnabled(false);
        gbc.gridx = 1;
        centro.add(txtVentaFijo, gbc);

        // FILA 5: STOCK
        chkStock = new JCheckBox("Stock");
        gbc.gridx = 0; gbc.gridy = 4;
        centro.add(chkStock, gbc);
        txtStock = new JTextField("0"); txtStock.setEnabled(false);
        gbc.gridx = 1;
        centro.add(txtStock, gbc);

        // --- 🔹 NUEVA LÓGICA: SELECCIONAR TODO AL HACER CLIC / FOCO ---
        configurarSeleccionAlFoco(txtPorcSetCosto);
        configurarSeleccionAlFoco(txtPorcSetVenta);
        configurarSeleccionAlFoco(txtCostoFijo);
        configurarSeleccionAlFoco(txtVentaFijo);
        configurarSeleccionAlFoco(txtStock);

        // --- LÓGICA DE ACTIVACIÓN ---
        chkPorcCosto.addActionListener(e -> { 
            txtPorcSetCosto.setEnabled(chkPorcCosto.isSelected()); 
            if(chkPorcCosto.isSelected()) { chkCostoFijo.setSelected(false); txtCostoFijo.setEnabled(false); txtPorcSetCosto.requestFocus(); } 
        });
        chkCostoFijo.addActionListener(e -> { 
            txtCostoFijo.setEnabled(chkCostoFijo.isSelected()); 
            if(chkCostoFijo.isSelected()) { chkPorcCosto.setSelected(false); txtPorcSetCosto.setEnabled(false); txtCostoFijo.requestFocus(); } 
        });
        chkPorcVenta.addActionListener(e -> { 
            txtPorcSetVenta.setEnabled(chkPorcVenta.isSelected()); 
            if(chkPorcVenta.isSelected()) { chkVentaFijo.setSelected(false); txtVentaFijo.setEnabled(false); txtPorcSetVenta.requestFocus(); } 
        });
        chkVentaFijo.addActionListener(e -> { 
            txtVentaFijo.setEnabled(chkVentaFijo.isSelected()); 
            if(chkVentaFijo.isSelected()) { chkPorcVenta.setSelected(false); txtPorcSetVenta.setEnabled(false); txtVentaFijo.requestFocus(); } 
        });
        chkStock.addActionListener(e -> { 
            txtStock.setEnabled(chkStock.isSelected()); 
            if(chkStock.isSelected()) txtStock.requestFocus(); 
        });

        // --- BOTÓN APLICAR ---
        JButton btn = new JButton("APLICAR CAMBIOS");
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBackground(new Color(0, 123, 255));
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> { confirmado = true; dispose(); });
        
        JPanel sur = new JPanel(new GridLayout(1, 1));
        sur.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        sur.add(btn);

        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }

    /**
     * 🔹 Agrega el comportamiento de "Seleccionar Todo" al JTextField
     */
    private void configurarSeleccionAlFoco(JTextField campo) {
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                // SwingUtilities garantiza que la selección se aplique después de que el campo reciba el foco
                javax.swing.SwingUtilities.invokeLater(() -> campo.selectAll());
            }
        });
    }

    public Map<String, Double> getValores() {
        Map<String, Double> mapa = new HashMap<>();
        try {
            if (chkPorcCosto.isSelected()) mapa.put("porcCosto", Double.parseDouble(txtPorcSetCosto.getText().replace(",", ".")));
            if (chkCostoFijo.isSelected()) mapa.put("fijoCosto", Double.parseDouble(txtCostoFijo.getText().replace(",", ".")));
            if (chkPorcVenta.isSelected()) mapa.put("porcVenta", Double.parseDouble(txtPorcSetVenta.getText().replace(",", ".")));
            if (chkVentaFijo.isSelected()) mapa.put("fijoVenta", Double.parseDouble(txtVentaFijo.getText().replace(",", ".")));
            if (chkStock.isSelected())    mapa.put("stock", Double.parseDouble(txtStock.getText().replace(",", ".")));
        } catch (NumberFormatException e) {
            // Manejo de error básico (podrías usar tu clase Alerta aquí)
        }
        return mapa;
    }

    public boolean isConfirmado() { return confirmado; }
}
