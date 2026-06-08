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
import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Timer;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.text.*;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.text.*;

public class VentanaOfertas extends JDialog {

    private FormProducto formPadre;
    private JPanel contenedorFilas;
    private List<FilaOferta> listaComponentes = new ArrayList<>();
    private JDateChooser jdInicio, jdFin;
    private JButton btnSelTodo;
    private Timer timerReloj;

    // --- CONFIGURACIÓN DE ANCHOS ESTRICTA ---
    private final int[] ANCHOS = {35, 105, 305, 185, 85, 85, 90}; 

    private final Font fTitulos = new Font("SansSerif", Font.BOLD, 12);
    private final Font fNormal = new Font("SansSerif", Font.PLAIN, 11);
    private final Font fReloj = new Font("Monospaced", Font.BOLD, 11);

    public VentanaOfertas(FormProducto padre, List<Object[]> productos) {
        super((Frame) null, "Gestión de Ofertas y Tiempo Real", true);
        this.formPadre = padre;

        setSize(1020, 650); 
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. ENCABEZADO: CONTROLES ---
        JPanel pnlNorte = new JPanel();
        pnlNorte.setLayout(new BoxLayout(pnlNorte, BoxLayout.Y_AXIS));
        
        JPanel pnlControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        pnlControles.setBorder(BorderFactory.createTitledBorder(null, "Configuración", 0, 0, fNormal));
        
        java.util.Date hoy = new java.util.Date();
        jdInicio = new JDateChooser(hoy);
        jdFin = new JDateChooser(hoy);
        jdInicio.setPreferredSize(new Dimension(140, 28));
        jdFin.setPreferredSize(new Dimension(140, 28));

        btnSelTodo = new JButton("🔘 Seleccionar Todo");
        btnSelTodo.setFont(fNormal);
        btnSelTodo.addActionListener(e -> toggleSeleccionTodo());

        pnlControles.add(new JLabel("Inicio:") {{ setFont(fNormal); }}); 
        pnlControles.add(jdInicio);
        pnlControles.add(new JLabel("Fin:") {{ setFont(fNormal); }}); 
        pnlControles.add(jdFin);
        pnlControles.add(Box.createHorizontalStrut(20));
        pnlControles.add(btnSelTodo);
        
        // --- CABECERA DE TABLA ---
        JPanel pnlHeaderCols = new JPanel(new GridBagLayout());
        pnlHeaderCols.setBackground(new Color(225, 225, 225));
        pnlHeaderCols.setPreferredSize(new Dimension(1000, 28)); 
        
        String[] titulos = {"Sel", "Código", "Descripción", "Oferta Vigente", "Inicio", "Fin", "Restante"};
        GridBagConstraints gbcH = new GridBagConstraints();
        gbcH.fill = GridBagConstraints.BOTH;
        gbcH.insets = new Insets(0, 0, 0, 0); 

        for (int i = 0; i < titulos.length; i++) {
            gbcH.weightx = (i == 2) ? 1.0 : 0; 
            pnlHeaderCols.add(crearCeldaHeader(titulos[i], ANCHOS[i]), gbcH);
        }

        pnlNorte.add(pnlControles);
        pnlNorte.add(pnlHeaderCols);
        add(pnlNorte, BorderLayout.NORTH);

        // --- 2. CUERPO: LISTADO ---
        contenedorFilas = new JPanel();
        contenedorFilas.setLayout(new BoxLayout(contenedorFilas, BoxLayout.Y_AXIS));
        JPanel pnlWrapper = new JPanel(new BorderLayout());
        pnlWrapper.add(contenedorFilas, BorderLayout.NORTH);
        pnlWrapper.setBackground(Color.WHITE);

        actualizarListaCompleta(productos);
        add(new JScrollPane(pnlWrapper), BorderLayout.CENTER);

        // --- 3. PANEL ACCIONES ---
        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        pnlAcciones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        pnlAcciones.add(crearBotonAccion("🎁 Promo XxY", new Color(155, 89, 182), e -> validarYAccionar(1)));
        pnlAcciones.add(crearBotonAccion("🏷️ % Descuento", new Color(52, 152, 219), e -> validarYAccionar(2)));
        pnlAcciones.add(crearBotonAccion("📦 Crear Combo", new Color(46, 204, 113), e -> validarYAccionar(3)));
        pnlAcciones.add(crearBotonAccion("❌ Quitar Oferta", new Color(149, 165, 166), e -> quitarOfertasSeleccionadas()));
        
        pnlAcciones.add(Box.createHorizontalStrut(40));
        pnlAcciones.add(crearBotonAccion("Finalizar y Salir", new Color(50, 50, 50), e -> dispose()));

        add(pnlAcciones, BorderLayout.SOUTH);

        timerReloj = new Timer(1000, e -> {
            for (FilaOferta f : listaComponentes) f.actualizarContador();
        });
        timerReloj.start();
    }

