package proyectoOptativa.tiendaCafe.dto;

import java.math.BigDecimal;
import java.util.SplittableRandom;

public class LineaPedidoDTO {
    private Integer productoId;
    private Integer cantidad;
    private String nombreProducto;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public LineaPedidoDTO() {
    }

    public LineaPedidoDTO(Integer productoId, Integer cantidad, String nombreProducto, BigDecimal precioUnitario, BigDecimal subtotal) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public void setProductoId(Integer productoId) {
        this.productoId = productoId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
