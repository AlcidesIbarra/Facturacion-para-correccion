package Formularios;

import DAO.UsuarioDAO;
import Modelos.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class FormUsuarios extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;
    private JButton btnEliminar, btnEditar, btnVolver;
    private JLabel lblImagen;
    private JLabel lblFrente;
private JLabel lblDorso;
private Timer glowTimer;
private int glow = 0;
private boolean aumentando = true;


    public FormUsuarios() {
        setTitle("Usuarios registrados");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Color.BLACK);

        // TABLA
        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Email");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Rol");

        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        // IMAGEN
  JPanel panelImagenes = new JPanel(new GridLayout(2, 1, 10, 10));
panelImagenes.setBackground(new Color(10, 10, 10)); // negro más profundo
panelImagenes.setBorder(bordeNeon());

lblFrente = new JLabel("DNI FRENTE", JLabel.CENTER);
lblDorso = new JLabel("DNI DORSO", JLabel.CENTER);

lblFrente.setPreferredSize(new Dimension(200, 200));
lblDorso.setPreferredSize(new Dimension(200, 200));

//  APLICAR ESTILO NEÓN
estiloImagen(lblFrente);
estiloImagen(lblDorso);

panelImagenes.add(lblFrente);
panelImagenes.add(lblDorso);

add(panelImagenes, BorderLayout.EAST);

        // BOTONES
        JPanel panel = new JPanel();
        panel.setBackground(Color.BLACK);

        btnEliminar = new JButton("Eliminar");
        btnEditar = new JButton("Editar");
        btnVolver = new JButton("Volver");

        estilo(btnEliminar);
        estilo(btnEditar);
        estilo(btnVolver);

        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnVolver);

        add(panel, BorderLayout.SOUTH);

        cargarUsuarios();

        // EVENTOS
        btnEliminar.addActionListener(e -> eliminarUsuario());

        btnVolver.addActionListener(e -> {
            new FormRegistro("Administrador", null).setVisible(true);
            this.dispose();
        });

        btnEditar.addActionListener(e -> editarUsuario());

        //  EVENTO PARA MOSTRAR IMAGEN AL SELECCIONAR
      tabla.getSelectionModel().addListSelectionListener(e -> mostrarImagen());

//  EFECTO NEÓN ANIMADO
iniciarGlow();
    }

    private void estilo(JButton b) {
        b.setBackground(new Color(0, 255, 255));
        b.setForeground(Color.BLACK);
    }

    //  Cargar usuarios
    private void cargarUsuarios() {
        UsuarioDAO dao = new UsuarioDAO();
        List<Usuario> lista = dao.listarUsuarios();

        modelo.setRowCount(0);

        for (Usuario u : lista) {
            modelo.addRow(new Object[]{
                    u.getId(),
                    u.getEmail(),
                    u.getTelefono(),
                    u.getRol()
            });
        }
    }

   private javax.swing.border.Border bordeNeon() {
    return BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(0, 255, 255), 2), // borde externo
        BorderFactory.createLineBorder(new Color(0, 150, 150), 1)  // efecto interior
    );
}
//  MOSTRAR IMAGEN
private void mostrarImagen() {
    int fila = tabla.getSelectedRow();

    if (fila == -1) return;

    int id = (int) modelo.getValueAt(fila, 0);

    UsuarioDAO dao = new UsuarioDAO();
    Usuario u = dao.buscarPorId(id);

    //  ANIMACIÓN
    animarCambioImagen(u.getDniFrente(), u.getDniDorso());
}
    // ️ EDITAR USUARIO + IMAGEN

