package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.security.UsuarioPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/**
 * Datos de sesión para la barra de navegación. Solo afectan lo que se MUESTRA:
 * el control de acceso real lo imponen las reglas de URL de SecurityConfig.
 */
@ControllerAdvice
public class AtributosGlobales {

    @ModelAttribute("usuarioNombre")
    public String usuarioNombre(Principal principal) {
        return (principal instanceof Authentication a && a.getPrincipal() instanceof UsuarioPrincipal up)
                ? up.getNombre() : null;
    }

    @ModelAttribute("esAdministrador")
    public boolean esAdministrador(Principal principal) {
        return principal instanceof Authentication a
                && a.getAuthorities().stream().anyMatch(g -> "ROLE_ADMINISTRADOR".equals(g.getAuthority()));
    }
}
