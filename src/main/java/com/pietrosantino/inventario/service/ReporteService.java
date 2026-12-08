package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.*;
import com.pietrosantino.inventario.exception.OperacionInvalidaException;
import com.pietrosantino.inventario.model.DetalleMovimiento;
import com.pietrosantino.inventario.model.Movimiento;
import com.pietrosantino.inventario.model.ProductoVariacion;
import com.pietrosantino.inventario.model.enums.MotivoMovimiento;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import com.pietrosantino.inventario.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reportes del administrador. Solo lectura: nunca modifica el inventario. */
@Service
@RequiredArgsConstructor
public class ReporteService {

    /** Rango máximo de fechas y tope de líneas, para proteger la memoria del servidor. */
    public static final int MAX_DIAS = 366;
    public static final int MAX_LINEAS = 10_000;

    private final ReporteRepository reporteRepository;

    @Transactional(readOnly = true)
    public ReporteMovimientos movimientos(LocalDate desde, LocalDate hasta,
                                          TipoMovimiento tipo, MotivoMovimiento motivo) {
        if (desde == null || hasta == null) {
            throw new OperacionInvalidaException("Indique la fecha inicial y la fecha final");
        }
        if (desde.isAfter(hasta)) {
            throw new OperacionInvalidaException("La fecha inicial no puede ser posterior a la final");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) + 1 > MAX_DIAS) {
            throw new OperacionInvalidaException("El rango no puede superar " + MAX_DIAS + " días");
        }

        // "hasta" es inclusivo: se consulta hasta el inicio del día siguiente (exclusivo)
        List<DetalleMovimiento> detalles = reporteRepository.detallesEntre(
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), tipo, motivo, MAX_LINEAS + 1);

        if (detalles.size() > MAX_LINEAS) {
            throw new OperacionInvalidaException("El reporte supera las " + MAX_LINEAS
                    + " líneas. Acote el rango de fechas o aplique filtros.");
        }

        List<FilaMovimiento> filas = new ArrayList<>(detalles.size());
        Set<Integer> idsMovimiento = new HashSet<>();
        long entradas = 0;
        long salidas = 0;

        for (DetalleMovimiento d : detalles) {
            Movimiento m = d.getMovimiento();
            ProductoVariacion v = d.getVariacion();
            idsMovimiento.add(m.getId());

            if (m.getTipoMovimiento() == TipoMovimiento.ENTRADA) {
                entradas += d.getCantidad();
            } else {
                salidas += d.getCantidad();
            }
            filas.add(FilaMovimiento.builder()
                    .idMovimiento(m.getId())
                    .fechaHora(m.getFechaHora())
                    .tipo(m.getTipoMovimiento())
                    .motivo(m.getMotivo())
                    .usuario(m.getUsuario().getNombre())
                    .tienda(m.getTienda() != null ? m.getTienda().getNombre() : null)
                    .observaciones(m.getObservaciones())
                    .codigoVariacion(v.getCodigoVariacion())
                    .modelo(v.getProducto().getModelo())
                    .talla(v.getTalla())
                    .color(v.getColor())
                    .cantidad(d.getCantidad())
                    .build());
        }

        return ReporteMovimientos.builder()
                .desde(desde).hasta(hasta).tipo(tipo).motivo(motivo)
                .filas(filas)
                .totalMovimientos(idsMovimiento.size())
                .unidadesEntrada(entradas)
                .unidadesSalida(salidas)
                .variacionNeta(entradas - salidas)
                .build();
    }

    @Transactional(readOnly = true)
    public ReporteExistencias existencias(String modelo, String talla, String color, boolean soloBajos) {
        String m = vacioANulo(modelo);
        String t = vacioANulo(talla);
        String c = vacioANulo(color);

        List<ProductoVariacion> variaciones = reporteRepository.existencias(m, t, c, soloBajos);

        List<FilaExistencia> filas = new ArrayList<>(variaciones.size());
        long unidades = 0;
        int enAlerta = 0;

        for (ProductoVariacion v : variaciones) {
            unidades += v.getStockActual();
            if (v.isStockBajo()) enAlerta++;
            filas.add(FilaExistencia.builder()
                    .codigoVariacion(v.getCodigoVariacion())
                    .codigoProducto(v.getProducto().getCodigoProducto())
                    .modelo(v.getProducto().getModelo())
                    .categoria(v.getProducto().getCategoria().getNombreCategoria())
                    .talla(v.getTalla())
                    .color(v.getColor())
                    .stockActual(v.getStockActual())
                    .stockMinimo(v.getStockMinimo())
                    .stockBajo(v.isStockBajo())
                    .build());
        }

        return ReporteExistencias.builder()
                .modelo(m).talla(t).color(c).soloBajos(soloBajos)
                .filas(filas)
                .totalVariaciones(filas.size())
                .totalUnidades(unidades)
                .variacionesEnAlerta(enAlerta)
                .build();
    }

    private String vacioANulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
