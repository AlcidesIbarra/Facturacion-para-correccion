package Formularios;

import Formularios.DialogActualizarMasivo; // O el package donde esté tu diálogo
import java.awt.Frame;
import javax.swing.SwingUtilities;
import Controlador.Alerta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Date;
import java.text.SimpleDateFormat;
import Controlador.ControladorProducto;
import Controlador.ControladorAdministracion;
import DAO.DaoProducto;
import Modelos.Mensaje;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class MenuDeslizable extends JPanel {

    private int altoMin = 42;
    private int altoMax = 118;
    private int altoActual = altoMin;
    private Timer timer;
    private boolean debeSubir = false;

    private FormProducto formPadre;
    private JTable tabla;
    private JLabel lblVerif;
    private Set<String> memoriaSeleccion;
    private JComboBox comboActivos;

    private JButton btnNuevo, btnEditar, btnActivar, btnPedido, btnImprimir;
    private JButton btnLimpiar, btnEliminar, btnGestion, btnInventario, btnBarras;
    public JButton btnSeleccionarTodo;
    private JButton btnOfertas, btnGeneraInv, btnEtiquetas;
    private ArrayList<JButton> botonesSoloActivos = new ArrayList<>();

    private JButton btnFlecha;
    private JPanel pnlBotones;

    public MenuDeslizable(FormProducto padre, JTable tabla, JLabel lblVerif, Set<String> seleccion, JComboBox combo) {
        this.formPadre = padre;
        this.tabla = tabla;
        this.lblVerif = lblVerif;
        this.memoriaSeleccion = seleccion;
        this.comboActivos = combo;

        setBackground(new Color(30, 39, 46, 235));
        setLayout(null);

        btnFlecha = new JButton("▲");
        btnFlecha.setBounds(2, 5, 35, 32);
        btnFlecha.setFont(new Font("Arial", Font.BOLD, 14));
        btnFlecha.setForeground(Color.WHITE);
        btnFlecha.setBackground(new Color(60, 60, 60, 200));
        btnFlecha.setFocusPainted(false);
        btnFlecha.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 80)));
        btnFlecha.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFlecha.addActionListener(e -> toggle());
        add(btnFlecha);

        pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        pnlBotones.setOpaque(false);
        pnlBotones.setBounds(40, 0, 1200, altoMax);
        add(pnlBotones);

        timer = new Timer(2, e -> {
            if (debeSubir && altoActual < altoMax) {
                altoActual += 25;
            } else if (!debeSubir && altoActual > altoMin) {
                altoActual -= 25;
            } else {
                timer.stop();
                return;
            }
            if (altoActual < altoMin) altoActual = altoMin;
            if (altoActual > altoMax) altoActual = altoMax;
            ajustarPosicionManual();
            if (getParent() != null) getParent().repaint();
        });

Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
    @Override
    public void eventDispatched(AWTEvent event) {
        if (event instanceof MouseEvent) {
            MouseEvent me = (MouseEvent) event;
            if (me.getID() == MouseEvent.MOUSE_PRESSED || me.getID() == MouseEvent.MOUSE_WHEEL) {
                if (debeSubir) {
                    Component source = me.getComponent();
                    if (source == null) return;

                    // 1. Verificamos si el clic es dentro del menú
                    boolean esMenu = SwingUtilities.isDescendingFrom(source, MenuDeslizable.this);
                    
                    // 2. Verificamos si es dentro de la Alerta (usando el nombre de la clase para evitar errores)
                    boolean esAlerta = false;
                    Component c = source;
                    while (c != null) {
                        if (c.getClass().getSimpleName().equals("Alerta") || c instanceof Alerta) {
                            esAlerta = true;
                            break;
                        }
                        c = c.getParent();
                    }

                    // 3. SOLO cerramos si NO es menú y NO es alerta
                    if (!esMenu && !esAlerta) {
                        resetearMenu();
                    }
                }
            }
        }
    }
}, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);


        this.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                SwingUtilities.invokeLater(() -> ajustarPosicionManual());
            }
        });

        agregarBotonesMenu(pnlBotones);
        ajustarPosicionManual();
    }

    // --- MÉTODO DE VALIDACIÓN CON BEEP Y ALERTA ---
    private boolean validarSeleccion(String msg) {
        formPadre.sincronizarSeleccion();
        if (memoriaSeleccion == null || memoriaSeleccion.isEmpty()) {
            Toolkit.getDefaultToolkit().beep();
            new Alerta(msg, new Color(255, 120, 0), formPadre);
            return false;
        }
        return true;
    }

  private void agregarBotonesMenu(JPanel destino) {
    Color amarillo = new Color(231, 231, 0, 190);
    Color vAccion = new Color(46, 204, 113, 170);
    Color aGestion = new Color(52, 152, 219, 170);
    Color gUtil = new Color(149, 165, 166, 170);
    Color nStock = new Color(211, 84, 0, 170);
    Color pPrint = new Color(155, 89, 182, 170);
    Color rPeligro = new Color(231, 76, 60, 190);

    // 1. NUEVO PRODUCTO
    btnNuevo = crearBotonCristal("✨ Nuevo Producto", vAccion);
    btnNuevo.addActionListener(e -> formPadre.abrirEditarProducto(1));
    destino.add(btnNuevo);

    // 2. EDITAR
    btnEditar = crearBotonCristal("✏️ Editar", aGestion);
    btnEditar.addActionListener(e -> {
        if (Integer.parseInt(lblVerif.getText()) == 2) {
            new ControladorProducto().editarKgSeleccionado(tabla);
        } else {
            formPadre.abrirEditarProducto(4);
        }
        SwingUtilities.invokeLater(() -> { ajustarPosicionManual(); resetearMenu(); });
    });
    destino.add(btnEditar);

    // 3. ACTIVAR
    btnActivar = crearBotonCristal("✅ Activar", amarillo);
    btnActivar.addActionListener(e -> {
        if (!validarSeleccion("SELECCIONE PARA ACTIVAR")) return;
        ControladorProducto cp = new ControladorProducto();
        if (cp.activarProductosMasivo(new ArrayList<>(memoriaSeleccion)).getCodigo() == 1) {
            new Alerta("PRODUCTOS ACTIVADOS", new Color(154, 205, 50), formPadre);
            memoriaSeleccion.clear();
            formPadre.refrescarTablaActual();
        }
    });
    destino.add(btnActivar);

    // 4. PEDIDO
    btnPedido = crearBotonCristal("📝 Pedido", nStock);
    btnPedido.addActionListener(e -> {
        List<Object[]> sel = obtenerSeleccionados();
        if (sel.isEmpty()) { 
            new Alerta("SELECCIONE PARA PEDIDO", new Color(255, 120, 0), formPadre); 
            return; 
        }
        new VentanaPedido(sel).setVisible(true);
    });
    destino.add(btnPedido);

    // 5. IMPRIMIR
    btnImprimir = crearBotonCristal("🖨️ Imprimir", pPrint);
    btnImprimir.addActionListener(e -> {
        if (tabla.getRowCount() == 0) {
            new Alerta("NO HAY DATOS PARA IMPRIMIR", new Color(255, 120, 0), formPadre);
            return;
        }
        String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        new ControladorAdministracion().ImprimirTabla("LISTA PRODUCTOS", fecha, tabla);
        new Alerta("LISTA ENVIADA A IMPRESIÓN", pPrint, formPadre);
    });
    destino.add(btnImprimir);

    // 6. LIMPIAR FILTROS (Con la lógica de éxito/aviso que pediste)
    btnLimpiar = crearBotonCristal("🧹 Limpiar Filtros", gUtil);
    btnLimpiar.addActionListener(e -> {
        boolean teniaFiltros = false;
        if (formPadre.filtroPersistente != null) {
            teniaFiltros = formPadre.filtroPersistente.hayFiltrosActivos();
            if (teniaFiltros) formPadre.filtroPersistente.restablecerTodo();
        }
        new ControladorProducto().filtrarProductosExcel(tabla, null, null, null, new ArrayList<>(memoriaSeleccion));
        if (teniaFiltros) {
            new Alerta("FILTROS QUITADOS", new Color(154, 205, 50), formPadre);
        } else {
            new Alerta("NO HAY FILTROS APLICADOS", new Color(255, 120, 0), formPadre);
        }
    });
    destino.add(btnLimpiar);

    // 7. ELIMINAR
    btnEliminar = crearBotonCristal("🗑️ Eliminar", rPeligro);
    btnEliminar.addActionListener(e -> {
        if (!validarSeleccion("SELECCIONE PARA ELIMINAR")) return;
        if (JOptionPane.showConfirmDialog(null, "¿Desea eliminar los productos seleccionados?", "Confirmar", JOptionPane.YES_NO_OPTION) == 0) {
            if (new ControladorProducto().eliminarProductosMasivo(new ArrayList<>(memoriaSeleccion))) {
                new Alerta("PRODUCTOS ELIMINADOS", rPeligro, formPadre);
                memoriaSeleccion.clear();
                formPadre.refrescarTablaActual();
            }
        }
    });
    destino.add(btnEliminar);

    // 8. GESTIÓN GRUPAL
    btnGestion = crearBotonCristal("🛠️ Gestión Grupal", aGestion);
    btnGestion.addActionListener(e -> {
        if (!validarSeleccion("SELECCIONE PARA GESTIÓN")) return;
        java.awt.Window p = SwingUtilities.getWindowAncestor(formPadre);
        DialogActualizarMasivo d = new DialogActualizarMasivo(p instanceof Frame ? (Frame) p : null);
        d.setVisible(true);
        if (d.isConfirmado()) {
            if (new ControladorProducto().actualizarMasivoPorCodigo(new ArrayList<>(memoriaSeleccion), d.getValores())) {
                new Alerta("GESTIÓN GRUPAL EXITOSA", vAccion, formPadre);
                formPadre.refrescarTablaActual();
            }
        }
    });
    destino.add(btnGestion);

    // 9. INVENTARIO
    btnInventario = crearBotonCristal("📦 Inventario", nStock);
    btnInventario.addActionListener(e -> {
        List<Object[]> sel = obtenerSeleccionados();
        if (sel.isEmpty()) {
            new Alerta("SELECCIONE PARA INVENTARIO", new Color(255, 120, 0), formPadre);
            return;
        }
        new VentanaAjusteStock(sel).setVisible(true);
    });
    destino.add(btnInventario);

    // 10. BARRAS
    btnBarras = crearBotonCristal("📊 Barras", pPrint);
    btnBarras.addActionListener(e -> {
        if (!validarSeleccion("SELECCIONE PARA CÓDIGOS DE BARRA")) return;
       List<Object[]> sel = obtenerSeleccionados();
    VentanaEtiquetas v = new VentanaEtiquetas(sel);
    v.setModoBarras(true); // Configuramos modo BARRAS
    v.setVisible(true);
    });
    
    
 

    
    
    destino.add(btnBarras);

    // 11. SELECCIONAR TODO
    btnSeleccionarTodo = crearBotonCristal("🔘 Seleccionar Todo", gUtil);
    btnSeleccionarTodo.addActionListener(e -> {
        int total = tabla.getRowCount();
        int selCount = 0;
        for (int i = 0; i < total; i++) {
            Object val = tabla.getValueAt(i, 0);
            if (val != null && (Boolean) val) selCount++;
        }
        boolean nuevoEstado = (selCount < total);
        for (int i = 0; i < total; i++) tabla.setValueAt(nuevoEstado, i, 0);
        formPadre.sincronizarSeleccion();
        actualizarEstiloSeleccion(nuevoEstado);
    });
    destino.add(btnSeleccionarTodo);

    // 12. OFERTAS
    btnOfertas = crearBotonCristal("🔥 Ofertas", aGestion);
    btnOfertas.addActionListener(e -> {
        List<Object[]> sel = obtenerSeleccionados();
        if (sel.isEmpty()) {
            new Alerta("SELECCIONE PARA OFERTAS", new Color(255, 120, 0), formPadre);
            return;
        }
        formPadre.guardarSeleccionActual(sel); 
        new VentanaOfertas(formPadre, sel).setVisible(true);
    });
    destino.add(btnOfertas);

    // 13. GENERA INV.
    btnGeneraInv = crearBotonCristal("📋 Genera Inv.", nStock);
    btnGeneraInv.addActionListener(e -> {
        List<Object[]> sel = obtenerSeleccionados();
        if (sel.isEmpty()) {
            new Alerta("SELECCIONE PARA HOJA INV.", new Color(255, 120, 0), formPadre);
            return;
        }
        String r = JOptionPane.showInputDialog("Responsable:");
        if (r != null && !r.trim().isEmpty()) {
            new DaoProducto().generarHojaInventario(sel, r);
            new Alerta("HOJA DE INVENTARIO GENERADA", vAccion, formPadre);
        }
    });
    destino.add(btnGeneraInv);

    // 14. ETIQUETAS
    btnEtiquetas = crearBotonCristal("🏷️ Etiquetas", pPrint);
  btnEtiquetas.addActionListener(e -> {
    // 1. Obtenemos los productos seleccionados
    List<Object[]> sel = obtenerSeleccionados();
    
    // 2. Validamos que haya selección
    if (sel.isEmpty()) {
        new Alerta("SELECCIONE PRODUCTOS PARA ETIQUETAS", new Color(255, 120, 0), formPadre);
        return;
    }
    
   sel = obtenerSeleccionados();
    VentanaEtiquetas v = new VentanaEtiquetas(sel);
    v.setModoBarras(false); // Configuramos modo PRECIO
    v.setVisible(true);
});
    destino.add(btnEtiquetas);

    // Reset automático y visibilidad
    botonesSoloActivos.clear();
    botonesSoloActivos.addAll(Arrays.asList(btnLimpiar, btnEliminar, btnGestion, btnInventario, btnBarras, btnSeleccionarTodo, btnOfertas, btnGeneraInv, btnEtiquetas));

    for (Component c : destino.getComponents()) {
        if (c instanceof JButton) {
            ((JButton) c).addActionListener(ex -> resetearMenu());
        }
    }
    actualizarBotonesCondicionales();
}

    private JButton crearBotonCristal(String txt, Color colorBase) {
        JButton btn = new JButton(txt) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(160, 34));
        btn.setFocusable(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setBackground(colorBase);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(colorBase.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(colorBase); }
        });
        return btn;
    }

    private List<Object[]> obtenerSeleccionados() {
        formPadre.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        List<Object[]> lista = new ArrayList<>();
        try {
            DaoProducto dp = new DaoProducto();
            for (int i = 0; i < tabla.getRowCount(); i++) {
                if (tabla.getValueAt(i, 0) != null && (Boolean) tabla.getValueAt(i, 0)) {
                    String cod = tabla.getValueAt(i, 1).toString();
                    lista.add(new Object[]{
                        cod, tabla.getValueAt(i, 2).toString(),
                        Double.parseDouble(tabla.getValueAt(i, 5).toString()),
                        dp.obtenerPromedioVenta(cod),
                        Double.parseDouble(tabla.getValueAt(i, 3).toString()),
                           Double.parseDouble(tabla.getValueAt(i, 4).toString())
                    });
                }
            }
        } finally {
            formPadre.setCursor(Cursor.getDefaultCursor());
        }
        return lista;
    }
