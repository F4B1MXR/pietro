package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.Tienda;
import com.pietrosantino.inventario.model.enums.EstadoTienda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TiendaRepository extends JpaRepository<Tienda, Integer> {
    List<Tienda> findByEstado(EstadoTienda estado);
    List<Tienda> findAllByOrderByNombreAsc();
}
