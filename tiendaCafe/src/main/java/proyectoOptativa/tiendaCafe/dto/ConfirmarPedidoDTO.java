package proyectoOptativa.tiendaCafe.dto;

public class ConfirmarPedidoDTO {
    private String direccionEnvio;

    public ConfirmarPedidoDTO() {
    }
    public ConfirmarPedidoDTO(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
    public String getDireccionEnvio() {
        return direccionEnvio;
    }
    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
}
