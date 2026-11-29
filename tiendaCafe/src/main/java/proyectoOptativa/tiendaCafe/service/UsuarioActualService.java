package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.exception.NoAutenticadoException;
import proyectoOptativa.tiendaCafe.model.Usuario;

@Service
public class UsuarioActualService {

    @Autowired
    private UsuarioService usuarioService;

    public Usuario obtenerUsuarioActual(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new NoAutenticadoException("No autenticado");
        }
        String email = authentication.getName();
        return usuarioService.buscarPorEmail(email).orElseThrow(() -> new NoAutenticadoException("Usuario no encontrado"));
    }
}
