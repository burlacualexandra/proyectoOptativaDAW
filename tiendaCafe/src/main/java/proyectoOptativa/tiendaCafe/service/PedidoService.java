package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.LineaPedidoDTO;
import proyectoOptativa.tiendaCafe.dto.PedidoDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.*;
import proyectoOptativa.tiendaCafe.repositories.PedidoRepository;
import proyectoOptativa.tiendaCafe.repositories.ProductoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {
    @Autowired
    private CarritoService carritoService;

    @Autowired
    private UsuarioActualService usuarioActualService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public PedidoService(CarritoService carritoService, UsuarioActualService usuarioActualService) {
        this.carritoService = carritoService;
        this.usuarioActualService = usuarioActualService;
    }

    public PedidoDTO confirmarPedido(String direccionEnvio) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        List<LineaCarrito> carrito = carritoService.obtenerLineas();

        if (carrito.isEmpty()){
            throw new SolicitudInvalidaException("El carrito está vacío.");
        }

        // comprobamos el stock
        List<String> sinStock = new ArrayList<>();
        for (LineaCarrito linea : carrito) {
            Producto producto = linea.getProducto();
            if (!producto.isActivo()) {
                sinStock.add(producto.getNombre() + " no está disponible");
            } else if (producto.getStock() < linea.getCantidad()) {
                sinStock.add(producto.getNombre() + " stock: " + producto.getStock() +
                        ", pedido. " + linea.getCantidad());
            }
        }
        if (!sinStock.isEmpty()) {
            throw new ConflictoException("No hay stock disponible de: " + String.join(", ", sinStock));
        }

        String direccion = direccionEnvio;
        if (direccionEnvio == null || direccionEnvio.isBlank()) {
            direccion = usuario.getDireccionEnvio();
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDate.now());
        pedido.setEstadoPedido(EstadoPedido.PENDIENTE);
        pedido.setDireccionEnvio(direccion);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineaCarrito linea : carrito) {
            Producto producto = linea.getProducto();
            BigDecimal subtotalLinea = producto.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad()));

            LineaPedido lineaPedido = new LineaPedido();
            lineaPedido.setPedido(pedido);
            lineaPedido.setProducto(producto);
            lineaPedido.setNombreProducto(producto.getNombre());
            lineaPedido.setPrecioUnitario(producto.getPrecio());
            lineaPedido.setCantidad(linea.getCantidad());
            lineaPedido.setSubtotal(subtotalLinea);
            pedido.getLineaPedido().add(lineaPedido);

            subtotal = subtotal.add(subtotalLinea);
            producto.setStock(producto.getStock() - linea.getCantidad());
            productoRepository.save(producto);
        }
        BigDecimal envio = carritoService.calcularCosteEnvio(subtotal);
        pedido.setSubtotal(subtotal);
        pedido.setGastosEnvio(envio);
        pedido.setTotal(subtotal.add(envio));

        // código provisional porque el definitivo necesita el ID, que se genera al guardar
        pedido.setCodigo("PROVISIONAL-" + java.util.UUID.randomUUID());
        pedido = pedidoRepository.save(pedido);
        pedido.setCodigo("PED-" + String.format("%05d", pedido.getId()));
        pedido = pedidoRepository.save(pedido);

        // vaciar el carrito
        carritoService.vaciarCarrito();

        return aDto(pedido);
    }
    public List<PedidoDTO> misPedidos(EstadoPedido estado) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        List<PedidoDTO> resultado = new ArrayList<>();
        for (Pedido pedido : pedidoRepository.findAll()) {
            if (pedido.getUsuario().getId().equals(usuario.getId()) &&
                    (estado == null || pedido.getEstadoPedido() == estado)) {
                resultado.add(aDto(pedido));
            }
        }
        return resultado;
    }

    public PedidoDTO detalleMio(Integer id) {
        return aDto(buscarDeUsuarioActual(id));
    }

    public PedidoDTO cancelarPedido(Integer id) {
        Pedido pedido = buscarDeUsuarioActual(id);
        cambiarEstado(pedido, EstadoPedido.CANCELADO);
        return aDto(pedido);
    }

    // para el admin
    public List<PedidoDTO> listarAdmin(EstadoPedido estado, LocalDate desde, LocalDate hasta, String email) {
        List<PedidoDTO> resultado = new ArrayList<>();
        for (Pedido pedido : pedidoRepository.findAll()) {
            if (estado != null && pedido.getEstadoPedido() != estado) continue;
            if (desde != null && pedido.getFecha().isBefore(desde)) continue;
            if (hasta != null && pedido.getFecha().isAfter(hasta)) continue;
            if (email != null && !email.isBlank() && !pedido.getUsuario().getEmail().equalsIgnoreCase(email)) continue;

            resultado.add(aDto(pedido));
        }
        return resultado;
    }
    public PedidoDTO detalleAdmin(Integer id) {
        return aDto(buscarPorId(id));
    }

    public PedidoDTO cambiarEstadoAdmin(Integer id, EstadoPedido estado) {
        if (estado == null) {
            throw new SolicitudInvalidaException("Debes de indicar el nuevo estado.");
        }
        Pedido pedido = buscarPorId(id);
        cambiarEstado(pedido, estado);
        return aDto(pedido);
    }

    private Pedido buscarPorId(Integer id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido " + id + " no encontrado."));

        return pedido;
    }

    private Pedido  buscarDeUsuarioActual(Integer id) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        Pedido pedido = buscarPorId(id);
        if (!pedido.getUsuario().getId().equals(usuario.getId())) {
            throw new RecursoNoEncontradoException("Pedido " + id + " no encontrado.");
        }
        return pedido;
    }

    // si se cancela se repone el stock
    private void cambiarEstado(Pedido pedido, EstadoPedido estado) {
        if (!pedido.getEstadoPedido().puedeCambiarA(estado)) {
            throw new ConflictoException("No se puede pasar de un pedido de " + pedido.getEstadoPedido() + " a " + estado);
        }
        if (estado == EstadoPedido.CANCELADO) {
            for (LineaPedido linea : pedido.getLineaPedido()) {
                Producto producto = linea.getProducto();
                producto.setStock(producto.getStock() + linea.getCantidad());
                productoRepository.save(producto);
            }
        }
        pedido.setEstadoPedido(estado);
        pedidoRepository.save(pedido);
    }

    private PedidoDTO aDto(Pedido pedido) {
        List<LineaPedidoDTO> linea = new ArrayList<>();
        for (LineaPedido lineaPedido : pedido.getLineaPedido()) {
            linea.add(new LineaPedidoDTO(
                    lineaPedido.getProducto().getId(),
                    lineaPedido.getCantidad(),
                    lineaPedido.getNombreProducto(),
                    lineaPedido.getPrecioUnitario(),
                    lineaPedido.getSubtotal()
            ));
        }
        return new PedidoDTO(pedido.getId(), pedido.getUsuario().getEmail(),
                pedido.getFecha(), pedido.getEstadoPedido(), pedido.getDireccionEnvio(), linea,
                pedido.getTotal(), pedido.getSubtotal(), pedido.getGastosEnvio());
    }

}
