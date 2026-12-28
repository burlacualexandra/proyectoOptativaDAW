package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.UsuarioDTO;
import proyectoOptativa.tiendaCafe.dto.VerUsuarioDTO;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Rol;
import proyectoOptativa.tiendaCafe.model.Usuario;
import proyectoOptativa.tiendaCafe.repositories.UsuarioRepository;

import java.time.LocalDate;
import java.util.*;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Usuario guardar(Usuario usuario) {
        usuario.setFechaAlta(LocalDate.now());
        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> buscarPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public boolean existePorEmail(String email) {
        return buscarPorEmail(email).isPresent();
    }
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public List<UsuarioDTO> listarDTO() {
        List<UsuarioDTO> resultado = new ArrayList<>();
        for (Usuario usuario : usuarioRepository.findAll()) {
            resultado.add(aUsuarioDTO(usuario));
        }
        return resultado;
    }
    public UsuarioDTO cambiarRol(Integer id, Rol rol) {
        if (rol == null) {
            throw new SolicitudInvalidaException("El rol es obligatorio");
        }
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("El usuario no se ha podido encontrar"));
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
        return aUsuarioDTO(usuario);
    }

    public VerUsuarioDTO actualizarPerfil(Integer id, VerUsuarioDTO verUsuarioDTO) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("El usuario no se ha encontrado"));
        usuario.setNombre(verUsuarioDTO.getNombre());
        usuario.setDireccionEnvio(verUsuarioDTO.getDireccionEnvio());
        usuarioRepository.save(usuario);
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
