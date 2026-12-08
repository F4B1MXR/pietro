package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.ProductoRequest;
import com.pietrosantino.inventario.dto.VariacionRequest;
import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Producto;
import com.pietrosantino.inventario.model.ProductoVariacion;
import com.pietrosantino.inventario.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** CU-01 / CU-02: catálogo de productos base y sus variaciones (talla/color). */
@Controller
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final CatalogoService catalogoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("productos", catalogoService.listarProductos());
        return "productos/lista";
    }

    // ---------------- Producto base ----------------

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("productoForm", new ProductoRequest());
        return mostrarFormulario(model);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("productoForm") ProductoRequest form,
                            BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Producto producto = catalogoService.registrarProducto(form);
                flash.addFlashAttribute("exito", "Producto " + producto.getCodigoProducto()
                        + " registrado. Ahora agregue sus variaciones (talla y color).");
                return "redirect:/productos/" + producto.getId();
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormulario(model);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            catalogoService.eliminarProducto(id);
            flash.addFlashAttribute("exito", "Producto eliminado correctamente.");
        } catch (InventarioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    // ---------------- Detalle y variaciones ----------------

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", catalogoService.obtenerProductoConVariaciones(id));
        model.addAttribute("variacionForm", new VariacionRequest());
        return "productos/detalle";
    }

    @PostMapping("/{id}/variaciones/{idVariacion}/eliminar")
    public String eliminarVariacion(@PathVariable Integer id, @PathVariable Integer idVariacion,
                                    RedirectAttributes flash) {
        try {
            catalogoService.eliminarVariacion(id, idVariacion);
            flash.addFlashAttribute("exito", "Variación eliminada correctamente.");
        } catch (InventarioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos/" + id;
    }

    @PostMapping("/{id}/variaciones")
    public String registrarVariacion(@PathVariable Integer id,
                                     @Valid @ModelAttribute("variacionForm") VariacionRequest form,
                                     BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                ProductoVariacion variacion = catalogoService.registrarVariacion(id, form);
                flash.addFlashAttribute("exito", "Variación " + variacion.getCodigoVariacion()
                        + " registrada con stock inicial 0. Registre una entrada para cargar existencias.");
                return "redirect:/productos/" + id;
            } catch (RecursoNoEncontradoException e) {
                throw e;                                   // producto inexistente -> página 404
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("producto", catalogoService.obtenerProductoConVariaciones(id));
        return "productos/detalle";
    }

    private String mostrarFormulario(Model model) {
        model.addAttribute("categorias", catalogoService.listarCategorias());
        return "productos/formulario";
    }
}
