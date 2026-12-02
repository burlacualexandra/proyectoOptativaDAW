package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.LineaPedidoDTO;
import proyectoOptativa.tiendaCafe.dto.PedidoDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {
    // para guardar los datos en memoria sin bbdd
    private final Map<Integer, Pedido> pedidos = new HashMap<>();
    private int siguienteId = 1;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private UsuarioActualService usuarioActualService;

    public PedidoService(CarritoService carritoService, UsuarioActualService usuarioActualService) {
        this.carritoService = carritoService;
        this.usuarioActualService = usuarioActualService;
    }

    public PedidoDTO confirmarPedido(String direccionEnvio) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        List<LineaPedido> carrito = carritoService.obtenerLineas();

        if (carrito.isEmpty()){
            throw new SolicitudInvalidaException("El carrito está vacío.");
        }

        // comprobamos el stock
        List<String> sinStock = new ArrayList<>();
        for (LineaPedido linea : carrito) {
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
        pedido.setId(siguienteId++);
        pedido.setCodigo("PED-" + String.format("%05d", pedido.getId()));
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDate.now());
        pedido.setEstadoPedido(EstadoPedido.PENDIENTE);
        pedido.setDireccionEnvio(direccion);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineaPedido linea : carrito) {
            Producto producto = linea.getProducto();
            BigDecimal subtotalLinea = producto.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad()));

            pedido.getLineaPedido().add(new LineaPedido(producto, producto.getNombre(), producto.getPrecio(),
                    linea.getCantidad(), subtotalLinea));

            subtotal = subtotal.add(subtotalLinea);
            producto.setStock(producto.getStock() - linea.getCantidad());
        }
        BigDecimal envio = carritoService.calcularCosteEnvio(subtotal);
        pedido.setSubtotal(subtotal);
        pedido.setGastosEnvios(envio);
        pedido.setTotal(subtotal.add(envio));
        pedidos.put(pedido.getId(), pedido);

        // vaciar el carrito
        carritoService.vaciarCarrito();

        return aDto(pedido);
    }
    public List<PedidoDTO> misPedidos(EstadoPedido estado) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        List<PedidoDTO> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos.values()) {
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
        for (Pedido pedido : pedidos.values()) {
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
        Pedido pedido = pedidos.get(id);
        if (pedido == null) {
            throw new RecursoNoEncontradoException("Pedido " + id + " no encontrado.");
        }
        return pedido;
    }

    // en el caso de que el pedido sea de otro usuario repsondemos con 401 que es como si no existiese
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
            }
        }
        pedido.setEstadoPedido(estado);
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
                pedido.getTotal(), pedido.getSubtotal(), pedido.getGastosEnvios());
    }

}
