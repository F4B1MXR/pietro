package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.CategoriaForm;
import com.pietrosantino.inventario.dto.TiendaForm;
import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Categoria;
import com.pietrosantino.inventario.model.Tienda;
import com.pietrosantino.inventario.model.enums.EstadoTienda;
import com.pietrosantino.inventario.service.AdministracionCatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdministracionCatalogoController {

    private final AdministracionCatalogoService administracionCatalogoService;

    @GetMapping("/categorias")
    public String listarCategorias(Model model) {
        model.addAttribute("categorias", administracionCatalogoService.listarCategorias());
        return "administracion/categorias";
    }

    @GetMapping("/categorias/nueva")
    public String nuevaCategoria(Model model) {
        return mostrarFormularioCategoria(model, new CategoriaForm(), true, null);
    }

    @PostMapping("/categorias")
    public String crearCategoria(@Valid @ModelAttribute("categoriaForm") CategoriaForm form,
                                 BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Categoria categoria = administracionCatalogoService.guardarCategoria(form);
                flash.addFlashAttribute("exito", "Categoría " + categoria.getNombreCategoria() + " creada.");
                return "redirect:/categorias";
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormularioCategoria(model, form, true, null);
    }

    @GetMapping("/categorias/{id}/editar")
    public String editarCategoria(@PathVariable Integer id, Model model) {
        Categoria categoria = administracionCatalogoService.obtenerCategoria(id);
        CategoriaForm form = new CategoriaForm();
        form.setNombreCategoria(categoria.getNombreCategoria());
        form.setDescripcion(categoria.getDescripcion());
        return mostrarFormularioCategoria(model, form, false, id);
    }

    @PostMapping("/categorias/{id}")
    public String actualizarCategoria(@PathVariable Integer id,
                                      @Valid @ModelAttribute("categoriaForm") CategoriaForm form,
                                      BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Categoria categoria = administracionCatalogoService.actualizarCategoria(id, form);
                flash.addFlashAttribute("exito", "Categoría " + categoria.getNombreCategoria() + " actualizada.");
                return "redirect:/categorias";
            } catch (RecursoNoEncontradoException e) {
                throw e;
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormularioCategoria(model, form, false, id);
    }

    @PostMapping("/categorias/{id}/eliminar")
    public String eliminarCategoria(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            administracionCatalogoService.eliminarCategoria(id);
            flash.addFlashAttribute("exito", "Categoría eliminada.");
        } catch (InventarioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }

    @GetMapping("/tiendas")
    public String listarTiendas(Model model) {
        model.addAttribute("tiendas", administracionCatalogoService.listarTiendas());
        return "administracion/tiendas";
    }

    @GetMapping("/tiendas/nueva")
    public String nuevaTienda(Model model) {
        return mostrarFormularioTienda(model, new TiendaForm(), true, null);
    }

    @PostMapping("/tiendas")
    public String crearTienda(@Valid @ModelAttribute("tiendaForm") TiendaForm form,
                              BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Tienda tienda = administracionCatalogoService.guardarTienda(form);
                flash.addFlashAttribute("exito", "Tienda " + tienda.getNombre() + " creada.");
                return "redirect:/tiendas";
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormularioTienda(model, form, true, null);
    }

    @GetMapping("/tiendas/{id}/editar")
    public String editarTienda(@PathVariable Integer id, Model model) {
        Tienda tienda = administracionCatalogoService.obtenerTienda(id);
        TiendaForm form = new TiendaForm();
        form.setNombre(tienda.getNombre());
        form.setUbicacion(tienda.getUbicacion());
        form.setEstado(tienda.getEstado());
        return mostrarFormularioTienda(model, form, false, id);
    }

    @PostMapping("/tiendas/{id}")
    public String actualizarTienda(@PathVariable Integer id,
                                   @Valid @ModelAttribute("tiendaForm") TiendaForm form,
                                   BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Tienda tienda = administracionCatalogoService.actualizarTienda(id, form);
                flash.addFlashAttribute("exito", "Tienda " + tienda.getNombre() + " actualizada.");
                return "redirect:/tiendas";
            } catch (RecursoNoEncontradoException e) {
                throw e;
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormularioTienda(model, form, false, id);
    }

    @PostMapping("/tiendas/{id}/eliminar")
    public String eliminarTienda(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            administracionCatalogoService.eliminarTienda(id);
            flash.addFlashAttribute("exito", "Tienda eliminada.");
        } catch (InventarioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tiendas";
    }

    private String mostrarFormularioCategoria(Model model, CategoriaForm form, boolean nueva, Integer id) {
        model.addAttribute("categoriaForm", form);
        model.addAttribute("esNuevo", nueva);
        model.addAttribute("categoriaId", id);
        return "administracion/categoria-formulario";
    }

    private String mostrarFormularioTienda(Model model, TiendaForm form, boolean nueva, Integer id) {
        model.addAttribute("tiendaForm", form);
        model.addAttribute("esNuevo", nueva);
        model.addAttribute("tiendaId", id);
        model.addAttribute("estadosTienda", EstadoTienda.values());
        return "administracion/tienda-formulario";
    }
}
