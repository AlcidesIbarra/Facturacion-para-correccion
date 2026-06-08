/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Modelos.ModeloRubro;
import configuracion.Conexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DaoRubro {
    public List<ModeloRubro> listarRubros() {
        List<ModeloRubro> lista = new ArrayList<>();
        String sql = "SELECT id_rubro, nombre FROM rubro ORDER BY nombre ASC";
        try (Connection con = new Conexion().estableceConexion(); // Usa tu clase de conexión
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ModeloRubro(rs.getInt("id_rubro"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar rubros: " + e.getMessage());
        }
        return lista;
    }
}