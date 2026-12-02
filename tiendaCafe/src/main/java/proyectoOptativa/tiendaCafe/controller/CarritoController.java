package proyectoOptativa.tiendaCafe.controller;
import org.springframework.web.bind.annotation.*;
import proyectoOptativa.tiendaCafe.dto.AñadirProductoCarritoDTO;
import proyectoOptativa.tiendaCafe.dto.ModificarCantidadDTO;
import proyectoOptativa.tiendaCafe.dto.VerCarritoDTO;
import proyectoOptativa.tiendaCafe.service.CarritoService;

@RestController
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // ver el carrito
    @GetMapping("/api/carrito")
    public VerCarritoDTO carrito( ){
        return carritoService.verCarrito();
    }

    // añadir producto al carrito
    @PostMapping("/api/carrito/lineas")
    public VerCarritoDTO carritoLineas(@RequestBody AñadirProductoCarritoDTO añadirProductoCarritoDTO){
        return carritoService.añadirProductoCarrito(
                añadirProductoCarritoDTO.getProductoId(),
                añadirProductoCarritoDTO.getCantidad());
    }

    //cambiar la cantidad de una linea
    @PutMapping("/api/carrito/lineas/{productoId}")
    public VerCarritoDTO modificarCantidad(@PathVariable Integer productoId, @RequestBody ModificarCantidadDTO modificarCantidadDTO){
        return carritoService.modificarCantidad(
                productoId,
                modificarCantidadDTO.getCantidad()
        );
    }

    // quitar una linea
    @DeleteMapping("/api/carrito/lineas/{productoId}")
    public VerCarritoDTO eliminarProducto(@PathVariable Integer productoId){
        return carritoService.eliminarProductoCarrito(productoId);
    }

    //vaciar el carrito
    @DeleteMapping("/api/carrito")
    public VerCarritoDTO vaciarCarrito(){
        return carritoService.vaciarCarrito();
    }

}
