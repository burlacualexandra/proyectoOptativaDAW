package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.LineaCarritoDTO;
import proyectoOptativa.tiendaCafe.dto.VerCarritoDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Carrito;
import proyectoOptativa.tiendaCafe.model.LineaCarrito;
import proyectoOptativa.tiendaCafe.model.Producto;
import proyectoOptativa.tiendaCafe.model.Usuario;
import proyectoOptativa.tiendaCafe.repositories.CarritoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service

public class CarritoService {

    @Autowired
    CarritoRepository carritoRepository;

    @Autowired
    ProductoService productoService;

    @Autowired
    UsuarioActualService usuarioActualService;

    @Value("${tienda.carrito.max-unidades-por-producto}")
    private int maxUnidades;

    @Value("${tienda.envio.coste}")
    private BigDecimal costeEnvio;

    @Value("${tienda.envio.gratis-desde}")
    private BigDecimal envioGratisDesde;


    //si no hay carro se crea
    private Carrito obtenerCarrito() {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();

        return carritoRepository.findByUsuarioId(usuario.getId())
                .orElseGet(() -> {
                    Carrito nuevo = new Carrito();
                    nuevo.setUsuario(usuario);
                    return carritoRepository.save(nuevo);
                });
    }

    public List<LineaCarrito> obtenerLineas(){
        Carrito carrito = obtenerCarrito();
        return carrito.getLineas();
    }

    // ver el carrito
    public VerCarritoDTO verCarrito(){
        Carrito carrito = obtenerCarrito();

        List<LineaCarritoDTO> lineas = new ArrayList<>();
        List <String> avisos = new ArrayList<>();

        for(LineaCarrito lineaCarrito : carrito.getLineas()){
            Producto producto = lineaCarrito.getProducto();

            BigDecimal subtotalLinea = producto.getPrecio()
                            .multiply(BigDecimal.valueOf(lineaCarrito.getCantidad()));

            lineas.add(new LineaCarritoDTO(
                    producto.getNombre(),
                    producto.getPrecio(),
                    lineaCarrito.getCantidad(),
                    subtotalLinea
            ));

            if(!producto.isActivo()){
                avisos.add("El producto " + producto.getNombre() + " no está disponible");
            }
            if(producto.getStock() < lineaCarrito.getCantidad()){
                avisos.add("No hay stock suficiente de " +  producto.getNombre());
            }
        }

        BigDecimal subtotal = calcularSubtotal(carrito);
        Integer totalUnidades = calcularCantidad(carrito);
        BigDecimal costeEnvio = calcularCosteEnvio(subtotal);
        BigDecimal total = subtotal.add(costeEnvio);
        BigDecimal faltaParaEnvioGratis = calcularFaltaEnvioGratis(subtotal);


        return new VerCarritoDTO(
                lineas, totalUnidades, costeEnvio, faltaParaEnvioGratis, subtotal, total, avisos);
    }

    // añadir un producto al carrito
    public VerCarritoDTO añadirProductoCarrito(Integer productoId, Integer cantidad) {

        if(cantidad == null || cantidad <= 0){
            throw new SolicitudInvalidaException("La cantidad debe ser mayor a 0");
        }

        Producto producto = productoService.buscarProductoPorId(productoId);

        if(producto == null){
            throw new RecursoNoEncontradoException("El producto no existe");
        }
        if(!producto.isActivo()){
            throw new ConflictoException("El producto no está activo");
        }

       Carrito carrito = obtenerCarrito();


        for(LineaCarrito lineaCarrito : carrito.getLineas()) {
            if (lineaCarrito.getProducto().getId().equals(producto.getId())) {

                if(lineaCarrito.getCantidad() + cantidad > maxUnidades){
                    throw new ConflictoException("Se ha superado el máximo de unidades por producto");
                }

                if(lineaCarrito.getCantidad() + cantidad > producto.getStock()) {
                    throw new ConflictoException("No hay stock suficiente");
                }
                lineaCarrito.setCantidad(lineaCarrito.getCantidad() + cantidad);

                return verCarrito();
            }
        }

        if(cantidad > maxUnidades){
            throw new ConflictoException("Se ha superado el máximo de unidades por producto");
        }
            if(producto.getStock() < cantidad) {
                throw new ConflictoException("No hay stock suficiente");
            }
            LineaCarrito nuevoPedido = new LineaCarrito();
            nuevoPedido.setCarrito(carrito);
            nuevoPedido.setCantidad(cantidad);
            nuevoPedido.setProducto(producto);

            carrito.getLineas().add(nuevoPedido);
            return verCarrito();
    }

