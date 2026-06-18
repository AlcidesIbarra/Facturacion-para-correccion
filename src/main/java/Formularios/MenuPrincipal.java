/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Formularios;

import Controlador.ControladorAdministracion;
import Controlador.ControladorVenta;

import DAO.DaoProducto;
import Controlador.EscritorioFondo;
import static Controlador.PaintMenu.color;
import configuracion.Conexion;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import static java.nio.file.Files.size;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.imageio.ImageIO;
import javax.swing.JDesktopPane;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.border.EmptyBorder;





/**
 *
 * @author ALCIDES
 */
public class MenuPrincipal extends javax.swing.JFrame {

    private EscritorioFondo panelNuevo;
    private Image imagen;
    private String rol;

    // 1. ELEGIMOS UN GRIS OSCURO BASE
    private final Color COLOR_BASE = new Color(40, 40, 40);
    // 2. DEFINIMOS LA OPACIDAD (0.2f es un 20%)
    private final float OPACIDAD = 0.2f;
 private JLabel lblRelojGlow;
 
 public static void precargarConexion() {
        Thread hiloPrecarga = new Thread(() -> {
            try {
                // 1. Lo primero que debe hacer el sistema en toda su vida: Verificar y crear las tablas
                configuracion.Conexion.inicializarEstructurasAlArranque();
                
                // 2. Ahora que las tablas existen con éxito, abrimos el canal de velocidad pura
                try (java.sql.Connection con = new Conexion().estableceConexion();
                     java.sql.Statement st = con.createStatement()) {
                    
                    st.executeQuery("SELECT 1"); // Despierta el caché del motor H2
                    
                    // 3. Cargamos las clases de los controladores en la memoria RAM de fondo
                    new Controlador.ControladorVenta();
                    new ControladorAdministracion();
                    
                    System.out.println(">> [SISTEMA] Base de datos y controladores precargados con éxito.");
                }
            } catch (Exception e) {
                System.err.println("Error en hilo secundario de precarga H2: " + e.getMessage());
            }
        });
        hiloPrecarga.setPriority(Thread.MAX_PRIORITY); // Forzamos prioridad máxima para acelerar el arranque
        hiloPrecarga.start();
        
        // Damos una micro-pausa controlada de 150ms para que H2 tome el control del disco
        try { Thread.sleep(150); } catch (InterruptedException e) {}
    }

