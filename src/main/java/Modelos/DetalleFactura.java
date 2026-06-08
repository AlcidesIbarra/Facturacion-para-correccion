/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

/**
 *
 * @author ALCIDES
 */
import java.math.BigDecimal;
import java.math.BigDecimal;

public class DetalleFactura {
    private Integer fkFactura;
    private String idProducto;
    private String descripcionProducto;
    private BigDecimal cantidad;
    private BigDecimal precioVenta;
    private Double precioCompra;

    // Constructor vacío
    public DetalleFactura() {
    }

    // Constructor completo
    public DetalleFactura(Integer fkFactura, String idProducto, String descripcionProducto, 
                          BigDecimal cantidad, BigDecimal precioVenta, Double precioCompra) {
        this.fkFactura = fkFactura;
        this.idProducto = idProducto;
        this.descripcionProducto = descripcionProducto;
        this.cantidad = cantidad;
        this.precioVenta = precioVenta;
        this.precioCompra = precioCompra;
    }

    // Getters y Setters
    public Integer getFkFactura() { return fkFactura; }
    public void setFkFactura(Integer fkFactura) { this.fkFactura = fkFactura; }

    public String getIdProducto() { return idProducto; }
    public void setIdProducto(String idProducto) { this.idProducto = idProducto; }

    public String getDescripcionProducto() { return descripcionProducto; }
    public void setDescripcionProducto(String descripcionProducto) { this.descripcionProducto = descripcionProducto; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public Double getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(Double precioCompra) { this.precioCompra = precioCompra; }

    // Método útil para obtener el subtotal de la línea
    public BigDecimal getSubTotal() {
        if (cantidad != null && precioVenta != null) {
            return precioVenta.multiply(cantidad);
        }
        return BigDecimal.ZERO;
    }
}
