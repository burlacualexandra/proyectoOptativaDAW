package proyectoOptativa.tiendaCafe.service;

import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.model.Usuario;

import java.time.LocalDate;
import java.util.*;

@Service
public class UsuarioService {
    private final Map<Integer, Usuario> usuarios = new HashMap<>();
    private int siguienteId = 1;

    public Usuario guardar(Usuario usuario) {
        usuario.setId(siguienteId++);
        usuario.setFechaAlta(LocalDate.now());
        usuarios.put(usuario.getId(), usuario);
        return usuario;
    }
    public Optional<Usuario> buscarPorId(Integer id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarios.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existePorEmail(String email) {
        return buscarPorEmail(email).isPresent();
    }
    public List<Usuario> listar() {
        return new ArrayList<>(usuarios.values());
    }
}