    //cambiar la cantidad de una línea
    public VerCarritoDTO modificarCantidad(Integer productoId, Integer cantidad) {
        if(cantidad == null || cantidad <= 0){
            throw new SolicitudInvalidaException("La cantidad tiene que ser mínimo 1");
        }

        Producto producto = productoService.buscarProductoPorId(productoId);

        if(producto == null){
            throw new RecursoNoEncontradoException("El producto no existe");
        }
        if(!producto.isActivo()){
            throw new ConflictoException("El producto no está activo");
        }

        Carrito carrito = obtenerCarrito();
        boolean encontrado = false;
        for (LineaCarrito lineaCarrito : carrito.getLineas()) {
            if (lineaCarrito.getProducto().getId().equals(producto.getId())) {
                encontrado = true;

                if(cantidad > maxUnidades){
                    throw new ConflictoException("Se ha superado el máximo de unidades por producto");
                }

                if (cantidad > producto.getStock()) {
                    throw new ConflictoException("No hay stock suficiente");
                }

                lineaCarrito.setCantidad(cantidad);
            }
        }
        if(!encontrado){
            throw new RecursoNoEncontradoException("El producto no está en el carrito");

        }
        return verCarrito();
    }

    //eliminar producto
    public VerCarritoDTO eliminarProductoCarrito(Integer productoId) {

        Carrito carrito = obtenerCarrito();
        boolean eliminado = carrito.getLineas().removeIf(lineaCarrito -> lineaCarrito.getProducto().getId().equals(productoId));

        if(!eliminado){
            throw new RecursoNoEncontradoException("El producto no está en el carrito");
        }
        return verCarrito();
    }

    //vaciar carrito
    public VerCarritoDTO vaciarCarrito() {
        Carrito carrito = obtenerCarrito();
        carrito.getLineas().clear();

        return verCarrito();
    }

    // calcular subtotal del carrito
    private BigDecimal calcularSubtotal(Carrito carrito) {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (LineaCarrito lineaCarrito : carrito.getLineas()) {
            BigDecimal subtotalLinea = lineaCarrito.getProducto().getPrecio().multiply(BigDecimal.valueOf(lineaCarrito.getCantidad()));
            subtotal = subtotal.add(subtotalLinea);
        }
        return subtotal;
    }

    //calcular total de unidades
    private Integer calcularCantidad(Carrito carrito) {
        Integer cantidad = 0;
        for (LineaCarrito lineaCarrito : carrito.getLineas()) {
            cantidad += lineaCarrito.getCantidad();
        }
        return cantidad;
    }

    //calcular envio
    public BigDecimal calcularCosteEnvio(BigDecimal subtotal) {
        if(subtotal.compareTo(BigDecimal.ZERO) == 0){
            return BigDecimal.ZERO;
        }
        if(subtotal.compareTo(envioGratisDesde)>=0){
            return BigDecimal.ZERO;
        }
        return costeEnvio;
    }

    // calcular cuanto falta pa el envi gratis
    private BigDecimal calcularFaltaEnvioGratis(BigDecimal subtotal) {
        if(subtotal.compareTo(envioGratisDesde) >= 0){
            return BigDecimal.ZERO;
        }
        return envioGratisDesde.subtract(subtotal);
    }

}