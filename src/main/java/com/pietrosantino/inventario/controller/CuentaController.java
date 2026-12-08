package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.CambioContrasenaForm;
import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.service.UsuarioActual;
import com.pietrosantino.inventario.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Cambio de contraseña propio: disponible para cualquier usuario autenticado. */
@Controller
@RequestMapping("/cuenta/contrasena")
@RequiredArgsConstructor
public class CuentaController {

    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("cambioForm", new CambioContrasenaForm());
        return "cuenta/contrasena";
    }

    @PostMapping
    public String cambiar(@Valid @ModelAttribute("cambioForm") CambioContrasenaForm form,
                          BindingResult result, Principal principal,
                          Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                usuarioService.cambiarContrasenaPropia(usuarioActual.idDe(principal), form);
                flash.addFlashAttribute("exito", "Contraseña actualizada correctamente.");
                return "redirect:/";
            } catch (InventarioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "cuenta/contrasena";
    }
}
