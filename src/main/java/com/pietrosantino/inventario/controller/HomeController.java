package com.pietrosantino.inventario.controller;

import com.pietrosantino.inventario.model.ProductoVariacion;
import com.pietrosantino.inventario.service.ConsultaStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ConsultaStockService consultaStockService;

    /** Panel de inicio: resumen de alertas de reabastecimiento. */
    @GetMapping("/")
    public String inicio(Model model) {
        List<ProductoVariacion> alertas = consultaStockService.listarStockBajo();
        model.addAttribute("totalAlertas", alertas.size());
        model.addAttribute("alertas", alertas.stream().limit(5).toList());
        return "inicio";
    }
}
