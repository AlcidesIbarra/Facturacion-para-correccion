/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Modelos.ModeloProveedor;
import configuracion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ALCIDES
 */
public class DaoProveedor {
    public List<ModeloProveedor> listarProveedores() {
        List<ModeloProveedor> lista = new ArrayList<>();
        String sql = "SELECT id_proveedor, nombre FROM proveedor ORDER BY nombre ASC";
        try (Connection con = new Conexion().estableceConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ModeloProveedor(rs.getInt("id_proveedor"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar proveedores: " + e.getMessage());
        }
        return lista;
    }
}