package proyectoOptativa.tiendaCafe.dto;

import proyectoOptativa.tiendaCafe.model.Rol;

public class AuthResponseDTO {
    private String token;
    private Rol rol;

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(String token, Rol rol) {
        this.token = token;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