    public MenuPrincipal() {
        // 1. Configurar el panel de fondo antes de iniciar componentes
        panelNuevo = new EscritorioFondo(obtenerNombreImagenBD());
        this.setContentPane(panelNuevo);

        // 2. DISPARAMOS LA CONFIGURACIÓN ESTRUCTURAL ANTES DE INICIAR COMPONENTES O KPIS
        precargarConexion(); 

        initComponents();

        this.setLocationRelativeTo(null);
        this.setBackground(Color.WHITE);

        // 3. Sincronizamos la carga de KPIs en un hilo seguro para que no congele el dibujo de la pantalla
        java.awt.EventQueue.invokeLater(() -> {
            cargarKpis();
        });
        
        // ... El resto de tu código existente de iconos y botones se mantiene exactamente igual ...
        try {
            // Busca la imagen en tu carpeta de recursos
            Image icono = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/main/imagenes/logo.png"));
            this.setIconImage(icono);
        } catch (Exception e) {
            System.out.println("No se pudo cargar el ícono: " + e.getMessage());
        }
        
        ControladorAdministracion ca = new ControladorAdministracion();
        String direc = "/main/Imagenes";
        Color colorMenu = ca.retornatexFondoMenu();
        Color letraMenu = ca.retornaletraMenu();

        btnFacturar.setIcon(generarIcono(direc + "/facturar.png"));
        btnCliente.setIcon(generarIcono(direc + "/usuario.png"));
        btnConsultar.setIcon(generarIcono(direc + "/factura.png"));
        btnArt.setIcon(generarIcono(direc + "/articulo.png"));
        btnEditArt.setIcon(generarIcono(direc + "/editar.png"));

        ca.BotonesCrisital(btnFacturar);
        ca.BotonesCrisital(btnCliente);
        ca.BotonesCrisital(btnConsultar);
        ca.BotonesCrisital(btnArt);
        ca.BotonesCrisital(btnEditArt);
        ca.BotonesCrisital(btnEditArt1);

        javax.swing.AbstractButton[] botones = {btnFacturar, btnCliente, btnConsultar, btnArt, btnEditArt};
        for (javax.swing.AbstractButton b : botones) {
            b.setMargin(new java.awt.Insets(0, 0, 0, 0));
        }

        try {
            java.net.URL urlLogo = getClass().getResource("/main/Imagenes/logo.png");
            if (urlLogo != null) {
                ImageIcon iconoProvisorio = new ImageIcon(urlLogo);
                Image imgEscalada = iconoProvisorio.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                ImageIcon iconoFinal = new ImageIcon(imgEscalada);
                logo.setIcon(circular(iconoFinal.getImage()));
            } else {
                System.err.println("No se encontró el logo en la ruta especificada.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 6. AUTOMATIZACIÓN DE MENÚS (Cristaliza todos los JMenuItem sin listarlos uno por uno)
        JMenuBar barra = this.getJMenuBar();
        if (barra != null) {
            for (int i = 0; i < barra.getMenuCount(); i++) {
                JMenu menu = barra.getMenu(i);
                // Hacer el popup invisible para que solo se vea el cristal
                menu.getPopupMenu().setOpaque(false);
                menu.getPopupMenu().setBackground(new Color(0, 0, 0, 0));
                menu.getPopupMenu().setBorder(javax.swing.BorderFactory.createEmptyBorder());

                for (java.awt.Component item : menu.getMenuComponents()) {
                    if (item instanceof JMenuItem) {
                        cristalizar((JMenuItem) item, colorMenu, letraMenu);
                    }
                }
            }
        }
        // 7. Texto de bienvenida
        bienvenida.setForeground(new Color(0, 255, 255, 180));
    }
    
    //recibo el rol
public MenuPrincipal(String rol) {
    this(); // 👈 ESTO LLAMA AL CONSTRUCTOR PRINCIPAL

    this.rol = rol;

    // CONTROL DE PERMISOS
    if (!rol.equals("Administrador")) {
        btnEditArt1.setVisible(false);
    }
}

    // --- MÉTODOS AUXILIARES ---
public class EscritorioFondo extends javax.swing.JDesktopPane {
    private Image imagen;
    
    // ============================================================
    // 1. AJUSTÁ ESTOS VALORES PARA EL FONDO DE AFUERA (0 a 255)
    // ============================================================
private final int ROJO_FONDO  = 128; 
private final int VERDE_FONDO = 128; 
private final int AZUL_FONDO  = 128; 
    
    private final Color COLOR_PANEL = new Color(ROJO_FONDO, VERDE_FONDO, AZUL_FONDO);
    
    // 2. AJUSTÁ QUÉ TAN OSCURA QUERÉS LA IMAGEN (0.0 a 1.0)
    private final float OSCURIDAD_IMAGEN = 0.50f; 
    // ============================================================

public EscritorioFondo(String nombreArchivo) {
    this.setBackground(COLOR_PANEL);
    this.setOpaque(true);
    try {
        // Buscamos la ruta con el nombre que pases (ej: "fondo.jpg" o "logo.png")
        java.net.URL url = getClass().getResource("/main/Imagenes/" + nombreArchivo);
        
        if (url != null) {
            imagen = new ImageIcon(url).getImage();
        } else {
            System.err.println("No se encontró el archivo: " + nombreArchivo);
                java.net.URL url1 = getClass().getResource("/main/Imagenes/fondo_defecto.png");
                 imagen = new ImageIcon(url1).getImage();
        }
    } catch (Exception e) {
        System.err.println("Error al cargar imagen: " + e.getMessage());
    }
}


    @Override
    protected void paintComponent(Graphics g) {
        // PINTAR EL FONDO MANUAL (El que rodea la imagen)
        g.setColor(COLOR_PANEL);
        g.fillRect(0, 0, getWidth(), getHeight());

        if (imagen != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            
            // Nitidez máxima
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Escala y posición
            int imgW = imagen.getWidth(this);
            int imgH = imagen.getHeight(this);
            double scale = Math.min((double) getWidth() / imgW, (double) getHeight() / imgH);
            int newW = (int) (imgW * scale);
            int newH = (int) (imgH * scale);
            int x = (getWidth() - newW) / 2;
            int y = (getHeight() - newH) / 2;

            // DIBUJAR LA IMAGEN NITIDA
            g2d.drawImage(imagen, x, y, newW, newH, this);

            // OSCURECER SOLO LA IMAGEN
            // Usamos un negro transparente para "apagar" el blanco de la imagen
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, OSCURIDAD_IMAGEN));
            g2d.setColor(Color.BLACK); 
            g2d.fillRect(x, y, newW, newH);

            g2d.dispose();
        }
    }
}

    private ImageIcon generarIcono(String ruta) {
        try {
            // Buscamos dentro de src/main/resources
            java.net.URL url = getClass().getResource(ruta);

            if (url != null) {
                // Cargamos y escalamos
                ImageIcon iconoOriginal = new ImageIcon(url);
                Image imgEscalada = iconoOriginal.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                return new ImageIcon(imgEscalada);
            } else {
                // Esto te dirá en la consola exactamente qué ruta está fallando
                System.err.println("ERROR: No se encontró el archivo en: " + ruta);
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    
public String obtenerNombreImagenBD() {

    Conexion objetoConexion = new Conexion();
    String nombreImagen = "fondo_defecto.png";

    String sql = "SELECT nombre_img FROM administrador WHERE id = 1";

    try (Connection conn = objetoConexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            String valorBD = rs.getString("nombre_img");
            if (valorBD != null && !valorBD.isEmpty()) {
                nombreImagen = valorBD;
            }
        }

    } catch (Exception e) {
        System.err.println("Error al buscar imagen en BD: " + e.getMessage());
    }

    return nombreImagen;
}
    
    public static void cristalizar(JMenuItem item, Color color, Color letra) {
        item.setOpaque(false);
        item.setContentAreaFilled(false);
        item.setForeground(letra);
        item.setBorderPainted(false);

        item.setUI(new javax.swing.plaf.basic.BasicMenuItemUI() {
            @Override
            public void paintBackground(Graphics g, JMenuItem menuItem, Color bgColor) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int r = color.getRed();
                int gr = color.getGreen();
                int b = color.getBlue();
                int alpha = (menuItem.getModel().isArmed() || menuItem.getModel().isSelected()) ? 220 : 180;

                g2.setColor(new Color(r, gr, b, alpha));
                g2.fillRoundRect(2, 1, menuItem.getWidth() - 4, menuItem.getHeight() - 2, 8, 8);
                g2.dispose();
            }
        });
    }

    public Icon circular(Image img) {
        int d = Math.min(img.getWidth(null), img.getHeight(null));
        BufferedImage bi = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.white);
        g2.fill(new java.awt.geom.Ellipse2D.Double(0, 0, d, d));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_IN, .6f));
        g2.drawImage(img, 0, 0, d, d, null);
        g2.dispose();
        return new ImageIcon(bi);
    }

    // --- CLASE INTERNA PARA EL FONDO ---
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenuItem19 = new javax.swing.JMenuItem();
        alertas = new javax.swing.JDialog();
        btnFacturar = new javax.swing.JButton();
        btnCliente = new javax.swing.JButton();
        btnConsultar = new javax.swing.JButton();
        btnArt = new javax.swing.JButton();
        btnEditArt = new javax.swing.JButton();
        bienvenida = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        btnEditArt1 = new javax.swing.JButton();
        btnEditArt2 = new javax.swing.JButton();
        btnConsultar1 = new javax.swing.JButton();
        btnToggleHost = new javax.swing.JToggleButton();
        btnVincularTerminal = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem20 = new javax.swing.JMenuItem();
        jMenuItem21 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem24 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem18 = new javax.swing.JMenuItem();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem16 = new javax.swing.JMenuItem();
        jMenuItem17 = new javax.swing.JMenuItem();
        jMenuItem23 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem34 = new javax.swing.JMenuItem();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem26 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenuItem31 = new javax.swing.JMenuItem();
        jMenuItem32 = new javax.swing.JMenuItem();
        jMenuItem14 = new javax.swing.JMenuItem();
        jMenuItem25 = new javax.swing.JMenuItem();
        jMenuItem27 = new javax.swing.JMenuItem();
        jMenuItem33 = new javax.swing.JMenuItem();
        jMenu5 = new javax.swing.JMenu();
        jMenuItem9 = new javax.swing.JMenuItem();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenuItem15 = new javax.swing.JMenuItem();
        jMenuItem22 = new javax.swing.JMenuItem();
        jMenuItem29 = new javax.swing.JMenuItem();
        jMenuItem30 = new javax.swing.JMenuItem();
        jMenu6 = new javax.swing.JMenu();
        jMenuItem28 = new javax.swing.JMenuItem();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenu7 = new javax.swing.JMenu();

        jMenuItem11.setText("jMenuItem11");

        jMenuItem13.setText("jMenuItem13");

        jMenuItem19.setText("jMenuItem19");

        javax.swing.GroupLayout alertasLayout = new javax.swing.GroupLayout(alertas.getContentPane());
        alertas.getContentPane().setLayout(alertasLayout);
        alertasLayout.setHorizontalGroup(
            alertasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        alertasLayout.setVerticalGroup(
            alertasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 106, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FACTURACION FERRETERIA");
        setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        btnFacturar.setText("FACTURAR");
        btnFacturar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFacturarActionPerformed(evt);
            }
        });

        btnCliente.setText("<html>AGREGAR<br>CLIENTE</html>");
        btnCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClienteActionPerformed(evt);
            }
        });

        btnConsultar.setText("<html>CONSULTAR<br> &nbsp;&nbsp;&nbsp;&nbsp; VENTA</html>");
        btnConsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarActionPerformed(evt);
            }
        });

        btnArt.setText("ARTICULOS");
        btnArt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnArtActionPerformed(evt);
            }
        });

        btnEditArt.setText("<html>&nbsp; &nbsp;   EDITAR<br> ARTICULOS</html>");
        btnEditArt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditArtActionPerformed(evt);
            }
        });

        bienvenida.setFont(new java.awt.Font("Dialog", 1, 30)); // NOI18N
        bienvenida.setForeground(new java.awt.Color(51, 51, 255));
        bienvenida.setText("BIENVENIDO: FERRETERIA LA CANDELARIA");

        btnEditArt1.setText("CREAR USUARIO");
        btnEditArt1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditArt1ActionPerformed(evt);
            }
        });

        btnEditArt2.setText("<html> PRESUPUESTO</html>");
        btnEditArt2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditArt2ActionPerformed(evt);
            }
        });

        btnConsultar1.setText("<html>CONSULTAR<br> PRESUPUESTO</html>");
        btnConsultar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultar1ActionPerformed(evt);
            }
        });

        btnToggleHost.setText("Compartir en Red");
        btnToggleHost.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnToggleHostActionPerformed(evt);
            }
        });

        btnVincularTerminal.setText("Vincular a Servidor");
        btnVincularTerminal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVincularTerminalActionPerformed(evt);
            }
        });

        jMenu1.setText("Venta");
        jMenu1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu1MouseClicked(evt);
            }
        });
        jMenu1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu1ActionPerformed(evt);
            }
        });

        jMenuItem20.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem20.setText("Facturar");
        jMenuItem20.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenuItem20MousePressed(evt);
            }
        });
        jMenuItem20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem20ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem20);

        jMenuItem21.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem21.setText("Consultar Venta");
        jMenuItem21.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenuItem21MouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenuItem21MousePressed(evt);
            }
        });
        jMenuItem21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem21ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem21);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Clientes");
        jMenu2.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu2MouseClicked(evt);
            }
        });
        jMenu2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu2ActionPerformed(evt);
            }
        });

        jMenuItem24.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem24.setText("Nuevo");
        jMenuItem24.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenuItem24MouseClicked(evt);
            }
        });
        jMenuItem24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem24ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem24);

        jMenuItem7.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem7.setText("Editar");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem7);

        jMenuItem2.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem2.setText("Lista Clientes");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem2);

        jMenuBar1.add(jMenu2);

        jMenu3.setText("Productos");
        jMenu3.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenu3MousePressed(evt);
            }
        });
        jMenu3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu3ActionPerformed(evt);
            }
        });

        jMenuItem18.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem18.setText("Ingreso Factura");
        jMenuItem18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem18ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem18);

        jMenuItem6.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem6.setText("Agregar");
        jMenuItem6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenuItem6MousePressed(evt);
            }
        });
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem6);

        jMenuItem4.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem4.setText("Editar");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem4);

        jMenuItem16.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem16.setText("Ajuste Stock");
        jMenuItem16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem16ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem16);

        jMenuItem17.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem17.setText("Actualizar Precios");
        jMenuItem17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem17ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem17);

        jMenuItem23.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem23.setText("Stock Disponible");
        jMenuItem23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem23ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem23);

        jMenuItem5.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem5.setText("Lista Productos");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem5);

        jMenuItem34.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem34.setText("Importacion Masiva");
        jMenuItem34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem34ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem34);

        jMenuItem8.setText("Cargar Inventario");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem8);

        jMenuBar1.add(jMenu3);

        jMenu4.setText("Reportes");
        jMenu4.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu4ActionPerformed(evt);
            }
        });

        jMenuItem26.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem26.setText("Cierre de Caja");
        jMenuItem26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem26ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem26);

        jMenuItem3.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem3.setText("Venta Diaria");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem3);

        jMenuItem12.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem12.setText("Venta Semanal");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem12);

        jMenuItem31.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem31.setText("Venta Mensual");
        jMenuItem31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem31ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem31);

        jMenuItem32.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem32.setText("Venta Anual");
        jMenuItem32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem32ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem32);

        jMenuItem14.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem14.setText("Ventas por Fecha");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem14);

        jMenuItem25.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem25.setText("Venta Detalle - Ganancia");
        jMenuItem25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem25ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem25);

        jMenuItem27.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem27.setText("Venta por Cliente por fecha");
        jMenuItem27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem27ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem27);

        jMenuItem33.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem33.setText("Venta detallada por Cliente");
        jMenuItem33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem33ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem33);

        jMenuBar1.add(jMenu4);

        jMenu5.setText("Cuentas");
        jMenu5.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenu5MousePressed(evt);
            }
        });
        jMenu5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu5ActionPerformed(evt);
            }
        });

        jMenuItem9.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem9.setText("Ingresar Pago");
        jMenuItem9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenuItem9MouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jMenuItem9MousePressed(evt);
            }
        });
        jMenu5.add(jMenuItem9);

        jMenuItem10.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem10.setText("Saldos Totales");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem10);

        jMenuItem15.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem15.setText("Detalle Pagos");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem15);

        jMenuItem22.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem22.setText("Editar Limite");
        jMenuItem22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem22ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem22);

        jMenuItem29.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem29.setText("Saldos por Cliente");
        jMenuItem29.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem29ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem29);

        jMenuItem30.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem30.setText("Saldos Vencidos");
        jMenuItem30.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem30ActionPerformed(evt);
            }
        });
        jMenu5.add(jMenuItem30);

        jMenuBar1.add(jMenu5);

        jMenu6.setText("Configuracion");
        jMenu6.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu6ActionPerformed(evt);
            }
        });

        jMenuItem28.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem28.setText("Colores");
        jMenuItem28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem28ActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuItem28);

        jMenuItem1.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenuItem1.setText("Datos");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuItem1);

        jMenuBar1.add(jMenu6);

        jMenu7.setText("Salir");
        jMenu7.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jMenu7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu7MouseClicked(evt);
            }
        });
        jMenu7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu7ActionPerformed(evt);
            }
        });
        jMenuBar1.add(jMenu7);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(logo, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(bienvenida, javax.swing.GroupLayout.PREFERRED_SIZE, 736, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnVincularTerminal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnToggleHost, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEditArt, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnArt, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEditArt1, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEditArt2, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnConsultar1, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(btnFacturar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnCliente, javax.swing.GroupLayout.DEFAULT_SIZE, 119, Short.MAX_VALUE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(logo, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnFacturar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnArt, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEditArt, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEditArt1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEditArt2, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnConsultar1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnToggleHost)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnVincularTerminal))
                            .addComponent(bienvenida, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(139, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem10ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(6);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana         // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void jMenuItem16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem16ActionPerformed
        FormAjustes objetoFormularioProducto = new FormAjustes(2);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem16ActionPerformed

    private void jMenuItem24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem24ActionPerformed
        FormAgregarCliente objetoFormularioAgregarCliente = new FormAgregarCliente(1);
        panelNuevo.add(objetoFormularioAgregarCliente);
        objetoFormularioAgregarCliente.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarCliente.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarCliente.setLocation(x - 10, 10);
        objetoFormularioAgregarCliente.toFront(); // Trae al frente la nueva ventana


    }//GEN-LAST:event_jMenuItem24ActionPerformed

    private void jMenu1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu1ActionPerformed
        // TODO add your handling code here:
        FormVenta objetoFormularioVentas = new FormVenta(null);
        panelNuevo.add(objetoFormularioVentas);
        objetoFormularioVentas.setVisible(true);

    }//GEN-LAST:event_jMenu1ActionPerformed

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked

    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenuItem20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem20ActionPerformed
        this.requestFocusInWindow();
        FormVenta objetoFormularioVentas = new FormVenta(null);
        panelNuevo.add(objetoFormularioVentas);

        objetoFormularioVentas.setVisible(true);  // TODO add your handling code here:

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioVentas.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioVentas.setLocation(x - 10, 10);
        objetoFormularioVentas.toFront(); // Trae al frente la nueva ventana    objetoFormularioVentas.requestFocusInWindow();

    }//GEN-LAST:event_jMenuItem20ActionPerformed

    private void jMenu3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu3ActionPerformed

     //   System.out.println("probando");
    }//GEN-LAST:event_jMenu3ActionPerformed

    private void jMenuItem20MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem20MousePressed


    }//GEN-LAST:event_jMenuItem20MousePressed

    private void jMenu3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu3MousePressed

    }//GEN-LAST:event_jMenu3MousePressed

    private void jMenuItem6MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem6MousePressed

    }//GEN-LAST:event_jMenuItem6MousePressed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        //no andas  
        FormProducto objetoFormularioProducto = new FormProducto(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        FormAgregarProducto objetoFormularioAgregarProducto = new FormAgregarProducto(1);
        panelNuevo.add(objetoFormularioAgregarProducto);
        objetoFormularioAgregarProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarProducto.setLocation(x - 10, 10);
        objetoFormularioAgregarProducto.toFront(); // Trae al frente la nueva ventana         // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem24MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem24MouseClicked

    }//GEN-LAST:event_jMenuItem24MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked

    }//GEN-LAST:event_jMenu2MouseClicked

    private void jMenu2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu2ActionPerformed

    }//GEN-LAST:event_jMenu2ActionPerformed

    private void jMenuItem21MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem21MouseClicked

        /*ModeloFactura objetoFormularioCliente = new ModeloFactura();
        panelNuevo.add(objetoFormularioCliente);
        objetoFormularioCliente.setVisible(true);    
         */
    }//GEN-LAST:event_jMenuItem21MouseClicked

    private void jMenuItem21MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem21MousePressed

    }//GEN-LAST:event_jMenuItem21MousePressed

    private void jMenu5MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu5MousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenu5MousePressed

    private void jMenuItem21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem21ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem21ActionPerformed

    private void jMenuItem18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem18ActionPerformed
        FormAjustes objetoFormularioProducto = new FormAjustes(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem18ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        FormClientes objetoFormularioProducto = new FormClientes();
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem9MouseClicked

    }//GEN-LAST:event_jMenuItem9MouseClicked

    private void jMenuItem9MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenuItem9MousePressed
        FormPagos objetoFormularioProducto = new FormPagos();
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem9MousePressed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(2);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem15ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(3);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem14ActionPerformed

    private void jMenuItem25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem25ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(4);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem25ActionPerformed

    private void jMenuItem27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem27ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(5);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem27ActionPerformed

    private void jMenuItem28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem28ActionPerformed
        FormAdministracion objetoFormularioProducto = new FormAdministracion();
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem28ActionPerformed

    private void btnFacturarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturarActionPerformed

        this.requestFocusInWindow();
        FormVenta objetoFormularioVentas = new FormVenta(null);
        panelNuevo.add(objetoFormularioVentas);

        objetoFormularioVentas.setVisible(true);  // TODO add your handling code here:

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioVentas.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioVentas.setLocation(x - 10, 10);
        objetoFormularioVentas.toFront(); // Trae al frente la nueva ventana
    }//GEN-LAST:event_btnFacturarActionPerformed

    private void jMenu6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu6ActionPerformed

    }//GEN-LAST:event_jMenu6ActionPerformed

    private void jMenu5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenu5ActionPerformed

    private void jMenuItem29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem29ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(7);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem29ActionPerformed

    private void jMenuItem30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem30ActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(8);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem30ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        FormReporteUnico objetoFormularioProducto = new FormReporteUnico(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
        FormReporteUnico objetoFormularioProducto = new FormReporteUnico(2);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jMenuItem32ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem32ActionPerformed
        FormReporteUnico objetoFormularioProducto = new FormReporteUnico(4);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem32ActionPerformed

    private void jMenuItem31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem31ActionPerformed
        FormReporteUnico objetoFormularioProducto = new FormReporteUnico(3);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem31ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
        FormAgregarCliente objetoFormularioAgregarCliente = new FormAgregarCliente(2);
        panelNuevo.add(objetoFormularioAgregarCliente);
        objetoFormularioAgregarCliente.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarCliente.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarCliente.setLocation(x - 10, 10);
        objetoFormularioAgregarCliente.toFront(); // Trae al frente la nueva ventana
    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        FormAgregarProducto objetoFormularioAgregarProducto = new FormAgregarProducto(2);
        panelNuevo.add(objetoFormularioAgregarProducto);
        objetoFormularioAgregarProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarProducto.setLocation(x - 10, 10);
        objetoFormularioAgregarProducto.toFront();
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void btnConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarActionPerformed
        ListaFacturas objetoFormularioProducto = new ListaFacturas(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_btnConsultarActionPerformed

    private void btnClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClienteActionPerformed
        FormAgregarCliente objetoFormularioAgregarCliente = new FormAgregarCliente(1);
        panelNuevo.add(objetoFormularioAgregarCliente);
        objetoFormularioAgregarCliente.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarCliente.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarCliente.setLocation(x - 10, 10);
        objetoFormularioAgregarCliente.toFront(); // Trae al frente la nueva ventana
    }//GEN-LAST:event_btnClienteActionPerformed

    private void btnArtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnArtActionPerformed
    // 1. Cambiamos el cursor a modo espera y congelamos el botón para evitar doble clic
    this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
    btnArt.setEnabled(false);

    // 2. Cargamos el pesado constructor en segundo plano
    javax.swing.SwingWorker<FormProducto, Void> worker = new javax.swing.SwingWorker<>() {
        @Override
        protected FormProducto doInBackground() throws Exception {
            return new FormProducto(1);
        }

        @Override
        protected void done() {
            try {
                FormProducto objetoFormularioProducto = get();
                panelNuevo.add(objetoFormularioProducto);
                objetoFormularioProducto.setVisible(true);

                // Posicionamiento
            Dimension dpSize = MenuPrincipal.this.getSize();
                Dimension frSize = objetoFormularioProducto.getSize();
                int x = dpSize.width / 2 - (frSize.width / 2);   
                int y = dpSize.height / 2 - (frSize.height / 2);
                objetoFormularioProducto.setLocation(x - 10, 10);
                objetoFormularioProducto.toFront();

            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(null, "Error al abrir productos: " + e.getMessage());
            } finally {
                // 3. Restauramos los controles visuales
                setCursor(java.awt.Cursor.getDefaultCursor());
                btnArt.setEnabled(true);
            }
        }
    };
    worker.execute();
    }//GEN-LAST:event_btnArtActionPerformed

    private void btnEditArtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditArtActionPerformed
        FormAjustes objetoFormularioProducto = new FormAjustes(1);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_btnEditArtActionPerformed

    private void jMenuItem17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem17ActionPerformed
        FormAjustes objetoFormularioProducto = new FormAjustes(3);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem17ActionPerformed

    private void jMenuItem22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem22ActionPerformed
        FormAgregarCliente objetoFormularioAgregarCliente = new FormAgregarCliente(2);
        panelNuevo.add(objetoFormularioAgregarCliente);
        objetoFormularioAgregarCliente.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioAgregarCliente.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioAgregarCliente.setLocation(x - 10, 10);
        objetoFormularioAgregarCliente.toFront(); // Trae al frente la nueva ventana
    }//GEN-LAST:event_jMenuItem22ActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        FormDatosAdmin objetoFormularioProducto = new FormDatosAdmin();
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 

    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem33ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem33ActionPerformed
  ListaFacturas objetoFormularioProducto = new ListaFacturas(9);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_jMenuItem33ActionPerformed

    private void jMenu7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu7ActionPerformed
  
    }//GEN-LAST:event_jMenu7ActionPerformed

    private void jMenu7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu7MouseClicked
                                
                             

    int respuesta = JOptionPane.showConfirmDialog(null, 
        "¿Estás seguro que querés salir del sistema?", 
        "Confirmar Salida", 
        JOptionPane.YES_NO_OPTION, 
        JOptionPane.QUESTION_MESSAGE);

    if (respuesta == JOptionPane.YES_OPTION) {
        new FormLogin().setVisible(true); // 👈 abre login
        this.dispose(); // 👈 cierra menú actual
    
}
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenu7MouseClicked

    private void jMenuItem34ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem34ActionPerformed
        System.out.println("probando");
        DaoProducto dp = new DaoProducto();
