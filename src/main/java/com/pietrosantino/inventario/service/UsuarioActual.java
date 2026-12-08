package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.repository.UsuarioRepository;
import com.pietrosantino.inventario.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * Resuelve el usuario autenticado. El identificador de los movimientos NUNCA viene del
 * formulario: se toma de la sesión. Se usa el id (no el correo) para que seguir funcionando
 * aunque un administrador cambie el correo de alguien con la sesión abierta.
 */
@Component
@RequiredArgsConstructor
public class UsuarioActual {

    private final UsuarioRepository usuarioRepository;

    public Integer idDe(Principal principal) {
        if (principal instanceof Authentication auth && auth.getPrincipal() instanceof UsuarioPrincipal d) {
            return d.getId();
        }
        return de(principal).getId();
    }

    public Usuario de(Principal principal) {
        if (principal == null) {
            throw new RecursoNoEncontradoException("No hay un usuario autenticado");
        }
        if (principal instanceof Authentication auth && auth.getPrincipal() instanceof UsuarioPrincipal d) {
            return usuarioRepository.findById(d.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + d.getId()));
        }
        return usuarioRepository.findByCorreo(principal.getName())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + principal.getName()));
    }
}
