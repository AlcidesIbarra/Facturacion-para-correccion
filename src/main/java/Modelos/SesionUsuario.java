/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

/**
 *
 * @author ALCIDES
 */
public class SesionUsuario {

    private static SesionUsuario instancia;
    private int idUsuario;
    private String nombreUsuario;
    private String rol;

    // Constructor privado para que no se pueda crear con "new"
    private SesionUsuario() {
    }

    // Método para obtener la única instancia en todo el programa
    public static SesionUsuario getInstancia() {
        if (instancia == null) {
            instancia = new SesionUsuario();
        }
        return instancia;
    }

    // Getters y Setters
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    // Método para limpiar al cerrar sesión
    public void cerrarSesion() {
        idUsuario = 0;
        nombreUsuario = null;
        rol = null;
    }
}
