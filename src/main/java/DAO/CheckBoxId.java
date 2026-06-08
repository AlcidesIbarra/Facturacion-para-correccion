/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author ALCIDES
 */
public class CheckBoxId extends javax.swing.JCheckBox {
    private int id;
    public CheckBoxId(String nombre, int id) {
        super(nombre);
        this.id = id;
    }
    public int getId() { return id; }
}
