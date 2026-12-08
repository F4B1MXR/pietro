package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.ProductoVariacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoVariacionRepository extends JpaRepository<ProductoVariacion, Integer> {

    boolean existsByCodigoVariacion(String codigoVariacion);

    boolean existsByProductoIdAndTallaIgnoreCaseAndColorIgnoreCase(Integer idProducto, String talla, String color);

    Optional<ProductoVariacion> findByCodigoVariacion(String codigoVariacion);

    /**
     * Bloqueo pesimista (SELECT ... FOR UPDATE). Se usa en los movimientos para que
     * dos salidas simultáneas no lean el mismo stock y lo dejen en negativo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM ProductoVariacion v WHERE v.codigoVariacion = :codigo")
    Optional<ProductoVariacion> findByCodigoVariacionForUpdate(@Param("codigo") String codigo);

    /** CU-08: alertas de reabastecimiento. */
    @Query("""
           SELECT v FROM ProductoVariacion v JOIN FETCH v.producto
           WHERE v.stockActual <= v.stockMinimo
           ORDER BY (v.stockMinimo - v.stockActual) DESC
           """)
    List<ProductoVariacion> findStockBajo();

    /** CU-05/CU-06: consulta con filtros opcionales (null = no filtra). */
    @Query("""
           SELECT v FROM ProductoVariacion v JOIN FETCH v.producto p
           WHERE (:modelo IS NULL OR LOWER(p.modelo) LIKE LOWER(CONCAT('%', :modelo, '%')))
             AND (:talla  IS NULL OR UPPER(v.talla) = UPPER(:talla))
             AND (:color  IS NULL OR LOWER(v.color) LIKE LOWER(CONCAT('%', :color, '%')))
           ORDER BY p.modelo, v.talla, v.color
           """)
    List<ProductoVariacion> buscarConFiltros(@Param("modelo") String modelo,
                                             @Param("talla") String talla,
                                             @Param("color") String color);
}
