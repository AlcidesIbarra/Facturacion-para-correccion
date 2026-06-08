/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;


import configuracion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ControladorCaja {

    // 1. Calcula las ventas de un día según el método guardado en 'factura'
  public double calcularVentasPorMetodo(String metodo, String fechaYmd) {
    // Consulta directa sobre la tabla 'factura' usando tus columnas reales: montototal, fechaFactura y metodopago
    String sql = "SELECT SUM(montototal) FROM factura " +
                 "WHERE strftime('%Y-%m-%d', fechaFactura) = ? " +
                 "AND metodopago LIKE ?";
    
    try (Connection con = new Conexion().estableceConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setString(1, fechaYmd); // Recibe "2026-05-19"
        ps.setString(2, metodo.trim()); // Busca el método sin espacios (ej: "Contado", "Tarjeta")
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1); // SQLite devuelve la suma acumulada o 0.0 si no hay ventas
            }
        }
    } catch (SQLException e) {
        System.err.println("Error SQL en la tabla factura para el método " + metodo + ": " + e.getMessage());
    }
    return 0.0;
}

    // 2. Inserta el registro del cierre definitivo
    public boolean registrarCierre(double cont, double tarj, double transf, double qr, double cta, double realEf, String resp) {
        double totalSistema = cont + tarj + transf + qr + cta;
        double diferencia = realEf - cont; // La diferencia se evalúa sobre el efectivo físico neto
        
        String sql = "INSERT INTO cierre_caja (total_contado, total_tarjeta, total_transferencia, total_qr, total_ctacorriente, total_sistema, total_real_efectivo, diferencia, responsable) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = new Conexion().estableceConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setDouble(1, cont);
            ps.setDouble(2, tarj);
            ps.setDouble(3, transf);
            ps.setDouble(4, qr);
            ps.setDouble(5, cta);
            ps.setDouble(6, totalSistema);
            ps.setDouble(7, realEf);
            ps.setDouble(8, diferencia);
            ps.setString(9, resp);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar cierre: " + e.getMessage());
            return false;
        }
    }

    // 3. Carga la auditoría por rangos en tu JTable
    public void cargarHistorial(DefaultTableModel modelo, String inicio, String fin) {
        modelo.setRowCount(0);
        String sql = "SELECT * FROM cierre_caja WHERE DATE(fecha_cierre) BETWEEN ? AND ? ORDER BY id_cierre DESC";
                     
        try (Connection con = new Conexion().estableceConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, inicio);
            ps.setString(2, fin);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("id_cierre"),
                        rs.getString("fecha_cierre"),
                        rs.getDouble("total_contado"),
                        rs.getDouble("total_tarjeta"),
                        rs.getDouble("total_transferencia"),
                        rs.getDouble("total_qr"),
                        rs.getDouble("total_ctacorriente"),
                        rs.getDouble("total_real_efectivo"),
                        rs.getDouble("diferencia"),
                        rs.getString("responsable")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar historial: " + e.getMessage());
        }
    }
}
