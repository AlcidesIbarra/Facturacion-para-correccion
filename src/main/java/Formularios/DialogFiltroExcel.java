/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Formularios;

/**
 *
 * @author ALCIDES
 */
import javax.swing.SwingUtilities;
import java.awt.KeyboardFocusManager; //
import DAO.CheckBoxId;
import DAO.DaoProducto;
import DAO.DaoProveedor;
import DAO.DaoRubro;
import Modelos.ModeloProveedor;
import Modelos.ModeloRubro;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import DAO.DaoProducto;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class DialogFiltroExcel extends JDialog {

    private JPanel panelRubros, panelProvs, panelStock;
    private JTextField txtBuscaRubro, txtBuscaProv, txtBuscaStock;
    private boolean confirmado = false;
    private boolean bloqueado = false;

    // Clases internas con soporte visual y teclado
    private class CheckBoxId extends JCheckBox {
        private int id;
        public CheckBoxId(String nombre, int id) { 
            super(nombre); this.id = id; 
            configurarEstiloYTeclado(this);
        }
        public int getId() { return id; }
    }

    private class CheckBoxStock extends JCheckBox {
        private double valor;
        public CheckBoxStock(String texto, double valor) { 
            super(texto); this.valor = valor; 
            configurarEstiloYTeclado(this);
        }
        public double getValor() { return valor; }
    }


    
    public DialogFiltroExcel(Window parent) {
        super(parent, "Filtros Inteligentes con Buscador", ModalityType.APPLICATION_MODAL);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel centro = new JPanel(new GridLayout(1, 3, 10, 0));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Inicializamos buscadores
        txtBuscaRubro = crearCampoBusqueda();
        txtBuscaProv = crearCampoBusqueda();
        txtBuscaStock = crearCampoBusqueda();

        panelRubros = crearColumna(centro, "Rubros", txtBuscaRubro);
        panelProvs = crearColumna(centro, "Proveedores", txtBuscaProv);
        panelStock = crearColumna(centro, "Stock Disponible", txtBuscaStock);

        add(centro, BorderLayout.CENTER);

        // Botones inferior
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnRestablecer = new JButton("Limpiar Filtros");
        btnRestablecer.addActionListener(e -> {
            txtBuscaRubro.setText(""); txtBuscaProv.setText(""); txtBuscaStock.setText("");
            restablecerTodo();
        });

        JButton btnAplicar = new JButton("Aplicar Filtros");
        btnAplicar.setBackground(new Color(0, 150, 136));
        btnAplicar.setForeground(Color.WHITE);
        btnAplicar.addActionListener(e -> { confirmado = true; this.setVisible(false); });

        sur.add(btnRestablecer);
        sur.add(btnAplicar);
        add(sur, BorderLayout.SOUTH);

        refrescarPaneles(); 
    }

    private JTextField crearCampoBusqueda() {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(100, 25));
        tf.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                // Al escribir, solo refrescamos visualmente los paneles
                refrescarPaneles();
            }
        });
        return tf;
    }

    private void configurarEstiloYTeclado(JCheckBox chk) {
        chk.setBackground(Color.WHITE);
        chk.setOpaque(true);
        chk.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                chk.setBackground(new Color(204, 229, 255));
                chk.scrollRectToVisible(new Rectangle(0, 0, chk.getWidth(), chk.getHeight()));
            }
            @Override
            public void focusLost(FocusEvent e) { chk.setBackground(Color.WHITE); }
        });
        chk.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                Component actual = (Component) e.getSource();
                Container padre = actual.getParent();
                Component[] hermanos = padre.getComponents();
                int idx = -1;
                for(int i=0; i<hermanos.length; i++) if(hermanos[i] == actual) { idx = i; break; }

                if (e.getKeyCode() == KeyEvent.VK_DOWN && idx < hermanos.length - 1) {
                    hermanos[idx + 1].requestFocus();
                } else if (e.getKeyCode() == KeyEvent.VK_UP && idx > 0) {
                    hermanos[idx - 1].requestFocus();
                }
            }
        });
    }

    private JPanel crearColumna(JPanel principal, String titulo, JTextField buscador) {
        JPanel contenedor = new JPanel(new BorderLayout(0, 5));
        contenedor.setBorder(BorderFactory.createTitledBorder(titulo));
        
        // Panel interno para la lista
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        
        JScrollPane scroll = new JScrollPane(p);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        scroll.setBorder(null);

        contenedor.add(buscador, BorderLayout.NORTH); // Buscador arriba
        contenedor.add(scroll, BorderLayout.CENTER);   // Lista abajo
        
        principal.add(contenedor);
        return p; // Retornamos el panel donde se agregan los CheckBox
    }

    private void refrescarPaneles() {
        if (bloqueado) return;
        bloqueado = true;
        
        Component conFoco = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        String textoFoco = (conFoco instanceof JCheckBox) ? ((JCheckBox) conFoco).getText() : null;

        List<Integer> r = getIdsRubros();
        List<Integer> p = getIdsProvs();
        List<Double> s = getStocksSeleccionados();
        
        actualizarContenido(panelRubros, "id_categoria", r, p, s, textoFoco, txtBuscaRubro.getText());
        actualizarContenido(panelProvs, "id_proveedor", r, p, s, textoFoco, txtBuscaProv.getText());
        actualizarContenido(panelStock, "stock", r, p, s, textoFoco, txtBuscaStock.getText());
        
        bloqueado = false;
    }

    private void actualizarContenido(JPanel panel, String tipo, List<Integer> r, List<Integer> p, List<Double> s, String textoFoco, String filtroTexto) {
        List<String> marcados = new ArrayList<>();
        for (Component c : panel.getComponents()) {
            if (c instanceof JCheckBox && ((JCheckBox) c).isSelected()) marcados.add(((JCheckBox) c).getText());
        }
        
        panel.removeAll();
        DaoProducto dao = new DaoProducto();
        List<Object[]> datos = dao.obtenerFiltrosDisponibles(tipo, 
            tipo.equals("id_categoria") ? new ArrayList<>() : r, 
            tipo.equals("id_proveedor") ? new ArrayList<>() : p, 
            tipo.equals("stock") ? new ArrayList<>() : s);
        
        for (Object[] fila : datos) {
            String nombre = (tipo.equals("stock")) ? fila[0].toString() : fila[1].toString();
            
            // --- FILTRO EN TIEMPO REAL ---
            if (!filtroTexto.isEmpty() && !nombre.toLowerCase().contains(filtroTexto.toLowerCase())) {
                continue; // Si no coincide con el buscador, no lo agregamos al panel
            }

            JCheckBox chk;
            if (tipo.equals("stock")) {
                double val = Double.parseDouble(fila[0].toString());
                chk = new CheckBoxStock((val == (long) val) ? String.format("%d", (long) val) : String.format("%.2f", val), val);
            } else {
                chk = new CheckBoxId(fila[1].toString(), Integer.parseInt(fila[0].toString()));
            }
            
            if (marcados.contains(chk.getText())) chk.setSelected(true);
            if (chk.getText().equals(textoFoco)) SwingUtilities.invokeLater(chk::requestFocusInWindow);

            chk.addActionListener(e -> refrescarPaneles());
            panel.add(chk);
        }
        panel.revalidate(); panel.repaint();
    }

    // Métodos de obtención de Ids (se mantienen iguales)
    public List<Integer> getIdsRubros() {
        List<Integer> ids = new ArrayList<>();
        for (Component c : panelRubros.getComponents()) if (c instanceof CheckBoxId && ((CheckBoxId) c).isSelected()) ids.add(((CheckBoxId) c).getId());
        return ids;
    }
    public List<Integer> getIdsProvs() {
        List<Integer> ids = new ArrayList<>();
        for (Component c : panelProvs.getComponents()) if (c instanceof CheckBoxId && ((CheckBoxId) c).isSelected()) ids.add(((CheckBoxId) c).getId());
        return ids;
    }
    public List<Double> getStocksSeleccionados() {
        List<Double> lista = new ArrayList<>();
        for (Component c : panelStock.getComponents()) if (c instanceof CheckBoxStock && ((CheckBoxStock) c).isSelected()) lista.add(((CheckBoxStock) c).getValor());
        return lista;
    }

    public void restablecerTodo() {
        desmarcarPanel(panelRubros); desmarcarPanel(panelProvs); desmarcarPanel(panelStock);
        refrescarPaneles();
    }
    private void desmarcarPanel(JPanel panel) {
        for (Component c : panel.getComponents()) if (c instanceof JCheckBox) ((JCheckBox) c).setSelected(false);
    }
    @Override public void setVisible(boolean b) { if (b) confirmado = false; super.setVisible(b); }
    public boolean isConfirmado() { return confirmado; }
    public boolean hayFiltrosActivos() {
    // 1. Verificar si hay texto en los buscadores
    if (!txtBuscaRubro.getText().trim().isEmpty() || 
        !txtBuscaProv.getText().trim().isEmpty() || 
        !txtBuscaStock.getText().trim().isEmpty()) {
        return true;
    }
    
    // 2. Verificar si hay algún CheckBox seleccionado en los paneles
    // Usamos los métodos que ya tenés definidos
    if (!getIdsRubros().isEmpty() || 
        !getIdsProvs().isEmpty() || 
        !getStocksSeleccionados().isEmpty()) {
        return true;
    }
    
    return false;
}

}
