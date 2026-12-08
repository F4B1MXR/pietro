package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.CategoriaForm;
import com.pietrosantino.inventario.dto.TiendaForm;
import com.pietrosantino.inventario.exception.OperacionInvalidaException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Categoria;
import com.pietrosantino.inventario.model.Tienda;
import com.pietrosantino.inventario.repository.CategoriaRepository;
import com.pietrosantino.inventario.repository.MovimientoRepository;
import com.pietrosantino.inventario.repository.ProductoRepository;
import com.pietrosantino.inventario.repository.TiendaRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdministracionCatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final TiendaRepository tiendaRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreCategoriaAsc();
    }

    @Transactional(readOnly = true)
    public Categoria obtenerCategoria(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }

    @Transactional
    public Categoria guardarCategoria(CategoriaForm form) {
        Categoria categoria = new Categoria();
        aplicar(categoria, form);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizarCategoria(Integer id, CategoriaForm form) {
        Categoria categoria = obtenerCategoria(id);
        aplicar(categoria, form);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void eliminarCategoria(Integer id) {
        Categoria categoria = obtenerCategoria(id);
        if (productoRepository.existsByCategoria_Id(id)) {
            throw new OperacionInvalidaException(
                    "No se puede eliminar la categoría porque tiene productos asociados. Edite esos productos primero.");
        }
        eliminarProtegido(() -> categoriaRepository.delete(categoria),
                "No se pudo eliminar la categoría porque tiene registros asociados.");
    }

    @Transactional(readOnly = true)
    public List<Tienda> listarTiendas() {
        return tiendaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Tienda obtenerTienda(Integer id) {
        return tiendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tienda no encontrada: " + id));
    }

    @Transactional
    public Tienda guardarTienda(TiendaForm form) {
        Tienda tienda = new Tienda();
        aplicar(tienda, form);
        return tiendaRepository.save(tienda);
    }

    @Transactional
    public Tienda actualizarTienda(Integer id, TiendaForm form) {
        Tienda tienda = obtenerTienda(id);
        aplicar(tienda, form);
        return tiendaRepository.save(tienda);
    }

    @Transactional
    public void eliminarTienda(Integer id) {
        Tienda tienda = obtenerTienda(id);
        if (movimientoRepository.existsByTienda_Id(id)) {
            throw new OperacionInvalidaException(
                    "No se puede eliminar la tienda porque aparece en movimientos. Puede cambiar su estado a Cerrada.");
        }
        eliminarProtegido(() -> tiendaRepository.delete(tienda),
                "No se pudo eliminar la tienda porque tiene registros asociados.");
    }

    private void aplicar(Categoria categoria, CategoriaForm form) {
        categoria.setNombreCategoria(form.getNombreCategoria().trim());
        categoria.setDescripcion(limpiarOpcional(form.getDescripcion()));
    }

    private void aplicar(Tienda tienda, TiendaForm form) {
        tienda.setNombre(form.getNombre().trim());
        tienda.setUbicacion(limpiarOpcional(form.getUbicacion()));
        tienda.setEstado(form.getEstado());
    }

    private String limpiarOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private void eliminarProtegido(Runnable eliminacion, String mensaje) {
        try {
            eliminacion.run();
            entityManager.flush();
        } catch (DataIntegrityViolationException e) {
            throw new OperacionInvalidaException(mensaje);
        }
    }
}
