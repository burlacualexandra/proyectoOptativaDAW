package proyectoOptativa.tiendaCafe.dto;

import proyectoOptativa.tiendaCafe.model.EstadoPedido;

public class EstadoPedidoDTO {
    private EstadoPedido estado;

    public EstadoPedidoDTO() {
    }

    public EstadoPedidoDTO(EstadoPedido estado) {
        this.estado = estado;
    }
    public EstadoPedido getEstado() {
        return estado;
    }
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }
}
