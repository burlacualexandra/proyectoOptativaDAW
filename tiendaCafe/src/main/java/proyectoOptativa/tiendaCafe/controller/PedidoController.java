package proyectoOptativa.tiendaCafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import proyectoOptativa.tiendaCafe.dto.ConfirmarPedidoDTO;
import proyectoOptativa.tiendaCafe.dto.EstadoPedidoDTO;
import proyectoOptativa.tiendaCafe.dto.PedidoDTO;
import proyectoOptativa.tiendaCafe.model.EstadoPedido;
import proyectoOptativa.tiendaCafe.service.PedidoService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoDTO> confirmarPedido(@RequestBody(required = false) ConfirmarPedidoDTO pedidoDTO) {
        String direccion = (pedidoDTO == null) ? null : pedidoDTO.getDireccionEnvio();
        PedidoDTO pedido = pedidoService.confirmarPedido(direccion);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @GetMapping("/pedidos")
    public List<PedidoDTO> misPedidos(@RequestParam(required = false) EstadoPedido estado) {
        return pedidoService.misPedidos(estado);
    }

    @GetMapping("/pedidos/{id}")
    public PedidoDTO detalle(@PathVariable Integer id) {
        return pedidoService.detalleMio(id);
    }

    @PutMapping("/pedidos/{id}/cancelar")
    public PedidoDTO cancelarPedido(@PathVariable Integer id) {
        return pedidoService.cancelarPedido(id);
    }

    // para el admin
    @GetMapping("/admin/pedidos")
    public List<PedidoDTO> listarAdmin(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String email) {
        return pedidoService.listarAdmin(estado, desde, hasta, email);
    }

    @GetMapping("/admin/pedidos/{id}")
    public PedidoDTO detalleAdmin(@PathVariable Integer id) {
        return pedidoService.detalleAdmin(id);
    }

    @PutMapping("/admin/pedidos/{id}/estado")
    public PedidoDTO cambiarEstado(@PathVariable Integer id, @RequestBody EstadoPedidoDTO estado) {
        return pedidoService.cambiarEstadoAdmin(id, estado.getEstado());
    }
}
