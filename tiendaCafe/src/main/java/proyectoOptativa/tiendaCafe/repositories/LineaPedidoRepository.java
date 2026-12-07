package proyectoOptativa.tiendaCafe.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import proyectoOptativa.tiendaCafe.model.LineaPedido;
@Repository
public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Integer> {
}
