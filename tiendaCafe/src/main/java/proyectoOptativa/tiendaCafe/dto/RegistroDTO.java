package proyectoOptativa.tiendaCafe.dto;

public class RegistroDTO {
    private String nombre;
    private String email;
    private String password;
    private String direccionEnvio;

    public RegistroDTO() {
    }

    public RegistroDTO(String nombre, String email, String password, String direccionEnvio) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.direccionEnvio = direccionEnvio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
}

