package proyectoOptativa.tiendaCafe.dto;

import proyectoOptativa.tiendaCafe.model.TipoProducto;

public class CategoriaCrearDTO {

    private String nombre;
    private String descripcion;
    private TipoProducto tipoProducto;

    public CategoriaCrearDTO() {
    }

    public CategoriaCrearDTO(String nombre, String descripcion,  TipoProducto tipoProducto) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipoProducto = tipoProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public TipoProducto getTipoProducto() {
        return tipoProducto;
    }
    public void setTipoProducto(TipoProducto tipoProducto) {
        this.tipoProducto = tipoProducto;
    }
}
