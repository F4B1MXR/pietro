package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.model.enums.EstadoUsuario;
import com.pietrosantino.inventario.model.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, Integer id);
    long countByRolAndEstado(Rol rol, EstadoUsuario estado);
    List<Usuario> findAllByOrderByNombreAsc();
}
