package proyectoOptativa.tiendaCafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import proyectoOptativa.tiendaCafe.dto.UsuarioDTO;
import proyectoOptativa.tiendaCafe.dto.VerUsuarioDTO;
import proyectoOptativa.tiendaCafe.model.Usuario;
import proyectoOptativa.tiendaCafe.service.UsuarioActualService;
import proyectoOptativa.tiendaCafe.service.UsuarioService;

import java.util.List;

@RestController
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioActualService usuarioActualService;

    @GetMapping("/api/usuarios/me")
    public VerUsuarioDTO verPerfil() {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        return usuarioService.aVerUsuarioDTO(usuario);
    }
    @PutMapping("/api/usuarios/me")
    public VerUsuarioDTO actualizarPerfil(@RequestBody VerUsuarioDTO verUsuarioDTO) {
        Usuario usuario = usuarioActualService.obtenerUsuarioActual();
        return usuarioService.actualizarPerfil(usuario.getId(), verUsuarioDTO);
    }
    @GetMapping("/api/admin/usuarios")
    public List<UsuarioDTO> listarUsuarios() {
        return usuarioService.listarDTO();
    }
    @PutMapping("/api/admin/usuarios/{id}/rol")
    public UsuarioDTO cambiarRol(@PathVariable("id") Integer id, @RequestBody UsuarioDTO usuarioDTO) {
        return usuarioService.cambiarRol(id, usuarioDTO.getRol());
    }
}
