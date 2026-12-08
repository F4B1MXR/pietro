package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.UsuarioForm;
import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.exception.RecursoNoEncontradoException;
import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.model.enums.Rol;
import com.pietrosantino.inventario.service.UsuarioActual;
import com.pietrosantino.inventario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** CU-10 / CU-11: gestión de usuarios y roles. Solo ADMINISTRADOR (filtro de URL + @PreAuthorize). */
@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;

    @GetMapping
    public String listar(Model model, Principal principal) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("idActual", usuarioActual.idDe(principal));
        return "usuarios/lista";
    }

    // ---------------- Alta ----------------

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return mostrarFormulario(model, new UsuarioForm(), true, null);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                            BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Usuario u = usuarioService.registrar(form);
                flash.addFlashAttribute("exito", "Usuario " + u.getCorreo() + " creado correctamente.");
                return "redirect:/usuarios";
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormulario(model, form, true, null);
    }

    // ---------------- Edición ----------------

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        Usuario u = usuarioService.obtener(id);
        UsuarioForm form = new UsuarioForm();
        form.setNombre(u.getNombre());
        form.setCorreo(u.getCorreo());
        form.setRol(u.getRol());
        return mostrarFormulario(model, form, false, id);
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Integer id,
                             @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Usuario u = usuarioService.actualizar(id, form);
                flash.addFlashAttribute("exito", "Usuario " + u.getCorreo() + " actualizado correctamente.");
                return "redirect:/usuarios";
            } catch (RecursoNoEncontradoException e) {
                throw e;                                   // -> página 404
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return mostrarFormulario(model, form, false, id);
    }

    // ---------------- Activar / desactivar ----------------

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Integer id, @RequestParam boolean activar,
                                Principal principal, RedirectAttributes flash) {
        try {
            Usuario u = usuarioService.cambiarEstado(id, activar, usuarioActual.idDe(principal));
            flash.addFlashAttribute("exito", "Usuario " + u.getCorreo()
                    + (activar ? " activado." : " desactivado."));
        } catch (RecursoNoEncontradoException e) {
            throw e;
        } catch (InventarioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    private String mostrarFormulario(Model model, UsuarioForm form, boolean esNuevo, Integer id) {
        model.addAttribute("usuarioForm", form);
        model.addAttribute("esNuevo", esNuevo);
        model.addAttribute("usuarioId", id);
        model.addAttribute("roles", Rol.values());
        return "usuarios/formulario";
    }
}