private void editarUsuario() {
    int fila = tabla.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccionar usuario");
        return;
    }

    int id = (int) modelo.getValueAt(fila, 0);
    String email = modelo.getValueAt(fila, 1).toString();
    String telefono = modelo.getValueAt(fila, 2).toString();
    String rol = modelo.getValueAt(fila, 3).toString();

    String nuevoEmail = JOptionPane.showInputDialog(this, "Email:", email);
    String nuevoTel = JOptionPane.showInputDialog(this, "Teléfono:", telefono);

    JFileChooser chooser = new JFileChooser();
    int opcion = chooser.showOpenDialog(this);

    byte[] imagenBytes = null;

    if (opcion == JFileChooser.APPROVE_OPTION) {
        try {
            java.io.File file = chooser.getSelectedFile();
            java.io.FileInputStream fis = new java.io.FileInputStream(file);
            imagenBytes = fis.readAllBytes();
            fis.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    UsuarioDAO dao = new UsuarioDAO();
    Usuario u = dao.buscarPorId(id);

    //  VALIDACIONES
    if (nuevoEmail != null) {
        u.setEmail(nuevoEmail);
    }
    if (nuevoTel != null) {
        u.setTelefono(nuevoTel);
    }

    u.setRol(rol);

    if (imagenBytes != null) {

        String[] opciones = {"DNI Frente", "DNI Dorso"};

        int eleccion = JOptionPane.showOptionDialog(
                this,
                "¿Qué imagen querés actualizar?",
                "Seleccionar imagen",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (eleccion == 0) {
            u.setDniFrente(imagenBytes);
        } else if (eleccion == 1) {
            u.setDniDorso(imagenBytes);
        }
    }

    dao.actualizar(u);

    JOptionPane.showMessageDialog(this, "Usuario actualizado");
    cargarUsuarios();
    mostrarImagen(); //  refresca vista
}
//  Eliminar usuario
private void eliminarUsuario() {
    int fila = tabla.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Seleccionar usuario");
        return;
    }

    int id = (int) modelo.getValueAt(fila, 0);
    String email = modelo.getValueAt(fila, 1).toString();

    UsuarioDAO dao = new UsuarioDAO();
    dao.eliminar(id);

    eliminarEmailGuardado(email);

    JOptionPane.showMessageDialog(this, "Usuario eliminado");
    cargarUsuarios();
  lblFrente.setIcon(null);
lblDorso.setIcon(null);
}


    //  Eliminar email del archivo
    private void eliminarEmailGuardado(String email) {
        try {
            java.io.File file = new java.io.File("emails.txt");

            if (!file.exists()) return;

            java.util.List<String> lista = new java.util.ArrayList<>();

            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
            String linea;

            while ((linea = br.readLine()) != null) {
                if (!linea.equals(email)) {
                    lista.add(linea);
                }
            }
            br.close();

            java.io.FileWriter fw = new java.io.FileWriter(file, false);
            for (String e : lista) {
                fw.write(e + "\n");
            }
            fw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void estiloImagen(JLabel lbl) {
    lbl.setForeground(new Color(0, 255, 255)); // texto neón
    lbl.setBackground(new Color(20, 20, 20));
    lbl.setOpaque(true);
    lbl.setHorizontalAlignment(JLabel.CENTER);
    lbl.setBorder(BorderFactory.createLineBorder(new Color(0, 255, 255), 1));
    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
    lbl.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, new Color(0,255,255)));
}
    
    private void iniciarGlow() {

    glowTimer = new Timer(80, e -> {

        if (aumentando) {
            glow += 10;
            if (glow >= 255) aumentando = false;
        } else {
            glow -= 10;
            if (glow <= 100) aumentando = true;
        }

        Color neon = new Color(0, glow, glow);

        lblFrente.setBorder(BorderFactory.createLineBorder(neon, 2));
        lblDorso.setBorder(BorderFactory.createLineBorder(neon, 2));

    });

    glowTimer.start();
}
    
    private void animarCambioImagen(byte[] frenteBytes, byte[] dorsoBytes) {

    Timer anim = new Timer(30, null);

    final float[] alpha = {1f}; // opacidad
    final boolean[] desvaneciendo = {true};

    anim.addActionListener(e -> {

        if (desvaneciendo[0]) {
            alpha[0] -= 0.1f;

            if (alpha[0] <= 0f) {
                alpha[0] = 0f;

                // 🔥 CAMBIAR IMÁGENES CUANDO YA DESAPARECIÓ
                ponerImagen(lblFrente, frenteBytes);
                ponerImagen(lblDorso, dorsoBytes);

                desvaneciendo[0] = false;
            }

        } else {
            alpha[0] += 0.1f;

            if (alpha[0] >= 1f) {
                alpha[0] = 1f;
                ((Timer) e.getSource()).stop();
            }
        }

        // aplicar opacidad
        lblFrente.setOpaque(true);
        lblDorso.setOpaque(true);

        lblFrente.setForeground(new Color(0, 255, 255, (int)(alpha[0]*255)));
        lblDorso.setForeground(new Color(0, 255, 255, (int)(alpha[0]*255)));

        lblFrente.repaint();
        lblDorso.repaint();
    });

    anim.start();
}
    
    private void ponerImagen(JLabel lbl, byte[] imagen) {

    if (imagen != null && imagen.length > 0) {
        ImageIcon icono = new ImageIcon(imagen);
        Image img = icono.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
        lbl.setIcon(new ImageIcon(img));
        lbl.setText("");
    } else {
        lbl.setIcon(null);
        lbl.setText("Sin imagen");
    }
}
    
}