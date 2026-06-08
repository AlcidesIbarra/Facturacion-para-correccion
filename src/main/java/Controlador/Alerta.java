/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

/**
 *
 * @author ALCIDES
 */
import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;
import java.awt.font.TextAttribute;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;
import java.awt.font.TextAttribute;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class Alerta extends JPanel {
    private AWTEventListener clickGlobal;
    private javax.swing.Timer timerAutoCierre;

    public Alerta(String mensaje, Color colorFondo, final Container parent) {
        // 1. Configuración de sonido y fondo (Naranja sólido como en tu captura)
        Toolkit.getDefaultToolkit().beep();
        setOpaque(false);
        // Color más opaco para que se vea igual que el naranja de la imagen
        setBackground(new Color(colorFondo.getRed(), colorFondo.getGreen(), colorFondo.getBlue(), 250));
        setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10)); 
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 2. Icono (Escalado para que sea proporcional al texto normal)
        JLabel lblIcono = new JLabel();
        try {
            String ruta = "/main/Imagenes/advertencia.png";
            if (colorFondo.equals(new Color(154, 205, 50))) ruta = "/main/Imagenes/exito.png";
            else if (colorFondo.getRed() > 200 && colorFondo.getGreen() < 100) ruta = "/main/Imagenes/error.png";
            
            ImageIcon iconoOriginal = new ImageIcon(getClass().getResource(ruta));
            Image imgEscalada = iconoOriginal.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            lblIcono.setIcon(new ImageIcon(imgEscalada));
        } catch (Exception e) {}

        // 3. Fuente NORMAL (Sin tracking, sin mayúsculas forzadas, tamaño 16)
        Font fuenteOriginal = new Font("SansSerif", Font.BOLD, 16);

        // 4. Etiqueta de texto (Negro y formato natural)
        JLabel lblMensaje = new JLabel(mensaje); 
        lblMensaje.setFont(fuenteOriginal);
        lblMensaje.setForeground(Color.BLACK); 

        add(lblIcono);
        add(lblMensaje);

        // 5. Capas de visualización
        JLayeredPane tempLP = null;
        if (parent instanceof JInternalFrame) {
            tempLP = ((JInternalFrame) parent).getLayeredPane();
        } else if (parent instanceof RootPaneContainer) {
            tempLP = ((RootPaneContainer) parent).getLayeredPane();
        }
        if (tempLP == null) return;
        final JLayeredPane layeredPane = tempLP;

        // 6. Dimensiones y Posición (Igual a la captura)
        int ancho = Math.max(320, lblMensaje.getPreferredSize().width + 80);
        setSize(new Dimension(ancho, 55)); // Más compacto como en la foto
        setLocation((parent.getWidth() - getWidth()) / 2, 25);

        // 7. Cierre automático y por clic
        clickGlobal = event -> {
            if (event.getID() == MouseEvent.MOUSE_PRESSED) cerrarAlerta(parent, layeredPane);
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(clickGlobal, AWTEvent.MOUSE_EVENT_MASK);

        layeredPane.add(this, JLayeredPane.POPUP_LAYER);
        layeredPane.setComponentZOrder(this, 0); 
   setFocusable(false); // <--- AGREGAR ESTO
    setFocusTraversalKeysEnabled(false); // <--- AGREGAR ESTO
        timerAutoCierre = new javax.swing.Timer(4000, e -> cerrarAlerta(parent, layeredPane));
        timerAutoCierre.setRepeats(false);
        timerAutoCierre.start();
        
        parent.repaint();
    }

    private synchronized void cerrarAlerta(Container parent, JLayeredPane lp) {
        if (timerAutoCierre != null) timerAutoCierre.stop();
        if (clickGlobal != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(clickGlobal);
            clickGlobal = null;
        }
        this.setVisible(false);
        if (lp != null) {
            lp.remove(this);
            lp.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fondo redondeado original
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 15, 15));
        
        // Borde fino negro como el de la captura
        g2.setColor(new Color(0, 0, 0, 60)); 
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 15, 15));
        
        g2.dispose();
    }
}
