package proyectoOptativa.tiendaCafe.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import proyectoOptativa.tiendaCafe.model.EstadoPedido;
import proyectoOptativa.tiendaCafe.model.Pedido;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuarioIdOrderByFechaDesc(Integer usuarioId);

    List<Pedido> findByUsuarioIdAndEstadoPedidoOrderByFechaDesc(Integer usuarioId, EstadoPedido estadoPedido);

    Optional<Pedido> findByIdAndUsuarioId(Integer id, Integer usuarioId);

    @Query("""
        SELECT p FROM Pedido p
        WHERE (:estado IS NULL OR p.estadoPedido = :estado)
        AND (:desde IS NULL OR p.fecha >= :desde)
        AND (:hasta IS NULL OR p.fecha <= :hasta)
        AND (:email IS NULL OR LOWER(p.usuario.email) = LOWER(:email))
        ORDER BY p.fecha DESC
        """)
    List<Pedido> buscarPedidosAdmin(
            @Param("estado") EstadoPedido estado,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("email") String email
    );

}