dp.importarConReporte((java.awt.Component) this);
    }//GEN-LAST:event_jMenuItem34ActionPerformed

    private void btnEditArt1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditArt1ActionPerformed
  new FormRegistro(rol, this).setVisible(true);
   // this.setVisible(false);
    }//GEN-LAST:event_btnEditArt1ActionPerformed

    private void jMenuItem23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem23ActionPerformed
        FormProducto objetoFormularioProducto = new FormProducto(2);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront();
    }//GEN-LAST:event_jMenuItem23ActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
                                        
     DaoProducto dp = new DaoProducto();
    
    // Usamos un bucle infinito que solo se romperá si cancelas o no hay más hojas
    while (true) {
        // 1. Buscamos las hojas que están en estado 'PENDIENTE'
        List<String> hojasPendientes = dp.obtenerHojasPendientesDeBD();
        
        if (hojasPendientes.isEmpty()) {
            // Si ya no quedan planillas, avisamos y salimos del bucle
            JOptionPane.showMessageDialog(this, "No quedan planillas de inventario pendientes.");
            break; 
        }

        // 2. CREAMOS LA LISTA (Igual a la de tu imagen)
        JList<String> listaHojas = new JList<>(hojasPendientes.toArray(new String[0]));
        listaHojas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaHojas.setSelectedIndex(0); 
        
        JScrollPane scrollPane = new JScrollPane(listaHojas);
        // Altura 30% más alta (200px) y angosta
        scrollPane.setPreferredSize(new Dimension(300, 200)); 

        // 3. BOTONES PERSONALIZADOS
        JButton btnReimprimir = new JButton("Reimprimir");
        Object[] opciones = {"OK", btnReimprimir, "Cancelar"};

        // Acción del botón Reimprimir
        btnReimprimir.addActionListener(e -> {
            String sel = listaHojas.getSelectedValue();
            if (sel != null) {
                try {
                    String idLimpio = sel.split("-")[0].replace("ID: ", "").trim();
                    int idHoja = Integer.parseInt(idLimpio);
                    List<Object[]> detalle = dp.obtenerDetalleHoja(idHoja);
                    dp.imprimirHoja(detalle, idHoja, "Reimpresión");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });

        // 4. MOSTRAR DIÁLOGO
        int seleccion = JOptionPane.showOptionDialog(
                this, 
                scrollPane, 
                "Carga de Inventario Físico", 
                JOptionPane.YES_NO_CANCEL_OPTION, 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                opciones, 
                opciones[0]);

        // 5. EVALUAR SELECCIÓN
        if (seleccion == 0) { // Usuario presionó "OK" (índice 0)
            String valorSeleccionado = listaHojas.getSelectedValue();
            if (valorSeleccionado != null) {
                try {
                    String idLimpio = valorSeleccionado.split("-")[0].replace("ID: ", "").trim();
                    int idHoja = Integer.parseInt(idLimpio);
                    List<Object[]> detalleHoja = dp.obtenerDetalleHoja(idHoja);

                    if (!detalleHoja.isEmpty()) {
                        // ABRIMOS LA VENTANA DE AJUSTE
                        VentanaAjusteStock vas = new VentanaAjusteStock(detalleHoja, idHoja);
                        // Como vas es MODAL, el código se detiene aquí hasta que cierres la ventana
                        vas.setVisible(true); 
                        
                        // Al cerrarse vas, el bucle "while" vuelve a empezar solo
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                    break; // Salimos en caso de error crítico
                }
            }
        } else if (seleccion == 1) { 
            // Si presionó Reimprimir, el diálogo se cierra pero el bucle lo vuelve a abrir 
            // permitiéndote seguir operando.
            continue; 
        } else {
            // Si presionó Cancelar o cerró la X, salimos del bucle definitivamente
            break;
        }
    }
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenu4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu4ActionPerformed
               // TODO add your handling code here:
    }//GEN-LAST:event_jMenu4ActionPerformed

    private void jMenuItem26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem26ActionPerformed
  System.out.println("ola mundillo");
    // 2. Cargamos el nuevo formulario de código puro en segundo plano
    new javax.swing.SwingWorker<Formularios.FormCierreCaja, Void>() {
        @Override
        protected Formularios.FormCierreCaja doInBackground() throws Exception {
            return new Formularios.FormCierreCaja();
        }
        
        @Override
        protected void done() {
            try {
                // 3. Cuando termina de construirse, lo recuperamos y lo metemos al escritorio
                Formularios.FormCierreCaja f = get();
                panelNuevo.add(f);
                f.setVisible(true);
                
                // Centrado dinámico perfecto
                java.awt.Dimension dpSize = MenuPrincipal.this.getSize();
                java.awt.Dimension frSize = f.getSize();
                f.setLocation((dpSize.width / 2) - (frSize.width / 2), 10);
                f.toFront();
                
            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(null, "Fallo al inicializar Cierre de Caja: " + e.getMessage());
            } finally {
                // 4. Restauramos el cursor y el botón pase lo que pase
                setCursor(java.awt.Cursor.getDefaultCursor());
          
            }
        }
    }.execute(); 
    }//GEN-LAST:event_jMenuItem26ActionPerformed

    private void btnEditArt2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditArt2ActionPerformed
          this.requestFocusInWindow();
        Formpresupuesto objetoFormularioVentas = new Formpresupuesto();
        panelNuevo.add(objetoFormularioVentas);

        objetoFormularioVentas.setVisible(true);  // TODO add your handling code here:

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioVentas.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioVentas.setLocation(x - 10, 10);
        objetoFormularioVentas.toFront(); // Trae al frente la nueva ventana
    }//GEN-LAST:event_btnEditArt2ActionPerformed

    private void btnConsultar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultar1ActionPerformed
      ListaFacturas objetoFormularioProducto = new ListaFacturas(10);
        panelNuevo.add(objetoFormularioProducto);
        objetoFormularioProducto.setVisible(true);

        Dimension dpSize = this.getSize();
        Dimension frSize = objetoFormularioProducto.getSize();
        int x = dpSize.width / 2 - (frSize.width / 2); // Añade al escritorio padre   
        int y = dpSize.height / 2 - (frSize.height / 2);
        objetoFormularioProducto.setLocation(x - 10, 10);
        objetoFormularioProducto.toFront(); // Trae al frente la nueva ventana 
    }//GEN-LAST:event_btnConsultar1ActionPerformed
