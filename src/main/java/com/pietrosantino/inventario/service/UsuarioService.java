package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.CambioContrasenaForm;
import com.pietrosantino.inventario.dto.UsuarioForm;
import com.pietrosantino.inventario.exception.OperacionInvalidaException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.model.enums.EstadoUsuario;
import com.pietrosantino.inventario.model.enums.Rol;
import com.pietrosantino.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Gestión de usuarios (solo ADMINISTRADOR, salvo el cambio de contraseña propia).
 *
 * Reglas:
 *  - correo único (se guarda en minúsculas)
 *  - contraseña: 8-72 caracteres, con letra y número; se guarda con BCrypt
 *  - siempre debe quedar al menos un administrador activo
 *  - nadie puede desactivar su propia cuenta
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final Pattern POLITICA_CLAVE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    @Transactional(rollbackFor = Exception.class)
    public Usuario registrar(UsuarioForm form) {
        String correo = normalizarCorreo(form.getCorreo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new OperacionInvalidaException("Ya existe un usuario con el correo " + correo);
        }
        String clave = validarNuevaClave(form.getContrasena(), form.getConfirmarContrasena());

        Usuario usuario = new Usuario();
        usuario.setNombre(form.getNombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(exigirRol(form.getRol()));
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuario.setContrasena(passwordEncoder.encode(clave));

        try {
            return usuarioRepository.save(usuario);
        } catch (DataIntegrityViolationException e) {   // carrera con otro alta del mismo correo
            throw new OperacionInvalidaException("Ya existe un usuario con el correo " + correo);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Usuario actualizar(Integer id, UsuarioForm form) {
        Usuario usuario = obtener(id);
        String correo = normalizarCorreo(form.getCorreo());
        Rol nuevoRol = exigirRol(form.getRol());

        if (usuarioRepository.existsByCorreoAndIdNot(correo, id)) {
            throw new OperacionInvalidaException("Ya existe otro usuario con el correo " + correo);
        }
        validarQueQuedeAdministrador(usuario, nuevoRol, usuario.getEstado());

        usuario.setNombre(form.getNombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(nuevoRol);

        if (hayTexto(form.getContrasena())) {
            String clave = validarNuevaClave(form.getContrasena(), form.getConfirmarContrasena());
            usuario.setContrasena(passwordEncoder.encode(clave));
        }
        try {
            return usuarioRepository.save(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new OperacionInvalidaException("Ya existe otro usuario con el correo " + correo);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Usuario cambiarEstado(Integer id, boolean activar, Integer idActor) {
        Usuario usuario = obtener(id);
        EstadoUsuario nuevo = activar ? EstadoUsuario.ACTIVO : EstadoUsuario.INACTIVO;

        if (!activar && usuario.getId().equals(idActor)) {
            throw new OperacionInvalidaException("No puede desactivar su propia cuenta");
        }
        validarQueQuedeAdministrador(usuario, usuario.getRol(), nuevo);

        usuario.setEstado(nuevo);
        return usuarioRepository.save(usuario);
    }

    /** Cambio de contraseña por el propio usuario (cualquier rol). */
    @Transactional(rollbackFor = Exception.class)
    public void cambiarContrasenaPropia(Integer idUsuario, CambioContrasenaForm form) {
        Usuario usuario = obtener(idUsuario);

        if (!passwordEncoder.matches(form.getContrasenaActual(), usuario.getContrasena())) {
            throw new OperacionInvalidaException("La contraseña actual es incorrecta");
        }
        String nueva = validarNuevaClave(form.getNuevaContrasena(), form.getConfirmarContrasena());
        if (passwordEncoder.matches(nueva, usuario.getContrasena())) {
            throw new OperacionInvalidaException("La nueva contraseña debe ser distinta de la actual");
        }
        usuario.setContrasena(passwordEncoder.encode(nueva));
        usuarioRepository.save(usuario);
    }

    // ------------------------------------------------------------------

    private void validarQueQuedeAdministrador(Usuario usuario, Rol nuevoRol, EstadoUsuario nuevoEstado) {
        boolean eraAdminActivo = usuario.getRol() == Rol.ADMINISTRADOR
                && usuario.getEstado() == EstadoUsuario.ACTIVO;
        boolean seguiraSiendo = nuevoRol == Rol.ADMINISTRADOR && nuevoEstado == EstadoUsuario.ACTIVO;

        if (eraAdminActivo && !seguiraSiendo
                && usuarioRepository.countByRolAndEstado(Rol.ADMINISTRADOR, EstadoUsuario.ACTIVO) <= 1) {
            throw new OperacionInvalidaException("Debe existir al menos un administrador activo");
        }
    }

    private String validarNuevaClave(String clave, String confirmacion) {
        if (!hayTexto(clave)) {
            throw new OperacionInvalidaException("La contraseña es obligatoria");
        }
        if (!clave.equals(confirmacion)) {
            throw new OperacionInvalidaException("Las contraseñas no coinciden");
        }
        // BCrypt solo considera los primeros 72 BYTES; se rechaza lo que los exceda
        if (!POLITICA_CLAVE.matcher(clave).matches() || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new OperacionInvalidaException(
                    "La contraseña debe tener entre 8 y 72 caracteres, con al menos una letra y un número");
        }
        return clave;
    }

    private Rol exigirRol(Rol rol) {
        if (rol == null) throw new OperacionInvalidaException("El rol es obligatorio");
        return rol;
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private boolean hayTexto(String s) {
        return s != null && !s.isBlank();
    }
}