public void ajustarPosicionManual() {
    Container padre = getParent();
    if (padre != null) {
        int anchoPadre = padre.getWidth();
        int altoPadre = padre.getHeight();
        
        // 1. Posicionamos el menú (con el ajuste de los 2px para la luz blanca)
        int nuevaY = altoPadre - altoActual;
        this.setBounds(-1, nuevaY + 2, anchoPadre + 2, altoActual);

        if (pnlBotones != null) {
            // 2. CORRECCIÓN DE POSICIÓN:
            // Desplazamos el panel 45px a la derecha para que no pise la flecha
            // Y le restamos esos 45px al ancho total para que no se salga por la derecha
            int margenIzquierdo = 45; 
            pnlBotones.setBounds(margenIzquierdo, 0, anchoPadre - margenIzquierdo, altoMax);
            
            pnlBotones.revalidate();
        }

        try {
            padre.setComponentZOrder(this, 0);
        } catch (Exception e) { }
    }
}

    public void toggle() {
        debeSubir = !debeSubir;
        btnFlecha.setText(debeSubir ? "▼" : "▲");
        if (!timer.isRunning()) timer.start();
    }

    public void resetearMenu() {
        timer.stop();
        debeSubir = false;
        altoActual = altoMin;
        btnFlecha.setText("▲");
        ajustarPosicionManual();
        if (getParent() != null) getParent().repaint();
    }

    public void actualizarBotonesCondicionales() {
        if (comboActivos == null || comboActivos.getSelectedItem() == null) return;
        boolean inactivo = comboActivos.getSelectedItem().toString().equalsIgnoreCase("INACTIVOS");
        btnFlecha.setVisible(!inactivo);
        if (inactivo && debeSubir) resetearMenu();
        btnActivar.setVisible(inactivo);
        btnEditar.setVisible(!inactivo);
        for (JButton b : botonesSoloActivos) b.setVisible(!inactivo);
        revalidate(); repaint();
    }

    public void actualizarEstiloSeleccion(boolean sel) {
        btnSeleccionarTodo.setText(sel ? "Deseleccionar Todo" : "Seleccionar Todo");
        btnSeleccionarTodo.setBackground(sel ? new Color(255, 102, 102) : new Color(149, 165, 166, 170));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), altoActual, 15, 15);
        g2.dispose();
    }
}
