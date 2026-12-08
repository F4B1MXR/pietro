package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.DetalleMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Integer> {
    List<DetalleMovimiento> findByVariacionIdOrderByMovimientoFechaHoraDesc(Integer idVariacion);
    boolean existsByVariacion_Id(Integer idVariacion);
    boolean existsByVariacion_Producto_Id(Integer idProducto);
}
