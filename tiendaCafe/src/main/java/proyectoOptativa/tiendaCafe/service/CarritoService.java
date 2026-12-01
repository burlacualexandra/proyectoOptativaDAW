package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.LineaCarritoDTO;
import proyectoOptativa.tiendaCafe.dto.VerCarritoDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Carrito;
import proyectoOptativa.tiendaCafe.model.LineaPedido;
import proyectoOptativa.tiendaCafe.model.Producto;
import proyectoOptativa.tiendaCafe.model.Usuario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CarritoService {
    private final ProductoService productoService;
    private final UsuarioActualService usuarioActualService;


    @Value("${tienda.carrito.max-unidades-por-producto}")
    private int maxUnidades;

    @Value("${tienda.envio.coste}")
    private BigDecimal costeEnvio;

    @Value("${tienda.envio.gratis-desde}")
    private BigDecimal envioGratisDesde;

    public CarritoService(ProductoService productoService,  UsuarioActualService usuarioActualService) {
        this.productoService = productoService;
        this.usuarioActualService = usuarioActualService;
    }


    private final Map<Integer, Carrito> carritos = new HashMap<>();

    //si no hay carro se crea
    private Carrito obtenerCarrito() {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();

        Carrito carrito = carritos.get(usuario.getId());

        if(carrito == null){
            carrito = new Carrito(usuario, new ArrayList<>());
            carritos.put(usuario.getId(), carrito);
        }
        return carrito;
    }

    public List<LineaPedido> obtenerLineas(){
        Carrito carrito = obtenerCarrito();
        return carrito.getLineaPedido();
    }

    // ver el carrito
    public VerCarritoDTO verCarrito(){
        Carrito carrito = obtenerCarrito();

        List<LineaCarritoDTO> lineas = new ArrayList<>();
        List <String> avisos = new ArrayList<>();

        for(LineaPedido linea : carrito.getLineaPedido()){
            lineas.add(new LineaCarritoDTO(linea.getNombreProducto(),
                    linea.getPrecioUnitario(),
                    linea.getCantidad(),
                    linea.getSubtotal()
            ));

            if(!linea.getProducto().isActivo()){
                avisos.add("El producto " + linea.getNombreProducto() + " no está disponible");
            }
            if(linea.getProducto().getStock() < linea.getCantidad()){
                avisos.add("No hay stock suficiente de " +  linea.getNombreProducto());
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


        for(LineaPedido lineaPedido : carrito.getLineaPedido()) {
            if (lineaPedido.getProducto().getId().equals(producto.getId())) {
                if(lineaPedido.getCantidad() + cantidad > maxUnidades){
                    throw new ConflictoException("Se ha superado el máximo de unidades por producto");
                }
                if(lineaPedido.getCantidad() + cantidad > producto.getStock()) {
                    throw new ConflictoException("No hay stock suficiente");
                }
                lineaPedido.setCantidad(lineaPedido.getCantidad() + cantidad);

                return verCarrito();
            }
        }

        if(cantidad > maxUnidades){
            throw new ConflictoException("Se ha superado el máximo de unidades por producto");
        }
            if(producto.getStock() < cantidad) {
                throw new ConflictoException("No hay stock suficiente");
            }
            LineaPedido nuevoPedido = new LineaPedido(producto, producto.getNombre(), producto.getPrecio(), cantidad, producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));

            carrito.getLineaPedido().add(nuevoPedido);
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
        for (LineaPedido lineaPedido : carrito.getLineaPedido()) {
            if (lineaPedido.getProducto().getId().equals(producto.getId())) {
                encontrado = true;
                if(cantidad > maxUnidades){
                    throw new ConflictoException("Se ha superado el máximo de unidades por producto");
                }
                if (cantidad > producto.getStock()) {
                    throw new ConflictoException("No hay stock suficiente");

                }
                lineaPedido.setCantidad(cantidad);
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
        boolean eliminado = carrito.getLineaPedido().removeIf(lineaPedido -> lineaPedido.getProducto().getId().equals(productoId));

        if(!eliminado){
            throw new RecursoNoEncontradoException("El producto no está en el carrito");
        }
        return verCarrito();
    }

    //vaciar carrito
    public VerCarritoDTO vaciarCarrito() {
        Carrito carrito = obtenerCarrito();
        carrito.getLineaPedido().clear();

        return verCarrito();
    }

    // calcular subtotal del carrito
    private BigDecimal calcularSubtotal(Carrito carrito) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineaPedido lineaPedido : carrito.getLineaPedido()) {
            BigDecimal subtotalLinea = lineaPedido.getPrecioUnitario().multiply(BigDecimal.valueOf(lineaPedido.getCantidad()));
            subtotal = subtotal.add(subtotalLinea);
        }
        return subtotal;
    }

    //calcular total de unidades
    private Integer calcularCantidad(Carrito carrito) {
        Integer cantidad = 0;
        for (LineaPedido lineaPedido : carrito.getLineaPedido()) {
            cantidad += lineaPedido.getCantidad();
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