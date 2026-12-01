package proyectoOptativa.tiendaCafe.dto;

public class ModificarCantidadDTO {
    private Integer cantidad;

    public ModificarCantidadDTO() {}

    public ModificarCantidadDTO(Integer cantidad) {
        this.cantidad = cantidad;
    }
    public Integer getCantidad() {
        return cantidad;
    }
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
