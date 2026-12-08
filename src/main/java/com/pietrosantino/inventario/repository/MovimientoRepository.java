package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.Movimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {

    boolean existsByTienda_Id(Integer idTienda);
    List<Movimiento> findByTipoMovimientoOrderByFechaHoraDesc(TipoMovimiento tipo);
    List<Movimiento> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime desde, LocalDateTime hasta);

    @Query("""
           SELECT m FROM Movimiento m
           JOIN FETCH m.usuario LEFT JOIN FETCH m.tienda
           ORDER BY m.fechaHora DESC
           """)
    List<Movimiento> listarRecientes(Pageable limite);

    @Query("""
           SELECT m FROM Movimiento m
           JOIN FETCH m.usuario LEFT JOIN FETCH m.tienda
           WHERE m.tipoMovimiento = :tipo
           ORDER BY m.fechaHora DESC
           """)
    List<Movimiento> listarRecientesPorTipo(@Param("tipo") TipoMovimiento tipo, Pageable limite);

    @Query("""
           SELECT DISTINCT m FROM Movimiento m
           JOIN FETCH m.usuario LEFT JOIN FETCH m.tienda
           LEFT JOIN FETCH m.detalles d
           LEFT JOIN FETCH d.variacion v
           LEFT JOIN FETCH v.producto
           WHERE m.id = :id
           """)
    Optional<Movimiento> buscarDetalle(@Param("id") Integer id);
}
