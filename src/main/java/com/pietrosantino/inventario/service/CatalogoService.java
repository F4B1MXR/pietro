package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.ProductoRequest;
import com.pietrosantino.inventario.dto.VariacionRequest;
import com.pietrosantino.inventario.exception.*;
import com.pietrosantino.inventario.model.*;
import com.pietrosantino.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CU-01 (registrar producto) y CU-02 (registrar variación).
 * El stock inicial de toda variante es 0: solo se modifica mediante movimientos.
 */
@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoVariacionRepository variacionRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;

    @Transactional(rollbackFor = Exception.class)
    public Producto registrarProducto(ProductoRequest request) {
        String codigo = request.getCodigoProducto().trim();

        if (productoRepository.existsByCodigoProducto(codigo)) {
            throw new OperacionInvalidaException("Ya existe un producto con el código " + codigo);
        }
        Categoria categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Categoría no encontrada: " + request.getIdCategoria()));

        Producto producto = new Producto();
        producto.setCodigoProducto(codigo);
        producto.setModelo(request.getModelo().trim());
        producto.setCategoria(categoria);

        try {
            return productoRepository.save(producto);
        } catch (DataIntegrityViolationException e) { // carrera: otro usuario lo creó entre el exists y el insert
            throw new OperacionInvalidaException("Ya existe un producto con el código " + codigo);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductoVariacion registrarVariacion(Integer idProducto, VariacionRequest request) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + idProducto));

        String codigo = request.getCodigoVariacion().trim();
        String talla = request.getTalla().trim().toUpperCase();
        String color = request.getColor().trim();

        if (variacionRepository.existsByCodigoVariacion(codigo)) {
            throw new OperacionInvalidaException("Ya existe una variación con el código " + codigo);
        }
        if (variacionRepository.existsByProductoIdAndTallaIgnoreCaseAndColorIgnoreCase(idProducto, talla, color)) {
            throw new OperacionInvalidaException("El producto " + producto.getCodigoProducto()
                    + " ya tiene una variación talla " + talla + " color " + color);
        }

        ProductoVariacion variacion = new ProductoVariacion();
        variacion.setProducto(producto);
        variacion.setCodigoVariacion(codigo);
        variacion.setTalla(talla);
        variacion.setColor(color);
        variacion.setStockActual(0);
        variacion.setStockMinimo(request.getStockMinimo());

        try {
            return variacionRepository.save(variacion);
        } catch (DataIntegrityViolationException e) {
            throw new OperacionInvalidaException("La variación " + codigo + " ya existe");
        }
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> listarProductos() {
        return productoRepository.listarConCategoria();
    }

    @Transactional(readOnly = true)
    public Producto obtenerProductoConVariaciones(Integer idProducto) {
        return productoRepository.buscarConVariaciones(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + idProducto));
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminarProducto(Integer idProducto) {
        Producto producto = obtenerProductoConVariaciones(idProducto);
        if (detalleMovimientoRepository.existsByVariacion_Producto_Id(idProducto)) {
            throw new OperacionInvalidaException(
                    "No se puede eliminar el producto porque sus variaciones aparecen en movimientos.");
        }

        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new OperacionInvalidaException(
                    "No se pudo eliminar el producto porque tiene registros asociados.");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminarVariacion(Integer idProducto, Integer idVariacion) {
        Producto producto = obtenerProductoConVariaciones(idProducto);
        ProductoVariacion variacion = producto.getVariaciones().stream()
                .filter(v -> v.getId().equals(idVariacion))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La variación no pertenece al producto indicado."));

        if (detalleMovimientoRepository.existsByVariacion_Id(idVariacion)) {
            throw new OperacionInvalidaException(
                    "No se puede eliminar la variación porque aparece en movimientos.");
        }

        producto.getVariaciones().remove(variacion);
        try {
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new OperacionInvalidaException(
                    "No se pudo eliminar la variación porque tiene registros asociados.");
        }
    }
}
