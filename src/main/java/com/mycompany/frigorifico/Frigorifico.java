/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.frigorifico;
import DAO.UsuarioDAO;
import Formularios.FormLogin;
import Formularios.FormRegistro;
import javax.swing.*;
import configuracion.Conexion;
import Formularios.MenuPrincipal;

/**
 *
 * @author ALCIDES
 */

public class Frigorifico {
    /*
        public static void main(String[] args) {

        UsuarioDAO dao = new UsuarioDAO();

        if (!dao.hayUsuarios()) {
            JOptionPane.showMessageDialog(null, "Debe crear un usuario ADMINISTRADOR");
new FormRegistro("Administrador", null).setVisible(true);
        } else {
            new FormLogin().setVisible(true);
        }
    }
*/
    public static void main(String[] args) {
        System.out.println("Hello World!");
    //   Configuracion.CConexion objetoConexion=new CConexion();
   //     objetoConexion.estableceConexion();
MenuPrincipal objetoMenuPrincipal=new Formularios.MenuPrincipal();
   objetoMenuPrincipal.setVisible(true);
   

    }

}
