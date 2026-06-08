package Formularios;
import DAO.UsuarioDAO;
import Formularios.FormLogin;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import Modelos.Usuario;
import javax.swing.JFrame;



import javax.swing.*;
import java.awt.*;
import java.io.File;

public class FormRegistro extends JFrame {

    private JTextField txtEmail, txtTelefono, txtNombre;
    private JPasswordField txtPassword;
    private JComboBox<String> comboRol;
    private JButton btnRegistrar, btnVolver, btnUsuarios;
    private String rol;
    private MenuPrincipal menu;

    public FormRegistro(String rol, MenuPrincipal menu) {
        this.rol = rol;
        this.menu = menu;
        setTitle("Registro de Usuario - FACTURACION");
        setSize(400, 500);
        setLocationRelativeTo(null);
setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);

        getContentPane().setBackground(Color.BLACK);

        // Titulo
        JLabel titulo = new JLabel("REGISTRO");
        titulo.setBounds(130, 20, 200, 30);
        titulo.setForeground(Color.CYAN);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo);

        // Nombre
        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(50, 80, 100, 25);
        lblNombre.setForeground(Color.WHITE);
        add(lblNombre);

        txtNombre = new JTextField();
        txtNombre.setBounds(150, 80, 180, 25);
        add(txtNombre);

        // Email
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setBounds(50, 120, 100, 25);
        lblEmail.setForeground(Color.WHITE);
        add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(150, 120, 180, 25);
        add(txtEmail);

        // Password
        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 160, 100, 25);
        lblPass.setForeground(Color.WHITE);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 160, 180, 25);
        add(txtPassword);

        // Teléfono
        JLabel lblTel = new JLabel("Teléfono:");
        lblTel.setBounds(50, 200, 100, 25);
        lblTel.setForeground(Color.WHITE);
        add(lblTel);

        txtTelefono = new JTextField();
        txtTelefono.setBounds(150, 200, 180, 25);
        add(txtTelefono);

        // Rol 
        JLabel lblRol = new JLabel("Rol:");
        lblRol.setBounds(50, 240, 100, 25);
        lblRol.setForeground(Color.WHITE);
        add(lblRol);

        comboRol = new JComboBox<>(new String[]{"Empleado", "Administrador"});
        comboRol.setBounds(150, 240, 180, 25);
        add(comboRol);

        // Botón Registrar (Subido de posición al quitar los de DNI)
        btnRegistrar = new JButton("Registrar");
        btnRegistrar.setBounds(50, 300, 130, 35);
        estiloBoton(btnRegistrar);
        add(btnRegistrar);

        // Botón Volver
        btnVolver = new JButton("Volver");
        btnVolver.setBounds(200, 300, 130, 35);
        estiloBoton(btnVolver);
        add(btnVolver);

        // Botón Usuarios
        btnUsuarios = new JButton("Usuarios");
        btnUsuarios.setBounds(120, 360, 150, 35);
        estiloBoton(btnUsuarios);
        add(btnUsuarios);

        // EVENTOS
        btnRegistrar.addActionListener(e -> registrarUsuario());
        btnVolver.addActionListener(e -> volverMenu());
        btnUsuarios.addActionListener(e -> {
            new FormUsuarios().setVisible(true);
            this.dispose();
        });

        // Verificación inicial de Administrador
        UsuarioDAO dao = new UsuarioDAO();
        if (!dao.hayUsuarios()) {
            comboRol.setSelectedItem("Administrador");
            comboRol.setEnabled(false);
        }
    }

    private void volverMenu() {
        if (menu != null) {
            menu.setVisible(true);
        } else {
            new MenuPrincipal(rol).setVisible(true);
        }
        this.dispose();
    }

    private void estiloBoton(JButton boton) {
        boton.setBackground(new Color(0, 255, 255));
        boton.setForeground(Color.BLACK);
        boton.setFocusPainted(false);
    }

    private void registrarUsuario() {
        if (txtEmail.getText().isEmpty() ||
            new String(txtPassword.getPassword()).isEmpty() ||
            txtNombre.getText().isEmpty() ||
            txtTelefono.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Completar todos los campos");
            return;
        }

        Usuario u = new Usuario();
        u.setEmail(txtEmail.getText());
        u.setNombre(txtNombre.getText());
        u.setPassword(new String(txtPassword.getPassword()));
        u.setTelefono(txtTelefono.getText());
        u.setRol(comboRol.getSelectedItem().toString());
        // Las imágenes dniFrente y dniDorso quedan como null por defecto

        UsuarioDAO dao = new UsuarioDAO();
        if (dao.registrar(u)) {
            JOptionPane.showMessageDialog(this, "Usuario registrado correctamente");
            volverMenu();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar");
        }
    }

    public static void main(String[] args) {
        UsuarioDAO dao = new UsuarioDAO();
        if (!dao.hayUsuarios()) {
            JOptionPane.showMessageDialog(null, "Debe crear un usuario ADMINISTRADOR");
            new FormRegistro("Administrador", null).setVisible(true);
        } else {
            new FormLogin().setVisible(true);
        }
    }
}
