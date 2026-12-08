package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.ProductoVariacion;
import com.pietrosantino.inventario.repository.ProductoVariacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CU-05, CU-06 y CU-08: consultas de existencias y alertas de reabastecimiento. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultaStockService {

    private final ProductoVariacionRepository variacionRepository;

    /** Filtros opcionales: texto vacío o en blanco equivale a no filtrar. */
    public List<ProductoVariacion> consultar(String modelo, String talla, String color) {
        return variacionRepository.buscarConFiltros(vacioANulo(modelo), vacioANulo(talla), vacioANulo(color));
    }

    public ProductoVariacion obtenerPorCodigo(String codigoVariacion) {
        return variacionRepository.findByCodigoVariacion(codigoVariacion.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la variación con código " + codigoVariacion));
    }

    public List<ProductoVariacion> listarStockBajo() {
        return variacionRepository.findStockBajo();
    }

    private String vacioANulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