    private JLabel crearCeldaHeader(String txt, int ancho) {
        JLabel l = new JLabel(txt, SwingConstants.CENTER);
        l.setPreferredSize(new Dimension(ancho, 28));
        l.setFont(fTitulos);
        l.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));
        return l;
    }

    private JButton crearBotonAccion(String txt, Color col, ActionListener action) {
        JButton b = new JButton(txt);
        b.setBackground(col); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setFont(fTitulos);
        b.setPreferredSize(new Dimension(155, 36));
        b.addActionListener(action);
        return b;
    }

    private void toggleSeleccionTodo() {
        boolean hayDesmarcado = listaComponentes.stream().anyMatch(f -> !f.check.isSelected());
        for (FilaOferta f : listaComponentes) f.check.setSelected(hayDesmarcado);
        btnSelTodo.setText(hayDesmarcado ? "🔘 Deseleccionar" : "🔘 Seleccionar Todo");
    }

    private void actualizarListaCompleta(List<Object[]> productos) {
        contenedorFilas.removeAll();
        listaComponentes.clear();
        Map<String, Object[]> infoOfertas = buscarOfertasEnBD();
        for (int i = 0; i < productos.size(); i++) {
            Object[] data = productos.get(i);
            FilaOferta fila = new FilaOferta(data[0].toString(), data[1].toString(), infoOfertas.get(data[0].toString()), i % 2 == 0);
            listaComponentes.add(fila);
            contenedorFilas.add(fila);
        }
    if (listaComponentes != null && !listaComponentes.isEmpty()) {
    SwingUtilities.invokeLater(() -> {
        listaComponentes.get(0).requestFocusInWindow();
    });
}
        revalidate(); repaint();
    }

    private Map<String, Object[]> buscarOfertasEnBD() {
        Map<String, Object[]> mapa = new HashMap<>();
        String sql = "SELECT od.codigo_barras, o.tipo_oferta, o.nombre_oferta, o.fecha_inicio, o.fecha_fin " +
                     "FROM oferta_detalles od JOIN ofertas o ON od.id_oferta = o.id_oferta " +
                     "WHERE o.activo = 1 AND o.fecha_fin >= CURRENT_TIMESTAMP";
        try (Connection con = new configuracion.Conexion().estableceConexion();
             ResultSet rs = con.prepareStatement(sql).executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("codigo_barras"), new Object[]{
                    rs.getString("nombre_oferta"), rs.getTimestamp("fecha_fin"),
                    rs.getString("fecha_inicio"), rs.getString("fecha_fin")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return mapa;
    }

    // --- CLASE FILA (TECLADO + CLIC INTEGRADO) ---
    private class FilaOferta extends JPanel {
        JCheckBox check;
        String codigo;
        JLabel lblTiempo, lblFInicio, lblFFin, lblOferta, lblDesc, lblCod;
        java.util.Date dFin;

        public FilaOferta(String cod, String desc, Object[] datos, boolean par) {
            this.codigo = cod;
            setLayout(new GridBagLayout());
            setBackground(par ? Color.WHITE : new Color(245, 245, 245));
            setMaximumSize(new Dimension(2000, 26)); 
            setFocusable(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            check = new JCheckBox(); check.setOpaque(false);
            lblCod = new JLabel(cod) {{ setFont(fNormal); }};
            lblDesc = new JLabel(desc) {{ setFont(fNormal); }};
            
            String txtO = (datos != null) ? datos[0].toString() : "Sin Oferta";
            lblOferta = new JLabel(txtO) {{ setFont(fNormal.deriveFont(Font.BOLD)); }};
            lblOferta.setForeground(txtO.equals("Sin Oferta") ? Color.GRAY : new Color(20, 110, 20));

            String fIn = (datos != null) ? datos[2].toString().substring(0, 10) : "-";
            String fFi = (datos != null) ? datos[3].toString().substring(0, 10) : "-";
            
            lblFInicio = new JLabel(fIn, SwingConstants.CENTER) {{ setFont(fNormal); }};
            lblFFin = new JLabel(fFi, SwingConstants.CENTER) {{ setFont(fNormal); }};
            lblTiempo = new JLabel("--:--:--", SwingConstants.CENTER) {{ setFont(fReloj); }};
            
            if (datos != null) this.dFin = new java.util.Date(((Timestamp)datos[1]).getTime());

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.BOTH;
            g.insets = new Insets(0, 0, 0, 0); 

            addCell(check, ANCHOS, 0, g);
            addCell(lblCod, ANCHOS, 0, g);
            addCell(lblDesc, ANCHOS, 1.0, g); 
            addCell(lblOferta, ANCHOS, 0, g);
            addCell(lblFInicio, ANCHOS, 0, g);
            addCell(lblFFin, ANCHOS, 0, g);
            addCell(lblTiempo, ANCHOS, 0, g);

            // EVENTOS MOUSE
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { 
                    requestFocusInWindow();
                    check.setSelected(!check.isSelected()); 
                }
                @Override public void mouseEntered(MouseEvent e) { setBackground(new Color(225, 245, 255)); }
                @Override public void mouseExited(MouseEvent e) { setBackground(par ? Color.WHITE : new Color(245, 245, 245)); }
            };
            this.addMouseListener(ma);

            // EVENTOS TECLADO
            this.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    int index = listaComponentes.indexOf(FilaOferta.this);
                    if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        check.setSelected(!check.isSelected());
                    } else if (e.getKeyCode() == KeyEvent.VK_DOWN && index < listaComponentes.size() - 1) {
                        listaComponentes.get(index + 1).requestFocusInWindow();
                    } else if (e.getKeyCode() == KeyEvent.VK_UP && index > 0) {
                        listaComponentes.get(index - 1).requestFocusInWindow();
                    }
                }
            });
            
            this.addFocusListener(new FocusListener() {
    @Override
    public void focusGained(FocusEvent e) {
        // Color celeste cuando la fila está seleccionada con las flechas
        setBackground(new Color(200, 230, 255)); 
    }

    @Override
    public void focusLost(FocusEvent e) {
        // Volver al color original (blanco o gris) cuando pierde el foco
        setBackground(par ? Color.WHITE : new Color(245, 245, 245));
    }
});

            actualizarContador();
        }

        private void addCell(Component c, int[] anchos, double weight, GridBagConstraints g) {
            int col = getComponentCount();
            g.weightx = weight;
            c.setPreferredSize(new Dimension(anchos[col], 25));
            add(c, g);
        }

        public void actualizarContador() {
            if (dFin == null) return;
            long diff = dFin.getTime() - System.currentTimeMillis();
            if (diff <= 0) {
                lblTiempo.setText("VENCIDA"); lblTiempo.setForeground(Color.RED);
            } else {
                long h = diff/3600000; long m = (diff/60000)%60; long s = (diff/1000)%60;
                lblTiempo.setText(String.format("%02d:%02d:%02d", h, m, s));
                lblTiempo.setForeground(new Color(211, 84, 0));
            }
        }
    }

    private void validarYAccionar(int tipo) {
        List<String> seleccion = getCodigosSeleccionados();
        if (seleccion.isEmpty()) { mostrarAlertaLocal("Seleccione productos", 2); return; }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String fIn = sdf.format(jdInicio.getDate());
        Calendar cal = Calendar.getInstance(); cal.setTime(jdFin.getDate());
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
        String fFi = sdf.format(cal.getTime());
        switch(tipo) {
            case 1: abrirDialogoPromo(seleccion, fIn, fFi); break;
            case 2: abrirDialogoDescuento(seleccion, fIn, fFi); break;
            case 3: abrirDialogoCombo(seleccion, fIn, fFi); break;
        }
    }

    private List<String> getCodigosSeleccionados() {
        List<String> cods = new ArrayList<>();
        for (FilaOferta f : listaComponentes) if (f.check.isSelected()) cods.add(f.codigo);
        return cods;
    }

    private void quitarOfertasSeleccionadas() {
        List<String> cods = getCodigosSeleccionados();
        if(cods.isEmpty()) return;
        new DAO.DaoProducto().desactivarOfertas(cods);
        actualizarListaCompleta(formPadre.getUltimaSeleccion());
    }

    private void abrirDialogoPromo(List<String> cods, String in, String fi) {
        JPanel p = new JPanel();
        JTextField tx = crearCampoNumerico(2); JTextField ty = crearCampoNumerico(2);
        p.add(new JLabel("Lleva:")); p.add(tx); p.add(new JLabel("Paga:")); p.add(ty);
        if (JOptionPane.showConfirmDialog(this, p, "Promo XxY", 2) == 0) {
            if(tx.getText().isEmpty() || ty.getText().isEmpty()) return;
            new DAO.DaoProducto().guardarOfertaMasiva("PROMOCION", tx.getText()+"x"+ty.getText(), Double.parseDouble(tx.getText()), Double.parseDouble(ty.getText()), cods, in, fi);
            actualizarListaCompleta(formPadre.getUltimaSeleccion());
        }
    }

    private void abrirDialogoDescuento(List<String> cods, String in, String fi) {
        JPanel p = new JPanel();
        JTextField td = crearCampoNumerico(2);
        p.add(new JLabel("Descuento %:")); p.add(td);
        if (JOptionPane.showConfirmDialog(this, p, "Configurar Descuento", 2) == 0) {
            if(td.getText().isEmpty()) return;
            new DAO.DaoProducto().guardarOfertaMasiva("DESCUENTO", td.getText()+"% Descuento", Double.parseDouble(td.getText()), 0, cods, in, fi);
            actualizarListaCompleta(formPadre.getUltimaSeleccion());
        }
    }

  private void abrirDialogoCombo(List<String> cods, String in, String fi) {
    JPanel p = new JPanel(new BorderLayout(5, 5));
    JTextArea taDesc = new JTextArea(3, 20); 
    taDesc.setLineWrap(true);
    JTextField tp = crearCampoNumerico(8); // Aquí se ingresa el precio final del combo
    
    p.add(new JLabel("Nombre del Combo:"), BorderLayout.NORTH);
    p.add(new JScrollPane(taDesc), BorderLayout.CENTER);
    
    JPanel pp = new JPanel(new FlowLayout(FlowLayout.LEFT));
    pp.add(new JLabel("Precio Final del Combo $:")); 
    pp.add(tp);
    p.add(pp, BorderLayout.SOUTH);

    if (JOptionPane.showConfirmDialog(this, p, "Nuevo Combo", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
        if(tp.getText().isEmpty() || taDesc.getText().isEmpty()) return;
        
        // v1 va en 0 (porque no es porcentaje ni cantidad fija de un solo item)
        // v2 es el PRECIO FINAL que el usuario escribió (ej: 5000)
        double precioFinal = Double.parseDouble(tp.getText());
        
        new DAO.DaoProducto().guardarOfertaMasiva("COMBO", taDesc.getText(), 0, precioFinal, cods, in, fi);
        actualizarListaCompleta(formPadre.getUltimaSeleccion());
    }
}

    private JTextField crearCampoNumerico(int limite) {
        JTextField f = new JTextField(limite);
        ((AbstractDocument)f.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text.matches("\\d*") && (fb.getDocument().getLength() + text.length() - length) <= limite) super.replace(fb, offset, length, text, attrs);
            }
        });
        return f;
    }

