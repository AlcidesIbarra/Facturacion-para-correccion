/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Formularios;

import Controlador.ControladorVenta;
import configuracion.Conexion;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaEtiquetas extends JDialog {
    private List<FilaEtiquetaConfig> listaFilas = new ArrayList<>();
    private JPanel contenedor;
    private JScrollPane scrollSugerencias;
    private JTable tablaSugerencias;
    private JTextField txtBuscador;

    private boolean modoBarras = false; // Por defecto modo precio

public void setModoBarras(boolean modo) {
    this.modoBarras = modo;
    if(modo) setTitle("Configurar Códigos de Barras");
}
    
    public VentanaEtiquetas(List<Object[]> productos) {
        setTitle("Configurar Etiquetas");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setModal(true);
        setLayout(new BorderLayout());

        // --- 1. CABECERA ---
        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelNorte.setBackground(new Color(245, 245, 245));

        txtBuscador = new JTextField();
        txtBuscador.setPreferredSize(new Dimension(235, 25)); 
        
        tablaSugerencias = new JTable();
        scrollSugerencias = new JScrollPane(tablaSugerencias);
        scrollSugerencias.setVisible(false);
        scrollSugerencias.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollSugerencias.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        getLayeredPane().add(scrollSugerencias, JLayeredPane.POPUP_LAYER);

        panelNorte.add(new JLabel("Añadir producto:"));
        panelNorte.add(txtBuscador);
        add(panelNorte, BorderLayout.NORTH);

        // --- 2. CUERPO ---
        contenedor = new JPanel();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.setBackground(Color.WHITE);

        if (productos != null) {
            for (Object[] p : productos) agregarFilaALista(p);
        }

        JScrollPane scrollPrincipal = new JScrollPane(contenedor);
        scrollPrincipal.setBorder(null);
        add(scrollPrincipal, BorderLayout.CENTER);

        // --- 3. LÓGICA DE CIERRE GLOBAL (CLICK FUERA) ---
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event instanceof MouseEvent && event.getID() == MouseEvent.MOUSE_PRESSED) {
                MouseEvent me = (MouseEvent) event;
                // Si el click no es en el buscador ni en la tabla de sugerencias, la ocultamos
                if (!txtBuscador.getBounds().contains(me.getPoint()) && 
                    !scrollSugerencias.getBounds().contains(me.getPoint())) {
                    scrollSugerencias.setVisible(false);
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);

        txtBuscador.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (!txtBuscador.isShowing()) return;
                Point pos = txtBuscador.getLocationOnScreen();
                SwingUtilities.convertPointFromScreen(pos, getLayeredPane());
                scrollSugerencias.setBounds(pos.x, pos.y + txtBuscador.getHeight(), txtBuscador.getWidth(), 150);
                
                ControladorVenta cv = new ControladorVenta();      
                cv.buscarProducto(txtBuscador, tablaSugerencias, scrollSugerencias, "ACTIVOS");

                if (e.getKeyCode() == KeyEvent.VK_ENTER && tablaSugerencias.getRowCount() > 0) {
                    seleccionarProducto(); 
                }
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) scrollSugerencias.setVisible(false);
            }
        });

        tablaSugerencias.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { seleccionarProducto(); }
        });

        // --- 4. BOTONES ESQUINAS ---
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panelSur.setBackground(Color.WHITE);

        JButton btnCancelar = new JButton("CANCELAR");
        btnCancelar.setPreferredSize(new Dimension(140, 40));
        btnCancelar.setBackground(new Color(231, 76, 60));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.addActionListener(e -> dispose());

        JButton btnImprimir = new JButton("IMPRIMIR AHORA");
        btnImprimir.setPreferredSize(new Dimension(160, 40));
        btnImprimir.setBackground(new Color(241, 196, 15));
      btnImprimir.addActionListener(e -> {
    PrinterJob job = PrinterJob.getPrinterJob();
    // LE PASAMOS EL MODO AQUÍ
    job.setPrintable(new ImpresorEtiquetasDirecto(listaFilas, modoBarras));
            if (job.printDialog()) {
                try { job.print(); dispose(); } catch (PrinterException ex) { ex.printStackTrace(); }
            }
        });

        panelSur.add(btnCancelar, BorderLayout.WEST);
        panelSur.add(btnImprimir, BorderLayout.EAST);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void seleccionarProducto() {
        int fila = tablaSugerencias.getSelectedRow();
        if (fila == -1 && tablaSugerencias.getRowCount() > 0) fila = 0; 
        if (fila != -1) {
            String nombre = tablaSugerencias.getValueAt(fila, 0).toString();
            String id = tablaSugerencias.getValueAt(fila, 1).toString();
            Object[] extras = obtenerDatosExtras(id);
            if (extras != null) {
                Object[] p = new Object[6];
                p[0] = extras[0]; p[1] = nombre; p[5] = extras[1];
                agregarFilaALista(p);
                txtBuscador.setText("");
                scrollSugerencias.setVisible(false);
                txtBuscador.requestFocus();
            }
        }
    }

    private Object[] obtenerDatosExtras(String id) {
        Conexion obj = new Conexion();
        Object[] res = new Object[2];
        try {
            String sql = "SELECT codigo_barras, precio_venta FROM productos WHERE id_producto = ?";
            java.sql.Connection con = obj.estableceConexion();
            java.sql.PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, id);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                res[0] = rs.getString("codigo_barras");
                res[1] = rs.getString("precio_venta");
                return res;
            }
        } catch (Exception e) { e.printStackTrace(); } 
        finally { obj.cerrarConexion(); }
        return null;
    }

    private void agregarFilaALista(Object[] data) {
        FilaEtiquetaConfig f = new FilaEtiquetaConfig(data, listaFilas.size(), listaFilas, this);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setPreferredSize(new Dimension(500, 42));
        listaFilas.add(f);
        contenedor.add(f);
        contenedor.revalidate();
        contenedor.repaint();
    }

    public void eliminarFila(FilaEtiquetaConfig f) {
        listaFilas.remove(f);
        contenedor.remove(f);
        contenedor.revalidate();
        contenedor.repaint();
    }
}

class FilaEtiquetaConfig extends JPanel {
    JTextField txtCant = new JTextField("1", 3);
    String codigo, nombre, precio;

    public FilaEtiquetaConfig(Object[] data, int index, List<FilaEtiquetaConfig> lista, VentanaEtiquetas parent) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 235, 235)));

        this.codigo = data[0].toString();
        this.nombre = data[1].toString();
        this.precio = data[5].toString();

        JLabel lbl = new JLabel("  " + nombre + "      ( $ " + precio + " ) ");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel pD = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pD.setOpaque(false);
        
        txtCant.setPreferredSize(new Dimension(35, 25));
        txtCant.setHorizontalAlignment(JTextField.CENTER);

        // --- BOTÓN ELIMINAR (38x30: +3px width, +2px height adicionales) ---
        JButton btnE = new JButton("X");
        btnE.setPreferredSize(new Dimension(38, 30)); 
        btnE.setBackground(new Color(231, 76, 60));
        btnE.setForeground(Color.WHITE);
        btnE.setFont(new Font("SansSerif", Font.BOLD, 14)); 
        btnE.setMargin(new Insets(0, 0, 0, 0));
        btnE.setBorderPainted(false);
        btnE.setFocusPainted(false);
        btnE.addActionListener(e -> parent.eliminarFila(this));

        pD.add(new JLabel("Cant:"));
        pD.add(txtCant);
        pD.add(btnE);

        add(lbl, BorderLayout.CENTER);
        add(pD, BorderLayout.EAST);
    }
}
