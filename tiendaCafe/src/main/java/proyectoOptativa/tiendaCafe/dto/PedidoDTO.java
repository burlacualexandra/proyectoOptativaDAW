package proyectoOptativa.tiendaCafe.dto;

import proyectoOptativa.tiendaCafe.model.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PedidoDTO {
    private Integer id;
    private String emailUsuario;
    private LocalDate fecha;
    private EstadoPedido estado;
    private String direccionEnvio;
    private List<LineaPedidoDTO> lineas;
    private BigDecimal total;
    private BigDecimal subtotal;
    private BigDecimal gastosEnvio;

    public PedidoDTO() {
    }

    public PedidoDTO(Integer id, String emailUsuario, LocalDate fecha, EstadoPedido estado,
                     String direccionEnvio, List<LineaPedidoDTO> lineas,
                     BigDecimal total, BigDecimal subtotal, BigDecimal gastosEnvio) {
        this.id = id;
        this.emailUsuario = emailUsuario;
        this.fecha = fecha;
        this.estado = estado;
        this.direccionEnvio = direccionEnvio;
        this.lineas = lineas;
        this.total = total;
        this.subtotal = subtotal;
        this.gastosEnvio = gastosEnvio;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }
    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }
    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public List<LineaPedidoDTO> getLineas() {
        return lineas;
    }
    public void setLineas(List<LineaPedidoDTO> lineas) {
        this.lineas = lineas;
    }

    public BigDecimal getTotal() {
        return total;
    }
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getGastosEnvio() {
        return gastosEnvio;
    }
    public void setGastosEnvio(BigDecimal gastosEnvio) {
        this.gastosEnvio = gastosEnvio;
    }
}