public void mostrarAlertaLocal(String p, Integer c) {
    final JPanel glass = (JPanel) this.getGlassPane();
    glass.removeAll();
    glass.setLayout(new GridBagLayout());
    
    JPanel popup = new JPanel();
    popup.setLayout(new BoxLayout(popup, BoxLayout.Y_AXIS));
    popup.setBackground((c == 1) ? new Color(154, 205, 50, 230) : new Color(255, 120, 0, 230));
    popup.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 25, 15, 25));

    JLabel m = new JLabel("<html><center>" + p + "</center></html>");
    
    // Configuración de Fuente: Tamaño grande, Negrita y Espaciado
    java.util.Map<java.awt.font.TextAttribute, Object> atributos = new java.util.HashMap<>();
    atributos.put(java.awt.font.TextAttribute.TRACKING, 0.3); 
    
    // .deriveFont(20f) -> Cambia el tamaño. IMPORTANTE: Usar 'f' para que reconozca que es el tamaño (float)
    m.setFont(fNormal.deriveFont(Font.BOLD, 17f).deriveFont(atributos));
    
    m.setForeground(Color.WHITE);
    m.setAlignmentX(Component.CENTER_ALIGNMENT);
    
    popup.add(m);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0; gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.NORTH;
    gbc.insets = new java.awt.Insets(30, 0, 0, 0); // Un poco más de margen desde arriba
    gbc.weighty = 1.0;

    glass.add(popup, gbc);
    glass.setVisible(true);
    
    Timer timer = new Timer(3000, e -> glass.setVisible(false));
    timer.setRepeats(false);
    timer.start();
}

}
