package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.service.ConsultaStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** CU-05 / CU-06 / CU-08: consulta de existencias con filtros y alertas de stock bajo. */
@Controller
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {

    private final ConsultaStockService consultaStockService;

    /** Filtros opcionales por modelo, talla y color (vacío = sin filtrar). */
    @GetMapping
    public String consultar(@RequestParam(required = false) String modelo,
                            @RequestParam(required = false) String talla,
                            @RequestParam(required = false) String color,
                            Model model) {
        model.addAttribute("variaciones", consultaStockService.consultar(modelo, talla, color));
        model.addAttribute("modelo", modelo);
        model.addAttribute("talla", talla);
        model.addAttribute("color", color);
        return "stock/consulta";
    }

    /** Variantes con stock_actual <= stock_minimo, las más críticas primero. */
    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("variaciones", consultaStockService.listarStockBajo());
        return "stock/alertas";
    }
}
