package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    boolean existsByCodigoProducto(String codigoProducto);
    Optional<Producto> findByCodigoProducto(String codigoProducto);
    List<Producto> findByCategoriaId(Integer idCategoria);
    boolean existsByCategoria_Id(Integer idCategoria);

    @Query("SELECT p FROM Producto p JOIN FETCH p.categoria ORDER BY p.modelo")
    List<Producto> listarConCategoria();

    @Query("""
           SELECT DISTINCT p FROM Producto p
           JOIN FETCH p.categoria
           LEFT JOIN FETCH p.variaciones
           WHERE p.id = :id
           """)
    Optional<Producto> buscarConVariaciones(@Param("id") Integer id);
}
