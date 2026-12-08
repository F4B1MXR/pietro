package com.pietrosantino.inventario.security;

import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.model.enums.EstadoUsuario;
import com.pietrosantino.inventario.model.enums.Rol;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Usuario autenticado. Guarda el id para no depender del correo (que un administrador
 * puede cambiar) y evita consultas a la base de datos en cada petición.
 */
public class UsuarioPrincipal implements UserDetails, CredentialsContainer {

    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String nombre;
    private final String correo;
    private String contrasena;
    private final Rol rol;
    private final boolean activo;

    public UsuarioPrincipal(Usuario usuario) {
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.correo = usuario.getCorreo();
        this.contrasena = usuario.getContrasena();
        this.rol = usuario.getRol();
        this.activo = usuario.getEstado() == EstadoUsuario.ACTIVO;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public Rol getRol() { return rol; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override public String getPassword() { return contrasena; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isEnabled() { return activo; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }

    /** Spring Security borra el hash en memoria una vez autenticado. */
    @Override
    public void eraseCredentials() {
        this.contrasena = null;
    }
}
