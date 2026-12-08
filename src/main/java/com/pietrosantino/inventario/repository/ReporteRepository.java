package com.pietrosantino.inventario.repository;

import com.pietrosantino.inventario.model.DetalleMovimiento;
import com.pietrosantino.inventario.model.ProductoVariacion;
import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Consultas con filtros opcionales. La condición se agrega al JPQL solo si el filtro existe,
 * así nunca se enlazan parámetros nulos. Los valores siempre viajan como parámetros
 * (nunca concatenados al texto de la consulta).
 */
@Repository
public class ReporteRepository {

    @PersistenceContext
    private EntityManager em;

    /** Líneas de movimiento en [desde, hastaExclusivo). Todas las uniones de fetch son a-uno. */
    public List<DetalleMovimiento> detallesEntre(LocalDateTime desde, LocalDateTime hastaExclusivo,
                                                 TipoMovimiento tipo, MotivoMovimiento motivo,
                                                 int maxResultados) {
        StringBuilder jpql = new StringBuilder("""
                SELECT d FROM DetalleMovimiento d
                JOIN FETCH d.movimiento m
                JOIN FETCH m.usuario
                LEFT JOIN FETCH m.tienda
                JOIN FETCH d.variacion v
                JOIN FETCH v.producto
                WHERE m.fechaHora >= :desde AND m.fechaHora < :hasta
                """);
        if (tipo != null)   jpql.append(" AND m.tipoMovimiento = :tipo\n");
        if (motivo != null) jpql.append(" AND m.motivo = :motivo\n");
        jpql.append(" ORDER BY m.fechaHora DESC, m.id DESC, d.id ASC");

        TypedQuery<DetalleMovimiento> q = em.createQuery(jpql.toString(), DetalleMovimiento.class);
        q.setParameter("desde", desde);
        q.setParameter("hasta", hastaExclusivo);
        if (tipo != null)   q.setParameter("tipo", tipo);
        if (motivo != null) q.setParameter("motivo", motivo);
        q.setMaxResults(maxResultados);
        return q.getResultList();
    }

    /** Existencias con categoría incluida; filtros null = no filtran. */
    public List<ProductoVariacion> existencias(String modelo, String talla, String color, boolean soloBajos) {
        StringBuilder jpql = new StringBuilder("""
                SELECT v FROM ProductoVariacion v
                JOIN FETCH v.producto p
                JOIN FETCH p.categoria
                WHERE v.id IS NOT NULL
                """);
        if (modelo != null) jpql.append(" AND LOWER(p.modelo) LIKE :modelo\n");
        if (talla != null)  jpql.append(" AND UPPER(v.talla) = :talla\n");
        if (color != null)  jpql.append(" AND LOWER(v.color) LIKE :color\n");
        if (soloBajos)      jpql.append(" AND v.stockActual <= v.stockMinimo\n");
        jpql.append(" ORDER BY p.modelo, v.talla, v.color");

        TypedQuery<ProductoVariacion> q = em.createQuery(jpql.toString(), ProductoVariacion.class);
        if (modelo != null) q.setParameter("modelo", "%" + modelo.toLowerCase(Locale.ROOT) + "%");
        if (talla != null)  q.setParameter("talla", talla.toUpperCase(Locale.ROOT));
        if (color != null)  q.setParameter("color", "%" + color.toLowerCase(Locale.ROOT) + "%");
        return q.getResultList();
    }
}