private final Controlador.ControladorRedH2 redManager = new Controlador.ControladorRedH2();

    private void btnToggleHostActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleHostActionPerformed
                                            
    if (btnToggleHost.isSelected()) {
        // Ejecución en segundo plano (Thread) para que la pantalla del negocio no se congele
        // mientras Windows abre el puerto de comunicación de red local
        new Thread(() -> {
            String ipLocal = redManager.activarModoHost();
            
            // Regresamos de forma segura al hilo gráfico de Swing para actualizar la interfaz
            java.awt.EventQueue.invokeLater(() -> {
                if (!ipLocal.equals("ERROR")) {
                    btnToggleHost.setText("RED COMPARTIDA");
                    btnToggleHost.setBackground(new java.awt.Color(46, 204, 113)); // Verde Éxito
                    btnToggleHost.setForeground(java.awt.Color.WHITE);
                    
                    // Almacenamos la IP local en el archivo de configuración properties
                    redManager.guardarIpConfigurada(ipLocal);
                    
                    // Reemplaza 'mensajeador' por tu JLabel de estado (si tienes uno)
                    // mensajeador.setText("Servidor de red activo. IP para la otra PC: " + ipLocal);
                    
                    javax.swing.JOptionPane.showMessageDialog(this, 
                        "¡Servidor de Red Iniciado!\n\n" +
                        "Para conectar la segunda computadora, introduce esta IP en su configuración:\n" +
                        "👉 " + ipLocal, 
                        "Conexión Comercial Exitosa", 
                     javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } else {
                    btnToggleHost.setSelected(false);
                    btnToggleHost.setText("Compartir en Red");
                    btnToggleHost.setBackground(null);
                    btnToggleHost.setForeground(java.awt.Color.BLACK);
                    javax.swing.JOptionPane.showMessageDialog(this, 
                        "Error de red: El puerto 9092 está ocupado o bloqueado por el Firewall.", 
                        "Fallo al Compartir", 
                        javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    } else {
        // DETENER SERVIDOR
        redManager.desactivarModoHost();
        btnToggleHost.setText("Compartir en Red");
        btnToggleHost.setBackground(null);
        btnToggleHost.setForeground(java.awt.Color.BLACK);
        System.out.println("[RED-H2] Servidor de red apagado de forma segura.");
    }
                                           

    }//GEN-LAST:event_btnToggleHostActionPerformed

    private void btnVincularTerminalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVincularTerminalActionPerformed
        Controlador.ControladorRedH2 net = new Controlador.ControladorRedH2();
    
    // 1. Recuperamos la última IP que tenga guardada esta máquina para mostrársela al usuario
    String ipActual = Controlador.ControladorRedH2.obtenerIpConfigurada();
    
    // 2. Abrimos la caja flotante nativa para que ingresen la IP del Host
    String nuevaIp = javax.swing.JOptionPane.showInputDialog(this, 
        "=== CONFIGURACIÓN DE TERMINAL DE RED ===\n\n" +
        "Introduce la dirección IP que muestra la pantalla de la PC Servidor:\n" +
        "(Ejemplo: 192.168.1.45)", 
        ipActual);
    
    // Si el usuario canceló la ventana o la dejó vacía, no hacemos nada
    if (nuevaIp == null || nuevaIp.trim().isEmpty()) {
        return;
    }
    
    nuevaIp = nuevaIp.trim();
    
    // 3. ESCÁNER INTELIGENTE: Validamos si la IP introducida realmente responde en la red local
    // Mostramos un mensaje de espera rápido
 
    final String ipAProbar = nuevaIp;
    new Thread(() -> {
        boolean conectado = Controlador.ControladorRedH2.esServidorAccesible(ipAProbar);
        
        // Regresamos al hilo gráfico de Swing para dar la respuesta comercial
        java.awt.EventQueue.invokeLater(() -> {
            if (conectado) {
                // ÉXITO: Guardamos físicamente la IP en el archivo red_config.properties del disco duro
                Controlador.ControladorRedH2.guardarIpConfigurada(ipAProbar);
                
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "¡Enlace de Terminal Exitoso!\n\n" +
                    "Esta computadora se ha sincronizado correctamente con el Servidor Central.\n" +
                    "Por favor, reinicia el sistema para aplicar los cambios en tiempo real.", 
                    "Sincronización Completada", 
                   javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                // FALLO: Avisamos que no hay conexión antes de guardar un dato erróneo
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "No se pudo establecer conexión con la IP: " + ipAProbar + "\n\n" +
                    "Verifica que:\n" +
                    "1. El botón de Red de la PC Servidor esté encendido (Verde).\n" +
                    "2. Ambas computadoras estén conectadas al mismo Wi-Fi/Módem.\n" +
                    "3. Hayas escrito los números correctamente.", 
                    "Error de Enlace Inalámbrico", 
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }).start();
    }//GEN-LAST:event_btnVincularTerminalActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MenuPrincipal().setVisible(true);
            }
        });
    }
   private void cargarKpis() {
    // Usamos FlowLayout a la derecha para que se peguen al borde
    JPanel panelKpis = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 0));
    panelKpis.setOpaque(false);
    
    // x=350 (para dejar espacio a los botones de la izquierda)
    // y=520 (abajo en la pantalla)
    // w=850, h=120
    panelKpis.setBounds(200, 520, 850, 120);
DaoProducto dp = new DaoProducto();
    String ventas = dp.getVentasHoy(); 
    String stock =dp. getStockBajo();

    panelKpis.add(crearTarjetaGlass("VENTAS DEL DÍA", ventas, new Color(0, 255, 255)));
    panelKpis.add(crearTarjetaGlass("STOCK CRÍTICO", stock, new Color(255, 100, 100)));
    panelKpis.add(crearTarjetaGlass("CAJA ACTUAL", "$ 0.00", new Color(150, 255, 150)));

    this.panelNuevo.add(panelKpis);
    this.panelNuevo.revalidate();
    this.panelNuevo.repaint();

}
    private JPanel crearTarjetaGlass(String titulo, String valor, Color colorAcento) {
    JPanel tarjeta = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // Fondo traslúcido (blanco al 15% de opacidad)
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            // Borde sutil
            g2.setColor(new Color(255, 255, 255, 80));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.dispose();
        }
    };
    tarjeta.setOpaque(false);
    tarjeta.setPreferredSize(new Dimension(240, 100));
    tarjeta.setBorder(new EmptyBorder(15, 20, 15, 20));

    JLabel lblTit = new JLabel(titulo);
    lblTit.setFont(new Font("SansSerif", Font.PLAIN, 12));
    lblTit.setForeground(new Color(220, 220, 220));

    JLabel lblVal = new JLabel(valor);
    lblVal.setFont(new Font("SansSerif", Font.BOLD, 26));
    lblVal.setForeground(colorAcento); // Aquí usamos el Cian o Verde Neón

    tarjeta.add(lblTit, BorderLayout.NORTH);
    tarjeta.add(lblVal, BorderLayout.CENTER);
    return tarjeta;
}
    

    /*
        public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AplicacionPrincipal().setVisible(true);
        });
    }
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JDialog alertas;
    public static javax.swing.JLabel bienvenida;
    public static javax.swing.JButton btnArt;
    public static javax.swing.JButton btnCliente;
    public static javax.swing.JButton btnConsultar;
    public static javax.swing.JButton btnConsultar1;
    public static javax.swing.JButton btnEditArt;
    public static javax.swing.JButton btnEditArt1;
    public static javax.swing.JButton btnEditArt2;
    public static javax.swing.JButton btnFacturar;
    public static javax.swing.JToggleButton btnToggleHost;
    public static javax.swing.JButton btnVincularTerminal;
    public static javax.swing.JMenu jMenu1;
    public static javax.swing.JMenu jMenu2;
    public static javax.swing.JMenu jMenu3;
    public static javax.swing.JMenu jMenu4;
    public static javax.swing.JMenu jMenu5;
    public static javax.swing.JMenu jMenu6;
    public static javax.swing.JMenu jMenu7;
    public static javax.swing.JMenuBar jMenuBar1;
    public static javax.swing.JMenuItem jMenuItem1;
    public static javax.swing.JMenuItem jMenuItem10;
    public static javax.swing.JMenuItem jMenuItem11;
    public static javax.swing.JMenuItem jMenuItem12;
    public static javax.swing.JMenuItem jMenuItem13;
    public static javax.swing.JMenuItem jMenuItem14;
    public static javax.swing.JMenuItem jMenuItem15;
    public static javax.swing.JMenuItem jMenuItem16;
    public static javax.swing.JMenuItem jMenuItem17;
    public static javax.swing.JMenuItem jMenuItem18;
    public static javax.swing.JMenuItem jMenuItem19;
    public static javax.swing.JMenuItem jMenuItem2;
    public static javax.swing.JMenuItem jMenuItem20;
    public static javax.swing.JMenuItem jMenuItem21;
    public static javax.swing.JMenuItem jMenuItem22;
    public static javax.swing.JMenuItem jMenuItem23;
    public static javax.swing.JMenuItem jMenuItem24;
    public static javax.swing.JMenuItem jMenuItem25;
    public static javax.swing.JMenuItem jMenuItem26;
    public static javax.swing.JMenuItem jMenuItem27;
    public static javax.swing.JMenuItem jMenuItem28;
    public static javax.swing.JMenuItem jMenuItem29;
    public static javax.swing.JMenuItem jMenuItem3;
    public static javax.swing.JMenuItem jMenuItem30;
    public static javax.swing.JMenuItem jMenuItem31;
    public static javax.swing.JMenuItem jMenuItem32;
    public static javax.swing.JMenuItem jMenuItem33;
    public static javax.swing.JMenuItem jMenuItem34;
    public static javax.swing.JMenuItem jMenuItem4;
    public static javax.swing.JMenuItem jMenuItem5;
    public static javax.swing.JMenuItem jMenuItem6;
    public static javax.swing.JMenuItem jMenuItem7;
    public static javax.swing.JMenuItem jMenuItem8;
    public static javax.swing.JMenuItem jMenuItem9;
    public static javax.swing.JLabel logo;
    // End of variables declaration//GEN-END:variables
}
