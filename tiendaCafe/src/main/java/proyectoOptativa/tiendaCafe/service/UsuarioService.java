package proyectoOptativa.tiendaCafe.service;

import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.UsuarioDTO;
import proyectoOptativa.tiendaCafe.dto.VerUsuarioDTO;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Rol;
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

    public List<UsuarioDTO> listarDTO() {
        List<UsuarioDTO> resultado = new ArrayList<>();
        for (Usuario usuario : usuarios.values()) {
            resultado.add(aUsuarioDTO(usuario));
        }
        return resultado;
    }
    public UsuarioDTO cambiarRol(Integer id, Rol rol) {
        if (rol == null) {
            throw new SolicitudInvalidaException("El rol es obligatorio");
        }
        Usuario usuario = usuarios.get(id);
        if (usuario == null) {
            throw new RecursoNoEncontradoException("El usuario no se ha encontrado");
        }
        usuario.setRol(rol);
        return aUsuarioDTO(usuario);
    }

    public VerUsuarioDTO actualizarPerfil(Integer id, VerUsuarioDTO verUsuarioDTO) {
        Usuario usuario = usuarios.get(id);
        if (usuario == null) {
            throw new RecursoNoEncontradoException("El usuario no se ha encontrado");
        }
        usuario.setNombre(verUsuarioDTO.getNombre());
        usuario.setDireccionEnvio(verUsuarioDTO.getDireccionEnvio());
        return aVerUsuarioDTO(usuario);
    }

    public UsuarioDTO aUsuarioDTO(Usuario usuario) {
        return new UsuarioDTO(usuario.getId(), usuario.getUid(), usuario.getNombre(),
                usuario.getRol(), usuario.getFechaAlta());
    }
    public VerUsuarioDTO aVerUsuarioDTO(Usuario usuario) {
        VerUsuarioDTO verUsuarioDTO = new VerUsuarioDTO(usuario.getEmail(), usuario.getNombre(),
                usuario.getDireccionEnvio(), usuario.getFechaAlta());
        verUsuarioDTO.setRol(usuario.getRol());
        return verUsuarioDTO;
    }
}
