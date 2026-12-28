package proyectoOptativa.tiendaCafe;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import proyectoOptativa.tiendaCafe.dto.CategoriaCrearDTO;
import proyectoOptativa.tiendaCafe.model.TipoProducto;
import proyectoOptativa.tiendaCafe.service.CategoriaService;
import proyectoOptativa.tiendaCafe.service.ProductoService;
/*PARA QUE SE CARGUEN PRIMERO LOS DATOS*/

@Component
public class CargarDatos implements CommandLineRunner {

    @Autowired
    private ProductoService productoService;
    @Autowired
    private CategoriaService categoriaService;

    private void cargarCategoriasIniciales(){
        if(!categoriaService.nombreExiste("Molido", null)){
            CategoriaCrearDTO categoria = new CategoriaCrearDTO(
                    "Molido",
                    "Café en formato molido",
                    TipoProducto.CAFE
            );
            categoriaService.crearCategoria(categoria);
        }
        if(!categoriaService.nombreExiste("Grano", null)){
            CategoriaCrearDTO categoria = new CategoriaCrearDTO(
                    "Grano",
                    "Café en formato grano",
                    TipoProducto.CAFE
            );
            categoriaService.crearCategoria(categoria);
        }
        if(!categoriaService.nombreExiste("Cápsulas", null)){
            CategoriaCrearDTO categoria = new CategoriaCrearDTO(
                    "Cápsulas",
                    "Café en formato cápsulas",
                    TipoProducto.CAFE
            );
            categoriaService.crearCategoria(categoria);
        }
    }
    @Override
    public void run(String... args) {
        cargarCategoriasIniciales();
        productoService.cargarProductosIniciales();

    }

}
