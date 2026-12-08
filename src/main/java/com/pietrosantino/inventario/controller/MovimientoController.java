package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.dto.ItemMovimiento;
import com.pietrosantino.inventario.dto.MovimientoRequest;
import com.pietrosantino.inventario.dto.MovimientoResultado;
import com.pietrosantino.inventario.exception.InventarioException;
import com.pietrosantino.inventario.exception.StockInsuficienteException;
import com.pietrosantino.inventario.model.enums.TipoMovimiento;
import com.pietrosantino.inventario.service.ConsultaStockService;
import com.pietrosantino.inventario.service.MovimientoService;
import com.pietrosantino.inventario.service.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CU-03 / CU-04: registro de entradas y salidas, más historial y detalle.
 *
 * Errores de validación o de negocio: se vuelve a mostrar el formulario CON lo que el usuario
 * ya digitó (no se pierde la lista de ítems). Éxito: Post/Redirect/Get hacia el detalle.
 */
@Controller
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final UsuarioActual usuarioActual;
    private final ConsultaStockService consultaStockService;

    // ---------------- Historial y detalle ----------------

    @GetMapping
    public String historial(@RequestParam(required = false) TipoMovimiento tipo, Model model) {
        model.addAttribute("movimientos", movimientoService.listarHistorial(tipo));
        model.addAttribute("tipoFiltro", tipo);
        return "movimientos/historial";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        model.addAttribute("mov", movimientoService.obtenerDetalle(id));
        return "movimientos/detalle";
    }

    // ---------------- Entradas ----------------

    @GetMapping("/entradas/nueva")
    public String nuevaEntrada(Model model) {
        return mostrarFormulario(TipoMovimiento.ENTRADA, new MovimientoRequest(), model);
    }

    @PostMapping("/entradas")
    public String registrarEntrada(@Valid @ModelAttribute("movimientoForm") MovimientoRequest form,
                                   BindingResult result, Principal principal,
                                   Model model, RedirectAttributes flash) {
        return procesar(TipoMovimiento.ENTRADA, form, result, principal, model, flash);
    }

    // ---------------- Salidas ----------------

    @GetMapping("/salidas/nueva")
    public String nuevaSalida(Model model) {
        return mostrarFormulario(TipoMovimiento.SALIDA, new MovimientoRequest(), model);
    }

    @PostMapping("/salidas")
    public String registrarSalida(@Valid @ModelAttribute("movimientoForm") MovimientoRequest form,
                                  BindingResult result, Principal principal,
                                  Model model, RedirectAttributes flash) {
        return procesar(TipoMovimiento.SALIDA, form, result, principal, model, flash);
    }

    // ---------------- Lógica compartida ----------------

    private String procesar(TipoMovimiento tipo, MovimientoRequest form, BindingResult result,
                            Principal principal, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            return mostrarFormulario(tipo, form, model);
        }

        // Si la vista eliminó filas dinámicamente, Spring deja huecos null en la lista
        form.getItems().removeIf(Objects::isNull);

        try {
            Integer idUsuario = usuarioActual.idDe(principal);
            MovimientoResultado resultado = (tipo == TipoMovimiento.ENTRADA)
                    ? movimientoService.registrarEntrada(form, idUsuario)
                    : movimientoService.registrarSalida(form, idUsuario);

            String nombre = (tipo == TipoMovimiento.ENTRADA) ? "Entrada" : "Salida";
            flash.addFlashAttribute("exito", nombre + " registrada correctamente ("
                    + resultado.totalItems() + " ítem(s), " + resultado.totalUnidades() + " unidad(es)).");
            flash.addFlashAttribute("alertasStockBajo", resultado.alertasStockBajo());
            return "redirect:/movimientos/" + resultado.idMovimiento();

        } catch (StockInsuficienteException e) {
            model.addAttribute("faltantes", e.getFaltantes());
            model.addAttribute("error", "No se registró la salida: hay variantes sin stock suficiente.");
        } catch (InventarioException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ConcurrencyFailureException e) {
            model.addAttribute("error",
                    "El inventario está siendo modificado por otro usuario. Intente nuevamente.");
        }
        return mostrarFormulario(tipo, form, model);
    }

    private String mostrarFormulario(TipoMovimiento tipo, MovimientoRequest form, Model model) {
        if (form.getItems() == null || form.getItems().isEmpty()) {
            form.setItems(new ArrayList<>(List.of(new ItemMovimiento())));
        }
        model.addAttribute("movimientoForm", form);
        model.addAttribute("tipo", tipo);
        model.addAttribute("motivos", MovimientoService.motivosPermitidos(tipo));
        model.addAttribute("tiendas", movimientoService.listarTiendasOperativas());
        model.addAttribute("variaciones", consultaStockService.consultar(null, null, null));
        return "movimientos/formulario";   // una sola vista para entradas y salidas
    }
}
