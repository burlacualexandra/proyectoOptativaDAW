package proyectoOptativa.tiendaCafe.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import proyectoOptativa.tiendaCafe.model.LineaCarrito;

@Repository
public interface LineaCarritoRepository extends JpaRepository<LineaCarrito, Integer> {

}
