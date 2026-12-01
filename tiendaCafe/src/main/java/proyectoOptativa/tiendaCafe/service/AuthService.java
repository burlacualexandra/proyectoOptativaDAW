package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.AuthResponseDTO;
import proyectoOptativa.tiendaCafe.dto.LoginDTO;
import proyectoOptativa.tiendaCafe.dto.RegistroDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.NoAutenticadoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Rol;
import proyectoOptativa.tiendaCafe.model.Usuario;
import proyectoOptativa.tiendaCafe.security.JwtService;

@Service
public class AuthService {
    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    // para que pueda encontrar en el properties del proyecto
    @Value("${tienda.admins}")
    private String[] admins;

    public AuthService(UsuarioService usuarioService, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }
    public AuthResponseDTO registrar(RegistroDTO registroDTO) {
        if(registroDTO.getPassword() == null || registroDTO.getPassword().isBlank()) {
            throw new SolicitudInvalidaException("La contraseña es obligatoria");
        }
        if (usuarioService.existePorEmail(registroDTO.getEmail())) {
            throw new ConflictoException("El email ya existe");
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(registroDTO.getEmail());
        usuario.setNombre(registroDTO.getNombre());
        usuario.setDireccionEnvio(registroDTO.getDireccionEnvio());
        usuario.setPassword(passwordEncoder.encode(registroDTO.getPassword()));
        usuario.setRol(esAdmin(registroDTO.getEmail()) ? Rol.ADMIN : Rol.CLIENTE);

        usuarioService.guardar(usuario);

        String token = jwtService.generarToken(usuario.getEmail(), usuario.getRol().name());
        return new AuthResponseDTO(token, usuario.getRol());
    }

    public AuthResponseDTO login(LoginDTO loginDTO) {
        Usuario usuario = usuarioService.buscarPorEmail(loginDTO.getEmail())
                .orElseThrow(() -> new NoAutenticadoException("Credenciales incorrectas"));
        if (!passwordEncoder.matches(loginDTO.getPassword(), usuario.getPassword())) {
            throw new NoAutenticadoException("Credenciales incorrectas");
        }

        String token = jwtService.generarToken(usuario.getEmail(), usuario.getRol().name());
        return new AuthResponseDTO(token, usuario.getRol());
    }

    private boolean esAdmin(String email) {
        for (String admin : admins) {
            if (admin.trim().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}
